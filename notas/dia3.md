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