# Simulacro A — Oracle WebLogic Server 14c Administrator Professional (1Z0-136)

**Sin apuntes y con reloj: el examen real da 120 minutos para 60 preguntas.**

Duración: 120 minutos. 60 preguntas. Una sola respuesta correcta, salvo que se pida elegir dos. Anota las letras en la hoja de respuestas. Corrige con el solucionario al terminar.

## 01. ¿Cuál es la característica de una Uniform Distributed Queue?

- A. Todos los consumidores de la cola reciben una copia de cada mensaje enviado
- B. Un destino físico que replica cada mensaje en todos los JMS Servers del cluster
- C. Una cola alojada en el Administration Server que reparte mensajes a los Managed Servers
- D. Destino lógico con miembros uniformes en varios JMS Servers

## 02. ¿Qué dos datos incluye la cookie JSESSIONID de una aplicación con sesión replicada en un cluster?

**Seleccionar DOS respuestas.**

- A. El identificador JVM del servidor primario de la sesión
- B. El nombre del usuario autenticado y sus grupos
- C. La dirección del balanceador que atendió la primera petición
- D. El identificador JVM del servidor secundario con la réplica

## 03. ¿Qué árbol WLST da acceso a los runtimes de todos los servidores del dominio a través del Administration Server?

- A. domainRuntime()
- B. serverRuntime()
- C. edit()
- D. serverConfig()

## 04. Un alumno migra un WAR con javax.servlet de WebLogic 14.1.1 a 15.1.1. ¿Qué debe tener presente?

- A. Pasar sus APIs empresariales a jakarta y revisar dependencias y descriptores
- B. Basta con desplegarla con un deployment plan que traduzca javax a jakarta al cargarla
- C. Solo debe cambiar el JDK; las APIs no cambian
- D. Debe renombrar todos los paquetes javax, incluido javax.sql, a su equivalente jakarta

## 05. ¿Qué dos requisitos son relevantes para migración de un servicio persistente?

**Seleccionar DOS respuestas.**

- A. Propiedad exclusiva coordinada
- B. Acceso del nuevo propietario al store
- C. Que ambos servidores escriban a la vez en el store compartido
- D. Vaciar el store antes de migrar para evitar duplicados

## 06. ¿Qué dos recursos localiza habitualmente un cliente JMS vía JNDI?

**Seleccionar DOS respuestas.**

- A. TLOG
- B. Connection Factory
- C. Harvester
- D. Queue o Topic

## 07. Un servicio JMS debe recuperarse en MS2 sin arrancar la JVM MS1. ¿Qué mecanismo corresponde?

- A. HTTP Redirect
- B. Deployment Plan
- C. Service Migration
- D. Whole Server Migration

## 08. ¿Qué recurso contiene definiciones de destinos y factories JMS?

- A. Machine
- B. Deployment Plan JDBC
- C. JMS Module
- D. Work Manager

## 09. ¿Qué subsistema recopila atributos medibles de Runtime MBeans?

- A. Harvester
- B. Virtual Host
- C. Node Manager
- D. JMS Bridge

## 10. Se copia el driver JDBC de PostgreSQL en DOMAIN_HOME/lib. ¿Qué hace falta para que lo pueda usar un data source?

- A. Activar los cambios en la consola, porque lib/ se recarga en caliente
- B. Reiniciar los servidores, que solo leen lib/ al arrancar
- C. Incluir también el driver dentro del WAR de cada aplicación
- D. Registrar el JAR como Shared Library y referenciarlo desde el data source

## 11. ¿Qué herramienta permite construir una plantilla de dominio reutilizable?

- A. Domain Template Builder
- B. Oracle HTTP Server
- C. JMS Bridge
- D. Diagnostic Image Capture

## 12. Un servidor no consigue arrancar porque Node Manager rechaza conexión. ¿Qué se comprueba primero?

