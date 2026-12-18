# Laboratorio 7 — Seguridad: usuarios, grupos, roles, bloqueos, cifrado y SSL

Objetivo: abrir la zona protegida de la aplicación `curso` a quien debe
entrar, y de paso recorrer lo que un administrador toca de seguridad en el día
a día: **dónde viven los usuarios**, cómo llega un usuario a tener un rol, qué
pasa cuando alguien falla la contraseña, quién puede hacer qué en la consola,
cómo se guardan las contraseñas y cómo se enciende SSL.

Necesitas la aplicación `curso` desplegada (el primer apartado del
laboratorio 6). Si no tienes `servidor2`, haz todo contra `servidor1` y
sáltate lo que lleve `$S2`.

Los atajos de siempre:

```bash
# en maquina-0
B=http://maquina-0.maquinas:7001/management/weblogic/latest
S1=http://maquina-0.maquinas:8001/curso      # servidor1, directo
S2=http://maquina-1.maquinas:8001/curso      # servidor2, directo
```

> **Un aviso antes de empezar.** No pruebes con un usuario hasta que el
> laboratorio te lo diga. Cada intento fallido cuenta, **aunque el usuario
> todavía no exista**, y al quinto WebLogic bloquea ese nombre media hora. Lo
> verás a propósito en el apartado 6.

---

## 1. El punto de partida: 401 y 403

```bash
curl -s -o /dev/null -w 'sin usuario:  %{http_code}\n' $S1/protegido
curl -s -o /dev/null -w 'con weblogic: %{http_code}\n' -u "weblogic:$TTYD_CLAVE" $S1/protegido
```

```
sin usuario:  401
con weblogic: 403
```

Son dos respuestas distintas a dos preguntas distintas:

| Código | Pregunta | Significa |
|---|---|---|
| `401` | **Autenticación**: ¿quién eres? | No te has identificado, o la contraseña está mal. |
| `403` | **Autorización**: ¿puedes entrar aquí? | Sé quién eres, y no tienes permiso. |
| `200` | | Identificado y con permiso. |

`weblogic` es el administrador de todo el dominio y aun así recibe un `403`:
administrar WebLogic no da permisos **dentro** de las aplicaciones. La
aplicación pide un rol suyo, y nadie lo tiene todavía.

---

## 2. El *realm* y sus proveedores

Toda la seguridad de un dominio cuelga de un *realm* (dominio de seguridad).
Viene uno creado, `myrealm`, y dentro tiene **proveedores**: piezas
intercambiables, cada una con un trabajo.

En la consola, el cuarto árbol: **Árbol de datos de seguridad** → Dominios →
`myrealm`. Verás cuatro ramas:

| Rama | Proveedor por defecto | Su trabajo |
|---|---|---|
| Proveedores de Autenticación | `DefaultAuthenticator` | Comprobar usuario y contraseña. Guarda usuarios y grupos. |
| Asignaciones de Roles | `XACMLRoleMapper` | Decidir qué roles tiene un usuario en cada momento. |
| Autorizadores | `XACMLAuthorizer` | Decidir si un rol puede usar un recurso (las políticas). |
| Asignadores de credenciales | `DefaultCredentialMapper` | Guardar credenciales para llamar a sistemas externos. |

Un LDAP corporativo o un Active Directory se conectan aquí: se añade **otro
proveedor de autenticación** al lado del que hay. Eso es configuración y se
hace en **Editar Árbol** → Seguridad; este cuarto árbol sólo maneja los
**datos** de los proveedores que ya existen.

¿Y dónde guarda `DefaultAuthenticator` sus usuarios? No en `config.xml`:

```bash
ls $D/servers/AdminServer/data/ldap/ldapfiles
ls $D/servers/servidor1/data/ldap/ldapfiles
```

Cada servidor lleva dentro un **LDAP embebido**. El del AdminServer es el
maestro y los servidores gestionados tienen una réplica: por eso un usuario
creado en la consola funciona al momento en `servidor1` y en `servidor2`, sin
reiniciar nada.

> Consecuencia para las copias de seguridad: copiar `config/` **no** copia los
> usuarios. Hay que copiar también `servers/AdminServer/data/ldap`, o usar los
> botones **Exportar** / **Importar** de la página de `DefaultAuthenticator`.

---

## 3. Un grupo y un usuario, en la consola

