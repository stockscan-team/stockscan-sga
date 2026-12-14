# Verificación de Maven sin bibliotecas manuales

Fecha: 14/12/2026.

Se ha retirado la carpeta StockScanE/lib del proyecto, conservando
un respaldo fuera del repositorio.

## Compilación y pruebas

Se ha ejecutado desde el POM raíz:

mvn clean verify

Resultado:
- stockscan-componente: SUCCESS.
- StockScan SGA: SUCCESS.
- stockscan-conjunto: SUCCESS.
- 17 pruebas, 0 fallos, 0 errores y 0 omitidas.

## Comprobación visual

Se ha ejecutado PruebaFeedbackVisual con las clases compiladas
y las dependencias resueltas mediante Maven.

| Prueba | Resultado observado |
|---|---|
| Pulsar y soltar dentro | El contador aumenta una vez. |
| Pulsar dentro y soltar fuera | El contador no aumenta. |
| Activar estando deshabilitado | El contador no aumenta. |
| Habilitar y volver a activar | Recupera el funcionamiento. |
| Enfocar con Tab y activar con Espacio | El contador aumenta una vez. |

Resultados comprobados manualmente por Álvaro.

## Construcción del proyecto

La construcción vigente utiliza Maven desde el POM raíz.
Las bibliotecas de JasperReports y JUnit se resuelven mediante Maven.
El componente propio se construye en el módulo stockscan-componente.

La configuración antigua de Ant conserva referencias a los JAR retirados
y ya no debe utilizarse. Su retirada o adaptación queda pendiente
en la tarea de limpieza de la migración.

Esta comprobación no acredita la ejecución de todas las funcionalidades
de la aplicación ni la portabilidad a otro equipo.
