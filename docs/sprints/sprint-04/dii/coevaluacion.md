# Coevaluación · Sprint 04 — DII
* **Fecha de cierre:** 18/12/2026
* **Scrum Master del ciclo:** Ángel Luis Sánchez
 
##  Matriz de evaluación del equipo (1 a 10)

> *Criterios evaluados: Cumplimiento de tareas, calidad del código/documentación, comunicación en Daily y apoyo al equipo.*

| Miembro evaluado | Evalúa: Carmen Monge | Evalúa: Álvaro López | Evalúa: Elena Saez | Evalúa: Angel Luis | Media Final |
| :--- | :---: | :---: | :---: | :---: | :---: |
| **Carmen Monge** | - | 9 | - | 9.5 | **-** |
| **Álvaro López** | - | 9 | - | 9.5 | **-** |
| **Elena Sáez** | - | 5 | - | 4.5 | **-** |
| **Ángel Luis Sánchez** | - | 9 | - | 9 | **-** |
 
## Valoración individual y aportaciones clave
* **Álvaro López:** Me he encargado de configurar Maven y revisar las dependencias necesarias para los informes. He preparado informes de prueba con CSV y JDBC, y he implementado el servicio de generación en segundo plano para mantener la interfaz operativa. También he desarrollado los filtros en memoria, los cálculos de productos y unidades, la agrupación de existencias por almacén para los gráficos y la exportación a PDF, con un ejemplo de visualización mediante JasperViewer. He acompañado estas aportaciones con pruebas automatizadas, ejemplos ejecutables y documentación con evidencias. Además, he definido los campos y parámetros para facilitar a mis compañeros la integración de la lógica con la interfaz y las plantillas.
* **Carmen Monge:** 
- **Ángel Luis Sánchez:** Además de coordinar el sprint como Scrum Master, me he encargado de que los informes llegaran a la aplicación y funcionaran también desde el JAR, fuera de NetBeans. Empecé analizando la configuración de Ant y reorganizando el proyecto a la estructura de Maven sin perder archivos ni historial. Después incorporé JasperReports, creé `VisorInformePanel` con `JRViewer` y la carga de plantillas desde el classpath, y diseñé los controles y parámetros de filtrado que luego implementó Álvaro. Conecté esos filtros con el servicio de informes, integré el informe de stock y reposición con el gráfico de Elena en JasperViewer sin bloquear la interfaz y, por último, hice que las plantillas se compilen a `.jasper` al empaquetar y se carguen desde el JAR, comprobándolo desde la distribución y con pruebas de integración. Me queda pendiente, para el próximo Sprint 5, montar el panel de filtros y el botón del informe en una pantalla definitiva y conectarlos con datos reales.
* **Elena Sáez:** 
 
## Retrospectiva
* **Qué funcionó bien:** [...]
* **Qué mejoraremos en el próximo Sprint:** [...]