**Árbol de datos de seguridad** → Dominios → `myrealm` → Proveedores de
Autenticación → `DefaultAuthenticator` → **Grupos**.

![Los grupos que trae WebLogic](img/lab7-01-grupos.png)

Los ocho que hay son de WebLogic; volveremos a ellos en el apartado 7. Pulsa
**Nuevo**:

| Campo | Valor |
|---|---|
| Nombre | `CursoAdmins` |
| Descripción | `Administradores de la aplicación del curso` |

**Crear**. Fíjate en que **no hay carrito**: no es configuración, es un dato,
y se escribe en el LDAP en el momento.

Ahora **Usuarios** → **Nuevo**:

| Campo | Valor |
|---|---|
| Nombre | `ana` |
| Descripción | `Administra la aplicación` (es obligatoria) |
| Contraseña | `Curso2026!` |

![Formulario de usuario nuevo](img/lab7-02-usuario-nuevo.png)

**Crear**. La página del usuario tiene cuatro pestañas: General, Contraseña,
Atributos y **Miembros**. En **Miembros**, marca `CursoAdmins` en
«Disponibles», pásalo a «Seleccionados» con `>` y pulsa **Guardar**.

![ana, miembro de CursoAdmins](img/lab7-03-miembros.png)

Compruébalo:

```bash
curl -s -o /dev/null -w 'servidor1: %{http_code}\n' -u 'ana:Curso2026!' $S1/protegido
curl -s -o /dev/null -w 'servidor2: %{http_code}\n' -u 'ana:Curso2026!' $S2/protegido
curl -s -u 'ana:Curso2026!' $S2/protegido | grep -o '<tr>.*</tr>' | sed 's/<[^>]*>/ /g'
```

```
servidor1: 200
servidor2: 200
  Usuario  ana
  Principal  ana
  ¿Rol administrador-curso?  true
  ¿Rol consulta-curso?  false
  Autenticacion  BASIC
  ¿Conexion segura?  false
```

`200` en los dos servidores, y la aplicación reconoce a `ana` con el rol
`administrador-curso`. Guarda ese «¿Conexión segura? false» para el
apartado 10.

Prueba también una contraseña floja: crea un usuario `pepe` con contraseña
`abc`. No te deja (`password must be at least 8 characters long`): la política
por defecto exige ocho caracteres.

---

## 4. El resto, con un script

Tres usuarios se crean a mano. Trescientos, no.

```bash
cd ~/lab
curl -fsSLO https://raw.githubusercontent.com/IvanciniGT/formacionWeblogic2/main/labs/recursos/crear-usuarios.py
cat crear-usuarios.py
wlst.sh ~/lab/crear-usuarios.py
```

```
CursoAdmins    ana   True
CursoConsulta  luis  True
CursoConsulta  eva   False
```

Compara el script con `crear-jms.py` del laboratorio 6: aquí **no hay
`edit()` ni `activate()`**, por lo mismo que en la consola no había carrito.

Queda así:

| Usuario | Grupo | Debe poder entrar |
|---|---|---|
| `ana` | `CursoAdmins` | Sí |
| `luis` | `CursoConsulta` | Sí |
| `eva` | ninguno | No |

```bash
for u in ana luis eva; do
  printf '%-5s ' $u
  curl -s -o /dev/null -w '%{http_code} ' -u "$u:Curso2026!" $S1/protegido
  curl -s -o /dev/null -w '%{http_code}\n' -u "$u:Curso2026!" $S2/protegido
done
```

```
ana   200 200
luis  200 200
eva   403 403
```

`eva` existe y su contraseña es buena —por eso no es un `401`—, pero no tiene
ningún rol de la aplicación: `403`.

---

## 5. De dónde sale el rol

Has creado **grupos**, y la aplicación pregunta por **roles**. El puente está
dentro del WAR, en dos ficheros:

```bash
unzip -p /u01/oracle/user_projects/apps/curso.war WEB-INF/web.xml | grep -B2 -A12 '<security-constraint>'
unzip -p /u01/oracle/user_projects/apps/curso.war WEB-INF/weblogic.xml | grep -A3 '<security-role-assignment>'
```

