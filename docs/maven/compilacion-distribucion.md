# Compilación y distribución de StockScan con Maven

## Requisitos

- JDK 21.
- Maven 3.9 o el que incluye NetBeans.
- Conexión a Internet la primera vez, para descargar las dependencias.

## Compilar

Desde la raíz del repositorio:

```bash
mvn clean install
```

En NetBeans: clic derecho en `stockscan-conjunto`, **Run Maven > Goals**, y escribir `clean install`.

Se usa `install` para que el componente quede en el repositorio Maven local. Así también se puede abrir y ejecutar solo `StockScanE`.

## Archivos generados

| Archivo | Contenido |
|---|---|
| `StockScanE/target/StockScanE.jar` | Aplicación. Necesita la carpeta `lib` a su lado |
| `StockScanE/target/StockScanE-distribucion.zip` | Aplicación y carpeta `lib`, listo para repartir |
| `StockScanE/target/StockScanE-javadoc.jar` | JavaDoc de la aplicación |
| `stockscan-componente/target/stockscan-componente-1.0.0.jar` | Componente reutilizable |
| `stockscan-componente/target/stockscan-componente-1.0.0-javadoc.jar` | JavaDoc del componente |

La carpeta `target` no se sube a Git.

## Instalar en otro equipo

1. Instalar Java 21.
2. Copiar y descomprimir `StockScanE-distribucion.zip`.
3. Abrir una terminal en la carpeta `StockScan-SGA` y ejecutar:

```bash
java -jar StockScanE.jar
```

No hay que separar `StockScanE.jar` de la carpeta `lib`.
