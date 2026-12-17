# WebLogic Remote Console — Guía del árbol de edición: **Entorno**

> Guía de recorrido de la nueva consola. Explica, pantalla a pantalla y pestaña a pestaña, qué hace cada opción del bloque **Entorno** del *Árbol de edición* de WebLogic Remote Console 2.4.x.

**Índice**

1. Antes de empezar: cómo se usa la consola (ciclo de cambios, elementos comunes, glosario)
2. Dominio — General · Seguridad (7 subpestañas) · Simultaneidad · Aplicación Web · Registro · Servicios de Gestión · Puntuación de estado
3. Servidores — General · Protocolos · Cluster · Seguridad · Migración · Servicios web · Estado · Registro · Depurar · Servicios · Avanzado · Con referencia de · subnodos (Canales, Almacenes lógicos, Disparador de fallo, Destino migrable de JTA, Puntuación de estado, Colas de ejecución, RMI Forwardings)
4. Clusters — General · Estado · HTTP · JTA · Migración · Sobrecarga · Replicación · Programador · Dinámico · Servidores · Mensajes · Coherence
5. Plantillas de Servidor
6. Máquinas — General · Gestor de Nodos
7. Destinos Migrables — General · Migración
8. Hosts Virtuales
9. Filtros de Log
10. Servicios Singleton
11. Clases de inicio y de cierre
12. Clusters de Coherence
13. RMI Forwardings
- Anexo: chuleta «¿dónde se configura…?»

> Leyenda: los nombres de campos y pestañas aparecen **tal como los muestra la consola en español** (incluidas sus traducciones raras, como «thread de parada» = *stuck thread*, hilo atascado). Los valores mostrados como ejemplo corresponden al dominio de clase `demo`.

---

## 0. Antes de empezar: cómo se usa esta consola

### 0.1 Qué es el «Árbol de edición»

WebLogic Remote Console tiene varios «árboles» (vistas). El **Árbol de edición** (*Editar Árbol*) es donde se **cambia la configuración** del dominio: lo que se toca aquí acaba guardado en el fichero `config.xml` del servidor de administración y se reparte al resto de servidores.

El árbol de la izquierda se divide en bloques:

| Bloque | Qué contiene |
|---|---|
| **Entorno** | La «infraestructura»: el dominio, los servidores, clusters, máquinas, hosts virtuales… *(es lo que cubre esta guía)* |
| Programación | Gestores de trabajo: cómo reparte WebLogic los hilos (threads) entre aplicaciones |
| Despliegues | Aplicaciones y librerías instaladas |
| Servicios | Orígenes de datos (BBDD), JMS (mensajería), JTA (transacciones), correo, almacenes… |
| Seguridad | Dominios de seguridad (*realms*), usuarios, certificados… |
| Interoperabilidad | Integración con Tuxedo (WTC, Jolt) |
| Diagnóstico | WLDF (monitorización y alertas) y SNMP |

### 0.2 El ciclo de cambios: editar → guardar → activar

1. **Editar** un campo en un formulario.
2. Pulsar **Guardar**: el cambio queda en el **carrito de compra** (icono de carrito arriba a la derecha), *pendiente*. Todavía no está aplicado.
3. Desde el carrito, **Confirmar cambios** (*Commit*) para aplicarlos de verdad, o **Descartar cambios** para deshacerlos.

> 💡 Algunos campos llevan un icono naranja de **«reinicio necesario»**: el cambio se guarda, pero no tiene efecto hasta reiniciar el servidor (o servidores) afectados.

### 0.3 Elementos comunes de cada pantalla

- **Pestañas** (y a veces **subpestañas**): agrupan los campos por tema.
- **Mostrar campos avanzados**: casilla que muestra opciones extra que normalmente no hace falta tocar. Esta guía las incluye todas.
- **Icono `?` junto a cada campo**: muestra la ayuda corta del campo.
- **Conmutar página de ayuda** (icono de ayuda de la barra superior): cambia el formulario por una tabla con la explicación de todos los campos de la pestaña. Muy útil en clase.
- **Crear / Eliminar**: en las pantallas que son listas (Servidores, Clusters, Máquinas…) aparece una tabla y estos botones para añadir o borrar elementos.
- **Guardar**: guarda los cambios del formulario en el carrito.

### 0.4 Glosario mínimo (sin Java)

| Término | Explicación sencilla |
|---|---|
| **Dominio** | El conjunto completo que se administra junto: un servidor de administración + servidores gestionados + su configuración. |
| **Servidor de administración (AdminServer)** | El «jefe» del dominio. Guarda la configuración y desde él se gestionan los demás. No debería ejecutar aplicaciones de negocio en producción. |
| **Servidor gestionado (Managed Server)** | Los servidores que ejecutan las aplicaciones. Reciben la configuración del AdminServer. |
| **Cluster** | Grupo de servidores gestionados que trabajan como uno solo para repartir carga y tolerar caídas. |
| **Máquina** | Representación del ordenador físico/virtual donde corren servidores. Se usa para el Node Manager y para repartir réplicas de sesión. |
| **Node Manager** | Pequeño programa en cada máquina que arranca, para y reinicia servidores a petición del AdminServer. |
| **Puerto de escucha** | Número de puerto por el que el servidor recibe peticiones (por defecto 7001). |
| **SSL / TLS** | Cifrado de las comunicaciones (lo que pone el candado en HTTPS). |
| **Almacén de claves (keystore)** | Fichero donde se guardan certificados y claves privadas. |
| **Canal de red** | Una «puerta de entrada» adicional al servidor: IP + puerto + protocolo propios. |
| **Protocolos t3 / t3s / IIOP / HTTP(S)** | Formas en que los clientes hablan con WebLogic. *t3* es el protocolo propio de WebLogic; *t3s* es su versión cifrada. |
| **MBean** | Cada «objeto de configuración» de WebLogic. Cada campo de la consola corresponde a un atributo de un MBean. No hace falta saber más. |
| **JNDI** | El «listín telefónico» interno de WebLogic donde las aplicaciones buscan recursos (BBDD, colas…) por nombre. |
| **Thread / hilo** | Cada «trabajador» que atiende una petición. |
| **Log** | Fichero de registro de mensajes del servidor. |
| **Timeout** | Tiempo máximo de espera antes de dar algo por fallido. |
| **Heap / JVM** | La máquina virtual Java donde corre el servidor y la memoria que usa. |

---
# 1. Entorno › Dominio

**Qué es:** la configuración que afecta a **todo el dominio** (todos los servidores). Muchos valores de aquí son «valores por defecto» que luego cada servidor puede sobrescribir en su propia pantalla.

**Pestañas:** General · Seguridad (con 7 subpestañas) · Simultaneidad · Aplicación Web · Registro · Servicios de Gestión · Puntuación de estado.

---

## 1.1 Pestaña **General**

Datos básicos e identidad del dominio y algunos interruptores globales.

| Campo | Qué es y para qué sirve |
|---|---|
| **Nombre** | Nombre del dominio (p. ej. `demo`). Se fija al crear el dominio; no se cambia desde aquí en la práctica. |
| **Activar Puerto de Administración** | Activa un **puerto exclusivo para tareas de administración**, separado del de las aplicaciones. Ese puerto siempre va cifrado (SSL), así que **todos los servidores deben tener SSL configurado** antes de activarlo. Con él activo, los administradores *solo* pueden entrar por ese puerto. Muy recomendado en producción para separar tráfico de gestión y de usuarios. Requiere reinicio. |
| **Modo de Producción** | Elige entre **modo desarrollo** (cómodo: despliegue automático, seguridad relajada) y **modo producción** (seguro: sin autodespliegue, más comprobaciones). Se aplica a todos los servidores del dominio. |
| **Modo de Producción Segura** | Un paso más allá del modo producción: aplica **valores por defecto seguros** (p. ej. desactiva puertos no cifrados, restringe accesos) y avisa en el log de todo lo que no sea seguro. Exige tener activado el Modo de Producción. |
| **Puerto de Administración** | Número del puerto de administración del dominio (por defecto 9002). Solo se usa si el puerto de administración está activado. |
| **SSL Activado** | Valor por defecto para todo el dominio de si los servidores escuchan por un **puerto cifrado (HTTPS/t3s)**. Cada servidor puede cambiarlo. |
| **Puerto de Recepción Activado** | Valor por defecto de si los servidores escuchan por el **puerto normal sin cifrar** (7001). En modo producción segura suele desactivarse. |
| **Activar Optimizaciones de Exalogic** | Ajustes internos solo para hardware **Oracle Exalogic**. En cualquier otro entorno: dejar desactivado. |
| **Activar Restricciones de Cluster** | Si está activo, un despliegue a un cluster **solo se da por bueno si todos los servidores del cluster están arrancados**. Si está desactivado (por defecto), se despliega en los que estén vivos y los demás lo recogen al arrancar. |
| **Activar despliegue a petición de aplicaciones internas** | Las aplicaciones internas de WebLogic (página de pruebas, UDDI…) no se cargan al arrancar sino **la primera vez que alguien las usa**. Acelera el arranque. |
| **Nombre del Servidor de Administración** | Cuál de los servidores es el AdminServer. |
| **Remote Console Helper activado** | WebLogic despliega automáticamente un pequeño componente de ayuda que necesita Remote Console para ciertas funciones (p. ej. subir ficheros). Dejar activado. |
| **Ruta de contexto de Remote Console Helper** | La parte de la URL donde vive ese componente (p. ej. `/rconsoleHelper`). |
| **Nombre de cookie de Remote Console Helper** | Nombre de la cookie de sesión que usa. |
| **Timeout de sesión de Remote Console Helper** | Segundos de inactividad tras los que caduca la sesión del helper. |
| **Cookie protegida de Remote Console Helper activada** | Restringe la cookie para que solo la use el helper y no otras aplicaciones (más seguro). |
| **Timeout de token de Remote Console Helper** | Minutos de validez del token de usuario del helper. |
| **Activar Página de Prueba de Servicio Web** | Despliega una página para **probar servicios web** desde el navegador. Útil en desarrollo; **desactivar en producción**. |
| **Protocolo de Administración** | Protocolo por defecto para el puerto/canales de administración: `t3s`, `https` o `iiops`. |
| **Tipo de Auditoría de Configuración** | Qué hacer con cada cambio de configuración: no registrarlo (`NONE`), escribirlo en el log (`LOG`), enviarlo al sistema de auditoría de seguridad (`AUDIT`) o ambas cosas (`LOG_AND_AUDIT`). Útil para saber **quién cambió qué**. |
| **Archivo de Configuración Activado** | Si se hace **copia de seguridad de la configuración** (`config.xml`) al arrancar el servidor. |
| **Recuento de Archivo de Configuración** | Cuántas versiones antiguas de `config.xml` se guardan cada vez que se modifica la configuración. Permite volver atrás. |
| **Compatibilidad con Servidor MBean Activada** | Mantiene una interfaz de administración **antigua (anterior a WebLogic 9)** para scripts muy viejos. Normalmente desactivado. |
| **Compatibilidad de Formato de Log de Servidor Activada** | Escribe los mensajes de log en el **formato antiguo**, sin los campos extra modernos. Útil si una herramienta de análisis de logs espera el formato antiguo. |
| **Servidor MBean de Plataforma Activado** / **Servidor MBean de Plataforma Utilizado** | Hacen que WebLogic exponga su información de gestión junto con la de la propia JVM (memoria, CPU…) en un único punto. Facilita monitorizar con herramientas como JConsole o agentes de APM. Dejar los valores por defecto. |
| **Modo de Compatibilidad de Contexto de Diagnóstico** | Envía la información de trazabilidad de peticiones también en el formato anterior a 12.2.1. Solo necesario si hay servidores antiguos con los que se comunica. |
| **Activar carga de clase compatible con EE para adaptadores embebidos** | Cambia cómo se cargan los conectores (adaptadores JCA) incluidos dentro de una aplicación. Solo lo tocaría el equipo de desarrollo si se lo piden. |
| **Activar Detección Implícita de Bean** | Compatibilidad con aplicaciones antiguas que usan CDI 1.0. Cosa del equipo de desarrollo. |
| **Nombre de sitio** | Nombre del «sitio» (centro de datos) al que pertenece el dominio, en arquitecturas multisitio. |
| **Segundos de Timeout de Llamada** | Cuánto espera WebLogic en sus comunicaciones internas de gestión entre servidores antes de rendirse. `0` = espera indefinida (no recomendable). |

---

## 1.2 Pestaña **Seguridad**

Ajustes de seguridad globales. Tiene 7 subpestañas.

### 1.2.1 Seguridad › **General**

| Campo | Qué es y para qué sirve |
|---|---|
| **Server Keystores** | Valor por defecto de qué **almacenes de certificados** usan los servidores (p. ej. los de demostración, o certificados propios). Cada servidor puede cambiarlo en su pestaña de Seguridad. |
| **Dominio por Defecto** | Cuál de los **dominios de seguridad (*realms*)** está activo. El *realm* es el conjunto de usuarios, grupos, roles y reglas de acceso. Normalmente `myrealm`. |
| **Dominio de Identidad Administrativa** | Nombre del «dominio de identidad» de los administradores (función avanzada de separación de identidades). |
| **Seguridad entre Dominios Activada** | Permite **confiar en otro dominio WebLogic** de forma controlada (con usuarios y credenciales específicos para la relación entre dominios). |
| **Se necesitan proveedores conscientes del dominio de identidad** | Exige que todos los proveedores de seguridad soporten la función de dominios de identidad. Avanzado. |
| **Nombres de Dominio Excluidos** | Dominios remotos que **no** pasan por la comprobación entre dominios. |
| **Acceso RMI anónimo remoto mediante IIOP** / **…mediante T3** | Si se permite que **clientes remotos sin usuario ni contraseña** se conecten por IIOP o T3. Por seguridad conviene **desactivarlo**: si se desactiva, los clientes que no se autentiquen fallarán. |
| **Credencial de Seguridad** | «Contraseña compartida» del dominio. Para que dos dominios confíen entre sí (*trust*), esta cadena debe ser **igual en ambos**. |
| **Usuario de Gestor de Nodos** / **Contraseña de Gestor de Nodos** | Usuario y contraseña con los que el AdminServer habla con los **Node Manager** para arrancar/parar servidores. Deben coincidir con lo configurado en el Node Manager. |
| **Archivos de Aplicaciones Web No Sensibles a Mayúsculas/Minúsculas** | Si las URL distinguen entre mayúsculas y minúsculas al aplicar reglas de seguridad. Importante en Windows: si no se ajusta, se podría saltar una restricción cambiando mayúsculas. |
| **Aplicar Patrón de URL Estricto** | Compatibilidad con la versión 8.1 en cómo se interpretan las rutas de URL protegidas. |
| **Requerir TLS bidireccional para los clientes de administración** | Los administradores deben presentar **su propio certificado** (no solo contraseña) para conectarse. Máxima seguridad. |
| **Bajar de Nivel Principales que no son de Confianza** | Si llega una identidad de otro dominio que no se puede verificar, se trata como **anónima** en vez de rechazarla. |
| **Usar coincidencia de nombre de principal no sensible a mayúsculas/minúsculas** | Si `Juan` y `juan` se consideran el mismo usuario al comparar identidades. |
| **Usar DN y GUID de LDAP en coincidencia de principal** | Al comparar identidades, usa también los identificadores únicos del LDAP. Evita confundir dos usuarios con el mismo nombre en distintos LDAP. |
| **Filtros de Conexión de Compatibilidad Activados** | Mantiene el comportamiento antiguo de los filtros de conexión. |
| **Acceso a credencial de texto sin cifrar activado** | Si se permite **leer contraseñas en claro** a través de las herramientas de gestión. **Desactivar** por seguridad. |
| **Usar KSS para Demostración** | Obtiene los certificados de demostración del servicio de almacén de claves de Oracle (KSS) en vez de ficheros. Solo entornos con Fusion Middleware. |
| **Aplicar credenciales de autenticación básica válidas** | Si llega una petición con usuario/contraseña **incorrectos** a una página pública, ¿se rechaza (activo) o se deja pasar como anónimo? |
| **Caché de seguridad entre dominios activada** / **TTL de caché…** | Guarda en memoria durante X segundos las identidades de otros dominios para no recalcularlas en cada petición (mejora rendimiento). |
| **JASPIC activado** | Activa un estándar que permite enchufar **módulos de autenticación externos** (p. ej. SSO). |

