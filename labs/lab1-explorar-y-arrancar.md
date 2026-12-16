# Laboratorio 1 — Qué hay en el disco y cómo arranca WebLogic

Objetivo: entrar a tu entorno, crear un dominio, **leer por dentro** los
ficheros y scripts que lo forman, y arrancarlo paso a paso viendo qué proceso
lanza a cuál.

Al terminar tendrás esto funcionando:

```
Dominio  curso   (modo desarrollo)
    AdminServer     maquina-0.maquinas:7001     <- arrancado a mano
    cluster1
        servidor1   maquina-0.maquinas:8001     <- arrancado por el Node Manager
        servidor2   maquina-1.maquinas:8001     <- definido, pero hoy NO se arranca
    Node Manager    maquina-0.maquinas:5556
```

## 0. Tu entorno

Cada uno tiene dos «máquinas» con WebLogic 15.1.1 ya instalado y nada más.
Sustituye `alumnoNN` por tu número.

| Qué | Dirección |
|---|---|
| Terminal de `maquina-0` | `https://weblogic-alumnoNN.ivanosuna.com/terminal/0/` |
| Terminal de `maquina-1` | `https://weblogic-alumnoNN.ivanosuna.com/terminal/1/` |
| Consola (cuando la despleguemos) | `https://weblogic-alumnoNN.ivanosuna.com/rconsole/` |

El usuario del terminal es `alumnoNN` y la clave te la da el formador. Esa
misma clave la usaremos para el usuario `weblogic` del dominio.

**Todo este laboratorio se hace en el terminal de `maquina-0`.**

Dos avisos sobre el terminal:

- Lo que arranques en primer plano **muere al cerrar la pestaña**. Por eso
  usaremos `nohup ... &`.
- La imagen de Oracle es mínima: no hay `ps`, `top`, `vi`, `less` ni `more`.
  Para leer ficheros usaremos `cat`, `head`, `tail` y `grep`. Si una salida es
  muy larga, sube por ella con la rueda del ratón.

Descarga las utilidades del laboratorio:

```bash
mkdir -p ~/lab && cd ~/lab
R=https://raw.githubusercontent.com/IvanciniGT/formacionWeblogic2/main/labs/recursos
curl -fsSLO $R/crear-dominio.py
curl -fsSLO $R/procesos.sh
chmod +x procesos.sh
ls -l
```

`procesos.sh` sustituye a `ps`: lista los procesos con su padre y su memoria.
Pruébalo ya. Ahora mismo solo hay un terminal y tu `bash`:

```bash
~/lab/procesos.sh
```

---

## 1. Lo que trae la instalación: el ORACLE_HOME

Antes de crear nada, mira lo que hay. Esto es lo que deja el instalador de
WebLogic, y es **igual en todas las máquinas y para todos los dominios**.

```bash
echo $ORACLE_HOME
ls -l $ORACLE_HOME
```

| Carpeta | Qué es |
|---|---|
| `wlserver/` | WebLogic propiamente dicho: las librerías del servidor y sus scripts. A esta carpeta los scripts la llaman `WL_HOME`. |
| `oracle_common/` | Lo que WebLogic comparte con el resto de productos de Oracle Fusion Middleware. Aquí están `wlst.sh`, `pack.sh`, `unpack.sh` y `config.sh` (el asistente de configuración). |
| `coherence/` | Oracle Coherence, la caché distribuida. Se instala siempre con WebLogic, se use o no. |
| `OPatch/` | La **herramienta** para aplicar parches. Los parches no están aquí: se descargan aparte. |
| `inventory/`, `oraInventory/` | El inventario: qué productos y qué parches hay instalados. Es lo que consulta OPatch. |
| `oui/` | El instalador universal de Oracle. |
| `user_projects/` | Donde van por defecto los dominios. **No es parte de la instalación.** En tu entorno es un disco aparte, y es lo único que sobrevive si la máquina se reinicia. |

Lo que más vas a usar:

```bash
ls $ORACLE_HOME/oracle_common/common/bin
ls $ORACLE_HOME/wlserver/server/bin
ls $ORACLE_HOME/wlserver/server/lib | head -30
```

- `oracle_common/common/bin/wlst.sh`: la herramienta de scripts.
- `wlserver/server/lib/weblogic.jar`: el servidor.
- `wlserver/common/templates/wls/wls.jar`: la plantilla de la que sale
  cualquier dominio nuevo.

