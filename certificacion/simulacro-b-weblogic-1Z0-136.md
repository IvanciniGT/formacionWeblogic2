# Simulacro B — Oracle WebLogic Server 14c Administrator Professional (1Z0-136)

**Sin apuntes y con reloj: el examen real da 120 minutos para 60 preguntas.**

Duración: 120 minutos. 60 preguntas. Una sola respuesta correcta, salvo que se pida elegir dos. Anota las letras en la hoja de respuestas. Corrige con el solucionario al terminar.

## 01. Desde Java 8, ¿dónde guarda la JVM los metadatos de las clases cargadas?

- A. En la generación vieja del heap
- B. En Metaspace, fuera del heap
- C. En PermGen, dentro del heap
- D. En la pila de cada hilo

## 02. Dos Managed Servers de un cluster están en el mismo host físico. ¿Qué vulnerabilidad permanece?

- A. El cluster no puede usar unicast si dos miembros comparten host
- B. No pueden replicar sesiones entre ellos al compartir dirección IP
- C. Node Manager solo puede arrancar uno de los dos servidores
- D. Que un fallo de ese host físico deje fuera de servicio a los dos servidores a la vez

## 03. ¿Qué patrón de uso del heap hace sospechar una fuga de memoria?

- A. El valle tras cada GC sube de forma sostenida con una carga similar
- B. El heap sube y baja en diente de sierra con recolecciones frecuentes
- C. De vez en cuando un major GC libera de golpe mucha memoria
- D. El uso del heap crece rápido en los minutos siguientes al arranque

## 04. ¿Qué dos motivos típicos causan fallo de TLS al validar un servidor?

**Seleccionar DOS respuestas.**

- A. El servidor usa el puerto SSL por defecto (7002)
- B. Cadena de confianza incompleta o no confiable
- C. El keystore de identidad es de tipo PKCS12
- D. SAN/hostname no coincide

## 05. ¿Qué dos efectos corresponden a probes?

**Seleccionar DOS respuestas.**

- A. Liveness saca el pod del Service sin reiniciarlo
- B. Readiness condiciona tráfico al pod
- C. Liveness puede provocar reinicio si falla
- D. Readiness reinicia el contenedor si falla

## 06. Un plan de despliegue permite cambiar ciertos atributos ambientales. ¿Qué NO garantiza?

- A. Compatibilidad del bytecode con otra plataforma EE
- B. Configurar asignaciones compatibles a descriptores
- C. Evitar modificar manualmente el archivo original para ciertos cambios
- D. Separar ciertos parámetros por entorno

## 07. Un destino remoto no está disponible temporalmente y se quiere reenviar cuando vuelva. ¿Qué tecnología se evalúa?

- A. Store-and-Forward
- B. Uniform Distributed Destination
- C. Foreign Server
- D. Message selector

## 08. Se copia una plantilla gestionada a una máquina sin WebLogic instalado. ¿Qué falta antes de utilizarla?

- A. Ejecutar nmEnroll antes de copiar la plantilla al host
- B. Recrear la Machine en el Administration Server con el nuevo nombre
- C. Instalar el JDK certificado y un Oracle Home de la misma versión
- D. Nada: la plantilla managed incluye los binarios de WebLogic

## 09. Una JVM usa disco local de contenedor para estado crítico. ¿Qué riesgo hay al reemplazar el pod?

- A. Aumento garantizado de durabilidad
- B. Conversión de datos en imagen automáticamente
- C. Pérdida del estado efímero
- D. Imposibilidad de usar Service

## 10. ¿Qué mecanismo reinicia una identidad completa de servidor en otra máquina apta?

- A. Whole Server Migration
- B. JMS Redelivery
- C. Service Migration
- D. Virtual Hosting

## 11. Un diseño usa Database Leasing. ¿Qué dependencia es crítica?

