# Oracle WebLogic Server 15.1.1 — Administración

## Bienvenida

Hola, bienvenido o bienvenida al curso. Soy Iván Osuna y voy a ser tu formador
esta semana.

Este es un curso de **administración**: vamos a instalar WebLogic, crear
dominios, arrancar y parar servidores con Node Manager, desplegar aplicaciones,
configurar bases de datos y mensajería, montar un clúster con alta
disponibilidad, asegurarlo, romperlo y diagnosticarlo. Y al final, ver cómo se
lleva todo eso a contenedores y a Kubernetes.

En este repositorio tienes todo lo del curso: el temario, las notas de cada
día, la aplicación de prueba con la que vamos a trabajar y, sobre todo, **cómo
es y cómo se usa el laboratorio**.

| Dato           | Valor                                                     |
|----------------|-----------------------------------------------------------|
| Fechas         | Del lunes 14 al viernes 18 de diciembre de 2026           |
| Horario        | De 9:00 a 14:00 (el jueves 17, de 8:00 a 13:00)           |
| Temario        | [notas/temario.md](notas/temario.md)                      |
| Notas de clase | [notas/](notas/), un fichero por día                      |
| Manual del curso | [notas/manual-del-curso.md](notas/manual-del-curso.md): lo de los días 1 a 4, ordenado por temas, en Markdown y PDF |
| Aplicaciones   | [proyectos/](proyectos/)                                  |
| Certificación  | [certificacion/](certificacion/): manual 1Z0-136, dos simulacros y su solucionario, en Markdown y PDF |

**No tienes que instalar nada en tu portátil.** El laboratorio está en un
clúster de Kubernetes y se usa desde el navegador: un terminal web para cada
máquina y la consola de WebLogic.

---

## Cómo es el laboratorio

### Lo que tienes montado

Cada uno tiene su propio entorno, separado del de los demás: lo puedes romper
sin afectar a nadie.

| Qué               | Lo tuyo                                                                 |
|-------------------|-------------------------------------------------------------------------|
| Dos máquinas      | `maquina-0` y `maquina-1`, con Oracle Linux 9, JDK 21 y WebLogic 15.1.1 ya instalado en `/u01/oracle` |
| Un disco en cada una | `/u01/oracle/user_projects`: ahí van tus dominios. Sobrevive a los reinicios |
| Un terminal web por máquina | Para trabajar como en un servidor de verdad                   |
| La consola        | La WebLogic Remote Console, en el navegador                              |
| La aplicación de prueba | En `/u01/curso/apps/` de las dos máquinas                          |

Las máquinas se ven entre sí por su nombre: `maquina-0.maquinas` y
`maquina-1.maquinas`. Esos son los nombres que pondrás como dirección de
escucha de tus servidores y de tus máquinas de WebLogic.

### Tus direcciones

Todo cuelga de una única dirección, la de tu entorno:
`https://weblogic-alumnoNN.ivanosuna.com` (con tu número, de dos cifras).

| Qué                          | Dirección                     | Va a…                                   |
|------------------------------|-------------------------------|-----------------------------------------|
| Terminal de `maquina-0`      | `/terminal/0/`                | la máquina 0                            |
| Terminal de `maquina-1`      | `/terminal/1/`                | la máquina 1                            |
| Remote Console               | `/rconsole`                   | el AdminServer, en `maquina-0:7001`     |
| La aplicación de prueba      | `/curso/`                     | los servidores gestionados, puerto 8001 |

El terminal pide usuario y contraseña: te los doy en clase. La consola pide el
usuario de WebLogic que tú mismo crees al montar el dominio.

Para que esas direcciones funcionen, tu dominio tiene que respetar tres cosas:

- El **AdminServer** escucha en `maquina-0`, puerto **7001**.
- Hay **un servidor gestionado en cada máquina**, en el puerto **8001**.
- Node Manager, en el puerto **5556** de cada máquina.

Lo demás —nombres, clústeres, recursos— lo decides tú.

### Tu usuario

| Usuario | Alumno | Tu terminal |
|---|---|---|
| `alumno01` | María Rosa C. | https://weblogic-alumno01.ivanosuna.com/terminal/0/ |
| `alumno02` | María Amparo L. | https://weblogic-alumno02.ivanosuna.com/terminal/0/ |
| `alumno03` | Belén C. | https://weblogic-alumno03.ivanosuna.com/terminal/0/ |
| `alumno04` | María S. | https://weblogic-alumno04.ivanosuna.com/terminal/0/ |
| `alumno05` | Sergio S. | https://weblogic-alumno05.ivanosuna.com/terminal/0/ |
| `alumno06` | Daniel G. | https://weblogic-alumno06.ivanosuna.com/terminal/0/ |
| `alumno07` | Saira M. | https://weblogic-alumno07.ivanosuna.com/terminal/0/ |
| `alumno08` | Andrés Miguel H. | https://weblogic-alumno08.ivanosuna.com/terminal/0/ |
| `alumno09` | Erik M. | https://weblogic-alumno09.ivanosuna.com/terminal/0/ |
| `alumno10` | Carles M. | https://weblogic-alumno10.ivanosuna.com/terminal/0/ |
| `alumno11` | Pablo V. | https://weblogic-alumno11.ivanosuna.com/terminal/0/ |
| `alumno12` | Javier C. | https://weblogic-alumno12.ivanosuna.com/terminal/0/ |
| `alumno13` | Omar E. | https://weblogic-alumno13.ivanosuna.com/terminal/0/ |
| `alumno14` | Giannino C. | https://weblogic-alumno14.ivanosuna.com/terminal/0/ |
| `alumno15` | Daniel P. | https://weblogic-alumno15.ivanosuna.com/terminal/0/ |