Qué versión hay instalada y con qué Java:

```bash
(. $ORACLE_HOME/wlserver/server/bin/setWLSEnv.sh > /dev/null; java weblogic.version)
java -version
```

> **Idea clave.** El `ORACLE_HOME` son los **binarios**: se instalan una vez y
> se parchean. Los **dominios** son la configuración y los datos, y viven
> aparte. Esa separación es la que permite parchear sin tocar la
> configuración, y tener varios dominios sobre una sola instalación.

---

## 2. Crear el dominio

Hoy lo creamos con un script ya hecho, para llegar cuanto antes a lo que nos
interesa. Cómo se crea un dominio lo veremos con calma en otro laboratorio.

Lee el script antes de lanzarlo. Son cincuenta líneas y dicen exactamente lo
que va a haber en el dominio:

```bash
cat ~/lab/crear-dominio.py
```

Fíjate en tres cosas:

- Parte de una **plantilla** (`readTemplate`) y la modifica.
- La clave **no está escrita**: la toma de la variable de entorno `TTYD_CLAVE`.
- Termina con `writeDomain`: hasta ese momento no se ha escrito nada en disco.

Lánzalo (tarda cerca de un minuto):

```bash
wlst.sh ~/lab/crear-dominio.py
```

A partir de ahora, esta variable te ahorrará escribir. Déjala también para
las próximas sesiones:

```bash
export D=/u01/oracle/user_projects/domains/curso
echo 'export D=/u01/oracle/user_projects/domains/curso' >> ~/.bashrc
```

---

## 3. El dominio por dentro: el DOMAIN_HOME

```bash
ls -l $D
```

| Qué | Para qué |
|---|---|
| `config/` | **La configuración del dominio.** Lo más importante que hay aquí. |
| `bin/` | Los scripts de arranque y parada, generados para este dominio. |
| `startWebLogic.sh` | Atajo en la raíz: llama a `bin/startWebLogic.sh`. |
| `servers/` | Una carpeta por cada servidor **que haya arrancado en esta máquina**: sus logs, sus datos y sus credenciales. |
| `nodemanager/` | La configuración y el log del Node Manager de este dominio. |
| `security/` | El material de seguridad del dominio. Aquí está la clave de cifrado. |
| `lib/` | Los `.jar` que se pongan aquí se añaden al classpath de todos los servidores al arrancar. La usaremos en el laboratorio 2 para el driver. |
| `autodeploy/` | Lo que se copie aquí se despliega solo. **Solo en modo desarrollo.** |
| `init-info/` | Cómo se creó el dominio: lo usan `pack`, `unpack` y el asistente. No se toca. |
| `pending/` | Los cambios guardados y todavía **sin activar** (el «carrito» de la consola). |
| `fileRealm.properties` | Reliquia de versiones antiguas. No se usa. |

### 3.1 `config/config.xml`: el fichero central

```bash
cat $D/config/config.xml
```

Es largo, pero se lee. Recórrelo buscando cada bloque:

```bash
grep -n -E '<(name|listen-address|listen-port|machine|cluster|nm-type|cluster-messaging-mode)>' $D/config/config.xml
```

| Bloque | Qué describe |
|---|---|
| `<name>` y `<domain-version>` | Cómo se llama el dominio y con qué versión se creó. |
| `<security-configuration>` | El *realm* de seguridad (`myrealm`) y sus proveedores: quién autentica, quién autoriza. También el usuario con el que el AdminServer habla con los Node Manager. |
| `<server>` | Uno por servidor: nombre, dirección, puerto, máquina y clúster. |
| `<cluster>` | El clúster y cómo se comunican sus miembros. |
| `<machine>` | Cada máquina, y **dónde escucha su Node Manager**. |
| `<admin-server-name>` | Cuál de los servidores es el de administración. |

Cosas en las que fijarse:

- **Las claves están cifradas**: empiezan por `{AES256}`. Busca una:

  ```bash
  grep -n 'AES256' $D/config/config.xml | cut -c1-90
  ```

- **Lo que tiene el valor por defecto no aparece.** El `AdminServer` no tiene
  `<listen-port>`: es el 7001, el de fábrica. Por eso el fichero es más corto
  de lo que cabría esperar.
- **`servidor2` está definido aunque su máquina no tenga todavía nada.** El
  `config.xml` describe el dominio entero, no lo que hay en esta máquina.

