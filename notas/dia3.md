# Entorno de laboratorio

Tenemos un cluster de kubernetes. Un cluster con 5 máquinas físicas.

Las máquinas físicas no son las machine que vamos a tener registradas dentro de Weblogic, del dominio.

En kubernetes trabajamos con un concepto que es el de CONTENEDOR.
Realmente en kubernetes trabajamos con el concepto de pod. Un pod es un conjunto de contenedores (al menos 1).

Un contenedor vendría a ser el equivalente a una VM. AUNQUE NO SE PARECEN EN NADA!
Al igual que las máquinas virtuales, los contenedores nos permite crear/disponer de ENTORNOS AISLADOS (aislados del host) DONDE EJECUTAR PROCESOS.

        App1  | App2 + App3
    ---------------------------
         C1   |  C2
    ---------------------------
        gestor de contenedores:
        docker, crio, podman, containerd
    ---------------------------
         SO Linux (host)
    ---------------------------
          HIERRO (físico)

La diferencia principal es que los contenedores NO TIENEN SU PROPIO SISTEMA OPERATIVO (Ni pueden tenerlo), sino que comparten el kernel del sistema operativo del host. Esto los hace infinitamente más ligeros.
Y como los procesos corren en comunicación directa con el kernel del host, los contenedores tienen un rendimiento mucho más cercano al nativo que las máquinas virtuales.

CONTENEDOR: Es un entorno AISLADO dentro de una máquina con kernel LINUX donde correr procesos.
Los creamos desde imágenes de contenedor.

En la imagen de contenedor NO VIENE UN SO... y son muy ligeras comparadas con las imagenes ISO.
Oracle NOS OFRECE IMAGENES DE CONTENEDOR DE TODOS SUS PRODUCTOS.

Esas imagenes de contenedor (triste fichero .tar)  NO LLEVAN programas de instalación. Lo que contienen es el software YA INSTALADO y preconfigurado por el fabricante!
En este sentido sería similar a crear una VM desde un appliance, OVA.

Imaginad que quiero montar Weblogic/Oracle database/MySQL en una computadora. Qué hago?
0. Asegurar requisitos
1. Descargar el programa de instalación de OracleDatabase de la Web de Oracle.
2. Ejecuto ese programa dando lugar a una instalación de Oracle Database en mi computadora.
3. Luego ya configuro.. arranco...

Dentro de esas imágenes, además del programa principal objeto de descarga (Oracle database, Weblogic...) vienen otros cientos de programas, como cuales?
- Dependencias del programa principal (librerías, utilidades)
- Además... hemos dicho que los contenedores comparten KERNEL DE SO con el host.
  Pero no el resto de programas del SO.
  En las imagenes de contenedor encontramos: ls, cp, more, ...

En las imágenes de contenedor se suelen incluir POCOS de esos programas. MUY POCOS .. un mínimo.
Por ejemplo, en nuestros contenedores de Weblogic NO TENDREMOS ni el comando `ps`.
Dentro de un contenedor tampoco tendremos systemd, ni systemctl para gestión de servicios.

Una cosa que necesitamos entender:
- LA FORMA DE TRABAJO / OPERACION de un software al trabajar con contenedores es MUY DIFERENTE a la forma de trabajar en un sistema operativo tradicional.

> Ejemplo
Tengo una VM con Weblogic 14.0.0.0... y ahora quiero subirla a versión 14.1.0.0
Qué haría en mi vm? Descargar el software y actualizar el weblogic

En un contenedor NUNCA HARIAMOS ESO!
Lo que haríamos es BORRAR EL CONTENEDOR VIEJO y crear uno nuevo con la imagen que contenga la nueva versión del software.
Los humanos no solemos entrar dentro de un contenedor para NADA!
Kubernetes es quien opera esos programas. NO HUMANOS!

Lo normal al trabajar con contenedores (los fabricantes crearn ya los programas y las instalaciones de forma que) los datos se guardan en un sistema de almacenamiento independiente al FileSystem del contenedor... En una cabina, NFS... Y lo que se hace es un mount a la ruta adecuada.

    CONTENEDOR                                                      VOLUMEN en un almacenamiento externo
    /u01/oracle/wlserver <-programas (Weblogic)
    /dominio --------------------nfs--------------------------->    datos del dominio (persistente)

No entramos a DETENER el proceso de weblogic. MATAMOS EL CONTENEDOR y listo.
No REINICIO UN WEBLOGIC. Reiniciar el contenedor.

