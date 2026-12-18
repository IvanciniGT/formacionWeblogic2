# Laboratorio 6 — La aplicación buena, alta disponibilidad y diagnóstico

Objetivo: desplegar la versión Jakarta de la aplicación, comprobar que el
clúster aguanta la caída de un servidor, y **provocar averías a propósito**
para aprender a reconocer cada una: pool agotado, hilo atascado, CPU al 100 %
y memoria.

Necesitas los laboratorios 1 a 5 terminados: los **dos** servidores en
`RUNNING`, `cursoDS` en `Running` en ambos, y `curso-javax` ya retirada.

En cada avería sigue el mismo orden, que es el del trabajo real:

1. **El síntoma**: qué ve el usuario.
2. **Dónde mirar**: qué dato lo confirma.
3. **La causa**: qué línea, qué hilo, qué recurso.
4. **Qué puede hacer el administrador** mientras desarrollo lo arregla.

Dos atajos para todo el laboratorio:

```bash
# en maquina-0
B=http://maquina-0.maquinas:7001/management/weblogic/latest
S1=http://maquina-0.maquinas:8001/curso      # servidor1, directo
S2=http://maquina-1.maquinas:8001/curso      # servidor2, directo
```

Las averías se provocan **contra un servidor concreto** (`$S1`), para saber
dónde mirar. Por el balanceador no sabrías a cuál le ha tocado.

Los mismos botones están en la página `/curso/averias` de la aplicación, por
si prefieres pulsarlos; pero por el navegador no eliges servidor.

![La página de averías](img/lab6-06-averias.png)

---

## 1. Desplegar la versión buena

```bash
# en maquina-0
cd /u01/oracle/user_projects/apps
curl -fsSLO https://raw.githubusercontent.com/IvanciniGT/formacionWeblogic2/main/labs/recursos/curso.war
```

En la consola: **Editar Árbol** → Despliegues → **Despliegues de
aplicación** → **Nuevo**, con el formulario de siempre:

| Campo | Valor |
|---|---|
| Nombre | `curso` |
| Destinos | `cluster1`, pasado a «Seleccionados» |
| Cargar | **Apagado** |
| Ruta de Acceso de Origen | `/u01/oracle/user_projects/apps/curso.war` |
| Durante el despliegue | **Iniciar aplicación** |

**Crear**, y en el carrito, **Confirmar Cambios**.

Repite la comprobación del laboratorio 5:

```bash
for p in "" salud sesion bd jms averias protegido; do
  printf '%-12s ' "/curso/$p"; curl -s -o /dev/null -w '%{http_code}\n' http://aplicacion:8001/curso/$p
done
curl -s -u "weblogic:$TTYD_CLAVE" \
  "$B/domainRuntime/serverRuntimes/servidor1/applicationRuntimes/curso/componentRuntimes/servidor1_%2Fcurso/servlets?links=none&fields=servletName"
```

Todo `200` (y `401` en `protegido`), y ahora el servidor **sí ve los
servlets**: `Sesion`, `Inicio`, `Salud`, `BaseDatos`, `Averias`…

Abre `https://weblogic-alumnoNN.ivanosuna.com/curso/` y recorre el menú. La
portada dice qué servidor te ha atendido y cuánta memoria tiene.

![La portada de la aplicación](img/lab6-04-portada.png)

| Página | Para qué la usamos |
|---|---|
| `/curso/sesion` | Un contador guardado en la sesión. |
| `/curso/bd` | Pide una conexión al pool y dice cuánto ha tardado. |
| `/curso/jms` | Envía y recibe mensajes de una cola. Hoy falla: la cola no existe aún. |
| `/curso/averias` | Los botones para romper cosas. |
| `/curso/salud` | Una línea de texto: `ok` y el nombre del servidor. |

---

## 2. Alta disponibilidad: la sesión sobrevive

Abre `/curso/sesion` en el navegador y recarga unas cuantas veces. El número
grande sube, y debajo va la lista de qué servidor atendió cada visita:
unas veces `servidor1`, otras `servidor2`.

