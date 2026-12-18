# Coevaluación · Sprint 04 — DII
* **Fecha de cierre:** 18/12/2026
* **Scrum Master del ciclo:** Ángel Luis Sánchez
 
##  Matriz de evaluación del equipo (1 a 10)

> *Criterios evaluados: Cumplimiento de tareas, calidad del código/documentación, comunicación en Daily y apoyo al equipo.*

| Miembro evaluado | Evalúa: Carmen Monge | Evalúa: Álvaro López | Evalúa: Elena Saez | Evalúa: Angel Luis | Media Final |
| :--- | :---: | :---: | :---: | :---: | :---: |
| **Carmen Monge** | 9.5 | 9 | 9.3 | 9.5 | **9,3** |
| **Álvaro López** | 9.5 | 9 | 9.5 | 9.5 | **9,4** |
| **Elena Sáez** | 4 | 5 | 9 | 4.5 | **5,6** |
| **Ángel Luis Sánchez** | 9 | 9 | 9 | 9 | **9** |

## Valoración individual y aportaciones clave
* **Álvaro López:** Me he encargado de configurar Maven y revisar las dependencias necesarias para los informes. He preparado informes de prueba con CSV y JDBC, y he implementado el servicio de generación en segundo plano para mantener la interfaz operativa. También he desarrollado los filtros en memoria, los cálculos de productos y unidades, la agrupación de existencias por almacén para los gráficos y la exportación a PDF, con un ejemplo de visualización mediante JasperViewer. He acompañado estas aportaciones con pruebas automatizadas, ejemplos ejecutables y documentación con evidencias. Además, he definido los campos y parámetros para facilitar a mis compañeros la integración de la lógica con la interfaz y las plantillas.
* **Carmen Monge:** Me he encargado de cerrar la migración a Maven y de validar los informes. Adapté la ejecución de JUnit 5 y el workflow de GitHub Actions, configuré la generación del JAR, el ZIP de distribución y el JavaDoc, y eliminé las clases duplicadas del componente reutilizable. Después comprobé que las diez pantallas, los componentes y JRViewer seguían funcionando igual que con Ant. En los informes, validé los filtros y corregí dos incidencias: el bloqueo al desmarcar todos los estados y la falta de un aviso claro cuando no hay resultados. También verifiqué los datos, la legibilidad y los colores del gráfico de stock, y la exportación a PDF: filtros, totales, tipografías, caracteres especiales, gestión de errores y funcionamiento fuera de NetBeans. He acompañado este trabajo con 33 pruebas unitarias y una de integración, ventanas de prueba y documentación con evidencias. Me queda pendiente repetir las comprobaciones manuales de filtros y exportación cuando estén integrados en la pantalla definitiva.
* **Ángel Luis Sánchez:** Además de coordinar el sprint como Scrum Master, me he encargado de que los informes llegaran a la aplicación y funcionaran también desde el JAR, fuera de NetBeans. Empecé analizando la configuración de Ant y reorganizando el proyecto a la estructura de Maven sin perder archivos ni historial. Después incorporé JasperReports, creé `VisorInformePanel` con `JRViewer` y la carga de plantillas desde el classpath, y diseñé los controles y parámetros de filtrado que luego implementó Álvaro. Conecté esos filtros con el servicio de informes, integré el informe de stock y reposición con el gráfico de Elena en JasperViewer sin bloquear la interfaz y, por último, hice que las plantillas se compilen a `.jasper` al empaquetar y se carguen desde el JAR, comprobándolo desde la distribución y con pruebas de integración. Me queda pendiente, para el próximo Sprint 5, montar el panel de filtros y el botón del informe en una pantalla definitiva y conectarlos con datos reales.
* **Elena Sáez:** En este sprint me he encargado del informe de stock y reposición con JasperReports. Diseñé la plantilla JRXML con Jaspersoft Studio (tabla, estados en color, parámetros y mensaje sin datos), le añadí los totales y recuentos en cada banda y un gráfico circular con el reparto de productos por estado. También desarrollé los controles de exportación a PDF, Excel y CSV con su controlador, y los comprobé con 22 pruebas automáticas.
 
## Retrospectiva
* **Qué funcionó bien:** [...]
* **Qué mejoraremos en el próximo Sprint:** [...]
