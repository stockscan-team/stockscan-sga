# Pruebas de informes de inventario

## Objetivo

Preparar dos informes básicos mediante el asistente de Jaspersoft Studio:
uno con datos CSV y otro con una conexión JDBC a SQLite.

Ambos utilizarán los mismos datos ficticios para comparar los productos
y sus existencias por almacén.

Estas pruebas corresponden a Álvaro López de San Román.
El diseño de la plantilla definitiva corresponde a Elena.

## Organización

- `datos/`: CSV y datos necesarios para reproducir las pruebas.
- `plantillas/`: informes JRXML generados mediante el asistente.
- `../../docs/informes/capturas/`: capturas de las previsualizaciones.

## Datos de prueba

El archivo `datos/inventario_prueba.csv` utiliza codificación UTF-8.
La primera línea contiene los nombres de los campos y el separador es la coma.

| Campo | Significado | Tipo previsto en el informe CSV |
|---|---|---|
| codigo | Código que identifica el producto. | java.lang.String |
| producto | Nombre del producto. | java.lang.String |
| almacen | Almacén al que corresponden las existencias. | java.lang.String |
| existencias | Unidades disponibles del producto en ese almacén. | java.lang.Integer |

Los tipos se comprobarán al configurar los campos en Jaspersoft Studio.
El CSV contiene texto; el tipo numérico se establecerá en el informe.

## Casos incluidos

- Cuatro productos diferentes repartidos entre dos almacenes.
- Un producto presente en ambos almacenes: PR-001.
- Un producto sin existencias: PR-003.
- Cantidades enteras, sin separadores de miles ni decimales.

La repetición de PR-001 es intencionada: cada fila representa
un producto en un almacén distinto.

Todos los datos son ficticios.

## Resultados esperados

| Comprobación | Resultado |
|---|---:|
| Filas de inventario | 5 |
| Productos diferentes | 4 |
| Almacenes | 2 |
| Unidades en Principal | 155 |
| Unidades en Secundario | 58 |
| Total de unidades | 213 |

Estos valores servirán para contrastar las dos previsualizaciones.
Son resultados esperados, no evidencias de que los informes ya se hayan ejecutado.

## Relación con SQLite

La prueba JDBC utilizará una base independiente creada a partir de
`../../database/schema.sql`.

Las existencias se consultarán mediante la vista `stock_almacen`,
relacionada con las tablas `producto` y `almacen`.

Los datos se cargarán únicamente en la base de pruebas.

## Estado de las pruebas

- Datos CSV preparados.
- Adaptador CSV y primer informe: pendientes.
- Base de pruebas SQLite y conexión JDBC: pendientes.
- Segundo informe: pendiente.
- Comprobación de campos y previsualizaciones: pendiente.
- Capturas de resultados: pendientes.

## Archivos que se compartirán

Se guardarán el CSV, los scripts SQL, los informes JRXML y las capturas.

Los archivos compartidos no incluirán credenciales ni rutas absolutas
del equipo de ningún miembro del grupo.