> **Regla.** Este fichero **no se edita a mano** con el AdminServer
> arrancado: el AdminServer tiene su copia en memoria y la reescribe. Los
> cambios se hacen por la consola, por WLST o por la API REST, y él escribe el
> fichero. Lo comprobaremos en el laboratorio 2.

El resto de `config/` son las piezas que `config.xml` referencia:

```bash
ls -l $D/config
```

| Carpeta | Qué guarda |
|---|---|
| `config/jdbc/` | Un XML por cada origen de datos. Ahora está vacía. |
| `config/jms/` | Un XML por cada módulo JMS. |
| `config/security/` | Configuración adicional de seguridad. |
| `config/nodemanager/nm_password.properties` | Usuario y clave (cifrados) con los que se entra al Node Manager. |
| `config/deployments/` | Planes y ficheros de las aplicaciones internas. |

### 3.2 `security/`: la clave que lo abre todo

```bash
ls -l $D/security
```

- **`SerializedSystemIni.dat`** es la **clave de cifrado del dominio**. Con
  ella se cifran y descifran todos los `{AES256}` que has visto. Son 80 bytes:

  ```bash
  ls -l $D/security/SerializedSystemIni.dat
  ```

  Consecuencias prácticas: si se pierde este fichero, el dominio no arranca y
  las claves no se recuperan. Y un `{AES256}...` copiado de otro dominio **no
  vale** en este, porque cada dominio tiene su propia clave.

- `DefaultAuthenticatorInit.ldift` y los otros `.ldift` son la carga inicial
  del LDAP interno: los usuarios y grupos de fábrica. Se leen **solo en el
  primer arranque**.

- `DemoIdentity.p12`, `DemoTrust.p12`: certificados de demostración, para que
  HTTPS funcione nada más instalar. No valen para producción.

### 3.3 `bin/`: los scripts

```bash
ls -l $D/bin
```

| Script | Para qué |
|---|---|
| `setDomainEnv.sh` | **El importante.** Prepara todas las variables de entorno: `JAVA_HOME`, memoria, classpath, opciones de Java. Lo usan todos los demás. |
| `startWebLogic.sh` | Arranca un servidor. Sin más datos, el AdminServer. |
| `startManagedWebLogic.sh` | Arranca un gestionado **a mano**: le pone nombre y dirección del AdminServer, y llama a `startWebLogic.sh`. |
| `stopWebLogic.sh`, `stopManagedWebLogic.sh` | Paran un servidor conectándose a él con WLST. |
| `startNodeManager.sh`, `stopNodeManager.sh` | Arrancan y paran el Node Manager de este dominio. |
| `setStartupEnv.sh` | Decide qué grupo de arranque le toca a cada servidor. |
| `nodemanager/wlscontrol.sh` | Lo usa el Node Manager cuando se le maneja por SSH. Nosotros no. |

Fíjate en que **están generados para este dominio**: llevan la ruta escrita.

```bash
grep -n 'DOMAIN_HOME=' $D/bin/*.sh
```

Por eso un dominio no se mueve de carpeta copiándolo sin más.

---

## 4. El arranque del Node Manager

### 4.1 Leer antes de lanzar

Empieza por el script del dominio. Es corto:

```bash
cat $D/bin/startNodeManager.sh
```

Hace cuatro cosas, en este orden:

1. Fija `WL_HOME`, `NODEMGR_HOME` y `DOMAIN_HOME`.
2. Añade a las opciones de Java `-Dweblogic.RootDirectory=<el dominio>`.
3. Carga `setNMJavaHome.sh`, que decide con qué Java se arranca.
4. Llama al script **de la instalación**:
   `$WL_HOME/server/bin/startNodeManager.sh`.

Ese segundo script es el que de verdad lanza Java:

```bash
grep -n 'weblogic.NodeManager' $ORACLE_HOME/wlserver/server/bin/startNodeManager.sh
```

La cadena completa:

```
$D/bin/startNodeManager.sh                      (del dominio: fija las rutas)
   └─ . $D/bin/setNMJavaHome.sh                 (qué Java usar)
   └─ $WL_HOME/server/bin/startNodeManager.sh   (de la instalación)
         └─ java ... weblogic.NodeManager       (el proceso)
```

Y su configuración:

```bash
cat $D/nodemanager/nodemanager.properties
cat $D/nodemanager/nodemanager.domains
```

