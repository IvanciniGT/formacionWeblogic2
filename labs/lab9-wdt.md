# Laboratorio 9 — El dominio como fichero: WebLogic Deploy Tooling

Objetivo: sacar la configuración de tu dominio a un fichero YAML y aplicar un
cambio desde otro, sin consola, sin REST y sin WLST. Diez minutos.

**WebLogic Deploy Tooling** (WDT) es una herramienta de Oracle, gratuita y
aparte del producto. Describe el dominio en un **modelo** de texto, que se
guarda en Git y se aplica igual en desarrollo que en producción. Es lo que usa
por debajo el operador de WebLogic para Kubernetes.

Necesitas el origen de datos `cursoDS` (laboratorio 2).

---

## 1. Instalar

Es un zip de 4 MB que se descomprime; no instala nada en WebLogic.

```bash
# en maquina-0
cd ~
curl -sL -o weblogic-deploy.zip https://github.com/oracle/weblogic-deploy-tooling/releases/download/release-4.4.9/weblogic-deploy.zip
unzip -q -o weblogic-deploy.zip
export JAVA_HOME=/u01/jdk
ls weblogic-deploy/bin
```

Cada herramienta hace una cosa: `discoverDomain` (dominio → modelo),
`createDomain` (modelo → dominio nuevo), `updateDomain` (modelo → dominio que
ya existe), `validateModel`, `compareModel`.

---

## 2. Del dominio al modelo

```bash
mkdir -p ~/wdt
~/weblogic-deploy/bin/discoverDomain.sh -oracle_home /u01/oracle -domain_home $D -model_file ~/wdt/curso.yaml -skip_archive 2>&1 | tail -4
```

Tarda cerca de un minuto y lee los ficheros del dominio; no se conecta al
servidor. Debe acabar con `SEVERE : 0` y `completed successfully`.

```bash
wc -l ~/wdt/curso.yaml
grep -n -E "^[a-zA-Z]|^    [A-Za-z]" ~/wdt/curso.yaml
```

Todo tu dominio en unas 150 líneas, en cuatro secciones:

| Sección | Qué lleva |
|---|---|
| `domainInfo` | El usuario administrador. |
| `topology` | Servidores, clúster, máquinas, Node Manager. |
| `resources` | Orígenes de datos, JMS, gestores de trabajo. |
| `appDeployments` | Aplicaciones y dónde están desplegadas. |

Mira el origen de datos y compáralo con `config/jdbc/cursoDS-*.xml`:

```bash
grep -n -A14 "JDBCSystemResource" ~/wdt/curso.yaml
```

Fíjate en dos cosas:

- **Sólo aparece lo que cambiaste.** Lo que tiene el valor por defecto no
  sale; por eso cabe en 150 líneas.
- **Las contraseñas salen como `--FIX ME--`.** WDT no las saca del dominio:
  hay que dárselas aparte al aplicar el modelo. Así el fichero puede ir a Git.

---

## 3. Del modelo al dominio: subir el pool

El pool de `cursoDS` tiene un máximo de 5 conexiones. Súbelo a 15 con un
modelo que diga **sólo eso**:

```bash
cat > ~/wdt/pool.yaml <<'YAML'
resources:
    JDBCSystemResource:
        cursoDS:
            JdbcResource:
                JDBCConnectionPoolParams:
                    MaxCapacity: 15
YAML
grep -n "max-capacity" $D/config/jdbc/*.xml
~/weblogic-deploy/bin/updateDomain.sh -oracle_home /u01/oracle -model_file ~/wdt/pool.yaml -admin_url t3://maquina-0.maquinas:7001 -admin_user weblogic -admin_pass_env TTYD_CLAVE 2>&1 | grep -E "Updating|SEVERE|completed"
grep -n "max-capacity" $D/config/jdbc/*.xml
```

Tarda unos 40 segundos. Verás `Updating JDBCSystemResource cursoDS`, y el
fichero del dominio pasa de 5 a 15. El cambio es dinámico: no pide reinicio.

`-admin_pass_env` le dice en qué variable de entorno está la contraseña, para
no escribirla en la orden.

> **Idea clave.** `updateDomain` **suma**: aplica lo que dice el modelo y no
> toca lo demás. Un modelo de seis líneas no borra el resto del dominio. Por
> eso se puede tener un modelo base y, encima, uno pequeño por entorno.

---

## Preguntas

1. ¿Por qué el modelo descubierto no trae la contraseña de la base de datos?
2. Has hecho el mismo tipo de cambio con la consola, con REST, con WLST y
   ahora con WDT. ¿Cuál de las cuatro formas deja escrito **qué** se cambió
   de manera que otra persona pueda revisarlo antes de aplicarlo?
3. Si mañana alguien sube el pool a 30 desde la consola, ¿qué dice tu
   `pool.yaml`? ¿Cuál de los dos manda?
