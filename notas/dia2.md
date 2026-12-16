
# Notas sobre la consola

La consola antigua tenía problemas de seguridad muy graves.
En versión 12.2.1 se añade un api REST a Weblogic, para poder acceder a todas las funcionalidades de Weblogic de forma automática y programática, sin necesidad de usar la consola web.
El remote Console sale en WL14 (coexistiendo con la consola antigua). En WL15, la clásica la liquidan.
Esa Remote console lo que hace es uso del API REST de Weblogic para interactuar con el servidor de forma segura y programática, evitando los problemas de seguridad que tenía la consola antigua.
Al Ir a Jakarta EE 9, había que reescribir muchas partes de la consola... Pasaron... y pusieron una interfaz web fachada del api rest que habían creado.

---

# Memoria

HOST                    Memoria RAM
    SO - RHEL           Memoria RAM SO
                        Memoria RAM a nivel del HOST que se usa para cache y buffers, de los que se beneficia el Weblogic y mis apps
    JVM                 Memoria RAM reservada para la JVM
        Weblogic        Memoria RAM usada por Weblogic + Memoria RAM usada por las apps

Memoria Reservada para la JVM se usa para muchas cosas:
- Para poner el código de la aplicación y del propio Weblogic en memoria -> PERM (región de memoria de la JVM que almacena clases y metadatos)
- Para la pila de ejecución de los hilos -> STACK (memoria usada por cada hilo para su pila de ejecución)
- Para la memoria dinámica de los objetos -> HEAP (memoria donde se crean los objetos de la aplicación y del Weblogic):
  - Datos de trabajo                            EDEN
  - Cache                                       OLD

Se crea un dato nuevo -> EDEN -> Young Generation
Y esa región en un momento dado se llena o acerca al límite... Y entra el GC (Garbage Collector) para liberar memoria en EDEN y mover objetos a OLD si es necesario. Ocurren 2 cosas:
    - Se borra basura
    - Datos que no se borran, se mueven a OLD
      NOTA: A prior, los datos que se guardan en una cache, se mantienen más tiempo en RAM... y suelen terminar en el OLD (Este es el supuesto) 
Esto es Garbage Collector de primer nivel... Muy rápido.. que solo actúa a nivel del EDEN.

Hay otro mecanismo de Garbage Collection que actúa a nivel del OLD, conocido como Major GC. Este es más lento que el Minor GC, ya que implica revisar y limpiar objetos que han sobrevivido más tiempo en la memoria.

El OLD ocupa un % de RAM mucho mayor que el EDEN, ya que almacena objetos que han sobrevivido a múltiples ciclos de recolección en EDEN y que se consideran de larga duración. Por esta razón, el Major GC que limpia el OLD es más costoso en términos de tiempo y recursos que el Minor GC.

Una gráfica de uso de memoria en JAVA suele parecer el filo de un cuchillo de sierra. ESTO ES LO SANO, lo normal.
Lo que tengo que fijarme es en 2 cosas:
- Lo cerca que están esos dientes de sierra entre sí (frecuencia de los ciclos de GC)
- La altura de los dientes de sierra (cantidad de memoria liberada en cada ciclo de GC)
Que entre el GC es lo normal. Es sano... Lo malo es que entre de continuo y que no sea capaz de liberar sufiente memoria -> PROBLEMA!

Lo normal en sistemas en producción es de vez en cuando ver una caída más dramática en la memoria, seguida de una recuperación gracias al Major GC. Esto también hay que controlarlo... Que haya Major GC es sano... pero de nuevo:
- Que no ocurra de manera continua y que el Major GC sea capaz de liberar suficiente memoria.

Java tiene mala leche.. porque no se queda de repente sin memoria. No es un ON -> OFF. Tengo memoria y de repente NO la tengo.

En general va emperorando la situación poco a poco... hasta llegar un momento que se rdegrada mucho el rendimiento... Y mucho es mucho!
Esto es lo que se conoce como "GC thrashing" o "GC en bucle", donde la JVM pasa más tiempo recolectando basura que ejecutando la aplicación.
Hasta un momento que ya ni responde... Pero pueden pasar horas en ese proceso de degradación.  -> MEMORY LEAK

Ante un memory leak:
- SOLUCION INMEDIATA: REINICIO DEL SERVIDOR DE APPS
- SOLUCION A LARGO PLAZO: IDENTIFICAR Y CORREGIR LA FUGA DE MEMORIA EN EL CÓDIGO DE LA APLICACIÓN. Se hará o no!

Otra cosa es que realmente vaya corto de RAM. Si voy corto de RAM, la JVM no tiene espacio suficiente para ir generando BASURA (que esto es bueno). Necesitamos espacio en RAM para generar basura.
Es importante identificar la linea base de la app. Es el mínimo que necesitala app para CARGAR! Y ojo:
- Una cosa es el código -> PERM (no estamos hablando de esto)
- Otra cosa son los DATOS mínimos que la app necesita para funcionar -> HEAP
La identifico por el valle de los dientes.

Cuanto hueco necesito para basura??? Ni idea!
Depende del uso de la app.
- Genero un informe Excel.. y me tengo que traer 10k datos de la BBDD.. pues eso va a RAM.. y cuando he acabado de generar el informe -> BASURA
- Se hacen muchos de estos en paralelo? haciendo búsquedas grandes?

