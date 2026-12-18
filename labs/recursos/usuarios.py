# -*- coding: utf-8 -*-
# Copia y restaura los usuarios y grupos del dominio.
#
#   PASO=exportar wlst.sh ~/lab/usuarios.py    los guarda en ~/copias/usuarios.ldift
#   PASO=importar wlst.sh ~/lab/usuarios.py    los vuelve a cargar desde ese fichero
#   PASO=ver      wlst.sh ~/lab/usuarios.py    sólo dice si «eva» existe
#
# Es lo mismo que hacen los botones Exportar e Importar de la página de
# DefaultAuthenticator en la consola. Hace falta porque los usuarios NO están
# en config.xml: una copia de config/ no se los lleva.
import os
from java.util import Properties

connect('weblogic', os.environ['TTYD_CLAVE'], 't3://maquina-0.maquinas:7001')
proveedor = cmo.getSecurityConfiguration().getDefaultRealm().lookupAuthenticationProvider('DefaultAuthenticator')

paso = os.environ.get('PASO', 'ver')
fichero = os.environ['HOME'] + '/copias/usuarios.ldift'

# «DefaultAtn» es el formato propio de este proveedor: usuarios, grupos y
# pertenencias, con las contraseñas en forma de resumen, no en claro.
if paso == 'exportar':
    proveedor.exportData('DefaultAtn', fichero, Properties())
elif paso == 'importar':
    proveedor.importData('DefaultAtn', fichero, Properties())

print 'PASO', paso, '-> existe eva:', proveedor.userExists('eva')
disconnect()
