# Laboratorio 5 — La aplicación que funcionaba en la versión anterior

Objetivo: desplegar en WebLogic 15.1.1 una aplicación hecha para WebLogic
12.2.1 / 14.1.1, ver **qué pasa exactamente**, y aprender a reconocerlo. Es
el problema número uno de cualquier migración a esta versión.

Necesitas `servidor1` en `RUNNING`. No hace falta nada más de los
laboratorios anteriores.

## 0. Qué ha cambiado entre versiones

Hasta WebLogic 14.1.1 las aplicaciones se escribían contra **Java EE**, y sus
clases estaban en paquetes que empiezan por `javax.`:

```java
import javax.servlet.http.HttpServlet;
```

Desde WebLogic 15.1.1 el estándar es **Jakarta EE 9.1**, y los mismos
paquetes empiezan por `jakarta.`:

```java
import jakarta.servlet.http.HttpServlet;
```

Es el mismo código con otro nombre. Pero para la máquina virtual son clases
distintas: **una aplicación compilada con `javax.servlet` no es, para
WebLogic 15, una aplicación web**.

La aplicación de este laboratorio existe en las dos versiones, con el mismo
código fuente salvo esos `import`:

| Fichero | Compilada contra | Proyecto en el repositorio |
|---|---|---|
| `curso-javax.war` | Java EE 8 (`javax`), Java 8 | `proyectos/webapp-curso-javax` |
| `curso.war` | Jakarta EE 9.1 (`jakarta`), Java 17 | `proyectos/webapp-curso` |

Hoy desplegamos la primera, como si nos la hubieran dado «tal cual estaba en
el servidor viejo».

---

## 1. Traer el WAR y mirarlo

```bash
mkdir -p /u01/oracle/user_projects/apps && cd /u01/oracle/user_projects/apps
curl -fsSLO https://raw.githubusercontent.com/IvanciniGT/formacionWeblogic2/main/labs/recursos/curso-javax.war
/u01/jdk/bin/jar tf curso-javax.war
```

A diferencia de `visitas`, aquí **sí hay clases**: nueve `.class` en
`WEB-INF/classes`. Son *servlets*: Java compilado, no páginas JSP.

Por fuera nada delata la versión. Apunta este dato para luego:

```bash
/u01/jdk/bin/jar xf curso-javax.war WEB-INF/web.xml WEB-INF/weblogic.xml
head -5 WEB-INF/web.xml
grep context-root WEB-INF/weblogic.xml
rm -r WEB-INF
```

El `web.xml` dice `xmlns.jcp.org/xml/ns/javaee` y `version="4.0"`. El de
`visitas` decía `jakarta.ee/xml/ns/jakartaee` y `version="5.0"`.

---

## 2. Desplegarla

Anota por dónde va el log, para ver después sólo lo nuevo:

```bash
N=$(grep -c "" $D/servers/servidor1/logs/servidor1.log); echo $N
```

En la consola: **Editar Árbol** → Despliegues → **Despliegues de
aplicación** → **Nuevo**. El mismo formulario del laboratorio 3:

| Campo | Valor |
|---|---|
| Nombre | `curso` |
| Destinos | `cluster1`, pasado a «Seleccionados» |
| Cargar | **Apagado** |
| Ruta de Acceso de Origen | `/u01/oracle/user_projects/apps/curso-javax.war` |
| Durante el despliegue | **Iniciar aplicación** |

**Crear**, y en el carrito, **Confirmar Cambios**.

**No da ningún error.** Compruébalo por los tres sitios:

1. La consola: en **Supervisar árbol** → Despliegues → **Gestión de la
   Aplicación**, `curso` está en estado **Activo**, igual que `visitas`.

   ![curso, activo como las demás](img/lab5-01-activo.png)

2. El log del servidor:

```bash
tail -n +$N $D/servers/servidor1/logs/servidor1.log | grep -E 'BEA-14906|<Error>|<Warning>' | cut -c1-30,300-520
```

   Verás el módulo pasar por `STATE_NEW → STATE_PREPARED → STATE_ADMIN →
   STATE_ACTIVE`, y ni un `Error` ni un `Warning`.

3. La configuración: `grep -A4 '<name>curso</name>' $D/config/config.xml`.

Según WebLogic, está desplegada y funcionando.

---