### 1.2.2 Seguridad › **Advertencias**

Controla qué **avisos de seguridad** escribe WebLogic en el log y muestra en el informe «Advertencias de seguridad» (barra superior de la consola). Todas son casillas sí/no: si están activas y se detecta el problema, aparece el aviso.

| Campo | Avisa cuando… |
|---|---|
| **Advertencia sobre parches** | Faltan **parches de seguridad trimestrales (CPU)** de WebLogic o Coherence. |
| **Advertencias sobre solicitudes anónimas** | Está permitido el acceso remoto **anónimo** (ver Seguridad › General). |
| **Comprobar certificados de identidad** | Los certificados del propio servidor están **a punto de caducar o caducados**. |
| **Comprobar certificados de confianza** | Los certificados de las autoridades en las que se confía caducan. |
| **Comprobar días hasta la caducidad de los certificados** | Con cuántos días de antelación avisar de la caducidad. |
| **Comprobar días de los intervalos de los certificados** | Cada cuántos días se revisa la caducidad. |
| **Advertencia sobre SSL no segura** | La configuración SSL es débil (protocolos o cifrados antiguos…). |
| **Advertencia sobre sistema de archivos no seguro** | Los permisos de ficheros/directorios del dominio son demasiado abiertos. |
| **Advertencia sobre aplicaciones no seguras** | Las aplicaciones desplegadas tienen configuraciones inseguras. |
| **Advertencias sobre orígenes de datos no seguros** | Las conexiones a base de datos están mal protegidas. |
| **Advertencia sobre puertos** | Hay puertos sin cifrar abiertos u otras configuraciones de red inseguras. |
| **Advertencia sobre bloqueo de usuario** | El **bloqueo de usuarios tras X intentos fallidos** está mal configurado o desactivado. |
| **Advertencia sobre contraseñas de usuario** | Hay usuarios o contraseñas débiles (p. ej. `weblogic/welcome1`). |
| **Advertencia sobre auditoría** | La **auditoría de seguridad** no está activada. |
| **Advertencias sobre ejemplos** | Están instalados los **ejemplos** de WebLogic (no deberían estar en producción). |
| **Advertencia sobre el gestor de seguridad de Java** | No está activado el *Java Security Manager* (capa de seguridad extra de la JVM). |

### 1.2.3 Seguridad › **Filtro**

Un **filtro de conexión** es como un cortafuegos dentro de WebLogic: decide qué IPs pueden conectarse, a qué puerto y con qué protocolo.

| Campo | Qué es y para qué sirve |
|---|---|
| **Registrador de Conexiones Activado** | Escribe en el log **cada conexión aceptada**. Útil para auditar quién se conecta. Genera mucho log. |
| **Filtro de Conexión** | El componente que hace de filtro. El estándar de WebLogic es `weblogic.security.net.ConnectionFilterImpl`. Vacío = sin filtro. |
| **Reglas de Filtro de Conexión** | Las reglas, una por línea: `destino puerto protocolo allow/deny origen`. Ejemplo: `* * 7002 https allow 10.0.0.0/8` y después `* * * * deny` para bloquear lo demás. |
| **Opción para ignorar errores de reglas de filtro de conexión activada** | Si hay una regla mal escrita, el servidor arranca igualmente (ignorándola) en lugar de fallar. |

### 1.2.4 Seguridad › **LDAP embebido**

WebLogic trae un **pequeño servidor LDAP interno** donde guarda por defecto usuarios, grupos, roles y políticas. Vive en el AdminServer y se replica a los servidores gestionados.

| Campo | Qué es y para qué sirve |
|---|---|
| **Credencial** | Contraseña de ese LDAP interno. Si no se pone, WebLogic genera una. Se necesita si se quiere conectar con un navegador LDAP externo (usuario `cn=Admin`). |
| **Hora de Copia de Seguridad** / **Minuto de Copia de Seguridad** | A qué hora del día se hace la copia de seguridad automática del LDAP. |
| **Copias de Seguridad** | Cuántas copias (ficheros .zip en `ldap/backup`) se conservan. |
| **Caché Activada** / **Tamaño de caché** / **TTL de Caché** | Caché en memoria que usan los servidores gestionados al leer/escribir en el LDAP del AdminServer: si está activa, su tamaño (KB) y cuánto dura cada dato (segundos). |
| **Refrescar Réplica al Iniciar** | Al arrancar un servidor gestionado, descarga **toda** la copia del LDAP en vez de solo los cambios. Útil si hubo muchos cambios mientras estaba parado. |
| **Maestro Primero** | Los servidores gestionados consultan siempre el LDAP **maestro** (del AdminServer) en lugar de su copia local. Más actualizado pero depende de que el AdminServer esté arriba. |
| **Timeout** | Segundos máximos de espera de una respuesta del LDAP. `0` = sin límite. |
| **Enlace Anónimo Permitido** | Si se permite consultar el LDAP **sin usuario/contraseña**. Desactivado por seguridad. |

### 1.2.5 Seguridad › **Comprobación de Revocación de Certificados SSL**

Un certificado puede ser **revocado** (anulado) antes de caducar, por ejemplo si se filtró su clave. Esta subpestaña controla si WebLogic lo comprueba.

| Campo | Qué es y para qué sirve |
|---|---|
| **Activar Comprobación de Revocación de Certificados** | Activa la comprobación de si los certificados que recibe están revocados. |
| **Comprobaciones de Revocación** | Método y orden: **OCSP** (preguntar en línea a la autoridad), **CRL** (consultar la lista de revocados) o combinaciones `OCSP_THEN_CRL` / `CRL_THEN_OCSP`. |
| **Fallo con Estado de Revocación Desconocido** | Si no se puede averiguar si está revocado (p. ej. la autoridad no responde): ¿se rechaza la conexión (activo) o se acepta? |

### 1.2.6 Seguridad › **Permitir lista**

Protección contra un tipo de ataque muy común en Java (**deserialización**): solo se permite recibir por red los tipos de datos que están en una **lista blanca**.

| Campo | Qué es y para qué sirve |
|---|---|
| **Acción de Violación** | Cómo se usan las listas: `ignore` (solo lista negra, comportamiento clásico), `record` (registra qué se recibe para generar la lista blanca), `log` (avisa de lo que no está en la lista pero lo deja pasar), `deny` (bloquea lo que no está en la lista blanca, lo más seguro). |
| **Intervalo de sondeo de perfil de serie** | Cada cuántos segundos se relee el fichero de la lista blanca por si ha cambiado. |
| **Registro activado** | Modo «grabación»: se permite todo y se anota lo que llega, para construir la lista. |
| **Síntesis de lista de permitidos activada** | Genera automáticamente el fichero de lista blanca a partir de lo grabado. |
| **Bloquear siempre clases de Coherence** | Si no se usa Coherence en el dominio, bloquea siempre sus tipos de datos (reduce la superficie de ataque). |
| **Lista de permitidos de host de referencia de salida** | Lista de servidores a los que WebLogic puede ir a buscar recursos a partir de una URL que le llega. Evita ataques tipo **SSRF** (que obliguen al servidor a conectarse a sitios internos). |

### 1.2.7 Seguridad › **Gestión de Certificados**

Servicio moderno (14.1.2+) en el que **WebLogic genera y renueva automáticamente** los certificados de los servidores, actuando como su propia autoridad de certificación del dominio.

| Campo | Qué es y para qué sirve |
|---|---|
| **Activado** | Enciende el servicio de gestión de certificados. |
| **Emisor de certificados aprovisionados activado** | Activa la emisión de certificados por parte del dominio. |
| **Intervalo de comprobación de certificado** | Cada cuántos días se revisa si algún certificado está por caducar. |
| **Ventana de refrescamiento de certificado** | Si a un certificado le quedan menos de estos días, se **renueva automáticamente**. |
| **Protección de Java estándar activada** | Además de los certificados del dominio, confía en las **autoridades públicas** que trae Java (las mismas que un navegador). |
| **Single Purpose Certificates Enabled** | Genera certificados separados para cada uso (servidor, cliente, firma, cifrado) en vez de uno para todo. |
| **Incluir certificado raíz en la cadena** | Incluye el certificado raíz del dominio en la cadena enviada a los clientes. |
| **Nombre común de sujeto** | Qué nombre se pone en el certificado (campo CN): el nombre de la máquina (`hostname`) o la dirección de escucha del servidor (`listen_address`). Debe coincidir con el nombre que usan los clientes. |
| **Nombres Alternativos de Sujeto** | Otros nombres/IP válidos para el mismo certificado (SAN). |
| **Período de validez de autoridad de certificación** | Días de vida del certificado raíz del dominio. |
| **Período de validez de certificado** | Días de vida de los certificados que se generan para los servidores. |

---

## 1.3 Pestaña **Simultaneidad**

Límites globales para las tareas en segundo plano que lanzan las aplicaciones (ejecutores gestionados de Java EE).

| Campo | Qué es y para qué sirve |
|---|---|
| **Máximo de Threads Nuevos Simultáneos** | Tope de hilos que las aplicaciones pueden crear por su cuenta en cada servidor. Evita que una aplicación «se coma» el servidor. |
| **Máximo de Solicitudes Largas Simultáneas** | Tope de tareas de larga duración que pueden estar en marcha a la vez en cada servidor. |

---

## 1.4 Pestaña **Aplicación Web**

Comportamiento por defecto del **contenedor web** (la parte que sirve páginas y APIs HTTP) para todas las aplicaciones del dominio. Muchas opciones son de compatibilidad o de seguridad HTTP.

| Campo | Qué es y para qué sirve |
|---|---|
| **Nueva Conexión Activada** | Si un usuario autenticado intenta entrar a algo para lo que no tiene permiso: activado = se le vuelve a pedir login; desactivado = recibe un error 403 (comportamiento estándar). |
| **Permitir Todos los Roles** | Cómo se interpreta `*` («cualquier rol») en la seguridad de las aplicaciones: todos los usuarios autenticados o solo los roles declarados. |
| **Filtrar Solicitudes Distribuidas** | Compatibilidad con 8.1: si los filtros de la aplicación se aplican también a las redirecciones internas. |
| **Protección contra Sobrecarga Activada** | Si el servidor va justo de memoria, **rechaza crear sesiones nuevas** en lugar de caerse. |
| **Cabecera X-Powered-By** | Qué información de la versión del servidor se envía en las respuestas HTTP. `NONE` (no enviar) es lo recomendable: no dar pistas a atacantes. |
| **Archivo de Asignaciones Mime** | Fichero que dice qué tipo de contenido es cada extensión (`.pdf` → `application/pdf`), para que el navegador sepa abrirlo. |
| **Serialización Optimista** | Optimización de rendimiento al pasar datos entre aplicaciones; solo si lo pide desarrollo. |
| **Error de Valor de Tiempo de Solicitud en Nombre** / **Compilador de JSP Compatible con Versiones Anteriores** | Opciones de compatibilidad para páginas **JSP** antiguas. Las tocaría desarrollo si una aplicación vieja da errores al compilar páginas. |
| **Proxy de Certificado de Cliente Activado** | Si hay un proxy delante (Apache, OHS…) que termina el SSL, permite que WebLogic reciba el **certificado del cliente** que el proxy le reenvía en una cabecera. |
| **Soporte de Rastreo Http Activado** | Permite el método HTTP `TRACE`. **Desactivar** (riesgo de seguridad). |
| **Plugin de Weblogic Activado** | Indica que delante hay un **plugin de WebLogic** (Apache/OHS/IIS) y que se debe confiar en las cabeceras que añade, como la IP real del cliente. Activarlo si hay proxy con plugin. |
| **Cookie de Autorización Activada** | Usa una cookie extra segura para no perder la sesión al pasar de HTTP a HTTPS. |
| **Cambiar Identificador de Sesión tras Autenticación** | Al hacer login se genera un **nuevo ID de sesión**. Protege contra el robo de sesión (*session fixation*). Dejar activado. |
| **Sincronización de timeout de sesión activada** | Si caduca una sesión, caducan también las demás sesiones con el mismo ID en otras aplicaciones. |
| **WAP Activado** | Para móviles antiguos (WAP) con URL limitadas a 128 caracteres. Histórico. |
| **Timeout de Envío** | Segundos máximos de espera entre trozos de datos de un formulario enviado (POST). Protege contra ataques que envían datos muy lentamente. |
| **Tiempo Máximo del Envío** | Segundos máximos para recibir un envío completo. `<0` = sin límite. |
| **Tamaño máximo de la publicación** | Tamaño máximo de los datos enviados en una petición (p. ej. un fichero subido). `<0` = sin límite. |
| **Propagación de Contexto de Trabajo Activada** | Pasa información de contexto entre llamadas. Si no se usa, desactivarlo ahorra algo de rendimiento. |
| **Valor de Cabecera P3P** | Cabecera de política de privacidad que se envía en todas las respuestas (estándar ya en desuso). |
| **Ruta de Acceso Real Archivada Activada** | Compatibilidad: comportamiento al pedir la ruta física de ficheros dentro de aplicaciones empaquetadas (.war). |
| **Tamaño de tabla de compresión de cabecera máximo**, **Número máximo de flujos simultáneos**, **Tamaño de ventana inicial**, **Tamaño Máximo de Marco**, **Tamaño máximo de lista de cabeceras** | Parámetros técnicos del protocolo **HTTP/2** (el HTTP moderno que permite varias peticiones por la misma conexión): memoria para comprimir cabeceras, peticiones simultáneas por conexión y tamaños de bloque. Dejar por defecto salvo indicación. |
| **Intervalo de restablecimiento de límite de recuento de marcos**, **Límite de marcos de continuación**, **Máximo de restablecimientos de flujo** | Protecciones de **HTTP/2 contra ataques de denegación de servicio** (p. ej. el ataque *Rapid Reset*). Limitan cuántos bloques especiales puede enviar un cliente. |
| **Compresión de Gzip activada** | Comprime las respuestas antes de enviarlas: páginas más rápidas, algo más de CPU. |
| **Longitud de Contenido Mínima de Compresión de GZIP** | No comprime respuestas más pequeñas que este tamaño (no compensa). |
| **Tipo de contenido de compresión de Gzip** | Qué tipos se comprimen (HTML, CSS, JavaScript, JSON…). |
| **Configuración de cookie para filtro SameSite** / **Canal seguro necesario…** / **Expresión regular para agente de usuario…** | Configuran el atributo **SameSite** de las cookies (protección del navegador contra ataques CSRF): a qué cookies se aplica, si exige HTTPS y para qué navegadores. |
| **Tamaño máximo de cabecera única** / **Tamaño máximo total de cabecera** | Límites de tamaño de las cabeceras HTTP de una petición. Protegen contra abusos. |
| **Rechazar parámetros de ruta malintencionados** | Rechaza URL con trucos del tipo `;param` en la ruta usados en ataques. Dejar activado. |
| **Valor de cabecera X-Frame-Options de la autenticación de formulario** | Impide que la página de login se muestre dentro de un marco de otra web (protección *clickjacking*). Valores: `DENY`, `SAMEORIGIN`. |
| **Recuento máximo de parámetros de solicitud** | Número máximo de parámetros en un formulario. Protege contra ataques que mandan miles de parámetros. |
| **Restringir patrones de acceso de gestión de usuarios** | Patrones de nombres de usuario a los que se les restringe el acceso a funciones de gestión de usuarios. |

