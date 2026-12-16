# Laboratorio 3 — Desplegar una aplicación que usa la base de datos

Objetivo: desplegar una aplicación web muy sencilla que usa el origen de
datos del laboratorio 2, ver **qué deja el despliegue en el disco**, y
aprender a seguirla por los logs.

Necesitas los laboratorios 1 y 2 terminados: `servidor1` arrancado y el
origen de datos `cursoDS` en estado `Running`.

## 0. La aplicación

Se llama `visitas`: un libro de firmas. Son **dos páginas JSP** y nada más.

| Página | Qué hace |
|---|---|
| `/visitas/` | Un formulario para firmar y la lista de las últimas firmas. |
| `/visitas/estado.jsp` | Datos de la conexión: base de datos, driver, usuario, proceso que la atiende. |

El código está en el repositorio del curso, en `proyectos/visitas`. Lo único
que la aplicación sabe de la base de datos es **un nombre**:

```java
static final String JNDI = "jdbc/cursoDS";
DataSource origen = (DataSource) new InitialContext().lookup(JNDI);
```

Ni servidor, ni puerto, ni usuario, ni clave, ni driver. Todo eso es del
administrador. El nombre JNDI es el **contrato** entre desarrollo y
administración: si coincide, funciona.

---

## 1. Traer el WAR

```bash
mkdir -p /u01/oracle/user_projects/apps && cd /u01/oracle/user_projects/apps
curl -fsSLO https://raw.githubusercontent.com/IvanciniGT/formacionWeblogic2/main/labs/recursos/visitas.war
ls -l
```

Un WAR es un ZIP. Mira lo que lleva dentro sin desplegarlo:

```bash
$JAVA_HOME/bin/jar tf visitas.war 2>/dev/null || /u01/jdk/bin/jar tf visitas.war
```

| Fichero | Qué es |
|---|---|
| `index.jsp`, `estado.jsp` | Las dos páginas. |
| `WEB-INF/web.xml` | El descriptor estándar de Jakarta EE. Vale en cualquier servidor. |
| `WEB-INF/weblogic.xml` | El descriptor **propio de WebLogic**. Aquí es donde un administrador mira. |

Lee el descriptor de WebLogic:

```bash
/u01/jdk/bin/jar xf visitas.war WEB-INF/weblogic.xml WEB-INF/web.xml && cat WEB-INF/weblogic.xml && rm -r WEB-INF
```

Fija el **contexto** en `/visitas`: la dirección por la que responde la
aplicación. Sin esa línea, el contexto sería el nombre del fichero.

Fíjate en lo que **no** hay dentro del WAR: ni un `.class` ni el driver de
PostgreSQL. Las JSP las compila el servidor, y el driver lo pusiste tú.

---

## 2. Desplegar

Guarda antes una copia de la configuración:

```bash
cp $D/config/config.xml ~/lab/config-antes-app.xml
ls $D/servers/servidor1
```

En la consola: **Editar Árbol** → Despliegues → Despliegues de aplicaciones
→ **Nuevo**.

| Campo | Valor |
|---|---|
| Nombre | `visitas` |
| Destinos | `cluster1` |
| Origen | `/u01/oracle/user_projects/apps/visitas.war` (el fichero ya está en el servidor) |

La consola también deja **subir** el fichero desde tu equipo. Hoy usamos la
ruta en el servidor para ver bien dónde acaba cada cosa.

Crea, y **confirma en el carrito**.

Abre en el navegador:

```
https://weblogic-alumnoNN.ivanosuna.com/visitas/
```

Firma un par de veces. Abre también `estado.jsp`.

> Si alguna petición tarda o falla la primera vez, es normal: la primera
> visita a cada JSP **la compila**. Lo vemos en el punto 4.

---

## 3. Qué ha dejado el despliegue

### 3.1 En la configuración

```bash
diff ~/lab/config-antes-app.xml $D/config/config.xml
```

Un bloque `<app-deployment>` nuevo. Léelo:

| Elemento | Qué significa |
|---|---|
| `<name>` | El nombre del despliegue. |
| `<target>` | Dónde corre: `cluster1`. |
| `<source-path>` | **De dónde se coge el WAR.** |
| `<staging-mode>` | Cómo llega el WAR a cada servidor. |

`<source-path>` apunta al fichero que descargaste. **WebLogic no lo ha
copiado a ningún sitio «suyo» en el AdminServer**: si borras ese fichero, el
despliegue queda roto en el siguiente arranque. Por eso los WAR se dejan en
una carpeta estable y con nombre, no en `/tmp` ni en la carpeta de descargas
de alguien.