- A. La dirección, el puerto, el TLS y las credenciales de Node Manager
- B. El estado de los despliegues de aplicaciones en ese servidor
- C. El tamaño del heap y los argumentos de arranque del servidor gestionado
- D. Los nombres JNDI de los recursos que usa la aplicación en ese servidor

## 13. ¿Qué función tiene JMS Bridge?

- A. Definir referencias JNDI a colas de otro proveedor sin reenviar mensajes
- B. Repartir la carga de una cola distribuida entre sus miembros
- C. Reenviar mensajes de un destino a otro, con la calidad de servicio configurada
- D. Replicar los mensajes de una cola en todos los miembros de un cluster

## 14. ¿Qué propiedad de Work Manager limita concurrencia de trabajo?

- A. Fair Share Request Class
- B. Min Threads Constraint
- C. Response Time Request Class
- D. Max Threads Constraint

## 15. ¿Qué modo presupone que un origen de despliegue es accesible para targets sin copia automática a todos?

- A. MSI
- B. stage
- C. XA
- D. nostage

## 16. ¿Dónde se configura normalmente la identidad de arranque desatendido de una instancia?

- A. En nodemanager.domains, junto a la ruta del dominio
- B. Un boot.properties protegido en servers/<servidor>/security
- C. En el keystore de identidad del servidor, junto al certificado
- D. En el config.xml del dominio, dentro de la entrada del servidor

## 17. ¿Qué proporciona la afinidad HTTP sin replicación de sesión?

- A. Que las peticiones se repartan por turnos sin tener en cuenta la sesión
- B. Que la sesión sobreviva a la caída del servidor que la atendía
- C. Que el usuario vuelva al mismo servidor mientras siga vivo
- D. Una copia de la sesión en otro servidor

## 18. ¿Qué herramienta ayuda a construir imágenes WebLogic reproducibles?

- A. WebLogic Kubernetes Operator
- B. WebLogic Image Tool
- C. RCU
- D. WebLogic Deploy Tooling

## 19. ¿Qué permite la separación entre ORACLE_HOME y DOMAIN_HOME?

- A. Que cada dominio use una versión distinta de WebLogic sin instalar nada más
- B. Que todos los dominios de la máquina compartan un único config.xml
- C. Parchear los binarios sin tocar los dominios y tener varios por instalación
- D. Que los Managed Servers arranquen sin el Administration Server

## 20. ¿Qué contiene un TLOG?

- A. El historial de SQL de cada data source
- B. Lo necesario para recuperar transacciones globales
- C. Una copia de todos los mensajes JMS enviados dentro de transacciones
- D. Las sesiones HTTP replicadas que participan en una transacción

## 21. Un cambio de configuración requiere restart. ¿Qué implica activate() en WLST?

- A. Confirma el cambio en la configuración, pero no llega al runtime hasta reiniciar
- B. Aplica el cambio en caliente porque WLST fuerza los atributos no dinámicos
- C. Deja el cambio en el carrito, pendiente de confirmar desde la consola
- D. Reinicia automáticamente los servidores afectados para aplicar el cambio

## 22. Se despliega presentación en cluster web y EJB en otro cluster. ¿Qué se gana principalmente?

- A. Replicación automática de las sesiones HTTP entre ambos clusters
- B. Una configuración más sencilla, con un único cluster que administrar
- C. Menos latencia, porque las llamadas al EJB dejan de ser remotas
- D. Escalar y aislar cada capa por separado

## 23. Se cambia un parámetro de descriptor entre test y producción sin recompilar. ¿Qué se usa?

- A. Work Manager
- B. Shared Library
- C. Deployment Plan
- D. Server Template

## 24. ¿Cuál es el riesgo de retirar un miembro con JMS y store aún pendientes?

- A. Que el Administration Server no pueda arrancar hasta recrear el store
- B. Que el cluster pierda la configuración de los JMS Modules targeteados a él
- C. Dejar mensajes pendientes en un store que ya no atiende ningún servidor del cluster
- D. Que los mensajes se dupliquen en todos los miembros restantes del cluster