![El contador, atendido por los dos servidores](img/lab6-05-sesion.png)

Eso ya es notable: el contador vive **en la memoria del servidor**, no en la
base de datos, y aun así los dos servidores conocen el mismo valor. Es la
**replicación de sesión en memoria**: cada vez que la aplicación guarda algo
en la sesión, el servidor que la tiene (el *primario*) envía una copia a
otro (el *secundario*).

Lo ha pedido la aplicación en su `weblogic.xml`:

```xml
<persistent-store-type>replicated_if_clustered</persistent-store-type>
```

Ahora mata uno. Apunta por dónde va tu contador y:

```bash
# en maquina-0
kill -9 $(cat $D/servers/servidor1/data/nodemanager/servidor1.pid)
```

Recarga `/curso/sesion`. Puede que la primera recarga falle o tarde (el
balanceador aún mandaba peticiones al muerto). A la siguiente, **el contador
sigue donde estaba**.

Cuántas sesiones tiene cada servidor, y de cuántas es primario:

```bash
for s in servidor1 servidor2; do
  curl -s -u "weblogic:$TTYD_CLAVE" "$B/domainRuntime/serverRuntimes/$s/clusterRuntime?links=none&fields=primaryCount,secondaryCount,aliveServerCount"; echo
done
```

> **Idea clave.** La alta disponibilidad no la da el clúster por sí solo.
> Hacen falta tres cosas a la vez: que la aplicación pida sesión replicada,
> que lo que guarda en ella sea *serializable*, y que delante haya un
> balanceador que mande al usuario a otro servidor. Aquí las tres se cumplen…
> la tercera, a medias, como vas a ver ahora.

### Y cuando el servidor vuelve, el contador se pierde

Sigue recargando mientras el Node Manager levanta `servidor1` (medio minuto).
En cuanto vuelve, **el contador empieza otra vez en 1**. La sesión no se ha
borrado: sigue en `servidor2`. Se pierde porque la petición ha ido al
servidor equivocado.

La galleta `JSESSIONID` lleva escrito, al final, quién tiene la sesión:
`!primario!secundario`. Mírala en las herramientas del navegador:

| Momento | Final de la galleta | Qué significa |
|---|---|---|
| Los dos vivos | `!servidor1!servidor2` | La sesión está en los dos. Atienda quien atienda, la tiene. |
| Muere `servidor1` | `!servidor2!NONE` | `servidor2` se queda de primario y no tiene a quién copiársela. |
| Vuelve `servidor1`, vacío | `!servidor1!NONE` | Le llega una petición con «secundario: ninguno». No tiene la sesión ni sabe a quién pedírsela: crea una nueva. |

(En la galleta no salen los nombres, sino un número por servidor.)

El culpable es nuestro balanceador, que reparte a ciegas. Un *proxy* de
WebLogic —el *plugin* de Oracle HTTP Server o de Apache— lee esa galleta y
manda cada petición **a su primario**; con él, la petición habría ido a
`servidor2` y el contador habría seguido. Es la tercera condición de la idea
clave: no vale cualquier balanceador, tiene que entender de sesiones.

Espera a que el Node Manager levante `servidor1` antes de seguir (unos 30
segundos): `curl -s $S1/salud`.

---

## 3. Avería: el pool de conexiones se agota

> **Si has abierto un terminal nuevo**, vuelve a pegar las tres variables del
> principio; sólo viven en el terminal donde se teclearon. Lo mismo vale para
> las funciones `pool` e `hilos` y para `$P` que irás definiendo.
>
> ```bash
> B=http://maquina-0.maquinas:7001/management/weblogic/latest
> S1=http://maquina-0.maquinas:8001/curso
> S2=http://maquina-1.maquinas:8001/curso
> ```

### 3.1 El síntoma

Mira cómo está el pool de `servidor1`:

```bash
pool() { curl -s -u "weblogic:$TTYD_CLAVE" "$B/domainRuntime/serverRuntimes/servidor1/JDBCServiceRuntime/JDBCDataSourceRuntimeMBeans/cursoDS?links=none&fields=state,currCapacity,activeConnectionsCurrentCount,numAvailable,waitingForConnectionCurrentCount,failedReserveRequestCount,leakedConnectionCount"; echo; }
pool
```

