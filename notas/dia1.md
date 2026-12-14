
# Kubernetes

Es una herramienta para definir y operar ENTORNOS DE PRODUCCION en un lenguaje declarativo (de forma anecdótica... internamente usa contenedores).

WDT (WebLogic Deployment Tool) ... que hace uso de lenguaje declarativo para definir y desplegar configuraciones en WebLogic. -> Operador de Weblogic en Kubernetes. -> IDEMPOTENCIA

## Entornos de producción

- Alta disponibilidad (tratar de grarantizar un determinado tiempo de servicio-pactado previamente de forma contractual-)
- Escalabilidad (capacidad de ajustar la infra/recursos según las necesidades de cada momento)
- Recuperación ante fallos (capacidad de restaurar el servicio rápidamente tras un fallo)

Hoy en día KUBERNETES se encarga de todo eso.

Weblogic es un servidor de apps JAVA (hoy en día propiedad de Oracle: Antes Bea Systems).

## J2EE

Es una colección de estándares, acerca de cómo desarrollar aplicaciones en Java: JDBC, JMS, EJB, JTA, JPA...
J2EE, por cierto que significa? Java Enterprise Edition.
YA NO!
Ya ni siquiera se llama J2EE -> JEE
Ya no es Java EE, ahora es Jakarta EE.

De hecho, hay cositas asociadas a este cambio.. que dan guerra en las migraciones de apps, especialmente WebLogic 12 -> WebLogic 14.

Weblogic 12, se trabajaba con Java 1.8.
Desde WebLogic 14, se trabaja con Java 11 o superior.
Desde Weblogic 15, se trabaja con Java 17 o 21.

Estamos ya en Java 27.

Hoy en día cada 2 años sale una versión LTS (Long Term Support) de Java. La última que tenemos es Java 25.

    Java 1.8  -> Java 11   -> Java 17 -> Java 21 -> Java 25
    ^             ^            ^
    WLogic 12 -> WLogic 14 -> WLogic 15 

Adicionalmente, desde Java 17,todas las APIs definidas en las especificaciones de Jakarta EE han sido renombradas:
    javax.* -> jakarta.*

Esto por si solo ya obliga a modificar CUALQUIER APLICACION QUE USE LAS ANTIGUAS APIs DE javax.* para que use las nuevas APIs de jakarta.*
Y una recompilación de las mismas.

Dentro de esta colección de estándares se define también lo que es un servidor de apps JAVA. Y de hecho hay 2 tipos:
- Servidores de aplicaciones de clase web (Lightweight Application Servers): Tomcat, Jetty
- Servidores de aplicaciones de clase empresarial (Full-fledged Application Servers): WebLogic, JBoss/WildFly, GlassFish, WebSphere

Los segundos ofrecen ciartas funcionalidades que NO ENCONTRAMOS en los primeros.
Antiguamente se usaban mucho más los servidores de apps de clase empresarial, pero con la evolución de los frameworks y la aparición de Kubernetes! ahora es más común usar servidores de apps ligeros junto con contenedores y orquestadores como Kubernetes para gestionar la infraestructura.

Por un lado, ANTIGUAMENTE creábamos app MONOLITICAS, con generación de HTML a nivel de servidor, con control de estado (STATEFUL).
Hoy en día, hemos cambiado a arquitecturas de componentes desacoplados (Microservicios)... y donde el HTML NO SE GENERA A NIVEL DE SERVIDOR, sino que se maneja principalmente en el cliente, dando lugar a apps STATELESS (sin estado) -> SESION.

Por otro lado, estos servidores de apps de clase empresarial, ofrecían funcionalidades ADICIONALES para entornos de producción:
- Cluster
- Balanceo de carga
- ...

Muchas de ellas hoy en día son gestionadas/ofrecidas directamente por KUBERNETES.

Todo esto ha hecho que el uso de servidores de aplicaciones de clase empresarial haya disminuido en favor de arquitecturas más ligeras y basadas en contenedores, donde Kubernetes se encarga de muchas de las funcionalidades que antes proporcionaban estos servidores.

---

# Weblogic

Servidor de apps web JAVA (de clase empresarial).

## Servidor de apps web

Es un concepto que va más allá de JAVA. En casi cualquier lenguaje de programación, tenemos servidores de aplicaciones.
- .net -> IIS (Internet Information Services)
- py   -> Django
- js   -> Node.js (Express)
- ...

Los servidores de apps web son una evolución de los servidores web.

## Servidores web

Apache HTTPD
    OHS (Oracle HTTP Server) (Es un apache httpd tuneao!)
Nginx

¿Estas herramientas que nos permiten?

En un momento dado (con el auge de las redes de comunicaciones), cambiaron las formas de crear / desarrollar apps.
Antiguamente montábamos apps que se ejecutaban en entornos locales 100%.
Esas apps tenían problemas graves en su operación: 
- Distribución complicada
- Control de versiones en producción
- Escalabilidad limitada
- Recuperación ante fallos complicada
- Compartición de datos entre usuarios
- ...

