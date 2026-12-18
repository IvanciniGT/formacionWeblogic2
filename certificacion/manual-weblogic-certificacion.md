# Manual complementario de administración de Oracle WebLogic Server

## Preparación de la certificación 1Z0-136 y transición desde 12c a 15c

Material de autoestudio complementario al curso de administración de WebLogic Server 15.1.1. 

## 0. Cómo utilizar el manual

Amplía las materias que el curso de 25 horas no cubre o cubre por encima, con la profundidad que pide la certificación. Para practicar conviene, además del entorno 15.1.1 del curso, un laboratorio con WebLogic 14.1.1, que es la versión del examen, y una base de datos de pruebas.

Cada capítulo incluye conceptos, decisiones de diseño, errores típicos y una actividad de comprobación. Los nombres de MBeans, comandos y opciones se mantienen en inglés, que es la terminología de la documentación y del examen.

# 1. Certificación y objetivos de estudio

## 1.1. Qué examen corresponde

La certificación de administración vigente es **Oracle WebLogic Server 14c Administrator Professional**, código **1Z0-136**. No hay examen específico de 15c ni de 26.

| Concepto | Referencia |
|---|---|
| Código | 1Z0-136 |
| Nivel | Professional |
| Producto de referencia | WebLogic 14c (14.1.1) |
| Duración | 120 minutos |
| Número de preguntas | 60 |
| Nota de corte | 65 % |
| Modalidad de preguntas | Selección única y múltiple |
| Precio | 245 USD |

