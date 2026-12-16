# -*- coding: utf-8 -*-
# Crea el dominio «curso» del laboratorio, con WLST sin conexión (offline).
#
#   Dominio  curso   (modo desarrollo)
#       AdminServer     maquina-0.maquinas:7001
#       cluster1
#           servidor1   maquina-0.maquinas:8001
#           servidor2   maquina-1.maquinas:8001
#       Máquinas        maquina-0 y maquina-1, con Node Manager en el 5556
#
# Uso, en maquina-0:
#   wlst.sh crear-dominio.py
#
# La clave del usuario weblogic NO va escrita aquí: se toma de la variable de
# entorno TTYD_CLAVE, que es la misma con la que has entrado al terminal.
import os

clave = os.environ['TTYD_CLAVE']
destino = '/u01/oracle/user_projects/domains/curso'

# Un dominio nuevo siempre sale de una plantilla. Esta es la básica: un
# AdminServer, un usuario administrador y nada más.
readTemplate('/u01/oracle/wlserver/common/templates/wls/wls.jar')

# El AdminServer ya viene en la plantilla: solo se ajusta.
cd('/Servers/AdminServer')
set('ListenAddress', 'maquina-0.maquinas')
set('ListenPort', 7001)

# El usuario administrador también viene: se le pone la clave.
# Dentro de la plantilla el dominio se llama base_domain; por eso las rutas
# lo nombran así aunque luego se escriba en otra carpeta.
cd('/Security/base_domain/User/weblogic')
cmo.setPassword(clave)

cd('/')
create('cluster1', 'Cluster')
cd('/Cluster/cluster1')
# Unicast: los miembros se hablan uno a uno. Multicast no funciona en casi
# ninguna red de hoy (ni en la nube, ni en contenedores).
set('ClusterMessagingMode', 'unicast')
# El TLS lo termina el proxy de delante. Con esto WebLogic se fía de la cabecera
# que le dice que la petición original era https, y monta bien las redirecciones.
set('WeblogicPluginEnabled', 'true')

for n in (0, 1):
    maq = 'maquina-%d' % n
    srv = 'servidor%d' % (n + 1)

    cd('/')
    create(maq, 'UnixMachine')
    cd('/UnixMachine/' + maq)
    create(maq, 'NodeManager')
    cd('NodeManager/' + maq)
    set('ListenAddress', maq + '.maquinas')
    set('ListenPort', 5556)
    # Plain = sin cifrar. Vale para un laboratorio; en producción, SSL.
    set('NMType', 'Plain')

    cd('/')
    create(srv, 'Server')
    cd('/Servers/' + srv)
    set('ListenAddress', maq + '.maquinas')
    set('ListenPort', 8001)

    cd('/')
    assign('Server', srv, 'Machine', maq)
    assign('Server', srv, 'Cluster', 'cluster1')

# El AdminServer también va detrás del proxy (la consola).
cd('/Servers/AdminServer')
set('WeblogicPluginEnabled', 'true')

# Con qué usuario y clave habla el AdminServer con los Node Manager.
cd('/SecurityConfiguration/base_domain')
set('NodeManagerUsername', 'weblogic')
set('NodeManagerPasswordEncrypted', clave)

setOption('ServerStartMode', 'dev')
writeDomain(destino)
closeTemplate()

print('')
print('Dominio creado en ' + destino)
exit()
