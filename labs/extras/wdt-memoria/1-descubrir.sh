#!/bin/bash
# Saca el dominio entero a un YAML. -skip_archive: no empaqueta los .war, solo queremos el modelo.
export JAVA_HOME=/u01/jdk
~/weblogic-deploy/bin/discoverDomain.sh \
  -oracle_home /u01/oracle \
  -domain_home /u01/oracle/user_projects/domains/curso \
  -model_file ~/demo-wdt/curso.yaml \
  -skip_archive
