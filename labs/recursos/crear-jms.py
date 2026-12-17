# -*- coding: utf-8 -*-
# Crea, con el dominio en marcha, lo que la aplicación «curso» necesita para
# su página de mensajería: una cola repartida entre los servidores del clúster.
#
#   wlst.sh ~/lab/crear-jms.py
#
# Es WLST «online»: se conecta al AdminServer y hace lo mismo que harías en la
# consola, con su bloqueo y su activación. Compáralo con crear-dominio.py, que
# era «offline» y escribía los ficheros directamente.
import os

# La misma clave que en el resto del curso: no va escrita en el script.
clave = os.environ['TTYD_CLAVE']
connect('weblogic', clave, 't3://maquina-0.maquinas:7001')

edit()
startEdit()            # el «bloquear y editar» de la consola antigua

cluster = getMBean('/Clusters/cluster1')

# 1. Dónde se guardan los mensajes persistentes. Con destino al clúster, cada
#    servidor tiene su propio fichero en su propia máquina.
almacen = cmo.createFileStore('cursoAlmacen')
almacen.addTarget(cluster)

# 2. El servidor JMS: quien gestiona las colas. Uno por miembro del clúster.
servidorJMS = cmo.createJMSServer('cursoJMS')
servidorJMS.setPersistentStore(almacen)
servidorJMS.addTarget(cluster)

# 3. El módulo: el «fichero de configuración» de colas y fábricas.
modulo = cmo.createJMSSystemResource('cursoModulo')
modulo.addTarget(cluster)
sub = modulo.createSubDeployment('cursoSub')
sub.addTarget(servidorJMS)
recurso = modulo.getJMSResource()

# 4. La fábrica de conexiones: lo que la aplicación busca por JNDI para hablar
#    con JMS, igual que busca el origen de datos para hablar con la base.
fabrica = recurso.createConnectionFactory('cursoCF')
fabrica.setJNDIName('jms/cursoCF')
fabrica.setDefaultTargetingEnabled(true)

# 5. La cola. «Distribuida uniforme»: un solo nombre JNDI y, por debajo, una
#    cola física en cada servidor JMS del clúster.
cola = recurso.createUniformDistributedQueue('cursoCola')
cola.setJNDIName('jms/cursoCola')
cola.setSubDeploymentName('cursoSub')

save()
activate(block='true')  # el «activar cambios»
print 'Creados: cursoAlmacen, cursoJMS, cursoModulo, jms/cursoCF y jms/cursoCola'
exit()
