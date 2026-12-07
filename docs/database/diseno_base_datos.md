# Diseño de la base de datos de StockScan SGA

**Autor:** Álvaro López de San Román  
**Responsabilidad:** desarrollador backend del equipo  
**Motor elegido:** SQLite  
**Ubicación de la documentación:** `docs/`  
**Ubicación del script de creación:** `database/schema.sql`

## 1. Objetivo del diseño

Como desarrollador backend del equipo, me encargo de definir cómo se organiza y guarda la información de StockScan SGA y qué reglas necesitamos para mantenerla coherente.

El diseño parte de las funciones de la aplicación: consultar productos, registrar entradas y salidas, trasladar mercancía, organizar tareas y turnos, registrar fichajes y utilizar el chat.

La base de datos debe permitir conocer qué productos tenemos, dónde se encuentran, cuántas unidades quedan y quién ha registrado cada movimiento.

Este documento explica el diseño elegido y sus motivos. La conexión con las aplicaciones y las pruebas de funcionamiento se documentarán durante la implementación.

## 2. Elección de SQLite

Hemos elegido SQLite para esta primera versión porque permite guardar la base de datos en un archivo sin instalar un servidor de bases de datos independiente. Esto facilita preparar el proyecto y realizar comprobaciones locales [1].

SQLite permite trabajar con tablas relacionadas y establecer restricciones para evitar datos incorrectos.

Esta elección no implica que la aplicación móvil y la de escritorio compartan automáticamente la información. Cada instalación puede tener su propio archivo. Para utilizar datos comunes entre dispositivos necesitaríamos incorporar un servicio de comunicación, que queda fuera de esta tarea.

## 3. Organización general

El diseño contempla una empresa con uno o varios almacenes. La información se organiza en tres grupos:

| Grupo | Información que contiene |
|---|---|
| Inventario | Almacenes, ubicaciones, categorías, productos, límites de stock y movimientos. |
| Organización del trabajo | Usuarios, turnos, tareas y fichajes. |
| Comunicación | Mensajes del chat general. |

Esta separación permite que cada tabla tenga una finalidad concreta y que las distintas pantallas utilicen la misma información.

## 4. Almacenes y ubicaciones

Hemos separado los almacenes de sus ubicaciones porque representan conceptos diferentes.

Un **almacén** identifica una instalación de la empresa. Una **ubicación** representa una posición concreta dentro de esa instalación, como un pasillo o una estantería.

Cada ubicación pertenece a un único almacén, mientras que un almacén puede tener varias ubicaciones.

Por ejemplo:

| Almacén | Código de ubicación | Descripción |
|---|---|---|
| Principal | EST-01 | Estantería de ferretería. |
| Principal | EST-02 | Estantería de embalaje. |
| Secundario | EST-01 | Estantería de recepción. |

El código de una ubicación debe ser único dentro de su almacén. Puede repetirse en otro almacén porque se trata de una posición diferente.

Esta organización permite incorporar nuevos almacenes sin modificar la estructura general de la base de datos.

## 5. Catálogo de productos y categorías

El catálogo de productos es común para toda la empresa. Cada producto se registra una sola vez, aunque sus unidades estén repartidas entre varias ubicaciones o almacenes.

La tabla `producto` recoge su identificación: código interno, nombre, categoría y código de barras cuando exista.

La tabla `categoria` permite agrupar productos, por ejemplo, en ferretería, electrónica o embalaje. Se mantiene separada para no repetir la información de una categoría en cada artículo.

El código de barras se guarda como texto para conservar sus ceros iniciales. El escáner utilizará ese código para localizar el producto.

No se necesita una tabla específica para el escáner ni para las etiquetas, porque ambas funciones utilizan los datos del producto.

## 6. Configuración de cada producto por almacén

Un mismo producto puede necesitar cantidades diferentes en cada almacén. Por eso hemos incorporado la tabla `producto_almacen`.

Esta tabla relaciona un producto con un almacén y establece sus límites de stock.

| Dato | Finalidad |
|---|---|
| Producto | Identificar el artículo configurado. |
| Almacén | Indicar dónde se aplica la configuración. |
| Stock mínimo | Establecer cuándo deben mostrarse avisos por pocas unidades. |
| Stock máximo | Limitar la cantidad total del artículo en ese almacén. |

Por ejemplo, un producto puede tener un mínimo de 20 unidades en el almacén principal y un mínimo de 5 en el secundario.