Para lidiar con eso nos fuimos a un modelo de desarrollo: CLIENTE - SERVIDOR
Empezamos con app desktop, que conectaban con una BBDD en un servidor. Este fue el modelo inicial.

Un modelo CLIENTE / SERVIDOR implica:
- Partir el desarrollo en dos partes: cliente y servidor
- Pero hay más cosas... ya que esas 2 partes debven COMUNICARSE ENTRE SI:
  - Lenguaje de comunicación
  - Protocolo de comunicación

Inicialmente, cada empresa que desarrollaba apps con estas nuevas arquitecturas definía sus propios lenguajes y protocolos de comunicación. Era mucho trabajo.
A principios de los 90, Tim Berners-Lee inventó la World Wide Web (la WEB).
La web es un servicio que corre sobre INTERNET.
Tim berners-lee define 2 cosas:
- Lenguaje: HTML (HyperText Markup Language)
- Protocolo: HTTP (HyperText Transfer Protocol)
  - Protocolo SINCRONO UNIDIRECCIONAL
        SINCRONO           El cliente ESPERA respuesta del servidor antes de continuar
        UNIDIRECCIONAL     La comunicación siempre va en un sentido (empezando en el cliente)

            Cliente -> HTTP Request -> Servidor -> HTTP Response -> Cliente (FLUJO DE UNA PETICION WEB)

    (HAY OTROS PROTOCOLOS: WebSocket - Protocolo de comunicación asíncrono - bidireccional)

Para estandarizar la comunicación entre clientes y servidore, de forma que al montar una app con una arquitectura cliente-servidor sobre la web, todos los desarrolladores utilizaran el mismo lenguaje y protocolo, se adoptaron HTML y HTTP como estándares.

Lo que pasa es que INICIALMENTE, los documentos escritos en ese lenguaje HTML estaban pensados para ser generador por SERES HUMANOS (documentos estáticos).

En esta época, aparecen más conceptos:
- Navegador de web (browser): Cliente que es capaz de:
  - Comunicarse usando el protocolo HTTP (Cliente)
  - Renderizar documentos HTML
- Servidor web: Componente que es capaz de
  - Comunicar usando el protocolo HTTP (Servidor)
  - Devolver documentos HTML (o recursos web - imágenes, audios...-) en respuesta a las peticiones HTTP

Esto estandariza mucho los desarrollos, y los simplifica.
Antes necesitaba:
- Desarrollar Cliente                           ->     Browser
- Desarrollar Servidor                          ->     Servidor web + Desarrollo propio
- Desarrollar un lenguaje de comunicación       ->     HTML
- Desarrollar un protocolo de comunicación      ->     HTTP

El problema como decía es que los HTML estaban pensados para ser generados por seres humanos, es decir, eran documentos estáticos y no dinámicos.
A cualquier cliente le devolvían lo mismo... lo que un desarrollador (WEB -> HTML) había generado previamente.

Con el tiempo esto evoluciona... y empezamos a hacer que PROGRAMAS generen ese HTML de forma dinámica, en lugar de depender de documentos estáticos escritos por seres humano: PHP -> ASP (Microsoft) + JSP (Java Server Pages)... Servlets (Java)