- A. Que haya multicast habilitado entre los miembros
- B. Un Coherence cluster asociado al cluster WebLogic
- C. Un único certificado de cliente para todos los usuarios
- D. Disponibilidad de la base/tabla de leasing

## 12. Se desea crear un dominio offline antes de ponerlo en marcha. ¿Qué herramienta permite definirlo por script?

- A. weblogic.Deployer
- B. WLST offline
- C. Remote Console
- D. WLST online

## 13. ¿Cuáles son dos elementos de la configuración de proxy HTTP que afectan disponibilidad?

**Seleccionar DOS respuestas.**

- A. El nombre del dominio WebLogic
- B. El puerto de Node Manager de cada máquina
- C. Backends o cluster apropiados
- D. Health/timeout y afinidad según frontend

## 14. ¿Qué hace un MDB en una aplicación?

- A. Define las colas y factories del módulo JMS de la aplicación
- B. Envía mensajes a una cola cuando lo invoca un cliente HTTP
- C. Reenvía mensajes entre dos proveedores JMS distintos
- D. Consume mensajes de forma asíncrona, con el contenedor gestionando hilos y transacciones

## 15. Se decide configurar JDBC TLOG Store. ¿Qué dos condiciones comprobar?

**Seleccionar DOS respuestas.**

- A. Que el data source del TLOG sea de tipo XA
- B. Acceso de recuperación y disponibilidad de la DB
- C. Un File Store compartido como respaldo del TLOG
- D. Data source y esquema apropiados

## 16. Un pool muestra muchas conexiones activas y solicitudes esperando; la base está al límite de sesiones. ¿Cuál es la primera decisión razonable?

- A. Subir MaxCapacity del pool hasta que dejen de esperar solicitudes
- B. Activar Test Connections On Reserve para liberar conexiones ocupadas
- C. Reducir Connection Reserve Timeout para que las esperas fallen antes
- D. Investigar fugas de conexiones y SQL lento antes de tocar MaxCapacity del pool

## 17. ¿Quién reparte las peticiones HTTP entre los miembros de un cluster WebLogic?

- A. El Administration Server, que actúa como proxy del cluster
- B. Node Manager, según la carga de cada máquina
- C. Los propios miembros, mediante mensajes unicast entre ellos
- D. Un componente externo: OHS con plugin, otro balanceador o un Service

## 18. ¿Qué se configura para autenticación de cliente mediante certificado?

- A. Desactivar la verificación de nombre de host en el servidor
- B. SSL bidireccional y confianza en la CA de los clientes
- C. Un certificado de servidor firmado por una CA pública
- D. Un Identity Asserter de cabeceras HTTP sin TLS

## 19. Un cluster tiene dos servidores explícitos y tres generados desde template. ¿Cómo se clasifica?

- A. Coherence-only cluster
- B. Virtual Host
- C. Mixed Cluster
- D. Singleton Domain

## 20. Un consumidor procesa un mensaje pero falla antes del ACK/commit. ¿Qué posibilidad debe contemplar el diseño?

- A. Que el mensaje se pierda sin dejar rastro
- B. Que la cola se bloquee hasta reiniciar el servidor
- C. Que el mensaje vaya directo al destino de error
- D. Que se lo vuelvan a entregar, así que el procesamiento debe ser idempotente

## 21. ¿Cuál es una ventaja de targetear JMS Server al cluster según el diseño soportado para dynamic cluster?

- A. No tener que listar a mano cada servidor dinámico
- B. Que el JMS Server solo arranque en el primer miembro
- C. Que el JMS Server no necesite persistent store
- D. Que todos los mensajes se repliquen en cada miembro

## 22. En external_stage, ¿quién se responsabiliza de distribuir los archivos?

- A. El Administration Server
- B. Node Manager
- C. El administrador/proceso externo
- D. Cada Managed Server, desde el origen

## 23. ¿Qué diferencia fundamental hay entre una queue y un topic?

