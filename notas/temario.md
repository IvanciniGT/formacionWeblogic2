# Oracle WebLogic Server 15.1.1 — Administración

## Datos del curso

| Dato       | Valor                                                    |
|------------|----------------------------------------------------------|
| Cliente    | TECNOFOR (propuesta PF-2026-10-TECNOFOR-01)              |
| Fechas     | Del lunes 14 al viernes 18 de diciembre de 2026          |
| Horario    | De 9:00 a 14:00 (el jueves 17, de 8:00 a 13:00)          |
| Duración   | 25 horas, en cinco sesiones de cinco horas               |
| Modalidad  | Remota y en directo                                      |
| Plataforma | Oracle WebLogic Server 15.1.1 sobre JDK 21               |

## Objeto de la formación

Formación en **Oracle WebLogic Server 15.1.1** orientada a la administración de
la plataforma, dirigida a perfiles de administración de sistemas y de
*middleware* responsables de la instalación, configuración, operación y
diagnóstico de entornos WebLogic.

La versión 15.1.1 es la *release* LTS publicada en octubre de 2025, con cinco
años de Premier Support y tres de Extended Support. Incorpora
Jakarta EE 9.1, JDK 17 y 21, y el cambio de espacio de nombres de `javax` a
`jakarta`, que condiciona tanto la administración como la actualización desde
versiones anteriores.

El curso cubre el ciclo completo de administración —desde la creación del
dominio hasta el clúster en producción, la seguridad y el diagnóstico— y cierra
con un módulo dedicado a la actualización desde 12.2.1 o 14.1.1 y al despliegue
sobre Kubernetes.

## Objetivos

Al finalizar la formación, los asistentes serán capaces de:

- Comprender la arquitectura de WebLogic Server 15.1.1: dominios, servidores de
  administración y gestionados, máquinas y clústeres.
- Instalar WebLogic Server y crear dominios adaptados a distintos escenarios.
- Administrar el dominio desde la consola, desde WLST y desde la línea de
  comandos.
- Configurar y gestionar Node Manager para el arranque y la supervisión de
  servidores.
- Desplegar y administrar aplicaciones y sus bibliotecas compartidas.
- Configurar orígenes de datos JDBC, *pools* de conexiones y recursos JMS.
- Configurar clústeres, balanceo de carga, replicación de sesión y alta
  disponibilidad.
- Aplicar la configuración de seguridad: *realms*, proveedores, usuarios,
  grupos, roles y políticas.
- Monitorizar el rendimiento, interpretar los registros y diagnosticar
  incidencias habituales.
- Automatizar tareas de administración mediante *scripts* WLST.
- Aplicar parches y planificar las operaciones de mantenimiento.
- Planificar la actualización desde 12.2.1 o 14.1.1, incluido el cambio de
  espacio de nombres de `javax` a `jakarta`.
- Operar dominios WebLogic sobre contenedores y Kubernetes.

## Programa

| Módulo                                                 | Duración     |
|--------------------------------------------------------|--------------|
| 1. Arquitectura de WebLogic Server 15.1.1              | 2 h          |
| 2. Instalación y creación de dominios                  | 3 h          |
| 3. Administración del dominio y Node Manager           | 3 h          |
| 4. Despliegue y gestión de aplicaciones                | 2 h          |
| 5. Recursos JDBC y JMS                                 | 3 h          |
| 6. Clústeres y alta disponibilidad                     | 3 h          |
| 7. Seguridad                                           | 3 h          |
| 8. Monitorización, diagnóstico y rendimiento           | 2 h          |
| 9. Automatización con WLST y mantenimiento             | 1 h          |
| 10. Actualización a 15.1.1 y despliegue en Kubernetes  | 3 h          |
| **Total**                                              | **25 horas** |

## Contenidos detallados

### 1. Arquitectura de WebLogic Server 15.1.1 · 2 h

- Posición de WebLogic en la pila de Oracle Fusion Middleware.
- Dominios: servidor de administración y servidores gestionados.
- Máquinas, clústeres y estructura de directorios del dominio.
- Novedades de la *release* 15.1.1 frente a 14.1.1 y 12.2.1.
- Jakarta EE 9.1 y el cambio de espacio de nombres `javax` a `jakarta`.
- Requisitos de JDK 17 y 21, sistema operativo y dimensionamiento.
- Ciclo de soporte LTS: cinco años Premier y tres Extended.

### 2. Instalación y creación de dominios · 3 h

- Modos de instalación y estructura del Oracle Home.
- Configuration Wizard: creación de un dominio de desarrollo.
- Creación de un dominio de producción con servidores gestionados.
- Plantillas de dominio y extensión de dominios existentes.
- Repository Creation Utility (RCU) y esquemas de infraestructura.
- Imágenes de Oracle Container Registry sobre Oracle Linux 8 y 9.
- Directorios de dominio, arranque y verificación de la instalación.