Los servidores WEB tradicionales lo que sabían era buscar documentos HTML dentro del servidor y devolverlos:

    URL:
        http://servidor:puerto/ruta
        http://mi-servidor1:80/informacion/index.html

    Esa petición llegaba al servidor WEB (Apache)...
    Y qué hacía?
      Buscar en el DOCUMENT_ROOT el documento que estaba en la RUTA.
            RUTA:           /informacion/index.html
            Esa ruta es un PATH, igual que los que hay en windows:
                c:\informacion\index.html
            Lo que pasa es que las barras están del revés... Donde están al revés es en Windows, que usa \ en lugar de / para separar directorios.
            En UNIX y LINUX se utiliza / para separar directorios, igual que en las URLs.

                        /informacion/index.html
                        ^    ^       ^  ^
                        |    |       |  |
                        |    |       |  Archivo dentro de la carpeta
                        |    |       Separador de directorios
                        |    Carpeta
                        |
                        Raíz del PATH = ROOT!

            Y en un servidor web, configuramos un document root (DOCUMENT_ROOT), que es la carpeta raíz donde se buscan los documentos HTML.
                En mi apache puedo tener como DocumentRoot "/var/www/html"
            Y cuando llega a mi servidor una petición de la ruta: /informacion/index.html
            El servidor web buscará ese archivo dentro del DocumentRoot:
                /var/www/html/informacion/index.html
            Y ese archivo se devuelve.

            Esta es la misión de un servidor web. BUSCAR ARCHIVOS DENTRO DEL DOCUMENT_ROOT Y DEVOLVERLO, según la RUTA SOLICITADA POR EL CLIENTE.

    Lo que pasa es que cuando empezxamos a querer que esos archivos no fueran estáticos, sino generados dinámicamente por un programa, el servidor web tradicional ya no era suficiente.
    Necesitábamos servidores web que NO BUSCASEN YA ARCHIVOS DENTRO DE EL HDD, sino que supieran hablar con un programa que generara el HTML dinámicamente.

        http://servidor:puerto/ruta
        ruta -> ID de un programa que genera HTML dinámicamente

    El servidor web necesita llamar a ese programa, capturar su salida y devolverla al cliente como si fuera un archivo HTML estático.
    Eso si.. estos PROGRAMAS GENERADORES DE HTML, pueden estar escritos en distintos lenguajes de programación, como PHP, Python, Ruby, Java, etc.

    Y lo que hicimos fue crear servidores de apps específicos para cada lenguaje de programación, que se encargaban de ejecutar los programas generadores de HTML y devolver su salida al servidor web.

    Un servidor de apps web JAVA, es un concepto que extiende la idea de un servidor web tradicional. Cuando llega una petición, se busca un PROGRAMA JAVA, se invoca y se captura su salida para devolverla al cliente como si fuera un archivo HTML estático.

    Cliente -> HTTP Request                         -> Servidor de Apps JAVA -> Programa JAVA (1) -> HTML Dinámico -> HTTP Response -> Cliente
                URL que apunta al programa 
                JAVA que generará el HTML dinámico

    Con el tiempo, nos dimos cuenta que muchos de esos programas (1) eran muy similares entre si. Muchos necesitaban de cosas similares, como conectarse a una base de datos, manejar sesiones de usuario, procesar formularios, etc.

    Y empiezan a salir estándares para su desarrollo (JDBC, JMS... -> JEE)
    Y los servidores de apps JAVA empiezan a GANAR MAS PROTAGONISMO en el desarrollo de aplicaciones web, ya que absorben mucha de esa funcionalidad repetitiva, permitiendo a los desarrolladores centrarse en la lógica de negocio de sus aplicaciones. Por ejemplo:
    - Gestión de sesiones de usuario
    - Gestión de conexiones a bases de datos
    - Gestión de conexiones a sistemas de mensajería (JMS)
    - ...

    Y esta es la era de los grandes servidores de aplicaciones JAVA: WebLogic, JBoss, GlassFish, WebSphere, entre otros.

    Los servidores de apps JAVA ganan esa funcionalidad por 2 motivos:
      - Reutilización : Si todos los programas hacen uso de eso, mejor que no haya que programarlo en cada sistema.. que esté unificado en un sitio donde se pueda reusar
      - Porque era su sitio natural... en OPERACIONES!
        - Quién maneja / gestiona / es el encargado de LA APLICACION/CODIGO? DESARROLLO!
        - Quién maneja / gestiona / es el encargado de EL SERVIDOR DE APPS?  OPERACIONES/SISTEMAS!

        Y... quien monta la BBDD? Y quién debe configurar el acceso a BBDD? 
        O ... quién monta un sistema de mensajería, y quién debe configurarlo? y dar el acceso a ese sistema?
            (Hablamos entre otras cosas de rutas y credenciales)             OPERACIONES/SISTEMAS!

            La app necesita de una BBDD. Y esto lo dice DESARROLLO.
            Sistemas PROPORCIONA LA BBDD y se encarga de su configuración. -> Servidores de aplicaciones.

            Por cierto... En algún sitio... o de alguna forma, desarrollo debe decir:
            - Necesito conexión a esta bbdd, o a esta otra
            - Necesito acceso a este sistema de mensajería
            - Necesito acceso a este directorio LDAP

            Y de alguna forma, sistemas debe proporcionar esos accesos y configuraciones necesarias para que la aplicación pueda funcionar correctamente.

            CÓMO PONEMOS DE ACUERDO A DESARROLLO Y OPERACIONES EN LA TERMINOLOGIA?:
                - Desarrollo -> necesito acceso a la BBDD -> BBDD_a <- proporcione acceso <- Sistemas
                                                             ^^^^^
                                                             (nombre lógico)
            Necesitamos estandarizar la forma en que desarrollo solicita recursos y en que sistemas los proporciona.
            Otro estandar al canto!
            JNDI: Java Naming and Directory Interface:
            - Permite a desarrollo solicitar recursos (como BBDD, JMS, LDAP) mediante nombres lógicos.
            - Permite a sistemas proporcionar recursos mediante nombres lógicos, desacoplando la configuración física de la aplicación.
            Ejemplos de nombres jndi:
            - jdbc/miBBDD
            - jms/miCola
            - ldap/miDirectorio

### Sesión / Stateful

En esta forma de trabajo, cuando el servidor genera el html que se manda al cliente, aparece un concepto a gestionar: SESION - ESTADO de la aplicación.

    App Stateful = App que GESTIONA el estado del usuario (sesión)

Imaginad que un usuario accede a una aplciación: HACE LOGIN
- Dónde se guarda el NOMBRE del usuario?
Imaginad que un usuario rellena unos filtros en un formulario, para una búsqueda.
Posteriormente, accede al detalle de un registro que se muestra como resultado de la búsqueda.
Pero después vuelve al listado... y quiere que se estén aplciando en automático los filtros que había seleccionado.
- Dónde se guarda la información de los filtros seleccionados por el usuario?