- A. La cola guarda mensajes en disco; el topic solo en memoria
- B. La cola admite varios productores; el topic solo uno por destino
- C. Cola: un consumidor por mensaje; topic: una copia por suscripción
- D. La cola entrega en orden; el topic reparte por turnos entre consumidores

## 24. ¿Cuál es una condición relevante al usar Consensus Leasing para migración automática?

- A. Una tabla de leasing en una base de datos accesible
- B. Un store compartido en el Administration Server
- C. Node Manager configurado y accesible en todas las máquinas candidatas
- D. Multicast habilitado entre todos los miembros del cluster

## 25. Un primer despliegue en modo stage falla. Se corrige el target y la aplicación no arranca porque falta el archivo en stage/. ¿Qué se hace?

- A. Copiar a mano el WAR en servers/<servidor>/stage de cada servidor
- B. Eliminar el despliegue y desplegarlo de nuevo con el target correcto
- C. Cambiar el modo a nostage sin modificar la ruta del archivo
- D. Reiniciar el Administration Server para que repita la copia

## 26. El servidor instalado en un segundo host no puede contactar al Admin Server y nunca obtuvo configuración. ¿Es MSI suficiente por sí solo?

- A. Sí, porque MSI descarga la configuración cuando el Admin vuelve
- B. No: necesita haber obtenido antes la configuración
- C. Sí: MSI crea una configuración mínima para arrancar
- D. Sí, si Node Manager tiene acceso al Administration Server

## 27. ¿Qué dos comprobaciones pertenecen al mantenimiento OPatch?

**Seleccionar DOS respuestas.**

- A. Que los servidores sigan arrancados durante el parcheo
- B. Que el dominio esté en modo desarrollo
- C. Prerrequisitos y README del parche
- D. Inventario y conflictos de Oracle Home

## 28. Se hace stop de una aplicación. ¿Qué la distingue de undeploy?

- A. Stop la retira del dominio; undeploy solo la para en un servidor
- B. Stop deja de servirla, pero sigue registrada y desplegada en sus targets
- C. No hay diferencia: ambos quitan la aplicación del config.xml
- D. Stop borra los archivos de staging; undeploy conserva el registro

## 29. ¿Qué acción distingue parada ordenada de forzada?

- A. Que se pierdan las sesiones de todos los usuarios
- B. Que se guarden los cambios pendientes del carrito
- C. Deja terminar el trabajo en curso
- D. Que no se reinicie solo

## 30. Dos aplicaciones necesitan versiones distintas de una biblioteca. ¿Qué examinar?

- A. El modo de staging con el que se desplegó cada aplicación
- B. Versiones de la Shared Library y sus referencias
- C. El orden de despliegue de las dos aplicaciones en el dominio
- D. Los Work Managers de cada una

## 31. ¿Qué recurso permite referenciar recursos JNDI JMS de otro proveedor sin actuar como reenviador?

- A. JMS Bridge
- B. Foreign Server
- C. Uniform Distributed Destination
- D. Store-and-Forward

## 32. Una JVM está RUNNING pero su health es degradado. ¿Qué conclusión es correcta?

- A. Estado de lifecycle y health no son equivalentes
- B. RUNNING garantiza que todas las aplicaciones funcionan
- C. Hay que reconstruir el Oracle Home inmediatamente
- D. Degradado implica siempre que el proceso no existe

## 33. ¿Qué distingue WDT de WIT?

- A. WDT describe dominios y recursos; WIT construye imágenes
- B. Son la misma herramienta en versiones distintas
- C. WIT describe dominios en YAML; WDT construye imágenes
- D. WDT gestiona dominios en Kubernetes; WIT arranca sus servidores

## 34. ¿Qué dos aspectos se revisan para persistencia con File Store?

**Seleccionar DOS respuestas.**

- A. Que lo compartan varios servidores escribiendo a la vez
- B. Que el directorio esté en /tmp para mayor rendimiento
- C. Ubicación accesible al propietario y permisos
- D. Almacenamiento duradero compatible con recuperación