---

## 1.5 Pestaña **Registro**

Configura el **log del dominio** (`<dominio>.log` en el AdminServer): un fichero que **recopila los mensajes importantes de todos los servidores** para ver el estado general del dominio de un vistazo. (El log de cada servidor se configura en la pantalla de cada servidor.)

| Campo | Qué es y para qué sirve |
|---|---|
| **Nombre de archivo log** | Ruta del fichero (p. ej. `logs/demo.log`), relativa al directorio del AdminServer. |
| **Tipo de rotación** | Cuándo se «corta» el fichero y se empieza uno nuevo: `NONE` (nunca; ojo, crece sin fin), `BYSIZE` (por tamaño) o `BYTIME` (por tiempo). |
| **Tamaño de Archivo de Rotación** | Con rotación por tamaño: tamaño en KB al que se corta (por defecto 500 KB). |
| **Hora de Inicio de Rotación** | Con rotación por tiempo: hora del primer corte (p. ej. `00:00`). |
| **Intervalo de rotación** | Con rotación por tiempo: cada cuántas horas se corta (24 = diario). |
| **Limitar Número de Archivos Retenidos** | Si se limita el número de ficheros antiguos guardados (evita llenar el disco). |
| **Archivos que Retener** | Cuántos ficheros antiguos se conservan; el más viejo se borra. |
| **Directorio de Rotación de Archivo Log** | Carpeta donde se mueven los ficheros antiguos. Vacío = la misma carpeta. |
| **Rotar Archivo Log al Iniciar** | Empezar un fichero nuevo cada vez que arranca el servidor. Muy práctico para separar ejecuciones. |
| **Patrón de Formato de Fecha** | Formato de fecha/hora de cada línea (p. ej. `dd/MM/yyyy HH:mm:ss`). |
| **Buffer de Archivo Log** | Memoria (KB) que se usa antes de escribir en disco. Más buffer = menos escrituras, pero si el servidor se cae se pueden perder las últimas líneas. |

---

## 1.6 Pestaña **Servicios de Gestión**

Configura la **API REST de administración** de WebLogic, que es precisamente lo que usa Remote Console para gestionar el dominio.

| Campo | Qué es y para qué sirve |
|---|---|
| **Activar Servicios de Gestión RESTful** | Enciende la API REST de gestión. ⚠️ **Si se desactiva, Remote Console deja de poder gestionar el dominio.** |
| **Espera máxima de solicitud dispersa (milisegundos)** | Cuánto espera el AdminServer cuando lanza una consulta a **todos** los servidores a la vez (p. ej. pedir el estado de todos). `0` = valor automático. |
| **Espera máxima de solicitud delegada (milisegundos)** | Cuánto espera cuando reenvía una consulta a **un** servidor gestionado concreto. |
| **Timeout de conexión de solicitud delegada** / **Timeout de lectura de solicitud delegada** | Tiempo máximo para conectar con un servidor gestionado, y para recibir su respuesta. |
| **Thread mínimo de solicitud delegada** | Cuántos hilos se reservan para consultar servidores en paralelo. Útil en dominios con muchos servidores. |
| **Activado mediante CORS** | Permite que páginas web de **otro dominio de Internet** llamen a la API desde el navegador (CORS). |
| **Orígenes de CORS permitidos** | Qué webs pueden hacerlo (p. ej. `https://miconsola.empresa.com`). Vacío = todas (no recomendable). |
| **Credenciales de CORS permitidas** | Si esas webs pueden enviar credenciales (cookies, usuario). |
| **Métodos de CORS permitidos** / **Cabeceras de CORS permitidas** / **Cabeceras de CORS expuestas** | Qué operaciones (GET, POST…) y qué cabeceras HTTP se aceptan o se devuelven en esas llamadas. |
| **Antigüedad máxima de CORS** | Segundos que el navegador puede recordar la autorización CORS sin volver a preguntar. |

---

## 1.7 Pestaña **Puntuación de estado**

Servicio que calcula una **«nota de salud»** de cada servidor (útil, por ejemplo, para que un orquestador decida si escalar o reiniciar).

| Campo | Qué es y para qué sirve |
|---|---|
| **Puntuación de estado activada** | Enciende el cálculo de la nota de salud. |
| **Nombre de clase de plugin de puntuación de estado** | El componente que calcula la nota. Vacío = el que trae WebLogic. |
| **Calcular segundos de intervalo** | Cada cuántos segundos se recalcula. |

---
# 2. Entorno › Servidores

## 2.1 La lista de servidores

Al pulsar **Servidores** aparece una tabla con todos los servidores **configurados** del dominio (en este entorno: `AdminServer`, `servidor1` y `servidor2`).

| Columna | Significado |
|---|---|
| **Nombre** | Nombre del servidor. |
| **Cluster** | Cluster al que pertenece (vacío si es independiente). |
| **Máquina** | Máquina (y por tanto Node Manager) que lo arranca. |
| **Puerto de Recepción** | Puerto HTTP/t3 normal (sin cifrar). |
| **Puerto de Recepción SSL** | Puerto cifrado (HTTPS/t3s). |

Botones: **Nuevo** (crear un servidor; el asistente pide nombre, puerto y, opcionalmente, cluster y máquina), **Eliminar** (con la fila seleccionada) y **Personalizar Tabla** (elegir columnas).

> 💡 Los **servidores dinámicos** (generados a partir de una *plantilla de servidor* en un cluster dinámico) **no aparecen aquí**: no se configuran uno a uno sino mediante la plantilla.

Al hacer clic en un servidor se abre su formulario. **Todos los servidores (incluido el AdminServer) tienen las mismas pestañas**; lo que cambia son los valores. Bajo cada servidor, en el árbol, cuelgan además unos **subnodos** (Canales, Colas de ejecución…) que se explican en el apartado 2.14.

**Pestañas del servidor:** General · Protocolos · Cluster · Seguridad · Migración · Servicios web · Estado · Registro · Depurar · Servicios · Avanzado · Con referencia de.

---

## 2.2 Pestaña **General**

La «ficha» del servidor: dónde escucha, en qué máquina corre y a qué cluster pertenece.

| Campo | Qué es y para qué sirve |
|---|---|
| **Nombre** | Nombre del servidor. Único en todo el dominio, sin espacios. Solo sirve para identificarlo (no aparece en las URL de las aplicaciones). |
| **Máquina** | En qué máquina vive. **Imprescindible si se quiere arrancar/parar con Node Manager** desde la consola. |
| **Cluster** | Cluster al que pertenece. Si pertenece a uno, comparte con él despliegues, réplica de sesiones, etc. |
| **Dirección de Recepción** | IP o nombre de máquina por el que escucha (p. ej. `10.0.0.5` o `srv01.empresa.com`). **Vacío = escucha en todas las IP del equipo.** En producción se recomienda fijarla. |
| **Puerto de Recepción Activado** | Si está abierto el puerto normal **sin cifrar**. Si se desactiva, hay que tener SSL o puerto de administración activos. |
| **Puerto de Recepción** | Número del puerto sin cifrar (por defecto 7001). Dos servidores en la misma máquina e IP **no pueden** compartir puerto. |
| **Puerto de Recepción SSL Activado** | Si está abierto el puerto **cifrado**. |
| **Puerto de Recepción SSL** | Número del puerto cifrado (por defecto 7002). |
| **Puerto de Administración Activado** | Muestra (solo lectura) si el puerto de administración está activo en el dominio. Se cambia en Dominio › General. |
| **Sustitución de Puerto de Administración Local** | Permite que este servidor use **otro número** de puerto de administración distinto al del dominio. Necesario si varios servidores con puerto de administración comparten máquina. |
| **Proxy de Certificado de Cliente Activado** | Igual que en Dominio › Aplicación Web, pero solo para este servidor: aceptar el certificado del cliente reenviado por un proxy. |
| **Compilador Java** | Programa que compila código Java cuando una aplicación lo necesita (p. ej. páginas JSP). Normalmente `javac`. |
| **Plantilla** | Si el servidor se creó a partir de una *plantilla de servidor*, cuál. Hereda de ella los valores no definidos. |
| **Volumen de Diagnóstico** | Cuántos datos de diagnóstico genera WebLogic automáticamente: `Off`, `Low` (por defecto), `Medium`, `High`. Más volumen = más información para investigar problemas, pero más consumo. |
| **Origen de Datos por Defecto** | Conexión a base de datos que se usará como «la de por defecto» para aplicaciones que no indican ninguna. |
| **Plugin de WebLogic Activado** | Indica que delante de este servidor hay un servidor web con plugin de WebLogic (Apache/OHS) y que se debe fiar de la IP real del cliente que este le pasa. |
| **Classpath Servlet desactivado** | Desactiva un componente interno que puede servir ficheros de clases Java. Desactivarlo (activar la casilla) **mejora la seguridad**. |
| **Límite de tiempo máximo de anulación de serialización de RMI** | Tiempo máximo (ms) para procesar un objeto recibido por red. Protege frente a ataques que envían datos diseñados para bloquear el servidor. |
| **Anteponer a Classpath** / **Agregar a Classpath** | Rutas adicionales que se pasan al compilador Java. Cosa de desarrollo. |
| **Opciones Adicionales de Compilador de RMI** / **…de EJB** | Opciones para compiladores internos usados al desplegar ciertas aplicaciones antiguas (EJB). Cosa de desarrollo. |
| **Dirección de Recepción Externa** | Dirección **pública** del servidor cuando hay NAT o firewall en medio (la IP «de fuera» es distinta de la «de dentro»). Se envía a proxies y clientes para que sepan por dónde volver. |
| **Modo de Inicio** | En qué estado arranca: `RUNNING` (normal, atiende peticiones), `ADMIN` (arranca pero solo para administradores, útil para mantenimiento), `STANDBY` (arrancado y esperando, requiere puerto de administración). |
| **Nombre de tabla JDBCLLR** | Tabla de base de datos que usa una optimización de transacciones llamada *Logging Last Resource*. Solo si se usa esa función. |
| **Seguridad de JDBC de RMI** | Si se permite que **clientes remotos** usen las conexiones a BBDD del servidor: `Secure` (solo administradores/canal seguro) o `Compatibility` (comportamiento antiguo, menos seguro). |
| **Servlets internos por defecto desactivados** | Desactiva de golpe todos los componentes web internos de WebLogic. Refuerza la seguridad. |
| **Excepciones remotas de log activadas** | Escribe en el log de este servidor los errores que ocurren en **otros** servidores con los que habla. |
| **Excepciones remotas críticas de log activadas** | Igual, pero solo los errores graves. |

---

## 2.3 Pestaña **Protocolos**

Cómo se comunica el servidor por red. Tres subpestañas.

### 2.3.1 Protocolos › **General**

| Campo | Qué es y para qué sirve |
|---|---|
| **Timeout de Mensaje Completo** | Segundos máximos para recibir un mensaje entero. Corta clientes lentos o maliciosos. |
| **Timeout de Conexión Inactiva** | Segundos que una conexión puede estar parada antes de que el servidor la cierre (no aplica a t3/t3s). |
| **Timeout de Conexión** | Segundos que espera el servidor al **abrir** una conexión hacia otro equipo. `0` = sin límite. |
| **Activar Canal** | Activa los protocolos estándar (t3, t3s, HTTP, HTTPS, IIOP, IIOPS) en el canal por defecto. |
| **Ping a Cliente de Canal** | Cada cuántos segundos comprueba que un cliente conectado sigue vivo. |
| **Timeout de Cliente de Canal** | Segundos tras los que un cliente que no responde se da por perdido. |
| **Tamaño máximo de mensaje** | Tamaño máximo (bytes) de un mensaje recibido. Protege contra envíos gigantes. |

### 2.3.2 Protocolos › **HTTP**

| Campo | Qué es y para qué sirve |
|---|---|
| **Raíz de contexto de aplicación web por defecto** | Qué aplicación responde cuando se entra a la raíz `http://servidor:puerto/`. |
| **Timeout de Envío** | Segundos máximos entre trozos de un envío de formulario (POST). |
| **Tamaño Máximo del Envío** | Tamaño máximo de datos enviados (POST/PUT). `<0` = ilimitado. |
| **Activar Mantener Activos** | Reutilizar la misma conexión para varias peticiones (*keep-alive*). Mejora el rendimiento. |
| **Duración** / **Duración HTTPS** | Segundos que se mantiene abierta una conexión HTTP / HTTPS inactiva esperando más peticiones. |
| **Host de Frontend** / **Puerto HTTP de Frontend** / **Puerto HTTPS de Frontend** | Si hay un **balanceador o proxy delante**, el nombre y puertos **públicos**. WebLogic los usará al construir redirecciones, para que el usuario no acabe en la dirección interna. Muy habitual configurarlos. |
| **WAP Activado** | Compatibilidad con móviles antiguos (URL cortas). Histórico. |
| **Sustitución de Dirección Remota** | Nombre de la cabecera HTTP de la que se lee la **IP real del cliente** cuando hay proxy (p. ej. `X-Forwarded-For`). Así los logs y las aplicaciones ven la IP del usuario y no la del proxy. |
| **Enviar Cabecera de Servidor** | Si se envía el nombre/versión del servidor en las respuestas. Desactivar por seguridad. |
| **Aceptar Ruta de Acceso de Contexto al Obtener Ruta de Acceso Real** | Compatibilidad sobre cómo se calculan rutas de ficheros dentro de la aplicación. |
| **Tamaño máximo de cabecera única** / **Tamaño máximo total de cabecera** / **Recuento máximo de parámetros de solicitud** | Límites de seguridad para peticiones HTTP (como en el Dominio, pero por servidor). |
| **Activar Canal** / **Ping a Cliente de Canal** / **Timeout de Cliente de Canal** | Igual que en Protocolos › General, aplicado a HTTP. |
| **Limpieza de sesiones huérfanas activada** | Limpia sesiones de usuario que se quedaron «colgadas» sin dueño (p. ej. tras caer otro servidor del cluster). |
| **Replicación de sesión durante el cierre activada** | Al apagar el servidor de forma ordenada, **pasa sus sesiones a otro servidor del cluster** para que los usuarios no pierdan su sesión. |
| **Sincronización de timeout de sesión activada** | Si caduca una sesión, caducan las demás con el mismo ID. |