Todos esos datos se guardan en lo que llamamos la SESION DEL USUARIO.
La sesión es una tabla, como si fuera una tabla de una BBDD, donde se guarda la información temporal del usuario mientras interactúa con la aplicación. Tiene 2 columnas:
- Clave: identifica cada dato que se guarda asociado al usuario (a su sesión)
- Valor: los datos asociados a ese identificador (nombre de usuario, filtros seleccionados, etc.).

    | ID            | Valor           |
    |---------------|-----------------|
    | user_name     | ivan            |
    | filtro_estado | cancelados      |
    | ...           | ...             |

Hay una tabla como esta para cada usuario (en realidad para cada sesión de usuario).
Es decir, un usuario puede estar conectado simultaneamente a la app desde varios ordenadores o dispositivos, y cada conexión tendrá su propia sesión con su propia tabla de estado.

Esa tabla se guarda en el SERVIDOR.. en memoria RAM por defecto. No es algo que queramos persistir en BBDD.
Ahora bien... esto da problemas:
- Memoria... Si tengo 2000 usuarios conectados simultáneamente, cada uno con su propia sesión en memoria, el consumo de RAM puede ser muy alto.
  Cómo lo resolvemos? Este problema no está resuleto. No lo ha estado nunca...
  Lo que hacemos son CHAPUZAS!
    - Asegurar memoria suficiente para un determinado número de usuarios simultáneos.
    - Esos datos, los tendré que borrar en algún momento:
       - Cuando el usuario cierra sesión en el navegador (logout) <- Cosa que los usuarios no suelen hacer
       - Cuando la sesión expira por inactividad (timeout)        <- A la media hora de inactividad se lo borramos... Lo cual es una CHAPUZA!
         Si alguien quiere entrar a los 3 minutos.. VA JODIDO! YA le hemos borrado todo.. que empiece!
         Y si alguien no va a volver a entrar después de una operación, al menos tendré sus datos 30 minutos ocupando espacio... pa'na'
      Pero es lo que hay!
- La Gestión de la Alta Disponibilidad / Escalabilidad. Oracle Coherence!

    En un entorno de producción ya hemos dicho que debemos ofrecer HA.
    La HA es como escribir una carta a los reyes magos. Yo pido... y ya veremos lo que traen!

        Yo me preparo (haré mi mejor esfuerzo) para ofrecerte una determina disponibilidad del sistemna. Habitualmente la medimos en 9s:
            90%         -> Admito tener 36.5 días al año el sistema sin servicio                                                    | €
            99%         -> Admito tener 3.65 días al año el sistema sin servicio        Si soy una peluquería de barrio... ok       | €€
            99.9%       -> Admito tener 8.76 horas al año el sistema sin servicio       Mercadona                                   | €€€€€€
            99.99%      -> Admito tener 52.56 minutos al año el sistema sin servicio    Hospital                                    | €€€€€€€€€€€€€€€€€€€
                                                                                                                                    v
        Esos 9s realmente de lo que me informan es de lo CRITICO que es el sistema.    
        Para tratar de asegurar eso, lo que hacemos es REDUNDAR (REDUNDANCIA)

                Servidores de mi empresa... en red (firewall)                                        En la red del cliente
            --------------------------------------------------------------------------------     ----------------------------------------------
            Servidor de apps 1 
                app 1         <<<     Balanceador de carga     <<<     Proxy Reverso        <<<     Proxy  <<<   Cliente / Usuario: http://URL???
                    RAM <- Tabla de sesión del usuario 1
                                        ^^^^^
                                        Sticky sessions?
            Servidor de apps 2          
                app 1         <<< 

            - Sticky sessions: mecanismo para enrutar las peticiones de un determinado cliente siempre al mismo servidor de aplicaciones, garantizando que la sesión del usuario se mantenga consistente. PRIMER PASO.

                Esto funciona gracias a una cookie que genera el servidor de aplicaciones... y que guarda un dato llamado JSESSIONID, que identifica de manera única la sesión del usuario.

                El servidor de aplciaciones (weblogic) es quien genera esa cookie y asigna el JSESSIONID correspondiente a la sesión del usuario.
                Y ese Identificador se usa para 2 cosas:
                  - Cuando llega una petición al servidor de apps, buscar la tabla de sesión correspondiente al JSESSIONID recibido / al usuario concreto.
                  - Para que el balanceador de carga pueda enrutar correctamente las peticiones del usuario al servidor que YA tiene la sesión activa. (STICKY SESSIONS)
                    - Esto es otra tabla que guarda el balanceador:
                       | JSESSIONID | Servidor asignado |
                       | abc123     | Servidor 1       |
                       | def456     | Servidor 2       |
                Necesitamos poner un servidor de balanceo que sea capaz de generar y procesar/gestionar esta tabla.
                Apache httpd lo permite?       Si, pero si activo el módulo de sticky sessions, debo asegurarme de que la tabla se mantenga consistente y que los servidores de aplicaciones puedan manejar correctamente las sesiones replicadas.
                Oracle me da un apache tuneao que ya viene preparado para manejar sticky sessions y la replicación de sesiones entre servidores de aplicaciones: OHS (Oracle HTTP Server)

            - Si el servidor 1 se cae, el balanceado le manda al servidor 2... pero pierde la sesión (tabla de datos)
              Para evitarlo, Weblogic de serie (este es algo que ofrece weblogic.. que otros NO OFRECEN) replica esa sesion en otro servidor... y en el JSESSIONID correspondiente identifica los servidores donde la sesión está replicada. De forma que el balanceador puede redirigir la petición a un servidor que tenga la sesión replicada si el principal cae, evitando la pérdida de datos.

            - Me puede interesar replicar la sesión en TODOS los servidores de aplicaciones, de forma que si cualquiera de ellos cae, otro servidor tenga la sesión disponible y no se pierdan los datos del usuario. Pero mantener todas esas sesiones / tablas sincronizadas en tiempo real... es complejo!
                Esto es lo que nos hace ORACLE COHERENCE, que permite replicar y sincronizar las sesiones entre todos los servidores de aplicaciones de manera eficiente.




