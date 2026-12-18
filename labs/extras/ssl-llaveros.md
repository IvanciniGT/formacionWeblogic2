# Extra: SSL con certificados propios — los llaveros

El [laboratorio 7](../lab7-seguridad.md#10-ssl) enciende el puerto SSL con el
certificado de demostración que trae el dominio, y avisa de que no vale para
producción. Esto es lo que falta: **dónde se guarda un certificado de verdad
y cómo se le dice a WebLogic que lo use**.

> **Esto no se ha ejecutado en el entorno del curso.** Son los pasos estándar
> de `keytool` y la configuración documentada de WebLogic. Tómalo como guía,
> y pruébalo en un entorno tuyo antes de fiarte de cada opción.

---

## 1. En un llavero, no suelto

Apache o nginx leen dos ficheros sueltos: un `.crt` con el certificado y un
`.key` con la clave privada. **WebLogic no.** Necesita *almacenes de claves*
(*keystores*, llaveros): ficheros protegidos con contraseña que llevan dentro
claves y certificados, cada uno bajo un nombre que se llama **alias**.

Hacen falta dos, y conviene no confundirlos:

| Llavero | Dentro lleva | Responde a | Protegido con |
|---|---|---|---|
| **Identidad** | La clave privada y el certificado del servidor, más la cadena de la autoridad que lo firmó. | «¿Quién soy yo?» | Contraseña del almacén y contraseña de la clave. |
| **Confianza** | Sólo certificados de autoridades. Ninguna clave privada. | «¿De quién me fío?» | Contraseña del almacén. |

El formato habitual es **PKCS12** (`.p12`); el antiguo, JKS (`.jks`), sigue
funcionando.

Los de demostración son `DemoIdentity.p12` y `DemoTrust.p12`, en
`$D/security`. Su contraseña la conoce todo el mundo: por eso no valen.

## 2. Crear el llavero de identidad

Con `keytool`, que viene en el JDK (`/u01/jdk/bin/keytool`).

**Primero, el par de claves.** La clave privada nace dentro del llavero y no
sale de él:

```bash
keytool -genkeypair -alias servidor1 -keyalg RSA -keysize 2048 \
  -dname "CN=aplicacion.empresa.com" \
  -ext "SAN=dns:aplicacion.empresa.com" \
  -keystore identidad.p12 -storetype PKCS12
```

El `CN` y el `SAN` son **el nombre por el que entran los usuarios**, no el
nombre de la máquina. Los navegadores de hoy miran sólo el `SAN`.

**Segundo, la petición de firma**, que es lo que se manda a la autoridad
certificadora (la de la empresa o una pública):

```bash
keytool -certreq -alias servidor1 -keystore identidad.p12 -file servidor1.csr
```

**Tercero, importar lo que devuelve la autoridad.** El orden importa: antes
su certificado (la cadena), después el del servidor, y con **el mismo alias**
con el que se creó la clave:

```bash
keytool -importcert -alias ca        -file ca.crt        -keystore identidad.p12
keytool -importcert -alias servidor1 -file servidor1.crt -keystore identidad.p12
```

Para ver qué ha quedado dentro:

```bash
keytool -list -v -keystore identidad.p12 | grep -i 'alias\|owner\|issuer\|valid\|chain'
```

### Si ya te dan el certificado y la clave sueltos

Es lo más frecuente: seguridad entrega un `.crt`, un `.key` y el certificado
de la autoridad. Se empaquetan en un llavero con `openssl`:

```bash
openssl pkcs12 -export -name servidor1 \
  -in servidor1.crt -inkey servidor1.key -certfile ca.crt \
  -out identidad.p12
```

## 3. Crear el llavero de confianza

Sólo lleva a la autoridad:

```bash
keytool -importcert -alias ca -file ca.crt -keystore confianza.p12 -storetype PKCS12
```

¿Para qué lo quiere un servidor, si quien comprueba el certificado es el
cliente? Porque WebLogic también hace de **cliente**: cuando el AdminServer
habla con un gestionado, cuando el Node Manager habla con ellos, cuando la
aplicación llama a otro servicio por HTTPS, o cuando se exige certificado al
usuario (SSL bidireccional).

## 4. Decírselo a WebLogic

En `servidor1` → pestaña **Seguridad**, dos pantallas:

**Almacén de claves** — qué ficheros:

| Campo | Valor |
|---|---|
| Almacenes de claves | De «identidad y confianza de demostración» a **identidad personalizada y confianza personalizada** |
| Almacén de identidad | Ruta de `identidad.p12`, tipo `PKCS12`, su contraseña |
| Almacén de confianza | Ruta de `confianza.p12`, tipo `PKCS12`, su contraseña |

**SSL** — qué hay que usar de dentro:

| Campo | Valor |
|---|---|
| Alias de la clave privada | `servidor1` |
| Contraseña de la clave privada | La de la clave |

Las contraseñas acaban en `config.xml` cifradas con `{AES256}`, como las que
viste en el apartado 9 del laboratorio 7.

Los ficheros tienen que estar **en la máquina de cada servidor**, en una ruta
que no se borre con el dominio y con permisos sólo para el usuario que
arranca WebLogic.

## 5. Y en un clúster

Cada servidor necesita su identidad. Hay tres formas de resolverlo:

| Opción | Cómo | Cuándo |
|---|---|---|
| Un certificado por servidor | Cada uno con su nombre | Máximo control, más trabajo de renovación. |
| Uno con varios nombres | Todos los servidores en el `SAN` | Lo más habitual en clústeres pequeños. |
| Comodín | `*.empresa.com` | Cómodo; si se filtra la clave, compromete todo el dominio DNS. |

Y recuerda lo que decía el laboratorio: lo normal es que el SSL de cara al
usuario **termine delante** (balanceador o servidor web), con su propio
certificado, y que el de WebLogic proteja sólo el tramo interno.

## 6. Dónde se falla

| Síntoma | Causa |
|---|---|
| El servidor no abre el puerto SSL al arrancar | El alias de la pantalla SSL no coincide con el del llavero, o la contraseña de la clave está mal. |
| El cliente dice que no puede validar el certificado | Se importó el certificado sin la cadena de la autoridad. |
| El cliente dice que el nombre no coincide | El `CN`/`SAN` es el nombre de la máquina y no el que usan los usuarios. |
| El AdminServer no consigue hablar con los gestionados | El llavero de confianza no tiene a la autoridad que firmó a los demás. |
| Un día deja de funcionar todo | El certificado ha caducado. La fecha se apunta en el calendario el día que se instala. |

## 7. Antes de darlo por bueno

Es la pregunta 7 del laboratorio 7:

1. Certificado de una autoridad que los clientes conozcan, con el nombre
   correcto en el `SAN`.
2. Llaveros propios, con contraseñas propias, fuera de `DemoIdentity` y
   `DemoTrust`.
3. Apagar el puerto sin cifrar cuando ya nadie lo use.

Y una cuarta que no se ve hasta que falla: **alguien responsable de
renovarlo**, con la fecha apuntada.

## Chuleta

```bash
keytool -list -v -keystore identidad.p12                       # qué hay dentro
keytool -genkeypair -alias A -keyalg RSA -keysize 2048 …       # par de claves
keytool -certreq    -alias A -keystore identidad.p12 -file A.csr
keytool -importcert -alias A -file A.crt -keystore identidad.p12
openssl pkcs12 -export -name A -in A.crt -inkey A.key -certfile ca.crt -out identidad.p12
curl -v https://servidor:8002/ 2>&1 | grep -i 'subject:\|issuer:\|expire'   # qué enseña el servidor
```
