# Laboratorio 8 — Operar en producción: plan de despliegue, gestor de trabajo y copia de seguridad

Objetivo: tres trabajos del administrador cuando la aplicación ya está en
marcha y **no se puede tocar el WAR**:

1. Adaptar la aplicación al entorno con un **plan de despliegue**.
2. Impedir que una parte lenta de la aplicación tumbe al resto, con un
   **gestor de trabajo** (*Work Manager*).
3. **Copiar y restaurar** el dominio: la configuración y los usuarios, que
   van por caminos distintos.

Necesitas la aplicación `curso` desplegada (laboratorio 6) y los usuarios del
laboratorio 7 (`ana`, `luis`, `eva`, `marta`).

```bash
# en maquina-0
B=http://maquina-0.maquinas:7001/management/weblogic/latest
S1=http://maquina-0.maquinas:8001/curso
H='-H X-Requested-By:lab -H Content-Type:application/json'
# Atajo para escribir en la configuración por REST: ed <ruta> <datos>
ed() { curl -s -u "weblogic:$TTYD_CLAVE" $H -X POST -d "$2" "$B/edit/$1" | tr -d '\n '; echo; }
```

---

## 1. El problema: una página lenta se come el servidor

Todo lo que corre en un servidor comparte **un único pool de hilos**. Míralo
en reposo:

```bash
curl -s -u "weblogic:$TTYD_CLAVE" "$B/domainRuntime/serverRuntimes/servidor1/threadPoolRuntime?links=none&fields=executeThreadTotalCount,executeThreadIdleCount,queueLength" | tr -d '\n '; echo
```

Ahora llegan diez peticiones a una página que tarda cinco segundos, y
mientras tanto alguien pide la página de salud, que no tarda nada:

```bash
t0=$(date +%s)
for i in $(seq 10); do curl -s -o /dev/null "$S1/averias?tipo=hilo&segundos=5" & done
sleep 2
curl -s -u "weblogic:$TTYD_CLAVE" "$B/domainRuntime/serverRuntimes/servidor1/threadPoolRuntime?links=none&fields=executeThreadTotalCount,executeThreadIdleCount,queueLength" | tr -d '\n '; echo
curl -s -o /dev/null -w 'salud mientras tanto: %{http_code} en %{time_total} s\n' $S1/salud
wait; echo "las diez han tardado $(( $(date +%s) - t0 )) s"
```

```
{"executeThreadIdleCount":0,"queueLength":16,"executeThreadTotalCount":15}
salud mientras tanto: 200 en 3.286196 s
las diez han tardado 11 s
```

Ningún hilo libre, peticiones en cola, y la página de salud —que no tiene
culpa de nada— ha tardado **más de tres segundos**. Con doscientas peticiones
lentas en vez de diez, el servidor entero deja de contestar aunque sólo una
página esté enferma.

> Tus cifras dependen de cuántos hilos tenga el pool en ese momento: WebLogic
> lo va agrandando solo. Si a ti la página de salud no se resiente, sube el
> `seq 10` a `seq 40`. Lo que no cambia es la idea: comparten hilos.

El código lento es cosa de desarrollo. Lo que sí puede hacer el administrador
es **acotar el daño**.

---

## 2. Un gestor de trabajo

Un gestor de trabajo es una regla sobre cómo se atiende un tipo de petición.
Se construye con restricciones:

| Restricción | Dice |
|---|---|
| Máximo de hilos (`max-threads-constraint`) | «Esto nunca usará más de N hilos a la vez.» |
| Mínimo de hilos (`min-threads-constraint`) | «Esto siempre tendrá N hilos garantizados.» |
| Capacidad (`capacity-constraint`) | «Con más de N peticiones entre en curso y en cola, rechaza las nuevas.» |
| Cuota (`fair-share-request-class`) | «Cuando haya pelea por los hilos, a esto le toca tal proporción.» |

Crea una restricción de **dos hilos como máximo** y un gestor que la use, los
dos con destino al clúster:

```bash
ed changeManager/startEdit '{}'
ed selfTuning/maxThreadsConstraints '{"name":"maxLentas","count":2,"targets":[{"identity":["clusters","cluster1"]}]}'
ed selfTuning/workManagers '{"name":"lentasWM","targets":[{"identity":["clusters","cluster1"]}],"maxThreadsConstraint":["selfTuning","maxThreadsConstraints","maxLentas"]}'
ed changeManager/activate '{}'
grep -A12 '<self-tuning>' $D/config/config.xml
```

Aquí va por REST para que veas las tres piezas: abrir edición, crear,
activar. En la consola es **Editar Árbol** → **Programación**, en dos pasos,
porque el formulario de **Nuevo** sólo pide el nombre y el resto se rellena
después:

1. **Restricciones de máximo de threads** → **Nuevo** → Nombre `maxLentas` →
   **Crear**. En la ficha, pestaña General: **Recuento** `2` → **Guardar**.
   Pestaña **Destinos**: `cluster1`.
2. **Gestores de Trabajos** → **Nuevo** → Nombre `lentasWM` → **Crear**. En
   la ficha, pestaña General: **Restricción de Máximo de Threads** →
   `maxLentas` → **Guardar**. Pestaña **Destinos**: `cluster1`.
3. En el carrito, **Confirmar Cambios**.

Ya los tienes creados; entra a mirarlos. En esa misma rama están las otras
piezas de un gestor: restricciones de mínimo de threads, capacidades y clases
de solicitud.

El gestor existe, pero **nadie lo usa**. Falta decirle a la aplicación que su
página de averías debe pasar por él. Eso se escribe en `weblogic.xml`… que
está dentro del WAR, y el WAR no es tuyo.

---

## 3. Un plan de despliegue

Un plan es un fichero XML, **fuera** del WAR, que dice: «en tal descriptor,
en tal elemento, pon este valor». El WAR que entregó desarrollo no se abre; lo
que cambia de un entorno a otro vive en el plan, y el plan es del
administrador.

```bash
mkdir -p /u01/oracle/user_projects/apps/planes
cd /u01/oracle/user_projects/apps/planes
curl -fsSLO https://raw.githubusercontent.com/IvanciniGT/formacionWeblogic2/main/labs/recursos/curso-plan.xml
cat curso-plan.xml
```

Tiene dos partes: arriba, las **variables** con los valores de este entorno;
abajo, **dónde se aplica** cada una. Hace dos cosas distintas:

| Variable | Operación | Efecto |
|---|---|---|
| `gestorDeAverias` = `lentasWM` | `add` | **Añade** al servlet de averías un gestor de trabajo que el WAR no traía. |
| `grupoDeConsulta` = `Monitors` | `replace` | **Sustituye** el grupo que recibe el rol `consulta-curso`: el WAR decía `CursoConsulta`. |

La segunda es la respuesta a lo que quedó pendiente en el laboratorio 7: con
el modelo «Sólo DD» la consola no puede cambiar qué grupo tiene qué rol, pero
un plan sí.

Se aplica redesplegando con el plan. Esta vez desde la línea de órdenes, con
`weblogic.Deployer`, que es lo que usaría un script de entrega:

```bash
cd $D && . bin/setDomainEnv.sh >/dev/null 2>&1
java weblogic.Deployer -adminurl t3://maquina-0.maquinas:7001 -username weblogic -password "$TTYD_CLAVE" \
  -redeploy -name curso -plan /u01/oracle/user_projects/apps/planes/curso-plan.xml 2>&1 | tail -3
grep -B3 -A1 '<plan-path>' $D/config/config.xml
```

```
Task 0 initiated: [Deployer:149026]redeploy application curso on cluster1.
Task 0 completed: [Deployer:149026]redeploy application curso on cluster1.
Target state: redeploy completed on Cluster cluster1
```

`config.xml` guarda ahora dos rutas para `curso`: la del WAR y la del plan.
En la consola es el campo «Ruta de Acceso de Plan» del formulario de
despliegue.