## 3. Usarla

Abre en el navegador:

```
https://weblogic-alumnoNN.ivanosuna.com/curso/
```

![La aplicación «activa», vista por el usuario](img/lab5-02-404.png)

**404.** Prueba todas sus páginas desde el terminal:

```bash
for p in "" index salud sesion bd averias protegido no-existo; do
  printf '%-12s ' "/curso/$p"
  curl -s -o /dev/null -w '%{http_code}\n' http://maquina-0.maquinas:8001/curso/$p
done
```

| Resultado | Qué significa |
|---|---|
| `404` en todas | El servidor recibe la petición, reconoce el contexto `/curso`, y no encuentra **nada** que la atienda. |
| `404` también en `no-existo` | Las páginas de verdad se comportan igual que una inventada. |
| `401` en `protegido` | La única que responde distinto: la seguridad sí funciona. |

Ese `401` es la pista. La protección de `/protegido` está escrita en el
`web.xml`, y el `web.xml` **sí se ha leído**. Lo que no ha funcionado es otra
cosa.

---

## 4. Diagnosticarlo

### 4.1 ¿Qué servlets tiene la aplicación para el servidor?

```bash
curl -s -u "weblogic:$TTYD_CLAVE" \
  "http://maquina-0.maquinas:7001/management/weblogic/latest/domainRuntime/serverRuntimes/servidor1/applicationRuntimes/curso/componentRuntimes/servidor1_%2Fcurso/servlets?links=none&fields=servletName"
```

Sólo dos: `JspServlet` y `_WL_FileServlet`. Son los que WebLogic pone por su
cuenta a cualquier aplicación web. **De los ocho servlets de la aplicación,
ninguno.**

En la consola se llega por **Supervisar árbol** → Despliegues → **Datos de
tiempo de ejecución de aplicación** → `curso`.

### 4.2 ¿Por qué no los ha visto?

Los servlets de esta aplicación no están declarados en el `web.xml`. Se
declaran con una **anotación** en el propio código:

```java
@WebServlet("/salud")
public class Salud extends HttpServlet { ... }
```

Al desplegar, WebLogic recorre las clases buscando esa anotación. Mira cuál
lleva realmente la clase compilada:

```bash
cd /tmp && /u01/jdk/bin/jar xf /u01/oracle/user_projects/apps/curso-javax.war WEB-INF/classes
grep -a -o -h -E '(javax|jakarta)/servlet/[A-Za-z/]+' WEB-INF/classes/es/ivanosuna/curso/Salud.class | sort -u
rm -r /tmp/WEB-INF
```

`javax/servlet/annotation/WebServlet`. WebLogic 15 busca
`jakarta/servlet/annotation/WebServlet`. Como no la encuentra, para él esas
nueve clases son clases corrientes que no hay que publicar en ninguna
dirección.

> **Idea clave.** No ha fallado nada, y por eso no hay error. WebLogic ha
> desplegado correctamente una aplicación web **vacía**. Una aplicación
> `javax` en WebLogic 15 no siempre revienta al desplegar: puede quedar
> «activa» y no responder.

### 4.3 Lo que habría pasado con otra aplicación

Depende de cómo esté hecha la aplicación antigua:

| Si la aplicación… | En WebLogic 15 |
|---|---|
| declara los servlets con anotaciones (ésta) | Despliega sin error y responde **404**. |
| declara los servlets en el `web.xml` | Falla **al desplegar o en la primera petición**: la clase no es un servlet para el servidor (`ClassCastException` / `NoClassDefFoundError: javax/servlet/...`). |
| usa EJB, JPA, JMS, JAX-RS con `javax` | Fallos de inyección o de clases no encontradas, normalmente al desplegar. |
| son sólo JSP sin Java propio | Suele funcionar: las JSP se compilan en el servidor contra lo que haya. |

Por eso `visitas` habría funcionado en las dos versiones, y `curso` no.

---

## 5. Cómo reconocer una aplicación `javax` antes de desplegarla

Sin desplegar nada, con el WAR en la mano:

```bash
cd /tmp && mkdir revisar && cd revisar
/u01/jdk/bin/jar xf /u01/oracle/user_projects/apps/curso-javax.war

# 1. Paquetes de Java EE que usan sus clases
grep -r -a -o -h -E 'javax/(servlet|ejb|persistence|jms|ws/rs|inject|enterprise|annotation/security|faces|validation|transaction)' . | sort | uniq -c

# 2. La versión del descriptor
grep -o 'version="[0-9.]*">' WEB-INF/web.xml

# 3. Librerías que trae dentro: también pueden ser javax
ls WEB-INF/lib 2>/dev/null

cd /tmp && rm -r revisar
```

En esta aplicación el punto 1 devuelve `javax/servlet` y `javax/jms`, y el
punto 2, `version="4.0"`. Si el punto 1 devuelve algo, la aplicación hay que
**migrarla**.

Ojo con un falso positivo: `javax.sql`, `javax.naming`, `javax.crypto` y
otros **no han cambiado**. Son del propio Java, no de Java EE. En esta misma
aplicación, `javax.sql.DataSource` sigue llamándose así en la versión buena.

---

## 6. Quién lo arregla, y cómo

No es configuración del servidor. **No hay ningún interruptor en WebLogic
15.1.1 que haga funcionar una aplicación `javax`.** Hay dos caminos:

| Camino | Qué es | Cuándo |
|---|---|---|
| **Migrar el código** | Cambiar los `import`, las dependencias y los descriptores, y recompilar. Es lo que se ha hecho para obtener `curso.war`. | Siempre que haya código fuente y equipo de desarrollo. |
| **Transformar el binario** | Una herramienta reescribe el WAR ya compilado cambiando `javax` por `jakarta` (Eclipse Transformer, o las recetas de OpenRewrite que recomienda Oracle). | Aplicaciones de terceros o sin fuentes. Hay que probarlo todo después. |

Compara los dos proyectos del repositorio para ver el tamaño real del cambio:

- `pom.xml`: la dependencia pasa de `javax:javaee-api:8.0.1` a
  `jakarta.platform:jakarta.jakartaee-api:9.1.0`, y Java de 8 a 17.
- Los `.java`: sólo cambian las líneas `import`.
- `web.xml`: el espacio de nombres y la versión.

Lo que le toca al administrador: **detectarlo antes** (punto 5), saber
explicar por qué no hay error en el log, y no dar por buena una aplicación
porque su estado sea «activo».

---

## 7. Retirarla

En la consola: **Editar Árbol** → Despliegues → **Despliegues de
aplicación**. Marca la casilla de `curso`, pulsa **Delete** y, en el carrito,
**Confirmar Cambios**.

![Marcar curso y pulsar Delete](img/lab5-03-delete.png)

Comprueba que no queda nada:

```bash
grep -c '<name>curso</name>' $D/config/config.xml       # baja de 4 a 3: queda el nombre del dominio, no el despliegue
ls $D/servers/servidor1/stage
curl -s -o /dev/null -w '%{http_code}\n' http://maquina-0.maquinas:8001/curso/
```

El fichero `curso-javax.war` sigue en `apps/`: retirar un despliegue no borra
el origen.

---

## 8. Preguntas

1. El despliegue estaba «activo» y la aplicación no respondía. ¿Qué
   comprobación habrías hecho tú, como administrador, para darlo por bueno?
2. ¿Por qué `/curso/protegido` devolvía 401 y no 404?
3. Te dan un EAR de un proveedor, sin fuentes, que usa `javax.ejb`. ¿Qué
   opciones tienes?
4. `javax.sql.DataSource` aparece en la aplicación buena. ¿Es un resto sin
   migrar?
5. ¿Qué diferencia habría en el log si los servlets estuvieran declarados en
   el `web.xml` en lugar de con anotaciones?

---

## Chuleta

```bash
# ¿Es javax? (sin desplegar)
cd /tmp && mkdir revisar && cd revisar && /u01/jdk/bin/jar xf /ruta/aplicacion.war
grep -r -a -o -h -E 'javax/(servlet|ejb|persistence|jms|ws/rs|inject|enterprise)' . | sort | uniq -c

# ¿Qué servlets ve el servidor en una aplicación desplegada?
curl -s -u "weblogic:$TTYD_CLAVE" \
  "http://maquina-0.maquinas:7001/management/weblogic/latest/domainRuntime/serverRuntimes/servidor1/applicationRuntimes/APLICACION/componentRuntimes?links=none&fields=name,contextRoot,deploymentState"
```