Con el tiempo... la forma en la que se desarrollan apps ha cambiado. Y mucho.
Pero no ha cambiado por capricho.. Ha cambiado porque el mundo ha cambiado! Y por ende, la forma de crear apps también ha tenido que adaptarse.

Decíamos que el servidor es el que genera el HTML... que es consumido por el cliente dentro de su navegador.
Lo que pasa es que hoy en día... hay MUCHOS programas que usan los CLIENTES, más allá del navegador!
De hecho el NAVEGADOR YA NO ES EL PROGRAMA FAVORITO para muchas aplicaciones.

Hoy en día tiramos mucho de Apps NATIVAS para teléfonos móviles (iOS, Android), también para escritorio (Windows, macOS, Linux), dispositivos inteligentes/asistentes de voz: Alexa, Google Home, Siri, etc. Sistemas de voz interactivos.

Las apps nativas de teléfonos, etc... no hablan HTML.

HTML es un lenguaje pensado para RENDERIZAR DOCUMENTOS POR PANTALLA, dentro de un navegador web.
Una app de teléfono tiene una estructura muy diferente de la de un documento HTML / navegador.
Ni hablemos de un asistente de voz.
Imaginad a Siri o similar pidiendo datos al servidor y el servidor contestando en HTML:
- Párrafo, Titular, Negrita, Tabl, Fuente Arial , tamaño 12 px... Color rojo...
- El SIRI FLIPA! Dice.. si yo lo que necesito es un AUDIO... para hablar... Por quién me has tomado servidor? por un humano de esos o qué?

La SIRI, Alexa, App de teléfono.. incluso NAVEGADOR, lo que necesitan son los DATOS! En bruto!
Ya los pondrán en pantalla (o altavoz!) como sea mejor.

Hoy en día, las apps que montamos tienden a no generar HTML, sino JSON, que es un lenguaje de intercambio de datos en bruto, fácil de consumir por cualquier tipo de cliente.
Eso no significa que los navegadores hayan dejado de tener sentido. Ni que dejen de renderizar HTML. Lo que pasa es que los navegadores hoy en día RENDERIZAN SU PROPIO HTML.
El HTML hoy ne día se genera por programas JS dentro del navegador. Y esto tiene ventajas ENORMES:
- Separación de responsabilidades: el servidor se encarga de los datos, el cliente de la presentación. Y cada cliente puede presentar los datos de la manera que considere más adecuada.
- Menor carga del servidor: al no tener que generar HTML, el servidor se centra en proporcionar los datos necesarios, reduciendo su trabajo y consumo de recursos ->  Si el servidor YA NO GENERA EL HTML, tampoco NECESITA GESTIONAR EL ESTADO. No necesita tener SESIONES de usuario. Esa responsabilidad se traslada al cliente... y allí RA (incluso almacenamiento persistente) SOBRA, a expuertas! 
  - Un usuario tiene un movil con 8Gbs de RAM y un snapdragon de 8 cores... Para mirar una cutriapp sencilla, le sobran recursos por todos lados!
- Experiencia de usuario más fluida: el cliente puede actualizar la interfaz sin recargar toda la página.
- Facilidad para crear aplicaciones multiplataforma: los mismos datos pueden ser consumidos por apps nativas, asistentes de voz y navegadores.

### Stateful -> Stateless (en el cambio los servidores de apps dejan de generar HTML)

La GESTION de la sesión del usuario (esa tabla con información de cada usuario conectado) pasa del servidor al cliente. Ahora es el cliente quien mantiene su propio estado, y el servidor se limita a proporcionar los datos necesarios sin preocuparse por quién los solicita ni en qué momento.

Los servidores de apps tenían utilidades MUY DESARROLLADAS para este tinglao... Y no son cosas evidentes.
Pero que hoy en día han quedado DESFASADAS, SIN USO... YA que es el cliente quien mantiene el estado y no el servidor.
Al menos en apps nuevas ( o montadas con nuevas arquitecturas!)... sigue habiendo apps legacy y entornos legacy que todavía dependen de la gestión de estado en el servidor. Y esto es complejo.