Provoca la fuga: la aplicación saca 5 conexiones y **no las devuelve**.

```bash
curl -s "$S1/averias?tipo=conexiones&n=5" | grep -o '[0-9]* conexiones sacadas[^<]*'
pool
```

`activeConnectionsCurrentCount: 5`, `numAvailable: 0`. El máximo del pool es
5: no queda ninguna.

Ahora haz de usuario:

```bash
time curl -s "$S1/bd" | grep -o 'PoolLimitSQLException.*' | sed 's/<[^>]*>//g' | cut -c1-200
```

Tarda **diez segundos** y falla con `No resources currently available in
pool cursoDS`. Mientras espera, lanza `pool` desde el **otro terminal** de
`maquina-0`: el estado pasa a `Overloaded` y hay una petición en
`waitingForConnectionCurrentCount`.

Esos diez segundos son el **Timeout de Reserva de Conexión** del pool
(*Connection Reserve Timeout*): lo que un hilo espera por una conexión antes
de rendirse. Lo vas a ver en la consola en el punto 3.3.

### 3.2 Dónde mirar, y dónde no

```bash
grep -c 'PoolLimitSQLException' $D/servers/servidor1/logs/servidor1.log
curl -s "$S2/bd" | grep -o 'Conexion obtenida[^<]*'
```

- **En el log del servidor no hay nada.** La aplicación ha capturado el
  error y lo ha pintado en la página. Es lo habitual: un pool agotado se
  encuentra en la **monitorización**, no en el log.
- **`servidor2` funciona perfectamente.** Su pool es otro. Por eso el fallo
  parece intermitente al usuario: depende de a qué servidor le mande el
  balanceador.

El dato que delata una fuga, y no simple falta de capacidad: las conexiones
están **en uso pero nadie está trabajando**. La base de datos está ociosa y
el servidor no tiene carga.

### 3.3 Que WebLogic encuentre al culpable

Dos parámetros del pool, los dos **dinámicos**:

| Campo de la consola | Valor | Qué hace |
|---|---|---|
| **Timeout de Conexión Inactiva** (*Inactive Connection Timeout*) | `20` | Una conexión reservada que lleva 20 s sin usarse se le quita a quien la tenga y vuelve al pool. |
| **Tipo de Perfil** (*Profile Type*) | `0x10` | Registra las fugas de conexión. |

El Tipo de Perfil no tiene que ver con los logs: es una **máscara de bits**
que dice qué diagnósticos recoge el pool sobre el uso de sus conexiones. Se
suman los que se quieran; por defecto no recoge ninguno, porque cuesta.

| Perfil | Hexadecimal | Decimal |
|---|---|---|
| Ninguno (por defecto) | `0x000` | 0 |
| Uso de conexiones | `0x004` | 4 |
| Espera de reserva | `0x008` | 8 |
| **Fuga de conexiones** | **`0x010`** | **16** |
| Fallo de reserva | `0x020` | 32 |
| Entrada en caché de sentencias | `0x040` | 64 |
| Uso de sentencias | `0x080` | 128 |
| Último uso de la conexión | `0x100` | 256 |
| Uso multihilo | `0x200` | 512 |
| Uso de `unwrap` | `0x400` | 1024 |
| Fuga en transacción local | `0x800` | 2048 |
| Todos | `0xFFF` | 4095 |

En la consola, **Editar Árbol** → Servicios → Orígenes de datos → `cursoDS`:

1. Pestaña **Pool de conexiones**, subpestaña **Avanzado**. Cambia **Timeout
   de Conexión Inactiva** de `0` a `20` y pulsa **Guardar**. Justo debajo
   está el **Timeout de Reserva de Conexión**, con sus `10` segundos.

   ![Los parámetros avanzados del pool](img/lab6-01-timeout.png)

