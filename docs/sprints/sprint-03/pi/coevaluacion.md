T# Coevaluación · Sprint 03 — PI

* **Fecha de cierre:** 30/11/2026
* **Scrum Master del ciclo:** Carmen Monge

##  Matriz de evaluación del equipo (1 a 10)

> *Criterios evaluados: Cumplimiento de tareas, calidad del código/documentación, comunicación en Daily y apoyo al equipo.*

| Miembro evaluado | Evalúa: Álvaro López | Evalúa: Carmen Monge | Evalúa: Ángel Luis Sánchez | Evalúa: Elena Sáez | Media Final |
| :--- | :---: | :---: | :---: | :---: | :---: |
| **Álvaro López** | 9.5 | 9.5 | 9.5 | 9.5 | 9.5 |
| **Carmen Monge** | 9.5 | 9.5 | 9.5 | 9.5 | 9.5 |
| **Ángel Luis Sánchez** | 9.5 | 9 | 9 | 9 | 9.1 |
| **Elena Sáez** | 9.5 | 9.5 | 9.5 | 9.5 | 9.5 |

##  Valoración individual y aportaciones clave

* **Álvaro López:** He participado en la definición de las especificaciones y la API pública del componente de StockScan, concretando sus funcionalidades y cómo se utilizará desde otras partes de la aplicación. También he trabajado en la documentación de esta tarea para la memoria y en su presentación. Destaco mi iniciativa y el interés por que el componente sea claro, reutilizable y fácil de integrar.
* **Carmen Monge:** He desarrollado la clase base BasePanel y he documentado la codificación del componente (herencia, encapsulación, constructores y getters/setters según JavaBeans) y su sistema de eventos y listeners basado en el patrón Observer, verificado con JUnit 5. Destaco la revisión del código para separar lo implementado de lo pendiente y las mejoras propuestas, todo justificado con fuentes técnicas.
* **Ángel Luis Sánchez:** He realizado las pruebas en JUnit 5, he empaquetado el componente para hacerlo reutilizable, tanto en nuestro proyecto como en otro adjuntándolo a la librería y además he actualizado la guía técnica para que cualquier persona que use el componente pueda entenderlo a la perfección
* **Elena Sáez:** He integrado el componente reutilizable ComponenteStockScan en la aplicación principal y lo he enlazado con la capa de persistencia mediante adaptadores (eventos, entidades y conexión), respetando MVC+DAO y el desacoplamiento entre módulos. Los puntos fuertes son la comunicación bidireccional desacoplada (listener + PropertyChangeSupport), la ejecución asíncrona fuera del EDT con escrituras serializadas y transacciones seguras en SQLite, y una verificación rigurosa con pruebas unitarias e integración que garantiza que el componente no depende de la aplicación y que cada capa asume sus responsabilidades.

##  Retrospectiva
* **Qué funcionó bien:** Definir las funcionalidades y los métodos públicos ayudó a aclarar cómo se utilizará el componente.
* **Qué mejoraremos en el próximo Sprint:** Coordinar mejor las tareas y revisar que la documentación y el código se mantengan actualizados.