| Fichero | Lo escribe | Dice |
|---|---|---|
| `web.xml` (estándar) | Desarrollo | «`/protegido` exige el rol `administrador-curso` o `consulta-curso`». |
| `weblogic.xml` (de WebLogic) | Desarrollo y operación, de acuerdo | «El rol `administrador-curso` lo tiene el grupo `CursoAdmins`». |
| El *realm* | El administrador | «`ana` pertenece a `CursoAdmins`». |

La cadena completa es **usuario → grupo → rol → recurso**, y tú sólo has
tocado el primer eslabón. Así debe ser: el administrador mete y saca gente de
grupos, y no necesita saber qué URL protege cada aplicación.

Esto es el **modelo de seguridad «Sólo DD»** que elegiste al desplegar: roles
y políticas salen de los descriptores (*deployment descriptors*) y de ningún
otro sitio. Míralo en la consola: **Árbol de datos de seguridad** → Dominios →
`myrealm` → Asignaciones de Roles → `XACMLRoleMapper` → Despliegues de
aplicación → `curso` → **Roles**.

![Los roles de la aplicación, vacíos y con su aviso](img/lab7-04-roles-app.png)

La tabla está vacía y lo avisa: con «Sólo DD» la consola no puede modificar
los roles de este despliegue. Para cambiar qué grupo tiene qué rol habría que
tocar `weblogic.xml` (o un plan de despliegue) y redesplegar.

**Ejercicio.** `eva` cambia de departamento y ahora debe poder consultar. En
la consola: Usuarios → `eva` → **Miembros** → `CursoConsulta` → **Guardar**.
Y pruébalo varias veces seguidas:

```bash
for i in 1 2 3 4 5 6; do
  curl -s -o /dev/null -w 'servidor1: %{http_code}   ' -u 'eva:Curso2026!' $S1/protegido
  curl -s -o /dev/null -w 'servidor2: %{http_code}\n' -u 'eva:Curso2026!' $S2/protegido
  sleep 10
done
```

No cambia al instante: cada servidor **recuerda durante un rato** a qué grupos
pertenece un usuario que ya ha visto, para no consultar el LDAP en cada
petición. En las pruebas tardó entre 40 y 60 segundos, y no lo mismo en los
dos servidores.

> Vale igual al revés, y ahí importa más: **sacar a alguien de un grupo no le
> corta el acceso al instante**. Si hay que cortar ya, se le cambia la
> contraseña o se borra el usuario.

Deja a `eva` como estaba: quítala de `CursoConsulta`.

---

## 6. Bloqueo de cuentas

Alguien intenta adivinar la contraseña de `eva`:

```bash
for i in 1 2 3 4 5 6; do curl -s -o /dev/null -w '%{http_code} ' -u "eva:mal$i" $S1/protegido; done; echo
curl -s -o /dev/null -w 'servidor1, con la buena: %{http_code}\n' -u 'eva:Curso2026!' $S1/protegido
curl -s -o /dev/null -w 'servidor2, con la buena: %{http_code}\n' -u 'eva:Curso2026!' $S2/protegido
```

```
401 401 401 401 401 401
servidor1, con la buena: 401
servidor2, con la buena: 401
```

Con la contraseña **correcta** ya no entra, y tampoco por `servidor2`, donde
nadie ha fallado: los miembros del clúster comparten la cuenta de fallos.
Desde fuera, una cuenta bloqueada y una contraseña mala se ven igual, un
`401`; la diferencia está en el log:

```bash
grep BEA-090078 $D/servers/servidor1/logs/servidor1.log | tail -1 | sed 's/.*<BEA-090078> //'
```

```
<User eva in security realm myrealm has had  5 invalid login attempts, locking account for 30 minutes. Client address: 10.10.42.141.>
```

Dice quién, cuántos intentos y **desde qué dirección**. En la consola:
**Supervisar árbol** → Seguridad → Tiempos de ejecución de dominio →
`myrealm`, una fila por servidor.

![Fallos de conexión y usuarios bloqueados, por servidor](img/lab7-05-bloqueos.png)

Las reglas del bloqueo son del *realm*:

```bash
curl -s -u "weblogic:$TTYD_CLAVE" "$B/serverConfig/securityConfiguration/realms/myrealm/userLockoutManager?links=none&fields=lockoutEnabled,lockoutThreshold,lockoutDuration,lockoutResetDuration"
```