2. Pestaña **Diagnóstico**. El campo **Tipo de Perfil** muestra `0x0`: la
   consola lo pide **en hexadecimal**. Escribe `0x10` y pulsa **Guardar**.

   ![El tipo de perfil, en hexadecimal](img/lab6-02-perfil.png)

3. En el carrito, **Confirmar Cambios**.

En el fichero queda en decimal: `grep -E 'inactive|profile' $D/config/jdbc/cursoDS*-jdbc.xml`
enseña `<profile-type>16</profile-type>`.

Espera medio minuto y mira:

```bash
pool
grep 'BEA-001592' $D/servers/servidor1/logs/servidor1.log | cut -c1-30,300-520
```

`Forcibly releasing inactive connection … back into the data source
connection pool`, cinco veces. Las conexiones han vuelto
(`numAvailable: 5`) y `leakedConnectionCount` vale 5.

> **Cuidado con este parámetro.** Es un parche, no un arreglo. Si una
> consulta legítima tarda más que ese tiempo, WebLogic también le quita la
> conexión. Sirve para sobrevivir mientras desarrollo corrige el código, con
> un valor holgado.

Deja el botón de la aplicación en su sitio: `curl -s "$S1/averias?tipo=devolver" > /dev/null`.

---

## 4. Avería: un hilo atascado

### 4.1 Bajar el umbral

WebLogic marca un hilo como **STUCK** cuando lleva más de 600 segundos con la
misma petición. Para no esperar diez minutos, lo bajamos a 60.

Este parámetro no está en la consola nueva. Se cambia con **WLST**, conectado
al AdminServer. Entra en modo interactivo:

```bash
wlst.sh
```

Y teclea, línea a línea (pega tu clave donde dice `TU_CLAVE`; es la de
`echo $TTYD_CLAVE`):

```python
connect('weblogic', 'TU_CLAVE', 't3://maquina-0.maquinas:7001')
edit()
startEdit()
cd('/Servers/servidor1')
ls()
print cmo.getStuckThreadMaxTime(), cmo.getStuckThreadTimerInterval()
cmo.setStuckThreadMaxTime(60)
cmo.setStuckThreadTimerInterval(30)
save()
activate(block='true')
exit()
```

Es lo mismo que haces en la consola, con sus mismos pasos: `startEdit()` es
abrir el carrito, `activate()` es confirmarlo. `cd` y `ls` recorren la
configuración como si fueran carpetas.

**Este cambio no es dinámico.** Compruébalo:

```bash
grep -n 'stuck' $D/config/config.xml
curl -s -u "weblogic:$TTYD_CLAVE" "$B/domainRuntime/serverRuntimes/servidor1?links=none&fields=restartRequired"; echo
```

Está en el `config.xml`, pero el servidor dice `restartRequired: true`: lo
ha guardado y no lo está usando. El propio WLST lo avisó al activar
(«*that require server re-start*»).

La consola también lo sabe. Ve a **Supervisar árbol** → Entorno →
**Servidores**: hay una franja naranja, «Es necesario reiniciar uno o varios
servidores», y la columna **¿Reiniciar?** de `servidor1` dice `true`.

Reinícialo ahí mismo:

1. Marca la casilla de `servidor1`.
2. **Cerrar** → **Forzar cierre ahora**.
3. Recarga la tabla hasta que deje de estar «En ejecución».
4. Marca otra vez la casilla y pulsa **Iniciar**.

![El aviso de reinicio y el menú Cerrar](img/lab6-03-reiniciar.png)

Espera a que vuelva: `curl -s $S1/salud`.

### 4.2 Provocarlo y verlo

```bash
# Una petición que tarda 150 segundos. La dejamos en segundo plano.
curl -s -o /dev/null "$S1/averias?tipo=hilo&segundos=150" &

hilos() { curl -s -u "weblogic:$TTYD_CLAVE" "$B/domainRuntime/serverRuntimes/servidor1/threadPoolRuntime?links=none&fields=executeThreadTotalCount,executeThreadIdleCount,hoggingThreadCount,stuckThreadCount,queueLength,healthState"; echo; }
hilos
```