| Propiedad | Qué significa |
|---|---|
| `ListenAddress`, `ListenPort` | Dónde escucha: `maquina-0.maquinas:5556`. |
| `SecureListener=false` | Sin SSL. Tiene que coincidir con el `<nm-type>Plain</nm-type>` del `config.xml`. Si uno dice Plain y el otro SSL, el AdminServer no puede hablar con el Node Manager. |
| `weblogic.StartScriptEnabled=true` y `weblogic.StartScriptName=startWebLogic.sh` | **Con qué script arranca los servidores.** No es `startManagedWebLogic.sh`. |
| `CrashRecoveryEnabled=false` | Si la máquina se reinicia, **no** vuelve a levantar los servidores que tenía arrancados. En producción se pone a `true`. |
| `weblogic.StopScriptEnabled=false` | Para parar no usa ningún script: mata el proceso. |
| `LogFile` | Su log. |

`nodemanager.domains` es la lista de dominios que este Node Manager acepta
gestionar. Un dominio que no esté aquí, lo rechaza.

### 4.2 Arrancarlo

```bash
nohup $D/bin/startNodeManager.sh > $D/nodemanager/nohup.out 2>&1 &
sleep 8
tail -5 $D/nodemanager/nohup.out
```

> **Qué es ese `nohup`.** Es una orden de Linux, no de WebLogic. Al cerrar un
> terminal, el sistema manda una señal de «colgar» (SIGHUP) a todo lo que se
> arrancó desde él, y esos procesos mueren. `nohup` («no hang up») lanza el
> programa de forma que **ignore esa señal** y siga vivo.
>
> La orden, pieza a pieza:
>
> | Pieza | Qué hace |
> |---|---|
> | `nohup orden` | Que el proceso no muera al cerrar el terminal. |
> | `> fichero` | Lo que escribiría en pantalla va a ese fichero. |
> | `2>&1` | Los errores, al mismo fichero. |
> | `&` | En segundo plano: el terminal queda libre para seguir trabajando. |
>
> Después se sigue lo que va escribiendo con `tail -f` sobre ese fichero.
>
> **Cuándo se usa:** para lo que arrancamos **a mano**, que hoy son dos cosas:
> el Node Manager (aquí) y el AdminServer (punto 5.2). **No** hace falta para
> los servidores gestionados: los arranca el Node Manager, que ya no depende
> de ningún terminal, y él mismo manda su salida a `servidor1.out`.
>
> **En producción no se usa.** El Node Manager se da de alta como servicio del
> sistema (`systemd`), arranca con la máquina, y es él quien levanta lo demás.
> `nohup` es la solución de laboratorio, o la de una urgencia.

Tiene que acabar con una línea como `Plain socket listener started on port
5556, host maquina-0.maquinas`.

Mira la cadena de procesos, que es la que acabas de leer en los scripts:

```bash
~/lab/procesos.sh
```

Verás dos `sh` (los dos scripts, uno hijo del otro) y un `java`, hijo del
segundo. Fíjate en la columna PADRE.

El Node Manager es **ligero**: mira su memoria. No tiene aplicaciones ni
configuración del dominio; solo sabe arrancar, vigilar y matar procesos.

---

## 5. El arranque del AdminServer

### 5.1 Leer antes de lanzar

```bash
cat $D/startWebLogic.sh
```

El de la raíz solo llama al de `bin/`. Ese es el que trabaja:

```bash
grep -n -E 'setDomainEnv|DERBY|Starting WLS|JAVA_HOME.*SERVER_CLASS' $D/bin/startWebLogic.sh
```

Lo que hace, en orden:

1. Carga **`setDomainEnv.sh`**, que deja preparado todo el entorno.
2. Si `DERBY_FLAG` vale `true`, arranca **Derby**, una base de datos de
   ejemplo que viene con WebLogic. Nadie la ha pedido, pero es así.
3. Escribe por pantalla la memoria, el classpath y la línea de Java completa.
4. Lanza `java ... weblogic.Server`.
5. Cuando Java termina, para Derby.

Ahora el script importante:

```bash
grep -n -E '^(WL_HOME|JAVA_HOME|DOMAIN_HOME|SERVER_CLASS)=|MEM_ARGS_64BIT=|USER_MEM_ARGS|setUserOverrides|commEnv|DERBY_FLAG=' $D/bin/setDomainEnv.sh
```