| Dato | Valor | Significa |
|---|---|---|
| `lockoutThreshold` | 5 | Fallos seguidos que bloquean. |
| `lockoutResetDuration` | 5 | Minutos en los que tienen que ocurrir esos fallos. |
| `lockoutDuration` | 30 | Minutos que dura el bloqueo. |

`eva` no va a esperar media hora. Esa pantalla de la consola sólo enseña los
contadores; para desbloquear, la operación está en el servidor:

```bash
L=domainRuntime/serverRuntimes/servidor1/serverSecurityRuntime/realmRuntimes/myrealm/userLockoutManagerRuntime
H='-H X-Requested-By:lab -H Content-Type:application/json'
curl -s -u "weblogic:$TTYD_CLAVE" $H -X POST -d '{"userName":"eva"}' "$B/$L/isLockedOut"; echo
curl -s -u "weblogic:$TTYD_CLAVE" $H -X POST -d '{"userName":"eva"}' "$B/$L/clearLockout"; echo
curl -s -o /dev/null -w 'servidor1: %{http_code}\n' -u 'eva:Curso2026!' $S1/protegido
curl -s -o /dev/null -w 'servidor2: %{http_code}\n' -u 'eva:Curso2026!' $S2/protegido
```

`isLockedOut` responde `true`, `clearLockout` la libera, y vuelve el `403` de
siempre en los dos servidores.

> El bloqueo protege y a la vez es un arma: cualquiera que conozca el nombre
> de un usuario puede dejarle sin entrar fallando cinco veces. Con `weblogic`
> también. Por eso el usuario administrador no debería llamarse `weblogic` en
> producción, y por eso la consola no se publica en internet.

---

## 7. Quién puede hacer qué en la consola

Los ocho grupos que viste al principio son los que reparten la
administración. Los cuatro que importan:

| Grupo | Rol que da | Puede |
|---|---|---|
| `Administrators` | `Admin` | Todo. |
| `Deployers` | `Deployer` | Ver la configuración y desplegar aplicaciones. |
| `Operators` | `Operator` | Ver la configuración y arrancar o parar servidores. |
| `Monitors` | `Monitor` | Sólo mirar. |

Aquí el puente grupo → rol sí está en el *realm*: **Árbol de datos de
seguridad** → … → `XACMLRoleMapper` → Global → Roles → `Monitor`. Su
condición es «pertenecer al grupo `Monitors`».

Crea en la consola una usuaria `marta` (descripción `Guardia: solo mira`,
contraseña `Curso2026!`) y métela en el grupo **`Monitors`**.

```bash
H='-H X-Requested-By:lab -H Content-Type:application/json'
curl -s -o /dev/null -w 'marta lee el estado:  %{http_code}\n' -u 'marta:Curso2026!' "$B/domainRuntime/serverLifeCycleRuntimes?links=none&fields=name,state"
curl -s -o /dev/null -w 'marta para servidor2: %{http_code}\n' -u 'marta:Curso2026!' $H -X POST -d '{}' "$B/domainRuntime/serverLifeCycleRuntimes/servidor2/shutdown"
curl -s -o /dev/null -w 'marta abre edición:   %{http_code}\n' -u 'marta:Curso2026!' $H -X POST -d '{}' "$B/edit/changeManager/startEdit"
curl -s -o /dev/null -w 'luis lee el estado:   %{http_code}\n' -u 'luis:Curso2026!' "$B/domainRuntime/serverLifeCycleRuntimes?links=none&fields=name,state"
curl -s -o /dev/null -w 'marta en la aplicación: %{http_code}\n' -u 'marta:Curso2026!' $S1/protegido
```

```
marta lee el estado:  200
marta para servidor2: 403
marta abre edición:   400
luis lee el estado:   403
marta en la aplicación: 403
```

`marta` mira y no toca. `luis`, que entra en la aplicación, no puede ni mirar
la administración; y `marta`, al revés. Son dos mundos de permisos sobre el
mismo almacén de usuarios.

Sal de la consola (**Desconectarse**) y entra como `marta`:

![La consola vista por una usuaria Monitor](img/lab7-06-monitor.png)

Sólo le quedan dos árboles, los de lectura. Ni «Editar Árbol» ni «Árbol de
datos de seguridad». Vuelve a entrar como `weblogic` para seguir.

---

## 8. Quién cambió qué: auditoría de configuración