En la consola son los mismos datos: **Supervisar árbol** → Entorno →
Servidores → `servidor1` → pestaña **Threads**. Allí se llaman «Total de
Threads de Ejecución», «ExecuteThreads inactivo», «Recuento de Threads
Acaparados» y «Longitud de la Cola». Esa pestaña no enseña el número de
atascados; ese dato sale por REST y en la salud del servidor.

Repite `hilos` cada medio minuto:

| Momento | Qué ves |
|---|---|
| Enseguida | `hoggingThreadCount: 1`. Un hilo «acaparando»: lleva más de lo normal. Todavía no es una alarma. |
| Pasados 60–90 s | `stuckThreadCount: 1` y `healthState` pasa de `ok` a **`warn`**, con el síntoma `STUCK_THREADS`. |
| Al volver la petición | Todo vuelve a `ok`. |

El servidor entero cambia de estado de salud:

```bash
curl -s -u "weblogic:$TTYD_CLAVE" "$B/domainRuntime/serverRuntimes/servidor1?links=none&fields=state,overallHealthState"; echo
```

Sigue en `RUNNING`, pero su salud es `warn`, con el síntoma
`STUCK_THREADS`. Un servidor puede estar arrancado y no estar bien: son dos
datos distintos, y una monitorización que sólo mira el primero no se entera.

### 4.3 La causa, en el log

```bash
grep -A8 'BEA-000337' $D/servers/servidor1/logs/servidor1.log | sed -E 's/^####<([^>]*)>.*<BEA-000337> /\1 /' | cut -c1-230 | tail -10
```

El mensaje `BEA-000337` lo dice todo:

```
Dec 17, 2026, 6:33:40,988 AM … <[STUCK] ExecuteThread: '8' for queue: 'weblogic.kernel.Default (self-tuning)' has been busy for "93" seconds working on the request "Http Request Information: …
", which is more than the configured time (StuckThreadMaxTime) of "60" seconds in "server-failure-trigger". Stack trace:
	java.base/java.lang.Thread.sleep0(Native Method)
	java.base/java.lang.Thread.sleep(Thread.java:509)
	es.ivanosuna.curso.Averias.dormir(Averias.java:125)
	es.ivanosuna.curso.Averias.doGet(Averias.java:33)
	jakarta.servlet.http.HttpServlet.service(HttpServlet.java:500)
```

- `[STUCK] ExecuteThread: '8' … has been busy for "93" seconds`: qué hilo y
  cuánto lleva.
- `more than the configured time (StuckThreadMaxTime) of "60" seconds`: el
  umbral que acabas de poner.
- La traza: `Thread.sleep` ← `Averias.dormir(Averias.java:125)`. **Qué línea
  de qué clase.**

Con eso se abre la incidencia a desarrollo. Cuando el hilo termina, aparece
`BEA-000339 … has become "unstuck"`.

> **Idea clave.** WebLogic **no mata** un hilo atascado. No puede: Java no
> permite matar un hilo desde fuera. Sólo avisa. Si se atascan muchos, el
> servidor se queda sin hilos y deja de atender, y la única salida es
> reiniciarlo. Lo que sí se puede configurar es que el servidor se declare
> en fallo al llegar a N hilos atascados, para que el Node Manager lo
> reinicie solo.

---

## 5. Avería: CPU al 100 %

Lanza una petición que quema un núcleo durante 60 segundos:

```bash
curl -s -o /dev/null "$S1/averias?tipo=cpu&segundos=60" &
```

¿Qué hilo es? Un volcado de hilos de Java 21 dice cuánta CPU ha consumido
cada uno. Saca dos, separados diez segundos, y quédate con los que más:

```bash
P=$(cat $D/servers/servidor1/data/nodemanager/servidor1.pid)
masCpu() { /u01/jdk/bin/jcmd $P Thread.print | grep -o '^"[^"]*".*cpu=[0-9.]*ms' | sed -E 's/" .*cpu=/" cpu=/' | sort -t= -k2 -n -r | head -4; }
masCpu; sleep 10; echo ---; masCpu
```