> La contraseña en la línea de órdenes queda a la vista de quien liste los
> procesos. En un script real se usan los ficheros de credenciales cifradas
> (`-userconfigfile` y `-userkeyfile`), que se generan con `storeUserConfig()`
> de WLST.

### Comprobar el cambio de grupo

```bash
for u in ana luis marta eva; do
  printf '%-6s' $u; curl -s -o /dev/null -w '%{http_code}\n' -u "$u:Curso2026!" $S1/protegido
done
```

```
ana   200
luis  403
marta 200
eva   403
```

`marta`, que está en `Monitors`, ahora entra. `luis`, que sigue en
`CursoConsulta`, se ha quedado fuera: ese grupo ya no significa nada para la
aplicación. Nadie ha tocado el WAR.

### Comprobar el gestor de trabajo

Repite las diez peticiones lentas:

```bash
t0=$(date +%s)
for i in $(seq 10); do curl -s -o /dev/null "$S1/averias?tipo=hilo&segundos=5" & done
sleep 2
curl -s -u "weblogic:$TTYD_CLAVE" "$B/domainRuntime/serverRuntimes/servidor1/threadPoolRuntime?links=none&fields=executeThreadTotalCount,executeThreadIdleCount,queueLength" | tr -d '\n '; echo
curl -s -o /dev/null -w 'salud mientras tanto: %{http_code} en %{time_total} s\n' $S1/salud
curl -s -u "weblogic:$TTYD_CLAVE" "$B/domainRuntime/serverRuntimes/servidor1/maxThreadsConstraintRuntimes?links=none&fields=name,configuredCount,executingRequests,deferredRequests" | tr -d '\n '; echo
wait; echo "las diez han tardado $(( $(date +%s) - t0 )) s"
```

```
{"executeThreadIdleCount":3,"queueLength":8,"executeThreadTotalCount":16}
salud mientras tanto: 200 en 0.003787 s
{"items":[{"name":"maxLentas","deferredRequests":8,"configuredCount":2,"executingRequests":2}]}
las diez han tardado 25 s
```

| | Sin gestor | Con gestor |
|---|---|---|
| La página de salud responde en | 3,3 s | 0,004 s |
| Las diez lentas tardan | 11 s | 25 s |

Dos en ejecución, ocho aplazadas (`deferredRequests`). Las lentas van **más
despacio**, de dos en dos, y a cambio el resto del servidor no se entera. Ese
es el trato: se elige a quién se le hace esperar.

---

## 4. Copia de seguridad

Un dominio no se copia de una pieza. Cada cosa vive en un sitio:

| Qué | Dónde está | Cómo se copia |
|---|---|---|
| Configuración | `$D/config/` | Copia de ficheros. |
| Clave de cifrado del dominio | `$D/security/SerializedSystemIni.dat` | Copia de ficheros. **Sin ella, lo demás no sirve.** |
| Usuarios, grupos y políticas | `$D/servers/AdminServer/data/ldap/` | Copia de ficheros con el servidor parado, o **exportar** en caliente. |
| Arranque desatendido | `$D/servers/*/security/boot.properties` | Copia de ficheros. |
| Lo que hayas tocado a mano | `$D/bin/setUserOverrides.sh`, `$D/lib/`, `$D/nodemanager/nodemanager.properties` | Copia de ficheros. |
| Aplicaciones y planes | Fuera del dominio: `/u01/oracle/user_projects/apps/` | Copia de ficheros. |
| Mensajes JMS, transacciones en curso | `$D/servers/*/data/store/` | Son datos vivos: se copian con el servidor parado. |
| Datos de negocio | La base de datos | Con las herramientas de la base de datos. |

Lo que **no** hace falta copiar: `logs/`, `tmp/`, `cache/`, `stage/`. Se
regeneran.

### Los ficheros

```bash
mkdir -p ~/copias
C=~/copias/dominio-$(date +%Y%m%d-%H%M).tgz
tar czf $C -C $D config security servers/AdminServer/security servers/AdminServer/data/ldap nodemanager/nodemanager.properties bin/setUserOverrides.sh lib
ls -lh $C; tar tzf $C | wc -l
```