## 35. Una sesión contiene un objeto no serializable y el servidor primario falla. ¿Qué riesgo existe?

- A. Que la replicación falle o que ese estado no sobreviva al failover
- B. Que WebLogic lo serialice con un mecanismo propio sin errores
- C. Que el proxy reenvíe la sesión al servidor que la creó
- D. Que el secundario lo reconstruya llamando al primario

## 36. En una cadena JAAS, ¿qué flag puede detener inmediatamente la evaluación si falla?

- A. REQUIRED
- B. OPTIONAL
- C. REQUISITE
- D. SUFFICIENT

## 37. ¿Qué diferencia existe entre Identity Keystore y Truststore?

- A. Identidad guarda usuarios del realm; trust, sus contraseñas cifradas
- B. Identidad: CA de confianza; trust: clave privada del servidor
- C. Son el mismo almacén con dos alias; solo cambia el formato
- D. Identidad: clave y certificado propios; trust: CA de confianza

## 38. Se quiere separar tráfico público y comunicaciones T3 internas. ¿Qué herramienta permite listeners diferenciados?

- A. Work Managers
- B. Network Channels
- C. Virtual Hosts
- D. Administration Port

## 39. ¿Qué riesgo permanece aunque un cache tenga backups en dos JVM del mismo host?

- A. Perder ambas copias si cae ese host
- B. Que el near cache deje de invalidarse
- C. Que los clientes storage-disabled no vean los datos
- D. Que las particiones primarias no se puedan reasignar

## 40. ¿Qué dos mecanismos deben analizarse para prevenir acumulación ilimitada?

**Seleccionar DOS respuestas.**

- A. Política de expiración y tratamiento de errores según necesidad
- B. Cuotas de mensajes/bytes
- C. Usar un File Store en lugar de un JDBC Store
- D. Desactivar la persistencia de los mensajes

## 41. Un usuario validado recibe acceso denegado a un recurso protegido. ¿Qué examinar?

- A. La contraseña del usuario en el LDAP
- B. El orden de los proveedores de autenticación
- C. Los flags JAAS del Authenticator
- D. Roles y políticas de autorización

## 42. Un servidor administrado no escucha porque otro proceso ocupa el puerto. ¿Qué evidencia es más directa?

- A. El log de Node Manager con el código de salida
- B. El access.log del servidor con peticiones rechazadas
- C. El estado del servidor en la Remote Console
- D. Error de bind en el log y el puerto en uso

## 43. En Coherence, ¿qué significa storage-disabled para un miembro cliente?

- A. Guarda solo copias de respaldo, nunca particiones primarias
- B. Usa la caché sin guardar particiones
- C. Almacena las particiones en disco en lugar de en memoria
- D. Mantiene una caché local sin unirse al cluster Coherence

## 44. ¿Qué dos afirmaciones sobre WebLogic Deploy Tooling (WDT) son ciertas?

**Seleccionar DOS respuestas.**

- A. Describe el dominio de forma declarativa en un modelo YAML
- B. Arranca y para servidores, igual que WLST online
- C. Sustituye a Node Manager en el arranque desatendido
- D. discoverDomain genera el modelo de un dominio existente

## 45. ¿Qué fichero de Node Manager contiene asociación de dominios y rutas en configuraciones habituales?

- A. boot.properties
- B. nodemanager.properties
- C. config.xml
- D. nodemanager.domains

## 46. ¿Qué combinación caracteriza WebLogic 14.1.1 respecto a las releases posteriores?

- A. Jakarta EE 11 y JDK 25 obligatorio en todos los servidores
- B. Jakarta EE 9.1 con jakarta y sin consola tradicional
- C. Java EE 8 (javax) y consola clásica
- D. Jakarta EE 8 y Remote Console como única consola disponible