### 2.3.3 Protocolos › **IIOP**

IIOP es el protocolo de CORBA, usado para hablar con clientes no-WebLogic (otros servidores de aplicaciones, aplicaciones antiguas, C++…). Si nadie lo usa, puede desactivarse.

| Campo | Qué es y para qué sirve |
|---|---|
| **Activar IIOP** | Enciende IIOP en los puertos normal y SSL. |
| **Versión de GIOP por Defecto** | Versión del protocolo a negociar. Solo se cambia para compatibilidad con clientes antiguos. |
| **Mecanismo de Transacción** | Cómo viajan las transacciones por IIOP (por defecto OTS). |
| **Conjunto de Códigos de Caracteres por Defecto** / **…Anchos por Defecto** | Juego de caracteres (codificación) que se anuncia. Solo para clientes antiguos con problemas de acentos/caracteres. |
| **Seguridad del Sistema** | Nivel de seguridad por defecto de IIOP (si se exige autenticación, cifrado…). |
| **Usuario IIOP por defecto** / **Contraseña de IIOP por Defecto** | Identidad que se asume para clientes IIOP que no se identifican. |
| **Usar Autenticación con Estado** | Optimización: autenticarse una sola vez por conexión en lugar de en cada llamada. |
| **Usar Lista de Identificadores de Repositorio Completa** / **Usar Formato Serie Versión 2** | Detalles técnicos de compatibilidad con otros sistemas CORBA. |

---

## 2.4 Pestaña **Cluster**

Solo relevante si el servidor pertenece a un cluster.

| Campo | Qué es y para qué sirve |
|---|---|
| **Peso del Cluster** | Proporción de carga que recibe este servidor frente a los demás (1-100). Útil si un servidor está en una máquina más potente: se le da más peso. |
| **Grupo de Replicación** | Etiqueta de grupo **preferido** para guardar la copia de seguridad de las sesiones de este servidor. |
| **Grupo Secundario Preferido** | Grupo alternativo para la copia de sesiones. Con estos dos campos se consigue, p. ej., que la copia de sesión de un servidor del CPD A se guarde en un servidor del CPD B. |
| **Dirección de Interfaz** | IP de la tarjeta de red que usará para la comunicación del cluster por *multicast*. |
| **Puertos de Replicación** | Rango de puertos para la réplica de sesiones (solo en Exalogic). |

---

## 2.5 Pestaña **Seguridad**

Certificados y SSL del servidor, y el inicio de sesión único SAML 2.0.

### 2.5.1 Seguridad › **Almacén de claves**

Un **almacén de claves** es un fichero con certificados. Hay dos tipos: **identidad** (el certificado *del propio servidor*, su «DNI») y **confianza** (los certificados de las *autoridades en las que confía*, como la lista de CA de un navegador).

| Campo | Qué es y para qué sirve |
|---|---|
| **Almacén de claves** | Qué combinación se usa: **Identidad de Demostración y Confianza de Demostración** (certificados de ejemplo, **solo para pruebas**), **Identidad Personalizada y Confianza de Java Estándar**, **Identidad Personalizada y Confianza Personalizada** (lo habitual en producción), o **Almacenes de claves del dominio** (los generados por el servicio de gestión de certificados). |
| **Nombre del archivo de almacén de claves de identidad personalizado** | Ruta del fichero con el certificado del servidor (p. ej. `/u01/certs/identity.p12`). |
| **Tipo de almacén de claves de identidad personalizado** | Formato del fichero: `PKCS12` (estándar actual), `JKS` (formato Java antiguo) o `KSS`. |
| **Frase de contraseña de almacén de claves de identidad personalizado** | Contraseña para abrir ese fichero. |
| **Nombre de archivo de almacén de claves de confianza personalizado** / **Tipo…** / **Frase de contraseña…** | Lo mismo para el almacén de confianza. |
| **Frase de contraseña de almacén de claves de protección de Java estándar** | Contraseña del almacén de confianza que trae Java (`cacerts`), por defecto `changeit`. |

### 2.5.2 Seguridad › **SSL**

| Campo | Qué es y para qué sirve |
|---|---|
| **Almacén de claves** | (Repetido de la subpestaña anterior, solo lectura aquí.) |
| **Ubicaciones de identidad y confianza** | De dónde se saca el certificado: de los almacenes de claves (lo normal) o de ficheros sueltos (método antiguo). |
| **Alias de certificado de cliente/servidor de almacén de claves de dominio** | Con almacenes del dominio, nombre del certificado a usar. |
| **Alias de Clave Privada de Servidor** | Dentro del fichero de identidad pueden convivir varios certificados; el **alias** es el «nombre» del que se usará. |
| **Frase de contraseña de clave privada de servidor** | Contraseña de esa clave concreta. |
| **Versión de protocolo TLS mínimo** | Versión mínima aceptada, p. ej. `TLSv1.2`. Subirla mejora la seguridad pero puede dejar fuera clientes viejos. |
| **Desactivar verificación de nombre de host** | Cuando el servidor se conecta a otro por SSL, **no comprobar** que el nombre del certificado coincide con el del equipo. ⚠️ Solo para pruebas: abre la puerta a ataques *man-in-the-middle*. |
| **Verificador de nombre de host** / **Verificador de Nombre de Host Personalizado** | Qué componente hace esa comprobación (el de WebLogic, uno «comodín» o uno propio). |
| **Usar certificado de cliente para salida** / **Alias de certificado de cliente** / **Frase de contraseña de clave privada de certificado de cliente** | Si al conectarse a otros sistemas por SSL, el servidor se identifica con **un certificado de cliente** concreto, cuál y su contraseña. |
| **Usar certificado de servidor para salida** | Usa su propio certificado de servidor como identificación de cliente al conectarse a otros. |
| **SSL Bidireccional Activado** | Comportamiento con los certificados de los clientes: **no solicitarlos** (SSL unidireccional, lo normal en web), **solicitarlos pero no exigirlos**, o **exigirlos** (SSL bidireccional / mTLS: el cliente también se identifica con certificado). |
| **Certificado de Cliente Aplicado** | En SSL bidireccional, rechazar a los clientes que no presenten certificado válido. |
| **Validación de Certificado Entrante** / **Saliente** | Nivel de rigor al validar certificados recibidos (de clientes) o de los servidores a los que se conecta: básico o completo (según estándares). |
| **Conjuntos de cifrado** | Lista de algoritmos de cifrado permitidos. Vacío = los que trae Java por defecto. |
| **Conjuntos de cifrado excluidos** | Algoritmos que **no** se permiten (para vetar los débiles). |
| **Permitir Cifrado Nulo No Cifrado** | Permite conexiones «SSL» **sin cifrado real**. ⚠️ Nunca en producción. |
| **Orden de conjuntos de cifrado de servidor activado** | El servidor elige el cifrado según **su** orden de preferencia, no el del cliente. Más seguro. |
| **Registro de rechazo de SSL activado** | Escribe en el log un aviso cada vez que se rechaza una conexión SSL. Muy útil para diagnosticar errores de certificados. |
| **Duración de Clave de Exportación** | Ajuste de algoritmos «de exportación» antiguos. Histórico. |
| **Timeout de Conexión SSL** | Milisegundos máximos para completar el «saludo» SSL. |

### 2.5.3 Seguridad › **SAML 2.0 general**

**SAML 2.0** es un estándar de **inicio de sesión único (SSO)**: un sistema central (proveedor de identidad, *IdP*) autentica al usuario y los demás sistemas (proveedores de servicio, *SP*) se fían de él. Esta subpestaña contiene datos comunes que se publican en los **metadatos** (la «tarjeta de presentación» que se intercambia con el otro extremo).

| Campo | Qué es y para qué sirve |
|---|---|
| **Caché replicada** | Guardar los datos temporales de SAML en un almacén compartido (LDAP o BBDD). **Obligatorio si hay varios servidores** en cluster haciendo SAML. |
| **Nombre de Pila / Apellidos / Tipo / Compañía / Teléfono / Correo de la Persona de Contacto** | Persona de contacto técnico que aparece en los metadatos. |
| **Nombre de organización** / **URL de la Organización** | Datos de la empresa para los metadatos. |
| **URL de Ubicación Publicada** | URL base pública con la que se construyen las direcciones de los servicios SAML (p. ej. `https://app.empresa.com/saml2`). |
| **ID de entidad** | Identificador único de este sitio en la federación SAML (lo que el otro extremo usa para reconocernos). |
| **Comprobación de Destinatario Activada** | Comprueba que los mensajes SAML recibidos van realmente dirigidos a nosotros. Dejar activado. |
| **Autenticación de Cliente de Nivel de Transporte Activada** | Exigir certificado de cliente en las llamadas SAML directas entre servidores. |
| **Alias de Clave / Frase de contraseña de Seguridad de Capa de Transporte** | Certificado y contraseña que usa el servidor para esas conexiones SSL salientes. |
| **Autenticación de Cliente Básica Activada** / **Nombre de Usuario…** / **Contraseña de Autenticación Básica** | Exigir/enviar usuario y contraseña en las llamadas SAML directas entre servidores. |
| **Aceptar Sólo Solicitudes de Artefactos Firmadas** | Exige firma digital en un tipo de mensaje SAML (artefactos). |
| **Tamaño de Caché de Artefactos** / **Timeout de Caché de Artefactos** | Cuántos «artefactos» (referencias temporales a la identidad) se guardan y cuánto duran. |
| **Alias de Clave de Firma de Single Sign-On** / **Frase de contraseña…** | Certificado con el que se **firman** los documentos SAML que enviamos. |
| **Hosts de destinos permitidos** | Lista blanca de servidores a los que se permite redirigir al usuario tras el login. Evita redirecciones a sitios maliciosos. |

### 2.5.4 Seguridad › **Proveedor de Identidad de SAML 2.0**

Rellenar **solo si este WebLogic hace de IdP** (es quien autentica a los usuarios para otros sistemas).

| Campo | Qué es y para qué sirve |
|---|---|
| **Activado** | Activa el papel de proveedor de identidad. |
| **Aceptar Sólo Solicitudes de Autenticación Firmadas** | Solo atiende peticiones de login firmadas por el SP. |
| **Conexión Personalizada** / **Parámetro de Consulta Devuelto por la Conexión** | Usar una página de login propia (y nombre del parámetro con el que se le pasa la URL de vuelta). |
| **Enlace POST / Redireccionamiento / Artefactos Activado** | Formas técnicas de intercambiar los mensajes SAML a través del navegador. Se activan las que acuerden ambas partes. |
| **Enlace Preferido** | Cuál de esas formas se usa por defecto. |
| **Caché replicada** | Igual que en la subpestaña general. |
| **Cifrado de afirmación** / **Algoritmo de cifrado de clave** / **Algoritmo de cifrado de datos** | Cifrar la «afirmación» (el documento que dice quién es el usuario) y con qué algoritmos. |

### 2.5.5 Seguridad › **Proveedor de Servicios de SAML 2.0**

Rellenar **solo si este WebLogic hace de SP** (sus aplicaciones delegan el login en un IdP externo, p. ej. Azure AD/Entra ID, Okta, ADFS…).

| Campo | Qué es y para qué sirve |
|---|---|
| **Activado** | Activa el papel de proveedor de servicios (necesario para publicar los metadatos). |
| **Desconexión única activada** / **Enlace de desconexión única** / **URI de redireccionamiento permitidas** | *Single Logout*: al cerrar sesión aquí se cierra también en el IdP. Cómo se envía y a qué URL se puede volver después. |
| **Comprobación de timeout de sesión de sujeto de afirmación** | Respetar la caducidad de sesión que indica el IdP. |
| **Firmar Siempre Solicitudes de Autenticación** | Firmar las peticiones de login que se envían al IdP. |
| **Forzar Autenticación** | Pedir al IdP que vuelva a pedir la contraseña aunque el usuario ya tenga sesión. |
| **Pasivo** | Pedir al IdP que **no** muestre pantallas al usuario (si no hay sesión, falla en silencio). |
| **Aceptar Sólo Afirmaciones Firmadas** / **Aceptar solo respuestas firmadas** | Rechazar respuestas del IdP que no vengan firmadas. Recomendado. |
| **Tamaño / Timeout de Caché de Solicitud de Autenticación** | Cuántas peticiones de login pendientes se recuerdan y durante cuánto tiempo. |
| **Enlace POST / Artefactos Activado** / **Enlace Preferido** | Como en el IdP. |
| **URL por defecto** | Página a la que se envía al usuario tras el login si no se sabe a dónde iba. |
| **Alias de clave de afirmación** / **Frase de contraseña de clave de afirmación** | Certificado para descifrar las afirmaciones cifradas que envía el IdP. |
| **Algoritmos de cifrado de metadatos** | Algoritmos que anunciamos como aceptados en los metadatos. |
| **Hosts de destinos permitidos** | Lista blanca de destinos de redirección. |

---

## 2.6 Pestaña **Migración**

**Migración de servidor completo**: si una máquina se cae, el servidor se **arranca automáticamente en otra máquina** (con su misma IP flotante). Requiere cluster y Node Manager.

| Campo | Qué es y para qué sirve |
|---|---|
| **Migración Automática de Servidor Activada** | Activa la migración automática de este servidor. |
| **Máquinas Candidatas** | A qué máquinas puede moverse (subconjunto de las candidatas del cluster). |

---

## 2.7 Pestaña **Servicios web**

Ajustes de **servicios web SOAP** que usen colas para trabajar de forma asíncrona o mensajería fiable (WS-ReliableMessaging). Solo relevantes si las aplicaciones usan estas funciones.

### 2.7.1 Servicios web › **Almacenamiento en buffer**

| Campo | Qué es y para qué sirve |
|---|---|
| **Recuento de reintentos** / **Retraso de Reintento** | Cuántas veces y cada cuántos milisegundos se reintenta una petición de servicio web que falla. |
| **Cola de Solicitudes Activada** / **Cola de Respuesta Activada** | Si las peticiones / respuestas se guardan en una **cola** antes de procesarse (amortigua picos de carga). |
| **Nombre de JNDI de fábrica de conexiones de cola de solicitudes / respuestas** | Qué conexión de mensajería (JMS) se usa para esas colas. |
| **Transacción Activada de Cola de Solicitudes / Respuestas** | Si la entrada/salida de la cola se hace dentro de una transacción (garantiza que no se pierdan mensajes). |

### 2.7.2 Servicios web › **Mensaje Fiable**

Garantiza que un mensaje de servicio web **llega una vez y en orden** aunque falle la red.

| Campo | Qué es y para qué sirve |
|---|---|
| **Intervalo de Retransmisión Base** | Tiempo antes de reenviar un mensaje que no se confirmó (formato duración, p. ej. `P0DT3S` = 3 s). |
| **Inactividad Exponencial de Retransmisión** | Cada reintento espera el doble que el anterior (evita saturar). |
| **Origen sin buffer** / **Destino sin buffer** | Si el envío / la recepción se hace directo, sin pasar por cola intermedia. |
| **Intervalo de Acuse de recibo** | Tiempo máximo para enviar la confirmación de recibido. |
| **Timeout de Inactividad** | Si en este tiempo no hay actividad, la conversación se da por terminada. |
| **Caducidad de secuencia** | Duración máxima de una conversación fiable. |