## 25. ¿Qué herramienta reconcilia Domain y otros recursos WebLogic en Kubernetes?

- A. WebLogic Deploy Tooling
- B. WebLogic Image Tool
- C. Node Manager dentro de cada pod
- D. WebLogic Kubernetes Operator

## 26. Varias aplicaciones precargan cachés desde la misma base de datos al arrancar. ¿Qué atributo permite escalonar su arranque?

- A. Staging Mode
- B. Deployment Order
- C. Deployment Plan
- D. Work Manager

## 27. ¿Qué dos métricas orientan el diagnóstico de agotamiento de pool?

**Seleccionar DOS respuestas.**

- A. Solicitudes de reserva en espera o fallidas
- B. Tiempo de arranque del Managed Server
- C. Número de sentencias en la caché de sentencias
- D. Conexiones activas

## 28. ¿Cuál es la función de un Migratable Target?

- A. Reiniciar en otra máquina un servidor completo que ha caído
- B. Agrupar servicios que pueden moverse juntos a otro servidor del cluster
- C. Repartir las peticiones HTTP entre los miembros de un cluster
- D. Definir los servidores que forman parte de un cluster dinámico

## 29. ¿Qué dos componentes se necesitan para acreditar identidad TLS de un servidor?

**Seleccionar DOS respuestas.**

- A. Certificado con cadena correspondiente
- B. La contraseña del usuario administrador del dominio
- C. Clave privada del servidor
- D. El truststore con las CA de los clientes

## 30. ¿Qué dos afirmaciones sobre WLST offline son ciertas?

**Seleccionar DOS respuestas.**

- A. Aplica los cambios en caliente a los servidores en ejecución
- B. No obtiene métricas de ejecución: no se conecta a ningún servidor
- C. Puede crear o modificar un dominio sin servidores arrancados
- D. Permite consultar el estado de los hilos de cada servidor

## 31. ¿Qué dos elementos de un diseño de Coherence ayudan a tolerar el fallo de un miembro?

**Seleccionar DOS respuestas.**

- A. Una caché local en cada JVM, sin backups
- B. Guardar todos los backups en un mismo host dedicado
- C. Particiones distribuidas
- D. Copias de respaldo en miembros distintos

## 32. ¿Qué representa una Machine en la configuración de WebLogic?

- A. Un grupo de servidores que comparten configuración y despliegues
- B. Representación lógica de un host, asociada a su Node Manager
- C. El proceso que arranca y supervisa los servidores de un host
- D. Una VM que crea WebLogic

## 33. ¿Qué distingue un Network Channel de un Virtual Host?

- A. El canal elige aplicación por cabecera Host; el virtual host abre un puerto
- B. El canal define dirección, puerto y protocolo; el virtual host elige por nombre
- C. Son lo mismo: el virtual host es un canal con un nombre DNS asociado
- D. El canal solo sirve para HTTP; el virtual host sirve para T3 e IIOP

## 34. Se quiere definir 5 instancias con propiedades derivadas de una plantilla común. ¿Qué diseño encaja?

- A. Cinco dominios creados con la misma plantilla de dominio
- B. Un Migratable Target con cinco candidatos
- C. Cinco servidores configurados a mano en un cluster
- D. Dynamic Cluster con Server Template

## 35. ¿Qué dos operaciones son apropiadas para preparar un directorio de Managed Server en un segundo host?

**Seleccionar DOS respuestas.**

- A. Copiar solo config.xml al nuevo host
- B. Crear con el Configuration Wizard otro dominio con el mismo nombre
- C. unpack con la plantilla en destino
- D. pack -managed=true

## 36. Se necesita redirigir mensajes que fallan repetidamente. ¿Qué configurar?

- A. Un límite de reentregas y un destino de error para los mensajes fallidos
- B. Una expiración corta para que el mensaje caduque y se descarte
- C. Reintentos ilimitados con un retardo entre cada uno
- D. Un segundo MDB sobre la misma cola para repartir los fallos

## 37. Un servidor permanece STARTING. ¿Qué dos evidencias resultan útiles?

