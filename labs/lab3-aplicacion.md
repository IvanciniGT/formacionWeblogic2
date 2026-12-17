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

En la consola: **Editar Árbol** → Despliegues → **Despliegues de
aplicación** → **Nuevo**.

![La lista de despliegues, con el botón Nuevo](img/lab3-01-despliegues.png)

Rellena el formulario **en este orden**, porque dos campos vienen con un
valor que no nos sirve:

| Campo | Valor | Ojo |
|---|---|---|
| Nombre | `visitas` | |
| Destinos | Marca `cluster1` en «Disponibles» y pásalo a «Seleccionados» con la flecha `>` | |
| **Cargar** | **Apágalo** | Viene encendido, que significa «subir el fichero desde mi equipo». Al apagarlo, el campo de abajo cambia y deja escribir una ruta del servidor. |
| Ruta de Acceso de Origen | `/u01/oracle/user_projects/apps/visitas.war` | Sólo aparece con «Cargar» apagado. |
| **Durante el despliegue** | **Iniciar aplicación** | Viene en «No iniciar aplicación»: si lo dejas así, se despliega pero no responde. |

El resto, como está.

![El formulario relleno](img/lab3-02-formulario.png)

Pulsa **Crear**. El despliegue aparece en el árbol, pero todavía es un
cambio pendiente: el carrito de arriba a la derecha se ha llenado. Ábrelo y
elige **Confirmar Cambios**.

![El carrito, con Confirmar Cambios](img/lab3-04-carrito.png)

Abre en el navegador:

```
https://weblogic-alumnoNN.ivanosuna.com/visitas/
```

Firma un par de veces. Abre también `estado.jsp`.

![La aplicación, con dos firmas](img/lab3-05-visitas.png)

![La página de estado: qué hay detrás del nombre JNDI](img/lab3-06-estado.png)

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

1. **Editar Árbol** → Entorno → Servidores → `servidor1`.
2. Pestaña **Registro**, y dentro la subpestaña **HTTP**.
3. Marca la casilla **Mostar Campos Avanzados** (arriba a la derecha; sí,
   está escrito así). Aparecen más campos al final.
4. **Buffer de Archivo Log**: cambia `8` por `0`.
5. **Guardar**, y en el carrito, **Confirmar Cambios**.

![El búfer del log de acceso, entre los campos avanzados](img/lab3-08-buffer.png)

Vuelve a mirar. No hace falta ni recargar: al confirmar, el servidor ha
volcado lo que tenía retenido.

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
grep 'Visita registrada' $D/servers/servidor1/logs/servidor1.log | sed -E 's/<\[ACTIVE\][^>]*> <<[^>]*>> <[^>]*> <[^>]*> <[^>]*> <\[[^>]*> //' | cut -c1-200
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

Lo mismo, sin terminal: **Supervisar árbol** → Diagnóstico → **Logs y
archivos**. Ahí están `ServerLog` (el log de cada servidor), `DomainLog`,
`HTTPAccessLog` y `DataSourceLog`. Abre `ServerLog`, elige `servidor1` y
busca `visitas`.

Para un vistazo rápido, la consola vale. Para buscar de verdad, el fichero.

---

## 5. Cambiar cómo se escriben los logs

En **Editar Árbol** → Entorno → Servidores → `servidor1` → pestaña
**Registro**, subpestaña **General**. Mira lo que hay por defecto:

| Campo | Por defecto | Qué es |
|---|---|---|
| Nombre de archivo log | `logs/servidor1.log` | Relativo a la carpeta del servidor. |
| Tipo de rotación | por tamaño | Cuándo se cierra un fichero y se abre otro. |
| Tamaño de Archivo de Rotación | 500 (KB) | A partir de cuánto rota. |
| Limitar Número de Archivos Retenidos | sí | Si se borran los antiguos. |
| Archivos que Retener | 7 | Cuántos se guardan. |
| Rotar Archivo Log al Iniciar | sí | Cada arranque empieza fichero nuevo. |

Las severidades están en otra subpestaña, **Propiedades de gravedad**: por
defecto al fichero va todo (`Trace`) y a la salida estándar, de `Notice` en
adelante.

Con 500 KB y 7 ficheros, un servidor con actividad conserva **pocas horas**
de log. Es de lo primero que se cambia en un servidor real.

Cambia **Tipo de rotación** a **por tiempo**. Se activan dos campos que
estaban en gris: **Hora de Inicio de Rotación** (`00:00`) e **Intervalo de
rotación** (`24` horas). Déjalos así, con 7 archivos que retener.
**Guardar**, y **Confirmar Cambios** en el carrito.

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

1. **Supervisar árbol** → Servicios → Orígenes de datos → **MBeans de tiempo
   de ejecución de origen de datos de JDBC** → `cursoDS`.
2. Sale una fila por servidor. Marca la casilla de `servidor1`: se activan
   los botones de arriba.
3. **Suspender** → **Correctamente**.

La columna Estado pasa de `Running` a `Suspended`.

![El origen de datos, suspendido en servidor1](img/lab3-10-suspendido.png)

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

Marca otra vez la casilla de `servidor1`, pulsa **Reanudar** y recarga la
página de la aplicación.

En esa misma barra están el resto de operaciones del pool: **Restablecer**
(el `reset` del laboratorio 2), **Reducir**, **Borrar caché** de sentencias,
y la pestaña **Probar**.

---

## 7. El ciclo de vida de un despliegue

En **Supervisar árbol** → Despliegues → **Gestión de la Aplicación**, marca
la casilla de `visitas`. Prueba en este orden y recarga la página de la
aplicación después de cada uno:

| Botón | Opción del menú | Qué pasa |
|---|---|---|
| **Parar** | Forzar Parada Ahora | Estado `Preparado`. La aplicación responde **404**, pero sigue desplegada: el WAR sigue en `stage` y en el `config.xml`. |
| **Iniciar** | Sirviendo todas las solicitudes | Estado `Activo`. Vuelve. |
| **Actualizar/Volver a desplegar** | | Recarga el WAR desde `<source-path>`. Es lo que se hace al entregar una versión nueva. |

![Las operaciones sobre un despliegue](img/lab3-12-iniciar.png)

Los tres estados que verás en esa columna: `Activo` (atiende peticiones),
`Preparado` (cargado pero sin atender) y `No preparado`.

Fíjate en que estás en el **árbol de supervisión**, no en el de edición:
parar e iniciar son operaciones, no cambios de configuración, y no pasan por
el carrito.

Para quitarla del todo sí hay que ir a **Editar Árbol** → Despliegues →
Despliegues de aplicación, marcar `visitas`, pulsar **Delete** y confirmar
en el carrito. No lo hagas hoy: la usaremos con el clúster entero.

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