El máximo se aplica al total del producto en el almacén. No representa la capacidad física de una estantería.

## 7. Control de existencias mediante movimientos

Hemos decidido obtener las existencias a partir de los movimientos registrados. De esta manera, cada cambio de cantidad queda asociado a una operación y a un usuario responsable.

Se contemplan tres tipos:

| Tipo | Significado | Efecto |
|---|---|---|
| Entrada | Llegada de mercancía a una ubicación. | Suma unidades al destino. |
| Salida | Retirada de mercancía de una ubicación. | Resta unidades del origen. |
| Traspaso | Traslado entre dos ubicaciones diferentes. | Resta unidades del origen y las suma al destino. |

Una entrada necesita una ubicación de destino. Una salida necesita una ubicación de origen. Un traspaso necesita ambas.

### Ejemplo de funcionamiento

1. Entran 100 unidades en la ubicación A.
2. Se trasladan 30 unidades de A a B.
3. Salen 10 unidades de B.

El resultado es:

| Ubicación | Unidades finales |
|---|---:|
| A | 70 |
| B | 20 |
| Total | 90 |

El traspaso cambia el lugar donde están las unidades, pero no modifica el total de la empresa. La salida sí reduce ese total.

No guardamos un segundo saldo independiente que haya que actualizar manualmente. Las existencias se calculan utilizando las operaciones del historial.

## 8. Consultas de stock y alertas

Para facilitar las consultas se definen tres vistas. Una vista es una consulta guardada que permite presentar información calculada.

| Vista | Finalidad |
|---|---|
| `existencias` | Obtener las unidades de cada producto por ubicación. |
| `stock_almacen` | Obtener el total de cada producto por almacén. |
| `alertas_stock` | Mostrar los productos agotados o por debajo de su mínimo. |

Las alertas se obtienen comparando el stock con los límites configurados. No se guarda una copia independiente de la cantidad dentro de una tabla de alertas.

Un producto configurado en un almacén que todavía no haya recibido unidades tendrá un saldo de cero y podrá aparecer como agotado.

## 9. Usuarios y responsabilidad de las operaciones

La tabla `usuario` identifica a las personas que utilizan la aplicación. Incluye su nombre, correo, rol, estado de la cuenta y el campo destinado al hash de la contraseña.

Los roles previstos son:

- Operario.
- Supervisor.
- Administrador.

Cada movimiento queda relacionado con el usuario responsable. Esto permite consultar quién registró una entrada, una salida o un traspaso.

Guardar el rol no aplica automáticamente los permisos. La aplicación deberá comprobar que la persona tiene una sesión válida y está autorizada para realizar la operación.

Las contraseñas no deben almacenarse como texto legible. La generación y comprobación de su hash corresponde a la lógica de acceso de la aplicación.

## 10. Turnos, tareas y fichajes

Estas tablas permiten organizar el trabajo sin mezclar información que tiene significados diferentes.

### Turnos

La tabla `turno` guarda el horario previsto de una persona y el almacén en el que debe trabajar.

### Tareas

La tabla `tarea` guarda un trabajo asignado a una persona, su almacén, la fecha prevista y su estado.

Cada tarea tiene un único responsable. Puede indicar también un producto o una ubicación, aunque estos datos son opcionales.

Por ejemplo, una tarea de reposición puede estar relacionada con un producto concreto. Una tarea general de revisión del almacén puede no necesitarlo.

### Fichajes

La tabla `fichaje` registra las horas reales de entrada y salida.

Los fichajes se separan de los turnos porque el horario previsto puede ser diferente del realizado. Además, una persona solo puede tener un fichaje abierto a la vez.

## 11. Chat general

La tabla `mensaje` guarda el contenido del mensaje, su fecha y el usuario que lo ha escrito.

En esta primera versión se contempla un chat general. No se incluyen conversaciones privadas ni archivos adjuntos.

Esta decisión mantiene el diseño ajustado a las funciones previstas y evita añadir tablas que todavía no necesitamos.

## 12. Reglas para mantener la coherencia

Las tablas se relacionan mediante identificadores. Las claves foráneas comprueban que los registros relacionados existan; por ejemplo, que un movimiento no haga referencia a un producto inexistente [2].

Además, se han definido las siguientes reglas:

- Las cantidades de los movimientos deben ser positivas.
- No se puede retirar más mercancía de la disponible.
- El origen y el destino de un traspaso deben ser diferentes.
- Una entrada no puede superar el máximo configurado para el producto en el almacén.
- Una tarea no puede indicar una ubicación de otro almacén.
- Un usuario no puede tener dos fichajes abiertos simultáneamente.
- No se pueden eliminar registros que todavía estén referenciados por otros datos.

Algunas reglas se declaran directamente en las tablas. Otras, como comprobar el saldo antes de una salida, se realizan mediante triggers: comprobaciones que SQLite ejecuta cuando se intenta realizar una operación [3].

Estas reglas complementan las validaciones de la aplicación.

## 13. Conservación del historial

Los movimientos registrados no se modifican ni se borran directamente. Si es necesario corregir el inventario, debe registrarse una nueva operación justificada y autorizada.

También se permite desactivar productos, almacenes, ubicaciones y usuarios para conservar su relación con las operaciones anteriores.

El comportamiento previsto es:

| Elemento desactivado | Consecuencia |
|---|---|
| Usuario | No puede registrar nuevos movimientos. |
| Producto | Solo permite salidas para retirar sus existencias. |
| Ubicación o almacén de destino | No puede recibir unidades. |
| Ubicación o almacén de origen | Puede vaciarse mediante salidas o traspasos válidos. |

Desactivar un elemento permite dejar de utilizarlo sin perder su historial.

## 14. Relación con las pantallas de StockScan

Las tablas responden a la información que necesitamos guardar. No hemos creado una tabla por cada pantalla.

| Pantalla o función | Información que utiliza |
|---|---|
| Stock | Productos, categorías y existencias. |
| Mapa del almacén | Almacenes, ubicaciones y existencias. |
| Trazabilidad | Movimientos y usuarios responsables. |
| Alertas | Stock calculado y límites por almacén. |
| Agenda | Turnos y tareas. |
| Equipo | Usuarios y fichajes. |
| Chat | Mensajes y autores. |
| Etiquetas y escáner | Nombre y códigos de los productos. |

Así, varias pantallas pueden consultar los mismos datos sin mantener copias diferentes de un producto o de sus cantidades.

## 15. Alcance y ampliaciones futuras

La primera versión contempla una empresa, varios almacenes, cantidades enteras, tareas con un responsable y un chat general.

No incluye:

- Proveedores.
- Pedidos con varias líneas.
- Lotes y fechas de caducidad.
- Reservas de mercancía.
- Mercancía en tránsito entre almacenes.
- Conversaciones privadas o archivos adjuntos.

Podemos incorporar nuevos almacenes, ubicaciones y productos mediante nuevos registros. Para añadir funciones como lotes o pedidos será necesario ampliar el modelo y revisar sus relaciones.

## 16. Documentación y código del diseño

La documentación se organiza en `docs/`, donde se encuentran la explicación del diseño, los diagramas y el diccionario de datos.

Los scripts SQL se organizan en `database/`. El archivo `database/schema.sql` contiene la definición de las tablas, las relaciones y las reglas de la base de datos.

El diseño se representa en tres niveles:

| Modelo | Qué explica |
|---|---|
| Conceptual | Qué entidades necesitamos y cómo se relacionan. |
| Lógico | Qué tablas, campos y claves forman la base de datos. |
| Físico | Cómo se crean esas tablas y reglas en SQLite mediante SQL. |

Los tres deben describir la misma estructura. Cuando cambie una decisión, se revisarán también el script, los diagramas y el diccionario.

La ejecución de las pruebas y la integración con las aplicaciones deben quedar documentadas antes de considerar terminada la implementación.

## 17. Fuentes de apoyo

[1] SQLite, «Appropriate Uses For SQLite». Explica los usos de SQLite y las diferencias respecto a una base de datos con servidor.  
https://www.sqlite.org/whentouse.html

[2] SQLite, «SQLite Foreign Key Support». Explica las relaciones entre tablas y las reglas de integridad referencial.  
https://www.sqlite.org/foreignkeys.html

[3] SQLite, «CREATE TRIGGER». Describe las comprobaciones asociadas a operaciones sobre la base de datos.  
https://www.sqlite.org/lang_createtrigger.html

Las fuentes respaldan los mecanismos utilizados. La organización de los almacenes, las funciones incluidas y las reglas de inventario son decisiones del proyecto StockScan.
