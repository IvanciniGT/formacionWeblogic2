# Extra: las colas JMS, a mano en la consola

El [laboratorio 6](../lab6-diagnostico.md#7-colas-jms) crea las colas con el
script `crear-jms.py`. Esto es lo mismo, objeto por objeto, en la Remote
Console: sirve para entender qué hace el script y dónde está cada cosa.

**No hagas las dos cosas.** Si ya has lanzado el script, los objetos existen:
usa esta guía para encontrarlos y mirarlos, no para crearlos otra vez.

> **Qué está comprobado y qué no.** Las rutas del árbol, las tablas y los
> formularios «Nuevo» de los pasos 1 a 3 están recorridos en la consola del
> curso (2.4.18) y las capturas son de ahí. Lo que se rellena **después** de
> crear cada objeto (destinos, almacén, y todo lo de dentro del módulo) sale
> del script y de cómo funciona la consola en el resto de pantallas del
> curso: los nombres exactos de los campos pueden variar.

Son seis objetos y el orden importa, porque cada uno apunta al anterior:

| # | Objeto | Nombre | Para qué |
|---|---|---|---|
| 1 | Almacén de archivos | `cursoAlmacen` | Dónde se guardan en disco los mensajes. |
| 2 | Servidor JMS | `cursoJMS` | Quien gestiona las colas. Usa el almacén. |
| 3 | Módulo JMS | `cursoModulo` | El «fichero de configuración» de colas y fábricas. |
| 4 | Subdespliegue | `cursoSub` | Dentro del módulo: dice en qué servidor JMS vive la cola. |
| 5 | Fábrica de conexiones | `cursoCF` → `jms/cursoCF` | Lo que la aplicación busca por JNDI para conectarse. |
| 6 | Cola distribuida uniforme | `cursoCola` → `jms/cursoCola` | El destino de los mensajes. |

Todo está en **Editar Árbol** → **Servicios**.

---

## 1. El almacén

**Editar Árbol** → Servicios → **Almacenes de archivos**.

![La tabla de almacenes, vacía](../img/extra-jms-01-almacenes.png)

**Nuevo**. El formulario sólo pide el nombre, como todos los «Nuevo» de esta
consola:

![Creación de nuevo almacén de archivos](../img/extra-jms-02-almacen-nuevo.png)

| Campo | Valor |
|---|---|
| Nombre | `cursoAlmacen` |

**Crear**. Se abre la ficha del almacén. Ahí, el **destino**: `cluster1`.
**Guardar**.

Con destino al clúster, cada servidor tiene **su propio fichero en su propia
máquina**. Es lo que luego ves en `servers/servidor1/data/store`.

## 2. El servidor JMS

Servicios → **Servidores JMS** → **Nuevo**.

![Creación de nuevo servidor JMS](../img/extra-jms-03-servidor-nuevo.png)

| Campo | Valor |
|---|---|
| Nombre | `cursoJMS` |

**Crear**, y en su ficha:

| Campo | Valor |
|---|---|
| Almacén Persistente | `cursoAlmacen` |
| Destino | `cluster1` |

**Guardar**. La tabla de servidores JMS enseña justo esas tres columnas:
Nombre, Almacén Persistente y Destino.

Con destino al clúster hay un servidor JMS **por miembro**: en el árbol de
supervisión aparecen como `cursoJMS@servidor1` y `cursoJMS@servidor2`.

## 3. El módulo

Servicios → **Módulos JMS** → **Nuevo**.

![Creación de nuevo recurso del sistema JMS](../img/extra-jms-04-modulo-nuevo.png)

| Campo | Valor |
|---|---|
| Nombre | `cursoModulo` |

**Crear**, y en su ficha, destino `cluster1`. **Guardar**.

El módulo es a JMS lo que el origen de datos es a JDBC: acaba en un fichero
propio dentro de `config/jms/`, y `config.xml` sólo lo referencia.

## 4. El subdespliegue

Dentro de `cursoModulo`, en el árbol: **subdespliegues** → **Nuevo**.

| Campo | Valor |
|---|---|
| Nombre | `cursoSub` |
| Destino | el servidor JMS `cursoJMS` |

Es la pieza que más cuesta ver. El módulo va al **clúster**; la cola necesita
ir a un **servidor JMS**. El subdespliegue es ese segundo destino, con nombre,
para que varias colas puedan compartirlo.

## 5. La fábrica de conexiones

Dentro de `cursoModulo` → **fábricas de conexiones** → **Nuevo**.

| Campo | Valor |
|---|---|
| Nombre | `cursoCF` |
| Nombre JNDI | `jms/cursoCF` |
| Destino por defecto | **Encendido** |

«Destino por defecto» quiere decir «donde vaya el módulo»: la fábrica no
necesita subdespliegue, porque no guarda mensajes.

## 6. La cola

Dentro de `cursoModulo` → **colas distribuidas uniformes** → **Nuevo**.

| Campo | Valor |
|---|---|
| Nombre | `cursoCola` |
| Nombre JNDI | `jms/cursoCola` |
| Subdespliegue | `cursoSub` |

«Distribuida uniforme»: un solo nombre JNDI y, por debajo, **una cola física
en cada servidor JMS** del clúster.

## 7. Activar

Nada de lo anterior existe todavía en los servidores. En el **carrito** →
**Confirmar Cambios**. No pide reinicio.

```bash
ls $D/config/jms
```

Y a partir de aquí sigue el laboratorio 6 donde envía los diez mensajes.

---

## Dónde se equivoca la gente

| Síntoma | Causa |
|---|---|
| `/curso/jms` sigue con `NameNotFoundException` | Falta un destino: el objeto existe pero no está desplegado en ningún servidor. O falta confirmar el carrito. |
| La cola existe pero no admite mensajes | La cola no tiene subdespliegue, o el subdespliegue no apunta al servidor JMS. |
| Sólo hay cola en un servidor | El servidor JMS o el almacén apuntan a `servidor1` en vez de a `cluster1`. |
| No deja elegir el almacén en el servidor JMS | El almacén y el servidor JMS tienen que ir al **mismo** destino. |

## La consola frente al script

| | Consola | `crear-jms.py` |
|---|---|---|
| Pantallas | Seis objetos, cada uno con su ficha y su destino | Ninguna |
| Tiempo | 10 minutos con cuidado | 30 segundos |
| Repetirlo igual en quince entornos | Difícil | Seguro |
| Sirve para | Entender y mirar | Hacer |

Es el mismo argumento que con WDT en el [laboratorio 9](../lab9-wdt.md): lo
que se hace una vez se puede hacer a mano; lo que se repite, no.