Cuantas más operaciones de este estilo... más RAM necesitaré para poder generar basura sin quedarme sin memoria.

Más memoria RAM... solo hará que el GC entre con menos frecuencia... Quiero esto? No necesariamente. Prefiero que entre con más frecuencia... y no tener tanta RAM en uso... no merece la pena.

A JAVA le pasa como a las BBDD. Una BBDD es un agujero negro de RAM. Si dejo libertad a la BBDD se come toda la memoria RAM del universo! De hecho del MULTIVERSO!

ORACLE -> 20Gbs de RAM
       -> 40Gbs de RAM              Hit de Cache del 92%                 AQUI CORTO LA RAM. ya no pongo más!
       -> 400Gbs de RAM
       -> 4Tbs de RAM               Hit de cache del 99%                 No hay mejora real en rendimiento


En una aplicación SIN MEMORY LEAKs, el determinar la cantidad ideal de RAM para obtener un determinado RENDIMIENTO y carga de trabajo es complejo -> ESTUDIO SERIO.

En ciertas versiones de java aparecen otras dos zonas (1 como concepto) entre el EDEN y el OLD:
- Survivor Space (S0 y S1): Espacios donde los objetos que sobreviven al GC en EDEN son movidos antes de ser promovidos al OLD.

## Memoria RAM reservada para la JVM

Java permite controlarla con 2 parametros principales (a nivel del heap):
- `-Xms` : Tamaño inicial del heap
- `-Xmx` : Tamaño máximo del heap
Cuál es la recomendación en JAVA? Que sean iguales... Si vas a tragar 3Gbs, reservalos desde el principio.. a ver si cuando los necesites no los tienes disponibles.

## Sobre las nuevas versiones

Antiguamente se distribuían 2 paquetes con la JVM:
- JRE - JVM para ejecución
- JDK - Utilidades adicionales para compilar, depurar y ejecutar aplicaciones Java

Hoy en día solo hay un paquete: JDK

En Weblogic.. y en general en cualquier web app server que hacía falta? JDK.
Muchas apps de Java, especialmente las más antiguas hacian uso de JSPs, JFC y otras librerías que requerían compilar en tiempo de ejecución.
Por eso, tener el JDK disponible en el servidor era necesario.

Hoy en día no hay problema... porque tenemos solo JDK.

## Hilos - Threads y los pools (Cambios en las versiones más recientes de WLogic y de JAVA)

Si bien, los cambios que ha habido a nivel de JAVA, por defecto no se usan en WebLogic... están disponibles.. pero yo diría que más en modo experimental -> Virtual Threads (Java 21).

Los hilos de ejecución (Threads) son los encargados de llevar el código de un programa a CPU para su ejecución.
Se gestionan por el Sistema Operativo.

Cuando arranco un programa, se abre un PROCESO.... y dentro de ese proceso puedo abrir uno o mucho hilos de ejecución.
Cada hilo me permite llevar una unidad de trabajo independiente a una CPU.
Como mucho puedo ejecutar en paralelo tantos hilos como núcleos de CPU tenga disponibles. Hay CPUs (casi todas hoy en día) que permiten que una core ejecute más de un hilo simultáneamente (Hyper-Threading en Intel, SMT en AMD). Normnalmente 2 hilos de ejecución por core.
Si tengo un procesador con 12 cores... Podré ejecutar en paralelo 24 hilos.
Puedo ejecutar mi programa 24 veces en paralelo.

A nivel de un servidor esto es importante. Cada petición HTTP que se hace es procesada por un hilo.
Dependiendo de cuántos hilos tenga disponibles, más o menos trabajo en paralelo puedo atender.

Las BBDD trabajan así? Oracle trabaja así? NO  
En Oracle cada conexión es un PROCESO! Y esto hay que tenerlo en cuenta.. sobre todo a la hora de configurar el pool de conexiones a BBDD.
Los hilos comparten RAM dentro del mismo proceso, pero hilos de procesos separados "a priori" no comparten memoria RAM, tienen su propia memoria RAM. El sistema operativo ofrece mecanismos para permitir que hilos de distintos procesos compartan RAM (esto es complejo de desarrollar): SHARED MEMORY. Oracle hace uso intensivo de este concepto: SGA (System Global Area). Luego en oracle, cada proceso tiene su propia memoria privada además de la compartida en la SGA (PGA).

En el weblogic esto no pasa... no hay nada ni parecido. Solo hay un proceso por aplicacion/servidor/instancia, y dentro de ese proceso se gestionan todos los hilos que atienden las peticiones HTTP. Y todos esos hilos comparten memoria RAM.

Otro concepto:
Un hilo no siempre está haciendo uso de la CPU. Hay muchos momentos en los que puede estar a la ESPERA.
Por ejemplo, cuando espera una respuesta de la BBDD, o cuando espera que llegue un dato desde la red. Cuando estoy leyendo del HDD.
En la práctica puedo abrir muchos más hilos que cores tengo disponibles.

Puedo tener 12 cores... cada uno procesar 2 hilos en paralelo, esto da una capacidad de 24 hilos en paralelo... pero puede ser que quiera abrir 100 hilos en mi app.

De qué depende cúantos hilos voy a poder abrir en mi aplicación? Esto es un dato que puedo (podía más bien.. sigo pudiendo pero ya no lo hago tanto en las últimas versiones de Weblogic) configurar.
Del tiempo que los hilos estén ESPERANDO. Cuanto más tiempo pasen esperando, más hilos puedo abrir sin saturar la CPU.