Hay un hilo cuyo `cpu=` ha subido **unos 10 000 ms en 10 segundos**: está
usando un núcleo entero. Los demás apenas se mueven. (Los `CompilerThread`
tienen mucho acumulado del arranque, pero no crece.)

Ahora, qué está haciendo ese hilo:

```bash
/u01/jdk/bin/jcmd $P Thread.print | grep -B3 -A6 'quemarCpu' | cut -c1-150
```

`java.lang.Thread.State: RUNNABLE`, en `Averias.quemarCpu(Averias.java:117)`.

Compara con el hilo atascado del punto 4: aquél estaba dormido
(`TIMED_WAITING`, sin gastar CPU); éste está `RUNNABLE` y gastando. Los dos
tienen un hilo ocupado, pero son averías distintas:

| | Hilo dormido o esperando | Hilo quemando CPU |
|---|---|---|
| CPU del servidor | Normal | Alta |
| Estado del hilo | `WAITING`, `TIMED_WAITING`, `BLOCKED` | `RUNNABLE` |
| Suele ser | Espera a una base de datos, a otro servicio, a un bloqueo | Un bucle, un cálculo, una expresión regular mala |

---

## 6. Avería: memoria

Mira el montón (*heap*) de `servidor1`:

```bash
P=$(cat $D/servers/servidor1/data/nodemanager/servidor1.pid)
/u01/jdk/bin/jcmd $P GC.heap_info | head -3
curl -s "$S1/" | grep -o '[0-9]* MB / [0-9]* MB'      # heap usado / máximo
```

La segunda cifra de la portada es el máximo del heap de tu servidor (512 o
768 MB, según cómo esté configurado tu entorno).

Retén memoria: dos veces 50 MB. **No pases de ahí**: cada megabyte retenido
ocupa cerca del doble en el heap, y si lo llenas el servidor muere con
`OutOfMemoryError`.

```bash
for i in 1 2; do curl -s "$S1/averias?tipo=memoria&mb=50" | grep -o 'Retenido en este servidor: <b>[0-9]* MB' | sed 's/<b>//'; done
/u01/jdk/bin/jcmd $P GC.heap_info | head -3
/u01/jdk/bin/jstat -gcutil $P 1000 5
```

Cómo leer `jstat -gcutil`:

| Columna | Qué es |
|---|---|
| `E` | Eden: donde nacen los objetos. Sube y baja todo el rato. |
| `O` | **Old**: lo que sobrevive. **Es la que hay que vigilar.** |
| `YGC` / `FGC` | Cuántas recolecciones jóvenes / completas ha habido. |
| `GCT` | Segundos totales dedicados a recolectar. |

`O` ha saltado hacia arriba y **no baja**, aunque el recolector pase. Eso es
una fuga: memoria que la aplicación sigue referenciando y que por tanto no
se puede liberar.

Oblígale a recolectar, para estar seguro:

```bash
/u01/jdk/bin/jcmd $P GC.run; /u01/jdk/bin/jcmd $P GC.heap_info | head -2
```

Sigue ocupada. ¿Qué es lo que ocupa?

```bash
/u01/jdk/bin/jcmd $P GC.class_histogram | head -8 | cut -c1-90
```

El primero, con diferencia: `[B`, es decir, `byte[]`. El histograma dice
**qué** ocupa, no **quién** lo retiene; para eso se saca un volcado completo
(`jcmd $P GC.heap_dump fichero`) y se analiza fuera, con Eclipse MAT.

Suelta la memoria y compruébalo:

```bash
curl -s "$S1/averias?tipo=liberar" > /dev/null
/u01/jdk/bin/jcmd $P GC.run; /u01/jdk/bin/jcmd $P GC.heap_info | head -2
```

> **Idea clave.** Un heap alto no es una fuga. Java usa la memoria que tiene
> y recolecta cuando le hace falta. La fuga se reconoce por la **tendencia**:
> el suelo al que baja `O` después de cada recolección completa va subiendo
> hora tras hora. Por eso se diagnostica con gráficas, no con una foto.

### Demostración del formador: llenar el heap de verdad