---

## 2.8 Pestaña **Estado**

Reinicio automático del servidor por **Node Manager** si se cae, y vigilancia de salud.

| Campo | Qué es y para qué sirve |
|---|---|
| **Reinicio Automático** | Si el servidor se cae inesperadamente, Node Manager lo vuelve a arrancar solo. |
| **Reinicios Máximos en Intervalo** | Cuántas veces como máximo se reintenta dentro del intervalo (evita bucles infinitos si hay un fallo permanente). |
| **Segundos de Retraso de Reinicio** | Espera antes de reiniciar (para que el sistema libere puertos, etc.). |
| **Intervalo de Reinicio (Segundos)** | Ventana de tiempo en la que se cuentan los reinicios máximos. Ej.: 2 reinicios cada 3600 s. |
| **Segundos de intervalo de comprobación del sistema** | Cada cuánto el servidor revisa la salud de sus subsistemas. |

---

## 2.9 Pestaña **Registro**

Los **logs del servidor**. Cinco subpestañas.

### 2.9.1 Registro › **General** (log del servidor: `<servidor>.log`)

| Campo | Qué es y para qué sirve |
|---|---|
| **Nombre de archivo log** | Ruta del log, por defecto `logs/<servidor>.log`. |
| **Tipo de rotación**, **Tamaño de Archivo de Rotación**, **Hora de Inicio de Rotación**, **Intervalo de rotación**, **Limitar Número de Archivos Retenidos**, **Archivos que Retener**, **Directorio de Rotación de Archivo Log**, **Rotar Archivo Log al Iniciar**, **Patrón de Formato de Fecha**, **Buffer de Archivo Log** | Igual que en Dominio › Registro (ver 1.5): cuándo se corta el fichero, cuántos se guardan, dónde, formato de fecha y memoria intermedia. |
| **Gravedad Mínima que Registrar** | Filtro general: mensajes con gravedad inferior se descartan **en todos los destinos**. Escala (de menos a más grave): `Trace`, `Debug`, `Info`, `Notice`, `Warning`, `Error`, `Critical`, `Alert`, `Emergency`. |
| **Redireccionamiento de Registro de Salida Estándar Activado** / **…de Error Estándar** | Captura en el log de WebLogic lo que las aplicaciones escriben «por pantalla» (`System.out` / `System.err`). Útil para no perder mensajes de aplicaciones mal hechas. |
| **Supervisión de log activada**, **Segundos de Intervalo de Supervisión de Log**, **Umbral de regulación…**, **Longitud de mensaje de regulación…**, **Recuento Máximo de Firmas…** | **Antiinundación**: si un mismo mensaje se repite más de X veces en el intervalo, WebLogic deja de escribirlo durante un tiempo para no llenar el disco. |
| **Nivel de gravedad de archivo log** / **Filtro de archivo log** | Qué mensajes van **al fichero** de log (gravedad mínima y filtro opcional, creado en *Filtros de Log*). |
| **Nivel de gravedad de stdout** / **Filtro de stdout** | Qué mensajes salen **por la consola/terminal** del servidor (`.out`). |
| **Nivel de gravedad de difusión de log de dominio** / **Filtro de difusión de log de dominio** | Qué mensajes se envían al **log del dominio** en el AdminServer. |
| **Tamaño de buffer** | Cuántos mensajes se agrupan antes de enviarlos al log del dominio. |
| **Rastreos de Pila a Salida Estándar** | Si en la consola se imprime el detalle técnico completo (*stack trace*) de los errores. |
| **Formato de stdout** | Formato de los mensajes en consola: estándar o sin campos complementarios. |
| **Profundidad de disparo** / **Profundidad tras disparo** | Recortan las trazas de error muy largas para hacerlas legibles. |

### 2.9.2 Registro › **HTTP** (log de accesos: `access.log`)

El *access log* registra **cada petición web** que recibe el servidor (quién, cuándo, qué URL, código de respuesta, tamaño…). Es el equivalente al log de Apache.

| Campo | Qué es y para qué sirve |
|---|---|
| **Archivo Log de Acceso HTTP Activado** | Activa el registro de accesos. Los demás campos solo valen si está activo. |
| **Nombre de archivo log** | Ruta, por defecto `logs/access.log`. |
| **Tipo de rotación de log**, **Tamaño…**, **Hora de Inicio…**, **Intervalo…**, **Limitar…**, **Archivos que Retener**, **Directorio…**, **Rotar…al Iniciar**, **Buffer de Archivo Log** | Rotación y retención, igual que el resto de logs. |
| **Formato** | `common` (formato estándar W3C clásico) o `extended` (formato ampliado, permite elegir campos). |
| **Campos de Formato de Registro Ampliado** | Con formato ampliado, qué campos se registran (p. ej. `date time cs-method cs-uri sc-status time-taken`). Añadir `time-taken` permite saber **cuánto tardó cada petición**. |
| **Hora de log en GMT** | Registrar la hora en GMT en lugar de la hora local. |

### 2.9.3 Registro › **Origen de datos**

Log del **perfilado de conexiones a base de datos** (cuando se activa el perfilado en un origen de datos, p. ej. para ver sentencias lentas o fugas de conexiones). Campos: **Nombre de archivo log**, y la misma batería de **rotación y retención** que los anteriores.

### 2.9.4 Registro › **Propiedades de gravedad**

| Campo | Qué es y para qué sirve |
|---|---|
| **Propiedades de gravedad de registrador** | Permite poner un nivel de detalle distinto **por componente**. Ej.: `DebugJDBCSQL=Debug` para ver solo el detalle de un subsistema sin subir el nivel de todo el servidor. |

### 2.9.5 Registro › **Niveles de Registrador de Plataforma**

| Campo | Qué es y para qué sirve |
|---|---|
| **Niveles de Registrador de Plataforma** | Igual que el anterior pero para los registradores estándar de Java (`java.util.logging`), que usan muchas librerías. Formato `nombre.registrador=NIVEL`. |

---

## 2.10 Pestaña **Depurar**

Contiene **cientos de interruptores de depuración** (unos 450). Cada uno activa mensajes muy detallados de un componente interno concreto en el log del servidor (con gravedad `Debug`).

> ⚠️ **Para qué sirven en la práctica:** se activan **solo cuando lo pide el soporte de Oracle o para investigar un problema concreto**, y se desactivan en cuanto se termina. Generan **muchísimo log** y bajan el rendimiento. Para que sus mensajes se vean, la gravedad del log (pestaña Registro) debe permitir el nivel `Debug`.

Están agrupados en subpestañas por área. La subpestaña **Todo** contiene la lista completa en orden alfabético.

| Subpestaña | Qué cubre | Ejemplos útiles en el día a día |
|---|---|---|
| **Aplicación** | Despliegue de aplicaciones, carga de clases, EJB, JPA, librerías | `DebugDeployment` (por qué falla un despliegue), `ClassLoader` (errores *ClassNotFound*), `DebugLibraries` |
| **Contenedores** | Contenedor web (HTTP, sesiones), EJB, conectores (adaptadores de recursos) | `DebugHttp`, `DebugHttpSessions` (problemas de sesiones), `DebugRA…` |
| **Núcleo** | Funcionamiento interno: hilos, sockets (*Muxer*), JNDI, cluster, RMI | `DebugCluster…` (comunicación del cluster), `DebugJNDI…`, `DebugMuxer…` (conexiones de red) |
| **Diagnóstico** | El propio sistema de diagnóstico WLDF (recolectores, políticas, instrumentación) | `DebugDiagnosticWatch` (por qué no salta una alerta) |
| **Gestión** | Administración: JMX, cambios de configuración, Node Manager | `DebugConfigurationEdit`, `DebugNodeManagerRuntime` |
| **Mensajes** | JMS, Store-and-Forward (SAF), bridges de mensajería | `DebugJMSBackEnd`, `DebugSAF…`, `DebugMessagingBridgeRuntime` |
| **Redes** | Canales, IIOP, protocolos de red | `DebugIIOP…`, `DebugChannel` |
| **Persistencia** | Almacenes de archivos y JDBC, base de datos | `DebugJDBCSQL` (ver las SQL que se ejecutan), `DebugJDBCConn` (problemas de conexión), `DebugJDBCRAC` |
| **Seguridad** | Autenticación, autorización, SSL, certificados, LDAP embebido | `DebugSecurityAtn` (por qué falla un login), `DebugSecuritySSL` (errores de certificados), `DebugEmbeddedLDAP` |
| **Transacciones** | JTA: transacciones distribuidas, XA, recuperación | `DebugJTAXA`, `DebugJTARecovery`, `DebugJTA2PC` |
| **Todo** | Todos los anteriores juntos | — |

> 💡 Truco de clase: el nombre de cada interruptor indica el componente (`DebugJDBC…` → base de datos, `DebugJMS…` → mensajería, `DebugJTA…` → transacciones, `DebugSecurity…` → seguridad, `DebugEjb…` → EJB, `DebugHttp…` → web). Los que terminan en `Verbose` o `Detail` son la versión «todavía más detallada».

---

## 2.11 Pestaña **Servicios**

### 2.11.1 Servicios › **JMS**

| Campo | Qué es y para qué sirve |
|---|---|
| **Activar Fábricas de Conexiones por Defecto** | WebLogic ofrece unas conexiones de mensajería (JMS) «de fábrica» listas para usar. Este interruptor las habilita. |
| **Modo de Referencia de Recursos Sin Asignar de Fábrica de Conexiones** | Qué hacer si una aplicación pide una conexión JMS que no está configurada: usar la de por defecto o dar error. |

### 2.11.2 Servicios › **JTA**

Dónde y cómo guarda el servidor su **log de transacciones (TLOG)**: el «diario» que le permite terminar o deshacer transacciones a medias si se cae.

| Campo | Qué es y para qué sirve |
|---|---|
| **Nombre del canal principal / seguro / público / público seguro de JTA** | Qué canal de red se usa para la comunicación interna de transacciones entre servidores. Vacío = el canal por defecto. |
| **Almacén de logs de transacciones en JDBC** | Guardar el TLOG en una **base de datos** en vez de en disco. Facilita la alta disponibilidad (otro servidor puede leerlo si este cae). |
| **Origen de datos** | Conexión a BBDD (no XA) donde se guarda el TLOG. |
| **Nombre de prefijo de log de transacción** | Prefijo del nombre de la tabla, para que varios servidores compartan BBDD sin pisarse (p. ej. `TLOG_SRV1_`). |
| **Política de Caché de Conexiones** | Cuántas conexiones a BBDD mantiene abiertas el almacén. |
| **Crear Tabla desde Archivo DDL** | Script SQL para crear la tabla si no existe. |
| **Máximo de Supresiones/Inserciones por Lote**, **Máximo de Supresiones por Sentencia** | Cuántas filas se borran/insertan en cada llamada a la BBDD (ajuste de rendimiento). |
| **Reintento Máximo Antes de Fallo de Log de Transacciones** / **…Antes de Devolución de Excepción de Transacción** / **Intervalo de reintentos** | Cuánto tiempo sigue intentándolo el servidor si la BBDD del TLOG falla, y cada cuánto reintenta, antes de rendirse. |

### 2.11.3 Servicios › **Almacén por Defecto**

Cada servidor tiene un **almacén de archivos por defecto** (en `data/store/default`) donde guarda datos persistentes: TLOG, mensajes JMS si no se configura otro almacén, temporizadores…

| Campo | Qué es y para qué sirve |
|---|---|
| **Directorio** | Carpeta del almacén. Para alta disponibilidad suele ponerse en un **disco compartido**. |
| **Política de Escritura Síncrona** | Cómo se escribe en disco: `Direct-Write` (seguro y rápido, por defecto), `Direct-Write-With-Cache` (aún más rápido, usa una caché local), `Cache-Flush` (seguro pero más lento) o `Disabled` (muy rápido pero **puede perder datos** si se cae el equipo). |
| **Directorio de Caché** | Carpeta local de la caché cuando se usa `Direct-Write-With-Cache`. |
| **Tamaño Mínimo / Máximo del Buffer de Ventana**, **Tamaño de Buffer de E/S**, **Tamaño del Bloque** | Ajustes finos de rendimiento de lectura/escritura. Dejar por defecto salvo indicación. |
| **Tamaño Máximo de Archivo** | Tamaño máximo de cada fichero del almacén; si crece más, se crean más ficheros. |
| **Tamaño Inicial** | Espacio en disco que se reserva de antemano al arrancar. |
| **Activar Bloqueo de Archivo** | Bloquea los ficheros para que **dos servidores no usen el mismo almacén a la vez** (evita corrupción). Dejar activado. |

### 2.11.4 Servicios › **XML**

| Campo | Qué es y para qué sirve |
|---|---|
| **Registro XML** | Configuración de qué procesadores XML usan las aplicaciones de este servidor (se definen en Servicios › Registros XML). |
| **Caché de Entidad XML** | Caché de ficheros externos (esquemas, DTD) que se descargan al procesar XML. |

---

## 2.12 Pestaña **Avanzado**

Ajustes finos. Siete subpestañas.

### 2.12.1 Avanzado › **Despliegue**

| Campo | Qué es y para qué sirve |
|---|---|
| **Modo de Almacenamiento en Zona Intermedia** | Cómo llegan las aplicaciones a este servidor al desplegarlas: `stage` (el AdminServer **copia** la aplicación al servidor), `nostage` (el servidor la lee de una **ruta compartida**, no se copia) o `external_stage` (la copia la hace el administrador a mano). |
| **Nombre de Directorio de Almacenamiento en Zona Intermedia** | Carpeta del servidor gestionado donde se reciben las copias (modo `stage`). |
| **Nombre de Directorio de Carga** | Carpeta del AdminServer donde se guardan los ficheros que se **suben** desde la consola. |

### 2.12.2 Avanzado › **Archivo de diagnóstico**

Dónde guarda el sistema de diagnóstico (WLDF) las métricas y eventos que recoge.

| Campo | Qué es y para qué sirve |
|---|---|
| **Tipo** | Guardar el histórico en **ficheros** (por defecto) o en una **base de datos** (JDBC). |
| **Retirada de Datos Activada** | Activa el **borrado automático** de datos antiguos según políticas (evita que crezca sin fin). |
| **Directorio** | Carpeta del almacén de diagnóstico (por defecto `data/store/diagnostics`). |
| **Origen de Datos JDBC** / **Nombre de esquema** | Si se guarda en BBDD: qué conexión y qué esquema. |
| **Bloqueo de Archivo de Almacenamiento de Diagnóstico Activado** | Impide que dos procesos usen el mismo almacén. |
| **Tamaño Preferido del Almacén** / **Período de Comprobación del Tamaño de Almacén** | Tamaño objetivo en MB y cada cuántas horas se comprueba; si se pasa, se borran datos antiguos. |
| **Tamaño de Buffer Mínimo/Máximo de Ventana**, **Tamaño de Buffer de E/S**, **Tamaño Máximo de Archivo**, **Tamaño de Bloque** (del almacén de diagnóstico) | Ajustes de rendimiento del almacén, como en el almacén por defecto. |
| **Visualización de thread de parada activada** | Cuando se detecta un **hilo atascado** (*stuck thread*), WebLogic genera automáticamente información para diagnosticarlo. |
| **Notificación de imagen de diagnóstico de thread de parada activada** | Además, genera una **imagen de diagnóstico** (un zip con el estado completo del servidor). |
| **Acción de volcado de thread de parada activada** | Hace **volcados de hilos** (*thread dumps*: «fotos» de qué estaba haciendo cada hilo). |
| **Recuento de acción de volcado de thread de parada** / **Segundos de retraso…** | Cuántos volcados se hacen y con qué separación (varios seguidos permiten ver si el hilo avanza). |