En nuestro caso, SI VAMOS A ENTRAR DENTRO DE ESOS CONTENEDORES. Por dentro son una instalación NORMAL del Weblogic, con los comandos de weblogic típicos!

Una imagen de contenedor se identifica por una URL, compuesta por 3 partes: 
    registry/rep:tag

- registry: la URL del registro donde está la imagen
- rep: el nombre del repositorio dentro del registro
- tag: la etiqueta que identifica la versión de la imagen

    container-registry.oracle.com/middleware/weblogic:15.1.1.0-generic-jdk21-ol9

    registry: container-registry.oracle.com
    repo:     middleware/weblogic
    tag:      15.1.1.0-generic-jdk21-ol9

Las etiquetas (tag) lleva información de versiones (suele llevarla)
    15.1.1.0: Alude a la versión principal del software (Weblogic en este caso)
    jdk21:    Indica la versión del JDK que se usa en la imagen
    ol9:      Indica la versión de la imagen base (Oracle Linux 9)

OJO A LO DE ol9. 
NO SIGNIFICA QUE DENTRO DE LA IMAGEN ESTÉ EJECUTÁNDOSE ORACLE LINUX 9. 
NO VIENE UN ORACLE LINUX 9

maquina-0 servidor-1
maquina-1 servidor-2

---

# Qué hemos hecho.. y que se hace en la realidad!

Hemos partido de 2 contenedores, en los que teníamos instalado Weblogic (nos los da oracle).
Hemos entrado y hemos creado un dominio, lo hemos hecho mediante: un script de WLST.

En la realidad NO SE TRABAJA NI PARECIDO A ESO!

## Formas de trabajar en la realidad para crear un dominio

Hay varias formas:

### Si usamos instalaciones tradicionales (VM, bare metal)

1. Instalo Weblogic.
2. Hay que crear el dominio:
   - Opción A: En la propia instalación (ASISTENTE) me da la posibilidad de crear el dominio (2 camino posibles): RUINA! (MANUAL, no AUTOMATIZABLE!)
     - Crearlo a manubrio (definiénsolo en las propias pantallas del asistente) \
     - Crearlo en base a una plantilla preparada de antemano                    / Puedo crear uno básico y posteriormente editarlo con consola remota
   - Opción B: Usando WLST (Weblogic Scripting Tool) para automatizar la creación del dominio
   - Opción C: A partir de una plantilla, copiando los archivos de configuración necesarios
   - Opción D: Usando WDT (Weblogic Deploy Tooling) para crear el dominio de manera declarativa e idempotente

### Si usamos instalaciones basadas en contenedores

Aquí la cosa cambia.
Por defecto, al arrancar un contenedor con Weblogic de Oracle, me crea si no digo lo contrario un dominio básico (1 admin server).
Y luego ya lo edito (eso si... no tengo consola web... aunque puedo usar la remota desde un desktop)

La otra es usando un script, pero NO UN SCRIPT WLST, sino de WDT (Weblogic Deploy Tooling) -> IDEMPOTENTE (es decir, que si el dominio ya está creado, ni lo toca)
    ^^^^ ESTA ES LA GUAY!

    Los contenedores SE CREAN Y BORRAN CON MUCHA FRECUENCIA (nada que ver con las máquinas virtuales).
    Cuando digo MUCHA FRECUENCIA, me refiero incluso a VARIAS VECES AL DIA! Tiene sentido???? ESCALADO, MOVIMIENTO DE CONTENEDORES para HA
    Los contenedores NO SE MUEVEN entre HOSTs (eso es un eufemismo)... realmente lo que se hace es destruir el contenedor en un host y crear uno nuevo en otro host.

    En este escenario, NO TIENE SENTIDO poner un SCRIPT IMPERATIVO (crearDominio) al arrancar el contenedor.
    Qué problema tendríamos? Que la segunda vez que se ejecutase ya estaría.... y me daría error.
    A no ser que haga un script IDEMPOTENTE! Y esto es lo que nos da el WDT (Weblogic Deploy Tooling)

---

# Crear Dominio?
 - Crear 4 carpetas, 4 ficheros de configuración yt 3 scripts para arrancar los weblogic y node manager.
 Estas carpetas vivirán dentro del FS del contenedor? NO... se montan enm su FS desde un volumen externo (host o storage compartido)

---

# IaC (Infrastructure as Code)

ESTO A DIA DE HOY ES CRITICO! es un cambio ENORME DE MENTALIDAD que estamos aplicando (desde hace años) en SISTEMAS.
Las grandes herramienats de sistemas de hoy en día, hacen uso intensivo de este concepto: KUBERNETES, TERRAFORM, ANSIBLE!

