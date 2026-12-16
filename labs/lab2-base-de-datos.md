# Laboratorio 2 — Un origen de datos JDBC, con su driver

Objetivo: conectar WebLogic a una base de datos PostgreSQL. Eso son tres
trabajos distintos, y los vamos a hacer por separado:

1. **Instalar el driver**, que WebLogic no trae.
2. **Crear el origen de datos** en el dominio.
3. **Comprobarlo y ajustarlo**, mirando los logs y los ficheros que cambian.

Necesitas el laboratorio 1 terminado: Node Manager, AdminServer y `servidor1`
arrancados, y la variable `D` apuntando al dominio.

```bash
~/lab/procesos.sh
echo $D
```

## 0. La base de datos

Cada entorno tiene su propio PostgreSQL, ya arrancado. Estos son los datos,
iguales para todos salvo la clave:

| Dato | Valor |
|---|---|
| Servidor | `bd` |
| Puerto | `5432` |
| Base de datos | `curso` |
| Usuario | `curso` |
| Clave | la misma de tu terminal |
| URL JDBC | `jdbc:postgresql://bd:5432/curso` |

No hay cliente de PostgreSQL en la máquina, pero se puede comprobar que el
puerto contesta. Es lo primero que hace un administrador antes de culpar a
WebLogic:

```bash
timeout 5 bash -c '</dev/tcp/bd/5432' && echo "bd:5432 contesta" || echo "NO se llega a bd:5432"
```

El `timeout` es para no quedarse esperando si no hay nadie al otro lado.

---

## 1. El driver

### 1.1 Por qué hace falta

WebLogic trae los drivers de Oracle y poco más. Mira lo que hay:

```bash
ls $ORACLE_HOME/oracle_common/modules/oracle.jdbc 2>/dev/null
find $ORACLE_HOME -iname '*postgres*' 2>/dev/null
```

De PostgreSQL, nada. Un driver JDBC es un `.jar` que publica el fabricante de
la base de datos, y **lo pone el administrador en el servidor**, no el
desarrollador dentro de la aplicación. Razones:

- El pool de conexiones es de WebLogic, no de la aplicación: quien abre las
  conexiones es el servidor.
- Así un mismo driver sirve a todas las aplicaciones, y se actualiza una vez.

### 1.2 Dónde se pone

El driver tiene que estar en el **classpath del servidor**, y eso no se puede
hacer desde la consola: es un fichero en disco que la JVM lee al arrancar.

En el laboratorio 1 vimos la carpeta que sirve para esto:

```bash
cat $D/lib/readme.txt
```

Lo que dice: los `.jar` que haya en `$DOMAIN_HOME/lib` se añaden al final del
classpath del servidor **al arrancar**. De ahí salen dos consecuencias:

- Hay que **reiniciar** los servidores para que lo vean.
- Tiene que estar **en cada máquina** donde corra un servidor que lo use.

### 1.3 Descargarlo

Del repositorio oficial, y comprobando que lo que llega es lo que se publicó:

```bash
cd $D/lib
curl -fsSLO https://repo1.maven.org/maven2/org/postgresql/postgresql/42.7.15/postgresql-42.7.15.jar
echo "9776fca62dfc84f312d5c1aff9791f6f3cf56d518a8eca4a3a8dca7a95ef8881  postgresql-42.7.15.jar" | sha256sum -c -
ls -l $D/lib
```

Tiene que responder `postgresql-42.7.15.jar: OK`.

> En un servidor real sin salida a internet, el `.jar` se descarga en otro
> equipo y se copia. La comprobación de la suma se hace igual.

### 1.4 Reiniciar

`servidor1` es el que va a usar el origen de datos, pero el AdminServer
también necesita el driver: es él quien **prueba** la conexión cuando se crea
el origen de datos desde la consola.

Para los dos. Primero el gestionado, desde la consola (Supervisar árbol →
Entorno → Servidores → `servidor1` → Cerrar). Después el AdminServer:

```bash
$D/bin/stopWebLogic.sh
```

No pide usuario ni clave: los toma del `boot.properties` del AdminServer. Por
dentro es un script de WLST que se conecta al servidor y le pide que se pare.
Verás también que para Derby. Cuando termine:

```bash
~/lab/procesos.sh
```

Solo debe quedar el Node Manager. Arranca el AdminServer otra vez:

```bash
nohup $D/startWebLogic.sh > $D/servers/AdminServer/logs/nohup.out 2>&1 &
tail -f $D/servers/AdminServer/logs/nohup.out
```

Espera a `<Server state changed to RUNNING.>`, sal con `Ctrl+C`, y arranca
`servidor1` desde la consola.

### 1.5 Comprobar que el servidor lo ha cargado

No te fíes de que el fichero esté en la carpeta. El servidor dice en su log,
al arrancar, qué ha añadido al classpath:

```bash
grep -A1 'BEA-000395' $D/servers/servidor1/logs/servidor1.log
```

Tiene que salir el mensaje `The following extensions directory contents added
to the end of the classpath` y, debajo, la ruta del `.jar`.

Y en el propio proceso, que es la prueba definitiva:

```bash
ls -l /proc/$(cat $D/servers/servidor1/data/nodemanager/servidor1.pid)/fd | grep -c postgresql
```

Un `1` significa que la JVM de `servidor1` tiene el `.jar` abierto. Con un
`0`, el servidor no lo ha cargado: o no se reinició, o el fichero no está
donde debe.

---

## 2. El origen de datos

Antes de tocar nada, guarda una copia de la configuración. La usaremos para
ver exactamente qué cambia:

```bash
cp $D/config/config.xml ~/lab/config-antes.xml
ls -l $D/config/jdbc
```

### 2.1 Crearlo en la consola

En la consola: **Editar Árbol** → Servicios → Orígenes de datos → **Nuevo**.

Los campos van apareciendo según eliges. Rellénalos en este orden:

| Campo | Valor |
|---|---|
| Nombre | `cursoDS` |
| Nombres de JNDI | `jdbc/cursoDS` |
| Destinos | pasa `cluster1` de «Disponibles» a «Seleccionados» |
| Tipo de origen de datos | Origen de Datos Genérico |
| Tipo de base de datos | PostgreSQL |
| Controlador de Base de Datos | PostgreSQL's Driver (Type 4) Versions:Any |
| Protocolo de Transacciones Globales | déjalo como está |
| Nombre de base de datos | `curso` |
| Nombre de host | `bd` |
| Puerto | `5432` |
| Nombre de usuario de base de datos | `curso` |
| Contraseña | tu clave |

Fíjate en que la lista de tipos de base de datos es larga, y que elegir
PostgreSQL **no instala nada**: solo rellena el nombre de la clase del driver
(`org.postgresql.Driver`) y la forma de la URL. El `.jar` lo pusiste tú.

Pulsa **Crear**. Fíjate en el **carrito**, arriba a la derecha: ahora tiene
un cambio pendiente.

### 2.2 El cambio está guardado, pero no activo

Antes de confirmar, mira el disco:

```bash
ls -l $D/pending
ls -l $D/config/jdbc
diff ~/lab/config-antes.xml $D/config/config.xml && echo "config.xml no ha cambiado"
```

El cambio está en `pending/`, y `config/` sigue igual. **Eso es lo que hay
detrás del carrito**: una copia de trabajo de la configuración, que solo pasa
a ser la buena al confirmar.

Ahora confirma: carrito → **Confirmar cambios**.

```bash
ls -l $D/pending
ls -l $D/config/jdbc
diff ~/lab/config-antes.xml $D/config/config.xml
```

### 2.3 Lo que ha quedado escrito

En `config.xml` solo hay una **referencia**: el nombre, el destino y el
fichero donde está el detalle.

```bash
grep -n -A5 '<jdbc-system-resource>' $D/config/config.xml
```