En general CUALQUIER APP que genera HTML en servidor es STATEFUL por naturaleza, ya que necesita mantener el estado del usuario en el servidor para poder generar la página correcta en cada petición.
Las que generan JSON para que a nivel del cliente se genere el HTML suelen ser STATELESS, ya que el servidor no necesita mantener información sobre el estado del usuario entre peticiones. El cliente se encarga de gestionar su propio estado y de renderizar la interfaz según los datos recibidos.

        HttpSession (si la app usa esto -> STATEFUL)
            ^^
            Este concepto (objeto/API) se define en JEE


### Escalabilidad

    > App1: Cualquier app departamental
        Día 1 :       100 usuarios
        Día 100 :     102 usuarios      En un escenario como este NO NECESITO ESCALABILIDAD
        Día 1000 :    98 usuarios

    > App2: Una app que va teniendo éxito... se va usando más
        Día 1 :       100 usuarios
        Día 100 :     1000 usuarios         Escalabilidad necesaria: Escalabilidad Vertical: MAS MAQUINA!.. Si llego al límite... Pon otra al lado!... 4 máquinas.
        Día 1000 :    10000 usuarios

    > App3: De hecho esto es lo normal a día de hoy! <- INTERNET!
        Día n:        100 usuario
        Día n+1:      1.000.000 usuarios
        Día n+2:      0 usuarios
        Día n+3:      10.000.000 usuarios

        Entradas, BlackFriday,...

        Web telepi: 

            00:00           Usuarios     0
            06:00           Usuarios     0
            10:00           Usuarios     4
            14:00           Usuarios     1000
            16:30           Usuarios     50
            18:00           Usuarios     300
            20:30 Madrid vs Barça:       100000000
            23:30:           Usuarios    0

            A qué dimensiono aquí?
            - Si dimensiono al valle... cuando llegan los pedidos (PASTA) no atiendo
            - Si dimensiono al pico...  estoy tirando pasta la mayor parte del tiempo

          Aquí cambia la cosa: Aquí necesito escalabilidad HORIZONTAL: MAS MAQUINAS o MENOS! 
            Quiero clusters FLEXIBLES... que cambien por HORAS/MINUTOS
            Quiero ahora 2 servidores FISICOS! Con weblogics corriendo (2 mínimo HA)
            A la hora quizás necesito 10 servidores físicos... con weblogics corriendo 

            Weblogic me da esta flexibilidad? NO ESTA PENSADO PARA ESTO!
            Está pensado para tener una app crítica, con cada vez más usuarios... y tenmer 4 servidores físicos, en activo/activo.
            PERO ESTE YA NO ES EL MUNDO EN EL QUE VIVIMOS! Al menos el grueso del mundo!
            Quién resuelve eso:
              - Clouds
              - Kubernetes

    En WL 15... se ha hehco un esfuerzo por integrar BIEN WebLogic en Kubernetes.

## JAVA

Qué es java?
- Un lenguaje de programación
- Un programa que permite ejecutar aplicaciones escritas en otro lenguaje de programación llamado Byte-Code
   ^^^ Esto es lo que normalmente instalamos

De hecho.. que tal le va a Java como lenguaje de programación? Le va bien o mal?

Años 2000... 2000-2005... JAVA se presentaba como el lenguaje del futuro. Todo el mundo quería aprender JAVA... Solo se hablaba de JAVA. Y cualquier nuevo desarrollo se hacía en JAVA:
- App web: JAVA
- App embebidas: JAVA ME
- App de escritorio: JAVA (Swing, AWT)
- App móviles: JAVA (Android)

Año 2026:  Todo el mundo quiere aprender JAVA? NO... hay otros lenguajes que se estudian Y USAN mucho más que java. Java es el 4º lenguaje más usado a día de hoy (PYTHON, JS, TS, JAVA)
- App web: 
  - Backend (REST-> JSON):                 Java (Spring Boot)
                                            Para apps web, lo que embebe es un TOMCAT (servidor de aplicaciones Java)   
  - Frontal:                               JS/TS (React, Angular, Vue)
- App embebidas:                           C, C++, **Python**
- App de escritorio:                       VB, C#, JS
- App móviles: 
  - Apple (iOS) :                          Swift
  - Android:                               Kotlin
- BigData:                                 Python, Scala

Qué ha paso en 26 años?

### Versiones de JAVA

- Java 1.0 (1996)
- Java 1.1 (1997)
  < Empecé yo con JAVA 1.1
- Java 1.2 (1998)
- Java 1.3 (2000)
- Java 1.4 (2002)
- Java 1.5 (2004)
- Java 1.6 (2006)
-------------               5 años
            Compra de Sun Microsystems por Oracle
- Java 1.7 (2011)
                            3 años                          11 años: 3 versiones de JAVA
