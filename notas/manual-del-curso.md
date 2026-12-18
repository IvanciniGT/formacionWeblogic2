# Manual del curso: administración de Oracle WebLogic Server 15.1.1

## Lo explicado en clase, días 1 a 4

Documentación del curso de administración de WebLogic Server 15.1.1, ordenada por temas a partir de las explicaciones de los cuatro primeros días y ampliada donde hacía falta. Revisión: 18 de diciembre de 2026.

## 0. Cómo usar este documento

Este manual recoge lo explicado en clase durante los días 1 a 4. No sigue el orden de las sesiones, sino el de los temas: primero el contexto (qué es un servidor de aplicaciones, qué es Java, qué exige un entorno de producción), después la arquitectura y las herramientas de WebLogic, luego los recursos, las aplicaciones y la alta disponibilidad, y por último el rendimiento y los contenedores. El anexo A indica en qué día se vio cada capítulo y qué laboratorio lo practica.

Forma parte de un conjunto de materiales:

| Material | Para qué |
|---|---|
| `notas/diaN.md` | Las notas tomadas en directo, tal como salieron en clase |
| Este manual | Lo mismo, ordenado, revisado y ampliado |
| `labs/` | Los laboratorios, paso a paso, sobre el entorno de cada alumno |
| `certificacion/manual-weblogic-certificacion` | Materia para la certificación 1Z0-136 que el curso no cubre o cubre por encima: Coherence, JMS avanzado, migración de servicios, WLDF, OCI… |

Este manual no repite el de certificación: cuando un tema continúa allí, se indica en un recuadro de referencias. Los nombres de recursos, servidores y máquinas de los ejemplos son los del laboratorio del curso: dominio `curso`, servidores `servidor1` y `servidor2` en el clúster `cluster1`, máquinas `maquina-0` y `maquina-1`.

# 1. Del servidor web al servidor de aplicaciones

## 1.1. Por qué existe el modelo cliente-servidor

Las primeras aplicaciones de empresa se ejecutaban enteras en el puesto del usuario. Ese modelo tenía problemas de operación difíciles de resolver:

- **Distribución**: cada nueva versión había que instalarla en todos los puestos.
- **Control de versiones en producción**: no había forma de saber qué versión tenía cada usuario.
- **Escalabilidad**: el límite era el equipo de cada usuario.
- **Recuperación ante fallos**: si se perdía un puesto, se perdían sus datos.
- **Datos compartidos**: varios usuarios no podían trabajar sobre la misma información.

La respuesta fue partir la aplicación en dos: un **cliente**, que se ejecuta en el puesto del usuario, y un **servidor**, que se ejecuta en una máquina central y guarda los datos. El primer modelo fue el de aplicaciones de escritorio que se conectaban a una base de datos remota.

Pero partir la aplicación obliga a que las dos partes se entiendan. Hace falta definir:

- un **lenguaje** en el que se expresa la información que viaja, y
- un **protocolo** que dice cómo y cuándo se intercambia.

Al principio cada fabricante inventaba los suyos, y eso encarecía cada desarrollo.

## 1.2. La web: un lenguaje y un protocolo comunes

Entre 1989 y 1991, en el CERN, Tim Berners-Lee definió la **World Wide Web**, un servicio que funciona sobre Internet y que estandariza las dos piezas que faltaban:

- **HTML** (*HyperText Markup Language*): el lenguaje de los documentos.
- **HTTP** (*HyperText Transfer Protocol*): el protocolo para pedirlos y servirlos.

HTTP es un protocolo **síncrono** y **unidireccional**: el cliente envía una petición y espera la respuesta antes de continuar, y la comunicación siempre la inicia el cliente. El servidor nunca habla primero.

```
Cliente ── petición HTTP ──▶ Servidor
Cliente ◀── respuesta HTTP ── Servidor
```

Con la web aparecen dos programas estándar: el **navegador**, que es un cliente HTTP capaz de pintar HTML, y el **servidor web**, que atiende peticiones HTTP y devuelve documentos. El ahorro es enorme:

| Antes había que desarrollar… | Con la web |
|---|---|
| El cliente | El navegador |
| El servidor | Un servidor web, más el desarrollo propio |
| Un lenguaje de comunicación | HTML |
| Un protocolo de comunicación | HTTP |

> ℹ️ HTTP no es el único protocolo de la web. WebSocket, por ejemplo, es asíncrono y bidireccional: una vez abierta la conexión, el servidor también puede enviar datos por iniciativa propia.

## 1.3. El servidor web: ficheros en una carpeta

Un servidor web tradicional —Apache HTTP Server, nginx, o Oracle HTTP Server (OHS), que es un Apache httpd adaptado por Oracle— hace una sola cosa: traducir la ruta de la URL a un fichero dentro de una carpeta, la **raíz de documentos** (*DocumentRoot*), y devolverlo.

```
URL:            http://mi-servidor:80/informacion/index.html
Ruta:                                /informacion/index.html
DocumentRoot:   /var/www/html
Fichero:        /var/www/html/informacion/index.html  ──▶ se devuelve tal cual
```

La ruta de la URL es una ruta de sistema de ficheros: empieza en la raíz (`/`) y separa carpetas con `/`, como en Unix y Linux.

El problema es que esos documentos son **estáticos**: los escribe una persona y el servidor devuelve lo mismo a todos los clientes.

## 1.4. Contenido dinámico y servidores de aplicaciones

El siguiente paso fue que el HTML lo generara un **programa** en el momento de la petición, con los datos de ese usuario. La ruta de la URL deja de señalar un fichero y pasa a identificar un programa: el servidor tiene que ejecutarlo, recoger lo que produce y devolverlo como si fuera un documento.

Esos programas se escriben en lenguajes distintos, y para cada lenguaje surgió su servidor de aplicaciones:

| Lenguaje | Servidores de aplicaciones habituales |
|---|---|
| Java | Tomcat, Jetty, WebLogic, WildFly / JBoss EAP, GlassFish, WebSphere / Open Liberty |
| .NET | IIS, Kestrel |
| Python | Gunicorn, uWSGI (con *frameworks* como Django o Flask) |
| JavaScript | Node.js (con *frameworks* como Express) |
| PHP | PHP-FPM detrás de Apache o nginx |

En Java, los programas que generan la respuesta son los **servlets** (y las páginas JSP, que se compilan a servlets). Un servidor de aplicaciones Java es, en esencia, un servidor web que, en lugar de buscar un fichero, invoca un servlet.

```
Cliente ── petición (URL que identifica un programa) ──▶ Servidor de aplicaciones Java
                                                          └─▶ servlet ─▶ HTML generado
Cliente ◀────────────────────── respuesta ───────────────┘
```

## 1.5. Lo que el servidor de aplicaciones hace por las aplicaciones

Con el tiempo se vio que casi todos esos programas necesitaban lo mismo: conectarse a una base de datos, enviar mensajes a otros sistemas, recordar quién es cada usuario, comprobar sus permisos, coordinar transacciones. Esa funcionalidad común pasó al servidor de aplicaciones, por dos motivos:

1. **Reutilización.** Si todas las aplicaciones lo necesitan, es mejor resolverlo una vez, en un sitio común, que programarlo en cada una.
2. **Es su sitio natural, porque es de operaciones.** El código de la aplicación es responsabilidad de desarrollo; el servidor de aplicaciones, de sistemas. Y quien monta la base de datos o el sistema de mensajería, quien conoce sus direcciones y custodia sus credenciales, es sistemas.

| Necesidad | Quién la declara | Quién la proporciona |
|---|---|---|
| Acceso a una base de datos | Desarrollo | Sistemas, con un origen de datos en el servidor |
| Acceso a una cola de mensajes | Desarrollo | Sistemas, con recursos JMS |
| Usuarios y permisos | Desarrollo (qué roles hay y qué protegen) | Sistemas y seguridad (quién tiene cada rol) |
| Sesión de usuario | Desarrollo (la usa) | El servidor (la guarda y, en un clúster, la replica) |

Esta es la era de los grandes servidores de aplicaciones Java: WebLogic, JBoss, GlassFish, WebSphere.

## 1.6. JNDI: el contrato entre desarrollo y sistemas

Si desarrollo pide «la base de datos de clientes» y sistemas configura «el Oracle de producción», hace falta un nombre común para referirse a lo mismo. Ese es el papel de **JNDI** (*Java Naming and Directory Interface*): un directorio de nombres lógicos.

- Desarrollo escribe en el código un **nombre lógico**, por ejemplo `jdbc/cursoDS`, y nunca una dirección, un usuario o una contraseña.
- Sistemas crea en el servidor un recurso con ese nombre JNDI, que apunta a la base de datos real con sus credenciales.

El mismo binario de la aplicación funciona así en desarrollo, en preproducción y en producción: lo único que cambia es a qué apunta el nombre en cada entorno.

Ejemplo: la aplicación de prueba del curso declara cuatro dependencias, que son exactamente lo que el administrador tiene que crear para que funcione: el origen de datos `jdbc/cursoDS`, la fábrica de conexiones `jms/cursoCF`, la cola `jms/cursoCola` y los grupos `CursoAdmins` y `CursoConsulta`.

## 1.7. Servidores ligeros y servidores empresariales

Jakarta EE (capítulo 2) define también qué tiene que ofrecer un servidor de aplicaciones, y distingue dos clases:

| Clase | Qué incluye | Ejemplos |
|---|---|---|
| Contenedor web, o servidor ligero | Servlets, JSP, WebSocket y poco más (o el *Web Profile*) | Tomcat, Jetty |
| Servidor empresarial completo (*Platform*) | Además: EJB, JMS, transacciones distribuidas, conectores, clúster, administración centralizada | WebLogic, WildFly / JBoss EAP, GlassFish, WebSphere |

Durante años lo normal fue el servidor empresarial. Hoy predominan los ligeros, por dos cambios que se explican en el capítulo 3: las aplicaciones han dejado de guardar estado en el servidor, y Kubernetes ofrece de forma genérica mucho de lo que antes solo daba el servidor empresarial (balanceo, reinicio automático, escalado). Spring Boot, por ejemplo, empaqueta la aplicación con un Tomcat embebido.

WebLogic sigue siendo muy habitual en empresas con aplicaciones críticas construidas en la época anterior, y por eso su administración sigue siendo necesaria.

# 2. Java y Jakarta EE

## 2.1. Java: un lenguaje y una plataforma

«Java» designa dos cosas distintas:

- **Un lenguaje de programación.**
- **Una plataforma de ejecución**, la máquina virtual de Java (JVM), que ejecuta *bytecode*. Esto es lo que se instala en un servidor.

El compilador transforma el código fuente en *bytecode* (ficheros `.class`), y la JVM lo ejecuta. Otros lenguajes compilan también a *bytecode* y corren sobre la misma JVM:

```
.java  ── javac   ──▶ .class (bytecode) ──▶ JVM
.kt    ── kotlinc ──▶ .class (bytecode) ──▶ JVM
.scala ── scalac  ──▶ .class (bytecode) ──▶ JVM
```