## 47. El equipo configura un Multi Data Source con failover para varios data sources. ¿Qué diferencia frente a GridLink debe recordar?

- A. GridLink solo funciona con bases de datos que no son Oracle
- B. GridLink se integra con los eventos FAN de RAC
- C. Multi Data Source reparte por la carga real de cada instancia RAC
- D. Multi Data Source recibe FAN de RAC sin configurar nada

## 48. Una clase de trabajo debe recibir una proporción relativa de hilos en contención. ¿Qué mecanismo corresponde?

- A. Capacity Constraint
- B. Fair Share Request Class del Work Manager
- C. Response Time Request Class
- D. Max Threads Constraint

## 49. ¿Qué fase precede a la decisión final de two-phase commit?

- A. Rollback
- B. Commit
- C. Prepare
- D. Recovery

## 50. ¿Qué ocurre al cerrar correctamente una conexión lógica obtenida del pool?

- A. Se destruye y el pool abre otra nueva
- B. Queda reservada para el mismo hilo hasta que termine
- C. Vuelve al pool
- D. Se cierra la conexión física con la base de datos

## 51. ¿Qué secuencia de WLST online permite realizar cambios de configuración?

- A. edit, startEdit, cambio, save, activate
- B. startEdit, cambio, activate, edit
- C. readDomain, cambio, updateDomain, closeDomain
- D. edit, cambio, activate, save

## 52. En WebLogic 15.1.1, ¿con qué se administra el dominio de forma gráfica?

- A. Con la Remote Console, que trabaja sobre la API REST de administración
- B. Con la consola clásica en /console, desplegada por defecto
- C. Con Fusion Middleware Control, incluido en todo dominio básico
- D. Con la consola clásica tras activar un modo de compatibilidad

## 53. Se observan stuck threads. ¿Qué dos tareas permiten investigar su causa?

**Seleccionar DOS respuestas.**

- A. Reiniciar el servidor y revisar el heap
- B. Obtener varios thread dumps
- C. Correlacionar stacks con JDBC, I/O y tiempos
- D. Subir el Stuck Thread Max Time

## 54. ¿Qué recurso representa endpoint estable para localizar pods cambiantes?

- A. Service
- B. Java Truststore
- C. Pod IP de un miembro concreto
- D. Config.xml únicamente

## 55. Un WAR desplegado en cluster falla solo en MS2. ¿Qué comprobar?

- A. El estado global del despliegue en el dominio
- B. El deployment plan aplicado al resto de servidores
- C. Estado en ese target y su log
- D. La configuración del balanceador delante del cluster

## 56. Un JMS Module targeteado al cluster tiene un recurso de destino mal asignado. ¿Qué comprobar?

- A. El nombre JNDI de la cola
- B. La Connection Factory del módulo
- C. El persistent store del JMS Server
- D. Subdeployment y JMS Server destino

## 57. ¿Qué tipo de MBean se utiliza para atributos persistentes del dominio?

- A. Runtime MBean
- B. Domain Runtime MBean
- C. Lifecycle MBean
- D. Configuration MBean

## 58. ¿Qué herramienta permite capturar un conjunto puntual de diagnósticos de subsistemas?

- A. Diagnostic Image
- B. Archive
- C. Harvester
- D. Instrumentation

## 59. Se altera JAVA_HOME para Node Manager pero el servidor arranca con el anterior. ¿Qué revisar?

- A. El JAVA_HOME del Administration Server
- B. Server Start y las propiedades de Node Manager
- C. El PATH del usuario que lanzó la Remote Console
- D. La versión del JDK de la Machine en config.xml

## 60. ¿Qué dos funciones corresponden a Node Manager?

**Seleccionar DOS respuestas.**

- A. Arrancar instancias gestionadas
- B. Replicar la configuración del dominio entre hosts
- C. Desplegar aplicaciones en los servidores
- D. Supervisar procesos de servidor según configuración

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