Con varios administradores, la pregunta llega tarde o temprano. **Editar
Árbol** → Entorno → Dominio → pestaña General → marca **Mostar Campos
Avanzados** → **Tipo de Auditoría de Configuración**:

![El desplegable de auditoría](img/lab7-07-auditoria.png)

Elige `log`, **Guardar**, y en el carrito **Confirmar Cambios**. No pide
reinicio. Desde ahora queda apuntado quién toca qué. Haz algo que merezca
apuntarse: en el árbol de datos de seguridad, mete a `eva` en `CursoConsulta`
y vuelve a sacarla. Y mira el log del AdminServer:

```bash
grep 'BEA-159904\|BEA-159909\|DefaultAuthenticator' $D/servers/AdminServer/logs/AdminServer.log | grep 'BEA-1599' | sed 's/.*<\(BEA-1599[0-9]*\)> /\1 /' | tail -6
```

```
BEA-159909 <USER weblogic, configuration auditing is enabled.>
BEA-159907 <USER weblogic INVOKED ON Security:Name=myrealmDefaultAuthenticator METHOD addMemberToGroup PARAMS CursoConsulta; eva>
BEA-159907 <USER weblogic INVOKED ON Security:Name=myrealmDefaultAuthenticator METHOD removeMemberFromGroup PARAMS CursoConsulta; eva>
```

Quién, qué operación y con qué datos. Los cambios de configuración salen con
otro código, y los verás al final del apartado 10:

| Código | Significa |
|---|---|
| `BEA-159904` | Alguien ha **modificado** un atributo de la configuración: objeto, atributo, valor anterior y valor nuevo. |
| `BEA-159907` | Alguien ha **invocado** una operación: abrir edición, activar, cambiar un grupo… |

> `BEA-159907` es muy ruidoso: la consola invoca cientos de operaciones de
> lectura sólo por pintar una página. Filtra siempre por lo que buscas.

Sólo sirve si cada administrador entra con **su** usuario. Si todos usan
`weblogic`, el log dirá siempre `weblogic`.

---

## 9. Cómo se guardan las contraseñas

WebLogic necesita contraseñas para trabajar solo: la del administrador para
arrancar, la de la base de datos para abrir el pool, la del Node Manager.
Están en disco:

```bash
sed 's/=.*/=…/' $D/servers/AdminServer/security/boot.properties
grep -o '<[a-z-]*encrypted>' $D/config/config.xml | sort | uniq -c
grep -o 'password-encrypted>{AES256}.\{12\}' $D/config/jdbc/cursoDS-*-jdbc.xml
ls -l $D/security/SerializedSystemIni.dat
```

Todas empiezan por `{AES256}`: cifradas con una clave que es **de este
dominio** y que está en `security/SerializedSystemIni.dat`. Cifra tú algo:

```bash
cd $D && . bin/setDomainEnv.sh >/dev/null 2>&1
java weblogic.security.Encrypt hola | tail -1
java weblogic.security.Encrypt hola | tail -1
```

Dos veces la misma palabra, dos resultados distintos: lleva sal. Esto sirve
para poner una contraseña ya cifrada en un fichero o en un script.

Es **cifrado, no resumen**: tiene vuelta atrás, porque WebLogic necesita la
contraseña en claro para entregársela a la base de datos. Y quien tenga los
dos ficheros puede hacer lo mismo que hace WebLogic:

```bash
cat > ~/lab/descifrar.py <<'EOF'
import os
from weblogic.security.internal import SerializedSystemIni
from weblogic.security.internal.encryption import ClearOrEncryptedService
# La clave del dominio: sin este fichero, lo cifrado no se puede leer.
servicio = ClearOrEncryptedService(SerializedSystemIni.getEncryptionService(os.environ['D']))
print 'EN CLARO:', servicio.decrypt(os.environ['CIFRADO'])
EOF
export CIFRADO=$(java weblogic.security.Encrypt hola | tail -1)
echo $CIFRADO
wlst.sh ~/lab/descifrar.py 2>&1 | grep 'EN CLARO'
```

```
EN CLARO: hola
```

Ahora con la contraseña de la base de datos:

```bash
export CIFRADO=$(grep -o '{AES256}[^<]*' $D/config/jdbc/cursoDS-*-jdbc.xml)
wlst.sh ~/lab/descifrar.py 2>&1 | grep 'EN CLARO'
```

