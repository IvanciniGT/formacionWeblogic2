# -*- coding: utf-8 -*-
# Crea el grupo y los usuarios que faltan para la zona protegida de «curso».
#
#   wlst.sh ~/lab/crear-usuarios.py
#
# Fíjate en que aquí NO hay edit() ni activate(), como sí había en
# crear-jms.py: los usuarios y los grupos no son configuración del dominio, no
# están en config.xml. Son DATOS del proveedor de autenticación, que los guarda
# en su LDAP embebido, y se escriben en el momento.
import os

# La clave del administrador no va escrita en el script.
connect('weblogic', os.environ['TTYD_CLAVE'], 't3://maquina-0.maquinas:7001')

# El proveedor que guarda los usuarios: el mismo «DefaultAuthenticator» que
# has abierto en el árbol de datos de seguridad de la consola.
proveedor = cmo.getSecurityConfiguration().getDefaultRealm().lookupAuthenticationProvider('DefaultAuthenticator')

# Clave de laboratorio, igual para todos. La política por defecto exige ocho
# caracteres y que al menos uno no sea una letra.
clave = 'Curso2026!'

# Si el script se lanza dos veces no debe fallar: sólo crea lo que no existe.
if not proveedor.groupExists('CursoConsulta'):
    proveedor.createGroup('CursoConsulta', 'Solo lectura en la aplicacion del curso')

for usuario, descripcion in [('luis', 'Consulta la aplicacion'),
                             ('eva', 'No pertenece a ningun grupo del curso')]:
    if not proveedor.userExists(usuario):
        proveedor.createUser(usuario, clave, descripcion)

# eva se queda sin grupo a propósito: existe, pero no tiene permiso.
proveedor.addMemberToGroup('CursoConsulta', 'luis')

for grupo, usuario in [('CursoAdmins', 'ana'), ('CursoConsulta', 'luis'), ('CursoConsulta', 'eva')]:
    print '%-14s %-5s %s' % (grupo, usuario, proveedor.isMember(grupo, usuario, True))

disconnect()