### 2.12.3 Avanzado › **Ajuste**

Rendimiento de red e hilos.

| Campo | Qué es y para qué sirve |
|---|---|
| **Activar E/S Nativa** | Usa librerías nativas del sistema operativo para la red. Más rendimiento. Dejar activado. |
| **Lectores de Socket JavaSocketMuxer** | % de hilos dedicados a leer de la red (solo si no hay E/S nativa). |
| **Activar Escrituras Recopiladas** / **Activar Lecturas Dispersas** | Optimizaciones de red para entornos de mucho tráfico (Exalogic). |
| **Máximo de Sockets Abiertos** | Número máximo de conexiones abiertas a la vez. Al llegar al límite, deja de aceptar nuevas. `-1` = sin límite. |
| **Intervalo de Temporizador de Thread de Parada** | Cada cuántos segundos WebLogic revisa los hilos en busca de **hilos atascados** (*stuck threads*: hilos que llevan demasiado tiempo con la misma petición). |
| **Aceptar Atrasos** | Cuántas conexiones nuevas pueden esperar en cola a ser aceptadas. Si los clientes reciben «conexión rechazada» en picos, se sube. |
| **Timeout de Conexión** | Segundos máximos para establecer una conexión entrante nueva. |
| **Inversión de DNS Permitida** | Si el servidor puede averiguar el **nombre** de una IP (consulta DNS inversa). Puede ralentizar si el DNS va lento. |
| **Tamaño Mínimo / Máximo del Pool de Threads con Ajuste Automático** | Límites del **pool de hilos autoajustable**: WebLogic crea o elimina hilos según la carga entre estos dos valores. |
| **Independencia de Servidor Gestionado Activada** (*MSI*) | Permite que un servidor gestionado **arranque aunque el AdminServer esté caído**, usando su copia local de la configuración. Muy recomendable. |
| **Duración de Período** / **Períodos Inactivos hasta Timeout** / **Períodos Inactivos hasta Timeout de DGC** | Latidos (*heartbeats*) entre servidores: cada cuánto se envían y cuántos perdidos hacen falta para dar por caído al otro. |
| **Clase de Multiplexor** | Componente que gestiona las conexiones de red. Por defecto el moderno (NIO). No tocar. |
| **Usar Cola Simultánea para Gestor de Solicitud** | Optimización interna de la cola de peticiones en máquinas con muchos núcleos. |

### 2.12.4 Avanzado › **Sobrecarga**

Qué hace el servidor cuando va **al límite**.

| Campo | Qué es y para qué sirve |
|---|---|
| **Capacidad Compartida de los Gestores de Trabajos** | Número máximo de peticiones (en cola + en ejecución) que admite el servidor. Por encima, **rechaza** las nuevas (mejor rechazar que caerse). |
| **Umbral Inferior de Porcentaje de Memoria Libre** | Si la memoria libre baja de este %, el servidor se considera **sobrecargado** y empieza a rechazar trabajo. |
| **Umbral Superior de Porcentaje de Memoria Libre** | Cuando la memoria libre vuelve a superar este %, sale del estado de sobrecarga. |
| **Acción de Fallo** | Qué hacer si el servidor pasa a estado **FAILED** (fallo grave detectado): nada, o **forzar su parada** (para que Node Manager lo reinicie limpio). |
| **Acción de Pánico** | Qué hacer ante un error irrecuperable como **quedarse sin memoria** (*OutOfMemoryError*): nada, o **salir del proceso** (recomendado, para reiniciar limpio). |

### 2.12.5 Avanzado › **Simultaneidad**

Igual que Dominio › Simultaneidad, pero para este servidor: **Máximo de Threads Nuevos Simultáneos** y **Máximo de Solicitudes Largas Simultáneas**.

### 2.12.6 Avanzado › **Coherence**

**Coherence** es la caché distribuida en memoria de Oracle (comparte datos entre servidores). Solo si se usa.

| Campo | Qué es y para qué sirve |
|---|---|
| **Recurso de sistema de cluster de Coherence** | Cluster de Coherence al que se une este servidor. |
| **Dirección / Puerto de Recepción de Unicast** | IP y puerto por los que habla Coherence. `0` = puerto automático. |
| **Intentos de ajuste automático de puerto de unidifusión** | Si el puerto está ocupado, cuántos puertos siguientes prueba. |
| **Almacenamiento Local Activado** | Si este servidor **guarda datos** de la caché (o solo los consulta). |
| **Almacenamiento Local / Federado de Web de Coherencia Activado** | Lo mismo para la caché de sesiones web (Coherence*Web) local o entre CPD. |
| **Nombre de sitio** / **Nombre de Rack** / **Nombre del rol** | Ubicación física y función del servidor; Coherence las usa para **no guardar el dato y su copia en el mismo rack o CPD**. |

### 2.12.7 Avanzado › **Gestor de Nodos**

Cómo arranca **Node Manager** este servidor (la «línea de comandos» de arranque).

| Campo | Qué es y para qué sirve |
|---|---|
| **Directorio Raíz de Java** | Carpeta de Java (JDK) a usar, p. ej. `/u01/jdk21`. |
| **Proveedor de Java** | Fabricante de Java (Oracle, etc.). |
| **Directorio Raíz** | Carpeta de trabajo del servidor (por defecto el directorio del dominio). |
| **Ruta de clase** | *Classpath*: librerías adicionales a cargar al arrancar. |
| **Argumentos** | **Opciones de la JVM**: aquí se pone, por ejemplo, la memoria: `-Xms2g -Xmx2g`, o propiedades `-Dalgo=valor`. ⭐ Es uno de los campos más usados. |
| **Archivo de Política de Seguridad** | Fichero de permisos de Java (solo si se usa el Java Security Manager). |
| **Nombre de usuario** / **Contraseña** | Credenciales con las que el servidor arrancado por Node Manager se identifica ante el dominio. |

### 2.12.8 Avanzado › **Iniciar/Parar**

| Campo | Qué es y para qué sirve |
|---|---|
| **Ignorar Sesiones Durante el Cierre** | En un apagado ordenado, no esperar a que terminen las sesiones de usuario (cierra ya). |
| **Timeout de Cierre Normal** | Segundos máximos de apagado ordenado; pasado ese tiempo se fuerza. `0` = espera indefinida. |
| **Timeout de Inicio** | Segundos máximos de arranque; si no termina, se fuerza la parada. `0` = sin límite. |
| **Timeout de Ciclo de Vida del Servidor** | Segundos máximos de un apagado forzado antes de matar el proceso. |

---

## 2.13 Pestaña **Con referencia de**

Pestaña informativa (solo lectura): lista **qué otros elementos de la configuración apuntan a este servidor** (por ejemplo, aplicaciones o recursos que lo tienen como destino). Columnas: **Nombre**, **Tipo**, **Propiedades** (qué campo hace la referencia) y **Ruta** (dónde está en el árbol). Muy útil **antes de borrar** algo, para saber qué se rompería.

> 💡 Esta pestaña existe en casi todas las pantallas de objetos (clusters, máquinas, etc.) y funciona igual.

---
## 2.14 Subnodos de cada servidor (en el árbol)

Al desplegar un servidor en el árbol (p. ej. `servidor1`) aparecen siete subnodos. Los marcados con 🗂️ son **listas** (tabla + botón **Nuevo**); los marcados con 📄 son **formularios**.

> ℹ️ En el dominio de clase las listas están vacías. Al pulsar **Nuevo** el asistente solo pide el **Nombre**; el formulario completo aparece después de crear el elemento. Por eso, en esas listas se explican las columnas y para qué sirve cada elemento, y no cada campo del formulario.

### 2.14.1 🗂️ Canales (canales de red)

**Qué es:** un **canal de red** es una «puerta de entrada» **extra** al servidor, con su propia IP, puerto y protocolo. Además del puerto normal (7001) y el SSL (7002), se pueden crear canales para:

- separar el tráfico (p. ej. un canal solo para administración, otro para clientes externos y otro para la réplica del cluster);
- escuchar en una tarjeta de red concreta;
- publicar una dirección y un puerto externos distintos de los internos (NAT, Kubernetes…).

| Columna | Significado |
|---|---|
| **Nombre** | Nombre del canal (p. ej. `CanalExterno`). |
| **Protocolo** | `t3`, `t3s`, `http`, `https`, `iiop`, `iiops`, `admin` (canal de administración, siempre cifrado), `cluster-broadcast`, etc. |
| **Activado** | Si el canal está en uso. |
| **Dirección de Recepción** / **Puerto de Recepción** | IP y puerto en los que escucha el canal. |
| **Dirección de Recepción Externa** / **Puerto de Recepción Externo** | IP y puerto **públicos** que se comunican a los clientes cuando hay NAT o proxy en medio. |

Dentro de un canal ya creado se ajustan, entre otros: si permite HTTP además del protocolo principal, los *timeouts* de mensajes y de conexión inactiva, el tamaño máximo de mensaje, si se exige SSL bidireccional y si el canal está reservado para el tráfico de salida.

### 2.14.2 🗂️ Almacenes lógicos de servicios web

**Qué es:** «almacenes» con nombre que usan los **servicios web SOAP avanzados** (mensajería fiable, peticiones asíncronas, conversaciones) para guardar su estado y enlazar con las colas de mensajería. Solo se usan si las aplicaciones tienen servicios web de este tipo.

| Columna | Significado |
|---|---|
| **Nombre de Almacén Lógico** | Nombre del almacén. |
| **Estrategia de Persistencia** | Dónde se guarda el estado: solo en memoria local o en un almacén persistente (sobrevive a reinicios). |
| **Nombre de JNDI de cola de almacenamiento en buffer de solicitud / de respuesta** | Colas JMS donde se guardan peticiones y respuestas pendientes. |
| **Intervalo de Limpiador** | Cada cuánto se borran los datos caducados. |
| **Duración de Objeto Máxima por Defecto** | Tiempo máximo que se guarda un dato antes de considerarlo caducado. |

### 2.14.3 📄 Disparador de fallo de servidor

Define cuándo un servidor debe considerarse **en fallo** por **hilos atascados** (*stuck threads*).

| Campo | Qué es y para qué sirve |
|---|---|
| **Tiempo Máximo de Thread de Parada** | Segundos que un hilo puede estar trabajando sin parar en la misma petición antes de marcarlo como **atascado** (por defecto 600 s = 10 min). |
| **Recuento de Threads de Parada** | Número de hilos atascados que, al alcanzarse, pasan el servidor al estado **FAILED**. Junto con la «Acción de Fallo» (Avanzado › Sobrecarga), permite que el servidor se pare y Node Manager lo reinicie solo. |
| **Volcado de instantánea en interbloqueo** | Genera automáticamente un **volcado de memoria** (*heap dump*) si se detecta un bloqueo mutuo entre hilos (*deadlock*). |
| **Volcado de instantánea en máximo de thread de parada** | Genera un volcado de memoria al alcanzar el número máximo de hilos atascados. Muy útil para que desarrollo analice después qué pasó. ⚠️ Los volcados ocupan tanto como la memoria del servidor. |

### 2.14.4 📄 Destino Migrable de JTA

Configura la **migración del servicio de transacciones** de este servidor: si el servidor cae, otro servidor del cluster puede «adoptar» su log de transacciones y terminar las transacciones que quedaron a medias.

| Campo | Qué es y para qué sirve |
|---|---|
| **Nombre** | Nombre del destino migrable (lo pone WebLogic). |
| **Política de Migración de JTA** | `Manual` (la migración la lanza un administrador), `failure-recovery` (automática si el servidor cae) o `shutdown-recovery` (también al apagarlo ordenadamente). |
| **Ruta de Acceso de Script Previo a la Migración** | Script que se ejecuta **antes** de mover el servicio (p. ej. montar el disco compartido en la nueva máquina). |
| **Ruta de Acceso de Script Posterior a la Migración** | Script que se ejecuta **después** de desactivar el servicio en el servidor original (p. ej. desmontar el disco). |
| **El Fallo del Script Posterior a la Migración Cancela la Migración Automática** | Si el script posterior falla, se cancela la migración automática (para evitar que dos servidores usen el mismo log a la vez). |
| **Permitir Ejecutar el Script Posterior a la Migración en Otra Máquina** | Si el script posterior puede lanzarse desde otra máquina (por ejemplo, si la original no responde). |
| **Activar Comprobación de Propiedad Estricta** | Más rigor al devolver el servicio a su servidor original (*failback*). |
| **Servidores Candidatos Restringidos** | Qué servidores del cluster pueden hacerse cargo del servicio. Vacío = cualquiera del cluster. |

### 2.14.5 📄 Puntuación de estado

Igual que Dominio › Puntuación de estado (apartado 1.7), pero solo para este servidor: **Puntuación de estado activada**, **Nombre de clase de plugin** y **Calcular segundos de intervalo**.

### 2.14.6 🗂️ Colas de ejecución

**Qué es:** el sistema **antiguo** (anterior a WebLogic 9) para repartir hilos: colas fijas con un número fijo de hilos. Hoy se usa el pool autoajustable con **Gestores de Trabajos** (bloque Programación). Solo existe por **compatibilidad** y está desactivado por defecto.

| Columna | Significado |
|---|---|
| **Nombre** | Nombre de la cola. |
| **Longitud de la Cola** | Peticiones máximas en espera. |
| **Recuento de threads** | Hilos asignados a la cola. |
| **Incremento de Threads** | Hilos que se añaden cuando la cola se llena. |
| **Máximo / Mínimo de Threads** | Límites de hilos. |
| **Porcentaje de Umbral de Longitud de Cola** | % de llenado a partir del cual se considera la cola sobrecargada. |

### 2.14.7 🗂️ RMI Forwardings

**Qué es:** función para **transacciones entre dominios desplegados en Kubernetes** (con *WebLogic Kubernetes Operator*), donde los servidores de un dominio no pueden conectarse directamente a cada servidor del otro. Los mensajes destinados a servidores cuyo nombre de máquina empieza por el **Nombre** del elemento se envían a la **URL** configurada, que los reenvía dentro del dominio de destino.

| Columna | Significado |
|---|---|
| **Nombre** | Prefijo del nombre de máquina de destino. |
| **URL** | Dirección a la que se reenvían esos mensajes. |

> El nodo **RMI Forwardings** aparece también directamente bajo *Entorno* (nivel de dominio) con el mismo significado.

---
# 3. Entorno › Clusters

## 3.1 La lista de clusters

Un **cluster** es un grupo de servidores gestionados que trabajan **como si fueran uno**: se reparten la carga (escalabilidad) y, si uno cae, los demás siguen atendiendo y conservan las sesiones de usuario (alta disponibilidad).

