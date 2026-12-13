# Informes de inventario: prueba JDBC con SQLite

## Objetivo

Comprobar productos y existencias mediante una conexión JDBC a SQLite
y contrastarlos con la fuente CSV. Se utilizan datos ficticios.

El informe inicial se creó mediante el asistente de Jaspersoft Studio.
La variante StockScan mejora la presentación del informe de prueba.
La plantilla definitiva corresponde a Elena.

## Archivos

- InventarioJDBC.jrxml: informe inicial del asistente.
- InventarioJDBC_StockScan.jrxml: variante de presentación.
- consulta_inventario.sql: consulta de productos y existencias.
- datos/datos_prueba.sql: datos ficticios.
- ../../../database/schema.sql: esquema de la base de datos.

## Resultados esperados

| Código | Producto | Almacén | Existencias |
|---|---|---|---:|
| PR-001 | Tornillos M6 | Principal | 120 |
| PR-002 | Guantes de trabajo | Principal | 35 |
| PR-003 | Cajas de embalaje | Principal | 0 |
| PR-001 | Tornillos M6 | Secundario | 40 |
| PR-004 | Cinta adhesiva | Secundario | 18 |

Total: 213 unidades y cinco posiciones de producto y almacén.
Se conserva la posición con existencias cero.

## Recreación de SQLite

Desde la raíz del repositorio, ejecutar los siguientes comandos
utilizando un archivo de base de datos que todavía no exista:

    sqlite3 -bail reports/pruebas/StockScanInformesJDBC/datos/inventario_reproduccion.db < database/schema.sql
    sqlite3 -bail reports/pruebas/StockScanInformesJDBC/datos/inventario_reproduccion.db < reports/pruebas/StockScanInformesJDBC/datos/datos_prueba.sql
    sqlite3 -header -column reports/pruebas/StockScanInformesJDBC/datos/inventario_reproduccion.db < reports/pruebas/StockScanInformesJDBC/consulta_inventario.sql

No repetir la carga sobre una base existente.

## Configuración en Jaspersoft Studio

1. Crear un adaptador Database JDBC Connection.
2. Configurar el controlador org.sqlite.JDBC.
3. Añadir sqlite-jdbc-3.46.1.0.jar y slf4j-api-1.7.36.jar
   en Driver Classpath.
4. Introducir jdbc:sqlite: seguido de la ubicación de la base
   de reproducción en el equipo.
5. Dejar vacíos el usuario y la contraseña.
6. Pulsar Test para comprobar la conexión.
7. Guardar el adaptador localmente, fuera del repositorio.
8. Abrir el JRXML y seleccionar este adaptador en Preview.
9. Ejecutar el informe y contrastar las cinco filas con el CSV.

Los controladores deben obtenerse de sus distribuciones oficiales.
Las rutas locales del adaptador no se incluyen en el repositorio.

## Campos JDBC

- codigo: java.lang.String.
- producto: java.lang.String.
- almacen: java.lang.String.
- existencias: java.lang.Integer.

## Validación realizada

La consulta SQLite devuelve las cinco filas esperadas y suma 213 unidades.
La comprobación de integridad devuelve ok y la comprobación de claves
foráneas no muestra incidencias.

La previsualización JDBC en Jaspersoft Studio muestra los cinco registros,
213 unidades y una posición sin existencias, en una página.

## Evidencias

### JDBC

![Previsualización JDBC](../evidencias/inventario-jdbc.png)

### CSV

![Previsualización CSV](../evidencias/inventario-csv.png)