### Cosas que conviene saber del terminal

- **Lo que arranques en primer plano muere al cerrar la pestaña.** El terminal
  es una sesión: si la cierras, se cierra todo lo que colgaba de ella. Arranca
  los servidores con Node Manager, o con `nohup ... &`.
- **No eres `root`.** Trabajas como `oracle`, que es lo normal en un servidor
  WebLogic: el Oracle Home es suyo y no hace falta más.
- La imagen de Oracle es mínima: no trae `ps`, `top` ni `free`. Para ver los
  procesos Java tienes `jps` y `jcmd`, que vienen con el JDK y son las que vamos
  a usar en diagnóstico.
- Si la pantalla se queda en blanco, recarga la página: la sesión anterior se
  pierde, pero lo que hayas arrancado con Node Manager o `nohup` sigue vivo.

### La Remote Console

Desde la versión 14.1.2 **ya no existe la consola de administración clásica**
(`/console`). En su lugar está la **WebLogic Remote Console**. La 15.1.1 la trae
dentro, pero **no viene desplegada**: hay que hacerlo una vez en cada dominio,
con el AdminServer arrancado:

```bash
wlst.sh $ORACLE_HOME/wlserver/server/bin/remote_console_deployment.py \
    t3://maquina-0.maquinas:7001 weblogic
```

El *script* te pide la contraseña del usuario de WebLogic. Después, la consola
está en `https://weblogic-alumnoNN.ivanosuna.com/rconsole`.

### Cómo vamos a usar el laboratorio a lo largo de la semana

| Día            | Laboratorio                                                          |
|----------------|----------------------------------------------------------------------|
| Lunes 14       | Día de conceptos. El laboratorio, solo para verlo                    |
| Martes 15      | Trabajamos sobre el entorno del formador; podéis seguirlo con la consola |
| Miércoles–viernes | Cada uno en su entorno: dominio, clúster, recursos, seguridad, diagnóstico |

---

## La aplicación de prueba

Está en [proyectos/](proyectos/) en dos versiones:

| Proyecto                 | Para qué                                                         |
|--------------------------|------------------------------------------------------------------|
| `webapp-curso`           | Jakarta EE 9.1, la que se despliega en 15.1.1                    |
| `webapp-curso-javax`     | La misma, en `javax` y Java 8: la «aplicación antigua» que migramos en el módulo 10 |

Ya compiladas están en las máquinas, en `/u01/curso/apps/curso.war` y
`/u01/curso/apps/curso-javax.war`. Se despliegan en `/curso` y tienen una página
para cada bloque del curso:

| Página        | Qué muestra                                                                 |
|---------------|-----------------------------------------------------------------------------|
| `/curso/`     | Qué servidor y qué máquina te ha contestado, la JVM y la memoria            |
| `/curso/sesion` | Un contador en sesión: si sigue contando al tirar un servidor, la sesión se replicó |
| `/curso/bd`   | Una consulta por el origen de datos `jdbc/cursoDS`                          |
| `/curso/jms`  | Envía y recibe mensajes por `jms/cursoCF` y `jms/cursoCola`                 |
| `/curso/protegido` | Solo para los grupos `CursoAdmins` y `CursoConsulta`                   |
| `/curso/averias` | Averías provocadas: hilo atascado, fuga de conexiones, memoria y CPU     |
| `/curso/salud` | Para las sondas del balanceador                                            |

Los nombres JNDI y los grupos no son casualidad: son los que tendrás que crear
tú como administrador para que las páginas funcionen.


https://weblogic-alumno01.ivanosuna.com/terminal/0/       SSH web para el entorno 0 (Contenedor maquina 0)
https://weblogic-alumno01.ivanosuna.com/terminal/1/       SSH web para el entorno 1 (Contenedor maquina 1)
https://weblogic-alumno01.ivanosuna.com/rconsole/         Donde tendremos la consola de administración de Weblogic (hay que instalarla)
https://weblogic-alumno01.ivanosuna.com/visitas/          Una app que desplegaremos con BBDD
https://weblogic-alumno01.ivanosuna.com/curso/            Otra app con ha y trucos sucios (ERRORES para monitorizar)

https://weblogic-formador.ivanosuna.com/terminal/0/


git --version