**No lo hagas en tu entorno**: lo hace el formador en el suyo, que arranca
`servidor1` con tres opciones más (Servidor → Inicio del servidor →
Argumentos):

```
-XX:+HeapDumpOnOutOfMemoryError                      al quedarse sin heap, vuelca la memoria a un fichero
-XX:HeapDumpPath=/u01/oracle/user_projects/volcados  dónde lo deja
-XX:+ExitOnOutOfMemoryError                          y después termina el proceso
```

La última es la que importa en producción. Sin ella el servidor **no muere**:
se queda vivo, sin memoria y sin atender, y nadie lo reinicia porque el
proceso sigue ahí. Con ella muere y el Node Manager lo levanta limpio.

En una pestaña, el recolector cada dos segundos; en otra, 50 MB cada vez:

```
/u01/jdk/bin/jstat -gcutil $P 2000
for i in 1 2 3 4 5; do curl -s --max-time 60 -o /dev/null -w "$i %{http_code} %{time_total}s\n" "$S1/averias?tipo=memoria&mb=50"; done
```

Lo que se ve, con el heap de 512 MB:

| Momento | Qué pasa |
|---|---|
| Peticiones 1 a 4 | Responden. `O` sube hasta el 99 %. |
| Petición 5 | `FGC` se dispara (de 2 a 8 recolecciones completas seguidas que no liberan nada) y la petición no vuelve. |
| `servidor1.out` | `BEA-310003 Free memory in the server is … bytes`, `java.lang.OutOfMemoryError: Java heap space`, `Dumping heap to …`, `Terminating due to java.lang.OutOfMemoryError`. |
| Volcado | `java_pid<pid>.hprof`, unos 370 MB, escrito en menos de un segundo. |
| `nodemanager.log` | `Server failed so attempting to restart (restart count = 1)`. |
| 30 segundos después | `servidor1` en `RUNNING` con otro pid y el heap vacío. |

Mientras tanto la aplicación sigue respondiendo por el balanceador gracias a
`servidor2`, aunque alguna petición suelta falla en esos 30 segundos: las que
le tocaban al servidor muerto.

El `.hprof` se abre fuera, con Eclipse MAT, y ahí sí se ve **quién** retiene
la memoria.

---

## 7. Colas JMS

La página `/curso/jms` falla porque busca dos nombres JNDI que no existen:
`jms/cursoCF` y `jms/cursoCola`. Crear una cola a mano en la consola son
cinco objetos enlazados; lo hacemos con un script de WLST y lo leemos.

El mismo recorrido a mano, pantalla a pantalla, está en
[extras/jms-consola.md](extras/jms-consola.md).

```bash
cd ~/lab
curl -fsSLO https://raw.githubusercontent.com/IvanciniGT/formacionWeblogic2/main/labs/recursos/crear-jms.py
cat crear-jms.py
```

Los cinco objetos, en orden: un **almacén** en fichero, un **servidor JMS**
que lo usa, un **módulo** JMS, y dentro de él una **fábrica de conexiones** y
una **cola distribuida**.

```bash
wlst.sh ~/lab/crear-jms.py
ls $D/config/jms
```

Envía diez mensajes desde `servidor1` y mira dónde están:

```bash
curl -s "$S1/jms?accion=enviar10" | grep -o 'Enviados [0-9]*'
for s in servidor1 servidor2; do
  curl -s -u "weblogic:$TTYD_CLAVE" "$B/domainRuntime/serverRuntimes/$s/JMSRuntime/JMSServers?links=none&fields=name,messagesCurrentCount,messagesReceivedCount"; echo
done
```

Los diez están en `cursoJMS@servidor1`, y `servidor2` tiene cero. Una cola
distribuida es **una cola física por servidor** bajo un mismo nombre: el
mensaje se queda donde se produjo.

```bash
curl -s "$S2/jms?accion=ver" | grep -o 'vistos desde[^<]*<b>[0-9]*' | sed 's/<b>//'
curl -s "$S1/jms?accion=recibir" | grep -o 'Recibido: [^<]*'
find $D/servers/servidor1/data/store -name '*.DAT'
```