Como lenguaje, Java fue en los años 2000 la opción por defecto para casi todo: web, móviles, escritorio, dispositivos embebidos. Hoy comparte espacio con muchos otros (Python, JavaScript y TypeScript, Kotlin, Swift, C#…), pero sigue dominando en el *backend* empresarial, sobre todo con Spring Boot.

### JDK y JRE

Hasta Java 8 se distribuían dos paquetes: el **JRE**, solo para ejecutar, y el **JDK**, que añade compilador, depurador y herramientas de diagnóstico. Desde Java 11 los fabricantes principales solo publican el JDK.

Los servidores de aplicaciones siempre han necesitado el JDK, no el JRE: las páginas JSP se compilan en el servidor la primera vez que se piden, y para eso hace falta el compilador. Además, el JDK trae las herramientas de diagnóstico que se usan en el capítulo 12 (`jps`, `jcmd`, `jstat`).

## 2.2. Versiones de Java

| Periodo | Versiones | Ritmo |
|---|---|---|
| 1996–2006 | 1.0 a 1.6 | Una versión cada dos años, aproximadamente |
| 2010 | — | Oracle compra Sun Microsystems |
| 2011–2017 | 1.7 (2011), 1.8 (2014), 9 (2017) | Tres versiones en siete años |
| Desde 2018 | 10, 11, 12… hasta 27 (septiembre de 2026) | Una versión cada seis meses |

Desde 2018 sale una versión cada seis meses, y algunas son **LTS** (*Long Term Support*), con años de soporte. Son las que se usan en servidores: **8, 11, 17, 21 y 25**. Desde Java 17, hay una LTS cada dos años.

En 2019 Oracle dejó de publicar actualizaciones gratuitas de Java 8 para uso comercial. Desde entonces conviven el Oracle JDK, con unas condiciones de licencia que han cambiado varias veces, y numerosas distribuciones de OpenJDK: Eclipse Temurin (antes AdoptOpenJDK), Amazon Corretto, Azul Zulu, la de Red Hat o la de Microsoft. Para WebLogic, el JDK que se use tiene que estar en la matriz de certificación de Oracle.

## 2.3. De J2EE a Jakarta EE

Java EE es la colección de estándares para desarrollar aplicaciones empresariales en Java: servlets, JSP, EJB, JMS (mensajería), JTA (transacciones), JPA (persistencia)… Algunas piezas que se suelen asociar a ella, como JDBC o JNDI, pertenecen en realidad a Java SE, la plataforma base, y Java EE las usa.

El nombre ha cambiado varias veces:

| Nombre | Desde | Hito |
|---|---|---|
| J2EE (*Java 2 Enterprise Edition*) | 1999 | Primera versión |
| Java EE | 2006 (Java EE 5) | Se abandona el «2» |
| Jakarta EE 8 | 2019 | Oracle cede Java EE a la Fundación Eclipse en 2017; mismo contenido que Java EE 8 |
| Jakarta EE 9 / 9.1 | 2020 / 2021 | **Cambio de espacio de nombres: `javax.*` pasa a `jakarta.*`** |
| Jakarta EE 10 y 11 | 2022 y 2025 | Evolución ya bajo `jakarta.*` |

WebLogic 15.1.1 implementa **Jakarta EE 9.1**.

## 2.4. Los dos saltos que rompen aplicaciones

Al pasar aplicaciones de WebLogic 12 a 15 aparecen dos problemas distintos, cada uno ligado a un cambio de versión:

| Versión de WebLogic | Java | Plataforma empresarial | Problema que aparece |
|---|---|---|---|
| 12.2.1.x | 8 | Java EE 7 | — |
| 14.1.1 | 8 u 11 | Java EE 8 | Al pasar a Java 11: módulos retirados del JDK y APIs internas encapsuladas |
| 14.1.2 | 17 o 21 | Jakarta EE 8 (todavía `javax`) | El anterior, ya obligatorio |
| 15.1.1 | 17 o 21 | Jakarta EE 9.1 | **`javax.*` → `jakarta.*`** |

### El cambio de `javax` a `jakarta`

Desde Jakarta EE 9, todas las APIs empresariales cambiaron de paquete:

```java
import javax.servlet.http.HttpServlet;     // Java EE 8 / Jakarta EE 8: WebLogic 12 y 14
import jakarta.servlet.http.HttpServlet;   // Jakarta EE 9 y posteriores: WebLogic 15
```

Una aplicación compilada contra `javax.servlet` no funciona en WebLogic 15 aunque su código no tenga ningún error: el servidor ya no ofrece esas clases. Hay que cambiar el código, actualizar las librerías que dependan de `javax` y recompilar. No basta con buscar y reemplazar: los paquetes de Java SE que empiezan por `javax`, como `javax.sql`, `javax.naming` o `javax.crypto`, **no** cambian.

Práctica: Laboratorio 5 — se despliega en WebLogic 15 la versión `javax` de la aplicación del curso, se observa el fallo y se compara con la versión `jakarta`.

### Módulos de Java (proyecto Jigsaw)

Java 9 dividió la plataforma en **módulos**. Desde entonces:

- Se puede elegir con qué módulos arranca la JVM, aunque en servidores es raro hacerlo.
- Java 11 **retiró** del JDK varios módulos que eran en realidad tecnologías empresariales (JAXB, JAX-WS, CORBA, JavaBeans Activation). Las aplicaciones que los usaban tienen que incluirlos como librerías.
- Las clases internas del JDK, como las de `sun.*`, quedan **encapsuladas**. Desde Java 17 su uso está bloqueado salvo que se abra de forma explícita.

Cuando una aplicación antigua depende de esas clases, la salida habitual tiene tres pasos:

1. Abrir temporalmente lo que necesita, con opciones de arranque de la JVM como `--add-opens`, `--add-exports` o `--add-modules`.
2. Cambiar el código para que deje de depender de ello: si el JDK lo cerró, es porque no era seguro o no era público.
3. Quitar las opciones del paso 1.

## 2.5. Versionado semántico

Muchos productos numeran sus versiones con el **versionado semántico** (*semver*): `MAYOR.MENOR.PARCHE`.

```
  15 . 1 . 1
  │    │   └─ parche: corrige errores; no cambia funcionalidad
  │    └───── menor:  añade funcionalidad compatible con la anterior
  └────────── mayor:  cambios incompatibles (breaking changes)
```

Un cambio de versión mayor —WebLogic 14 a 15, Oracle Database 11 a 12— significa, con alta probabilidad, que hay que tocar código o configuración.

> ⚠️ WebLogic no sigue *semver* al pie de la letra. La 14.1.2 es «menor» respecto a la 14.1.1, pero eliminó la consola clásica y exige Java 17. Antes de cualquier actualización, lea las notas de la versión, aunque el número sugiera un cambio pequeño.

Referencias: manual de certificación, capítulo 2 (evolución detallada de 12c a 26 y estrategia de actualización).

# 3. Qué exige un entorno de producción

## 3.1. Tres exigencias

Un entorno de producción no es solo «donde corre la aplicación». Se le exigen tres cosas:

- **Alta disponibilidad**: garantizar un tiempo de servicio pactado, normalmente por contrato.
- **Escalabilidad**: ajustar los recursos a la carga de cada momento.
- **Recuperación ante fallos**: restaurar el servicio rápidamente cuando algo se rompe.

Los servidores empresariales como WebLogic nacieron para cubrir estas tres exigencias. Hoy Kubernetes las cubre de forma genérica para cualquier aplicación, y eso explica buena parte de la evolución del sector.

## 3.2. Disponibilidad: los «nueves»

La disponibilidad se expresa en porcentaje de tiempo de servicio, y se habla de ella por el número de nueves:

| Disponibilidad | Tiempo sin servicio admitido al año | Ejemplo orientativo |
|---|---|---|
| 90 % | 36,5 días | — |
| 99 % | 3,65 días | La web de un comercio de barrio |
| 99,9 % | 8,76 horas | Una cadena de supermercados |
| 99,99 % | 52,56 minutos | Un hospital |

Cada nueve adicional multiplica el coste. La disponibilidad es un compromiso de esfuerzo, no una garantía: se prepara el sistema para ofrecerla, sobre todo mediante **redundancia** —varias copias de cada pieza—, y se mide después.

## 3.3. Escalabilidad: vertical y horizontal

No todas las aplicaciones crecen igual:

| Perfil | Evolución de usuarios | Qué necesita |
|---|---|---|
| Aplicación departamental | 100 → 102 → 98 | Nada: no necesita escalar |
| Aplicación que gana uso poco a poco | 100 → 1.000 → 10.000, en meses | **Escalado vertical** (más máquina) y, al llegar al límite, unas pocas máquinas más |
| Servicio en Internet | 100 → 1.000.000 → 0 → 10.000.000, en días | **Escalado horizontal** elástico: más o menos máquinas según la hora |

El tercer caso es el habitual hoy: venta de entradas, *Black Friday*, una web de comida a domicilio que pasa de cuatro pedidos a media mañana a cientos de miles durante un partido. Si se dimensiona para el valle, se pierden ventas en el pico; si se dimensiona para el pico, se paga infraestructura ociosa casi todo el tiempo.

WebLogic está pensado para el segundo caso: una aplicación crítica sobre un clúster estable de unas pocas máquinas en activo/activo. La elasticidad del tercer caso la resuelven la nube y Kubernetes. WebLogic 15 ha hecho un esfuerzo por integrarse bien con Kubernetes (WebLogic Kubernetes Operator).

## 3.4. La sesión: aplicaciones con estado

Cuando el servidor genera el HTML, necesita recordar cosas de cada usuario entre una petición y la siguiente: quién ha iniciado sesión, qué filtros aplicó en una búsqueda para volver a mostrarlos al regresar al listado… Ese almacén es la **sesión**.

Una sesión es una tabla clave–valor, una por cada usuario conectado (en realidad, una por cada navegador: el mismo usuario en dos dispositivos tiene dos sesiones):

| Clave | Valor |
|---|---|
| `usuario` | `ivan` |
| `filtro_estado` | `cancelados` |

En Java, la sesión es el objeto `HttpSession` de la especificación de servlets. Una aplicación que lo usa es una aplicación **con estado** (*stateful*). La sesión se guarda en la memoria RAM del servidor, y eso tiene dos problemas que nunca se han resuelto del todo:

- **Memoria.** Con 2.000 usuarios conectados hay 2.000 tablas en memoria. Hay que dimensionar para un número de usuarios simultáneos y borrar sesiones en algún momento: cuando el usuario cierra sesión (cosa que casi nadie hace) o al cabo de un tiempo de inactividad. El tiempo es siempre un compromiso: demasiado corto y el usuario que vuelve a los pocos minutos lo ha perdido todo; demasiado largo y se guarda memoria para quien no va a volver. En WebLogic, si la aplicación no fija otro valor, la sesión caduca a los 3.600 segundos.
- **Alta disponibilidad.** Si la sesión vive en la memoria de un servidor y ese servidor cae, la sesión se pierde. El capítulo 11 explica cómo lo resuelve WebLogic.

## 3.5. El paso a aplicaciones sin estado

Hoy el navegador ya no es el único cliente, ni siquiera el principal: hay aplicaciones nativas de móvil y de escritorio, asistentes de voz, otros sistemas. Ninguno de ellos quiere HTML, que describe cómo pintar un documento en pantalla; quieren **datos**. Por eso las aplicaciones actuales devuelven **JSON**, y cada cliente decide cómo presentarlo. En el navegador, el HTML lo genera un programa JavaScript (Angular, React, Vue…) que corre en el propio navegador.

Las consecuencias para la operación son grandes:

- **El estado pasa al cliente.** Si el servidor no genera la página, no necesita recordar al usuario. El cliente —un móvil con 8 GB de RAM— guarda su propio estado sin problemas.
- **El servidor es más ligero y más fácil de escalar**: cualquier instancia puede atender cualquier petición.
- **Los mismos datos sirven a todos los clientes**: web, móvil, voz.

Regla práctica: una aplicación que genera HTML en el servidor es, casi siempre, una aplicación con estado; una que devuelve JSON suele ser sin estado. Las herramientas de WebLogic para gestionar sesiones (replicación, persistencia, Coherence) siguen siendo imprescindibles para las aplicaciones existentes, que son muchas, aunque las nuevas ya no las necesiten.

# 4. Arquitectura de un dominio WebLogic

## 4.1. Las piezas

| Pieza | Qué es |
|---|---|
| **Dominio** | La unidad de administración: un conjunto de servidores y recursos con una configuración común, guardada en un fichero, `config.xml` |
| **Servidor de administración** (*AdminServer*) | Un servidor especial, uno por dominio, que guarda la configuración y la reparte |
| **Servidor gestionado** (*Managed Server*) | Una instancia de WebLogic en ejecución —un proceso Java, una JVM— donde se ejecutan las aplicaciones |
| **Máquina** (*Machine*) | La representación, dentro del dominio, de un equipo o entorno (físico, virtual o un contenedor) donde corren servidores |
| **Clúster** | Un grupo de servidores gestionados que ejecutan las mismas aplicaciones para dar alta disponibilidad y escalabilidad |
| **Node Manager** | Un proceso auxiliar, uno por máquina, que arranca, para y vigila los servidores de esa máquina |

### El servidor de administración

- Guarda la configuración del dominio y la mantiene sincronizada en todos los servidores gestionados.
- Todos los cambios de configuración pasan por él. A él se conectan la Remote Console, WLST, WDT y la API REST.
- **No se despliegan aplicaciones en él.** Es un servidor de gestión, no de servicio.
- Cuando un servidor gestionado arranca, lo primero que hace es registrarse ante el servidor de administración, que desde ese momento puede operar sobre él.

**¿Es imprescindible que esté arrancado?** No para dar servicio. Si cae, los servidores gestionados siguen funcionando y atendiendo peticiones; lo que se pierde es la capacidad de administrar el dominio hasta que vuelva. Un servidor gestionado puede incluso arrancar sin él, con la última copia de la configuración (modo MSI, *Managed Server Independence*).

### Node Manager

Node Manager no es obligatorio, pero en producción se monta siempre. Se instala uno por máquina, y un solo Node Manager puede atender a servidores de varios dominios. Permite:

- **Arrancar** servidores gestionados de forma remota, desde la consola o desde WLST.
- **Parar a la fuerza** un servidor que no responde. Sin Node Manager también se puede parar un servidor de forma remota, pero solo si está vivo y responde.
- **Vigilar** los servidores y reiniciarlos automáticamente si se caen.

Sin Node Manager, los servidores se arrancan en su propia máquina con los *scripts* del dominio.

## 4.2. Cómo se reparten por las máquinas

```
MÁQUINA 1
    Node Manager 1      proceso Java muy ligero
    AdminServer         proceso Java ligero; sin aplicaciones
    Servidor gestionado 1   proceso Java pesado
        app1
MÁQUINA 2
    Node Manager 2
    Servidor gestionado 2
        app2
MÁQUINA 3
    Node Manager 3
    Servidor gestionado 3
        app2
    Servidor gestionado 4
        app1, app2
```

Ideas clave:

- **Un servidor es una JVM.** Tiene su propia memoria, sus propios hilos y sus propios registros. La memoria se configura servidor a servidor, y lo que más interesa controlar es el *heap* de los servidores gestionados.
- **Un clúster no es un grupo de máquinas**, sino un grupo de servidores (instancias). Sus miembros pueden estar en la misma máquina o en varias.
- **En una máquina puede haber servidores de varios dominios**, y cada dominio tendrá allí su propia copia de su `config.xml`.
- **La máquina de WebLogic no es el equipo físico.** En el laboratorio, `maquina-0` y `maquina-1` son contenedores que corren sobre un clúster de Kubernetes de cinco nodos físicos (capítulo 15).

## 4.3. Quién habla con quién

Las operaciones de configuración y las operaciones sobre un servidor vivo las ejecuta el servidor de administración directamente. Arrancar un servidor parado, o matar uno que no responde, requiere a Node Manager:

```
Remote Console ──REST──▶ AdminServer ──────────────▶ servidor gestionado
                                         cambiar configuración, parar de forma ordenada,
                                         consultar estado y registros

Remote Console ──REST──▶ AdminServer ──▶ Node Manager ──▶ servidor gestionado
                                         arrancar, matar si no responde
```

Así ocurre al arrancar `servidor1` desde la consola:

1. Se pulsa *Arrancar* en la Remote Console.
2. La Remote Console lo pide al AdminServer por la API REST.
3. El AdminServer lo pide al Node Manager de la máquina del servidor (`maquina-0`).
4. Node Manager lanza la JVM del servidor —por defecto, con el *script* `startWebLogic.sh` del dominio— y confirma al AdminServer.
5. El servidor arranca y se registra ante el AdminServer.

Práctica: Laboratorio 1 — explorar la instalación y arrancar el AdminServer, Node Manager y `servidor1`.

## 4.4. Puertos

Los puertos por defecto de WebLogic, y los que usa el curso:

| Proceso | HTTP | HTTPS | Administración |
|---|---|---|---|
| AdminServer | 7001 | 7002 | 9002 |
| Servidores gestionados (en el curso) | 8001 | 8002 | — |
| Node Manager | 5556 | — | — |

El puerto de administración (9002) solo existe si se activa el puerto de administración del dominio. En ese caso, todo el tráfico de gestión pasa por él, cifrado, y deja de aceptarse por los puertos normales. En modo de producción seguro, que es el valor por defecto en producción desde la 14.1.2, queda activado.

# 5. La instalación en disco

## 5.1. Dos carpetas, dos responsabilidades

Una instalación de WebLogic separa los **programas** de la **configuración**:

| Carpeta | Qué contiene | En el laboratorio |
|---|---|---|
| `ORACLE_HOME` | Los binarios de WebLogic y sus herramientas. Se instala una vez | `/u01/oracle` |
| `DOMAIN_HOME` | La configuración y el estado de **un** dominio. Hay uno por dominio | `/u01/oracle/user_projects/domains/curso` |

Esta separación permite dos cosas:

- **Parchear** los binarios (con OPatch, sobre el `ORACLE_HOME`) sin tocar la configuración de los dominios.
- Tener **varios dominios** independientes sobre la misma instalación.

## 5.2. El ORACLE_HOME

```
/u01/oracle                         ORACLE_HOME
├── wlserver/                       el servidor WebLogic
├── coherence/                      Oracle Coherence
├── oracle_common/
│   └── common/bin/
│       ├── wlst.sh                 intérprete de WLST
│       ├── pack.sh, unpack.sh      copiar un dominio a otra máquina
│       └── config.sh               asistente de configuración
├── OPatch/                         herramienta de parches
└── inventory/                      inventario de productos instalados
```

## 5.3. El DOMAIN_HOME

```
domains/curso                       DOMAIN_HOME
├── config/
│   ├── config.xml                  la configuración del dominio
│   ├── jdbc/                       un XML por cada origen de datos
│   └── jms/                        un XML por cada módulo JMS
├── bin/
│   ├── startWebLogic.sh            arranca el AdminServer
│   ├── startManagedWebLogic.sh     arranca un servidor gestionado
│   ├── stopWebLogic.sh, stopManagedWebLogic.sh
│   ├── startNodeManager.sh         arranca el Node Manager del dominio
│   └── setDomainEnv.sh             variables comunes a todos los anteriores
├── lib/                            librerías comunes a todo el dominio (drivers JDBC)
├── nodemanager/                    configuración del Node Manager del dominio
├── security/                       claves del dominio
└── servers/
    └── servidor1/                  uno por cada servidor que corre en esta máquina
        ├── logs/                   registros del servidor
        ├── security/boot.properties   credenciales para arrancar sin preguntar
        └── stage/                  copia local de las aplicaciones desplegadas
```

Node Manager puede configurarse **por dominio**, con su configuración dentro del `DOMAIN_HOME` (como en el laboratorio), o **por máquina**, compartido entre todos los dominios de esa máquina y con la configuración fuera de ellos.

## 5.4. config.xml: una configuración, muchas copias

Toda la configuración de un dominio vive en `config/config.xml` y en los ficheros que este referencia. Hay una copia en **cada máquina** con servidores del dominio, y todas tienen que ser iguales.

Cuando un cambio se hace a través del servidor de administración, este lo propaga a todas las copias de forma automática. «A través del servidor de administración» no significa «con la consola»: WLST, WDT y la API REST también hablan con él. Lo que nunca debe hacerse es editar a mano el `config.xml` de un dominio en marcha.

## 5.5. Versionar la configuración

Antes de cualquier cambio en el dominio conviene guardar una copia de la configuración. Pero una copia de seguridad responde mal a las preguntas que importan cuando algo falla: ¿qué cambió exactamente?, ¿quién lo cambió?, ¿cómo se deshace solo ese cambio? Para eso está el **control de versiones**.

Poner la carpeta `config/` del dominio en un repositorio Git permite:

- tener el historial completo de cambios,
- ver la diferencia exacta entre dos momentos (`git diff`),
- deshacer un paquete de cambios concreto,
- no ensuciar el dominio con copias `config.xml.bak`, `config.xml.antiguo`…

```bash
cd $DOMAIN_HOME/config
git init
git add config.xml jdbc jms
git commit -m "Estado inicial del dominio curso"
# … cambio desde la consola …
git diff                   # qué ha cambiado exactamente
git commit -am "Origen de datos cursoDS"
```

> ⚠️ No suba a un repositorio compartido los ficheros de `security/` ni los `boot.properties`: aunque las contraseñas van cifradas, la clave para descifrarlas está en `security/SerializedSystemIni.dat`. Quien tenga las dos cosas tiene las credenciales.

Si el dominio se gestiona con WDT (capítulo 6), lo que se versiona es el modelo YAML que lo describe, que es todavía mejor: es más corto, se lee mejor y se puede reaplicar.

Práctica: Laboratorio 8 — copia de seguridad y recuperación de la configuración.

# 6. Herramientas de administración

## 6.1. De la consola clásica a la Remote Console

| Versión | Qué cambia |
|---|---|
| Hasta 14.1.1 | La consola de administración clásica (`/console`) viene integrada en el AdminServer |
| 12.2.1 | Aparece una **API REST** completa de administración: todo lo que hace la consola se puede hacer por HTTP desde cualquier programa |
| Hacia 2020 | Aparece la **WebLogic Remote Console**, una aplicación de escritorio que administra el dominio a través de esa API REST. Convive con la consola clásica |
| 14.1.2 | **Desaparece la consola clásica** |
| 15.1.1 | La Remote Console viene también como aplicación web alojada en el propio dominio (`/rconsole`), pero **no viene desplegada** |

La consola clásica arrastraba problemas de seguridad graves, y adaptarla a Jakarta EE 9 exigía reescribir buena parte de ella. Oracle optó por retirarla y poner, en su lugar, una interfaz web que es solo una fachada de la API REST.

En el laboratorio, la Remote Console se despliega una vez por dominio, con el AdminServer arrancado:

```bash
wlst.sh $ORACLE_HOME/wlserver/server/bin/remote_console_deployment.py \
    t3://maquina-0.maquinas:7001 weblogic
```

Referencias: guía de la Remote Console del curso (`notas/Guia_Remote_Console_Entorno`), que recorre pantalla a pantalla el árbol de edición *Entorno*.

## 6.2. Todo es un MBean

Dentro de WebLogic, cada elemento gestionable —el dominio, cada servidor, cada origen de datos, cada aplicación— es un **MBean** (*Managed Bean*): un objeto Java que expone atributos que se pueden leer o cambiar, y operaciones que se pueden invocar. Los MBean se organizan en árboles:

| Árbol | Qué contiene |
|---|---|
| `edit` | La configuración que se está editando, antes de activarla |
| `domainConfig` / `serverConfig` | La configuración activa, de solo lectura |
| `domainRuntime` / `serverRuntime` | El estado en ejecución: servidores arrancados, conexiones en uso, hilos… |

Todas las herramientas de administración son formas distintas de llegar a los mismos MBean:

- La **API REST** los publica como recursos HTTP.
- **WLST** los recorre como si fueran carpetas, con `cd()` y `ls()`.
- La **Remote Console** los muestra como formularios.

Por ejemplo, para consultar el estado del origen de datos `cursoDS` en `servidor1`:

```bash
curl -s -u "weblogic:$CLAVE" \
  "http://maquina-0.maquinas:7001/management/weblogic/latest/domainRuntime/serverRuntimes/servidor1/JDBCServiceRuntime/JDBCDataSourceRuntimeMBeans/cursoDS?links=none&fields=name,state,currCapacity"
```

La Remote Console hace exactamente estas peticiones y convierte la respuesta en HTML.

## 6.3. Por qué no la consola

La consola es cómoda para explorar y para aprender, pero tiene un problema de fondo: **requiere a una persona pulsando botones**. Eso implica que:

- no se puede automatizar;
- hacen falta muchas personas;
- las personas se equivocan;
- dos personas hacen la misma tarea de forma distinta, y la configuración de los entornos diverge.

Un *script*, en cambio, se puede repetir, hace lo mismo cada vez, se puede revisar antes de ejecutarlo y se guarda en un repositorio. En Kubernetes esto deja de ser una recomendación: todo tiene que estar automatizado.

## 6.4. WLST

**WLST** (*WebLogic Scripting Tool*) ejecuta *scripts* escritos en **Jython**: Python que corre sobre la JVM y que puede usar clases Java. En la práctica se escribe Python, con sintaxis de Python 2.7, y solo excepcionalmente algo de Java.

WLST trabaja de dos formas:

| Modo | Cuándo | Ejemplo |
|---|---|---|
| **Offline** | Sin servidor arrancado: lee y escribe los ficheros del dominio | Crear el dominio a partir de una plantilla (`crear-dominio.py` del laboratorio) |
| **Online** | Conectado a un servidor en marcha | Arrancar servidores, consultar su estado, cambiar la configuración |

```python
connect('weblogic', clave, 't3://maquina-0.maquinas:7001')
domainRuntime()
for s in cmo.getServerRuntimes():
    print s.getName(), s.getState()
disconnect()
```

Las versiones anteriores de la consola clásica podían grabar las acciones del usuario y generar el *script* WLST equivalente. Hoy, cualquier asistente de inteligencia artificial escribe esos *scripts* sin dificultad, así que «no sé programar» ya no es motivo para no usar WLST.

## 6.5. WDT

**WDT** (*WebLogic Deploy Tooling*) describe un dominio en un fichero **YAML**: qué servidores, clústeres, máquinas, recursos y aplicaciones tiene. Por debajo, genera y ejecuta las operaciones WLST necesarias para que el dominio quede así.

```yaml
topology:
  Name: curso
  Cluster:
    cluster1:
      ClusterMessagingMode: unicast
  Server:
    servidor1:
      ListenPort: 8001
      Cluster: cluster1
resources:
  JDBCSystemResource:
    cursoDS:
      Target: cluster1
      JdbcResource:
        JDBCDataSourceParams:
          JNDIName: jdbc/cursoDS
```

| Herramienta WDT | Qué hace |
|---|---|
| `createDomain.sh` | Crea un dominio a partir del modelo |
| `updateDomain.sh` | Aplica el modelo a un dominio existente: añade y cambia, pero no borra lo que el modelo no menciona |
| `deployApps.sh` | Despliega las aplicaciones y recursos del modelo |
| `discoverDomain.sh` | Genera el modelo de un dominio que ya existe |
| `validateModel.sh` | Comprueba el modelo antes de aplicarlo |

WDT sirve para **configurar**, no para **operar**: no arranca ni para servidores, ni consulta su estado en tiempo real. Para eso sigue haciendo falta WLST.

Práctica: Laboratorio 9 — sacar el modelo del dominio del curso con `discoverDomain` y aplicar cambios con WDT.

## 6.6. Imperativo y declarativo

La diferencia entre WLST y WDT no es de sintaxis, sino de **paradigma**: la forma de expresar lo que se quiere.

Una orden **imperativa** dice qué hacer:

*«Felipe, pon una silla debajo de la ventana.»*

Y si debajo de la ventana ya hay algo, o no queda ninguna silla, hay que preverlo:

*«Felipe, si debajo de la ventana hay algo que no es una silla, quítalo. Si no hay ninguna silla, ve a la tienda y compra una. Después, pon la silla debajo de la ventana.»*

Una instrucción **declarativa** dice cómo tiene que quedar:

*«Felipe, debajo de la ventana tiene que haber una silla. Es tu responsabilidad.»*

Las dos son programas. Pero el imperativo obliga a pensar en todos los pasos y en todas las situaciones de partida posibles, y en ningún momento dice qué se quiere conseguir. El declarativo describe el **estado deseado** y delega en la herramienta cómo alcanzarlo: si ya hay una silla, no hace nada; si hay otra cosa, la quita; si no hay sillas, la consigue.

Por eso la industria se ha movido a herramientas declarativas: Kubernetes, Ansible, Terraform y, en WebLogic, WDT.

| | WLST | WDT |
|---|---|---|
| Paradigma | Imperativo | Declarativo |
| Lenguaje | Jython (Python) | YAML |
| Para qué | Operar: arrancar, parar, consultar, diagnosticar. También puede configurar | Configurar el dominio |
| Ejemplo | «Reinicia el servidor gestionado 4» | «Quiero un servidor gestionado con 8 GB de RAM y entre 10 y 400 hilos» |

Regla práctica: **lo que se pueda hacer con WDT, con WDT; lo demás, con WLST**.

### Idempotencia

Un programa es **idempotente** si ejecutarlo una vez o muchas deja el sistema en el mismo estado. Los lenguajes declarativos lo son por naturaleza: si el dominio ya tiene la silla, no hacen nada.

Un *script* imperativo que crea un dominio falla la segunda vez que se ejecuta, porque el dominio ya existe, salvo que se haya programado para comprobarlo todo antes. Esto es decisivo en contenedores, que se crean y destruyen continuamente (capítulo 7).

## 6.7. Infraestructura como código

**Infraestructura como código** (IaC) no es solo tener la infraestructura descrita en ficheros: es **tratarla como el código**, con control de versiones, revisiones y la posibilidad de volver atrás. A los desarrolladores se les exige desde hace décadas; a la infraestructura, casi nunca hasta hace pocos años.

Ejemplo: la versión 1.3.0 de una aplicación necesita una cola JMS nueva, y el administrador la crea en el dominio. La aplicación falla en producción y hay que volver a la 1.2.3. Volver atrás no es solo desplegar el WAR anterior, sino también deshacer los cambios del dominio. Si se hicieron a mano, ¿alguien los apuntó? ¿Y si quien los hizo está de vacaciones? Con el dominio descrito en un modelo WDT versionado en Git, la versión 1.2.3 de la aplicación va acompañada de la versión correspondiente del dominio, y volver atrás es aplicar la anterior.

# 7. Crear y arrancar un dominio

## 7.1. Formas de crear un dominio

Todo dominio nace de una **plantilla**: un JAR con la configuración de partida. La básica de Oracle (`wls.jar`) trae un AdminServer, un usuario administrador y nada más.

| Forma | Cómo | ¿Automatizable? |
|---|---|---|
| Asistente de configuración (`config.sh`) | Pantalla a pantalla, a mano o partiendo de una plantilla | No |
| WLST *offline* | Un *script* lee la plantilla, añade servidores, clústeres y máquinas, y escribe el dominio | Sí, pero no es idempotente |
| Plantilla propia (`pack` / `unpack`) | Se empaqueta un dominio existente y se reproduce en otro sitio | Sí |
| WDT | Un modelo YAML describe el dominio, y `createDomain.sh` lo crea | Sí, y es idempotente |

El asistente no deja rastro de lo que se hizo ni se puede repetir igual. En el laboratorio, el dominio se creó con WLST *offline* (`labs/recursos/crear-dominio.py`), y en el laboratorio 9 se describe con WDT.

### En contenedores

Con contenedores, la situación cambia:

- Las imágenes oficiales de Oracle pueden crear, al arrancar, un dominio básico con solo el AdminServer, que después se configura.
- La opción adecuada es un modelo **WDT**. Los contenedores se crean y se destruyen con mucha frecuencia —por escalado, o porque se «mueven» de un nodo a otro, que en realidad es destruirlos en uno y crearlos en otro—. Un *script* que crea el dominio en cada arranque solo funciona si es idempotente, y eso es lo que da WDT.

Un dominio, al final, son unas pocas carpetas, unos cuantos ficheros de configuración y los *scripts* de arranque. En un contenedor, esas carpetas no viven en el sistema de ficheros del contenedor, sino en un volumen externo montado en él (capítulo 15).

## 7.2. Extender el dominio a otra máquina

Para que un servidor gestionado corra en otra máquina, esa máquina necesita una copia del dominio. Se hace con `pack` y `unpack`:

```bash
# en maquina-0: empaquetar el dominio para servidores gestionados
pack.sh -domain=$DOMAIN_HOME -template=/tmp/curso-gestionado.jar \
        -template_name=curso -managed=true

# llevar el JAR a maquina-1 y, allí, desempaquetar
unpack.sh -domain=/u01/oracle/user_projects/domains/curso \
          -template=/tmp/curso-gestionado.jar
```

Con `-managed=true`, la plantilla lleva solo lo que necesita un servidor gestionado. Después se arranca el Node Manager de `maquina-1`, y desde la consola, `servidor2`.

Práctica: Laboratorio 4 — llevar el dominio a la segunda máquina con `pack` y `unpack`, y arrancar `servidor2`.

## 7.3. Arrancar los procesos

| Qué | Con *script*, en su máquina | Con Node Manager |
|---|---|---|
| AdminServer | `bin/startWebLogic.sh` | `nmStart('AdminServer')` desde WLST |
| Servidor gestionado | `bin/startManagedWebLogic.sh servidor1 t3://maquina-0.maquinas:7001` | Desde la consola, o `start('servidor1')` desde WLST |
| Node Manager | `bin/startNodeManager.sh` | — |

Para que un servidor arranque sin pedir usuario y contraseña, se guardan en `servers/<servidor>/security/boot.properties`. WebLogic las cifra la primera vez que arranca.

> ⚠️ En el terminal web del laboratorio, un proceso arrancado en primer plano muere al cerrar la pestaña. Arranque los servidores con Node Manager o con `nohup … &`.

## 7.4. Que arranque solo al encender la máquina

Arrancar a mano sirve para hoy, pero si la máquina se reinicia, todo queda parado.

**En máquinas físicas o virtuales**, Node Manager —y, a través de él, los servidores— se dan de alta como **servicio del sistema operativo**, para que arranquen con la máquina. En Linux, con una unidad de systemd. Por ejemplo, este es un esquema que debe adaptarse a cada instalación, no una unidad probada:

```ini
# /etc/systemd/system/weblogic-nodemanager.service
[Unit]
Description=Node Manager de WebLogic (dominio curso)
After=network-online.target

[Service]
User=oracle
ExecStart=/u01/oracle/user_projects/domains/curso/bin/startNodeManager.sh
ExecStop=/u01/oracle/user_projects/domains/curso/bin/stopNodeManager.sh
Restart=on-failure

[Install]
WantedBy=multi-user.target
```

Con el atributo *Auto Restart* activo en cada servidor y el estado guardado por Node Manager, los servidores que estaban arrancados vuelven a arrancar con él.

**En contenedores** no hay systemd. El arranque lo hace el *script* que la imagen define como proceso principal del contenedor (*entrypoint*), parecido a los antiguos *scripts* `init.d`. Y si el proceso muere, es Kubernetes quien recrea el contenedor.

Referencias: manual de certificación, capítulo 3 (Node Manager, arranque desatendido, MSI y estados del servidor).

# 8. Orígenes de datos JDBC

## 8.1. Qué es un origen de datos

Un **origen de datos** (*data source*) es un recurso del servidor que mantiene un **pool** de conexiones abiertas a una base de datos y lo publica con un nombre JNDI. La aplicación pide una conexión por ese nombre, la usa y la devuelve al pool, sin abrir ni cerrar conexiones reales y sin conocer la dirección ni las credenciales de la base de datos.

## 8.2. El driver JDBC

Para hablar con una base de datos, WebLogic necesita su **driver JDBC**: una librería Java específica de cada producto, y a veces de cada modo de uso.

- Las aplicaciones (WAR, EAR) llevan dentro sus propias librerías, pero el **driver no va en la aplicación**: lo gestiona el servidor, porque es el servidor quien abre las conexiones.
- El driver de Oracle Database viene ya con WebLogic. Los demás se copian en la carpeta **`lib/` del dominio**, por ejemplo: `postgresql-42.7.x.jar`, `mysql-connector-j-8.x.jar` o `mssql-jdbc-12.x.jre11.jar`.
- La carpeta `lib/` se lee al arrancar: **hay que reiniciar** los servidores para que reconozcan un driver nuevo.

¿Quién lo proporciona? Normalmente, el equipo de base de datos, no desarrollo: una instalación de Oracle Database trae varios drivers en `jdbc/lib`, y hay que elegir el adecuado para la versión de Java. Desarrollo sí debe indicar los requisitos, por ejemplo: «necesito un driver de Oracle que admita transacciones distribuidas».

### Transacciones distribuidas (XA)

Una aplicación puede necesitar que una misma operación afecte a varios sistemas —dos bases de datos, o una base de datos y una cola JMS— y que se confirme o se deshaga **en todos a la vez**, como una unidad. Eso es una **transacción distribuida**, y requiere un driver y un origen de datos **XA**. Solo desarrollo sabe si su aplicación lo necesita.

Referencias: manual de certificación, capítulo 6 (transacciones locales y globales, almacén del registro de transacciones).

## 8.3. Dar de alta un origen de datos

Se puede crear desde la Remote Console, con WLST o con WDT. En cualquier caso:

1. Guarde la configuración antes del cambio, o mejor, confírmela en Git (capítulo 5).
2. Copie el driver en `lib/` y reinicie los servidores. El AdminServer no se puede reiniciar desde la consola, porque es el proceso que la sirve.
3. Cree el origen de datos: nombre, nombre JNDI, driver, URL, usuario y contraseña.
4. Asígnele un **destino** (*target*): el clúster o los servidores donde se creará el pool.
5. Pruebe la conexión.

Práctica: Laboratorio 2 — instalar el driver de PostgreSQL y crear `cursoDS`.

## 8.4. El pool es por servidor

La capacidad máxima de un pool se configura una sola vez, en el origen de datos, pero **se aplica a cada servidor**: cada servidor de destino crea su propio pool, con su propio driver.

> ⚠️ Un origen de datos con un máximo de 100 conexiones, desplegado en un clúster de 4 servidores, puede llegar a abrir **400 conexiones** en la base de datos. Hágalo saber al administrador de la base de datos.

Para comprobarlo desde PostgreSQL:

```sql
SELECT client_addr, count(*)
FROM pg_stat_activity
WHERE usename = 'curso'
GROUP BY client_addr;
```

## 8.5. Dimensionar el pool

Cuantas más conexiones en paralelo, más consultas simultáneas y menos esperas en los hilos. Pero el límite **lo pone la base de datos**:

- En Oracle Database, en el modo habitual de servidor dedicado, **cada conexión es un proceso** del sistema operativo con su propia memoria privada (PGA), además de la memoria compartida por todos (SGA). Demasiadas conexiones agotan la memoria de la base de datos.
- Una base de datos suele dar servicio a **varias aplicaciones**, y sus conexiones máximas hay que repartirlas entre todos los pools de todos los servidores.

El tamaño del pool condiciona también cuántos hilos tiene sentido abrir en el servidor: si la base de datos no puede atender más de X consultas a la vez, abrir muchos más hilos solo gasta memoria (capítulo 13).

En la práctica, un estudio riguroso de dimensionamiento es caro, y se suele trabajar de forma reactiva: se parte de valores razonables, se observa en producción y se ajusta. Lo imprescindible es saber qué parámetro tocar ante cada síntoma y sobre qué más tendrá efecto.

## 8.6. Caché de sentencias

Antes de ejecutar una consulta, la base de datos la **analiza**, la valida y calcula un plan de ejecución. Para consultas sencillas y frecuentes, eso puede costar más que la ejecución misma.

Las **sentencias preparadas** (*prepared statements*) permiten analizar una consulta una vez y reutilizar el plan cambiando solo los parámetros:

```java
PreparedStatement ps = conexion.prepareStatement("SELECT * FROM usuarios WHERE id = ?");
ps.setInt(1, idUsuario);
ResultSet rs = ps.executeQuery();
```

En el origen de datos se configura el tamaño de la **caché de sentencias** (por defecto, 10 por conexión), para que cada conexión del pool conserve las sentencias preparadas más usadas.

> 💡 La caché de sentencias solo sirve si la aplicación usa sentencias preparadas. Si no las usa, el valor que se ponga no tiene ningún efecto. Es una decisión que se toma con desarrollo.

## 8.7. Perfilado para diagnóstico

Un origen de datos puede registrar información de diagnóstico sobre el uso de sus conexiones. Se activa con el **tipo de perfil**, que es una suma de indicadores:

| Perfil | Hexadecimal | Decimal |
|---|---|---|
| Ninguno (por defecto) | 0x000 | 0 |
| Uso de conexiones | 0x004 | 4 |
| Espera de reserva | 0x008 | 8 |
| Fuga de conexiones | 0x010 | 16 |
| Fallo de reserva | 0x020 | 32 |
| Entrada en caché de sentencias | 0x040 | 64 |
| Uso de sentencias | 0x080 | 128 |
| Último uso de la conexión | 0x100 | 256 |
| Uso multihilo | 0x200 | 512 |
| Uso de `unwrap` | 0x400 | 1024 |
| Fuga en transacción local | 0x800 | 2048 |
| Todos | 0xFFF | 4095 |

> ⚠️ En la Remote Console (pestaña *Diagnóstico* del origen de datos, campo *Tipo de perfil*) el valor se escribe en **hexadecimal**: `0x10` para la fuga de conexiones. En el XML del origen de datos queda en **decimal**: `<profile-type>16</profile-type>`. Para varios a la vez, se suman: `0x38` = espera de reserva + fuga de conexiones + fallo de reserva.

## 8.8. «Con referencia de»

La pestaña *Con referencia de* (*Referenced By*) de un origen de datos muestra qué **otros recursos del dominio** lo usan: por ejemplo, la persistencia de sesiones en base de datos, el registro de transacciones de un servidor o un almacén JMS sobre JDBC. **Las aplicaciones no aparecen**: que nadie figure en esa lista no significa que el origen de datos se pueda borrar.

Práctica: Laboratorio 6 — provocar una fuga de conexiones desde `/curso/averias`, verla en el perfilado y en las métricas del pool.

# 9. Despliegue de aplicaciones

## 9.1. Qué se despliega

| Formato | Qué es |
|---|---|
| **WAR** (*Web Application Archive*) | Una aplicación web Java. Es un ZIP con las clases, las páginas, las librerías propias y los descriptores (`WEB-INF/web.xml`, `WEB-INF/weblogic.xml`) |
| **EAR** (*Enterprise Application Archive*) | Una aplicación empresarial: un ZIP que agrupa varios módulos (WAR, EJB) y librerías compartidas |

La aplicación lleva dentro sus propias librerías, pero **no** lo que gestiona el servidor: orígenes de datos, recursos JMS, usuarios. Eso lo pide por nombre JNDI (capítulo 1).

## 9.2. De dónde se coge el fichero

| Opción | Cómo | Cuándo |
|---|---|---|
| Subirlo desde el equipo propio | La Remote Console sube el WAR al AdminServer | Pruebas puntuales |
| Indicar una ruta en el servidor | El WAR ya está en la máquina del AdminServer; solo se da la ruta | Lo habitual, y lo único automatizable |

En el laboratorio, los WAR están en `/u01/curso/apps/`, y se despliegan indicando la ruta.

## 9.3. Cómo llega la aplicación a cada servidor: el modo de *staging*

| Modo | Qué ocurre | Por defecto en |
|---|---|---|
| `stage` | El AdminServer copia la aplicación a la carpeta `stage/` de cada servidor de destino | Servidores gestionados |
| `nostage` | No se copia nada: todos los servidores la leen de la misma ruta, que tiene que existir en todas las máquinas (por ejemplo, en un disco compartido) | El AdminServer |
| `external_stage` | No se copia nada, pero cada servidor la lee de su propia carpeta `stage/`, que el administrador rellena por su cuenta | — |

## 9.4. Orden de despliegue

Cada aplicación tiene un **orden de despliegue** (por defecto, 100). Al arrancar un servidor, las aplicaciones se activan de menor a mayor. Es un orden relativo, y sirve para dos cosas:

- **Dependencias**: una aplicación que necesita otra debe arrancar después.
- **Proteger la base de datos**: muchas aplicaciones precargan datos al arrancar (una caché inicial). Si todas arrancan a la vez, la base de datos recibe un pico de carga. Escalonarlas lo reparte.

## 9.5. Un caso real: un despliegue fallido que no se arregla corrigiéndolo

Caso: en clase se desplegó una aplicación cuyo `weblogic.xml` pide replicar la sesión en el clúster:

```xml
<session-descriptor>
  <persistent-store-type>replicated_if_clustered</persistent-store-type>
</session-descriptor>
```

Se eligió como destino solo `servidor1`, que es miembro de `cluster1`, y el despliegue falló: una aplicación que replica la sesión en un clúster tiene que desplegarse en el clúster entero. Se cambió el destino al clúster y la configuración se guardó sin errores, pero la aplicación no arrancaba:

```
java.nio.file.NoSuchFileException: …/servers/servidor1/stage/curso/curso-javax.war
```

Como el primer despliegue había fallado, el AdminServer no llegó a copiar el WAR a los servidores (modo `stage`), y corregir el destino no repite esa copia. La solución fue **borrar el despliegue y desplegarlo de nuevo**, esta vez directamente en el clúster.

> 💡 Si un despliegue falla, no intente arreglarlo editándolo: elimínelo, corrija lo que falló y despliegue de nuevo. Es más rápido y deja el dominio limpio.

## 9.6. Planes de despliegue

Un **plan de despliegue** es un XML externo a la aplicación que cambia valores de sus descriptores (un nombre JNDI, el tiempo de sesión, la raíz de contexto) sin tocar el WAR. Permite desplegar el mismo binario en entornos distintos.

Práctica: Laboratorio 3 — desplegar la aplicación `visitas`, que usa la base de datos. Laboratorio 8 — desplegar con un plan de despliegue.

Referencias: manual de certificación, capítulo 10 (artefactos, *staging*, ciclo de vida y producción).

# 10. Seguridad de las aplicaciones

## 10.1. Tres conceptos

| Concepto | Pregunta que responde |
|---|---|
| **Identificación** | ¿Quién dice ser? |
| **Autenticación** | ¿Es quien dice ser? |
| **Autorización** | Sabiendo quién es, ¿qué puede hacer? |

## 10.2. Delegar en el servidor

La aplicación no guarda usuarios ni comprueba contraseñas: **delega** la autenticación y la autorización en WebLogic, igual que delega las conexiones a base de datos en un origen de datos.

WebLogic organiza la seguridad en un **reino** (*realm*) con **proveedores**: de autenticación, de autorización, de asignación de roles, de auditoría… El proveedor de autenticación por defecto guarda los usuarios en el LDAP embebido del dominio, pero puede usar, o combinar con él, un directorio corporativo: LDAP, Active Directory…

## 10.3. Usuarios, grupos, roles y políticas

| Elemento | Ejemplo | Dónde vive | Quién lo define |
|---|---|---|---|
| Usuario | `menchu` | El reino: LDAP, Active Directory | Sistemas, seguridad |
| Grupo | `administradores` | El reino | Sistemas, seguridad |
| Rol | `administrador-expedientes` | La aplicación | Desarrollo |
| Política | `/app/privado` solo para el rol `administrador-expedientes` | La aplicación o el reino | Desarrollo, o seguridad |

El **rol** es un concepto de la aplicación: desarrollo no sabe qué grupos hay en el directorio de la empresa. La **asignación** de grupos a roles es lo que une el mundo de la aplicación con el de la organización.

## 10.4. Los descriptores

La política se declara en `web.xml`:

```xml
<security-constraint>
  <web-resource-collection>
    <url-pattern>/privado/*</url-pattern>
  </web-resource-collection>
  <auth-constraint>
    <role-name>administrador-expedientes</role-name>
  </auth-constraint>
</security-constraint>
<security-role>
  <role-name>administrador-expedientes</role-name>
</security-role>
```

La asignación de grupos a roles, en `weblogic.xml`:

```xml
<security-role-assignment>
  <role-name>administrador-expedientes</role-name>
  <principal-name>administradores</principal-name>
</security-role-assignment>
```

## 10.5. Modelos de seguridad

Al desplegar una aplicación se elige su **modelo de seguridad**, que decide de dónde salen los roles y las políticas:

| Modelo | Asignación de roles | Políticas |
|---|---|---|
| **Solo descriptores** (*DD Only*, el modelo por defecto) | `weblogic.xml` | `web.xml` |
| **Roles personalizados** (*Custom Roles*) | El reino, desde la consola | `web.xml` |
| **Roles y políticas personalizados** (*Custom Roles and Policies*) | El reino, desde la consola | El reino, desde la consola; se ignoran los descriptores |
| **Avanzado** (*Advanced*) | Combinación configurable, por compatibilidad con versiones antiguas | Ídem |

Con *Solo descriptores*, cambiar quién accede obliga a cambiar la aplicación. Con los modelos personalizados, seguridad puede cambiarlo sin tocar el WAR. La elección se consensúa entre el equipo de seguridad y el de desarrollo.

Práctica: Laboratorio 7 — usuarios, grupos y roles para `/curso/protegido`, bloqueo de cuentas, cifrado y SSL.

Referencias: manual de certificación, capítulo 8 (proveedores y sus indicadores de control, identidad y confianza, canales de red).

# 11. Clúster, balanceo y sesiones

## 11.1. El clúster

Un clúster agrupa servidores gestionados que ejecutan las mismas aplicaciones. Sus miembros se comunican entre sí para saber quién está vivo y para replicar sesiones:

- **Unicast**: los miembros se hablan uno a uno. Es el modo por defecto, y el del laboratorio.
- **Multicast**: un mensaje llega a todos a la vez. No funciona en la mayoría de las redes actuales, ni en la nube ni en contenedores.

Los servidores de un clúster se pueden dar de alta uno a uno (**clúster configurado**) o generar a partir de una plantilla de servidor (**clúster dinámico**), indicando cuántos se quieren.

Referencias: manual de certificación, capítulo 4 (clústeres configurados, dinámicos y mixtos; *leasing* y migración).

## 11.2. Quién reparte las peticiones

Con la aplicación desplegada en los dos servidores, las peticiones van alternando entre ellos. Pero **el reparto no lo hace WebLogic**. Hace falta algo delante:

| Balanceador | Comentario |
|---|---|
| Un *Service* de Kubernetes | Lo que hace el reparto en el laboratorio |
| Oracle HTTP Server o Apache con el *plugin* de WebLogic | Conoce la estructura de la sesión de WebLogic (11.4) |
| nginx, HAProxy u otros balanceadores | Necesitan configurar la afinidad de sesión |
| `HttpClusterServlet` | Una aplicación que viene con WebLogic y hace de *proxy* hacia el clúster. Útil para pruebas, **desaconsejada en producción** |

## 11.3. Cuando un servidor cae

Repartir es fácil; lo difícil es dejar de enviar peticiones a un servidor que ha caído. Hay dos estrategias:

**Sondas periódicas.** Es lo que hace Kubernetes con la sonda de disponibilidad (*readiness probe*): cada cierto tiempo consulta una URL de salud (en la aplicación del curso, `/curso/salud`). Si falla varias veces seguidas, saca el servidor del reparto. Con los valores por defecto —cada 10 segundos, 3 fallos seguidos—, un servidor caído puede seguir recibiendo peticiones durante unos **30 segundos**, y esos usuarios reciben errores.

**Reintento en el balanceador.** Un balanceador como OHS o nginx, si un servidor devuelve un error o no contesta, reenvía la petición a otro de forma automática. El usuario solo nota un retraso. A partir de ese momento el balanceador deja de usar ese servidor y lo sondea hasta que vuelve a responder.

## 11.4. La sesión en un clúster

Cuando un navegador accede por primera vez a una aplicación con estado, WebLogic crea su sesión y le envía su identificador en una *cookie*, `JSESSIONID`. En un clúster, ese identificador lleva, separados por `!`, los identificadores del servidor **primario**, que guarda la sesión, y del **secundario**, que guarda una réplica:

```
JSESSIONID = <id de sesión>!<servidor primario>!<servidor secundario>
```

El identificador sirve para tres cosas:

- **Localizar la sesión** en el servidor que recibe la petición.
- **Afinidad de sesión** (*sticky sessions*): un balanceador que entiende este formato (el *plugin* de WebLogic para OHS o Apache) envía cada petición al servidor primario.
- **Recuperación**: si el primario cae, la petición va al secundario, que tiene la réplica y pasa a ser el primario. El usuario no pierde nada. Si llega a un servidor que no es ninguno de los dos, WebLogic recupera la sesión del que la tiene.

Esta replicación es una funcionalidad propia de WebLogic que los servidores ligeros no ofrecen. Se configura en `weblogic.xml`:

| `persistent-store-type` | Dónde se guarda la sesión |
|---|---|
| `memory` (por defecto) | Solo en la memoria del servidor que la creó; se pierde si cae |
| `replicated` | En memoria, con réplica en un secundario. Exige desplegar en un clúster |
| `replicated_if_clustered` | Como `replicated` si se despliega en un clúster; como `memory` si se despliega en un servidor suelto |
| `async-replicated` | Como `replicated`, pero la réplica se envía en segundo plano |
| `jdbc`, `file` | En una base de datos o en disco compartido |
| `coherence-web` | En una caché distribuida de Oracle Coherence |

Replicar la sesión en **todos** los servidores, y no solo en uno, es costoso de mantener sincronizado. Para eso existe Oracle Coherence (Coherence\*Web).

Práctica: Laboratorio 6 — desplegar la versión buena en el clúster, parar un servidor y comprobar en `/curso/sesion` que el contador de la sesión sigue.

Referencias: manual de certificación, capítulo 5 (Oracle Coherence).

# 12. La memoria de la JVM

## 12.1. Por qué Java consume tanta memoria

```java
String texto = "Hola";
texto = "Adiós";
```

En lenguajes como C, una variable es un hueco de memoria: asignar un valor nuevo lo escribe en el mismo hueco. En Java, una variable es una **referencia**, como un pósit pegado junto a un dato guardado en memoria. La segunda línea no sobrescribe «Hola»: guarda «Adiós» en otro sitio y mueve el pósit. «Hola» se queda sin ninguna variable que apunte a él, y se convierte en **basura**. Más tarde —no se sabe cuándo— el **recolector de basura** (*Garbage Collector*, GC) liberará esa memoria.

Java se diseñó así a propósito. C++ gestiona la memoria de forma muy eficiente, pero a mano: reservar, usar, liberar. Olvidar una liberación produce una **fuga de memoria**, y el programa crece sin límite. Java automatiza esa gestión a cambio de usar más memoria.

Es una decisión económica:

| | C++ | Java |
|---|---|---|
| Horas de desarrollo | 300 | 200 |
| Perfil necesario | Muy especializado | Más común |
| Coste orientativo | 18.000 € | 10.000 € |
| Memoria | La justa | Bastante más |

La diferencia paga varios módulos de RAM para el servidor. Por eso, cuando una aplicación Java pide más memoria, la respuesta de negocio suele ser «ponle más memoria».

## 12.2. Capas de memoria

```
HOST                         RAM total
├── Sistema operativo        RAM propia, más caché de disco y búferes
│                            (de los que también se benefician WebLogic y las aplicaciones)
└── JVM                      RAM reservada para la JVM
    └── WebLogic             RAM usada por WebLogic y por las aplicaciones
```

Como con una máquina virtual, la memoria que el sistema operativo ve ocupada por la JVM **no** es la que se está usando dentro. Desde fuera no se ve el uso interno: hay que preguntarle a la propia JVM.

## 12.3. Regiones de la memoria de la JVM

| Región | Para qué | Se ajusta con |
|---|---|---|
| **Metaspace** (antes, hasta Java 7, *PermGen*) | Las clases cargadas: el código de WebLogic y de las aplicaciones. Está fuera del *heap* | `-XX:MaxMetaspaceSize` |
| **Pila de cada hilo** (*stack*) | La cadena de llamadas de cada hilo en curso | `-Xss` |
| ***Heap*** | Los objetos: los datos con los que trabajan WebLogic y las aplicaciones | `-Xms`, `-Xmx` |
| — Generación joven: **Eden** | Donde nacen los objetos nuevos: datos de trabajo de cada petición | |
| — Generación joven: **Supervivientes** (S0, S1) | Objetos que han sobrevivido a alguna recolección, antes de pasar a la vieja | |
| — **Generación vieja** (*Old*) | Objetos de larga vida, típicamente cachés | |

El proceso de la JVM ocupa, por tanto, más que el `-Xmx`: al *heap* hay que sumarle el Metaspace, las pilas de los hilos, la caché de código compilado y los búferes nativos.

## 12.4. Cómo trabaja el recolector

1. Los objetos nuevos se crean en el **Eden**.
2. Cuando el Eden se llena, entra una **recolección menor** (*minor GC*): borra la basura y mueve a la generación vieja (pasando por los supervivientes) lo que sigue en uso. Es muy rápida.
3. Cuando la generación vieja se llena, entra una **recolección mayor** (*major GC*), que la revisa entera. Es más lenta, porque la generación vieja ocupa la mayor parte del *heap*.

La gráfica del *heap* de una aplicación sana parece el filo de un **cuchillo de sierra**: sube mientras se crean objetos y cae en cada recolección. Que el GC entre es normal y sano. Hay que fijarse en:

- la **frecuencia** de los dientes: que no esté recolectando continuamente;
- la **profundidad** de las caídas: que cada recolección libere memoria suficiente;
- de vez en cuando, una caída más profunda, que es una recolección mayor: también es sana, con las mismas dos condiciones.

> ℹ️ Desde Java 9 el recolector por defecto es G1, que divide el *heap* en regiones, pero conserva las generaciones joven y vieja como concepto, y todo lo anterior sigue valiendo.

## 12.5. Fugas de memoria

Una **fuga de memoria** en Java es un objeto que la aplicación ya no necesita pero al que sigue apuntando alguna referencia —el caso típico es una caché que nunca se vacía—, de modo que el GC no puede liberarlo. Alrededor del 90 % de los problemas de memoria en Java están en las cachés.

Java no se queda sin memoria de golpe. La degradación es progresiva: el valle de los dientes de sierra sube, el GC entra cada vez más a menudo y libera cada vez menos, hasta que la JVM pasa más tiempo recolectando que ejecutando la aplicación (*GC thrashing*). El servidor sigue «arrancado», pero responde cada vez más despacio, y pueden pasar horas hasta que deja de responder o muere con `OutOfMemoryError`.

Ante una fuga hay dos soluciones:

- **Inmediata: reiniciar el servidor.**
- **Definitiva: que desarrollo localice y corrija la fuga.** Es cara, y no siempre se hace.

Por eso es frecuente, aunque sea una chapuza, reiniciar los servidores cada cierto tiempo en horas de poca carga. Es frustrante desde sistemas, pero suele salir más barato que arreglar la aplicación.

## 12.6. Dimensionar el *heap*

- **La línea base** de una aplicación es la memoria mínima que necesita cargada para funcionar. Se ve en los **valles** de los dientes de sierra.
- **El espacio para basura** es lo que se suma por encima, y depende del uso: un informe que trae 10.000 registros de la base de datos los pone en memoria y, al terminar, son basura. Cuantas más operaciones así en paralelo, más espacio hace falta.
- **Más memoria no siempre es mejor.** Con más *heap*, el GC entra con menos frecuencia, pero cada recolección tarda más. Ocurre como en una base de datos, que se comería toda la memoria que se le diera: pasar de 40 GB a 4 TB puede subir el acierto de caché del 92 % al 99 % sin una mejora real. En algún punto hay que cortar.
- **`-Xms` igual a `-Xmx`.** En servidores se reserva todo desde el arranque, para no descubrir en el peor momento que la memoria no está disponible.

En una aplicación sin fugas, encontrar la memoria ideal para un rendimiento y una carga dados requiere un estudio serio con pruebas de carga.

### Herramientas del JDK

```bash
jps -l                           # procesos Java y su PID
jcmd <pid> GC.heap_info          # ocupación del heap por regiones
jstat -gcutil <pid> 1000         # % de cada región y nº de recolecciones, cada segundo
jcmd <pid> GC.run                # forzar una recolección (solo para pruebas)
jcmd <pid> GC.heap_dump /tmp/heap.hprof   # volcado del heap para analizar una fuga
jcmd <pid> Thread.print          # volcado de hilos (capítulo 13)
```

> ℹ️ En contenedores, la JVM detecta el límite de memoria del contenedor. En lugar de un `-Xmx` fijo, se puede usar `-XX:MaxRAMPercentage` para que el *heap* sea un porcentaje de ese límite.

Práctica: Laboratorio 6 — llenar la memoria desde `/curso/averias`, observarla con `jcmd` y ver al servidor recuperarse, o morir.

# 13. Hilos, pool de ejecución y base de datos

## 13.1. Procesos e hilos

Al arrancar un programa se crea un **proceso**, y dentro de él uno o muchos **hilos** (*threads*). Cada hilo es una unidad de trabajo que el sistema operativo lleva a una CPU. Los hilos de un mismo proceso comparten su memoria.

En paralelo real solo se ejecutan tantos hilos como núcleos haya, o el doble si la CPU tiene SMT (*Hyper-Threading* en Intel): con 12 núcleos, 24 hilos a la vez.

**En WebLogic**, cada servidor es un único proceso, y cada petición HTTP la atiende un hilo de ese proceso. Todos comparten la memoria de la JVM.

**En Oracle Database** es al revés: cada conexión es un proceso. Los procesos no comparten memoria entre sí, salvo la que el sistema reserva expresamente como memoria compartida: en Oracle, la SGA, además de la memoria privada de cada proceso (PGA). Por eso, en la base de datos, cada conexión cuesta mucho más que un hilo en WebLogic (capítulo 8).

## 13.2. Hilos que esperan

Un hilo no está siempre usando la CPU: pasa buena parte del tiempo **esperando**, sobre todo a la base de datos, a la red o al disco. Por eso se pueden abrir muchos más hilos que núcleos.

Ejemplo: una petición tarda 1.000 ms, de los que 750 ms está esperando a la base de datos. El hilo solo usa la CPU el 25 % del tiempo. Con capacidad para 24 hilos en paralelo, se pueden tener unos 24 × 4 = **96 hilos** sin saturar la CPU.

Con más hilos de los que la CPU puede atender:

- el sistema operativo reparte la CPU en trozos cada vez más pequeños entre todos ellos (Linux es un sistema de tiempo compartido), y el cambio continuo de un hilo a otro tiene un coste;
- cada hilo parado retiene sus datos en memoria, y como tarda más en terminar, los retiene durante más tiempo.

Con 192 hilos en lugar de 96 se necesita aproximadamente el doble de memoria para obtener un rendimiento peor.

La dificultad es que la proporción de espera no es fija: depende de cada pantalla de la aplicación, de cada consulta y de lo que haga cada usuario. Lo que se puede hacer es **medir**: el uso de CPU y la longitud de la cola de peticiones.

## 13.3. El pool de ejecución de WebLogic

```
Clientes ──▶ peticiones ──▶ COLA ◀── POOL DE HILOS
                                     hilo 1    cada hilo toma una petición de la cola,
                                     hilo 2    la procesa, responde
                                     …         y queda libre para la siguiente
                                     hilo N
```

Hasta la versión 8, el tamaño del pool se configuraba a mano: tamaño inicial, máximo, incrementos y tiempo de inactividad antes de cerrar hilos. Desde la versión 9, WebLogic usa un **pool autoajustable** (*self-tuning*) que añade o retira hilos según el rendimiento que observa, y lo normal es dejarlo trabajar.

Lo que sí se vigila:

- **La cola** (`queueLength`): si crece de forma sostenida, faltan hilos, o los que hay están bloqueados esperando algo.
- **Los hilos atascados** (*stuck threads*): WebLogic marca como atascado un hilo que lleva más de **600 segundos** con la misma petición, y el servidor pasa a estado de salud `warn`. Un servidor puede estar arrancado y no estar bien.

Para dar prioridades o límites a aplicaciones concretas dentro del mismo pool existen los **gestores de trabajo** (*Work Managers*).

Práctica: Laboratorio 6 — provocar un hilo atascado y localizarlo en el registro y en el volcado de hilos. Laboratorio 8 — limitar con un gestor de trabajo los hilos de una aplicación.

Referencias: manual de certificación, capítulo 9 (*Work Managers*, WLDF, JMX).

## 13.4. Margen para la alta disponibilidad

No se busca llevar la CPU al 99 %. Por ejemplo, con dos servidores en clúster:

| Servidor | Uso de CPU |
|---|---|
| Nodo 1 | 45 % |
| Nodo 2 | 60 % |

Parece holgado, pero es una mala situación: si el nodo 2 cae, el nodo 1 tendría que asumir el 105 % y se saturaría.

La regla es dimensionar para que, **con el mínimo de servidores que exige el acuerdo de servicio, esos servidores puedan con toda la carga**. Según lo crítico que sea el sistema, el margen es mayor o menor: hay aplicaciones con cuatro servidores dimensionadas para que, si caen tres, el que queda lo soporte todo.

## 13.5. El cuello de botella suele estar en la base de datos

La mayor parte de la espera de los hilos es espera a la base de datos. Si el pool de conexiones (capítulo 8) no permite más de X consultas simultáneas, abrir muchos más hilos que X no mejora el rendimiento: solo añade hilos esperando una conexión libre, y memoria ocupada. El dimensionamiento de hilos y el del pool JDBC van juntos, y quien pone el techo es la base de datos.

## 13.6. Hilos virtuales

Java 21 incorpora los **hilos virtuales**: hilos muy ligeros que gestiona la JVM y no el sistema operativo, de modo que un hilo que espera no ocupa un hilo del sistema. Encajan muy bien con cargas que pasan mucho tiempo esperando. WebLogic 15.1.1 corre sobre Java 21, pero no los usa por defecto para atender peticiones, y hoy deben tratarse como una opción a evaluar, no como la configuración de producción.

# 14. Registros

## 14.1. Los registros de WebLogic

| Fichero | Qué contiene |
|---|---|
| `servers/<servidor>/logs/<servidor>.log` | El registro del servidor: arranque, errores, avisos, hilos atascados |
| `servers/<servidor>/logs/access.log` | Una línea por petición HTTP |
| `servers/AdminServer/logs/<dominio>.log` | El registro del dominio: un resumen de los mensajes importantes de todos los servidores |
| `servers/<servidor>/logs/<servidor>.out` | La salida estándar, cuando el servidor lo arranca Node Manager |

Cada registro tiene su política de **rotación** (por tamaño o por tiempo, y cuántos ficheros antiguos se conservan) y su **nivel de severidad** mínimo.

## 14.2. Centralizar los registros

Con varios servidores, mirar los ficheros uno por uno no es viable. Se centralizan:

```
Filebeat ──▶ (Logstash) ──▶ Elasticsearch ◀── Kibana          pila ELK
Promtail / Alloy ──▶ Loki ◀── Grafana                          habitual en Kubernetes
```

El agente (Filebeat, Promtail) es un programa muy ligero que corre junto a WebLogic, lee los ficheros de registro línea a línea a medida que se escriben y las envía al almacén central, que es donde se guardan y se consultan.

Una práctica habitual con este esquema:

- Montar la carpeta de registros sobre un sistema de ficheros en memoria, pequeño (por ejemplo, 100 KB con dos ficheros de rotación de 50 KB): el registro de verdad está en el almacén central, y en el servidor solo hace falta lo justo para que el agente lo lea.
- Reducir el **búfer** de escritura del registro, para que cada línea llegue al fichero —y al agente— al momento.

En contenedores, lo habitual es que la aplicación escriba los registros en la salida estándar, y que la plataforma los recoja.

Referencias: manual de certificación, capítulo 11 (observabilidad en Kubernetes).

# 15. Contenedores y Kubernetes

## 15.1. Contenedor y máquina virtual

Un **contenedor** es un entorno aislado, dentro de una máquina con núcleo Linux, donde se ejecutan procesos. Como una máquina virtual, aísla los procesos del resto del equipo. A diferencia de ella, **no tiene sistema operativo propio**: comparte el núcleo del anfitrión.

```
   App1   │  App2 + App3               App1   │  App2
 ─────────┼──────────────           ──────────┼──────────
   C1     │  C2                      SO inv. 1│  SO inv. 2
 ────────────────────────           ─────────────────────
 Gestor de contenedores              Hipervisor
 (containerd, CRI-O, Docker…)
 ────────────────────────           ─────────────────────
 Linux (anfitrión)                   SO anfitrión
 ────────────────────────           ─────────────────────
 Hardware                            Hardware
      CONTENEDORES                     MÁQUINAS VIRTUALES
```

Sin un sistema operativo invitado por medio, un contenedor es mucho más ligero que una máquina virtual, y sus procesos tienen un rendimiento casi nativo.

### Linux es un núcleo

En rigor, Linux no es un sistema operativo, sino su **núcleo** (*kernel*). Un sistema operativo es mucho más: un intérprete de comandos (`sh`, `bash`), las utilidades básicas (`ls`, `cp`, `mv`, `cat`), un gestor de paquetes (`dnf`, `apt`)… GNU/Linux es el sistema operativo formado por el núcleo Linux y las herramientas GNU, y se distribuye empaquetado en **distribuciones**: RHEL, Oracle Linux, Ubuntu, Debian, SUSE. Android también usa el núcleo Linux, con un sistema operativo completamente distinto.

## 15.2. Imágenes de contenedor

Un contenedor se crea a partir de una **imagen**. A diferencia de una ISO, una imagen **no trae programa de instalación**: trae el software **ya instalado y preconfigurado** por el fabricante, de forma parecida a crear una máquina virtual a partir de un *appliance* (OVA). Oracle publica imágenes de todos sus productos.

Una imagen trae:

- el programa principal (WebLogic, Oracle Database…);
- sus dependencias;
- un **mínimo** de utilidades de sistema. El núcleo lo pone el anfitrión, pero los comandos no: la imagen lleva solo los imprescindibles. En la imagen de WebLogic del curso no hay `ps`, ni `top`, ni `free`, ni systemd. Para ver procesos Java se usan `jps` y `jcmd`, que vienen con el JDK.

Una imagen se identifica por una dirección de tres partes, `registro/repositorio:etiqueta`:

```
container-registry.oracle.com/middleware/weblogic:15.1.1.0-generic-jdk21-ol9
└────────── registro ───────┘└─ repositorio ──┘ └──────── etiqueta ───────┘
```

La etiqueta suele codificar versiones:

| Parte | Significado |
|---|---|
| `15.1.1.0` | Versión de WebLogic |
| `generic` | Instalación de WebLogic Server sin la infraestructura de Fusion Middleware |
| `jdk21` | Versión del JDK incluido |
| `ol9` | Imagen base: los paquetes y utilidades de Oracle Linux 9 |

> ⚠️ `ol9` no significa que dentro del contenedor se esté ejecutando un Oracle Linux 9. Significa que las librerías y utilidades que trae la imagen son las de Oracle Linux 9. El núcleo es siempre el del anfitrión.

## 15.3. Operar con contenedores

La forma de operar un software en contenedores es muy distinta de la tradicional:

| Tarea | En una máquina virtual | En un contenedor |
|---|---|---|
| Actualizar WebLogic de 14.1.1 a 14.1.2 | Descargar e instalar la actualización | **Borrar** el contenedor y crear uno nuevo con la imagen de la nueva versión |
| Reiniciar WebLogic | Parar y arrancar el proceso | Recrear el contenedor |
| Dónde viven los datos del dominio | En el disco de la máquina | En un **volumen** externo (cabina, NFS…) montado en el contenedor |
| Quién opera | Una persona | Kubernetes. Las personas no entran en los contenedores |
| Arranque automático | Servicio de systemd | Proceso principal del contenedor |
| Crear el dominio | Una vez, a mano o con un *script* | En cada arranque, con un modelo idempotente (WDT) |

```
CONTENEDOR                                   VOLUMEN EXTERNO
/u01/oracle/wlserver   ← programas (imagen)
/u01/oracle/user_projects ─────── NFS ─────▶ datos del dominio (persisten)
```

En el curso, excepcionalmente, **sí se entra** en los contenedores: por dentro son una instalación normal de WebLogic, con sus comandos de siempre, y eso permite aprender la administración clásica.

## 15.4. Kubernetes

Kubernetes es una herramienta para **definir y operar entornos de producción en un lenguaje declarativo**. Que use contenedores por debajo es casi un detalle de implementación. Se le describe el estado deseado —«quiero entre 2 y 14 copias de este servidor, cada una con 2 CPU y 4 GB de memoria, detrás de este balanceador»— y trabaja de forma continua para que la realidad coincida con esa descripción:

- reparte la carga entre las copias (*Service*);
- comprueba su salud con sondas, las saca del reparto si fallan (*readiness*) y las recrea si mueren (*liveness*);
- añade o quita copias según la carga;
- recrea en otro nodo lo que estaba en un nodo que se cae.

En Kubernetes la unidad no es el contenedor, sino el **pod**: un grupo de uno o más contenedores que se despliegan juntos. Para WebLogic, Oracle ofrece el **WebLogic Kubernetes Operator**, que traduce un recurso «dominio» a los pods, servicios y volúmenes necesarios.

Referencias: manual de certificación, capítulo 11 (modelo Kubernetes, *Domain on PV* y *Model in Image*, escalado y sondas).

## 15.5. El laboratorio del curso

El entorno de cada alumno es una instalación de Kubernetes:

| Pieza | Qué es |
|---|---|
| Clúster de Kubernetes | Cinco máquinas físicas |
| `maquina-0`, `maquina-1` | Dos contenedores con Oracle Linux 9, JDK 21 y WebLogic 15.1.1 instalado en `/u01/oracle`. Son las máquinas de WebLogic, no las físicas |
| Volumen `/u01/oracle/user_projects` | Un disco por máquina donde viven los dominios. Sobrevive a los reinicios |
| Terminal web | Un terminal en el navegador para cada máquina, en `/terminal/0/` y `/terminal/1/` |
| Remote Console | En `/rconsole`, contra el AdminServer de `maquina-0:7001` |
| La aplicación | En `/curso/`, repartida por un *Service* de Kubernetes entre los servidores gestionados del puerto 8001 |

Las máquinas se ven entre sí por su nombre DNS: `maquina-0.maquinas` y `maquina-1.maquinas`.

# A. Correspondencia con las sesiones y los laboratorios

| Capítulo | Día | Laboratorio |
|---|---|---|
| 1. Del servidor web al servidor de aplicaciones | 1 | — |
| 2. Java y Jakarta EE | 1 y 2 | 5 |
| 3. Qué exige un entorno de producción | 1 | — |
| 4. Arquitectura de un dominio | 2 | 1 |
| 5. La instalación en disco | 2 | 1, 8 |
| 6. Herramientas de administración | 2 y 3 | 9 |
| 7. Crear y arrancar un dominio | 3 | 1, 4 |
| 8. Orígenes de datos JDBC | 2 y 3 | 2, 6 |
| 9. Despliegue de aplicaciones | 3 y 4 | 3, 5, 8 |
| 10. Seguridad de las aplicaciones | 4 | 7 |
| 11. Clúster, balanceo y sesiones | 1, 3 y 4 | 4, 6 |
| 12. La memoria de la JVM | 1 y 2 | 6 |
| 13. Hilos, pool de ejecución y base de datos | 2 | 6, 8 |
| 14. Registros | 4 | 6 |
| 15. Contenedores y Kubernetes | 1 y 3 | — |

# B. Glosario

| Término | Significado |
|---|---|
| AdminServer | Servidor de administración: guarda y reparte la configuración del dominio |
| Clúster | Grupo de servidores gestionados que ejecutan las mismas aplicaciones |
| `config.xml` | Fichero con la configuración del dominio, presente en cada máquina |
| Contenedor | Entorno aislado que comparte el núcleo del anfitrión |
| Declarativo | Paradigma que describe el estado deseado, no los pasos |
| Dominio | Unidad de administración de WebLogic |
| EAR | Archivo de aplicación empresarial: agrupa varios módulos |
| GC | Recolector de basura de la JVM |
| *Heap* | Región de memoria de la JVM donde viven los objetos |
| Idempotente | Que ejecutarlo varias veces produce el mismo resultado que una |
| Imperativo | Paradigma que describe los pasos que hay que dar |
| JNDI | Directorio de nombres lógicos con el que las aplicaciones piden recursos |
| `JSESSIONID` | *Cookie* que identifica la sesión y, en un clúster, sus servidores primario y secundario |
| JVM | Máquina virtual de Java: ejecuta *bytecode* |
| LTS | Versión con soporte de larga duración |
| Máquina | Representación en el dominio de un equipo o contenedor donde corren servidores |
| MBean | Objeto Java que representa un elemento gestionable de WebLogic |
| Metaspace | Región de memoria, fuera del *heap*, donde se guardan las clases cargadas |
| Node Manager | Proceso que arranca, para y vigila los servidores de una máquina |
| Origen de datos | Pool de conexiones a una base de datos publicado con un nombre JNDI |
| Pod | Unidad de despliegue de Kubernetes: uno o más contenedores |
| Reino (*realm*) | Conjunto de proveedores de seguridad de un dominio |
| Servidor gestionado | Instancia de WebLogic (una JVM) donde se ejecutan las aplicaciones |
| Sesión | Datos de un usuario que el servidor recuerda entre peticiones |
| *Staging* | Forma en que una aplicación llega a cada servidor de destino |
| WAR | Archivo de aplicación web Java |
| WDT | WebLogic Deploy Tooling: el dominio descrito en YAML |
| WLST | WebLogic Scripting Tool: *scripts* Jython para administrar WebLogic |