| Línea | Qué decide |
|---|---|
| `WL_HOME=`, `DOMAIN_HOME=` | Dónde está la instalación y dónde el dominio. |
| `. .../commEnv.sh` | Carga el entorno común de la instalación: de ahí sale el classpath de WebLogic. |
| `WLS_MEM_ARGS_64BIT="-Xms256m -Xmx512m"` | **La memoria por defecto** que propone el dominio: 512 MB de heap como máximo. |
| `USER_MEM_ARGS` | Si esa variable existe al arrancar, **sustituye entera** a la memoria por defecto. |
| `setUserOverrides.sh` | Si ese fichero existe en `bin/`, se carga. **Es el sitio correcto para poner nuestros cambios**, porque `setDomainEnv.sh` se regenera al actualizar el dominio y lo que se edite ahí se pierde. |
| `DERBY_FLAG` | Se pone a `true` si existe `derby.jar` en la instalación. |
| `SERVER_CLASS="weblogic.Server"` | La clase que se ejecuta. |

La cadena completa:

```
$D/startWebLogic.sh                       (atajo)
   └─ $D/bin/startWebLogic.sh             (el que trabaja)
         └─ . $D/bin/setDomainEnv.sh      (el entorno)
               └─ . commEnv.sh            (de la instalación)
               └─ . setUserOverrides.sh   (si existe: nuestros cambios)
         └─ startNetworkServer.sh         (Derby, si DERBY_FLAG=true)
         └─ java ... weblogic.Server      (el proceso)
```

Una sorpresa de este entorno, que conviene ver ya. La imagen de Oracle trae
definida la variable `USER_MEM_ARGS`:

```bash
echo "$USER_MEM_ARGS"
```

No lleva ningún `-Xmx`. Como sustituye **entera** a la memoria por defecto,
el `-Xmx512m` del script no se aplica, y la JVM decide sola: una cuarta parte
de la memoria de la máquina. Lo comprobaremos con el servidor arrancado. Es
un buen ejemplo de por qué no basta con leer el script: hay que mirar con qué
arranca de verdad.

Falta una pieza: **con qué usuario arranca**. Un servidor de WebLogic necesita
usuario y clave para arrancar, porque tiene que abrir la configuración de
seguridad. Los lee de aquí:

```bash
cat $D/servers/AdminServer/security/boot.properties
```

Están cifrados con la clave del dominio. Sin este fichero, el servidor
**pregunta el usuario y la clave por teclado**, y no arranca desatendido.

### 5.2 Arrancarlo

```bash
mkdir -p $D/servers/AdminServer/logs
nohup $D/startWebLogic.sh > $D/servers/AdminServer/logs/nohup.out 2>&1 &
tail -f $D/servers/AdminServer/logs/nohup.out
```

Tarda uno o dos minutos. Espera a ver esta línea y sal con `Ctrl+C`:

```
<Server state changed to RUNNING.>
```

Mientras arranca, fíjate en los **estados** por los que pasa:
`STARTING` → `STANDBY` → `STARTING` → `ADMIN` → `RESUMING` → `RUNNING`.

Ahora vuelve al principio de esa salida. Ahí está, escrito, todo lo que has
leído en los scripts:

```bash
head -30 $D/servers/AdminServer/logs/nohup.out | cut -c1-200
```

Busca `JAVA Memory arguments`, `CLASSPATH=` y, sobre todo, la línea que sigue
a **`Starting WLS with line:`**. Esa es la orden de Java real, con todas sus
opciones. Cuando un servidor no arranca como esperas, es lo primero que se
mira.

Y los procesos:

```bash
~/lab/procesos.sh
```

Compara con lo que leíste: dos `sh` encadenados, el `java` del AdminServer
colgando del segundo, y **Derby**, que ha arrancado sin que lo pidieras.
Fíjate también en la memoria del AdminServer frente a la del Node Manager.

Para ver la línea de Java completa de cada proceso:

```bash
~/lab/procesos.sh -l
```

Y la memoria con la que ha arrancado de verdad. Sustituye `<PID>` por el del
AdminServer:

```bash
jcmd <PID> VM.flags | tr ' ' '\n' | grep -E 'MaxHeapSize|InitialHeapSize|UseG1GC'
```

`MaxHeapSize` está en bytes. No son los 512 MB del script: es la cuarta parte
de la memoria de la máquina, por lo que vimos de `USER_MEM_ARGS`. Y el
recolector es G1, el que trae por defecto JDK 21.

Comprueba que responde:

```bash
curl -s -o /dev/null -w '%{http_code}\n' http://maquina-0.maquinas:7001/management/weblogic/latest/serverRuntime
```

Un `401` es buena señal: el servidor está vivo y pide usuario y clave.

### 5.3 Lo que ha aparecido al arrancar

```bash
ls -l $D/servers
ls -l $D/servers/AdminServer
ls -l $D/servers/AdminServer/logs
```

| Carpeta | Qué guarda |
|---|---|
| `logs/` | Los logs del servidor. Los vemos enseguida. |
| `security/` | `boot.properties`. |
| `data/` | Datos persistentes del servidor: el LDAP interno con los usuarios, los almacenes. |
| `tmp/`, `cache/` | Temporales. Se pueden borrar con el servidor parado. |

Tres logs distintos, que conviene no confundir:

| Fichero | Qué es |
|---|---|
| `AdminServer.log` | **El log del servidor.** Todo lo que hace WebLogic en este servidor. |
| `curso.log` | **El log del dominio.** Solo existe en el AdminServer, y recoge los mensajes importantes de **todos** los servidores. |
| `access.log` | Las peticiones HTTP, una por línea. |
| `nohup.out` | La salida estándar del proceso: lo que escribiría en pantalla. |

Mira el formato de una línea del log del servidor:

```bash
tail -3 $D/servers/AdminServer/logs/AdminServer.log
```

Cada campo va entre `< >`: fecha, **severidad** (`Info`, `Notice`, `Warning`,
`Error`), **subsistema**, máquina, servidor, hilo, usuario, y al final el
**código del mensaje** (`BEA-nnnnnn`) y el texto. Ese código es lo que se
busca en la documentación o en el soporte de Oracle.

---

## 6. La consola

La versión 15.1.1 trae la consola, pero **no la despliega**. Se hace una vez
por dominio, con el AdminServer arrancado:

```bash
cat $ORACLE_HOME/wlserver/server/bin/remote_console_deployment.py

echo "$TTYD_CLAVE" | wlst.sh $ORACLE_HOME/wlserver/server/bin/remote_console_deployment.py \
    t3://maquina-0.maquinas:7001 weblogic
```

El script es un ejemplo perfecto de WLST con conexión: se conecta al
AdminServer y despliega un `.war` que ya está en la instalación.

Abre en el navegador `https://weblogic-alumnoNN.ivanosuna.com/rconsole/` y
entra con `weblogic` y tu clave. Si aparece una ventana «Proveedores», pulsa
en **This Server**.

La consola tiene cuatro árboles. Los nombraremos así todo el curso:

| Árbol | Para qué |
|---|---|
| **Editar Árbol** | Cambiar la configuración del dominio. Lo que se guarda va al carrito. |
| **Configurar árbol de vista** | La misma configuración, solo para leer. |
| **Supervisar árbol** | El estado en ejecución, y las operaciones: arrancar, parar, suspender. |
| **Árbol de datos de seguridad** | Usuarios, grupos, roles y políticas. |

Acabas de hacer un cambio de configuración. Compruébalo en el fichero:

```bash
grep -n -A4 '<app-deployment>' $D/config/config.xml
```

Ese bloque no estaba hace cinco minutos. **No lo has escrito tú: lo ha
escrito el AdminServer.**

---

## 7. El arranque de un servidor gestionado

Ahora el camino largo: tú se lo pides al AdminServer, y él al Node Manager.

En la consola: **Supervisar árbol** → Entorno → Servidores → marca
`servidor1` → **Iniciar**.

Mientras arranca, sigue el log del Node Manager:

```bash
tail -f $D/nodemanager/nodemanager.log
```

Sal con `Ctrl+C` cuando veas `The server 'servidor1' is running now`. Lee lo
que ha ido escribiendo, porque es el proceso entero:

1. `Startup configuration properties saved to ...startup.properties`: el
   AdminServer le ha mandado las propiedades de arranque y él las guarda.
2. `Starting WebLogic server with command line: .../bin/startWebLogic.sh`:
   **el mismo script que el AdminServer.**
3. `Server output log file is ...servidor1.out`: adónde manda la salida.
4. `Starting to monitor Server curso::servidor1 with process id NNNN`: desde
   aquí lo vigila.

Si el script es el mismo, ¿cómo sabe que tiene que arrancar `servidor1` y no
el AdminServer? Porque el Node Manager le pasa el nombre y la dirección del
AdminServer en **variables de entorno** (`SERVER_NAME`, `ADMIN_URL`) antes de
llamarlo.

