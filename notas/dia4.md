
# Lab

Dominio:                 En base a una plantilla (básica de Oracle) + WLST
    Machine-0
    Machine-1

    AdmiServer
    Cluster:
        Servidor1
        Servidor2


Lo ejecutamos solo en Machine0.
Ambas tienen instalado Weblogic. Solo tenemos el dominio en machine0.
Nodemanager activarlo en machine0 y arrancar usando nodemanager el servidor1.
Tenemos servidor2 apagado.

Montar un Datasource JDBC para un postgres.
- Descargar driver y copiarlo a lib del dominio.
- Reiniciar servidores para que reconozcan el nuevo driver.
  - servidor1 (consola)
  - AdminServer (consola no podemos reiniciar)
- Configurar el datasource en Weblogic usando la consola.
- Probar la conexión para asegurarse de que funciona correctamente.

---

1. Vamos a desplegar una app -> Visitas

    Al hacer el despliegue tenemos 2 opciones:
    1. Tener el war en local (mi máquina)
       En este escenario al subir la app, tenemos que hacer un upload del war a través de la consola remota  
    2. Tener el war en el servidor (copiarlo al servidor) <--- Esto es lo que hemos hecho
       En este escenario, no necesitamos hacer un upload a través de la consola, ya que el war ya está en el servidor.
       Lo unico que hacemos es dar la ruta del war.



2. Montar ya el cluster!
   Copiar el dominio de un machine al otro machine! (pack/unpack) 
    ^ pack -> .jar ---> Necesitamos llevarlo al machine1 (no tenemos scp y lo haremos de otra forma) ---> unpack en machine1
    Levantamos nodemanager y arrancar el servidor2 desde machine1.

    Podremos jugar ya con el cluster (HA, replicación de sesiones...)
3. Nuevo despliegue... fallido! (curso-javax)
4. Haremos un despliegue de la misma app.. pero recodificada.
   Monitorización y troubleshooting del despliegue.
    - stuck threads
    - quedarnos sin conexiones a bbdd
    - Problemas de memoria!


---

# Modelo de seguridad en el despliegue de una app

Identificación          Decir quien soy
Autenticación           Comprobar que eres quien dices ser
Autorización            Sabiendo que eres quien dices ser, ver que tienes permitido hacer. <<< MODELO DE SEGURIDAD

La app no haremos que guarde usuarios ni compruebe contraseñas, sino que delegaremos la autenticación y autorización al servidor de aplicaciones (Weblogic).
Es algo parecido a lo del Datasource. Nuestra app no crea conexiones a la base de datos directamente, sino que delega esa responsabilidad al servidor de aplicaciones. Lo mismo podemos hacer con la AUTENTICACION.

Weblogic tiene su propia BBDD de usuarios (REALM)... podemos también usar otros mecanismos de autenticación en weblogic (LDAP, Active Directory)
Tendremos :
- Usuarios: "menchu"                        LDAP
- Grupos:   "administradores"               LDAP
- Roles:    "administrador-expedientes"     APP
- Políticas. Por ejemplo:
  - A la ruta /app1/privado solo pueden acceder los usuarios con el rol "administrador-expedientes"

Este tipo de cosas se suelen configurar en 2 ficheros:
- web.xml    (protecciones a nivel de la app, como qué roles pueden acceder a qué rutas)
             /app1/privado -> ROL: administrador-expedientes
- weblogic.xml (configuración específica de Weblogic, como mapeo de roles de la app)
  - El concepto de ROL es un concepto de app:
             GRUPO: administradores -> ROL: administrador-expedientes
         
                                        Mapeo de roles          Politica
Este modelo es el modelo DD.            weblogic.xml            web.xml
Esta el modelo:
Roles personalizados.                   consola                 web.xml
Roles y políticas personalizadas.       consola                 consola

Esto debe consensuarse con el equipo de seguridad y el equipo de desarrollo de la aplicación.

---

# Modo de Almacenamiento en Zona Intermedia

Cómo hacemos llegar la app al/a los managed server(s) encargado de su despliegue?

