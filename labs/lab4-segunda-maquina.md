# Laboratorio 4 — Llevar el dominio a la segunda máquina

Objetivo: que `servidor2` arranque en `maquina-1` y forme clúster con
`servidor1`. Para eso `maquina-1` necesita **su copia del dominio**, y la
herramienta para llevarla es `pack` / `unpack`.

Necesitas los laboratorios 1 a 3 terminados: `servidor1` en `RUNNING`,
`cursoDS` en `Running` y `visitas` desplegada sobre `cluster1`.

Vas a usar los **dos terminales**: el de `maquina-0` (`/terminal/0/`) y el de
`maquina-1` (`/terminal/1/`). Cada bloque dice en cuál se ejecuta.

## 0. De dónde partimos

El dominio ya **sabe** que existe `servidor2`: lo declaró el script del
laboratorio 1.

```bash
# en maquina-0
grep -B2 -A10 '<name>servidor2</name>' $D/config/config.xml | head -20
```

Ahí están su máquina (`maquina-1`), su dirección (`maquina-1.maquinas`), su
puerto (8001) y su clúster. Lo que falta no es configuración: es que en
`maquina-1` **no hay nada**.

```bash
# en maquina-1
ls /u01/oracle/user_projects/
ls /u01/oracle/user_projects/domains 2>&1
```

Las dos máquinas comparten la **instalación** (el mismo `ORACLE_HOME`, porque
salen de la misma imagen), pero **no comparten el disco de los dominios**. Es
la situación normal con dos servidores físicos o dos máquinas virtuales.

> **Idea clave.** La configuración del dominio tiene un único dueño: el
> AdminServer. Los gestionados guardan una **copia** en su máquina, que el
> AdminServer les actualiza. `pack`/`unpack` sirve para crear esa primera
> copia; a partir de ahí se mantiene sola.

---

## 1. `pack`: empaquetar el dominio

```bash
# en maquina-0
mkdir -p /tmp/plantilla
$ORACLE_HOME/oracle_common/common/bin/pack.sh -managed=true \
    -domain=$D \
    -template=/tmp/plantilla/curso-gestionado.jar \
    -template_name="curso para gestionados"
ls -l /tmp/plantilla
```

`-managed=true` es lo importante: saca **sólo lo que necesita una máquina de
gestionados**, no el dominio entero.

Míralo por dentro. Un `.jar` es un ZIP:

```bash
# en maquina-0
unzip -l /tmp/plantilla/curso-gestionado.jar | head -80
```

Son unos 75 ficheros. Entre ellos:

```
     7860  bin/startWebLogic.sh
  1223422  lib/postgresql-42.7.15.jar
      134  nm_password.properties
     5973  _apps_/visitas.war
       80  SerializedSystemIni.dat
     6775  config/config.xml
     1222  config/jdbc/cursoDS-8091-jdbc.xml
```

Busca en la lista y contesta:

| ¿Está…? | Por qué importa |
|---|---|
| `config/config.xml` y `config/jdbc/cursoDS-…-jdbc.xml` | La copia inicial de la configuración. |
| `SerializedSystemIni.dat` | **La clave de cifrado del dominio.** Sin ella, `maquina-1` no podría descifrar ninguna contraseña. |
| `nm_password.properties` | El usuario y la clave con que el AdminServer habla con el Node Manager. |
| los scripts de `bin/` | `startWebLogic.sh`, `setDomainEnv.sh`… el Node Manager los necesita para arrancar el servidor. |
| `lib/postgresql-42.7.15.jar` | **El driver viaja con la plantilla.** Todo lo que haya en `$D/lib` se empaqueta. |
| `_apps_/visitas.war` | Las aplicaciones desplegadas también. |
| los logs, `servers/servidor1/…` | No están: son datos de cada servidor, no del dominio. |

> **Ojo con este fichero.** Lleva la clave de cifrado y las contraseñas
> cifradas con ella. Quien lo tenga puede montar un servidor que el dominio
> reconocerá como propio. Se transporta por un canal seguro y se borra al
> terminar.

---

## 2. Llevar la plantilla a `maquina-1`

En un servidor real sería un `scp`. Aquí no hay `ssh` entre las máquinas, así
que usamos un servidor web mínimo que trae el propio JDK: `jwebserver`.

En `maquina-0`, sirve la carpeta (se queda en primer plano; se para con
`Ctrl+C`):

```bash
# en maquina-0
jwebserver -b 0.0.0.0 -p 9000 -d /tmp/plantilla
```

En `maquina-1`, descárgala:

```bash
# en maquina-1
mkdir -p /tmp/plantilla && cd /tmp/plantilla
curl -fsSO http://maquina-0.maquinas:9000/curso-gestionado.jar
ls -l
```

