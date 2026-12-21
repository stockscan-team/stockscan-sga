# 4.0.4 — Migración y verificación de dependencias

## 1. Objetivo y responsabilidad

Como desarrollador backend del equipo, me encargo de trasladar la
gestión de las dependencias de StockScanE a Maven y comprobar que
las bibliotecas necesarias se resuelven correctamente.

El trabajo parte del archivo `StockScanE/pom.xml`, preparado en la
tarea 4.0.2. La adaptación de carpetas se coordina con Ángel y la
configuración de pruebas, GitHub Actions y distribución con Carmen.

## 2. Configuración utilizada

| Elemento | Configuración |
|---|---|
| Maven | 3.9.6 |
| JDK utilizado por Maven | 21.0.10 |
| Compilación | Java 21 mediante `release` |
| Codificación | UTF-8 |
| JasperReports | 6.21.3 |
| JUnit Jupiter | 5.10.3 |
| Alcance de JUnit | `test` |
| Archivo de configuración | `StockScanE/pom.xml` |

Las dependencias se identifican mediante sus coordenadas Maven.
El POM no utiliza rutas absolutas locales ni `systemPath`.

## 3. Resolución de dependencias

Se ha ejecutado `dependency:tree` con la opción `verbose`.
La operación ha terminado con `BUILD SUCCESS`.

Maven ha resuelto JasperReports, JUnit y las bibliotecas transitivas
necesarias, sin tener que declarar manualmente cada JAR.

Entre las bibliotecas resueltas se encuentran:

- Commons BeanUtils, Collections, Collections4, Digester y Logging.
- OpenPDF.
- JCommon y JFreeChart.
- Eclipse ECJ.
- Jackson.
- Stax2 API y Woodstox.
- JUnit Platform y las dependencias de JUnit Jupiter.

Commons Collections y Commons Collections4 son bibliotecas distintas;
su presencia conjunta no representa por sí misma una duplicación.

### 3.1. Diferencias de versiones identificadas

| Biblioteca | Versiones solicitadas | Seleccionada por Maven |
|---|---|---|
| Commons Logging | 1.2 y 1.1.1 | 1.1.1 |
| Commons BeanUtils | 1.8.3 y 1.9.4 | 1.9.4 |

Las versiones seleccionadas coinciden con las utilizadas en la
configuración Ant revisada.

Las entradas `omitted for duplicate` indican que una dependencia
ya aparece por otro camino. Las entradas `omitted for conflict`
identifican versiones descartadas durante la resolución.

Se han registrado estas diferencias. La resolución correcta no
sustituye la comprobación funcional de todas las operaciones.

**Evidencia E01:** listado `evidencias/dependencias-maven.txt`.

## 4. Compilación

Se ha compilado la versión de trabajo mediante Maven.

| Comprobación | Resultado |
|---|---|
| Archivos Java compilados | 30 |
| Recursos copiados | 19 |
| Versión de compilación | `release 21` |
| Resultado | `BUILD SUCCESS` |

**Evidencia E02:** captura de la compilación con Java 21 y el resultado final.

## 5. Pruebas JUnit

Se han ejecutado las pruebas existentes mediante `mvn test`.

| Clase | Pruebas | Fallos | Errores | Omitidas |
|---|---:|---:|---:|---:|
| VisorInformePanelTest | 3 | 0 | 0 | 0 |
| StockScanTest | 6 | 0 | 0 | 0 |
| Total | 9 | 0 | 0 | 0 |

Resultado: `BUILD SUCCESS`.

Se compilan seis archivos de prueba, pero solo dos contienen pruebas
JUnit. Los cuatro restantes son programas de comprobación con `main`
y no se ejecutan automáticamente mediante JUnit.

Estas pruebas no sustituyen la revisión visual de un informe real.

**Evidencia E03:** captura del resumen de las nueve pruebas.
![alt text](image.png)
## 6. Comprobaciones adicionales del componente

### 6.1. BasePanel

Se ha ejecutado `PruebaBasePanel` con las clases compiladas por Maven.

Las 20 comprobaciones han terminado correctamente. Se han verificado:

- Dimensiones mínimas, preferidas y máximas.
- Copias defensivas de los objetos Dimension.
- Rechazo de dimensiones negativas.
- Conservación del valor anterior al rechazar un cambio.
- Recuperación de tamaños automáticos mediante null.
- Funcionamiento de las notificaciones.

Resultado: `PRUEBAS DE BASEPANEL COMPLETADAS`.

### 6.2. Feedback integrado

Se ha ejecutado `PruebaFeedbackIntegrado`.
El proceso ha terminado con código de salida 0.

El programa comprueba estados, activaciones, cancelaciones,
deshabilitación, retirada de observadores y asociaciones de Espacio.

La comprobación de las asociaciones de teclado no acredita por sí sola
la interacción física con el teclado.

**Evidencia E04:** salida de ambos programas y código de salida.
![alt text](image-1.png)
### 6.3. Revisión visual

La revisión visual se realiza mediante `PruebaFeedbackVisual`.

| ID | Acción | Resultado esperado | Resultado observado |
|---|---|---|---|
| VIS-01 | Pulsar y soltar dentro del botón. | El contador aumenta una vez. | Pendiente |
| VIS-02 | Pulsar dentro y soltar fuera. | El contador no aumenta. | Pendiente |
| VIS-03 | Deshabilitar e intentar activar. | El botón no notifica. | Pendiente |
| VIS-04 | Habilitar y volver a activar. | Recupera el funcionamiento. | Pendiente |
| VIS-05 | Enfocar con Tab y activar con Espacio. | El contador aumenta una vez por activación completa. | Pendiente |

Los resultados se completarán después de ejecutar cada comprobación.

## 7. Situación del componente reutilizable

Actualmente, Maven compila las fuentes del componente junto con
las fuentes de la aplicación.

Por tanto, las comprobaciones realizadas no verifican todavía
su incorporación como dependencia independiente.

Queda pendiente coordinar su organización y empaquetado con Ángel
y Carmen, declarar la dependencia y repetir las comprobaciones
sobre esa configuración.

## 8. Bibliotecas manuales

Las bibliotecas de `lib` se conservan mientras siga  disponible
la construcción mediante Ant.

Su retirada se realizará cuando se haya completado la sustitución
y comprobado el funcionamiento de la aplicación.

La carpeta `target` contiene resultados generados y está excluida
del control de versiones.

La tarea permanece en curso.