- stage: El Admin server copia la app a cada servidor destino.
- no-stage: El Admin server no copia la app. Todos lo servidores lo leen desde la misma ruta origen.

---

# Orden de Despliegue de una app

Es un orden relativo.
Por qué importa:
- Hay apps que necesitan de otras para funcionar correctamente (dependencias entre aplicaciones)
- Una app al arrancar precarga muchos datos de BBDD (Genera una cache inicial).. Si arranco muchas apps a la vez, puedo apretar mucho la BBDD. Me interesa secuenciarlas.

---

# Sobre logs

La gestión de logs es otra de las cosas que en un Kubernetes cambi. En kubernetes se suele usar una herramienta llamada LOKI.

                                  Mucho almacenamiento
                                    Almacenamiento
                                       CLUSTER
ELK -> Filebeat    -> (Logstash) -> Elasticsearch <- Kibana
       MetricBeat
        Este se monta normalmete dentro del entorno donde está weblogic (son programas muy ligeros)
        Y mira linea a linea los ficheros de log que se configuren.
        Hace un tail -f y cada linea se manda al ELASTIC (via un logstash o no)

Lo normal al usar ELK, es configurar un trozo de RAM con soporte al Filesystem.

Mount -> /var/log/app (por ejemplo) que apunta a un trozo de RAM.    100Kb (2 archivos rotados: 50kbs)
Y en este caso, bajamos buffer a 0.

---

# Pool del datasource:

Definimos un máximo de conexiones que puede tener el pool del datasource. Este valor es a nivel de dominio o de servidor?
ESTO ES A NIVEL DE SERVIDOR!
Cada servidor levanta su pool de conexiones. Y usa su driver propio.
Es decir, si un app la despliego en 4 servidores y tengo configurado un pool de 100 conexiones, podria teoricamente llegar a 400 conexiones en el Oracle!


---

A finales de Weblogic 12, nos añaden servicios HTTP REST para la gestión de todos los MBEANs (todos los recursos del dominio) desde cualquier cliente HTTP.

  curl -s -u "weblogic:$TTYD_CLAVE" \
    "http://maquina-0.maquinas:7001/management/weblogic/latest/domainRuntime/serverRuntimes/servidor1/JDBCServiceRuntime/JDBCDataSourceRuntimeMBeans/cursoDS?links=none&fields=name,state,currCapacity"

La remote console lo único que hace son esas mismas peticiones.. y las convierte en HTML para verlas por pantalla.


WL 14.1.1 > Aquí ya existía la consola remota (pero no venía de serie.. ahora tampoco viene.. me refiero en versiones más recientes)
WL 14.1.2 < EN ESTA VERSION ES CUANDO SE QUITA LA CONSOLA TRADICIONAL
    En WL14 todavía no se cambia de JEE8-> JEE9
    ese cambio es en WL15
        javax -> jakarta

---

Tenemos ya las 2 máquinas operativas (NODEMANAGER arrancado y funcionando)
Tenemos los 2 servidores gestionados arrancados y funcionando. (servidor1 y servidor2)
Tenemos la app visitas desplegada en ambos servidores.

Y al acceder vemos que van alternando entre los dos servidores gestionados, mostrando que el balanceo de carga está funcionando correctamente.

PERO HAY TRUCO... del almendruco!

Ese balanceo es gestionado por WEBLOGIC? NO
Necesitamos algo o alguien que haga balanceo delante!
En nuestro caso ese balanceo lo está haciendo KUBERNETES!

