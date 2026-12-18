
# Pool de BBDD agotado

Qué hacemos? Por donde miramos.

Miramos log. Del server.
AQUI NO HAY NADA POR DEFECTO (A no ser que activemos un profilling que registre las conexiones a la base de datos).

## Un parámetro que podemos tocar:

Timeout de Conexión Inactiva (Inactive Connection Timeout)	20	Una conexión reservada que lleva 20 s sin usarse se le quita a quien la tenga y vuelve al pool.

Imaginad un sistema, que ante una petición:
    - Abra conexión a BBDD (Eufemismo.. realmente no abre conexión, TOMA CONEXION DEL POOL)
    - Hace una query... para sacar unos datos
    - Empieza a componer un informe...          20segundos
    - Necesita en el futuro inmediato hacer más queries
       Y aquí va de nuevo a hacer su query y LE HAN ROBAO LA CONEXION!  EXPLOSION!

       ^^^ESTO ATENDERIA A UN MAL DISEÑO DE SISTEMA. Lo normal es que desarrollo hubiera liberado la conexión si necesitaba hacer operaciones largas entre queries.

       Pero no todos los casos son asi:

       Si trabajo en un sistema con Transacciones Distribuidas (Distributed Transactions), la conexión puede necesitar mantenerse abierta durante más tiempo, y en ese caso el Timeout de Conexión Inactiva puede causar problemas si se queda sin usar mientras la transacción sigue activa.

       Conexión BBDD1
        Hago queries, que queda abierta, pendiente de COMMIT (commit parcial)
       Conexión BBDD2  ESTO PUEDE TARDAR SUS 20 segundos.
        Hago queries, que queda abierta, pendiente de COMMIT (commit parcial)
       Cuando todas hayan acabado, genero commit global!  TWO_PHASE_COMMIT (driver XA)


---

# Stuck threads

Son hilos (peticiones) que tarda más de X tiempo en contestar... 10 minutos por defecto.
Se consideran "stuck" cuando superan ese tiempo y pueden indicar problemas de rendimiento o bloqueos en la aplicación.
Mientras el hilo esté bloqueado procesando esa petición, no es capaz de procesar otras peticiones, lo que puede afectar al rendimiento general del servidor.

Hay veces que son cosas "normales"... peticiones que tardan mucho (generar un informe) y no necesariamente indican un problema en el servidor. Sin embargo, si los hilos se quedan "stuck" con frecuencia, puede ser un síntoma de problemas más serios que requieren investigación.

Si se van quedando hilos bloqueados  (y puede ser por bugs dentro del sistema) el servidor aunque estrá up and running,se queda sin capacidad para atender peticiones. NOT_HEALTHY.


Dec 18, 2026, 9:15:34,548 AM Coordinated Universal Time <[STUCK] ExecuteThread: '11' for queue: 'weblogic.kernel.Default (self-tuning)' has been busy for "76" seconds working on the request "Http Request Information: weblogic.serv

De donde sale el 76...?
Lo que hemos dicho es que cada 30 segundos se mire si un hilo lleva bloqueado (sin volver al pool) durante más de 60 segundos.

Dependerá de cuando se ejecute la sonda (la que se ejecuta cada 30 segundos).

Si lanzo el hilo.. y la sonda entra a los 16 segundos... Verá que solo lleva 16 segundos y NO LO MARCA COMO BLOQUEADO
A los 30 segundos.. es decir 46 desde que se lanzó el hilo, la sonda vuelve a mirar. Todavía no ha superado los 60 segundos, así que sigue sin marcarlo como bloqueado.
A los 30 segundos, es decir, 76 desde que se lanzó el hilo, la sonda vuelve a mirar. Ahora sí ha superado los 60 segundos y lo marca como bloqueado.

Un stuck thread lo NORMAL es que no esté haciendo nada!
Si haciendo algo BIEN! Un informe.. o lo que sea. Acabará aunque sea muy tarde, pero no se considera un problema mientras esté dentro de lo esperado.

El problema es cuando no hacen nada.. se han quedado en un estado inconsistente.. a la espera de algo que no ocurre.
Un dato de BBDD, un dato de una cola de mensajería.. una confirmación de ... otro hilo.

Otra cosa es un hilo que quema CPU a tope! Esto no es muy normal si ocurre durante un periodo de tiempo muy largo.
ESTO ES OTRO DEFECTO DE UNA APP (BUG).
Aunque hagan cosas... la CPU NO ES NORMAL que quede al 100% durante mucho tiempo.
- Hará queries a bbdd           \
- Hará escrituras a disco        > No usa cpu.. y se intercalan estas operaciones con operaciones de CPU
- ...                           /


---
METRICAS                                                     LOGS
GRAFANA es solo una herramienta de visualización.       ~    KIBANA
Los datos los saca de PROMETHEUS.                       ~    ELASTICSEARCH  

Lo que haces es en las apps CONFIGURAMOS EXPORTADORES DE METRICAS PARA PROMETHEUS.

---

Hay apps o partes de aplciaciones que necesitan comunicarse entre si.
Y hay 2 formas de establecer comunicaciones:
- Sincronas
- Asincronas

Por ejemplo con una BBDD solemos comunicarnos de forma sincrona, es decir, hacemos una consulta y esperamos la respuesta antes de continuar con la siguiente operación.

Es como hacer una llamada de teléfono para padir datos.. y esperar a que la otra persona te responda antes de continuar con lo que estabas haciendo.