### 3. Administración del dominio y Node Manager · 3 h

- La consola de administración: navegación, bloqueo y activación de cambios.
- Modos de desarrollo y producción; protección de cambios.
- Node Manager: tipos, configuración y registro de máquinas.
- Arranque y parada de servidores gestionados con Node Manager.
- Arranque desatendido: ficheros de credenciales y servicios del sistema.
- Inicio y parada controlados; estados del servidor.

### 4. Despliegue y gestión de aplicaciones · 2 h

- Formatos de despliegue: archivos y directorios expandidos.
- Fases del despliegue: distribución, activación y retirada.
- Despliegue desde consola, desde WLST y con `weblogic.Deployer`.
- Planes de despliegue y adaptación de la aplicación al entorno.
- Bibliotecas compartidas y aplicaciones de referencia.
- Actualización en producción y versionado de aplicaciones.

### 5. Recursos JDBC y JMS · 3 h

- Orígenes de datos: genéricos, multiorigen y GridLink.
- Driver JDBC 23ai: certificación con Oracle Database 19c y 23ai.
- Nuevos atributos de ajuste de los *pools* en 15.1.1.
- *Pools* de conexiones: dimensionamiento, pruebas y recuperación.
- Transacciones XA y configuración del gestor de transacciones.
- Arquitectura JMS: servidores, módulos y almacenes persistentes.
- Colas, temas, fábricas de conexiones y recursos distribuidos.
- Diagnóstico de problemas habituales de conexión y de mensajería.

### 6. Clústeres y alta disponibilidad · 3 h

- Creación y configuración de un clúster.
- Modos de comunicación del clúster: *unicast* y *multicast*.
- Balanceo de carga y *proxy* HTTP: *plugin* de Oracle HTTP Server.
- Replicación de sesión HTTP y *failover*.
- Servicios migrables y migración de servidores.
- Whole Server Migration y consideraciones de diseño.
- Estrategias de despliegue sin interrupción de servicio.

### 7. Seguridad · 3 h

- Arquitectura de seguridad: *realms* y proveedores.
- Usuarios, grupos, roles y políticas de seguridad.
- Proveedores de autenticación externos: LDAP y Active Directory.
- Configuración de SSL: almacenes de claves y certificados.
- Gestión automatizada de certificados: generación, renovación y distribución
  (novedad de 15.1.1).
- Protección de la consola y de los puertos de administración.
- Cifrado de credenciales y buenas prácticas de endurecimiento.

### 8. Monitorización, diagnóstico y rendimiento · 2 h

- Monitorización desde la consola: servidores, aplicaciones y recursos.
- Registros del dominio y de los servidores; rotación y niveles.
- WebLogic Diagnostics Framework (WLDF): módulos, vigilancias y
  notificaciones.
- Análisis de la memoria y ajuste de la JVM.
- Ajuste de colas de ejecución y Work Managers.
- Diagnóstico de incidencias habituales: bloqueos, fugas de conexiones y
  saturación.

### 9. Automatización con WLST y mantenimiento · 1 h

- WLST en modo interactivo y en modo *script*.
- Modos *online* y *offline*; árbol de configuración.
- *Scripts* habituales: arranque, despliegue y consulta de estado.
- WebLogic Deploy Tooling (WDT) para dominios como código.
- Copia de seguridad y recuperación de la configuración del dominio.
- Aplicación de parches con OPatch y planificación del mantenimiento.

### 10. Actualización a 15.1.1 y despliegue en Kubernetes · 3 h

- Rutas de actualización desde 12.2.1 y desde 14.1.1.
- Clonado del dominio y estrategia de actualización.
- El salto de `javax` a `jakarta`: qué implica para las aplicaciones.
- Recetas de OpenRewrite y la receta UpgradeTo1511.
- Compatibilidad de aplicaciones y recompilación necesaria.
- Spring Framework 6.x y Hibernate 6.6.x sobre 15.1.1.
- WebLogic Kubernetes Operator y el Toolkit: despliegue y autoescalado.

## Metodología

La formación es **eminentemente práctica**. Cada bloque se trabaja sobre un
dominio real: se instala, se configura, se despliega, se rompe y se diagnostica.

Cada asistente dispone de **su propio entorno en la nube**, montado y operado
por el formador durante todo el curso. Las prácticas están incluidas en las 25
horas: el cliente no necesita provisionar infraestructura ni aportar licencias.

## Requisitos de los asistentes

Conocimientos de administración de sistemas Linux, manejo de terminal y nociones
básicas de redes y de la plataforma Java. No se requiere experiencia previa con
WebLogic, aunque quienes vengan de administrar 12.2.1 o 14.1.1 aprovecharán
especialmente el módulo de actualización.