Imaginad que una petición al servidor tarda 1000ms en completarse.
Pero de esos 1000ms, 750ms el hilo está esperando respuesta de BBDD. El hilo solo está rabajando un 25% del tiempo.
Por ende... si mi máquina tenía capacidad para 24 hilos paralelos, pero cada hilo solo está trabajando un 25% del tiempo, en la práctica podré abrir hasta 24 x 4 = 96 hilos sin saturar la CPU.

Qué pasa si abro más hilos de esos? LA CPU estará saturada y no podrá rocesar todos esos hilos.. y entonces:
- Es necesario que el SO empiece a encolar las peticiones de trabajo de los hilos a la CPU (scheduling), y esto empeora rendimiento.
  Linux es un Sistema Operativo de TIEMPO COMPARTIDO, lo que significa que la CPU se va repartiendo entre todos los hilos que necesitan ejecutarse, dando la impresión de que todos se ejecutan en paralelo, aunque en realidad solo se ejecutan tantos hilos como cores disponibles.
  Esto implica que si abro demasiados hilos, el SO va metiendo paquetITOS de trabajo a la CPU de manera intercalada, lo que puede generar overhead y reducir el rendimiento global de la aplicación.
- En paralelo, esos hilos irán dejando trabajo en pausa... y ese trabajo será sobre datos! Y esos datos ocuparán espacio en RAM -> Necesito más RAM (para tener un peor RENDIMIENTO)
  Si en lugar de 96 hilos pongo 192 hilos, necesitaré el doble de RAM para almacenar los datos temporales... y el sistema irá más lento que si hubiera puesto 96 hilos.
  Además es más grave.... Porque como cada hilo tardará más tiempo en acabar su trabajo (por el reparto de la CPU entre más hilos), los datos temporales estarán ocupando RAM durante más tiempo, lo que incrementa aún más la necesidad de memoria y puede degradar significativamente el rendimiento global del sistema.

Es muy importante determinarla cantidad de hilos óptima para mi sistema.
Esto es complejo... porque yo he puesto un ejemplo, que el hilo está en reposo el 75% del tiempo...
Pero eso depende de cada petición concreta que se hace. Cada petición tendrá su hilo parado un determinado tiempo. Y esto depende totalmente del tipo de interacción que esté haciendo el usuario con el sistema... Un sistema tiene 100 pantallas... Cada una tardará lo que tarde.. y hará más o menos queries.. más o menos grandes..

Lo único que puedo hacer es monitorizar el uso de CPU... y necesito ajustarlo lo más posible al 100% sin llegar a saturarla. Pero es mucho más complejo. Por qué?
Quiero realmente llevar la CPU al 99%? NO. Aquí entra otro concepto del que ya hemos hablado: ALTA DISPONIBILIDAD.

Imaginad que tengo 2 nodos (instancias de weblogic) en cluster...
> Escenario 1:
>   Nodo1: 45% de uso de CPU
>   Nodo2: 60% de uso de CPU

Qué tal estamos aquí? ESTAMOS FATAL! Tengo los pelos como escarpias... no duermo! Cuál es el problema?
Si el nodo 2 cae... el nodo 1 es capaz de asumir toda la carga de trabajo? NO!

En general, no nos volvemos locos con el ajuste del pool de ejecutores. Porque es muy complejo.
Lo que si debo garantizar es que SI SOLO QUEDA EL MINIMO DE SERVIDORES QUE TENGO DEFINIDO PARA CUMPLIR CON EL SLA, esos servidores sean capaces de asumir toda la carga de trabajo sin saturarse.

Depende del sistema... me la jugaré a más o menos servidores.
Yo conozco casos de apps que ruedan en 4 servidores... y que están dimensionados de forma que si se caen 3 de ellos, el que quede sea capaz de asumir toda la carga de trabajo sin saturarse.

POD         2cpu      4Gbs
Quiero entre 2 y 14 de estos.

En Weblogic lo que tenemos es un pool de ejecutores (thread pool) que se encarga de gestionar los hilos que ejecutan las peticiones HTTP.


    Clientes -> peticiones -> COLA <- POOL DE EJECUTORES -> procesan las peticiones y desvuelven respuesta al cliente
                                        Hilo 1              Cuando acaban, quedan libres y toman otra petición de la cola.
                                        Hilo 2
                                        ...
                                        Hilo 100

    Esa cola hay que monitorizarla... Si es muy grande me planteao el subir el tamaño del pool de ejecutores.. sin sobresaturar CPU (y cumpliendo cuotas de HA)

    Antiguamente esto se CONFIGURABA en Weblogic.. el tamaño del pool:
    - Tamaño inicial
    - Tamaño máximo
    - Los incrementos que se hacían.
    - Tiempo de inactiviudad antes de matar hilos inactivos
    Hoy en día hay una configuración AUTOMATICA POR PARTE DE WEBLOGIC... lo normal es dejarle a él.. Es complejo. 

## Luego tenemos otro concepto: POOL DE CONEXIONES A BBDD

Y este es complejo también.

La mayor parte de las esperas de los hilos vienen determinadas por accesos a la base de datos.
Cuantas más conexiones paralelas pueda hacer a BBDD más rápido van a responder los hilos a los usuarios.