Desde `servidor2` no se ven. Y están **en disco**, en el almacén de
`servidor1`: si ese servidor se cae, los mensajes no se pierden, pero nadie
los puede consumir hasta que vuelva.

En la consola: **Supervisar árbol** → Servicios → **Mensajes**, los
servidores JMS y sus destinos, con los mensajes actuales, pendientes y
consumidores.

Qué vigilar en una cola:

| Dato | Qué indica |
|---|---|
| Mensajes actuales que **crecen** | Se produce más rápido de lo que se consume. |
| Consumidores a **0** | Nadie está leyendo: la aplicación consumidora está caída. |
| Mensajes **pendientes** altos | Enviados dentro de transacciones que no acaban. |

---

## 8. Dejarlo en orden

```bash
curl -s "$S1/averias?tipo=liberar" > /dev/null
curl -s "$S1/averias?tipo=devolver" > /dev/null
```

Deja `Inactive Connection Timeout` como prefieras; el umbral de hilos
atascados puede quedarse en 60.

---

## 9. Preguntas

1. El usuario dice «a veces va y a veces da error de base de datos». ¿Qué
   dos datos mirarías, y en cuántos servidores?
2. Un servidor tiene 3 hilos atascados, todos en la misma línea, que es una
   consulta a base de datos. ¿Es un problema de WebLogic, de la aplicación o
   de la base de datos? ¿Cómo lo distinguirías?
3. ¿Por qué el pool agotado no dejó rastro en el log y el hilo atascado sí?
4. Con sesión replicada, ¿qué pasa si se caen los dos servidores a la vez?
   ¿Y si la aplicación guarda en la sesión un objeto que no es serializable?
5. Hay 5 000 mensajes en la cola de `servidor1` y se cae. ¿Se pierden? ¿Los
   puede procesar `servidor2`?
6. De todo lo que has consultado hoy por REST y `jcmd`, ¿qué pondrías en una
   gráfica y con qué umbral de alarma?

---

## Chuleta

```bash
P=$(cat $D/servers/servidor1/data/nodemanager/servidor1.pid)
B=http://maquina-0.maquinas:7001/management/weblogic/latest

# Hilos: totales, libres, acaparando, atascados, cola
curl -s -u "weblogic:$TTYD_CLAVE" "$B/domainRuntime/serverRuntimes/servidor1/threadPoolRuntime?links=none&fields=executeThreadTotalCount,executeThreadIdleCount,hoggingThreadCount,stuckThreadCount,queueLength,healthState"

# Pool JDBC
curl -s -u "weblogic:$TTYD_CLAVE" "$B/domainRuntime/serverRuntimes/servidor1/JDBCServiceRuntime/JDBCDataSourceRuntimeMBeans/cursoDS?links=none&fields=state,currCapacity,activeConnectionsCurrentCount,numAvailable,waitingForConnectionCurrentCount,leakedConnectionCount"

# Volcado de hilos / hilos con más CPU
/u01/jdk/bin/jcmd $P Thread.print
/u01/jdk/bin/jcmd $P Thread.print | grep -o '^"[^"]*".*cpu=[0-9.]*ms' | sed -E 's/" .*cpu=/" cpu=/' | sort -t= -k2 -n -r | head

# Memoria
/u01/jdk/bin/jcmd $P GC.heap_info
/u01/jdk/bin/jstat -gcutil $P 1000 5
/u01/jdk/bin/jcmd $P GC.class_histogram | head

# Mensajes de log que hay que conocer
grep -E 'BEA-000337|BEA-000339|BEA-001592' $D/servers/servidor1/logs/servidor1.log | cut -c1-30,280-520
```

| Código | Significa |
|---|---|
| `BEA-000337` | Hilo atascado (STUCK), con la petición y la traza. |
| `BEA-000339` | El hilo ha dejado de estar atascado. |
| `BEA-001592` | WebLogic ha recuperado a la fuerza una conexión inactiva. |
| `BEA-000395` | Jars de `$D/lib` añadidos al arrancar. |
| `BEA-000111` | Un servidor ha entrado en la vista del clúster. |