La idea es tener la infra definida en ficheros de código. Pero realmente el concepto es mucho más profundo.
NO ES SOLO TRENER LA INFRA EN FICHEROS DE CODIGO. ES TRATARLA COMO SI FUERA CODIGO!

Hay algo que exigimos desde hace muchos años a los desarrolladores... CONTROL DE VERSIONES!
Pero esto no lo hemos aplicado a la INFRA en la santa vida. Y ESTE MUNDO SE ACABÓ! Esto ya no pasa!
Queremos versionar la INFRA!

Tengo una version 1.2.3 de una webapp que voy a desplegar. Estoy en versión 1.3.0. (Me dan un war nuevo).
Ahora, la app hace uso de un sistema de mensajería: JMS.
Por ende, hay que entrar en Weblogic y actualizar la configuración de JMS para que la nueva versión de la app funcione correctamente.
Esto genera una nueva versión de la INFRA! (del dominio)
Imaginad que la app tene un problema grave.. y quiero hacer un rollback a la versión anterior.
Hacer ese rollback no sería solo cambiar la versión de la app por la anterior, sino revertir los cambios hechos a nivel de DOMINIO (infraestructura). Y si los he hecho a mano? Me acuerdo? Más vale que los haya ido apuntando en algún sitio.. los cambios que he hecho.
O que quien los hizo no esté de vacaciones o excedencia... y lo haya dejado documentado -> PROBLEMON!

Hoy en día VERSIONAMOS LA INFRA! Y la sometemos a control de versiones con GIT!
Eso es lo que se hace en kubernetes, Ansible, Terraform... 
Eso es lo que permite WDT!

    v1.0.0 -> v1.0.1 -> v1.1.0 -> v1.2.0 -> v1.2.3 -> v1.3.0
---
# Linux es un Sistema Operativo?

NO. Es un KERNEL de SO.
Un SO son muchas más cosas, además de un kernel:
- sh / bash
- comandos típicos de POSIX: ls, mv, cp, cat
- gestores de paquetes: dnf, yum, apt

GNU/Linux es un sistema operativo, que usa el kernel linux... como otros SO que hay (Android).
En las empresas solemos usar GNU/Linux... que se suele empaquetar en distros:
- RHEL
- Ubuntu
- Debian
- SUSE

---

# Carpeta lib del directorio de dominio

Cada app que despleguemos (war, ear) lleva dentro sus propias librerias.

WAR: Archivo de despliegue de una aplicación web (Web Application Archive) JAVA.
Es un ZIP.

EAR es Archivo de despliegue de una aplicación empresarial (Enterprise Application Archive) JAVA.
Puede contener varios módulos: EJB, WAR.
Es un ZIP.

Dentro de esos archivos se incluyen muchas librerias que los desarrolladores necesitan para que la aplicación funcione correctamente.

Pero las apps necesitan de otro tipo de cosas, que no se gestionan internamente a nivel de la app:
- BBDD
- JMS (sistema de mensajería)
- ...

Hay cosas que necesitan las apps que se gestionan a nivel de WEBLOGIC.
Si quiero coectarme a una BBDD desde mi app, necesito que Weblogic entregue/gestione la conexión a esa BBDD, normalmente a través de un DataSource.

Para ello, Weblogic necesita saber COMO HABLAR CON LA BBDD. Y eso depende de la BBDD concreta.. y de los mecanismos de comunicación que quiera utilizar. Esa forma de comunicarse es un PROGRAMA llamado DRIVER de la BBDD.

Ese driver (que es una librería de java) no se incluye en cada aplicación, sino que se gestiona a nivel de Weblogic, normalmente colocándolo en la carpeta `lib` del dominio.

Este es un ejemplo típico de archivos .jar que tendremos que meter en la carpeta `lib` del dominio:
- mysql-connector-java-8.0.23.jar
- ojdbc8.jar
- postgresql-42.2.18.jar
- sqlserver-jdbc-9.2.1.jre8.jar

Estos archivos NO SUELE APORTARLOS DESARROLLO.
Los suele dar BBDD.
Dentro de una instyalación de Oracle DATABASE suelen venir VARIOS DRIVERS para java.
Normalmente se encuentran en el directorio `jdbc/lib` dentro de la instalación de Oracle.
Tendré que coger el que me interese.
Desarrollo SI PUEDE DARME ALGO DE INFORMACION ADICIONAL. Desarrollo me puede decir: NECESITO UN DRIVER A ORACLE pero que acepte transacciones distribuidas (XA).