- Java 1.8 (2014)                                           Menudos 11 años: Explosión del mundo web + Explosión de los smartphones
                            3 años 
        Con java 1.8 a Oracle se le ocurre decir: A partir de ahora la JVM de Oracle de PAGO!
            Para usuarios particulares: 25$ / año   DATOS APROXIMADOS
            Para empresas: 50$ / CPU / mes

            La JVM se convierte en un estandar... Y salen muchas implementaciones: 
            - OpenJDK
            - AdoptOpenJDK
            - Amazon Corretto
            - Azul Zulu
            - GraalVM
            - Temurin Eclipse
            - Oracle JDK
            Se dona JEE a la fundación Jakarta -> Jakarta EE

            Que salgan 2 versiones de JAVA (como lenguaje de programación) al año
-------------
- Java 9   (2017)
- Java 10  (2018)
- Java 11  (2018) LTS
- Java 12  (2019)
- Java 13  (2019)
- Java 14  (2020)
- Java 15  (2020)  Frecuencia mucho mayor: cada 6 meses una nueva versión. Cada 2 años una LTS
- Java 16  (2021)
- Java 17  (2021) LTS    <- WebLogic 15
- Java 18  (2022)
- Java 19  (2022)
- Java 20  (2023)
- Java 21  (2023) LTS                           <- Virtual Threads
- Java 22  (2024)
- Java 23  (2024)
- Java 24  (2025)
- Java 25  (2025) LTS
- Java 26  (2026)
- Java 27  (2026)

Hudson -> jenkins

    .java   -> javac   -> .class (bytecode) -> Interpretado en tiempo de ejecución por -> JVM (Java Virtual Machine)
    .kotlin -> kotlinc -> .class (bytecode) -> Interpretado en tiempo de ejecución por -> JVM (Java Virtual Machine)
    .scala  -> scalac  -> .class (bytecode) -> Interpretado en tiempo de ejecución por -> JVM (Java Virtual Machine)

### Gestión de Memoria (GC)

Que tal se le da al Java lo de la mamoria? Traga mucha o no?

```java
String texto = "Hola";
    //       ->
    // Asignamos la variable texto al valor "hola"
```

Texto es una variable. Qué es una variable? El concepto de variable cambia de lenguaje en lenguaje.
En C, Fortran, Ada... una variable es una región de memoria que almacena un valor.
    En estos lenguajes, aplica decir: Asigno el valor X a mi variable. Es decir, coloco ese valor en una ubicación de memoria RAM, a la que denomino con el nombre de mi variable
Pero en JAVA, PYTHON, JS, TS, una variable es otra cosa!
Una variable es una referencia a un dato guardado en RAM... Tiene más que ver con el concepto de PUNTERO en el lenguaje C.


1. "Hola"           Este código pone el texto "Hola" en algún sitio de la memoria RAM. La memoria RAM es como un cuadeno de CUADRICULA.
2. "String texto"   Esto crea una variable que llamamos texto. Y que puede apuntar a objetos de tipo String (textos)
                    Si la RAM es como un cuaderno de cuadrícula, una variable es como un POSTIT.
                    Hemos cogido un postit del taco de los postits VERDES (String) ... luego hay postits rojos, rosas, amarillos (otros tipos de datos)
                    En el postit(la variable) lo que escribo es "texto" no "Hola"
3. =                Asignamos la variable al dato.
                    Pegamos el postit "texto" en la página de la RAM, al lado de la cuadrícula donde está el valor "Hola"

```java
texto = "Adios";
```
1. "Adios"          Este código pone el texto "Adios" en algún sitio de la memoria RAM.
                    Dónde se guarda ese texto? En el mismo sitio donde estaba escrito "Hola" o en otro? En otro.
                    Si fuera C, Ada... se guardaría en el mismo sitio de memoria donde estaba "Hola".
                    La variable es UN HUECO EN LA MEMOPRIA QUE RELLENO CON EL DATO QUE ME INTERESA.
                    Pero en Java, no... En Java ese dato se guarda en otro sitio.
                    Y llegados a este punto, cuántos datos de tipo texto tengo en la memoria RAM? Dos: "Hola" y "Adios"
2. texto =          Aquí MOVEMOS EL POSTIT. Reasignamos la variable
                    Despegamos la variable de donde estaba (al lado del Hola) y la pegamos al lado del Adios
                        Al mover el postit, el dato "Hola" queda huérfano de variable. Ninguna variable apunta a él.
                        Y al ocurrir esto, se convierte en BASURA (es irrecuperable).
                        Y quizás.. o quizás no... npi, en un momento dado entre el Garbage Collector (el recolector de basura de la JVM) a borrar ese dato y liberar la memoria.
                