| Columna | Significado |
|---|---|
| **Nombre** | Nombre del cluster (aquí `cluster1`). |
| **Dirección de cluster** | Dirección con la que los clientes se conectan «al cluster» (lista de servidores o nombre DNS). |
| **Modo de Mensajes de Cluster** | Cómo se comunican los miembros: **unidifusión** (*unicast*, lo recomendado) o **multidifusión** (*multicast*). |
| **Base de Migración** | Mecanismo para coordinar la migración automática: **base de datos** o **consenso**. |
| **Algoritmo de Carga por Defecto** | Cómo se reparte la carga: **asignación en rueda** (*round-robin*), por peso, aleatoria… |
| **Tipo de Replicación Cruzada entre Clusters** | Si se replican sesiones a otro cluster (otro CPD). |
| **Canal de Difusión de Cluster** | Canal de red usado para la comunicación del cluster. |
| **Servidores** | Miembros (aquí `servidor1, servidor2`). |

Al abrir un cluster aparecen estas pestañas: General · Estado · HTTP · JTA · Migración (2 subpestañas) · Sobrecarga · Replicación · Programador · Dinámico · Servidores · Mensajes · Coherence · Con referencia de.

---

## 3.2 Pestaña **General**

| Campo | Qué es y para qué sirve |
|---|---|
| **Nombre** | Nombre del cluster. |
| **Algoritmo de Carga por Defecto** | Reparto de carga entre servidores para las llamadas remotas (EJB/RMI/JMS): `round-robin` (por turnos), `weight-based` (según el **peso** de cada servidor), `random` (aleatorio) y variantes `-affinity` (intentan reutilizar el servidor al que el cliente ya está conectado). *Ojo:* el reparto de peticiones **web** lo hace el balanceador o el plugin, no este campo. |
| **Dirección de cluster** | Dirección que usan los clientes para conectarse al cluster, p. ej. `srv1:8001,srv2:8001` o un nombre DNS que resuelva a todos. Si se deja vacía, WebLogic la genera. |
| **Número de Servidores en Dirección de Cluster** | Cuántos servidores incluir en la dirección generada automáticamente. |
| **Activar Afinidad de Transacción** | Las peticiones de una transacción se envían preferentemente a servidores que ya participan en ella (menos tráfico entre servidores). |
| **Activar Activación Sencilla Concurrente** | Permite arrancar o reiniciar varios **servicios singleton** (servicios que solo deben estar activos en un servidor a la vez) en paralelo. |
| **Plugin de WebLogic Activado** | Indica que el cluster recibe peticiones a través de un plugin de proxy (Apache/OHS) y debe fiarse de sus cabeceras (IP real del cliente). |
| **Umbral de Duración de Servicio** | Segundos de diferencia para decidir cuál de dos servicios singleton en conflicto es «el más antiguo» (el que se queda). |
| **Timeout de Respuesta de Solicitud de Activación de Servicio** | Tiempo que esperan los servicios la respuesta de los demás miembros al activarse. |
| **Timeout de Calentamiento de Miembros** | Segundos que un servidor, al arrancar, espera para «presentarse» y sincronizarse con el resto del cluster. |

## 3.3 Pestaña **Estado**

Vigilancia de los miembros (sobre todo para la migración automática).

| Campo | Qué es y para qué sirve |
|---|---|
| **Intervalo de Comprobación de Estado del Enlace de Comunicación entre Clusters** | Si se cae el enlace con otro cluster (otro CPD), cada cuánto se comprueba si ha vuelto. |
| **Intervalo de Comprobación de Estado** | Cada cuántos ms los servidores migrables y el «maestro del cluster» demuestran que siguen vivos. |
| **Períodos de Comprobación de Estado hasta Delimitación** | Cuántas comprobaciones fallidas se toleran antes de dar a un servidor por caído. |
| **Período de Gracia de Delimitación** | Tiempo extra que se espera antes de empezar a migrar un servidor que parece caído (evita migraciones por un fallo momentáneo). |

## 3.4 Pestaña **HTTP**

| Campo | Qué es y para qué sirve |
|---|---|
| **Host de Frontend** / **Puerto HTTP de Frontend** / **Puerto HTTPS de Frontend** | Nombre y puertos **públicos** del balanceador que hay delante del cluster. WebLogic los usa al generar redirecciones, para que el navegador vuelva siempre al balanceador y no a un servidor concreto. |

## 3.5 Pestaña **JTA**

Comportamiento de las **transacciones** en los servidores del cluster. Una transacción garantiza que un conjunto de operaciones (p. ej. «cobrar» + «enviar pedido») se hacen **todas o ninguna**. Cuando intervienen varios sistemas (dos BBDD, una BBDD y una cola…) se usa la **confirmación en dos fases (2PC)**.

| Campo | Qué es y para qué sirve |
|---|---|
| **Segundos de Timeout** | Tiempo máximo que puede durar una transacción en su primera fase; si se pasa, se deshace (*rollback*). Por defecto 30 s. |
| **Segundos de Timeout de Abandono** | Tiempo que el gestor sigue intentando completar la segunda fase de una transacción antes de abandonarla. |
| **Límite de Iteración Antes de Terminación** | Máximo de rondas de un paso interno de preparación antes de confirmar. |
| **Máximo de Transacciones** | Transacciones simultáneas máximas por servidor. |
| **Estadísticas de Máximo de Nombres Únicos** | Para cuántos «nombres de transacción» distintos se guardan estadísticas. |
| **Segundos de Intervalo de Punto de Control** | Cada cuánto se crea un nuevo fichero de log de transacciones y se limpian los antiguos. |
| **Escribir logs de recuperación cuando los determinantes estén configurados** / **Determinantes** | Optimizaciones avanzadas de recuperación de transacciones dudosas. |
| **Olvidar Heurísticas** | Limpia automáticamente transacciones que acabaron de forma «heurística» (un recurso decidió por su cuenta). |
| **Período de Gracia para Anular Registro de Recurso** | Tiempo que se espera a que terminen las transacciones de un recurso (p. ej. una BBDD) antes de quitarlo. |
| **Ejecutar Llamadas de XA en Paralelo** | Habla con los distintos recursos a la vez en lugar de uno tras otro (más rápido). |
| **Activar Confirmación de Dos Fases** | Usar el protocolo de dos fases cuando hay varios recursos. |
| **Activar Transacciones Totalmente Acopladas** | Integración completa entre ramas de una misma transacción que pasan por distintos sistemas. |
| **Activar Recuperación de Todo el Cluster** | La recuperación de transacciones se coordina a nivel de todo el cluster. |
| **Modo de Interoperabilidad de Seguridad** | Seguridad de las llamadas de transacciones entre servidores: `default`, `performance` o `compatibility`. |
| **Timeout de Finalización** | Tiempo máximo esperando a que todos los recursos confirmen el resultado. |
| **Duración Máxima de Llamadas XA** | Si una llamada a un recurso tarda más de esto (ms), se considera que el recurso está **en mal estado**. |
| **Duración Máxima de Recurso XA No Disponible** | Tiempo que un recurso marcado como en mal estado se evita antes de volver a probarlo. |
| **Máximo de Solicitudes de Recursos en un Servidor** | Peticiones simultáneas máximas a recursos por servidor. |

## 3.6 Pestaña **Migración**

### 3.6.1 Migración › **General**

| Campo | Qué es y para qué sirve |
|---|---|
| **Base de Migración** | Cómo saben los servidores quién está vivo para decidir migraciones: **Base de datos** (usan una tabla en una BBDD de alta disponibilidad) o **Consenso** (se ponen de acuerdo entre ellos a través de Node Manager, sin BBDD). |
| **Origen de Datos para Migración Automática** | Con base de datos: qué conexión se usa. |
| **Nombre de Tabla de Migración Automática** | Tabla de «arrendamientos» (*leasing*), por defecto `ACTIVE`. |
| **Archivo DDL de creación de tabla…** / **Política de creación de tabla…** | Script para crear esa tabla y si WebLogic la crea automáticamente. |
| **Detector de Muerte de Miembros Activado** | Acelera la detección de servidores caídos (migración más rápida). |
| **Timeout de Detección de Miembros** | Tiempo que un servidor espera al arrancar para descubrir al resto. |
| **Intentos Adicionales de Migración** / **Tiempo de Pausa entre Intentos de Migración** | Si un servidor no logra arrancar en ninguna máquina candidata, cuántas rondas más se intentan y cuánto se espera entre ellas. |
| **Períodos de retraso para nuevo equilibrio** | Cuánto se espera antes de redistribuir las instancias de JMS cuando un servidor vuelve. |

### 3.6.2 Migración › **Candidatos**

| Campo | Qué es y para qué sirve |
|---|---|
| **Máquinas Candidatas para Servidores Migrables** | Lista **ordenada** de máquinas donde Node Manager puede volver a arrancar un servidor caído. |

## 3.7 Pestaña **Sobrecarga**

Los mismos campos que en el servidor (2.12.4), aplicados a todos los miembros del cluster: **Capacidad Compartida de los Gestores de Trabajos**, **Umbral Superior/Inferior de Porcentaje de Memoria Libre**, **Acción de Fallo** y **Acción de Pánico**.

## 3.8 Pestaña **Replicación**

Cómo se **copian las sesiones** de usuario entre servidores (para que, si un servidor cae, el usuario no pierda su carrito, su login, etc.), incluso entre CPD.

| Campo | Qué es y para qué sirve |
|---|---|
| **Tipo de Replicación Cruzada entre Clusters** | Copia de sesiones a otro cluster (otro CPD): `none`, `man` (red metropolitana, en tiempo real) o `wan` (red amplia, mediante base de datos). |
| **Dirección de Cluster Remoto** | Dirección del cluster «gemelo» en el otro CPD. |
| **Canal de Replicación** | Canal de red dedicado a la copia de sesiones (separa ese tráfico del de usuarios). |
| **Origen de Datos para Persistencia de Sesión** | En réplica WAN: BBDD donde se vuelcan las sesiones. |
| **Mantener sesiones al cerrar** | Al apagar servidores, conservar las sesiones aunque no se hayan actualizado. |
| **Replicación Bidireccional Segura** | Cifrar el tráfico de réplica de sesiones (usa el canal de replicación con SSL). |
| **Intervalo de Vaciado de Sesión** / **Umbral de Vaciado de Sesión** | En réplica WAN: cada cuántos segundos, o al acumular cuántas sesiones, se envían al otro CPD. |
| **Intervalo de Comprobación de Estado del Enlace…** | Cada cuánto se comprueba el enlace con el otro cluster. |
| **Timeout de Solicitud de Consulta de Estado de Sesión** / **Activar Protocolo de Consulta de Estado de Sesión** | Si se pierde el servidor principal y la copia de una sesión, preguntar al resto del cluster si alguien la tiene. |
| **Activar Timeout de Replicación** / **Timeout de replicación (ms)** | Poner un tiempo máximo a cada operación de copia de sesión. |
| **Activar RMI Unidireccional para Replicación** | Optimización: enviar las copias sin esperar respuesta (requiere puertos de replicación). |
| **Activar Anulación de Serialización de Sesión Lenta** | Optimización: la copia de seguridad no «desempaqueta» la sesión hasta que la necesita (Exalogic). |
| **Máximo de intentos de selección secundaria** | Cuántas veces intenta elegir un servidor válido donde guardar la copia. |

## 3.9 Pestaña **Programador**

El **planificador de trabajos** permite a las aplicaciones programar tareas (temporizadores) que sobreviven a reinicios y se reparten por el cluster.

| Campo | Qué es y para qué sirve |
|---|---|
| **Origen de Datos para Planificador de Trabajos** | Base de datos donde se guardan las tareas programadas. |
| **Nombre de Tabla del Planificador de Trabajos** | Tabla donde se guardan (por defecto `WEBLOGIC_TIMERS`). |

## 3.10 Pestaña **Dinámico**

Un **cluster dinámico** no tiene servidores definidos uno a uno: se basa en una **plantilla de servidor** y WebLogic genera N servidores iguales (`dyn-server-1`, `dyn-server-2`…). Ideal para escalar rápidamente.

| Campo | Qué es y para qué sirve |
|---|---|
| **Plantilla de Servidor** | Plantilla de la que heredan todos los servidores dinámicos. |
| **Prefijo de Nombre de Servidor** | Prefijo del nombre de los servidores generados (p. ej. `dyn-server-`). |
| **Nombre de servidor al iniciar el índice** | Número por el que empieza la numeración (1, 0…). |
| **Tamaño de Cluster Dinámico** | Cuántos servidores dinámicos se crean. |
| **Tamaño Máximo / Mínimo de Cluster Dinámico** | Límites para el escalado automático (elasticidad). |
| **Período de Enfriamiento de Cluster Dinámico en Segundos** | Tiempo de espera entre dos operaciones de escalado (evita subir y bajar continuamente). |
| **Timeout de Cierre de Cluster Dinámico en Segundos** | Tiempo máximo para parar un servidor al reducir; después se fuerza. |
| **Activar Ignorar Sesiones durante Cierre** / **Activar Espera para Todas las Sesiones durante el Cierre** | Al reducir, si se ignoran las sesiones activas o se espera a que terminen todas. |
| **Activar Puertos de Recepción Calculados** | Los puertos de cada servidor se calculan automáticamente (puerto base de la plantilla + número del servidor) para no chocar en la misma máquina. |
| **Activar Asociaciones de Máquinas Calculadas** | Asigna automáticamente cada servidor dinámico a una máquina. |
| **Expresión de Coincidencia de Nombre de Máquina** / **Tipo de Coincidencia de Máquina** / **Expresión de Coincidencia de Máquina** | Qué máquinas se usan para esa asignación, por nombre (p. ej. `maquina-*`) o por etiqueta. |

## 3.11 Pestaña **Servidores**

| Campo | Qué es y para qué sirve |
|---|---|
| **Servidor** | Lista de servidores configurados que pertenecen al cluster. (Para añadir uno, se asigna el cluster desde la pestaña General del servidor.) |

## 3.12 Pestaña **Mensajes**

Cómo se comunican los miembros del cluster entre sí (latidos, anuncios de servicios…).

| Campo | Qué es y para qué sirve |
|---|---|
| **Modo de Mensajes de Cluster** | **Unicast** (unidifusión, recomendado y por defecto; funciona en cualquier red) o **Multicast** (multidifusión; antiguo, requiere que la red lo permita). |
| **Canal de Difusión de Cluster** | Canal de red para la comunicación del cluster (en unicast). |
| **Secure Cluster Broadcast Enabled** | Cifrar los mensajes internos del cluster. |
| **Dirección de multidifusión** / **Puerto de multidifusión** | (Solo multicast) Dirección del grupo (`224.0.0.0`–`239.255.255.255`) y puerto. Cada cluster de la red debe usar una combinación distinta. |
| **Retraso de Envío de Multidifusión** | (Solo multicast) Pausa entre fragmentos para no saturar la red. |
| **TTL de Multidifusión** | (Solo multicast) Cuántos «saltos» de red puede dar el mensaje (1 = misma subred). |
| **Tamaño del Buffer de Multidifusión** | (Solo multicast) Memoria de envío/recepción. |
| **Períodos Inactivos hasta Timeout** | Latidos perdidos tras los que un miembro se da por caído. |
| **Cifrado de Datos de Multidifusión** | (Solo multicast) Cifrar los datos de los mensajes. |