Un par de megas. Lo que pesa en un dominio son los logs.

### Los usuarios

Los ficheros del LDAP copiados con el servidor en marcha pueden quedar a
medias. Para los usuarios hay una vía limpia, que es exportarlos:

```bash
cd ~/lab
curl -fsSLO https://raw.githubusercontent.com/IvanciniGT/formacionWeblogic2/main/labs/recursos/usuarios.py
PASO=exportar wlst.sh ~/lab/usuarios.py 2>&1 | grep PASO
grep '^dn: uid' ~/copias/usuarios.ldift
grep -i -m1 userpassword ~/copias/usuarios.ldift | cut -c1-40
```

Un fichero de texto con todos los usuarios y grupos. Las contraseñas van como
**resumen** (`{ssha256}`, en base64), no cifradas con vuelta atrás como las
del apartado 9 del laboratorio 7.

Es lo mismo que hace la consola: **Árbol de datos de seguridad** → Dominios →
`myrealm` → Proveedores de Autenticación → `DefaultAuthenticator`, botones
**Importar** y **Exportar**. Exportar pide dos campos:

| Campo | Qué poner |
|---|---|
| **Nombre de archivo** | Una ruta **en el servidor**, no en tu ordenador: el fichero lo escribe el AdminServer. Si existe, lo sobrescribe. |
| **Restricciones** | Vacío para exportarlo todo. Este proveedor admite `users`, `groups` y `passwords`. |

> **Un cambio que pide reinicio bloquea los despliegues.** WebLogic puede
> guardar él solo una copia de `config/` en cada activación («Archivo de
> Configuración Activado», en Dominio → General, campos avanzados). No lo
> actives ahora: ese cambio marca **todos** los servidores del dominio como
> pendientes de reinicio, y mientras un servidor tiene un reinicio pendiente
> los despliegues se quedan a medias (`BEA-290063`), con la aplicación dando
> `503`. Vale para cualquier cambio no dinámico: antes de desplegar, mira la
> columna «¿Reiniciar?» de Supervisar → Entorno → Servidores.

---

## 5. Restaurar

Una copia que no se ha probado a restaurar no es una copia.

### La configuración

Alguien hace un cambio que no debía:

```bash
ed changeManager/startEdit '{}'
ed servers/servidor1 '{"notes":"un cambio que no debi hacer"}'
ed changeManager/activate '{}'
diff <(tar xzOf $C config/config.xml) $D/config/config.xml
```

El `diff` contra la copia dice exactamente qué ha cambiado. Para volver
atrás: **parar el AdminServer**, extraer `config/` de la copia y arrancar. Con
él en marcha no vale: tiene la configuración en memoria y la volvería a
escribir.

```bash
$D/bin/stopWebLogic.sh > /tmp/parar.log 2>&1; tail -2 /tmp/parar.log
tar xzf $C -C $D config
grep -c 'no debi' $D/config/config.xml
nohup $D/startWebLogic.sh > $D/servers/AdminServer/logs/nohup.out 2>&1 &
for i in $(seq 60); do curl -s -o /dev/null -f -u "weblogic:$TTYD_CLAVE" "$B/serverConfig?fields=name&links=none" && break; sleep 5; done
echo "el AdminServer responde tras $((i*5)) s"
curl -s -u "weblogic:$TTYD_CLAVE" "$B/domainRuntime/serverLifeCycleRuntimes?links=none&fields=name,state" | tr -d '\n '; echo
curl -s -o /dev/null -w 'la aplicación, mientras tanto: %{http_code}\n' -u 'ana:Curso2026!' $S1/protegido
```

Medio minuto. Los servidores gestionados **han seguido en `RUNNING` y
atendiendo** todo el rato: el AdminServer no hace falta para dar servicio,
sólo para administrar. Al volver, se reconectan solos.

### Los usuarios

Borra a `eva`: **Árbol de datos de seguridad** → … → Usuarios, marca su fila
y pulsa **Delete**. Y restáurala desde el fichero exportado:

```bash
PASO=ver wlst.sh ~/lab/usuarios.py 2>&1 | grep PASO
curl -s -o /dev/null -w 'eva, borrada: %{http_code}\n' -u 'eva:Curso2026!' $S1/protegido
PASO=importar wlst.sh ~/lab/usuarios.py 2>&1 | grep PASO
for i in $(seq 24); do
  [ "$(curl -s -o /dev/null -w '%{http_code}' -u 'eva:Curso2026!' $S1/protegido)" = 403 ] && break; sleep 5
done; echo "eva ha vuelto tras $((i*5)) s"
grep 'BEA-090163\|BEA-090075' $D/servers/AdminServer/logs/AdminServer.log | tail -4 | sed 's/.*<\(BEA-[0-9]*\)> /\1 /'
```

Borrada, un `401`: ya no existe. Tras importar vuelve, con su contraseña de
antes y sin parar nada, aunque **no al instante**: la carga se hace por
detrás y tarda entre unos segundos y un minuto. El log cuenta lo que ha hecho:

```
BEA-090163 <The Authenticator provider did not import a duplicate LDAP entry: uid=ana,ou=people,ou=myrealm,dc=curso>
BEA-090163 <The Authenticator provider did not import a duplicate LDAP entry: uid=luis,ou=people,ou=myrealm,dc=curso>
BEA-090163 <The Authenticator provider did not import a duplicate LDAP entry: uid=marta,ou=people,ou=myrealm,dc=curso>
BEA-090075 <The Authenticator provider has had its LDIF information loaded from: /u01/oracle/user_projects/home/copias/usuarios.ldift.>
```

> Importar **sólo añade lo que falta**. A los que ya existen no los toca
> (`BEA-090163`): ni les devuelve una contraseña cambiada ni borra a los
> creados después de la exportación. Para volver exactamente al estado de la
> copia hay que restaurar los ficheros del LDAP con el AdminServer parado.

---

## Preguntas

1. Desarrollo entrega el mismo `curso.war` para pruebas y para producción.
   Nombra tres cosas que pondrías en el plan de cada entorno.
2. Con el gestor de trabajo, las peticiones lentas tardan más que antes. ¿Es
   un buen trato? ¿Cuándo no lo sería?
3. Diez peticiones esperan aplazadas y sigue llegando gente. ¿Qué restricción
   añadirías para que la cola no crezca sin límite, y qué vería el usuario?
4. Tienes una copia de `config/` de ayer y nada más. ¿Arranca el dominio en
   una máquina nueva? ¿Qué echarías de menos?
5. Mientras el AdminServer estaba parado, ¿qué seguía funcionando y qué no?
6. ¿Por qué la configuración se restaura con el AdminServer parado y los
   usuarios se pueden importar en caliente?

---

## Chuleta

```bash
# Redesplegar con un plan
cd $D && . bin/setDomainEnv.sh >/dev/null 2>&1
java weblogic.Deployer -adminurl t3://maquina-0.maquinas:7001 -username weblogic -password "$TTYD_CLAVE" -redeploy -name curso -plan /ruta/plan.xml

# Qué hay desplegado y en qué estado
java weblogic.Deployer -adminurl t3://maquina-0.maquinas:7001 -username weblogic -password "$TTYD_CLAVE" -listapps

# Gestores de trabajo: en ejecución y aplazadas
curl -s -u "weblogic:$TTYD_CLAVE" "$B/domainRuntime/serverRuntimes/servidor1/maxThreadsConstraintRuntimes?links=none"

# Copia mínima de un dominio
tar czf ~/copias/dominio-$(date +%Y%m%d-%H%M).tgz -C $D config security servers/AdminServer/security servers/AdminServer/data/ldap nodemanager/nodemanager.properties bin/setUserOverrides.sh lib

# Usuarios
PASO=exportar wlst.sh ~/lab/usuarios.py
PASO=importar wlst.sh ~/lab/usuarios.py
```
