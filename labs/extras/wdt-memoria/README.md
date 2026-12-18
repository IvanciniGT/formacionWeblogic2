# Extra: cambiar la memoria de un servidor con WDT

Demostración hecha en clase el día 5. Complementa al [lab 9](../../lab9-wdt.md), que hace lo mismo con el pool de conexiones.

Necesita WDT instalado en `~/weblogic-deploy` (paso 1 del lab 9). Copia esta carpeta a `~/demo-wdt` en `maquina-0` y, desde ahí:

```bash
./1-descubrir.sh          # saca el dominio a curso.yaml (unos 50 s)
cat memoria.yaml          # el cambio: -Xmx640m en los argumentos de arranque de servidor1
./4-ver-memoria.sh        # antes: 512 MB
./2-aplicar.sh            # aplica memoria.yaml en caliente (unos 30 s)
./3-reiniciar-y-ver.sh    # reinicia servidor1 y enseña el heap: 640 MB
```

Para deshacerlo:

```bash
./2-aplicar.sh restaurar.yaml && ./3-reiniciar-y-ver.sh    # vuelve a 512 MB
```

## Qué hay que entender

- **Son argumentos de arranque** (`ServerStart → Arguments`). Los usa el Node Manager al lanzar el servidor, así que el cambio se activa sin reiniciar pero no se nota hasta que `servidor1` vuelve a arrancar.
- **La memoria del dominio viene de `bin/setUserOverrides.sh`** (`-Xmx512m`) y va primero en la línea de órdenes. Los argumentos del servidor van después, y con dos `-Xmx` la JVM se queda con el último.
- **WDT fusiona los argumentos, no los pisa.** `memoria.yaml` solo lleva `-Xmx640m` y los argumentos que el servidor ya tuviera se conservan. El reverso: desde un modelo no se puede quitar un argumento, solo sustituir su valor. Por eso `restaurar.yaml` pone `-Xmx512m` en lugar de borrarlo.