El problema es que a nivel de BBDD cada conexión es un proceso!
Si abro demasiadas conexiones reviento la RAM de la base de datos.
A nivel de BBDD tengo que determinar el máximo de conexiones que puedo soportar. QUIEN MANDA ES BBDD.
Entonces.. mi pool viene determinado por eso.
El problema.. que muchas veces mi BBDD no ofrece servicio solo a una app. 
Ofrece servicio a muchas apps.
Y entonces he de repartir esas conexiones entre todas las apps.
Y en general necesito un valor mucho más bajo que el de las conexiones máximas que permita la bbdd... para compartirlas.. ya que cada app tendrá su pool de conexiones. (Esto dependede si las apps las tengo en los mismos servidores o no de weblogic). Si están en los mismos servidores peuden compartir pool..y se hace más sencillo configurarlo.
Si no están en los mismos servidores, cada app tendrá su propio pool y habrá que dimensionarlo cuidadosamente para no saturar la BBDD.

Este tamaño de pool condiciona también el número de hilos que me interesa abrir.
Si no soy capaz de sacar más de X consultas a BBDD, no tiene sentido abrir muchos más hilos. La BBDD Es cuello de botella.
Abrir más hilos solo aporta consumo extra de RAM en Weblogic, pero no mejor rendimiento, que viene marcado por la BBDD.

Hacer un estudio serio de todo esto es muy complejo... y solemos ser más REACTIVOs que PROACTIVOs.
Tiramos con unos valores que sacamos de la chistera! (4 simulaciones)
Y vamos viendo si hay problemas con el tiempo... 
Lo importante es si hay problemas entender qué puedo tocar y que impacto va a tener (o sobre qué puede tener impacto).

### Prepared Statements

Esto tiene que ver con DESARROLLO... no es algo que yo habilito por mi cuenta. Tiene que se consensuado con desarrollo.

Cuando mando una query a la BBDD, lo primero que necesita hacer la BBDD es parsear la query, validarla y determinar un plan de ejecución.
Este proceso es a veces más pesado que la ejecución en si.

Para queries que se hacen muchas veces, los desarrollares puede utilizar Prepared Statements, que permiten a la BBDD parsear y validar la query una sola vez y reutilizar el plan de ejecución en cada ejecución posterior. Esto mejora el rendimiento y reduce la carga en la BBDD.

```java
PreparedStatement ps = connection.prepareStatement("SELECT * FROM users WHERE id = ?");
ps.setInt(1, userId);
ResultSet rs = ps.executeQuery();
```

A anivel de weblogic lo que puedo es configurar el tamaño de cache de Prepared Statements, para que se reutilicen y no se tenga que parsear y validar la query cada vez.

Esto solo tiene sentido (efecto) si los desarrolladores utilizan Prepared Statements en su código. Si no hacen uso de ello, no vale para nada lo que ponga aquí!

## Proyecto Jigsaw en Java 9 -> (Java 11 LTS)

Aquí aparece la MODULARIZACION DE LA máquina Virtual de Java (JVM), que es uno de los cambios importantes introducidos con el Proyecto Jigsaw en Java 9 y que se mantiene en Java 11 LTS, y Java 17, 21...
Pretende resolver varios problemas que teníamos en java, tanto a nivel de lenguaje como a nivel de la plataforma y la máquina virtual.
La idea es que JAVA incorpora MUCHAS LIBRERIAS que pueden utilizarse por los desarrolladores para crear sus aplicaciones.
Esas librerías es lo que conocemos como el API de Java.
Y esas librerías se incluyen dentro de la máquina virtual de Java, formando parte del JDK. Esto hace que cualquier aplicación Java puea acceder/usar estas librerías.

Esto siempre ha sido así.

El cambio es que ahora:
- Yo puedo elegir con cuales de esas librerías quiero que arranque la JVM, en lugar de cargar todas por defecto. En general, esto se hace poco y no nos da muchos dolores de cabeza.
- Algunas de esas librerías (hoy en día hablamos de MODULOS) no cargan por defecto en la JVM en versiones modernas. Y otras se marcan como inseguras (realmente lo eran).

El problema: Si tengo aplicaciones que hagan uso de esas librería, tengo que:
- Forzar (rogando) a la JVM que cargue esos módulos que mi aplicación necesita. Esto se hace con argumentos en la llamada a la JVM, típicamente usando la opción `--add-modules` y `--add-opens`.
- La mejor opción es cambiar el código para que se dejen de usar esas librerías (por algo se marcan como inseguras o no se cargan por defecto).

Lo normal es hacer las 2 cosas:
1. Habilitarlas temporalmente 
2. Cambiar el código para que deje de depender de esas librerías inseguras o no cargadas por defecto.
3. Una vez que el código ya no dependa de esas librerías, se pueden eliminar las habilitaciones temporales en la JVM.
Las librerias que empiezan por `sun.*` son consideradas internas y no deberían ser utilizadas directamente por las aplicaciones. En versiones modernas de Java, estas librerías no se cargan por defecto y su uso puede generar advertencias o errores de compatibilidad.

Típicamente en los pasos de apps de Java 8 a Java 17 nos encontramos 2 problemas (que obligan a cambiar código):
- Librerías que hoy en día no se cargan por defecto y cuyo uso está deaconsejado                                        <- WebLogic 14
- Cambio de nomenclatura de javax a jakarta en algunas librerías, especialmente en el contexto de Java EE y Jakarta EE. <- WebLogic 15

