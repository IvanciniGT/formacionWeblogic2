# Solucionario razonado — Simulacros de certificación WebLogic 1Z0-136

No consultar antes de terminar cada simulacro.

Criterio: un punto por respuesta completamente correcta, sin penalización ni puntuación parcial. 39/60 equivale al 65 %; objetivo aconsejado de preparación: 48–51/60 o más.


## Simulacro A

| N.º | Respuesta | Área | Explicación |
|---:|:---:|---|---|
| 1 | D | JMS | Una UDD administra miembros uniformes, no cambia semántica de cola. |
| 2 | A, D | Clústeres | El identificador lleva detrás, separados por «!», el servidor primario y el secundario. |
| 3 | A | JMX/WLDF | Domain Runtime facilita acceso de ejecución del dominio. |
| 4 | A | Versiones | 15.1.1 implementa Jakarta EE 9.1; javax.sql pertenece a Java SE y no se renombra. |
| 5 | A, B | Clústeres | La migración preserva datos y evita acceso incompatible concurrente. |
| 6 | B, D | JMS | La factory crea conexiones y el destino identifica origen/destino lógico. |
| 7 | C | Clústeres | Se traslada el servicio, no toda la instancia. |
| 8 | C | JMS | El módulo agrupa definiciones de recursos. |
| 9 | A | JMX/WLDF | Harvester recoge métricas. |
| 10 | B | JDBC | DOMAIN_HOME/lib se añade al classpath al arrancar; sin reinicio el driver no existe. |
| 11 | A | Dominios | La plantilla encapsula configuración inicial reutilizable. |
| 12 | A | Operación | Verificar primero el canal de control y autenticación de Node Manager. |
| 13 | C | JMS | El bridge integra sistemas de mensajería. |
| 14 | D | Despliegue | Limita trabajo concurrente según configuración. |
| 15 | D | Despliegue | nostage mantiene acceso al origen. |
| 16 | B | Operación | WebLogic puede cifrar las credenciales de arranque tras su uso, pero deben protegerse. |
| 17 | C | Clústeres | Stickiness es distinto de replicación. |
| 18 | B | Docker/K8s | WIT crea o actualiza imágenes. |
| 19 | C | Dominios | Los binarios se parchean con OPatch sin tocar los dominios, y una instalación sirve a varios. |
| 20 | B | JDBC | El registro transaccional permite resolver transacciones pendientes. |
| 21 | A | Operación | Activar persiste cambios; los no dinámicos requieren reinicio. |
| 22 | D | Clústeres | La arquitectura multinivel separa cargas, pero añade comunicación. |
| 23 | C | Despliegue | Un plan personaliza descriptores soportados. |
| 24 | C | JMS | Planificar drenaje y recuperación antes de retirar miembros. |
| 25 | D | Docker/K8s | El operador controla lifecycle según estado deseado. |
| 26 | B | Despliegue | Deployment Order fija el orden relativo de arranque: menor valor, antes. |
| 27 | A, D | JDBC | Uso y espera indican si hay saturación. |
| 28 | B | Dominios | Agrupa servicios migrables y candidatos de recuperación. |
| 29 | A, C | Seguridad | La identidad TLS depende de la clave y su certificado. |
| 30 | B, C | JMX/WLDF | Offline opera sobre configuración, no ejecución remota. |
| 31 | C, D | Dominios | Ownership distribuido y backups reducen dependencia de un miembro. |
| 32 | B | Arquitectura | No crea el host; facilita la asociación y control de instancias. |
| 33 | B | Realms y red | Son mecanismos de red y enrutamiento diferentes. |
| 34 | D | Dominios | Un dynamic cluster genera instancias desde plantilla. |
| 35 | C, D | Dominios | El empaquetado managed y unpack crean la configuración necesaria; se requiere instalación compatible y configuración posterior. |
| 36 | A | JMS | Límites y destino de error evitan bucles. |
| 37 | C, D | Operación | Los logs y stacks permiten identificar fases y bloqueos. |
| 38 | D | Despliegue | Permite reutilización y control de versiones. |
| 39 | C | Seguridad | Custom Roles: roles desde el realm, políticas desde los descriptores. Custom Roles and Policies ignora ambos descriptores. |
| 40 | A | Seguridad | Los roles son relevantes para decisiones de acceso. |
| 41 | A | Docker/K8s | El almacenamiento efímero desaparece con el pod. |
| 42 | B | Realms y red | Auditoría registra eventos, no concede permisos. |
| 43 | B | JDBC | Cada instancia tiene su pool: 4 por 40. |
| 44 | A | Arquitectura | El Administration Server centraliza configuración y gestión, pero las JVM gestionadas pueden seguir prestando servicio. |
| 45 | A | Clústeres | El plugin dirige tráfico a endpoints de aplicaciones. |
| 46 | A, D | JMS | Comparar consumidores efectivos y profundidad del destino. |
| 47 | D | JDBC | GridLink integra información de disponibilidad de servicios RAC. |
| 48 | C | Despliegue | Versionado permite transición, sujeto a requisitos. |
| 49 | D | JDBC | JTA coordina transacciones globales mediante XA. |
| 50 | A | JDBC | La caché de sentencias solo actúa si la aplicación usa PreparedStatement. |
| 51 | D | Seguridad | Un requerido no satisfecho no se salva por éxito suficiente posterior. |
| 52 | D | Dominios | El response file automatiza las decisiones del instalador. |
| 53 | D | JMS | Son propiedades relacionadas pero independientes. |
| 54 | B | JMS | El subdeployment permite destinar recursos a JMS Server apropiado. |
| 55 | B | Dominios | MSI permite arranque con configuración local cuando se cumplen requisitos. |
| 56 | C | JMX/WLDF | Reglas y acciones automatizan diagnóstico. |
| 57 | A, B | Docker/K8s | Readiness condiciona endpoints utilizables y el Service proporciona estabilidad. |
| 58 | A | Dominios | Rolling upgrade solo es viable bajo rutas y condiciones soportadas. |
| 59 | C | Realms y red | La terminación y recifrado crea dos tramos. |
| 60 | C | Despliegue | stage permite distribución por el servidor. |

