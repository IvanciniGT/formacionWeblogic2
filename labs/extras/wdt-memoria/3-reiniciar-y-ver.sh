#!/bin/bash
# Los argumentos de arranque solo se leen al arrancar: hay que reiniciar servidor1 para verlos.
B=http://maquina-0.maquinas:7001/management/weblogic/latest/domainRuntime/serverLifeCycleRuntimes/servidor1
curl -s -o /dev/null -u weblogic:$TTYD_CLAVE -H X-Requested-By:demo -X POST -d '{}' -H Content-Type:application/json $B/forceShutdown
curl -s -o /dev/null -u weblogic:$TTYD_CLAVE -H X-Requested-By:demo -X POST -d '{}' -H Content-Type:application/json $B/start
echo "Estado: $(curl -s -u weblogic:$TTYD_CLAVE "$B?fields=state&links=none" | tr -d ' \n')"
./4-ver-memoria.sh