El 14 y el 15 de las versiones de WebLogic alude a qué? Es el major del versión.

En software el versionado sigue lo que llamamos el esquema SEMANTICO de versionado: semver:

                Minor
                v
    Weblogic 14.1.0 < Patch
    Weblogic 15.1.2
             ^^
            Major (BREAKING CHANGE)

BREAKING CHANGE = Cambio que rompe compatibilidad

Oracle 11 -> 12 (BREAKING CHANGE)

Los breaking change implican con ALTA PROBABILIDAD que hay que tocar CODIGO.

Weblogic 14.0.1 -> 14.1.2 Son compatibles
Weblogic 14.1.2 -> 15.0.0 (BREAKING CHANGE)

---

## Arquitectura de WebLogic

### Piezas que encontyramos en una instalación de weblogic:

DOMINIO             Unidad de Administracion Independiente: Tiene asociado un fichero de configuración.

MACHINE             Máquina (física/virtual) / Entorno (contenedor/pod) donde podemos ejecutar Servidores de Weblogic

MANAGED_SERVER      Una instancia en ejecución de WEBLOGIC (un proceso JVM) donde correr N aplicaciones

ADMIN_SERVER        Un servidor (como los managed_servers) pero especial. HAY UNO POR DOMINIO. 
                    Guarda la configuración y la reparte y mantiene sincronizada entre todos los managed_servers del dominio.
                    Cualquier configuración que haga pasa por el ADMIN_SERVER. Casi todas las operaciones las debería hacer a través del admin server.
                    A este servidor especial es al que se conectan: CONSOLA REMOTA + WLST (WebLogic Scripting Tool) + WDT
                    En este servidor NO DEBEMOS PONER NINGUNA APP adicional.

CLUSTER             Grupo de managed_servers que trabajan juntos para proporcionar alta disponibilidad y escalabilidad.
                    Van a correr las mismas aplicaciones. Puedo dar de alta servidores manualmente dentro de un cluster, o puedo hacerlo en base a plantillas de servidores (Clusters dinámicos)

NODE_MANAGER        Este es necesario en una instalación de Weblogic? NO.. es beneficioso.
                    Cuando lo monto, se monta UNO POR MAQUINA (MACHINE). Teoricamente PUEDO MONTAR MAS DE UNO POR MACHINE... pero no tiene sentido hacerlo.
                    QUE ME PERMITE?
                    - Arrancar managed_servers de forma remota.
                    - Detener de forma forzada un managed_server. Sin node manager puedo detenerlos sin problemas (incluso remotamente).
                      Siempre y cuando estén visos y respondiendo.
                    - Monitorear el estado de los managed_servers, para reiniciarlos si hay problemas


    MAQUINA 1 / ENTORNO 1
        Node Manager 1 (proceso JAVA... muy ligero)
        Admin Server   (proceso JAVA... ligero)       <- Antes incluía la consola de administración. 
                                                         Hoy se monta si quiero... 
                                                         En ese o en otro. Remote Console
                                                         Incluso puedo montar el Remote Console versión DESKTOP!
                                                         Eso si.. en cualquiera de los casos, el remote console se conecta con el Admin Server por https.
        Managed Server 1 (proceso JAVA... pesado)
            app1
    MAQUINA 2 / ENTORNO 2
        Node Manager 2 (proceso JAVA)
        Managed Server 2 (proceso JAVA... pesado)
            app2
    MAQUINA 3 / ENTORNO 3
        Node Manager 3 (proceso JAVA... muy ligero)
        Managed Server 3 (proceso JAVA... pesado)
            app2
        Managed Server 4 (proceso JAVA... pesado)
            app1
            app2

La configuración de memoria se hace a nivel de cada proceso JAVA.
En concreto a nosotros nos interesa mucho controlar HEAP de los managed servers

Necesito un admin server en funcionamiento en un entorno? NO
Aunque se caiga el admin server los managed servers siguen funcionando, lo que pierdo si se cae el admin server es la capacidad de administrar el dominio hasta que el admin server vuelva a estar disponible.

Si no hay Node Manager, lo que pierdo son solo algunas funcionalidades de administración remota de los managed servers, como arrancarlos o detenerlos de forma forzada desde otra máquina.
Pero siempre puedo arrancar localmente los managed_servers:
`startWebLogic.sh` y `startManagedWebLogic.sh` se ejecutan desde la máquina donde está el servidor correspondiente.

En un entorno de producción lo habitual es hacer las 2 cosas:
1. Configurar un node manager en cada máquina donde haya managed servers Y darlo de alta como servicio con arranque automático en cada una de ellas. (Que en cuanto arranque la máquina, arranque el node_manager)
2. Configurar cada managed server también como un servicio, para que arranque en cuanto arranque la máquina, garantizando así que los servidores gestionados estén siempre disponibles sin necesidad de intervención manual.