El detalle está en su propio fichero, el que dice `<descriptor-file-name>`.
El nombre puede llevar un número en medio:

```bash
ls -l $D/config/jdbc
cat $D/config/jdbc/cursoDS*-jdbc.xml
```

| Bloque | Qué contiene |
|---|---|
| `<jdbc-driver-params>` | Cómo conectarse: URL, clase del driver, usuario y la **clave cifrada** (`{AES256}`). |
| `<jdbc-connection-pool-params>` | El pool: cuántas conexiones, cómo se prueban. |
| `<jdbc-data-source-params>` | El nombre JNDI por el que lo buscan las aplicaciones. |

Dos observaciones:

- La clave se cifró con el `SerializedSystemIni.dat` de **este** dominio.
  Copiar este XML a otro dominio no funciona.
- Como en `config.xml`, lo que vale el valor por defecto no aparece.

---

## 3. Comprobarlo

### 3.1 En la consola

**Supervisar árbol** → Servicios → Orígenes de datos → `cursoDS`.
Busca, para `servidor1`:

| Dato | Qué indica |
|---|---|
| Estado | `Running` si el pool está en marcha. |
| Capacidad actual | Conexiones abiertas ahora mismo con la base de datos. |
| Conexiones activas | Las que alguna aplicación tiene cogidas en este instante. |
| Máximo de conexiones activas | El pico desde que arrancó. |
| Peticiones en espera | Hilos parados porque no quedan conexiones libres. |

### 3.2 En el log

El despliegue del origen de datos deja rastro en el log del servidor:

```bash
grep -n 'cursoDS' $D/servers/servidor1/logs/servidor1.log | cut -c1-260
```

Fíjate en el **subsistema** de esas líneas: `<JDBC>`. Es por lo que se filtra
cuando hay un problema de base de datos.

### 3.3 Por la API REST

Lo mismo que enseña la consola, pedido a mano. La consola no hace otra cosa:

```bash
curl -s -u weblogic:$TTYD_CLAVE \
  "http://maquina-0.maquinas:7001/management/weblogic/latest/domainRuntime/serverRuntimes/servidor1/JDBCServiceRuntime/JDBCDataSourceRuntimeMBeans/cursoDS?links=none&fields=name,state,currCapacity,activeConnectionsCurrentCount,activeConnectionsHighCount,waitingForConnectionCurrentCount,connectionsTotalCount"
```

---

## 4. Ajustar el pool

En Editar Árbol → Servicios → Orígenes de datos → `cursoDS` → pestaña del
**pool de conexiones**. Mira los valores por defecto antes de cambiarlos:

| Parámetro | Por defecto | Qué es |
|---|---|---|
| Capacidad inicial | 1 | Conexiones que abre al arrancar. |
| Capacidad mínima | 1 | Por debajo de esto no baja, aunque no se usen. |
| Capacidad máxima | 15 | El techo. **Por servidor.** |
| Probar conexiones al reservar | no | Comprueba que la conexión sigue viva antes de dársela a la aplicación. |
| Tamaño de la caché de sentencias | 10 | Sentencias preparadas que guarda cada conexión. |

Cambia estos tres y confirma en el carrito:

| Parámetro | Nuevo valor |
|---|---|
| Capacidad inicial | 2 |
| Capacidad mínima | 2 |
| Capacidad máxima | 5 |

Mira cómo queda en el fichero:

```bash
cat $D/config/jdbc/cursoDS*-jdbc.xml
```

Ahora sí aparecen `<initial-capacity>`, `<min-capacity>` y `<max-capacity>`:
han dejado de valer lo que valen por defecto.

> **Recuerda lo de ayer.** El máximo es **por servidor**. Con este origen de
> datos en `cluster1`, que tiene dos servidores, el máximo real contra la
> base de datos son 5 × 2 = 10 conexiones. Quien manda es la base de datos:
> ese producto no puede superar lo que ella admite.