## Simulacro B

| N.º | Respuesta | Área | Explicación |
|---:|:---:|---|---|
| 1 | B | JVM | Metaspace sustituyó a PermGen en Java 8 y está fuera del heap. |
| 2 | D | Arquitectura | Dos JVM no protegen ante un fallo común de host. |
| 3 | A | JVM | Si lo que queda tras cada GC crece con carga constante, algo retiene objetos que deberían liberarse. |
| 4 | B, D | Seguridad | Son causas de validación distintas. |
| 5 | B, C | Docker/K8s | Las probes controlan disponibilidad y salud del contenedor. |
| 6 | A | Despliegue | Un plan no recompila ni migra APIs empresariales. |
| 7 | A | JMS | SAF permite almacenar y reenviar. |
| 8 | C | Dominios | La plantilla no contiene automáticamente todos los binarios del producto. |
| 9 | C | Docker/K8s | Persistencia debe diseñarse explícitamente. |
| 10 | A | Clústeres | Whole-server recupera la instancia completa. |
| 11 | D | Clústeres | El coordinador depende de acceso fiable a DB. |
| 12 | B | Dominios | WLST offline permite creación de configuración sin servidor activo. |
| 13 | C, D | Clústeres | Proxy necesita endpoints y política de tráfico. |
| 14 | D | JMS | MDB es componente de consumo gestionado. |
| 15 | B, D | JDBC | La recuperación requiere persistencia y acceso fiables. |
| 16 | D | JDBC | Más conexiones pueden empeorar saturación. |
| 17 | D | Clústeres | WebLogic no balancea: lo hace un componente delante (OHS/Apache con plugin, nginx, un Service de Kubernetes). |
| 18 | B | Realms y red | TLS mutuo exige validación de identidad de ambos extremos. |
| 19 | C | Dominios | Mixed combina configurados y dinámicos. |
| 20 | D | JMS | Fallos entre operación y confirmación pueden provocar reentrega. |
| 21 | A | JMS | El targeting al cluster permite incorporar miembros apropiados. |
| 22 | C | Despliegue | external_stage requiere colocar el artefacto en ubicaciones esperadas. |
| 23 | C | JMS | Son modelos de consumo diferentes. |
| 24 | C | Clústeres | Consensus exige infraestructura de coordinación y Node Manager. |
| 25 | B | Despliegue | Si la primera distribución falló, corregir el target no repite la copia a stage/; lo limpio es eliminar y redesplegar. |
| 26 | B | Dominios | MSI no reemplaza aprovisionamiento inicial. |
| 27 | C, D | Dominios | OPatch opera sobre instalación y necesita comprobar condiciones. |
| 28 | B | Despliegue | Undeploy retira el registro y recursos de despliegue. |
| 29 | C | Operación | La parada forzada puede interrumpir peticiones y transacciones. |
| 30 | B | Despliegue | El versionado de librerías y classloaders importa. |
| 31 | B | JMS | Foreign Server define referencias a recursos externos. |
| 32 | A | Operación | El proceso vivo puede tener recursos o servicios degradados. |
| 33 | A | Docker/K8s | Son herramientas con funciones diferentes. |
| 34 | C, D | JMS | File Store necesita ubicación y recuperación apropiadas. |
| 35 | A | Clústeres | El estado replicado debe cumplir requisitos de serialización. |
| 36 | C | Seguridad | REQUISITE corta ante fallo; REQUIRED continúa aunque el éxito global quede afectado. |
| 37 | D | Realms y red | Los roles criptográficos son distintos. |
| 38 | B | Realms y red | Canales definen protocolos, direcciones y puertos. |
| 39 | A | Dominios | Backups deben distribuirse según dominio de fallo. |
| 40 | A, B | JMS | Cuotas y políticas contribuyen al control del almacenamiento. |
| 41 | D | Seguridad | Autenticación correcta no concede todos los permisos. |
| 42 | D | Operación | Un conflicto de socket se diagnostica en logs y sistema. |
| 43 | B | Dominios | Los clientes pueden consultar datos sin almacenar particiones primarias. |
| 44 | A, D | Dominios | WDT es declarativo y configura; operar (arrancar, parar) sigue siendo cosa de WLST. |
| 45 | D | Dominios | Registra dominios reconocidos por Node Manager. |
| 46 | C | Versiones | 14.1.1 mantiene Java EE 8 y la consola antigua; la eliminación se produjo en 14.1.2. |
| 47 | B | JDBC | Son diseños JDBC diferentes. |
| 48 | B | Despliegue | Fair share define reparto relativo, no latencia garantizada. |
| 49 | C | JDBC | Prepare confirma disponibilidad de participantes para commit. |
| 50 | C | JDBC | El wrapper de conexión permite reutilización física. |
| 51 | A | JMX/WLDF | La edición online requiere bloqueo y activación. |
| 52 | A | Versiones | La consola clásica desapareció en 14.1.2; en 15.1.1 se usa la Remote Console, fachada de la API REST. |
| 53 | B, C | JMX/WLDF | Stuck significa exceso de duración, no diagnóstico de causa. |
| 54 | A | Docker/K8s | Service desacopla clientes de IPs efímeras. |
| 55 | C | Despliegue | El éxito debe comprobarse por target. |
| 56 | D | JMS | Targeting correcto determina dónde se aloja la queue. |
| 57 | D | JMX/WLDF | Configuración describe estado deseado persistido. |
| 58 | A | JMX/WLDF | La imagen diagnóstica permite analizar un estado puntual. |
| 59 | B | Operación | La JVM efectiva depende del mecanismo de arranque. |
| 60 | A, D | Arquitectura | Node Manager es control de lifecycle, no lógica de aplicación. |