Cuando un managed_server arranca, lo primero que hace es REGISTRARSE ante el Admin Server, informándole de su existencia y de su estado. Esto permite que el Admin Server tenga conocimiento de todos los managed servers del dominio y pueda gestionarlos adecuadamente.
Esto permite que el Admin Server pueda hacer operaciones sobre ellos.

    CONSOLA -> ADMIN SERVER -> operación -> MANAGED SERVERS
                                - Cambio en una configuración (quiero más pool de ejecutores)
                                - Detener un managed server de forma remota
                                - Ver los logs
                                - ...

    CONSOLA -> ADMIN SERVER -> otras_operaciones -> NODE_MANAGER -> MANAGED SERVERS
                                - Arrancar un managed server de forma remota
                                  - El node manager es quien ejecuta el comando: `startManagedWebLogic.sh`
                                - Detener forzosamente un managed server de forma remota
                                  - El node manager es quien ejecuta el comando: `stopManagedWebLogic.sh`

### Conceptos importantes:

- Un servidor (admin/managed) es una JVM. Tiene su propia memoria, hilos y logs.
- Un cluster no es una máquina ni un grupo de máquinas. Un cluster en Weblogic son Grupos de INSTANCIAS/Servidores
- Un único node manager en una máquina puede atender a VARIOS DOMINIOS!
- Dentro de una máquina puedo tener servidores de varios dominios.
- La configuración de TODO lo que hay bajo en amparo de un dominio vive en un fichero `config.xml`.
  Este fichero se replica en todas las máquinas donde haya servidores de ese dominio.
  Aunque en una máquina haya varios servidores de distintos dominios, cada uno tendrá su propia copia del `config.xml` correspondiente a su dominio.

# MBean

TODO en Weblogic es un MBean (Managed Bean), que es un objeto JAVA que representa un recurso gestionado dentro del dominio de Weblogic. Los MBeans permiten la administración y monitorización de los recursos del servidor a través de la consola de administración, scripts o APIs.
- El API REST de el admin server lo que hace es exponer esos MBeans como recursos REST, permitiendo interactuar con ellos mediante llamadas HTTP para obtener información, modificar configuraciones o ejecutar operaciones sobre los recursos gestionados.
- Los scripts WLST (WebLogic Scripting Tool) permiten interactuar con los MBeans mediante scripts en Jython, facilitando la automatización de tareas de administración y monitorización en el dominio de Weblogic.
- La consola remota me permite interactuar con los MBeans de forma visual, facilitando la administración y monitorización de los recursos del dominio sin necesidad de utilizar directamente la API REST o scripts.

Necesitamos, queremos, adoramos usar WLST... y no queremos usar la consola. Esto es lo guay!
NO QUEREMOS CONSOLA! Por qué?
La consola tiene un problemon enorme: REQUIERE UN HUMANO APRETANDO BOTONES!
Y eso es el problema.. o muchos problemas:
- NO PUEDO AUTOMATIZAR
- Necesito muchos humanos
- Los humanos pueden cometer errores
- Distintos humanos pueden hacer las cosas de manera diferente, generando inconsistencias en la configuración y administración del dominio.

La forma guay de administrar un Weblogic es mediante SCRIPT:
- Los scripts permiten automatizar tareas repetitivas.
- Los scripts aseguran consistencia en la administración del dominio, ya que las mismas acciones se ejecutan de manera uniforme cada vez.
- Los scripts pueden ser versionados y compartidos entre distintos administradores, facilitando la colaboración y el mantenimiento de buenas prácticas en la gestión del dominio.

Hay otro tema aquí.... Si voy a Kubernetes, esto es más importante aún.
En kubernetes todo queda automatizado!

## WLST

WLST (WebLogic Scripting Tool) es la herramienta que nos permite ejecutar scripts / programas en un lenguaje llamado Jython.
En jython lo que escribimos es una mezcla de Java y Python. Lo más habitual es escribir PYTHON (es mucho más sencillo).
Hay operaciones un poco especiales, que quizás necesiten de algo de código JAVA... pero intentaremos minimizarlo.

Antes me podía dar un poco (muy poco) de miedo usar WLST, porque de alguna forma requiere programar!

Hoy en día miedo CERO -> hoy en día esos scripts me los crea en automático cualquier IA.
No obstante decía que antes daba MUY POCO miedo... y es que esos scripts podía generalos en automático desde la consola de administración.
Yo iba haciendo operaciones y cuando acababa, le decia a la consola de administración que me diera el código WLST correspondiente. De esta manera, podía generar scripts de forma automática sin tener que escribirlos manualmente.

Esto en versiones recientes ha cambiado.. o mejor dicho, evolucionado:

## WDT

WDT (WebLogic Deploy Tooling) es una herramienta que nos permite gestionar la configuración de dominios WebLogic de manera declarativa mediante archivos YAML.
Por debajo el WDT genera y ejecuta los scripts WLST necesarios para aplicar la configuración definida en los archivos YAML.
Y es aún más fácil.

Eso si.. no todo lo puedo hacer con WDT.
- WDT = Cambios en la configuración del dominio.
- WLST = Todo tipo de cosas: Cambios en la configuración del dominio + Operación del dominio en tiempo de ejecución.

La operación del dominio no se puede realizar con WDT, solo con WLST:
- Arrancar y detener servidores.
- Monitorear el estado del dominio y sus recursos en tiempo real.

Y en general, todo lo que podamos hacer con el WDT lo querré hacer con el WDT y no con el WLST.
Por qué? Por el tipo de lenguaje que usan:
- WLST = Lenguaje IMPERATIVO
- WDT = Lenguaje DECLARATIVO

## Lenguajes Declarativos vs Imperativos