**Seleccionar DOS respuestas.**

- A. El estado del balanceador frontal
- B. El access.log del servidor
- C. Log de arranque del servidor
- D. Thread dumps si la JVM está viva

## 38. ¿Qué recurso define una biblioteca con referencia declarativa desde varias aplicaciones?

- A. Deployment Plan
- B. Server Template
- C. Work Manager
- D. Shared Java EE Library

## 39. Una aplicación se despliega con el modelo de seguridad Custom Roles. ¿De dónde salen los roles y las políticas?

- A. Roles y políticas, de los descriptores web.xml y weblogic.xml
- B. Roles y políticas, del realm; los descriptores se ignoran
- C. Roles del realm; políticas de los descriptores de la aplicación
- D. Roles de weblogic.xml; políticas del realm

## 40. ¿Qué diferencia un grupo de un rol de seguridad?

- A. El grupo agrupa usuarios; el rol da permisos en un contexto
- B. El rol agrupa usuarios de forma estática; el grupo se calcula en cada petición
- C. No hay diferencia entre ambos
- D. El grupo se define en la aplicación; el rol solo existe en el LDAP externo

## 41. ¿Qué solución preserva logs después de la sustitución de un pod?

- A. Enviar los logs a un recolector central o a un volumen persistente
- B. Fijar la IP del pod para que el nuevo herede sus ficheros
- C. Escribir los logs en el sistema de archivos del contenedor
- D. Usar kubectl logs --previous como único histórico

## 42. ¿Qué componente de seguridad permite registrar eventos de acceso según configuración?

- A. Authorization provider
- B. Auditing provider
- C. Credential Mapping provider
- D. Role Mapping provider

## 43. Cuatro servidores poseen cada uno un pool con máximo 40. ¿Cuál es la capacidad máxima teórica agregada de ese recurso?

- A. 120
- B. 160
- C. 40
- D. 80

## 44. El Administration Server de un dominio deja de estar disponible. Los dos Managed Servers estaban RUNNING. ¿Qué ocurre normalmente?

- A. Siguen sirviendo aplicaciones, sin administración central
- B. Uno de ellos pasa a ser Administration Server
- C. Siguen activos solo hasta que caduca su lease, y luego se detienen
- D. Node Manager los para de forma ordenada al perder el contacto

## 45. ¿Qué recurso utiliza el plugin OHS para repartir peticiones a Managed Servers?

- A. La lista de backends o cluster declarada en su configuración
- B. Los puertos de Node Manager de cada máquina
- C. El balanceo que le indica el Administration Server en cada petición
- D. La consulta DNS del nombre del cluster en cada petición

## 46. Un backlog crece mientras cesa consumo. ¿Qué dos métricas revisaría primero?

**Seleccionar DOS respuestas.**

- A. Messages Current Count
- B. Messages Received Count
- C. Connections High Count
- D. Consumers Current Count

## 47. ¿Qué tipo de data source aprovecha FAN en Oracle RAC?

- A. XA Data Source
- B. Generic Data Source
- C. Multi Data Source
- D. Active GridLink

## 48. ¿Qué ventaja ofrece production redeployment a una aplicación versionada compatible?

- A. Permite volver a la versión anterior sin conservar el archivo original
- B. Migra automáticamente las sesiones activas a la nueva versión
- C. Conviven dos versiones mientras terminan las sesiones antiguas
- D. Actualiza la aplicación sin necesidad de asignarle una versión nueva

## 49. Un consumo JMS y una actualización SQL deben confirmarse de forma coordinada. ¿Qué tecnología permite coordinar dos recursos XA?

- A. Replicación de sesión en memoria
- B. Un data source no XA con commit automático
- C. Store-and-Forward entre los dos recursos
- D. JTA con recursos XA

## 50. Se aumenta el Statement Cache Size de un data source y el rendimiento no cambia. ¿Cuál es la causa más probable?