El balanceo lo hace bien... El problema es qué pasa si uno de los servidores cae.
Kubernetes SOLO SE ENTERA SI LE CONFIGURAMOS SONDAS (PRUEBAS)
 Kubernetes puedo pedirle que cada X tiempo vaya mirando un servicio a ver si está operativo:
    curl http://localhost:8081/visitas/health -> 200 GUAY
    Si no responde con 200, Kubernetes entiende que el servidor no está operativo y deja de enviarle tráfico == LO SACA DE BALANCEO!
    En cualquier caso, aunque la tuviera, el sistema al menos podría dar errores durante el periodo de X segundos que tenga configurada la sonda antes de marcar el servidor como no operativo... normalmento con retries.

    ESTO ES LO QUE SE CONFIGURA EN UN KUBERNETES
        Cada 10 segundos ejecuta la sonda de salud configurada para verificar si el servidor sigue operativo.
        Si 3 veces seguidas te dice NOK, Kubernetes marca el servidor como no operativo y deja de enviarle tráfico.

    En este escenario nuestro servidor podria seguir recibiendo peticiones durante al menos 30 segundos y el usuario no recibiría respuesta buena.. tendria un error.

    Cuando monto delante un balanceado GORDO!  OHL, NGINX... lo hacen diferente.

    OHL manda peticion al servidor1. Si le da una respuesta de error, la manda al servidor2 en automático..
    El usuario solo experimenta RETRASO! Pero no recibe error...
    Y a partir de ese momento deja de mandarle peticiones... y configura una sonda.. a ver cuando vuelve a contestar. Y hasta que no vuelva a contestar no le mete tráfico de nuevo.

    Weblogic, lo que SI HARA es MANTENER REPLICACION DE LA SESION!
    Es decir, aunque un servidor caiga, cuando es mandado por el balanceador al otro, allí podrá continuar con sus datos de sesión sin problema!



>    SELECT client_addr, count(*) FROM pg_stat_activity WHERE usename = 'curso' GROUP BY client_addr;

---
Para balanceo, hemos visto que podemos usar:
- Kubernetes (SERVICE)
- Balanceador externo indepndiente: OHL, Apache con plugin de weblogic, nginx...
- Hay una opción interna de WEBLOGIC (desaconsejada para entonos de producción). Se llama HttpClusterServlet.
- Es una app que viene dentro de Weblogic y permite gestionar el balanceo de carga de manera interna, aunque no es recomendable para entornos de producción.
  Podemos desplegarla

---

Hemos preparado un despliegue.
Nuestr despliegue tiene:
```xml
<!--weblogic.xml-->
  <session-descriptor>
    <!-- En un cluster replica la sesion en memoria a un secundario; en un servidor suelto se queda en memoria. -->
    <persistent-store-type>replicated_if_clustered</persistent-store-type>
  </session-descriptor>
```

Hemos puesto en primer despliegue "servidor1" y ha petado!
Dice que como tiene eso, que hay que desplegarlo en cluster.
Después lo hemos cambiado... y cuela.. se guarda la configuración.. pero al arrancar la app no arrancaba. ERROR: NO ESTA EL FICHERO DE LA APP
```log
Caused By: java.nio.file.NoSuchFileException: /u01/oracle/user_projects/domains/curso/servers/servidor1/stage/curso/curso-javax.war
```
Y el problema es que al fallar el primer despliegue NO LLEGO A COPIAR EL ARCHIVO A LOS SERVIDORES.
Aunque luego lo hayamos arreglado.. el archivo ya no se copió. Y NO HAY MANERA DE ARRANCARLO = COSAS RARAS DEL WEBLOGIC!

Lo hemos borraro y vuelto a desplegar desde cero, pidiendo que se despliegue en cluster.
Y ahora si sin problemas! ESTA RUNNING... O ESO CREEMOS!

---

# Sesiones

Weblogic cada vez que un ncliente (navegador) acceder POR PRIMERA VEZ a la aplicación, crea una sesión para ese cliente.
Esa sesión toma un ID. Y se manda al client como una cookie. Se manda como una cabecera http (heade): JSESSIONID
Dentro del ID van los Identificadores de los managed servers que tienen persistida la información de la sesión.
CASO que llegue una petición a un servidor que no sea uno de esos, weblogic redirige la petición al servidor correcto que tiene la sesión replicada.

ADICIONALMENTE plugins/módulos especializados para WEBLOGIC en algunos balanceadores (OHL) saben identificar eso y redirigir la petición al servidor correcto que tiene la sesión replicada.