Esto son lo que llamamos PARADIGMAS DE PROGRAMACION.
Un paradigma de programación es solo un nombre hortera que los desarrolladores damos a las formas de usar un lenguaje para expresar una idea.
Ni siquiera es algo propio de los lenguajes de programación, en los lenguajes naturales también existe el mismo concepto:

> Felipe, pon una silla debajo de la ventana.   IMPERATIVA

Cada día odiamos más el lenguaje imperativo al hablar con las computadoras... y estamos muy acostumbrados a ello.. Y el cambio cuesta.
Por qué lo odiamos?

> Felipe IF(CONDICIONAL) hay algo que no sea una silla debajo de la ventana:
>   Quita lo que haya.                          IMPERATIVO
> IF(CONDICIONAL) no hay una silla debajo de la ventana:
>   If not silla (silla == False) THEN
>       GOTO IKEA 
>       Compra silla
>   Felipe, pon una silla debajo de la ventana.   IMPERATIVA

Este es el problema de los lenguajes imperativos.
Me obligan a 2 cosas:
- Pensar en todos los pasos necesarios para lograr un objetivo.
- Plantearme todos los posibles estados / situaciones que puedan ocurrir (en las que inicialmente pueda estar mi sistema) y cómo reaccionar ante ellos.

En general... a los que nos dedicamos a la administración/operación de sistemas.. lo de programar nos gusta poco!
Es algo que catamos cuando empezamos en este mundo.. y dijimos "esto no es lo nuestro".

Hoy en día, los administradores de sistemas YA NO ADMINISTRAN SISTEMAS.
Los hemos convertido en PROGRAMADORES.
El trabajo de un sysadmin hoy en día es Crear programas que administren sistemas. -> AUTOMATIZAR TRABAJOS de ADMINISTRACION DE SISTEMAS:
- Kubernetes
- Ansible
- Terraform
- WDT
- WLST
- ...

El lenguaje imperativo tiene otro problema grande... En ningún momento pongo de manifiesto LO QUE QUIERO CONSEGUIR. Solo estoy diciendo CÓMO CONSEGUIRLO, paso a paso.

> Felipe, debajo de la ventana tiene que haber una silla. Es tu responsabilidad.   

Esto es imperativo? Le estoy dando una orden a Felipe? NO LO ES. Eso es DECLARATIVO

Le indico cómo quiero el sistema: ESTADO DESEADO!
No me importa cómo lo consiga Felipe, solo me importa el resultado final.
Quizás ya hay una silla.. y Felipe no debe hacer nada
Quizás hay otra cosa.. que debe ser quitada primero
Quizás no hay sillas... y hay que comprar una...
El hecho es que a MI ME DA IGUAL!
YO LO UNICO QUE QUIERO ES QUE DEBAJO DE LA VENTANA HAYA UNA SILLA. No me importa lo que tenga que hacer Felipe para lograrlo.
Y esto tiene una implicación:
- Lo que acabo de hacer es DELEGAR el FELIPE la responsabilidad de lograr el estado que yo deseo.

Pero ojo:

> Felipe IF(CONDICIONAL) hay algo que no sea una silla debajo de la ventana:
>   Quita lo que haya.                          IMPERATIVO
> IF(CONDICIONAL) no hay una silla debajo de la ventana:
>   If not silla (silla == False) THEN
>       GOTO IKEA 
>       Compra silla
>   Felipe, pon una silla debajo de la ventana.   IMPERATIVA

^^^ ESTO ES UN PROGRAMA, escrito en paradigma IMPERATIVO

> Felipe, debajo de la ventana tiene que haber una silla. Es tu responsabilidad.   

^^^ ESTO TAMBIÉN ES UN PROGRAMA, escrito en paradigma DECLARATIVO

Cómo preferís escribir un programa? ¿Imperativo o declarativo? No hay color!

Y por eso toda la industria se está moviendo al uso de herramientas y lenguajes declarativos para la administración de sistemas.
Ejemplos de estas herramientas son:
- Kubernetes
- Ansible
- Terraform
- WDT

Kubernetes se está imponiendo en los entornos de producción de las empresas. Y con kubernetes hablamos precisamente lenguaje declarativo.
Le decimos a kubernetes COMO QUEREMOS QUE NUESTRO ENTORNO DE PRODUCCION ESTÉ CONFIGURADO Y SEA OPERADO.
Y kubernetes trabaja incansablemente para asegurarse de que el estado de nuestro entorno de producción coincida con el estado deseado que le hemos indicado. 

Cuando voy con Weblogic a Kubernetes, necesito usar ese mismo enfoque DECLARATIVO. Y por eso en estos entornos es tan importante el WDT (Weblogic Deployment Tool). Y por eso Oracle ha desarrollado esta herramienta, para poder describir de manera declarativa cómo quiero que mi entorno de Weblogic esté configurado y operado dentro de Kubernetes... que es de las poquitas cosas nuevas que se han incorporado a Weblogic.

En WLST, hemos dicho que usamos lenguaje JYTHON para escribir los scripts.
En WDT usamos archivos YAML para hacer la configuración.

# RESUMEN:
- No queremos usar la consola gráfica. Cada día menos. No permite AUTOAMTIZAR, requiere humanos y es proensa a errores e inconsistencias.
- Quiero hacer SCRIPTS = AUTOMATIZACIONES
- Puedo usar WLST o puedo usar WDT
- Para configuraciones: WDT  <- Lenguaje declarativo (YAML)
- Para operaciones:     WLST <- Lenguaje imperativo (Jython)