Si este programa le hubieramos hecho en C, necesitaría la MITAD de RAM que por haberlo hecho en JAVA.
Eso es bueno o malo? Los desarrolladores, que somo a veces un poco cachondos... y poco concretos... a esto le llamaríamos un FEATURE de JAVA!
JAVA se diseó intencionalmente ASI! Se diseño para hacer un abuso de la memoria RAM!
Tiene esto sentido? Lo que no tendría sentido es lo contrario... Ya existía un lenguaje casi con la misma sintaxis que java que hacía un. uso HIPER-OPTIMIZADO de la memoria RAM: C++.
Lo que buscábamos era un lenguaje distinto.
Por qué?
C++, que hace una gestión MUY EFICIENTE DE LA MEMORIA RAM es un tostón!
Hay que reservar espacio en memoria.. luego usarlo. Si ya no me hace falta, liberarlo...
En c++: alloc , malloc, free... todo manual. Esto es muy complicado.
A la mínima que se me olvidaba liberar un espacio de memoria -> Memory Leak (y la app crece en memoria SIN LIMITE!)

Y la solución fue automatizar el proceso de gestión de RAM... a cambio de un mayor uso de RAM.

Hacer ese programa en C++, quizás necesita 300 horas... de un desarrollador con amplios y profundos conocimientos de desarrollo de software (60€/hora) = 18.000€
Hacer ese programa en java, necesitará 200 horas... de un desarrollador con menos conocimientos de desarrollo de software (50€/hora) = 10.000€

    18.000 - 10.000 = 8.000 ... Me da de sobra para comprar un par de pastillas de RAM para el servidor.. y me sigue sobrando pasta!

Y esta fué la desisión de JAVA.
Hago un sistema PEOR, pero que sale más barato!
Es raro?
- H&M / Primark  -  Sastre a medida
  Baja calidad      Alta calidad
  Barato            Caro

Las apps JAVA tragan RAM? A KILOS. Y vivimos con ello!
Y a veces negocio me dice: PON MAS RAM! Y yo digo... son 1000€... Pero el dice... si no quieres más RAM... lo hago en C++... Pero entonces la app cuesta +8000€
Decisión: MAS RAM!

Dicho esto... la cosa resultó no ser tan sencilla.
Y muchos desarrolladores ahora ni siquiera entienden este proceso.. que se gestiona en automático.
Y a veces, sin darse cuenta, datos que no necesitan siguen teniendo en su programa de alguna forma referencias a datos que están en RAM... y resuelta que entonces el GC no los borra / libera... Y de nuevo nos aparecen MEMORY LEAKS...
Y es algo que vemos en muchas apps.. que su memoria crece ahast el infinito... Pero es peor que en C++... porque crece un ritmo mucho más alto!

Esto pasa y mucho.

Soluciones para este problema:
- Buena: Que el desarrollador averigüe donde está el memory leak... y lo resuelva.
         CARO! Muchas horas.,.. para poco rédito
- CHAPUZA: Pegar un reinicio al Weblogic cada X días en horarios que no moleste. Esto es una ñapa! Pero... funciona... Coste ínfimo.
  Desde el punto de vista de sistemas FRUSTRANTE! Por que mierdas no arreglan la app?
  Respuesta: porque sale más barato que tu le pegues un reinicio!

No obstante, esto no implica que no vayamos a hablar del GC, de la gestión de memoria en JAVA y de utilidades para identificar Memory Leaks.

Los programas, usan la memoria RAM para muchas cosas:
- Ubicar el propio código del programa (todo el código del programa sube a ram)
- Cada operación que se hace, se registra en RAM mientras se hace.
  - Una función llama a otra... que llama a otra... que llama a otra... Y de va dejando TRAZA de ese flujo.,.. entre otras cosas, por si hay un problema
  Esto se llama el Thread Stack o pila de ejecución de hilos.
- Guardar datos temporales... llega un usuario, pide un listado... sehace query a la BBDD... se transforma en HTML y se devuelve al usuario.
  Ese trabajo se va componiendo en RAM... cuando se acabe el trabajo (es atendida la petición de un usuario) se borran esos datos.
- Cache: Tener datos a mano, que nos ha costado sacar de su origen... y poder devolverlos/usarlos más rápido (y barato) la próxima vez.

En general la cache es donde nos encontramos los memory leaks. El 90% de los problemas de memoria en JAVA están aquí!

En JAVA... la cosa es un poco más compleja.con respecto a la gestión de la RAM.
JVM: Java Virtual Machine. Se llama Virtual Machine, porque es una MAQUINA VIRTUAL... como las que levanto con VirtualBox o con KVM.. o con HyperV..

Cuando monto una VM con virtualBox... defino su memoria RAM... la memoria RAM de la máquina virtual. Ahora bien... 
les significa que la RAM que he dado a la máquina virtual esté toda en un uso por los programas que corren dentro?
Si le he dado 8Gbs a la VM... los 8 Gbs realmente están siendo usados por los programas que corren dentro? NO necesariamente.
A nivel de SO del host SI... están ocupados los 8gbs...pero eso no significa que internamente se estén usando.
Desde el host puedo ver como está la memoria dentro de la VM? NO
Con JAVA pasa lo mismo. Una cosa es la RAM que configuro a la JVM y otra lo que usa internamente.Y esto complica las cosas.
Además, en JAVA hay varias zonas de RAM que se gestionan de forma independiente y que se dedican a usos independientes: PERM, HEAP, (Eden, Old).


### Hilos - Threads