- A. La aplicación no usa sentencias preparadas
- B. El pool está configurado con la capacidad inicial al mínimo
- C. La caché solo se aplica después de reiniciar la base de datos
- D. El data source no es de tipo XA

## 51. Un proveedor REQUIRED falla. Otro posterior SUFFICIENT autentica. ¿Qué principio se aplica?

- A. Depende del orden alfabético
- B. Autentica: un SUFFICIENT con éxito anula los fallos anteriores
- C. Autentica, pero solo con los grupos del proveedor SUFFICIENT
- D. Falla la autenticación: el REQUIRED fallido no se compensa

## 52. Se necesita instalar los binarios en 20 hosts sin intervención. ¿Qué fichero facilita esta operación?

- A. boot.properties
- B. Una plantilla de dominio (pack)
- C. nodemanager.properties
- D. Response file

## 53. ¿Qué diferencia durable subscription de persistent delivery?

- A. La durable se aplica a colas; la entrega persistente, solo a topics
- B. La durable guarda el mensaje en disco; la persistente lo reintenta en memoria
- C. Son lo mismo: un mensaje persistente siempre llega al suscriptor desconectado
- D. La durable conserva la suscripción; la persistente protege el mensaje

## 54. ¿Qué recurso establece targeting específico de una queue dentro de un módulo?

- A. Migratable Target
- B. Subdeployment
- C. Destination Key
- D. Connection Factory

## 55. Un Managed Server previamente inicializado debe arrancar sin acceso temporal al Administration Server. ¿Qué funcionalidad se evalúa?

- A. Whole Server Migration
- B. Managed Server Independence Mode
- C. Crash Recovery de Node Manager
- D. Service Migration

## 56. WLDF observa una condición de pool saturado y envía notificación. ¿Qué mecanismo se usa?

- A. Instrumentation
- B. Harvester
- C. Policies and Actions
- D. Diagnostic Image

## 57. ¿Qué dos mecanismos permiten dirigir tráfico a pods sanos y localizar endpoints cambiantes?

**Seleccionar DOS respuestas.**

- A. Kubernetes Service
- B. Readiness probes
- C. IP fija de cada pod
- D. Liveness probes

## 58. ¿Qué condición debe verificarse antes de realizar rolling upgrade?

- A. Que Oracle soporte esa combinación de versiones y ese tipo de actualización
- B. Que las sesiones HTTP no estén replicadas durante la actualización
- C. Que todos los servidores del cluster estén parados antes de empezar
- D. Que el Administration Server se actualice el último, tras los gestionados

## 59. En TLS bridging ¿qué conexiones TLS existen?

- A. Una entre cliente y backend, con el proxy validando el certificado
- B. Solo la del cliente al proxy
- C. Dos: cliente-proxy y proxy-backend
- D. Una sola, de extremo a extremo, que el proxy reenvía sin descifrar

## 60. ¿Qué modo copia el artefacto a directorios staging de los targets?

- A. nostage
- B. external_stage
- C. stage
- D. offline

## Hoja de respuestas

| Pregunta | Respuesta | Pregunta | Respuesta | Pregunta | Respuesta |
|---:|---|---:|---|---:|---|
| 1 | | 21 | | 41 | |
| 2 | | 22 | | 42 | |
| 3 | | 23 | | 43 | |
| 4 | | 24 | | 44 | |
| 5 | | 25 | | 45 | |
| 6 | | 26 | | 46 | |
| 7 | | 27 | | 47 | |
| 8 | | 28 | | 48 | |
| 9 | | 29 | | 49 | |
| 10 | | 30 | | 50 | |
| 11 | | 31 | | 51 | |
| 12 | | 32 | | 52 | |
| 13 | | 33 | | 53 | |
| 14 | | 34 | | 54 | |
| 15 | | 35 | | 55 | |
| 16 | | 36 | | 56 | |
| 17 | | 37 | | 57 | |
| 18 | | 38 | | 58 | |
| 19 | | 39 | | 59 | |
| 20 | | 40 | | 60 | |