> Quiero tener un servidor gestionado conectado a mi dominio con 8Gbs de ram y con un pool de ejecutores de entre 10 y 400 hilos.
DECLARATIVO = CAMBIO EN LA CONFIGURACION DEL DOMINIO        WDT

> Reinicia el servidor gestionado número 4.
IMPERATIVO = OPERACION SOBRE EL DOMINIO                     WLST


En un lenguaje DECLARATIVO, llevamos asociada de antemano la IDEMPOTENCIA
IDEMPOTENCIA: Cuando un programa al ejecutarse sucesivas veces, no cambia el estado del sistema más allá de la primera ejecución.   
---

# Qué encontramos en una instalación de Weblogic... a nivel de filesystem

ORACLE_HOME (/u01/oracle)  Los binarios del weblogic y otras herramientas de utilidad.
     wlserver/                   Directorio con los archivos del servidor Weblogic.
     coherence/                  Directorio con los archivos de Coherence. 
     inventory/                  Directorio con los archivos de inventario de Oracle.
     OPatch/                     Directorio con los parches de Oracle.
     oracle_common/common/bin/wlst.sh               Programa que me permite ejecutar scripts WLST.

Una vez tengo esto esto: CREO UN DOMINIO. Para cada dominio que cree:

DOMAIN_HOME (/u01/oracle/user_projects/domains/<nombre_del_dominio>)  Directorio con los archivos de configuración y operación del dominio.
     config/config.xml                Archivo con la configuración del dominio. ** VER 1
     config/jdbc/                       Directorio con la configuración de JDBC.
     config/jms/                        Directorio con la configuración de JMS.
     bin/                              Directorio con los scripts de inicio y administración del dominio y de servidores.
        startWebLogic.sh                  Script para iniciar el servidor admin de Weblogic.
        startManagedWebLogic.sh           Script para iniciar un servidor gestionado de Weblogic.
        startNodeManager.sh               Script para iniciar el Node Manager de Weblogic.
        setDomainEnv.sh                   Script que se usa por todos los anteriores, para configurar las variables a nivel de dominio.
     nodemanager/                       Directorio con la configuración del Node Manager. ** VER NOTA 2
     servers/                           Directorio con los servidores gestionados del dominio que están corriendo en esta máquina.
             <nombre_servidor>/
                 logs/                       Directorio con los archivos de log del servidor gestionado.
                 security/boot.properties    Archivo con las credenciales de inicio del servidor gestionado.
     security/                       Directorio con la configuración de seguridad del dominio. Claves a nivel del dominio

Esta separación de carpetas es importante!
ORACLE_HOME vs DOMAIN_HOME (que de esta puede haber varias)

Nos permite PARCHEAR binarios de Weblogic sin afectar la configuración de los dominios.
Y en paralelo nos permite tener VARIOS dominios y varios servidores independientes sobre la misma instalación de Weblogic.

Muy habitual es hacer VERSIONADO del archivo de configuración del dominio (config/config.xml) para poder rastrear cambios y revertir si es necesario. <- Esto se hace normalmente con sistemas de control de versiones como Git. (en kubernetes aún más importante)
No es solo copias de seguridad lo que queremos.. SINO VERSIONADO! Para tener control de DIFERENCIAS APLICADAS. Y poder revertir paquetes de cambios si es necesario.

NOTAS:

** 1: Este archivo estará en todas las MAQUINAS que forman parte del dominio... y todas las copias deben cambiar cuando se hace un cambio en la configuración del dominio. Si ese cambio se realiza vía admin server, se propagará a todas las máquinas del dominio en automático.
Hacerlo a través del admin server no implica hacerlo a través de la CONSOLA:
- Puedo hacerlo a través de la consola,
- Puedo hacerlo a través de scripts (WLST, WDT) que interactúan con el admin server directamente.
- ...

** 2: Hay distintas formas de configurar NODE_MANAGER.
- Puedo instalarlo por dominio dentro de una máquina
- Puedo instalarlo de manera centralizada para todos los dominios en una máquina
   En este caso, la configuración se comparte entre todos los dominios y no se encuentra dentro del DOMAIN_HOME.

---

### Comunicaciones: Puertos de comunicación

                       HTTP      HTTPS     Administración
AdminServer            7001      7002       9002
ServidorGestionado1    8001      8002
ServidorGestionado2    8001      8002
NodeManager            5556

---

# Entorno de trabajo:

## Consola remota
https://weblogic-formador.ivanosuna.com/rconsole/
Usuario: weblogic
Contraseña: LA DOY EN CLASE

## Si alguien tiene la consola remota de escritorio instalada o la quiere instalar:

https://weblogic-formador.ivanosuna.com
Mismo usuario/misma contraseña que en la consola remota.

Instalación:
https://github.com/oracle/weblogic-remote-console/releases/download/v3.0.7/WebLogic-Remote-Console-3.0.7-win.exe
PORTABLE: https://github.com/oracle/weblogic-remote-console/releases/download/v3.0.7/WebLogic-Remote-Console-3.0.7-win.zip

Página principal de descargas: https://github.com/oracle/weblogic-remote-console/releases/latest