Fuentes: [Catálogo Oracle](https://www.oracle.com/education/certification/), [ficha oficial 1Z0-136](https://mylearn.oracle.com/ou/exam/oracle-weblogic-server-14c-administrator-professional-1z0-136/40805/153751/255094).

Oracle mantiene también referencias a 1Z0-133 (12c Administration I), 1Z0-134 (12c Advanced Administrator II) y 1Z0-599 (12c Essentials). El itinerario de este manual se centra en el 1Z0-136.

## 1.2. Mapa de estudio

| Área | Capítulos de este manual |
|---|---|
| Arquitectura | 2, 3 |
| Dominios | 3, 4, 5 |
| Operación y monitorización | 3, 9 |
| Clústeres | 4, 5 |
| JDBC | 6 |
| Seguridad y autenticación | 8 |
| JMS | 7 |
| Despliegue | 10 |
| Realms, TLS y proxy | 8 |
| JMX y WLST | 9 |
| Docker y Kubernetes | 11 |

## 1.3. Material de evaluación

Se proporcionan dos simulacros originales de 60 preguntas y un solucionario separado.

# 2. Evolución de WebLogic desde 12c hasta 26

## 2.1. Versiones del servidor y versiones de Java

Es necesario distinguir tres elementos independientes: versión del servidor, versión de Java SE que ejecuta su JVM y versión de la plataforma empresarial implementada. Por ejemplo, WebLogic 14.1.2 ejecuta Java 17/21, pero sigue implementando Jakarta EE 8, cuyo namespace es javax. Actualizar Java no equivale automáticamente a cambiar de plataforma empresarial.

| Release | Plataforma empresarial | JDK representativo de servidor | Administración |
|---|---|---|---|
| 12.1.1 / 12.1.2 | Java EE 6 | Java 6/7 según versión y plataforma | Consola clásica, WLST |
| 12.1.3 | Java EE 6, algunas APIs EE 7 incorporadas | Java 7/8 según certificación | Consola clásica, WLST |
| 12.2.1.x (incluye 12.2.1.4) | Java EE 7 | Java 8 | Consola clásica, WLST |
| 14.1.1 | Java EE 8 | Java 8/11 según plataforma | Consola clásica, WLST; Remote Console compatible |
| 14.1.2 | Jakarta EE 8, equivalente funcional a Java EE 8 | Java 17/21 | Remote Console, WLST y REST |
| 15.1.1 | Jakarta EE 9.1 | Java 17/21 | Remote Console, WLST y REST |
| 26.1.0 | Jakarta EE 11 | Java 21/25 | Remote Console, WLST y REST |

El detalle por sistema operativo y JDK está en la [matriz de certificación de Oracle](https://www.oracle.com/middleware/technologies/fusion-certification.html).

### 2.1.1. WebLogic 12.1.x

Java EE 6 consolida el modelo de aplicaciones con EJB, Servlet, JPA, JAX-RS, CDI e inyección de dependencias. 12.1.3 incorpora algunas tecnologías posteriores, como WebSocket, sin convertirse por ello en una implementación completa de Java EE 7. En una instalación heredada son habituales java 7/8, aplicaciones EAR con módulos EJB y WAR, configuración XML y un importante número de bibliotecas compartidas.

### 2.1.2. WebLogic 12.2.1.x

Java EE 7 incorpora JMS 2.0, servicios de concurrencia gestionada y ejecución batch. 12.2.1 también introdujo capacidades de multitenencia (particiones, resource groups y virtual targets), posteriormente retiradas de las releases modernas. No debe confundirse una partición con un dominio o un clúster. La rama 12.2.1.4 es especialmente relevante como origen de migraciones. No toda 12c se actualiza directamente a 15c: la ruta depende del patch set de origen.

### 2.1.3. WebLogic 14.1.1

Implementa Java EE 8. Representa la referencia para el examen: utiliza APIs empresariales javax, conserva la consola tradicional y permite administrar JDBC, JMS, seguridad, clústeres y despliegues con WLST. El salto a Java 11 exige revisar APIs retiradas del JDK, herramientas, módulos, parámetros de JVM y dependencias que antes estaban incluidas en Java SE. No debe confundirse la desaparición de una API del JDK con la desaparición de todas sus implementaciones en el servidor.

### 2.1.4. WebLogic 14.1.2

El cambio a Java 17/21 no implica todavía migrar a jakarta.*. Desaparece la Administration Console integrada clásica; se emplea Remote Console. La selección de production mode habilita secured production mode de forma predeterminada en esta versión, con valores de seguridad más estrictos. Una conexión que antes funcionaba por HTTP puede exigir HTTPS y confianza en el certificado.

### 2.1.5. WebLogic 15.1.1

Jakarta EE 9.1 cambia los paquetes de las APIs empresariales. Una aplicación compilada contra javax.servlet no se vuelve compatible con jakarta.servlet por cambiar una propiedad de configuración. También deben revisarse JPA, CDI, JMS, validación, JAX-RS, EJB y descriptores. Las APIs de Java SE que conservan javax, por ejemplo javax.sql, javax.naming y javax.crypto, no se renombran indiscriminadamente.

Oracle introduce herramientas de actualización mediante recetas OpenRewrite y una gestión nueva de certificados. El Certificate Management Service se documenta como Technical Preview en 15.1.1: no debe adoptarse como solución de producción en esa release.

### 2.1.6. WebLogic 26.1.0

Es una release posterior al entorno del curso, con Jakarta EE 11, Java 21/25 y cambios adicionales en APIs empresariales, entre ellos Jakarta Data y actualizaciones de persistencia y concurrencia. Las aplicaciones Jakarta EE 9.1 no son automáticamente compatibles. Queda fuera del 1Z0-136.

## 2.2. Diferencias en las consolas

En 12c y 14.1.1 la consola está en /console del Administration Server. El Change Center permite adquirir el bloqueo, modificar recursos, guardar y activar cambios. Guardar no equivale a activar. Cambios no dinámicos exigen reiniciar las instancias afectadas.

Remote Console utiliza interfaces de administración del servidor y presenta árboles de edición, configuración y monitorización. Existe como aplicación de escritorio y, desde 14.1.2, también alojada en el propio dominio, en /rconsole. No se trata de la antigua consola con un tema gráfico diferente.

Práctica: repetir la creación de un data source, la consulta de un pool y el reinicio de un Managed Server mediante consola clásica y Remote Console. Comparar operaciones, no memorizar solo el recorrido visual.

## 2.3. Estrategia de actualización

1. Inventariar versiones, PSUs, JDK, sistema operativo, bases de datos, drivers, aplicaciones, librerías y componentes Fusion Middleware.
2. Revisar la documentación de rutas soportadas y comprobar si hay versiones intermedias obligatorias.
3. Guardar una copia íntegra de dominio, binarios de aplicaciones, almacenes persistentes, bases de datos y material criptográfico según políticas de custodia. Probar restauración.
4. Instalar el nuevo Oracle Home separado del anterior y aplicar parches certificados.
5. Clonar un entorno de ensayo. Actualizar el dominio con las herramientas de reconfiguración correspondientes; usar Upgrade Assistant cuando los esquemas o productos asociados lo requieran.
6. Recompilar y transformar las aplicaciones. Revisar bytecode, dependencias transitivas y descriptores, usar OpenRewrite como ayuda, nunca como sustituto de pruebas.
7. Validar JDBC, JMS, transacciones, autenticación, certificados, replicación, recuperación, pruebas funcionales y rendimiento.
8. Establecer procedimiento de cambio, ventana y rollback. Un rollback de software que no revierte datos migrados puede ser inútil.

Ejemplo: una aplicación 12c con javax.persistence, una librería Hibernate antigua y descriptores Java EE 7 requiere evaluar compatibilidad del código, proveedor, librerías compartidas y esquema al pasar a 15c. Reemplazar texto globalmente es incorrecto: javax.sql sigue existiendo. Si se cambia a la API de Jakarta y se mantiene un JAR que exporta una interfaz javax, puede aparecer ClassNotFoundException, NoClassDefFoundError o incompatibilidad de tipos entre classloaders.

### Fuentes del capítulo

- [12.1.3: novedades](https://docs.oracle.com/middleware/1213/wls/NOTES/whatsnew.htm).
- [12.2.1.4: novedades](https://docs.oracle.com/en/middleware/fusion-middleware/weblogic-server/12.2.1.4/notes/whatsnew.html).
- [14.1.1: novedades](https://docs.oracle.com/en/middleware/standalone/weblogic-server/14.1.1.0/notes/whatsnew.html).
- [14.1.2: novedades](https://docs.oracle.com/en/middleware/fusion-middleware/weblogic-server/14.1.2/notes/whatsnew.html).
- [Documentación 15.1.1](https://docs.oracle.com/en/middleware/standalone/weblogic-server/15.1.1/).
- [26.1.0: novedades](https://docs.oracle.com/en/middleware/standalone/weblogic-server/26.1.0/notes/whatsnew.html).
- [Compatibilidad Remote Console](https://docs.oracle.com/en/middleware/fusion-middleware/weblogic-remote-console/administer/support-information.html).

# 3. Instalación, dominios y operación avanzada

## 3.1. Arquitectura lógica y física

Un dominio agrupa una configuración administrada por un único Administration Server. Una instancia de servidor corresponde a una JVM con su propia configuración efectiva, puertos y recursos de ejecución. La Machine es una representación lógica de un host para asociar servidores con Node Manager, no una máquina virtual creada por WebLogic. Un cluster agrupa Managed Servers que cooperan, sin fusionar sus JVM. Node Manager supervisa procesos de servidor y permite iniciar, parar o reiniciar instancias; no sustituye al Administration Server.

Un dominio puede desplegarse en varios hosts. Cada Managed Server suele disponer de un directorio de dominio local con configuración y scripts necesarios. Los servidores no deben compartir sin coordinación el mismo directorio de runtime ni el mismo store; la propiedad exclusiva de recursos persistentes es fundamental.

### Caso de diseño

Host A: Administration Server y MS1; Host B: MS2. Una Machine por host; Node Manager en cada host; cluster C1 con MS1 y MS2. Una caída de Administration Server no implica automáticamente que se paren MS1 y MS2. Se pierde temporalmente administración central y determinadas operaciones, pero el servicio de aplicaciones puede continuar.

## 3.2. Instalación silenciosa

Separa automatización de instalación de binarios y configuración de dominios. Un response file contiene las opciones del instalador, incluyendo Oracle Home y tipo de instalación. El inventory registra productos instalados; en Unix puede indicarse mediante un oraInst.loc específico.

Ejemplo para la distribución genérica 14.1.1:

```bash
export JAVA_HOME=/opt/jdk11
"$JAVA_HOME/bin/java" -jar fmw_14.1.1.0.0_wls.jar -silent \
  -responseFile /opt/lab/wls.rsp \
  -invPtrLoc /opt/lab/oraInst.loc
```

El response file y el inventory pointer deben corresponder al instalador concreto; la operación no debe mezclar binarios de Oracle Home existentes. Registrar código de salida, logs, espacio, permisos, versión del JDK y pruebas posteriores. En producción, utilizar cuenta de servicio no privilegiada, gestionar propietarios y aplicar parches.

## 3.3. Plantillas, pack y unpack

El Configuration Wizard crea dominios a partir de plantillas; Domain Template Builder permite crear plantillas personalizadas de dominio/extensión. Una plantilla no equivale necesariamente a una copia integral de todos los archivos y datos operativos.

- Template Builder: reutilizar una configuración base y extensiones.
- pack: empaquetar un dominio o una plantilla para un Managed Server.
- unpack: desplegar la plantilla en un directorio de destino.
- Backup: recuperación, incluyendo datos que no necesariamente viajan en pack.

Ejemplo de provisión de una máquina remota:

```bash
cd "$ORACLE_HOME/oracle_common/common/bin"
./pack.sh -domain=/opt/domains/curso -template=/tmp/curso-managed.jar \
  -template_name=CursoManaged -managed=true
# Copiar el JAR a la máquina remota (scp, por ejemplo).
./unpack.sh -domain=/opt/domains/curso \
  -template=/tmp/curso-managed.jar
```

Requisitos: instalación compatible, rutas y permisos, hostname y puertos correctos, configuración y credenciales de Node Manager, conectividad con Administration Server. El JAR contiene configuración y puede llevar material sensible: hay que tratarlo como tal. Las aplicaciones en modo stage las copia después el Administration Server; no viajan en la plantilla.

## 3.4. Managed Server Independence (MSI)

MSI permite arrancar un Managed Server sin contactar con el Administration Server, usando la copia local de la configuración. No es lo mismo que seguir ejecutándose después de perder conexión: en ese segundo caso el servidor ya estaba arrancado.

No es un mecanismo de administración descentralizada. No permite activar nuevas configuraciones del dominio sin servidor de administración, ni resuelve la caída de un recurso remoto o una base de datos. Para usar MSI, el servidor tiene que haber arrancado antes al menos una vez con el Administration Server disponible, para tener copia local de la configuración y de la seguridad.

## 3.5. Node Manager y arranque desatendido

El Node Manager Java utiliza archivos de configuración (por ejemplo nodemanager.properties, nodemanager.domains) y credenciales de registro del dominio. En configuraciones por dominio el directorio suele ser DOMAIN_HOME/nodemanager; configuraciones compartidas pueden utilizar otros directorios. Los atributos ListenAddress, ListenPort, SecureListener y CrashRecoveryEnabled afectan comunicaciones y recuperación. Los servidores definen parámetros de arranque, Java Home y argumentos en Server Start; Node Manager puede conservar propiedades necesarias para arrancar. La cuenta del SO que inicia Node Manager debe poder acceder a los archivos del dominio.

- boot.properties: permite introducir credenciales de arranque, que WebLogic cifra al utilizarlas correctamente. Proteger permisos, no incluir contraseñas en Git.
- nmEnroll(): registra el dominio en el Node Manager de la máquina y le copia sus credenciales; no crea máquinas ni configura la red.
- AutoRestart: política de recuperación de instancias gestionadas.
- CrashRecoveryEnabled: al volver Node Manager tras una caída del host, rearranca los servidores que estaban en marcha.
- StartScriptEnabled: Node Manager arranca los servidores con el script startWebLogic.sh del dominio.

Comprobar logs de Node Manager y servidor, estado de proceso, puerto de escucha, certificados, DNS y credenciales por separado. Un fallo de nmConnect no demuestra que la aplicación esté caída.

## 3.6. Estados y diagnóstico

Estados habituales: SHUTDOWN, STARTING, STANDBY, ADMIN, RESUMING, RUNNING, SUSPENDING, FORCE_SUSPENDING, SHUTTING_DOWN, FAILED y otros estados de recuperación. ADMIN permite tareas administrativas sin atender tráfico ordinario. La parada ordenada permite finalizar trabajo dentro de los límites configurados; una parada forzada interrumpe trabajo y puede requerir recuperación.

Diagnóstico de STARTING prolongado: analizar log de servidor, dependencia de data source, puertos ocupados, errores de despliegue, JVM y thread dumps. Si el proceso ni siquiera se inicia, comenzar por Node Manager, JAVA_HOME, permisos y logs del SO. Los cambios dinámicos no requieren restart; el resto sí. No confundir un estado de lifecycle con un indicador de health.

## 3.7. Rolling Upgrade y mantenimiento

Rolling significa actualizar por etapas, manteniendo capacidad en el cluster. Solo es viable si Oracle soporta la combinación de versiones/PSUs, el tipo de update y el modelo de persistencia. No asumir que mezclar 14c y 15c es una estrategia soportada: el cambio de Java EE a Jakarta EE afecta aplicaciones y protocolos. En un ciclo de mantenimiento, drenar tráfico, suspender/parar un miembro, mantener otros disponibles, actualizar, arrancar, probar y reincorporar. No reducir capacidad por debajo del mínimo operativo.

OPatch gestiona inventario y parches del Oracle Home; no actualiza por sí solo todos los datos del dominio. Consultar README del parche, prerrequisitos, conflictos y procesos que deben detenerse. La copia de seguridad debe incluir el material necesario para recuperar la configuración y stores además de artefactos.

## 3.8. Práctica de autoestudio

Crear dos Managed Servers en máquinas distintas, asociarlos a Node Manager y probar arranque. Crear plantilla managed y desplegar en segundo host. Parar Administration Server de forma controlada, probar continuidad de aplicaciones y MSI en una instancia. Registrar qué funciones no están disponibles. Recuperar Administration Server, comprobar reconciliación de estados y revisar logs.

Referencia: [documentación 14.1.1, instalación y administración](https://docs.oracle.com/en/middleware/standalone/weblogic-server/14.1.1.0/).

# 4. Clústeres y alta disponibilidad avanzada

## 4.1. Configured, Dynamic y Mixed Clusters

Configured: el administrador crea explícitamente cada servidor, nombre, puerto y máquina. Dynamic: el cluster usa un Server Template y una configuración de servidores dinámicos; las instancias comparten atributos definidos en la plantilla y reciben nombres/puertos calculados según sus reglas. Mixed: combina servidores configurados y dinámicos. Un cluster de WebLogic no equivale a un cluster Kubernetes: en el primero se agrupan instancias de WebLogic; en el segundo se ejecutan contenedores sobre nodos.

Para escalar no basta con cambiar el número deseado: deben existir capacidad física, recursos correctamente targeteados, puertos no conflictivos y dependencias listas. Antes de reducir un cluster que aloja JMS, comprobar mensajes pendientes y stores asociados a los miembros retirados.

## 4.2. Arquitectura de uno y varios niveles

Un cluster básico puede alojar tier web y EJB juntos. En una arquitectura multinivel, un cluster web recibe HTTP y otro aloja servicios de negocio/EJB; permite dimensionar y aislar cargas independientemente, a cambio de más complejidad, llamadas remotas y latencias. La capa de datos es una dimensión adicional y no tiene por qué ejecutarse en WebLogic.

El plugin de Oracle HTTP Server (OHS) puede actuar como proxy para uno o varios Managed Servers. Se configura el encaminamiento por contexto y lista de servidores o cluster, conectividad, afinidad, timeouts, TLS y cabeceras confiables. WebLogicCluster refiere miembros de backend, no servidores Node Manager. Un balanceador externo no crea ni configura el cluster.

## 4.3. Replicación, afinidad y failover

HTTP session replication almacena información de la sesión en otros miembros cuando se ha configurado este mecanismo y la aplicación es apta para él. Los atributos replicados deben poder serializarse y los recursos no replicables (conexiones abiertas, handles locales) no se deben mantener en sesión. Sticky sessions hacen que el usuario vuelva al mismo servidor cuando está disponible; no proporcionan por sí solas replicación. Si el primario falla, puede continuar en un secundario con copia válida. El estado mantenido fuera de la sesión (archivos locales, variables estáticas, caché local) no queda automáticamente replicado.

Unicast utiliza comunicación de cluster por red normal con mecanismos de agrupación; multicast necesita infraestructura de red multicast disponible y parámetros coherentes. Elegir según topología y soporte, no por asumir que cualquier red admite multicast.

## 4.4. Leasing y migración

Un lease representa propiedad temporal exclusiva; su expiración indica que debe evaluarse la recuperación. Database Leasing coordina mediante una tabla accesible desde los miembros; la base debe ofrecer disponibilidad apropiada. Consensus Leasing coordina en memoria entre los miembros, sin tabla, y requiere Node Manager en todas las máquinas.

- Service Migration: reubica un servicio singleton (JMS, recuperación JTA, etc.) en otra instancia ya existente.
- Whole Server Migration: recupera la instancia completa en otro host apto, con identidad y recursos accesibles.
- Migratable Target: destino lógico que representa un conjunto de servicios que pueden moverse de forma coordinada; configuración de candidatos y política.
- Policy: comportamiento manual o automático ante fallos; distinguir servicios y servidores, sus requisitos y políticas soportadas.

Para servicios persistentes, el nuevo propietario debe poder acceder al store original (almacenamiento compartido o JDBC según diseño), y el antiguo no debe seguir escribiendo. Un lease no replica datos. Un store accesible pero sin exclusión de escritores tampoco garantiza consistencia. JTA Transaction Recovery necesita información de transacciones y conectividad con participantes para concluir recuperación.

Ejemplo: MS1 que aloja JMS1 se detiene por fallo de host; si se configura migración soportada, JMS1 y su store accesible pueden recuperarse en MS2. Esto es diferente de arrancar la JVM MS1 en Host B. La aplicación puede reestablecer conexiones a JMS sin recrear manualmente el recurso; la estrategia exacta de redelivery depende de transacciones y acknowledgements.

## 4.5. Comprobación práctica

Configurar un cluster estático de dos miembros, aplicación HTTP con estado de sesión y frontend proxy. Comparar afinidad con replicación. Crear un dynamic cluster independiente y comprobar cómo aparecen instancias a partir del template. Estudiar una topología de migración: identificar candidatos, tipo de leasing, store y dependencias. Definir qué evidencia (logs, propietario, estado de mensajes) demuestra éxito.

Referencia: [Whole Server Migration 14.1.1](https://docs.oracle.com/en/middleware/standalone/weblogic-server/14.1.1.0/clust/migration.html) y [documentación general de clústeres](https://docs.oracle.com/en/middleware/standalone/weblogic-server/14.1.1.0/).

# 5. Oracle Coherence

## 5.1. Qué es y qué no es

Coherence es una plataforma de datos distribuidos en memoria que puede utilizarse para cachear y gestionar objetos de forma escalable. No es una base relacional, ni el balanceador HTTP, ni el registro de sesiones de WebLogic por definición. Puede utilizarse con Coherence*Web para gestión de sesiones cuando se configura específicamente.

Un cache local existe en una única JVM; un distributed/partitioned cache distribuye particiones entre miembros storage-enabled y puede mantener copias de respaldo. Un cliente storage-disabled utiliza el cache sin almacenar particiones primarias localmente. Replicated cache mantiene copias de datos en varios miembros, normalmente más costoso al escribir y adecuado solo a determinados patrones y tamaños.

## 5.2. Particiones, backups y propiedad

El servicio de cache asigna entradas a particiones por clave. Un miembro almacena particiones primarias y puede almacenar backups de primarias de otros miembros. Si un miembro desaparece y existe backup disponible, el cluster puede redistribuir ownership y recuperar redundancia con capacidad restante. El backup count no ofrece durabilidad frente a pérdida total del cluster salvo que se configure persistencia u otro almacenamiento apropiado. Los datos no deben depender de una sola máquina aunque haya múltiples JVM en ella.

Near cache: cache local de acceso rápido delante de un cache distribuido; su coherencia debe gestionarse mediante estrategias de invalidación. Read-through/write-through: CacheStore conecta cache con almacenamiento externo; write-behind puede mejorar latencia a costa de retrasar escrituras y exige analizar fallos.

## 5.3. Integración con WebLogic

Coherence Cluster System Resource define la asociación de instancias al cluster Coherence desde el dominio. Managed Coherence Servers son instancias administradas que pueden alojar servicios storage o actuar como clientes; no se debe confundir un cluster WebLogic con un cluster Coherence. Separar almacenamiento de servidores web evita que el heap de aplicaciones compita con los datos del cache. Configurar mecanismos de descubrimiento (por ejemplo WKA según topología), nombre del cluster, puertos y seguridad.

Monitorización: miembros activos, distribución de particiones, estado de backup, capacidad, tamaño de cache, hit rate, latencia, operaciones pendientes, GC y memoria. Una tasa alta de fallos de cache puede indicar claves inadecuadas o datos expulsados; un nodo lleno no se resuelve siempre aumentando heap de todos los servidores.

Práctica: crear un recurso Coherence y dos miembros storage-enabled y un cliente storage-disabled. Insertar datos, observar ownership y comprobar recuperación cuando se pierde un miembro. Comparar un diseño con y sin backups. Fuente: [Oracle Coherence 14.1.1](https://docs.oracle.com/en/middleware/standalone/coherence/14.1.1.0/).

# 6. JDBC y transacciones avanzadas

## 6.1. Pool, JNDI y tipos de recursos

Una aplicación obtiene un DataSource por JNDI y solicita una conexión. El pool mantiene conexiones físicas reutilizables; cerrar la conexión lógica la devuelve al pool. No cerrar conexiones produce agotamiento; el número máximo debe dimensionarse con el límite de sesiones en DB, el número de JVM, la concurrencia y el tiempo de uso.

| Recurso | Uso |
|---|---|
| Generic Data Source | Pool de conexiones a un servicio/base de datos |
| Multi Data Source | Agrupa data sources y decide failover o balanceo según algoritmo/configuración |
| Active GridLink | Integración con Oracle RAC y los servicios/eventos de la infraestructura RAC |

No confundir GridLink con un nombre genérico para conectar dos bases de datos independientes ni con XA. RAC proporciona instancias de una base de datos coordinada; los servicios determinan dónde se atienden conexiones. FAN (Fast Application Notification) comunica eventos de disponibilidad/carga; ONS (Oracle Notification Service) transporta eventos en la arquitectura correspondiente. GridLink puede aprovechar notificaciones para retirar conexiones afectadas y balancear según información de RAC.

## 6.2. Dimensionamiento y diagnóstico de pools

Initial Capacity, Min/Max Capacity, Capacity Increment, Connection Reserve Timeout, Test Frequency, Test Connections On Reserve y parámetros relacionados permiten ajustar creación, espera y validación. Validar conexiones cuesta tiempo y recursos, pero evita entregar conexiones rotas. El mecanismo de prueba debe ser compatible con la base y driver.

Ejemplo: cuatro JVM con MaxCapacity=50 pueden consumir hasta 200 conexiones para ese recurso, sin contar otros pools. Si la DB solo permite 150 para la aplicación, la configuración es inconsistente. Analizar conexiones activas, disponibles, espera, fallos de reserva, métricas altas (high counts), latencia DB y tiempo de transacción. Subir capacidad puede empeorar saturación si el cuello está en DB.

Problemas típicos:
- JNDI NameNotFoundException: el recurso no está creado, no está en ese target o nombre incorrecto.
- Authentication failure: credenciales o configuración de DB.
- Pool exhausted: conexiones no devueltas, transacción lenta o capacidad/sesiones limitadas.
- Test failure: red, servicio, driver o base no disponibles.
- Stale connections: validar y recuperar según configuración.

## 6.3. Transacciones locales y globales

Una transacción local gestiona un único recurso. JTA coordina recursos que participan en una transacción global. XA define un protocolo de coordinación de transacciones distribuidas; con two-phase commit un coordinador prepara participantes y después confirma o revierte. Los registros persistentes permiten resolver transacciones en duda si el coordinador cae después de preparar.

No todas las aplicaciones necesitan XA. XA añade coste; debe elegirse cuando se requiere atomicidad entre recursos compatibles. Los modos de optimización para recursos no XA tienen restricciones (por ejemplo Logging Last Resource, one-phase commit); no equivalen a convertir cualquier recurso en XA.

Ejemplo: consumir mensaje JMS, actualizar pedido en Oracle DB y confirmar ambos. Con recursos correctamente integrados en una transacción global, si falla la escritura debe revertir consumo y DB; el mensaje puede volver a entregarse. Diseñar consumidor idempotente para gestionar duplicados/reintentos. El TLOG no almacena los mensajes JMS: registra información de recuperación transaccional.

## 6.4. Persistent store para TLOG

Por defecto el servidor dispone de un persistent store basado en ficheros para servicios internos según configuración. Puede configurarse JDBC TLOG Store para persistencia del registro transaccional en DB. Requiere data source apropiado, configuración de schema/prefijo, disponibilidad y acceso desde candidatos de recuperación. El store debe durar más que el proceso y ser recuperable.

Práctica: configurar JDBC genérico sobre DB de laboratorio, desplegar una aplicación que reserve y libere conexiones, observar Runtime MBeans; provocar una indisponibilidad controlada (parar la base de datos), verificar test, fallos y recuperación. Modelar con diagrama dos recursos XA y explicar estados preparado/confirmado/rollback.

Referencia: [WebLogic 14.1.1, JDBC y JTA](https://docs.oracle.com/en/middleware/standalone/weblogic-server/14.1.1.0/).

# 7. JMS avanzado

## 7.1. Capas de configuración

JMS API abstrae el envío y recepción de mensajes. JMS Server administra destinos y sus mensajes; JMS Module contiene definiciones de Queue, Topic, Connection Factory y otros recursos; un Subdeployment define targeting específico dentro del módulo. Connection Factory proporciona parámetros para que clientes creen conexiones; JNDI permite localizar la factory y el destino. Un persistent store sostiene información persistente asociada a un servicio, no es la API de envío.

Ejemplo de topología: cluster C1, JMS Server JMS1 targeteado según la política elegida, store Store1, módulo OrdersModule target C1, subdeployment OrdersSD target JMS1, queue OrdersQ asociada a OrdersSD, factory OrdersCF disponible a los clientes. Si la queue no se crea en el destino esperado, revisar módulo, subdeployment, JMS Server, target y nombres JNDI.

## 7.2. Colas y topics

En una queue cada mensaje se entrega lógicamente a un consumidor elegible, con posibilidad de reentrega. Un topic distribuye mensajes a suscripciones; una suscripción durable permite recibir mensajes publicados mientras el suscriptor desconectado no está activo, sujeto a configuración y retención. Durable subscription y delivery mode persistent son conceptos independientes: el primero se refiere a suscripción, el segundo a persistencia del mensaje.

MDB: componente gestionado por el servidor que consume mensajes de forma asíncrona; su activación, concurrencia, transacciones y errores deben monitorizarse. No depende de una llamada HTTP por mensaje. Message selectors filtran por propiedades/cabeceras compatibles, no arbitrariamente por contenido del cuerpo.

## 7.3. Uniform Distributed Destination y clúster

Una UDD presenta un destino lógico con miembros distribuidos de configuración uniforme; el proveedor administra miembros en los JMS Servers targeteados. Permite distribuir carga y ofrecer disponibilidad, pero no equivale a replicar todos los mensajes en todos los miembros. Una weighted distributed destination es una alternativa antigua/deprecada y no está soportada en los escenarios modernos dynamic cluster/cluster-targeted JMS.

En dynamic cluster es preferible targetear recursos mediante cluster y JMS Servers compatibles con la estrategia de distribución, no seleccionar manualmente servidores dinámicos individuales para módulos o subdeployments. Para una UDD, el subdeployment suele apuntar a un JMS Server targeteado al cluster. Configurar la política de distribución y de migración de los JMS Servers.

## 7.4. Persistencia y migración

File store guarda datos en disco, requiere que la ubicación y permisos permitan recuperación. JDBC store los persiste en tablas DB. Elegir por latencia, durabilidad, disponibilidad y estrategia de recuperación; no asumir que JDBC es siempre más rápido. La persistencia no garantiza entrega exactamente una vez en todos los sistemas externos: fallos entre commit de negocio y ACK pueden causar reintentos. El consumidor debe diseñarse para tolerarlos.

Al mover un servicio JMS, el destino nuevo necesita el store, la configuración y ownership exclusivo. Aumentar miembros del cluster no mueve por arte de magia todos los mensajes acumulados. Antes de retirar instancias, drenar o aplicar procedimiento documentado para sus stores y destinos.

## 7.5. Integración entre sistemas

JMS Bridge conecta destinos de mensajería usando adaptadores y un mecanismo de forwarding, con niveles de calidad de servicio dependientes de recursos, configuración y transacciones. Store-and-Forward (SAF) permite aceptar mensajes y reenviarlos posteriormente cuando un destino remoto está disponible, con persistencia y restricciones según configuración. Foreign Server permite definir referencias JNDI a recursos JMS externos; no es un bridge que reenvía mensajes.

## 7.6. Monitorización y tratamiento de errores

Métricas habituales: mensajes actuales, mensajes pendientes, bytes actuales/pendientes, consumidores actuales, productores, conexiones y sesiones. Distinguir métricas acumuladas de valores instantáneos. Si crece backlog: comprobar tasa de entrada y salida, consumidores activos, pausas, transacciones, errores MDB, latencia DB y cuotas. Si no hay consumidores, revisar targeting, JNDI, credenciales y despliegue. Si hay reentrega repetida de un mensaje problemático, usar redelivery delay, límite de reintentos y error destination cuando estén configurados; registrar fallo y evitar ciclos infinitos.

La expiry policy gestiona mensajes caducados. Quotas limitan volumen de mensajes/bytes según configuración; no sustituyen dimensionamiento de store y disco. Pause production/consumption/insertion se aplican de manera distinta; una pausa deliberada puede ser la causa del backlog.

## 7.7. Actividad

Configurar módulo, subdeployment, factory, queue y store. Enviar 100 mensajes con consumidor detenido, observar métricas; arrancar consumidor y medir drenaje. Simular error controlado de procesamiento y configurar reentrega y destino de error. Diseñar UDD para dos miembros y contrastar si cada consumidor recibe todos los mensajes (no es el comportamiento de queue). Identificar cómo cambiaría el diseño para topic con suscripciones durables.

Fuentes: [Distributed Destinations](https://docs.oracle.com/en/middleware/standalone/weblogic-server/14.1.1.0/jmspg/dds.html), [JMS Cluster Configuration](https://docs.oracle.com/en/middleware/standalone/weblogic-server/14.1.1.0/jmsad/dynamic_messaging.html), [JMS Best Practices](https://docs.oracle.com/en/middleware/standalone/weblogic-server/14.1.1.0/jmsad/best_practice.html).

# 8. Seguridad avanzada y comunicaciones

## 8.1. Realms y proveedor de autenticación

Un security realm reúne proveedores que resuelven autenticación, autorización, roles, adjudicación, auditoría, mapeo de credenciales y otros servicios. El embedded LDAP soporta usuarios y grupos de proveedores predeterminados; un LDAP externo/Active Directory permite centralizar identidades. El nombre del usuario no concede por sí mismo permisos; se evalúan roles/políticas y grupos.

Configurar orden y flags al combinar providers:

| Flag | Semántica general |
|---|---|
| REQUIRED | Debe autenticar correctamente; se continúa evaluando la cadena |
| REQUISITE | Debe autenticar correctamente; ante fallo se corta |
| SUFFICIENT | Si tiene éxito y no ha fallado un REQUIRED anterior, puede completar la autenticación |
| OPTIONAL | Su resultado no es obligatorio por sí solo cuando hay otros proveedores decisivos |

El resultado depende de la cadena JAAS completa. Antes de tocar los flags, asegurar un acceso administrativo de recuperación: un error puede dejar fuera al propio administrador.

Ejemplo: un provider LDAP externo SUFFICIENT seguido de un DefaultAuthenticator REQUIRED puede permitir usuarios LDAP válidos o usuarios locales que satisfagan la evaluación restante. Cambiar el primer flag a REQUIRED sin sincronizar usuarios puede impedir el acceso a cuentas locales. No es correcto marcar todos SUFFICIENT sin evaluar requisitos.

## 8.2. Autenticación, autorización y auditoría

Autenticar verifica identidad; autorización determina permiso para realizar una acción; roles pueden evaluarse en contexto de recurso/tiempo; políticas vinculan roles y condiciones con acceso. Un usuario con contraseña correcta puede recibir HTTP 403 (autenticado pero sin permiso). HTTP 401 suele indicar autenticación requerida o fallida. Auditoría registra operaciones y eventos de seguridad de acuerdo con provider y política, no sustituye protección preventiva.

## 8.3. Identity y Trust

TLS requiere identidad del servidor (clave privada y certificado más cadena) y confianza del cliente (CA o ancla de confianza). En TLS mutuo ambas partes se autentican mediante certificados según configuración. El truststore del servidor contiene anclas para validar peers; el keystore de identidad contiene clave privada y cadena. Certificado caducado, hostname/SAN incorrectos, cadena incompleta y reloj desajustado son causas diferentes de handshake failure.

Diseños:
1. TLS passthrough: balanceador transporta sin terminar TLS, el backend presenta certificado.
2. TLS termination: proxy termina TLS y reenvía a backend por otro canal. Evaluar confidencialidad de este tramo.
3. TLS bridging/re-encryption: proxy termina TLS de cliente e inicia una sesión TLS independiente hacia backend. Configurar trust y nombres para ambos tramos.

Un frontend HTTPS no implica que todo el camino esté cifrado. Ajustar proxy plugin y cabeceras de forma que WebLogic solo confíe en proxies autorizados; no confiar globalmente en cabeceras aportadas por clientes. Administration Port separa tráfico administrativo seguro y, cuando se habilita, exige conexiones administrativas apropiadas. No confundirlo con puerto SSL ordinario de una aplicación.

## 8.4. Network Channels y Virtual Hosts

Network Channel (Network Access Point) configura rutas de comunicación y protocolos, listen address/port y propiedades físicas. Puede separar tráfico HTTP público, T3 interno, tráfico administrativo o replicación cuando proceda. No es un proxy de capa HTTP. Un Virtual Host selecciona aplicaciones según hostname/host header y targeting; permite que varios nombres se atiendan por una infraestructura común. Los puertos deben estar libres, con reglas de firewall y certificados adecuados.

Ejemplo: frontend HTTPS público llega al canal web de Managed Servers; el canal interno T3S se restringe a clientes y servicios autorizados; puerto de administración solo disponible desde red de gestión. El Node Manager escucha en una red privada de administración.

## 8.5. Ejercicio

Crear usuarios/grupos de laboratorio y roles de aplicación. Acceder con usuarios con y sin rol. Diseñar orden de providers y simular resultados con tabla. Inspeccionar certificados del proxy/backend sin desactivar validación de hostname. Explicar cómo renovar certificado y trust sin interrumpir consumo. Referencia: [seguridad WebLogic 14.1.1](https://docs.oracle.com/en/middleware/standalone/weblogic-server/14.1.1.0/secmg/).

# 9. JMX, WLST, WLDF y ajuste de rendimiento

## 9.1. Modelo de administración JMX

Un MBean representa información o operaciones de gestión; JMX permite acceder a atributos y operaciones. Los Configuration MBeans representan configuración persistente, los Runtime MBeans estado en ejecución. La vista Domain Runtime agrega acceso de ejecución a nivel de dominio desde Administration Server. No editar un atributo Runtime esperando que quede persistido. Configuración de dominio y estado de ejecución se consultan en árboles diferentes.

WLST online conecta a un servidor vivo y permite consultar runtime o usar edición transaccional. WLST offline lee/modifica configuración de un dominio sin conectarse a un servidor, usado para crear dominios. No tiene las métricas de JVM que solo existen durante ejecución. Evitar editar offline un dominio que está siendo gestionado simultáneamente online.

## 9.2. Ejemplo WLST online

```python
# Se ejecuta con wlst.sh (Jython 2.7, sintaxis de Python 2).
# Credenciales cifradas, generadas antes con storeUserConfig().
connect(userConfigFile='/opt/lab/wlst.config',
        userKeyFile='/opt/lab/wlst.key',
        url='t3s://admin.example.test:7002')
domainRuntime()
for server in cmo.getServerRuntimes():
    print server.getName(), server.getState()
disconnect()
exit()
```

Para modificar online, adquirir bloqueo con edit() y startEdit(), cambiar atributos, save() y activate(); ante fallo examinar la sesión y cancelar si corresponde. No activar cambios sin comprobar impacto y si requieren reinicio. Para recorrer los MBeans: ls(), cd() y get().

## 9.3. WebLogic Diagnostics Framework (WLDF)

- Harvester: selecciona atributos medibles de Runtime MBeans y recoge datos periódicos.
- Instrumentation: usa monitores, puntos de instrumentación y acciones para observar eventos de ejecución; puede añadir coste.
- Policies and Actions: reglas sobre métricas, eventos o registros y reacciones como notificación, log, diagnostic image u otras soportadas.
- Archive: conserva información diagnóstica según tipo y configuración.
- Diagnostic Image: captura puntual de información de subsistemas para análisis; puede contener datos sensibles.
- Monitoring Dashboard: visualización de series e indicadores (consola clásica en la release de referencia).

Ejemplo: recoger ActiveConnectionsCurrentCount y capacidad de un data source cada 30 segundos, evaluar una regla si permanece cerca de saturación, emitir alerta y correlacionar con tiempos de transacción. Una regla basada en umbral no demuestra causa raíz. Diseñar periodicidad y retención equilibrando coste de diagnóstico y valor informativo.

## 9.4. Threads y Work Managers

WebLogic emplea un pool de hilos autoajustable y Work Managers que aplican políticas de planificación a trabajos. Fair-share request class da proporciones relativas de acceso bajo contención; response-time request class expresa objetivo de tiempo; min-threads constraint protege un mínimo de concurrencia en determinados casos y max-threads constraint limita concurrencia. Capacity constraint limita trabajo aceptado según configuración. No garantizan latencia absoluta cuando DB está bloqueada.

Hogging thread: hilo ocupado más de lo esperado según heurística; stuck thread: excede umbral de ejecución configurado. No implica necesariamente deadlock; puede ser consulta lenta, I/O, bloqueo o CPU. Thread dump muestra stacks y locks; tomar varias muestras temporales para distinguir progreso de bloqueo. No matar threads de aplicación arbitrariamente.

## 9.5. JVM y diagnóstico integral

Heap almacena objetos; metaspace almacena metadata de clases fuera de heap. Off-heap y stacks afectan memoria total del proceso. Un OutOfMemoryError no se identifica únicamente observando heap. Una fuga se sospecha si el uso después de GC crece con carga comparable. Heap dump puede contener datos de clientes y credenciales; custodia y almacenamiento adecuados. Correlacionar GC logs, JFR según versión, CPU, RSS, thread dumps y métricas de aplicación. Evitar optimizaciones sin baseline.

Caso: HTTP lento, CPU baja y JDBC saturado. Antes de aumentar hilos, comprobar espera del pool, duración de SQL/transacciones y conexiones no liberadas. Aumentar threads puede generar más peticiones en espera. Si CPU alta con colas y pool sano, investigar perfiles y GC.

## 9.6. Práctica

Recoger estados y métricas usando WLST y Dashboard. Crear un módulo WLDF, seleccionar un runtime MBean e introducir una política de alerta con una condición de laboratorio. Generar carga acotada y comprobar que la regla se activa; después retirar la carga y evaluar falsos positivos. Comparar los registros de dominio/servidor y diagnóstico de JVM.

Fuente: [Políticas WLDF 14.1.1](https://docs.oracle.com/en/middleware/standalone/weblogic-server/14.1.1.0/wldfc/config_watches.html).

# 10. Aplicaciones y despliegue avanzado

## 10.1. Artefactos y staging

WAR contiene aplicación web; EAR agrega módulos empresariales y librerías; JAR puede contener EJB o bibliotecas, según contenido. Exploded deployment es un árbol de archivos en lugar de un archivo comprimido. Staging modes: stage copia artefactos a las ubicaciones de staging de los targets; nostage los targets acceden al origen (por ejemplo ubicación compartida); external_stage el administrador distribuye externamente archivos al directorio esperado. No asumir que modificar un WAR en disco actualiza inmediatamente todos los servidores.

Deployment Plan modifica valores de descriptores soportados por variables y asignaciones sin recompilar la aplicación. Permite adaptar entornos y no debería almacenar secretos sin protección. Shared Library proporciona artefactos compartidos con versiones declaradas y referencias en los descriptores. No equivale al classpath global de todo el servidor. Revisar dependencias y políticas de classloader ante conflictos.

## 10.2. Lifecycle y producción

Deploy registra y activa la aplicación en targets; start/stop cambia disponibilidad; undeploy elimina el registro de despliegue. Production redeployment permite versiones simultáneas durante transición de sesiones, sujeto a requisitos de versionado y compatibilidad. La versión vieja puede atender sesiones existentes mientras la nueva atiende nuevas, hasta retirement. No soluciona automáticamente cambios incompatibles de schema DB o sesiones.

Con WLST online se puede usar deploy, redeploy, startApplication, stopApplication y undeploy con los argumentos documentados de target y stage mode. weblogic.Deployer es alternativa CLI. Para automatizar, registrar resultados y comprobar estado efectivo por target; activar un deployment a nivel de dominio no garantiza que todos los servidores estén sanos. Un rollback exige tener versión anterior, plan y compatibilidad de datos.

## 10.3. Ejercicio

Desplegar una aplicación en cluster con modo stage. Verificar dónde aparece el artefacto. Preparar plan con valor de configuración ambiental no sensible; comparar con aplicación sin plan. Crear una biblioteca compartida de prueba y una referencia de aplicación. Ensayar despliegue de dos versiones con aplicación apta para production redeployment y observar sesiones. Aplicar un Work Manager a una aplicación. Fuente: [documentación 14.1.1](https://docs.oracle.com/en/middleware/standalone/weblogic-server/14.1.1.0/).

# 11. Docker y Kubernetes

## 11.1. Imagen frente a contenedor

La imagen define binarios, dependencias y configuración reproducible; el contenedor es una instancia en ejecución. Un tag mutable no identifica de forma inequívoca la imagen; preferir versión y digest para trazabilidad. Oracle Container Registry publica imágenes sujetas a condiciones de licencia. WIT (WebLogic Image Tool) ayuda a construir/actualizar imágenes WebLogic; WDT (WebLogic Deploy Tooling) modela dominios, recursos y aplicaciones de forma declarativa; WKO (WebLogic Kubernetes Operator) gestiona lifecycle de dominios en Kubernetes. Son herramientas distintas, no alternativas equivalentes.

No almacenar credenciales en Dockerfile, capas de imagen, WDT model o Git. Referenciar secretos y gestionar acceso. La configuración deseada debe estar versionada y no depender de modificaciones manuales dentro de un contenedor efímero.

## 11.2. Modelo Kubernetes

Pod: unidad programable con uno o varios contenedores y red compartida. Los pods pueden desaparecer y cambiar IP. Service presenta un endpoint estable y selecciona backends. Ingress/Gateway dirige tráfico HTTP con controlador correspondiente. PVC solicita almacenamiento persistente; su clase y modo de acceso determinan movilidad/compartición. El sistema de archivos local del pod no debe ser la única copia de mensajes ni logs necesarios tras recreación.

Operator observa recursos personalizados Domain y, según versión de WKO, Cluster, y reconcilia estado deseado con instancias, services y otros recursos. El dominio WebLogic sigue existiendo: Administration Server, Managed Servers y cluster no desaparecen por utilizar Kubernetes.

Modelos habituales:
- Domain on Persistent Volume: DOMAIN_HOME persiste fuera del pod.
- Domain in Image: contiene dominio en imagen; los cambios requieren estrategia de imagen/configuración.
- Model in Image: WDT describe dominio, se genera/actualiza según modelo y la lógica del Operator; según versión se pueden asociar imágenes auxiliares.

## 11.3. Escalado, probes y recuperación

Readiness indica si un pod puede recibir tráfico de Service; no reinicia el proceso. Liveness detecta ausencia de salud y puede provocar reinicio de contenedor. Startup probe evita que liveness/readiness penalicen un arranque lento antes de completar inicialización. No utilizar una consulta frágil a todas las dependencias externas como liveness sin analizar cascadas de reinicio.

Escalado de cluster WebLogic requiere ajustar la cantidad deseada mediante mecanismo soportado por WKO, con métricas y automatización si se desea. No asumir que HPA controla directamente cualquier dominio o que escalar Deployment es equivalente a escalar el recurso Cluster del Operator. HPA necesita integración o recurso de escala soportado. Añadir réplicas no aumenta DB, disco ni sesiones disponibles automáticamente.

Si un pod de Managed Server desaparece, Kubernetes/Operator puede reconciliarlo y arrancar otro. Esto no replica sesiones o mensajes por sí solo. Alta disponibilidad se diseña combinando replicación WebLogic, storage, dependencias, pods distribuidos entre nodos, políticas de interrupción, readiness y capacidad.

## 11.4. Observabilidad y práctica

Logs a stdout/stderr o a un fichero que lea un recolector centralizado; kubectl logs lee la salida del contenedor y kubectl logs --previous la de la instancia anterior. Eventos y describe permiten detectar Pending, fallos de montaje, ImagePullBackOff y problemas de probes. Un CrashLoopBackOff exige revisar causa de salida, no solo reiniciar.

```bash
kubectl get pods,svc -n wls-lab
kubectl get events -n wls-lab --sort-by=.lastTimestamp
kubectl describe pod NOMBRE -n wls-lab
kubectl logs NOMBRE -n wls-lab
kubectl logs NOMBRE -n wls-lab --previous
```

Práctica: desplegar el ejemplo de dominio del Operator, comprobar Domain/Cluster CR, Service y endpoints; aumentar las réplicas del recurso Cluster y observar la reconciliación. Borrar un pod de Managed Server y comprobar restauración de instancias y comportamiento de sesiones. Comparar un log temporal con log centralizado. Referencias: [WKO](https://oracle.github.io/weblogic-kubernetes-operator/), [WDT](https://oracle.github.io/weblogic-deploy-tooling/), [WIT](https://oracle.github.io/weblogic-image-tool/).

# 12. Plan de autoestudio y lista de comprobación

Se propone estudiar por ciclos: leer capítulo, explicar concepto sin apuntes, realizar práctica, anotar evidencia y fallos, repasar documentación de 14.1.1. No memorizar únicamente comandos.

| Sesión | Trabajo |
|---|---|
| 1 (2 h) | Versiones, instalación silenciosa, plantillas, MSI |
| 2 (2 h) | Clústeres dinámicos, migración, leasing y Coherence |
| 3 (2 h) | JDBC, TLOG, XA, análisis de pools |
| 4 (2 h) | JMS, UDD, stores, monitorización, integración |
| 5 (2 h) | Seguridad, canales, TLS, providers |
| 6 (2 h) | WLST, JMX, WLDF, Work Managers, despliegues |
| 7 (2 h) | Docker, Kubernetes y WKO |
| 8 (2 h) | Simulacro A y corrección posterior |
| 9 (2 h) | Simulacro B y corrección posterior |

Repetir el simulacro después de estudiar errores. Como objetivo interno, alcanzar 80–85 % de aciertos con explicaciones propias, no solo superar la nota de corte.

- [ ] Distingo Java SE, Java EE, Jakarta EE y namespace por versión.
- [ ] Sé crear y empaquetar un dominio y explicar MSI.
- [ ] Distingo Node Manager, Administration Server y Managed Server.
- [ ] Puedo elegir entre configured/dynamic cluster y explicar leasing.
- [ ] Distingo replicación HTTP, migración de servicio, whole server y Coherence.
- [ ] Dimensiono JDBC globalmente, explico GridLink, XA y TLOG.
- [ ] Configuro destino JMS y explico UDD, subdeployment, store y redelivery.
- [ ] Puedo diagnosticar autenticación, autorización y TLS.
- [ ] Consulto MBeans de configuración y ejecución con WLST.
- [ ] Explico Harvester, policies y restricciones de Work Managers.
- [ ] Distingo staging modes, planes, librerías y production redeployment.
- [ ] Entiendo imagen, pod, Service, Operator y escalado.

## Referencias generales de estudio

- [Oracle WebLogic 14.1.1 Documentation](https://docs.oracle.com/en/middleware/standalone/weblogic-server/14.1.1.0/): índice principal para estudiar administración en la versión del examen.
- [Oracle WebLogic 15.1.1 Documentation](https://docs.oracle.com/en/middleware/standalone/weblogic-server/15.1.1/): contrastar prácticas del curso.
- [Oracle University](https://mylearn.oracle.com/): formación, registro y comprobación de objetivos.
- [Oracle exam scoring FAQ](https://docs.oracle.com/en/education/customer-success/digital-learning-kit/ml-cert-faq/topics/ScoreReview.html): Oracle indica que los errores no penalizan más allá de puntuar cero.