La cadena completa:

```
Consola ──HTTP──> AdminServer ──5556──> Node Manager
                                           └─ $D/bin/startWebLogic.sh     (con SERVER_NAME=servidor1)
                                                 └─ . setDomainEnv.sh
                                                 └─ java ... -Dweblogic.Name=servidor1 weblogic.Server
                                                        └─ se conecta al AdminServer y le pide la configuración
```

Compruébalo en los procesos. `servidor1` cuelga de un `sh`, y ese `sh` cuelga
**del Node Manager**:

```bash
~/lab/procesos.sh
```

Lo que el Node Manager guarda de cada servidor que arranca:

```bash
ls -l $D/servers/servidor1/data/nodemanager
cat $D/servers/servidor1/data/nodemanager/startup.properties
cat $D/servers/servidor1/data/nodemanager/servidor1.state; echo
cat $D/servers/servidor1/data/nodemanager/servidor1.pid; echo
```

| Fichero | Qué es |
|---|---|
| `startup.properties` | Cómo arrancarlo. Mira `AutoRestart=true` y `RestartMax=2`. |
| `boot.properties` | Usuario y clave de arranque: aquí los pone el Node Manager, no en `security/`. |
| `servidor1.pid` | El proceso que está vigilando. |
| `servidor1.state` | El último estado que le conoce. |

Y dónde ha ido la salida del servidor: a `servidor1.out`, no a un `nohup.out`.

```bash
ls -l $D/servers/servidor1/logs
grep -n -A1 'Starting WLS with line' $D/servers/servidor1/logs/servidor1.out | cut -c1-300
```

---

## 8. Dos experimentos

### 8.1 Matar un gestionado

Apunta el PID de `servidor1` y mátalo sin contemplaciones:

```bash
~/lab/procesos.sh | grep servidor1
kill -9 <PID>
tail -f $D/nodemanager/nodemanager.log
```

En segundos verás `Server failed so attempting to restart`. El Node Manager
lo levanta solo, porque **lo arrancó él** y tenía `AutoRestart=true`.

Ahora páralo bien, desde la consola (Supervisar árbol → Entorno → Servidores
→ `servidor1` → Cerrar → forzar el cierre). Esta vez **no** vuelve a arrancar: el
Node Manager distingue entre un servidor que se ha caído y uno que alguien ha
parado.

Vuelve a arrancarlo desde la consola antes de seguir.

### 8.2 ¿Y el AdminServer?

Mira de quién cuelga el AdminServer:

```bash
~/lab/procesos.sh
```

No cuelga del Node Manager. Lo arrancaste tú a mano, así que si muere,
**nadie lo levanta**. No lo mates ahora; quédate con la pregunta.

---

## 9. Preguntas

1. ¿Por qué `servidor2` aparece en la consola si en `maquina-1` no hay ni
   dominio?
2. ¿Qué pasaría si editases `config.xml` a mano con el AdminServer arrancado
   y luego hicieses un cambio desde la consola?
3. Si quisieras dar 1 GB de heap a `servidor1`, ¿dónde lo pondrías: en
   `setDomainEnv.sh`, en `setUserOverrides.sh` o en la configuración del
   servidor en la consola? ¿Qué diferencia hay entre los tres sitios?
4. Si se pierde `SerializedSystemIni.dat`, ¿qué deja de funcionar?
5. El Node Manager arranca los gestionados con `startWebLogic.sh`. ¿Para qué
   existe entonces `startManagedWebLogic.sh`?

---

## Chuleta

```bash
# Ver qué hay arrancado
~/lab/procesos.sh

# Node Manager
nohup $D/bin/startNodeManager.sh > $D/nodemanager/nohup.out 2>&1 &
$D/bin/stopNodeManager.sh

# AdminServer
nohup $D/startWebLogic.sh > $D/servers/AdminServer/logs/nohup.out 2>&1 &
$D/bin/stopWebLogic.sh

# Logs
tail -f $D/servers/AdminServer/logs/AdminServer.log
tail -f $D/servers/servidor1/logs/servidor1.log
tail -f $D/nodemanager/nodemanager.log
```

Si reinician tu máquina, los procesos se pierden pero el dominio no: vuelve a
arrancar el Node Manager y el AdminServer con las dos órdenes de arriba, y
`servidor1` desde la consola.