Activa también **probar conexiones al reservar**. Cuesta una consulta mínima
cada vez que se presta una conexión, y a cambio la aplicación nunca recibe
una conexión muerta.

---

## 5. Un cambio que no se nota (y por qué)

No todos los cambios de configuración tienen efecto en el momento. Este
experimento lo enseña, y de paso enseña a leer un fallo de conexión.

### 5.1 Poner una clave equivocada

En Editar Árbol → `cursoDS`, cambia la **contraseña** por una cualquiera y
confirma en el carrito.

Comprueba el estado:

```bash
curl -s -u weblogic:$TTYD_CLAVE \
  "http://maquina-0.maquinas:7001/management/weblogic/latest/domainRuntime/serverRuntimes/servidor1/JDBCServiceRuntime/JDBCDataSourceRuntimeMBeans/cursoDS?links=none&fields=state,currCapacity,failuresToReconnectCount"
```

**Sigue en `Running`.** La clave mala está guardada en el fichero, pero el
pool no se ha enterado: las conexiones que ya tenía abiertas siguen valiendo,
porque la clave solo se usa **al abrir una conexión nueva**.

Este es el fallo traicionero: el cambio «ha funcionado», todo sigue en verde,
y revienta días después, cuando el servidor se reinicia o el pool necesita
abrir más conexiones.

### 5.2 Obligar al pool a usarla

En **Supervisar árbol** → Servicios → Orígenes de datos → `cursoDS` →
`servidor1`, busca la acción de **restablecer** el pool (*Reset*): cierra
todas las conexiones y las vuelve a abrir.

Ahora sí falla. Repite la consulta de antes: el estado pasa a `Suspended` y
`failuresToReconnectCount` sube. La consola avisa de que la operación no ha
podido completarse.

Lo que ha quedado en el log:

```bash
grep '<JDBC>' $D/servers/servidor1/logs/servidor1.log | tail -5 | cut -c1-12,330-600
```

### 5.3 Arreglarlo

Vuelve a poner la clave buena en Editar Árbol, confirma en el carrito, y
**restablece** otra vez el pool desde Supervisar árbol. Comprueba que vuelve
a `Running`.

> **Lo que hay que llevarse.** Guardar un cambio, activarlo y que tenga
> efecto son tres cosas distintas. Después de tocar un origen de datos, se
> comprueba **restableciendo el pool**, no mirando que siga en verde.

---

## 6. Preguntas

1. Has puesto el driver solo en `maquina-0`. ¿Qué pasará cuando arranquemos
   `servidor2` en `maquina-1`, si el origen de datos está en `cluster1`?
2. ¿Por qué el AdminServer necesita el driver, si ninguna aplicación corre en
   él?
3. El pool tiene mínimo 2 y máximo 5, y hay 40 hilos atendiendo peticiones
   que usan la base de datos. ¿Qué les pasa a los que no consiguen conexión?
   ¿En qué dato de la monitorización se ve?
4. ¿Qué diferencia hay entre los ficheros de `pending/` y los de `config/`?
5. Alguien copia `cursoDS-jdbc.xml` de producción a preproducción y el origen
   de datos no arranca. ¿Por qué?

---

## Chuleta

```bash
# ¿Llega la red?
timeout 5 bash -c '</dev/tcp/bd/5432' && echo "contesta" || echo "NO contesta"

# ¿Ha cargado el servidor el driver?
ls -l /proc/$(cat $D/servers/servidor1/data/nodemanager/servidor1.pid)/fd | grep -c postgresql

# ¿Ha cargado el servidor el driver? (según su log)
grep -A1 'BEA-000395' $D/servers/servidor1/logs/servidor1.log

# La configuración del origen de datos
cat $D/config/jdbc/cursoDS*-jdbc.xml

# Lo que dice el servidor sobre JDBC
grep '<JDBC>' $D/servers/servidor1/logs/servidor1.log | tail -20 | cut -c1-260
```