En el terminal de `maquina-0` verás pasar la descarga:

```
Serving /tmp/plantilla and subdirectories on 0.0.0.0 (all interfaces) port 9000
10.10.189.186 - - [17/Dec/2026:06:21:45 +0000] "GET /curso-gestionado.jar HTTP/1.1" 200 -
```

Vuelve a `maquina-0`, **para el servidor web** con `Ctrl+C`, y comprueba que
el fichero ha llegado entero comparando la suma en las dos máquinas:

```bash
# en las dos máquinas: tiene que salir lo mismo
sha256sum /tmp/plantilla/curso-gestionado.jar
```

> Lo acabamos de servir **sin cifrar y sin contraseña** durante unos
> segundos, dentro de una red cerrada de laboratorio. Es justo lo que no se
> hace con este fichero en un entorno real.

---

## 3. `unpack`: crear el dominio en `maquina-1`

```bash
# en maquina-1
$ORACLE_HOME/oracle_common/common/bin/unpack.sh \
    -template=/tmp/plantilla/curso-gestionado.jar \
    -domain=/u01/oracle/user_projects/domains/curso

export D=/u01/oracle/user_projects/domains/curso
echo 'export D=/u01/oracle/user_projects/domains/curso' >> ~/.bashrc
ls -l $D
```

`unpack` termina así:

```
<< write Domain to "/u01/oracle/user_projects/domains/curso"
..................................................
>>  succeed: write Domain to "/u01/oracle/user_projects/domains/curso"
<< close template
>>  succeed: close template
```

La misma ruta que en `maquina-0`. No es obligatorio, pero es lo que espera
todo el mundo y evita errores.

`unpack` ha escrito en **dos** sitios. Además del dominio, ha dejado las
aplicaciones que iban en la plantilla en una carpeta aparte:

```bash
# en maquina-1
find /u01/oracle/user_projects/applications
```

> Si repites `unpack` tras un intento fallido, borra antes esa carpeta
> (`rm -rf /u01/oracle/user_projects/applications`). Si no, se niega con el
> error `60304: Applications directory is not empty`.

Compara con el dominio de `maquina-0`:

```bash
# en maquina-1
ls $D/config
ls $D/servers
ls $D/security
ls $D/lib
grep -E 'ListenAddress|ListenPort|SecureListener|DomainsFile|StartScript' $D/nodemanager/nodemanager.properties
```

Tres cosas que mirar:

- **No hay `config/config.xml`**, sólo un `config_bootstrap.xml`. El
  gestionado no arranca con una configuración propia: se la pide al
  AdminServer la primera vez, y entonces la guarda.
- **`ListenAddress=maquina-1.maquinas`** en el Node Manager. Nadie lo ha
  escrito: `unpack` ha mirado en qué máquina del dominio está y ha puesto la
  dirección que le corresponde. En `maquina-0` ese mismo fichero dice
  `maquina-0.maquinas`.
- **El driver ya está en `lib/`.**

Borra la plantilla de las dos máquinas: ya ha cumplido.

```bash
# en las dos máquinas
rm -rf /tmp/plantilla
```

---

## 4. El driver, otra vez

El origen de datos `cursoDS` tiene como destino `cluster1`, y `servidor2` es
de `cluster1`. Va a intentar crear su pool en cuanto arranque, y para eso
necesita el driver **en su máquina**.

Esta vez ha venido dentro de la plantilla. Compruébalo igual que en el
laboratorio 2:

```bash
# en maquina-1
ls -l $D/lib
echo "9776fca62dfc84f312d5c1aff9791f6f3cf56d518a8eca4a3a8dca7a95ef8881  $D/lib/postgresql-42.7.15.jar" | sha256sum -c -
```

Pero eso vale para **hoy**. La plantilla es una foto del momento en que
hiciste `pack`. Si mañana cambias el driver en `maquina-0`, a `maquina-1` no
le llega: `$D/lib` no lo reparte el AdminServer. Hay que copiarlo a mano en
cada máquina y reiniciar sus servidores.

> **Idea clave.** El driver es de **cada máquina**, y el pool es de **cada
> servidor**. Un origen de datos con destino a un clúster de dos servidores
> son dos pools independientes: si el máximo es 5, la base de datos puede
> recibir hasta 10 conexiones.

---

## 5. Arrancar el Node Manager de `maquina-1`

```bash
# en maquina-1
nohup $D/bin/startNodeManager.sh > $D/nodemanager/nohup.out 2>&1 &
tail -5 $D/nodemanager/nohup.out
```

Tiene que acabar con `Plain socket listener started on port 5556`.

Compruébalo desde el otro lado, que es desde donde importa:

```bash
# en maquina-0
timeout 5 bash -c '</dev/tcp/maquina-1.maquinas/5556' && echo "el Node Manager de maquina-1 escucha"
```

Si responde, el AdminServer ya puede pedirle que arranque servidores.

---

## 6. Arrancar `servidor2`

En la consola: **Supervisar árbol** → Entorno → **Servidores**.

`servidor2` aparece como «Inaccesible»: el AdminServer no ha podido hablar
con él, porque no existe ningún proceso. Marca su casilla y pulsa
**Iniciar**.

![servidor2, antes de arrancarlo](img/lab4-01-servidores.png)

La consola contesta «Se ha creado una tarea para iniciar servidor2». La
tabla no se actualiza sola: usa el botón de **recargar** (la flecha circular,
arriba a la derecha de la tabla) hasta que el estado sea «En ejecución» y la
columna Máquina Actual diga `maquina-1`. Tarda medio minuto.

![Los tres servidores en ejecución](img/lab4-02-arrancado.png)

Síguelo desde `maquina-1` mientras arranca:

```bash
# en maquina-1
tail -f $D/servers/servidor2/logs/servidor2.out
```

Cuando esté en `RUNNING`, mira qué ha aparecido:

```bash
# en maquina-1
ls $D/servers/servidor2
ls $D/servers/servidor2/stage $D/servers/servidor2/stage/visitas
grep -A1 'BEA-000395' $D/servers/servidor2/logs/servidor2.log | cut -c1-300
ls $D/config
```

`procesos.sh` sólo lo descargaste en `maquina-0`. Si quieres ver aquí el
árbol de procesos, tráelo:

```bash
# en maquina-1
mkdir -p ~/lab && cd ~/lab
curl -fsSLO https://raw.githubusercontent.com/IvanciniGT/formacionWeblogic2/main/labs/recursos/procesos.sh
chmod +x procesos.sh && ./procesos.sh
```

Cuatro cosas que comprobar:

0. **Ahora sí hay `config/config.xml`** en `maquina-1`. Antes de arrancar no
   estaba: `servidor2` se lo ha pedido al AdminServer y ha guardado su copia.

1. **El driver se ha cargado** (mensaje `BEA-000395`).
2. **`visitas.war` ha llegado solo** a `servers/servidor2/stage/`. Nadie lo ha
   copiado: lo ha enviado el AdminServer porque el despliegue es en modo
   *stage* y el destino es el clúster.
3. **El pool está arriba en los dos**:

```bash
# en maquina-0
for s in servidor1 servidor2; do
  curl -s -u "weblogic:$TTYD_CLAVE" \
    "http://maquina-0.maquinas:7001/management/weblogic/latest/domainRuntime/serverRuntimes/$s/JDBCServiceRuntime/JDBCDataSourceRuntimeMBeans/cursoDS?links=none&fields=name,state,currCapacity"
  echo
done
```

---

## 7. El clúster, funcionando

### 7.1 Se han visto

```bash
# en maquina-0
grep -o 'BEA-000111> <[^>]*' $D/servers/servidor1/logs/servidor1.log | cut -c1-200
```

`Adding servidor2 … to cluster:cluster1 view`: `servidor1` ha añadido a
`servidor2` a su lista de miembros. En el log de `servidor2` está la línea
simétrica. Nadie ha configurado nada para que se encuentren: cada uno
conocía la dirección del otro por el `config.xml`.

Pregúntaselo al propio clúster:

```bash
# en maquina-0
curl -s -u "weblogic:$TTYD_CLAVE" \
  "http://maquina-0.maquinas:7001/management/weblogic/latest/domainRuntime/serverRuntimes/servidor1/clusterRuntime?links=none&fields=aliveServerCount,serverNames"
```

En la consola está en **Supervisar árbol** → Entorno → **Clusters**.

### 7.2 Quién atiende

Abre `https://weblogic-alumnoNN.ivanosuna.com/visitas/estado.jsp` y recarga
varias veces. La primera fila, «Servidor de WebLogic», va alternando entre
`servidor1` y `servidor2`.

Lo mismo desde el terminal, veinte peticiones seguidas:

```bash
# en maquina-0
for i in $(seq 1 20); do curl -s http://aplicacion:8001/visitas/estado.jsp | grep -o 'servidor[12]' | head -1; done | sort | uniq -c
```

```
      7 servidor1
     13 servidor2
```

No sale mitad y mitad exacto, ni tiene por qué.

`aplicacion` es el balanceador que hay delante de los dos servidores. No es
WebLogic quien reparte: WebLogic sólo ofrece dos servidores que responden
igual.

Firma un par de veces en `/visitas/` y busca las firmas en los dos logs:

```bash
# en maquina-0
grep -c 'Visita registrada' $D/servers/servidor1/logs/servidor1.log
# en maquina-1
grep -c 'Visita registrada' $D/servers/servidor2/logs/servidor2.log
```

### 7.3 Se cae uno

```bash
# en maquina-0: el PID de servidor1
cat $D/servers/servidor1/data/nodemanager/servidor1.pid
kill -9 $(cat $D/servers/servidor1/data/nodemanager/servidor1.pid)
```

Lanza peticiones justo después:

```bash
# en maquina-0
for i in $(seq 1 10); do curl -s -o /dev/null -w '%{http_code} ' --max-time 5 http://aplicacion:8001/visitas/; done; echo
```

Salen mezclados `200` y `000` (sin respuesta). En la prueba de este
laboratorio:

```
000 200 000 000 000 000 000 200 000 000
```

Los `200` son de `servidor2`: el clúster sigue dando servicio y los datos
están, porque viven en la base de datos. Los `000` son peticiones que el
balanceador ha seguido mandando a `servidor1`, que ya no escucha.

Ése es el punto: **WebLogic ha hecho su parte y el balanceador no**. El que
tenemos delante es el más simple posible, reparte a ciegas entre las dos
máquinas y no comprueba si el servidor responde. Uno de verdad (Oracle HTTP
Server con el plugin de WebLogic, o cualquiera con comprobación de salud)
deja de enviar tráfico al servidor caído en cuanto falla la primera
petición.

Repite el bucle pasados veinte segundos: todo `200` otra vez.

**No es que el balanceador se haya dado cuenta.** Sigue mandando la mitad de
las peticiones a `maquina-0`, igual que antes. Lo que ha cambiado es que
`servidor1` ha vuelto, como vas a ver ahora.

Y ahora mira el Node Manager de `maquina-0`:

```bash
# en maquina-0
tail -8 $D/nodemanager/nodemanager.log | cut -c1-200
cat $D/servers/servidor1/data/nodemanager/servidor1.pid
```

**Lo ha vuelto a arrancar él solo**, en pocos segundos, y el PID es otro.
Es lo mismo que viste en el laboratorio 1. Por eso las peticiones han dejado
de fallar: el servidor ha vuelto, no es que alguien lo haya apartado.

Compruébalo con la contraprueba. Para `servidor1` **bien**, desde la consola:
**Supervisar árbol** → Entorno → Servidores → marca `servidor1` → **Cerrar**
→ **Forzar cierre ahora**. Esta vez el Node Manager no lo levanta, porque
sabe que la parada es pedida. Repite el bucle de peticiones, ahora y dentro
de un minuto: sigue fallando más o menos la mitad, y seguirá así hasta que
alguien arranque el servidor.

Vuelve a arrancarlo desde la consola antes de seguir.

> **Idea clave.** El clúster de WebLogic pone los servidores, pero no decide
> a cuál va cada petición. Eso lo hace lo que haya delante, y la alta
> disponibilidad que ve el usuario depende de que ese componente sepa quién
> está vivo. En un entorno real es Oracle HTTP Server con el plugin de
> WebLogic, un balanceador con comprobación de salud contra
> `/weblogic/ready`, o las sondas de disponibilidad de Kubernetes.

---

## 8. Preguntas

1. Has copiado la clave de cifrado del dominio a `maquina-1`. ¿Qué pasaría si
   en vez de eso hubieras creado en `maquina-1` un dominio nuevo con el mismo
   nombre y el mismo script?
2. Mañana cambias el máximo del pool de `cursoDS` en la consola. ¿Tienes que
   repetir `pack`/`unpack`? ¿Cómo le llega el cambio a `servidor2`?
3. ¿Y si actualizas el driver de PostgreSQL? ¿Le llega solo a `maquina-1`?
4. El AdminServer se cae. ¿Sigue funcionando `/visitas/`? ¿Puedes arrancar un
   `servidor2` que estaba parado?
5. ¿Cuántas conexiones puede llegar a abrir ahora el dominio contra
   PostgreSQL? ¿Dónde lo comprobarías desde la base de datos?

---

## Chuleta

```bash
# Empaquetar para una máquina de gestionados (en la máquina del AdminServer)
$ORACLE_HOME/oracle_common/common/bin/pack.sh -managed=true -domain=$D \
    -template=/tmp/plantilla/curso-gestionado.jar -template_name="curso"

# Desempaquetar (en la máquina nueva)
$ORACLE_HOME/oracle_common/common/bin/unpack.sh \
    -template=/tmp/plantilla/curso-gestionado.jar \
    -domain=/u01/oracle/user_projects/domains/curso

# Node Manager de la máquina nueva
nohup $D/bin/startNodeManager.sh > $D/nodemanager/nohup.out 2>&1 &
```