Sale la contraseña de PostgreSQL. Lo que se deduce:

- El cifrado protege de **quien ve un fichero suelto** (una copia de
  `config.xml` en un correo, en un repositorio…), no de quien entra en la
  máquina con el usuario de WebLogic.
- Lo que hay que proteger es `SerializedSystemIni.dat`: permisos sólo para el
  usuario de WebLogic, y nunca en el mismo sitio que una copia de `config/`.
- Es la explicación del laboratorio 4: `pack` y `unpack` llevan ese fichero a
  la otra máquina. Un dominio creado aparte tiene **otra clave** y no puede
  leer las contraseñas del primero (`BEA-090518 Could not decrypt`).

---

## 10. SSL

La página protegida dice «¿Conexión segura? false», y con autenticación
`BASIC` eso significa que **la contraseña viaja en claro** en cada petición.

**Editar Árbol** → Entorno → Servidores → `servidor1` → pestaña General:

| Campo | Valor |
|---|---|
| Puerto de Recepción SSL Activado | **Encendido** |
| Puerto de Recepción SSL | `8002` (no deja escribirlo hasta encender el interruptor) |

**Guardar**, y en el carrito **Confirmar Cambios**. Haz lo mismo en
`servidor2`. No pide reinicio: el puerto se abre en caliente.

```bash
curl -s  -o /dev/null -w 'sin -k: %{http_code}\n' https://maquina-0.maquinas:8002/curso/salud; echo "curl ha salido con $?"
curl -sk -o /dev/null -w 'con -k: %{http_code}\n' https://maquina-0.maquinas:8002/curso/salud
curl -sk -u 'ana:Curso2026!' https://maquina-0.maquinas:8002/curso/protegido | grep -o '<tr>.*</tr>' | sed 's/<[^>]*>/ /g' | tail -1
```

```
sin -k: 000
curl ha salido con 60
con -k: 200
  ¿Conexion segura?  true
```

Funciona, pero `curl` sólo lo acepta con `-k`, que es «no compruebes el
certificado». Mira por qué:

```bash
curl -skv https://maquina-0.maquinas:8002/curso/salud 2>&1 | grep -i 'SSL connection\|subject:\|issuer:\|expire date'
grep 'BEA-09017\|BEA-09016' $D/servers/servidor1/logs/servidor1.log | tail -4 | sed 's/.*<\(BEA-[0-9]*\)> /\1 /' | cut -c1-200
```

```
* SSL connection using TLSv1.3 / TLS_AES_256_GCM_SHA384
*  subject: C=US; ST=MyState; L=MyTown; O=WebLogic Demo Certificate Authority; OU=FOR TESTING ONLY; CN=maquina-0
*  expire date: Jun 14 00:04:07 2027 GMT
*  issuer: C=US; ST=MyState; L=MyTown; O=WebLogic Demo Certificate Authority; OU=FOR TESTING ONLY; CN=CertGenCA_curso
```

| Lo que ves | Por qué no vale para producción |
|---|---|
| `FOR TESTING ONLY`, emitido por `CertGenCA_curso` | Una autoridad que se inventó el dominio al crearse. Ningún cliente la conoce. |
| `CN=maquina-0` | El nombre corto de la máquina, no el nombre por el que entran los usuarios. |
| Caduca a los seis meses | Y nadie lo va a renovar. |
| `DemoIdentity.p12`, `DemoTrust.p12` en `$D/security` | Almacenes de demostración, con contraseña conocida por todo el mundo. |

En un servidor hay dos almacenes, y conviene no confundirlos:

| Almacén | Contiene | Responde a |
|---|---|---|
| **Identidad** | La clave privada y el certificado del servidor. | «¿Quién soy yo?» |
| **Confianza** | Los certificados de las autoridades que acepto. | «¿De quién me fío?» |

Se configuran en `servidor1` → pestaña **Seguridad** → **Almacén de claves**
(qué ficheros) y **SSL** (qué alias y qué clave usar dentro). Míralas, sin
cambiar nada: ahora mismo el servidor usa los almacenes de demostración.

La gestión de certificados nueva de 15.1.1 está en **Supervisar árbol** →
Seguridad: «Almacén de claves de dominio», «Server Keystores» y «Server
Certificate Management». Ábrelas para saber dónde están.