Puede ser que la app haga una transacción que involucre a varios siostemas externos.. y esa transacción debe confirmarse o deshacers EN TODOS ELLOS COMO UNA UNIDAD. Y eso hace falta drivers especiales.
Desarrollo es quien sabe si su app necesita esto o no! Y me lo dirán.

----

Tenemos ya el apartado 4 ejecutado del lab1.
Tenemos node manager!
Tenemos que arrancar el Admin server y hay varias opciones:
- A través del script de arranque.
- A través de node manager <- WSLT

En cualquier caso... eso es para el arranque actual! Si se reinicia el servidor, lo perdemos.
Eso se suele poner como servicio del sistema operativo, de manera que se arranque automáticamente al iniciar la máquina y no dependa de hacerlo manualmente cada vez. Tanto el arranque del Weblogic Admin Server como del Node Manager se gestionan de esta manera.

 OJO: ESTO SOLO SI TRABAJAMOS CON VMs o FISICAS. En contenedores se hace de otra forma:
 - Se establece un script de arranque en el contenedor, que se encarga de iniciar el Node Manager y Weblogic cuando se levanta el contenedor.
   Parecido a lo que antiguamente eran los init.d de sysv.

En la imagen oficial de contenedor de Oracle YA VIENE DE SERIE esto configurado... PARA NODE MANAGER!

...

Despues de arrancar el AdminServer a través de su script, ya tenemos el admin server arriba.. pero sin consola.

Hemos desplegado consola.
Tenemos nodemanager corriendo en maquina1
A traves de consola pedimos arranque del servidor1:
    - Nosotros hacemos la petición en CONSOLA REMOTA 
    - La consola remota lo pide al AdminServer por HTTP REST
    - El admin server lo pide a su vez al node manager de la máquina donde está el servidor (machine-0)
    - El node manager arranca el servidor1 en esa máquina. (startWebLogic.sh) y le da confirmación al admin server


---

Para dar de alta el origen de datos:
- Consola remota! MANUAL!               <<<<<<
- WLST (WebLogic Scripting Tool)
- WDT (WebLogic Deployment Tool)

Un cambio en el dominio, como es el añadir el origen de datos va a modificar la configuración (arbol de configuración).
Es importante hacerle un backup antes!
Esto no está mal. PERO HAY MEJORES OPCIONES!
Lo guay sería someter la carpeta de configuración del dominio a un sistema de control de versiones, de manera que cualquier cambio quede registrado y podamos revertirlo fácilmente si algo sale mal. GIT.
Esto me permitiría:
- Mantener un historial completo de los cambios realizados en la configuración del dominio a lo largo del tiempo
- NO ENSUCIO la carpeta / dominio
- Puedo pedir exactamente qué ha cambiado en cada momento y revertirlo si es necesario.

En cualquier caso, esto sería si uso un procedimiento MANUAL (consola)
Si trabajo con WDT, lo que someto a control de versiones el el archivo WDT que describe la configuración del dominio, incluyendo los orígenes de datos y otros recursos.

---


Perfil	                Hex	    Decimal
Ninguno (por defecto)	0x000	0
Uso de conexiones	    0x004	4
Espera de reserva	    0x008	8
Fuga de conexiones	    0x010	16
Fallo de reserva	    0x020	32
Entrada en caché de sentencias	0x040	64
Uso de sentencias	    0x080	128
Último uso de la conexión	0x100	256
Uso multihilo	        0x200	512
Uso de unwrap	        0x400	1024
Fuga en transacción local	0x800	2048
Todos	                0xFFF	4095

OJO: En la consola (campo "Tipo de Perfil", pestaña Diagnóstico del origen de datos) el valor se escribe en HEXADECIMAL: 0x10 para la fuga de conexiones.
En el fichero XML del origen de datos queda guardado en DECIMAL: <profile-type>16</profile-type>
Se pueden sumar varios: 0x38 = espera de reserva + fuga de conexiones + fallo de reserva.


"Con referencia de" -> "Referenced BY"

Quién está haciendo uso de ello!
    Por ejemplo, podemos habilitar el guardado de SESIONES DE USUARIO EN BBDD
    Podemo activar el guardado de transacciones de un servidor en BBDD
    Podemos montar una cola de mensajería JMS sobre una BBDD
    LAS APPS NO APARECEN. Solo aparecen recursos de configuración del dominio (Otros servicios...)