## 3.13 Pestaña **Coherence**

| Campo | Qué es y para qué sirve |
|---|---|
| **Recurso de sistema de cluster de Coherence** | Cluster de Coherence (caché distribuida) asociado a este cluster de WebLogic. |
| **Almacenamiento Local Activado** | Si los servidores del cluster **guardan datos** de la caché. |
| **Almacenamiento Local / Federado de Web de Coherencia Activado** | Lo mismo para la caché de sesiones web (Coherence*Web), local o entre CPD. |

## 3.14 Subnodo **Disparador de fallo de servidor** del cluster

Bajo cada cluster cuelga un **Disparador de fallo de servidor** con los mismos campos que el del servidor (2.14.3): tiempo máximo y número de **hilos atascados** que hacen que un servidor pase a estado FAILED, y volcados de memoria automáticos. Aquí se aplica a **todos los miembros** del cluster.

---
# 4. Entorno › Plantillas de Servidor

**Qué es:** una **plantilla de servidor** reúne valores de configuración comunes (puertos, logs, SSL, opciones de arranque…) que **heredan varios servidores**. Se usa sobre todo con **clusters dinámicos**: todos los servidores dinámicos se generan a partir de una plantilla. También un servidor normal puede basarse en una plantilla (campo *Plantilla* de su pestaña General).

| Columna | Significado |
|---|---|
| **Nombre** | Nombre de la plantilla. |
| **Cluster** | Cluster (dinámico) que usa la plantilla. |
| **Máquina** | Máquina por defecto de los servidores generados. |
| **Puerto de Recepción** / **Puerto de Recepción SSL** | Puertos base. En clusters dinámicos con «puertos calculados», cada servidor suma su número a este puerto base. |

**Formulario de una plantilla:** una vez creada, tiene **prácticamente las mismas pestañas y campos que un servidor** (General, Protocolos, Cluster, Seguridad, Migración, Servicios web, Estado, Registro, Depurar, Servicios, Avanzado). Por eso basta con lo explicado en el apartado 2: lo que se ponga en la plantilla vale para todos los servidores que la usan.

> 💡 En este dominio no hay plantillas creadas (la tabla aparece vacía).

---

# 5. Entorno › Máquinas

## 5.1 La lista de máquinas

**Qué es:** una **máquina** es la representación lógica del **ordenador** (físico o virtual) que aloja uno o varios servidores. WebLogic la usa para dos cosas:

1. **Arrancar y parar servidores remotos** a través del **Node Manager** que corre en esa máquina.
2. **Proteger las sesiones**: al elegir dónde guardar la copia de una sesión, WebLogic intenta que esté **en otra máquina** distinta de la original (si cae la máquina, no se pierden ambas).

| Columna | Significado |
|---|---|
| **Nombre** | Nombre de la máquina (aquí `maquina-0` y `maquina-1`). |
| **Tipo** | `Máquina` (genérica) o `Máquina Unix` (añade opciones propias de Linux/Unix). |

Al abrir una máquina aparecen las pestañas **General**, **Gestor de Nodos** y **Con referencia de**. (Para asignar un servidor a una máquina se usa el campo *Máquina* de la pestaña General del servidor.)

## 5.2 Pestaña **General** (máquina Unix)

En Linux/Unix, solo el usuario *root* puede abrir puertos por debajo del 1024 (p. ej. 80 o 443). Estas opciones permiten arrancar como root para abrir el puerto y **luego «rebajarse» a un usuario sin privilegios** (más seguro).

| Campo | Qué es y para qué sirve |
|---|---|
| **Nombre** | Nombre de la máquina. |
| **UID Posterior a Enlace Activado** | Activa el cambio de usuario tras abrir los puertos. |
| **UID Posterior a Enlace** | Usuario Unix al que se cambia (p. ej. `oracle`). |
| **GID Posterior a Enlace Activado** | Activa el cambio de grupo tras abrir los puertos. |
| **GID Posterior a Enlace** | Grupo Unix al que se cambia. |

## 5.3 Pestaña **Gestor de Nodos**

Cómo contacta el AdminServer con el **Node Manager** de esta máquina.

| Campo | Qué es y para qué sirve |
|---|---|
| **Tipo** | Tipo de conexión: `SSL` (cifrada, recomendada), `Plain` (sin cifrar), `SSH` o `RSH` (lanza los comandos por consola remota, poco habitual). |
| **Dirección de Recepción** | Nombre o IP de la máquina donde escucha el Node Manager. |
| **Puerto de Recepción** | Puerto del Node Manager (por defecto **5556**). Debe coincidir con el `nodemanager.properties` de la máquina. |
| **Directorio Raíz del Gestor de Nodos** | Carpeta del Node Manager (solo para los tipos SSH/RSH). |
| **Comando del Shell** | Comando para conectarse en los tipos SSH/RSH. |
| **Depuración Activada** | Escribe en el log el detalle de la comunicación con el Node Manager. Útil cuando «no arranca el servidor desde la consola». |

---

# 6. Entorno › Destinos Migrables

## 6.1 La lista de destinos migrables

**Qué es:** algunos servicios **solo pueden estar activos en un servidor a la vez** dentro de un cluster (servidores JMS, agentes SAF, servicio de rutas, almacenes persistentes, servicio de transacciones…). Un **destino migrable** es un «contenedor» para esos servicios que puede **moverse de un servidor a otro** (manual o automáticamente) si su servidor cae. WebLogic crea uno por cada servidor del cluster: aquí `servidor1 (migratable)` y `servidor2 (migratable)`.

| Columna | Significado |
|---|---|
| **Nombre** | Nombre del destino migrable. |
| **Cluster** | Cluster en el que puede moverse. |
| **Servidor Preferido del Usuario** | Servidor donde «vive» normalmente. |
| **Política de Migración de Servicios** | Cómo se migra (ver abajo). |

## 6.2 Pestaña **General**

| Campo | Qué es y para qué sirve |
|---|---|
| **Nombre** | Nombre del destino migrable. |
| **Cluster** | Cluster al que pertenece. |
| **Política de Migración de Servicios** | `manual` (solo lo mueve un administrador; por defecto), `exactly-once` (los servicios deben estar **siempre** activos en algún servidor del cluster: si cae el suyo, se mueven a otro) o `failure-recovery` (se mueven si el servidor preferido falla, y vuelven cuando se recupera). |
| **Ruta de Acceso de Script Previo a la Migración** | Script a ejecutar **antes** de activar los servicios en el nuevo servidor (p. ej. montar un disco compartido). |
| **Ruta de Acceso de Script Posterior a la Migración** | Script a ejecutar **después** de desactivarlos en el servidor original (p. ej. desmontar el disco). |
| **El Fallo del Script Posterior a la Migración Cancela la Migración Automática** | Si el script posterior falla, se cancela la migración (evita que dos servidores usen los mismos ficheros). |
| **Permitir Ejecutar el Script Posterior a la Migración en Otra Máquina** | Permite lanzar el script posterior desde otra máquina si la original no responde. |
| **Reiniciar si Hay Fallos** | Si un servicio falla, **intentar reiniciarlo en el mismo servidor** antes de migrarlo. |
| **Segundos entre Reinicios** | Espera entre intentos de reinicio. |
| **Número de Intentos de Reinicio** | Intentos de reinicio antes de pasar a migrar el servicio. |

## 6.3 Pestaña **Migración**

| Campo | Qué es y para qué sirve |
|---|---|
| **Servidor Preferido del Usuario** | Servidor del cluster donde se prefiere que estén activos los servicios. |
| **Servidores Candidatos Restringidos** | Servidores que pueden hacer de **respaldo**. Vacío = cualquiera del cluster. |

---

# 7. Entorno › Hosts Virtuales

**Qué es:** un **host virtual** permite que un mismo servidor o cluster responda de forma distinta según el **nombre** con el que se le llama. Ejemplo: `www.tienda.com` y `intranet.empresa.com` apuntan por DNS a la misma IP, pero cada nombre sirve aplicaciones distintas, con su propio log de accesos.

| Columna | Significado |
|---|---|
| **Nombre** | Nombre del host virtual en WebLogic. |
| **Nombres de Host Virtuales** | Nombres DNS a los que responde (p. ej. `www.tienda.com`). |
| **Nombre de Punto de Acceso de Red** | Canal de red al que se asocia (alternativa a usar nombres): todo lo que entre por ese canal va a este host virtual. |
| **Host de Frontend** / **Puerto HTTP de Frontend** | Nombre y puerto públicos para las redirecciones (como en servidor/cluster). |
| **Archivo Log de Acceso HTTP Activado** / **Nombre de archivo log** | Log de accesos propio de este host virtual. |

**Formulario de un host virtual:** una vez creado, tiene los ajustes HTTP propios de un «servidor web» (como en Servidor › Protocolos › HTTP: *keep-alive*, *timeouts*, tamaños máximos, frontend…), su propio **log de accesos** (como en Servidor › Registro › HTTP) y sus **destinos** (servidores o clusters donde se activa). Luego, al desplegar una aplicación web, se le puede asignar como destino ese host virtual.

---

# 8. Entorno › Filtros de Log

**Qué es:** un **filtro de log** es una regla para **seleccionar mensajes** de log. Se crea aquí y después se usa en la pestaña *Registro* de cada servidor (campos «Filtro de archivo log», «Filtro de stdout», «Filtro de difusión de log de dominio») para decidir qué mensajes van a cada destino. Ejemplo típico: enviar al log del dominio **solo** los mensajes del subsistema JDBC con gravedad Error o superior.

| Columna | Significado |
|---|---|
| **Nombre** | Nombre del filtro. |
| **Expresión de Filtro** | Condición que deben cumplir los mensajes, con una sintaxis parecida a SQL. Ej.: `SEVERITY = 'Error' AND SUBSYSTEM = 'JDBC'`. Campos habituales: `SEVERITY`, `SUBSYSTEM`, `MSGID`, `SERVER`, `MACHINE`, `USERID`, `MESSAGE`. |

---

# 9. Entorno › Servicios Singleton

**Qué es:** un **servicio singleton** es un componente propio (programado por desarrollo) que debe estar activo **en un único servidor del cluster a la vez** (p. ej. un proceso que lanza una tarea nocturna y no debe ejecutarse dos veces). WebLogic se encarga de que siempre esté activo en uno y de **moverlo** si ese servidor cae.

| Columna | Significado |
|---|---|
| **Nombre** | Nombre del servicio. |
| **Nombre de clase** | Componente Java que implementa el servicio (lo proporciona desarrollo). |
| **Servidor Preferido del Usuario** | Servidor donde se prefiere que se ejecute. |
| **Todos los servidores candidatos** | Servidores donde puede ejecutarse si el preferido no está disponible. |

El formulario de cada servicio incluye además el **cluster** y opciones de migración (reintentos y scripts) como en los destinos migrables.

---

# 10. Entorno › Clases de inicio y Clases de cierre

**Qué son:** pequeños programas Java (hechos por desarrollo) que WebLogic **ejecuta automáticamente al arrancar** (clases de inicio) **o al apagar** (clases de cierre) un servidor. Ejemplos: precargar una caché al arrancar, avisar a un sistema externo al apagar. Los dos nodos muestran la misma tabla.

| Columna | Significado |
|---|---|
| **Nombre** | Nombre de la clase de inicio/cierre. |
| **Tipo** | Si es de inicio o de cierre. |
| **Nombre de clase** | Nombre completo del componente Java (p. ej. `com.empresa.arranque.Precarga`). Debe estar en el *classpath* del servidor. |
| **Orden de Despliegue** | Orden de ejecución respecto a otras clases y aplicaciones (número menor = antes). |
| **Argumentos** | Parámetros que se le pasan (formato `nombre=valor`). |
| **Destinos** | Servidores o clusters donde se ejecuta. |

En el formulario de una clase de inicio hay además opciones para decidir **cuándo** se ejecuta: antes de activar los orígenes de datos/aplicaciones, después de desplegar las aplicaciones, y si un fallo de la clase debe **abortar el arranque** del servidor.

---

# 11. Entorno › Clusters de Coherence

**Qué es:** **Coherence** es la caché distribuida en memoria de Oracle: reparte datos entre los servidores para que todos los vean rápidamente y sin depender de la base de datos. Aquí se define un **cluster de Coherence** y se asocia a servidores o clusters de WebLogic (que luego lo eligen en su pestaña *Coherence*).

| Columna | Significado |
|---|---|
| **Nombre** | Nombre del cluster de Coherence. |
| **Activado** | Si está en uso. |
| **Destinos** | Servidores/clusters de WebLogic que forman parte de él. |

El formulario de un cluster de Coherence incluye, entre otros: modo de comunicación (unicast/multicast), puertos y direcciones de escucha, fichero de configuración de cachés, seguridad, **persistencia** (copias de los datos de caché en disco) y **federación** (replicación de la caché entre CPD).

---

# 12. Entorno › RMI Forwardings

Mismo concepto que el subnodo del servidor (2.14.7), a nivel de dominio: reenvío de mensajes RMI para **transacciones entre dominios en Kubernetes**, donde los servidores no pueden conectarse directamente unos con otros.

| Columna | Significado |
|---|---|
| **Nombre** | Prefijo del nombre de máquina de destino al que se aplica. |
| **URL** | Dirección a la que se reenvían los mensajes. |

---

## Anexo: chuleta de «¿dónde se configura…?»

| Quiero… | Ir a… |
|---|---|
| Cambiar el puerto de un servidor | Servidores › *servidor* › General › Puerto de Recepción |
| Poner memoria a un servidor (`-Xmx`) | Servidores › *servidor* › Avanzado › Gestor de Nodos › Argumentos |
| Activar el log de accesos web | Servidores › *servidor* › Registro › HTTP |
| Que el log no llene el disco | Servidores › *servidor* › Registro › General (rotación y archivos a retener) |
| Poner certificados propios | Servidores › *servidor* › Seguridad › Almacén de claves y SSL |
| Separar tráfico de administración | Dominio › General › Activar Puerto de Administración (o un canal `admin` en Servidores › *servidor* › Canales) |
| Que un servidor se reinicie solo si cae | Servidores › *servidor* › Estado › Reinicio Automático (requiere Node Manager y máquina) |
| Arrancar servidores desde la consola | Máquinas › *máquina* › Gestor de Nodos + asignar la máquina en el servidor |
| Reaccionar a hilos atascados | Servidores › *servidor* › Disparador de fallo de servidor + Avanzado › Sobrecarga |
| Indicar la URL pública detrás de un balanceador | Clusters › *cluster* › HTTP (o Servidores › Protocolos › HTTP) |
| Usar unicast en el cluster | Clusters › *cluster* › Mensajes › Modo de Mensajes de Cluster |
| Desactivar páginas y cabeceras que dan pistas a atacantes | Dominio › Aplicación Web (X-Powered-By, TRACE) y Dominio › General (Página de Prueba de Servicio Web) |
| Ver avisos de seguridad del dominio | Dominio › Seguridad › Advertencias (y el enlace «Ver/refrescar informe» de la barra superior) |
