#!/bin/bash
# Aplica un modelo al dominio en caliente, a traves del AdminServer.
# uso: ./2-aplicar.sh [modelo]   (por defecto memoria.yaml; restaurar.yaml lo deshace)
export JAVA_HOME=/u01/jdk
~/weblogic-deploy/bin/updateDomain.sh \
  -oracle_home /u01/oracle \
  -domain_home /u01/oracle/user_projects/domains/curso \
  -model_file ~/demo-wdt/${1:-memoria.yaml} \
  -admin_url t3://maquina-0.maquinas:7001 \
  -admin_user weblogic \
  -admin_pass_env TTYD_CLAVE