### 3.2 En el servidor gestionado

```bash
ls -l $D/servers/servidor1
ls -lR $D/servers/servidor1/stage
```

Ha aparecido `stage/`. Es el modo **stage**, el que se usa por defecto con
los gestionados: el AdminServer **envía una copia** del WAR a cada servidor
de destino, y cada uno trabaja con la suya.

| Modo | Qué hace | Cuándo |
|---|---|---|
| `stage` | El AdminServer copia el WAR a cada gestionado. | Lo habitual. |
| `nostage` | Todos leen el WAR de la misma ruta. | Con un disco compartido entre las máquinas. |
| `external_stage` | El administrador copia el WAR a mano a cada máquina. | Cuando los ficheros los reparte otra herramienta. |

Y el trabajo del servidor con las JSP:

```bash
find $D/servers/servidor1/tmp -name '*.class' | grep -i -E 'index|estado'
```

Ahí están las JSP **compiladas a clases Java**. Por eso WebLogic necesita un
JDK y no le basta con un entorno de ejecución.

---

## 4. Seguir la aplicación por los logs

Tres ficheros, tres preguntas distintas.

### 4.1 `access.log`: ¿qué peticiones han llegado?

```bash
ls -l $D/servers/servidor1/logs/access.log
```

**Cero bytes.** Has hecho peticiones y el fichero está vacío. No es un
fallo: este log se escribe **por bloques de 8 KB**, para no frenar al
servidor con una escritura a disco por petición. Con poco tráfico, pueden
pasar horas hasta que se llena el primer bloque.

En un servidor con carga eso da igual. Para diagnosticar, estorba. Cámbialo:
en Editar Árbol → Entorno → Servidores → `servidor1`, busca en la
configuración del log de acceso HTTP el **tamaño del búfer** (*Buffer Size
KB*), ponlo a `0` y confirma en el carrito.

Recarga la aplicación un par de veces y vuelve a mirar:

```bash
tail -15 $D/servers/servidor1/logs/access.log
```

Una línea por petición: quién, cuándo, qué pidió, **código de respuesta** y
tamaño. Aquí se ve si la petición ha llegado al servidor o se ha quedado por
el camino.

Fíjate en la dirección de origen: no es la de tu equipo, es la del proxy que
hay delante. El servidor de aplicaciones casi nunca ve al cliente real.

El cambio, por cierto, ha quedado donde ya sabes:

```bash
grep -n -B1 -A3 '<web-server-log>' $D/config/config.xml
```

### 4.2 `servidor1.log`: ¿qué ha hecho el servidor?

La aplicación escribe una línea cada vez que alguien firma:

```bash
grep 'Visita registrada' $D/servers/servidor1/logs/servidor1.log | cut -c1-12,60-150,330-460
```

Mira el **subsistema** de esas líneas: `<ServletContext-/visitas>`. Es como
WebLogic etiqueta lo que escribe una aplicación web en su log.

### 4.3 `servidor1.out`: ¿qué ha salido por la salida estándar?

```bash
tail -20 $D/servers/servidor1/logs/servidor1.out | cut -c1-220
```

Aquí va lo que el proceso escribe «en pantalla»: el arranque, y los
`System.out.println` de las aplicaciones que los usen. Es también donde
aparecen los errores de la JVM que no pasan por el sistema de logs
(`OutOfMemoryError`, volcados de hilos).

### 4.4 El log del dominio, en el AdminServer

```bash
tail -5 $D/servers/AdminServer/logs/curso.log | cut -c1-200
grep -c 'Visita registrada' $D/servers/AdminServer/logs/curso.log
```

El AdminServer recoge mensajes de todos los servidores, pero **no todos**:
solo los de severidad `Notice` o superior. Las firmas son `Info`, y por eso
aquí no aparece ninguna. Los errores sí llegarán: lo veremos en el punto 6.

Para buscar un problema sin saber en qué servidor ha sido, se empieza por
aquí.

### 4.5 Los logs en la consola

Lo mismo, sin terminal: en **Supervisar árbol**, dentro de Diagnóstico,
están los logs de cada servidor. Abre el de `servidor1` y busca `visitas`.

Para un vistazo rápido, la consola vale. Para buscar de verdad, el fichero.

---

## 5. Cambiar cómo se escriben los logs

En Editar Árbol → Entorno → Servidores → `servidor1` → pestaña de
**Logging**. Mira lo que hay por defecto:

| Parámetro | Por defecto | Qué es |
|---|---|---|
| Tipo de rotación | Por tamaño | Cuándo se cierra un fichero y se abre otro. |
| Tamaño de rotación | 500 KB | A partir de cuánto rota. |
| Limitar número de ficheros | sí | Si se borran los antiguos. |
| Ficheros que se conservan | 7 | Cuántos se guardan. |
| Severidad mínima del fichero de log | Trace | Lo que esté por debajo no se escribe. Con `Trace` se escribe todo. |
| Severidad mínima de la salida estándar | Notice | Lo que va a `servidor1.out`. |

Con 500 KB y 7 ficheros, un servidor con actividad conserva **pocas horas**
de log. Es de lo primero que se cambia en un servidor real.

Cambia la rotación a **por tiempo**, cada 24 horas a las `00:00`, conservando
7 ficheros. Confirma en el carrito.

Comprueba dónde ha quedado:

```bash
grep -n -A12 '<name>servidor1</name>' $D/config/config.xml | grep -A8 '<log>'
```

Un bloque `<log>` dentro del `<server>` de `servidor1`. **Es un cambio de
configuración del dominio**, así que ha viajado también a los ficheros del
gestionado, sin reiniciar nada.

> En producción, la rotación por tiempo es la habitual: los ficheros de cada
> día se llaman igual, y son los que recogen las herramientas de
> centralización de logs.

---

## 6. Romperlo a propósito: la base de datos deja de estar

En **Supervisar árbol** → Servicios → Orígenes de datos → `cursoDS` →
`servidor1` → **Suspender**.

Recarga `https://weblogic-alumnoNN.ivanosuna.com/visitas/`.

La aplicación **sigue desplegada y responde**, pero dice que no llega a la
base de datos. Mira cómo queda en el log:

```bash
grep -n -A12 'No se puede usar el origen de datos' $D/servers/servidor1/logs/servidor1.log | tail -30 | cut -c1-220
```

Ahí está la **traza completa** de la excepción, que el usuario no ve. Lee las
primeras líneas: `Pool cursoDS is suspended`, y debajo, por qué clases de
WebLogic ha pasado la llamada hasta fallar.

Este mensaje es de severidad `Error`, así que **sí ha llegado al log del
dominio**:

```bash
grep -c 'No se puede usar el origen de datos' $D/servers/AdminServer/logs/curso.log
```

Fíjate en una cosa: has hecho una **operación**, no un cambio de
configuración. No ha pasado por el carrito y `config.xml` no ha cambiado.

Reanuda el origen de datos (**Reanudar**) y recarga la página.

---

## 7. El ciclo de vida de un despliegue

En Supervisar árbol → Despliegues → `visitas`, prueba en este
orden y recarga la página después de cada uno:

| Acción | Qué pasa |
|---|---|
| **Detener** | La aplicación deja de responder (404), pero sigue desplegada. |
| **Iniciar** | Vuelve. |
| **Volver a desplegar** | Recarga el WAR desde `<source-path>`. Es lo que se hace al entregar una versión nueva. |

Y para quitarla del todo, en **Editar Árbol** → Despliegues →
`visitas` → Suprimir, y confirmar. No lo hagas hoy: la usaremos mañana con el
clúster entero.

---

## 8. Preguntas

1. Si borras `/u01/oracle/user_projects/apps/visitas.war`, ¿sigue funcionando
   la aplicación? ¿Y después de reiniciar `servidor1`?
2. La aplicación va a correr también en `servidor2`. ¿Quién le lleva el WAR a
   `maquina-1`? ¿Y el driver?
3. Has suspendido el origen de datos sin pasar por el carrito, y has cambiado
   el búfer del log de acceso pasando por él. ¿Por qué esa diferencia?
4. Un usuario dice que «la aplicación no va». ¿En qué orden mirarías
   `access.log`, `servidor1.log` y la monitorización del origen de datos, y
   qué te diría cada uno?
5. ¿Por qué la aplicación no lleva el driver dentro del WAR?

---

## Chuleta

```bash
# Peticiones que han llegado
tail -f $D/servers/servidor1/logs/access.log

# Lo que escribe la aplicación
grep 'ServletContext-/visitas' $D/servers/servidor1/logs/servidor1.log | tail | cut -c1-260

# Errores recientes del servidor
grep -E '<(Error|Warning|Critical)>' $D/servers/servidor1/logs/servidor1.log | tail | cut -c1-260

# Qué despliegues tiene el dominio
grep -A3 '<app-deployment>' $D/config/config.xml
```