Y la auditoría del apartado 8 ha apuntado lo que acabas de hacer:

```bash
grep BEA-159904 $D/servers/AdminServer/logs/AdminServer.log | sed 's/.*<BEA-159904> //' | tail -4
```

```
<USER weblogic MODIFIED com.bea:Name=servidor1,Type=SSL,Server=servidor1 ATTRIBUTE Enabled FROM false TO true>
<USER weblogic MODIFIED com.bea:Name=servidor1,Type=SSL,Server=servidor1 ATTRIBUTE ListenPort FROM 7002 TO 8002>
<USER weblogic MODIFIED com.bea:Name=servidor2,Type=SSL,Server=servidor2 ATTRIBUTE Enabled FROM false TO true>
<USER weblogic MODIFIED com.bea:Name=servidor2,Type=SSL,Server=servidor2 ATTRIBUTE ListenPort FROM 7002 TO 8002>
```

Dos avisos:

- El balanceador `aplicacion` sólo publica el `8001`. Por SSL has entrado
  **directo** a cada servidor; `https://aplicacion:8002` no responde. En un
  entorno real el SSL de cara al usuario suele terminar en el balanceador o
  en el servidor web de delante, y este de WebLogic protege el tramo interno.
- El puerto `8001` sigue abierto. SSL de verdad es además **apagar el puerto
  sin cifrar** («Puerto de Recepción Activado») cuando ya nadie lo use.

---

## Preguntas

1. Un usuario llama: «no puedo entrar». ¿Qué tres causas distintas has visto
   hoy, y qué mirarías para distinguirlas?
2. ¿Por qué `weblogic` recibe un `403` en `/curso/protegido`? ¿Qué harías para
   que pudiera entrar, y qué te parece esa solución?
3. Mañana la empresa conecta WebLogic a su Active Directory. ¿Qué cambia en
   `weblogic.xml`? ¿Qué tiene que existir en el Active Directory?
4. Restauras `config/` de la copia de ayer. ¿Qué ha pasado con los usuarios
   que creaste hoy?
5. Has sacado a `ana` de `CursoAdmins` porque deja la empresa esta tarde. ¿Es
   suficiente?
6. ¿Qué protege el `{AES256}` de `config.xml` y qué no?
7. ¿Qué tres cosas cambiarías del SSL de este laboratorio antes de dar el
   servidor por bueno?

---

## Chuleta

```bash
B=http://maquina-0.maquinas:7001/management/weblogic/latest
H='-H X-Requested-By:lab -H Content-Type:application/json'
L=domainRuntime/serverRuntimes/servidor1/serverSecurityRuntime/realmRuntimes/myrealm/userLockoutManagerRuntime

# ¿Está bloqueado? / desbloquear
curl -s -u "weblogic:$TTYD_CLAVE" $H -X POST -d '{"userName":"eva"}' "$B/$L/isLockedOut"
curl -s -u "weblogic:$TTYD_CLAVE" $H -X POST -d '{"userName":"eva"}' "$B/$L/clearLockout"

# Fallos de conexión y bloqueos de un servidor
curl -s -u "weblogic:$TTYD_CLAVE" "$B/$L?links=none"

# Bloqueos y cambios de configuración en los logs
grep BEA-090078 $D/servers/servidor1/logs/servidor1.log | sed 's/.*<BEA-090078> //'
grep BEA-159904 $D/servers/AdminServer/logs/AdminServer.log | sed 's/.*<BEA-159904> //'

# Cifrar un valor con la clave de este dominio
cd $D && . bin/setDomainEnv.sh >/dev/null 2>&1 && java weblogic.security.Encrypt 'valor' | tail -1

# Qué certificado presenta un servidor
curl -skv https://maquina-0.maquinas:8002/ 2>&1 | grep -i 'subject:\|issuer:\|expire date'
```

| Código | Significa |
|---|---|
| `401` | Sin identificar, contraseña mala **o cuenta bloqueada**. |
| `403` | Identificado, sin permiso. |
| `BEA-090078` | Cuenta bloqueada por intentos fallidos, con la dirección de origen. |
| `BEA-159904` | Auditoría: atributo de configuración modificado, y por quién. |
| `BEA-090171` | El servidor carga su certificado de identidad, y de qué almacén. |
| `BEA-090518` | No se puede descifrar: la clave del dominio no es la que cifró el valor. |