Hay otras formas que a veces interesan: Una app necesita que un email sea mandado.
Tengo que pedirle a un servidor de Email que mande el email.. pero eso pueden ser segundos.
Muchas veces lo que me interesa en este escenario es algo asi como mandar un WhatsApp: que es una comunicación ASINCRONA.

    Esta mi app        <COLA DE MENSAJERIA>         El servidor de Email
                        ^^^^
                        Equivalente a un grupo de whatsapp

Mi app anota alli que hay que mandar un email, y se olvida
El servidor de email le llegara ese mensaje en algun momento y lo procesará cuando pueda.

Weblogic me permite montar colas de mensajería (SIMPLES, Sencillas).
Hay herramienats muy especializadas en esto, como RabbitMQ, Kafka, etc., pero Weblogic ya trae su propio sistema de colas de mensajería.

En el caso de WLogic, lo que permite es montar colas de mensajería que cumplan con la especificación java JMS (Java Message Service). Que a su vez es parte de la spec: JEE (Jakarta Enterprise Edition)


# Parametros en arranque de la JVM (managed server)

ARGUMENTOS DEL NODE MANAGER hacia el managed server

> PROBLEMAS DE MEMORIA
-XX:+HeapDumpOnOutOfMemoryError -XX:HeapDumpPath=/u01/oracle/user_projects/volcados -XX:+ExitOnOutOfMemoryError

> Aquí mismo es donde configuro los de memoria:
- -Xms512m       -Xmx1024m
   ^^^ INICIAL  ^^^ MAXIMA      para el HEAP

   La recomendación es que sean iguales.
   Si no lo son, puede ser que cuando la JVM necesite esa memoria no la consiga y se produzca un OutOfMemoryError.

Voy a establecer esos datos.

---

Tengo una app que gestiona sus usuarios y tengo una tabla que uso para autonticar a los usuarios:

| USUARIO  |  PASSWORD |
|----------|-----------|    
| admin    |  admin    |
| user1    |  pass1    |
| user2    |  pass2    |

Para autenticar a un usuario que hace login:
SELECT * FROM usuarios WHERE USUARIO = ? AND PASSWORD = ?;

Cómo guardamos la contraseña en la tabla? ENCRIPTADA . Realmente esto sería una mala práctica. En un sistema serio de autenticación esto no se hace.

Si está encriptada es que se puede desencriptar. Y si me ganan la clave de encriptación, podrán obtener todas las contraseñas.

Normalmente estos sistema lo que guardan es un HASH (Huella) , que lleva un RESUMEN de la contraseña. Esto hace que sea IMPOSIBLE obtener la contraseña original a partir del hash. (solo hay una opción = FUERZA BRUTA!)

Un sistema serio ni siquiera guarda una huella.. guarda la huella de la huella de la huella y asi 1024 veces o cosas de ese estilo.

Esto está bien si solo me interesa AUTENTICAR.
Pero hay veces que SI NECESITO conocer la contraseña original, por ejemplo para integraciones con otros sistemas que requieren la contraseña del usuario. En esos casos, la encriptación reversible puede ser necesaria, aunque siempre con mucho cuidado y protegiendo la clave de encriptación.

    AdminServer
        v ^
    NodeManager

---

# SSL

Nos añade capa TLS (Transport Layer Security) sobre la comunicación HTTP. Y nos ayuda a prevenir algunos ataques como:
- el man-in-the-middle, donde un atacante podría interceptar y modificar la comunicación entre el cliente y el servidor.
- phishing, donde un atacante podría engañar al usuario para que revele información sensible, como credenciales, haciéndose pasar por un sitio legítimo.

Lo que hacemos es configurar al servidor también sus credenciales para autenticarle!
Certificado (embebe una clave publica) y una clave privada dentro del servidor
Se hace un reto.

En nuestro servidor necesitamos dar un certificado y una clave privada para que los clientes puedan verificar nuestra identidad y establecer una comunicación segura.

Toda comunicación queremos que vaya por HTTPS.
Weblogic me permite habilitarlo a nivel de servidor:
- PUERTO HTTP
- PUERTO HTTPS

Normalmente tenemos delante del servidor un balanceador

Hacia afuera el balanceador debe ofrecer también HTTPS. Y hay 2 opciones:
- Reencriptar la comunicación entre el balanceador y el servidor backend. (Balanceador tenga su propio certificado y clave privada)
- Pass-through, donde el balanceador simplemente reenvía la comunicación HTTPS al servidor backend sin desencriptarla. En este caso, el servidor backend debe tener su propio certificado y clave privada para manejar la 
comunicación segura.

    En este escenario normalmente el balanceador (actua como proxy reverso) tambien presenta su propio certificado y clave privada hacia los servidores... y lo usamos para asegurar que a los servidores backend solo lleguen peticiones del balanceador. En este caso, muchas veces usamos certificados AUTOFIRMADOS para comunicaciones internas entre balanceador y servidores.
    Los servidores llevan su propia clave privada y certificado para poder establecer comunicación segura con el balanceador.
    El balanceador , hacia nuestros servidores presenta su propio certificado y clave privada para autenticar su identidad y establecer comunicación segura.

    Todos ellos firmados por una CA propia... Y esa CA propia hay que registrarla en weblogic, dentro del almacén de certificados de confianza, para que weblogic pueda validar los certificados presentados por el balanceador y los servidores backend.

- Edge case donde el balanceador aporta HTTPS hacia el exterior, pero internamente las comunicaciones con el servidor backend pueden ser HTTP. Esto puede ser útil en entornos controlados donde se confía en la red interna, pero se debe tener cuidado con la seguridad. NO ES MUY DECENTE.