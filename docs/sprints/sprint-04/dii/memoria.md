<div align="center">

# STOCKSCAN

## Memoria del Sprint 04 · Informes con JasperReports y migración a Maven

### Desarrollo de Interfaces

**Informes, filtros, totales, gráficos y exportación a PDF**

**Proyecto transversal · StockScan SGA**

---

**Equipo**

Carmen Monge · Álvaro López de San Román  
Elena Sáez · Ángel Luis Sánchez

**Scrum Master:** Ángel Luis Sánchez

**Fecha de edición:** 17 de diciembre de 2026  
**Fecha de cierre del sprint:** 18 de diciembre de 2026

**Estado del documento:** en elaboración

</div>

---

## Índice

- [1. Migración del proyecto de Ant a Maven](#1-migración-del-proyecto-de-ant-a-maven)
  - [1.1. Análisis de la configuración Ant](#11-análisis-de-la-configuración-ant)
  - [1.2. Configuración del proyecto Maven](#12-configuración-del-proyecto-maven)
  - [1.3. Adaptación de la estructura y los recursos](#13-adaptación-de-la-estructura-y-los-recursos)
  - [1.4. Migración y verificación de dependencias](#14-migración-y-verificación-de-dependencias)
  - [1.5. JUnit 5 y GitHub Actions](#15-junit-5-y-github-actions)
  - [1.6. Generación del JAR y JavaDoc](#16-generación-del-jar-y-javadoc)
  - [1.7. Verificación tras la migración](#17-verificación-tras-la-migración)
- [2. Generación y visualización del informe de inventario](#2-generación-y-visualización-del-informe-de-inventario)
  - [2.1. Dependencias de JasperReports](#21-dependencias-de-jasperreports)
  - [2.2. Plantilla definitiva JRXML](#22-plantilla-definitiva-jrxml)
  - [2.3. Informes de prueba con CSV y JDBC](#23-informes-de-prueba-con-csv-y-jdbc)
  - [2.4. Servicio de generación en segundo plano](#24-servicio-de-generación-en-segundo-plano)
  - [2.5. Integración de JRViewer y carga de recursos](#25-integración-de-jrviewer-y-carga-de-recursos)
- [3. Filtrado de informes de inventario](#3-filtrado-de-informes-de-inventario)
  - [3.1. Diseño de los controles](#31-diseño-de-los-controles)
  - [3.2. Parámetros tipados y filtrado en memoria](#32-parámetros-tipados-y-filtrado-en-memoria)
  - [3.3. Conexión con el servicio de informes](#33-conexión-con-el-servicio-de-informes)
  - [3.4. Verificación de los filtros](#34-verificación-de-los-filtros)
- [4. Cálculo de totales y recuentos](#4-cálculo-de-totales-y-recuentos)
  - [4.1. Implementación de los cálculos](#41-implementación-de-los-cálculos)
  - [4.2. Incorporación a la plantilla](#42-incorporación-a-la-plantilla)
  - [4.3. Verificación independiente](#43-verificación-independiente)
- [5. Gráficos estadísticos](#5-gráficos-estadísticos)
  - [5.1. Preparación de los datos agrupados](#51-preparación-de-los-datos-agrupados)
  - [5.2. Diseño del gráfico](#52-diseño-del-gráfico)
  - [5.3. Integración de la visualización](#53-integración-de-la-visualización)
  - [5.4. Verificación del gráfico](#54-verificación-del-gráfico)
- [6. Exportación a PDF](#6-exportación-a-pdf)
  - [6.1. Servicio de exportación](#61-servicio-de-exportación)
  - [6.2. Controles de exportación](#62-controles-de-exportación)
  - [6.3. Empaquetado de recursos](#63-empaquetado-de-recursos)
  - [6.4. Verificación visual y portabilidad](#64-verificación-visual-y-portabilidad)
- [7. Balance y revisión final](#7-balance-y-revisión-final)
  - [7.1. Valoración individual y aportaciones clave](#71-valoración-individual-y-aportaciones-clave)
  - [7.2. Comprobaciones pendientes de documentación](#72-comprobaciones-pendientes-de-documentación)
- [8. Referencias y archivos de consulta](#8-referencias-y-archivos-de-consulta)

---

## 1. Migración del proyecto de Ant a Maven

### 1.1. Análisis de la configuración Ant

**Aportación: Ángel Luis Sánchez.**

Antes de tocar nada, he revisado cómo se construía StockScanE con Ant desde NetBeans y qué bibliotecas usaba, para que la migración a Maven conservara el mismo comportamiento. Este análisis sirvió de punto de partida para el `pom.xml` de Álvaro (4.0.2), para mi adaptación de carpetas (4.0.3) y para la parte de pruebas, CI y distribución de Carmen.

**Archivos revisados**

| Archivo | Función |
|---|---|
| `StockScanE/build.xml` | Script principal. Importa `build-impl.xml` y añade objetivos propios. |
| `StockScanE/nbproject/build-impl.xml` | Script generado por NetBeans (no se edita a mano). |
| `StockScanE/nbproject/project.properties` | Rutas, classpath, versión de Java y clase principal. |
| `StockScanE/nbproject/project.xml` | Tipo de proyecto (`j2seproject`) y raíces de código y pruebas. |
| `StockScanE/manifest.mf` | Manifiesto base; NetBeans añade `Main-Class` al construir. |
| `.github/workflows/pruebas-stockscan.yml` | CI: ejecutaba `ant -f StockScanE/build.xml test` con Xvfb. |

**Configuración de compilación**

| Propiedad | Valor en Ant | Equivalente en Maven |
|---|---|---|
| Versión de Java | `javac.release=21` | `maven.compiler.release=21` |
| Codificación | `source.encoding=UTF-8` | `project.build.sourceEncoding=UTF-8` |
| Código fuente | `src` | `src/main/java` |
| Pruebas | `test` | `src/test/java` |
| Recursos | Se copiaban desde `src` excluyendo `.java` y `.form` | `src/main/resources` |
| Salida | `build/classes` y `dist/StockScanE.jar` + `dist/lib/` | `target/` |
| Clase principal | `com.stockscan.view.pages.StockPanel` | Pendiente de declarar en aquel momento |
| Classpath | Rutas `lib/...` escritas a mano | Coordenadas `groupId:artifactId:version` |

El `build.xml` añadía tres objetivos propios: `test` (lanzaba JUnit Platform Console con `--scan-class-path`), `jar-componente` (generaba `stockscan-componente-1.0.0.jar`) y `javadoc-zip` (JavaDoc con `-Xdoclint:all -Werror`). Además sobrescribía la macro de compilación de NetBeans para excluir `BasePanel`, `ComponenteStockScan`, `StockScanEvent` y `StockScanListener`, porque la aplicación las tomaba del JAR del componente.

**Dependencias**

| Grupo | En `lib/` con Ant | En Maven |
|---|---|---|
| JasperReports 6.21.3 | 14 JAR copiados a mano (commons-*, ecj, jackson, jcommon, jfreechart, openpdf…) | Una dependencia directa; el resto llegan como transitivas. |
| JUnit 5 | `junit-platform-console-standalone-1.10.3` | `junit-jupiter` 5.10.3 con alcance `test`. |
| Componente propio | `stockscan-componente-1.0.0.jar` | No está en Maven Central: había que decidir cómo tratarlo. |
| SQLite | No había driver | Se añadirá `sqlite-jdbc` cuando se implemente el acceso a datos. |

Busqué las coordenadas Maven de todas las bibliotecas. Las externas están en Maven Central y basta con declarar `jasperreports` y `junit-jupiter` para que Maven traiga el resto. Al hacerlo vi que Maven resolvía dos bibliotecas que Ant no tenía (`stax2-api` y `woodstox-core`, que necesita `jackson-dataformat-xml`).

Los recursos (18 iconos y el logotipo) se cargaban con `getResource()` y rutas de classpath, así que se podían mover sin cambiar código.

**Problemas detectados**

1. `lib/` y `dist/` estaban subidos a Git (unos 40 MB de JAR).
2. El classpath estaba escrito a mano: un JAR olvidado solo daba error al ejecutar.
3. La exclusión del componente dependía de modificar el script que genera NetBeans.
4. `ant clean` borraba `dist/`, que estaba versionado.
5. De los seis archivos de `test/`, solo dos eran JUnit (9 pruebas); los otros cuatro eran programas con `main`.

**Elementos que había que conservar:** Java 21 con `release`, UTF-8, JasperReports 6.21.3, JUnit 5.10.3, la clase principal, las rutas de los recursos, la ejecución de pruebas en el CI, el JAR del componente y la generación del JavaDoc.

Dejé como decisiones pendientes para el equipo cómo empaquetar el componente, declarar `Main-Class`, pasar el CI a Maven y retirar Ant. Las tres primeras se resolvieron después en los apartados 1.4, 1.5 y 1.6.

**Documentación:** issue [#124](https://github.com/stockscan-team/stockscan-dii/issues/124). El informe completo (`docs/maven/analisis-configuracion-ant.md`) está preparado pero todavía no se ha subido al repositorio.

**Evidencia:** pendiente de añadir captura de la revisión de `build.xml` y `project.properties`.

### 1.2. Configuración del proyecto Maven

**Aportación: Álvaro López de San Román.**

He creado `StockScanE/pom.xml` para configurar la construcción de la aplicación mediante Maven.

| Elemento | Valor |
|---|---|
| groupId | `com.stockscan` |
| artifactId | `stockscan-escritorio` |
| version | `1.0.0-SNAPSHOT` |
| Empaquetado | `jar` |
| Compilación | Java 21 mediante `release` |
| Codificación | UTF-8 |
| JasperReports | 6.21.3 |
| JUnit Jupiter | 5.10.3, alcance `test` |

He configurado los plugins de compilación, copia de recursos y ejecución de pruebas:

- `maven-compiler-plugin`.
- `maven-resources-plugin`.
- `maven-surefire-plugin`.

La primera configuración conservaba las carpetas `src` y `test` del proyecto Ant. Las imágenes se copiaban manteniendo sus rutas internas y se excluían los archivos `.java` y `.form` de la copia de recursos.

Esta fue una configuración inicial. Posteriormente, el proyecto pasó a utilizar la estructura estándar de Maven.

**Evidencia: ubicación inicial del POM.**

![POM en la raíz de StockScanE](https://github.com/user-attachments/assets/35e0a24d-1a7a-4316-94f5-e69acb2e85e8)

**Entorno y validación**

He utilizado Maven 3.9.6, incluido en Apache NetBeans, y JDK 21.0.10 para las comprobaciones iniciales.

La Terminal no reconocía `mvn` porque no estaba incluido en el PATH. Utilicé el ejecutable de NetBeans. Esa ruta era una configuración local de mi equipo y no se incorporó al POM.

| Comprobación inicial | Resultado |
|---|---|
| Versión de Maven | 3.9.6 |
| Java utilizado por Maven | 21.0.10 |
| `mvn validate` | `BUILD SUCCESS` |

La validación comprueba que Maven reconoce el proyecto y acepta su configuración. La compilación se verificó por separado.

![Configuración de Maven y Java](https://github.com/user-attachments/assets/4312f5e2-d69f-4af3-9071-127f1a0dec21)

**Compilación inicial**

He ejecutado:

```bash
mvn -f StockScanE/pom.xml clean compile
```

| Resultado del 12 de diciembre de 2026 | Valor |
|---|---|
| Archivos Java compilados | 30 |
| Configuración del compilador | `release 21` |
| Recursos copiados | 19 |
| Carpeta de salida | `StockScanE/target/classes` |
| Resultado | `BUILD SUCCESS` |

Estas cantidades corresponden a aquella revisión del proyecto y no al número actual de clases.

Maven descargó las dependencias necesarias sin introducir rutas a JAR locales en el POM. También añadí `/target/` a `StockScanE/.gitignore`.

![Compilación inicial mediante Maven](https://github.com/user-attachments/assets/cb584599-11ac-49e3-8b23-a0e3437342c2)

**Apertura en NetBeans**

En la copia del Escritorio, NetBeans seguía reconociendo el proyecto como Ant porque conservaba `nbproject`.

Con NetBeans cerrado, aparté esa configuración y la conservé como respaldo. Después abrí el proyecto mediante el POM.

NetBeans mostró el nombre `StockScan SGA` y los nodos de fuentes, pruebas, dependencias y archivos del proyecto.

Esta comprobación local no supuso retirar automáticamente la configuración Ant del repositorio.

![Nombre del proyecto Maven](https://github.com/user-attachments/assets/3ce3de34-c4b3-43b5-908b-b1c9fa8e58e6)

![Estructura Maven reconocida en NetBeans](https://github.com/user-attachments/assets/b238463c-6ae0-41ba-9423-60259b4fb082)

### 1.3. Adaptación de la estructura y los recursos

**Aportación: Ángel Luis Sánchez.**

He reorganizado las carpetas de StockScanE según la estructura estándar de Maven, partiendo del `pom.xml` de Álvaro y de mi análisis de Ant.

**Estructura antes y después**

```
Antes (Ant/NetBeans)                    Después (Maven)
StockScanE/                             StockScanE/
├── src/com/stockscan/...               ├── src/main/java/com/stockscan/...      (.java y .form)
│   ├── *.java, *.form                  ├── src/main/resources/com/stockscan/
│   ├── view/icons/*.png                │   ├── view/icons/*.png
│   └── view/pages/Logo.png             │   └── view/pages/Logo.png
└── test/com/stockscan/...              └── src/test/java/com/stockscan/...
```

| Ruta | Contenido |
|---|---|
| `StockScanE/src/main/java` | Código de la aplicación. |
| `StockScanE/src/main/resources` | Imágenes, plantillas y otros recursos. |
| `StockScanE/src/test/java` | Código de pruebas. |
| `StockScanE/target` | Resultados generados por Maven. |

| Contenido | Origen | Destino | Archivos |
|---|---|---|---:|
| Código Java | `src/` | `src/main/java/` | 30 |
| Formularios de NetBeans | `src/` | `src/main/java/` (junto a su `.java`) | 10 |
| Imágenes | `src/` | `src/main/resources/` | 19 |
| Pruebas | `test/` | `src/test/java/` | 6 |

He movido los 65 archivos con `git mv`, para que Git los registre como renombrados y no se pierda su historial. No he cambiado el contenido de ninguna clase: los paquetes son los mismos y solo cambia la carpeta raíz.

**Decisiones**

- **Los `.form` se quedan en `src/main/java`.** El editor visual de NetBeans necesita el `.form` junto a su `.java`. Maven no los mete en el JAR, porque solo copia como recursos lo que hay en `src/main/resources`.
- **Las imágenes mantienen la ruta de paquete.** Así `getResource("/com/stockscan/view/icons/...")` y el logotipo siguen funcionando sin cambiar código.
- **Carpeta para las plantillas.** Preparé una carpeta de recursos para los informes. Más adelante las plantillas del sprint se colocaron en `src/main/resources/reports`, que es desde donde se cargan ahora con `getResourceAsStream()` (apartados 2.5 y 6.3).
- **La base de datos no se mueve.** Los scripts de `database/` los comparte StockScanM y la aplicación de escritorio aún no abre conexiones.
- **Ant sigue funcionando durante la transición.** Actualicé `src.dir` y `test.src.dir` en `nbproject/project.properties` y añadí un paso en `build.xml` que copia `src/main/resources`, para que el CI (`ant test`) no se rompiera hasta pasar a Maven.

**Cambios en `pom.xml`**

Del `pom.xml` de Álvaro solo quité el bloque provisional que apuntaba a las carpetas de Ant (`sourceDirectory`, `testSourceDirectory`, `resources` y `testResources`). Con la estructura estándar Maven usa sus carpetas por defecto. Las dependencias, la versión de Java y los plugins se quedaron como estaban. El `.gitignore` ya excluía `/target/`, y comprobé que no aparece en `git status` después de compilar.

**Verificación**

Lo probé en mi equipo con JDK 21 (Temurin 21.0.12), Maven 3.9.16 y Ant 1.10.17 incluidos en NetBeans.

| Comprobación | Resultado |
|---|---|
| `mvn clean package` | `BUILD SUCCESS`: 30 clases, 6 de prueba, 9 pruebas superadas |
| Contenido del JAR de Maven | 19 imágenes en sus rutas; ningún `.form` |
| `ant test` (CI de entonces) | `BUILD SUCCESSFUL`: 9 pruebas superadas |
| Recursos copiados por Ant | 18 iconos y `Logo.png` en `build/classes` |

La comprobación visual de las pantallas con sus iconos en NetBeans como proyecto Maven la hizo Carmen después, en la verificación del apartado 1.7.

**Documentación:** issue [#126](https://github.com/stockscan-team/stockscan-dii/issues/126). El documento `docs/maven/adaptacion-estructura.md` está preparado pero todavía no se ha subido al repositorio.

**Evidencia:** pendiente de añadir capturas de la estructura en NetBeans y de la salida de `mvn clean package`.

### 1.4. Migración y verificación de dependencias

**Aportación: Álvaro López de San Román.**

He revisado las dependencias de la aplicación y su resolución mediante Maven.

El proyecto dispone de tres POM:

| Archivo | Función |
|---|---|
| `pom.xml` | Agrupar los módulos. |
| `stockscan-componente/pom.xml` | Construir el componente reutilizable. |
| `StockScanE/pom.xml` | Configurar la aplicación y sus dependencias. |

He separado en `stockscan-componente` estas clases, conservando sus paquetes:

- `BasePanel`.
- `ComponenteStockScan`.
- `StockScanEvent`.
- `StockScanListener`.

La aplicación utiliza la dependencia `com.stockscan:stockscan-componente:1.0.0`.

He revisado el árbol mediante `dependency:tree` con la opción `verbose`. Maven resuelve JasperReports, sus fuentes, JUnit y las bibliotecas transitivas necesarias.

He fijado mediante `dependencyManagement` las versiones que presentaban diferencias:

| Biblioteca | Versiones solicitadas inicialmente | Versión fijada |
|---|---|---|
| Commons Logging | 1.1.1 y 1.2 | 1.2 |
| Commons BeanUtils | 1.8.3 y 1.9.4 | 1.9.4 |

El árbol revisado no mostraba entradas `omitted for conflict`. Las entradas `omitted for duplicate` indican que una dependencia se alcanza por varios caminos y se incorpora una sola vez.

Después de separar el componente y unificar las versiones, la construcción conjunta terminó con `BUILD SUCCESS`. En aquella revisión se ejecutaron 17 pruebas sin fallos ni errores:

| Clase | Pruebas |
|---|---:|
| `VisorInformePanelTest` | 3 |
| `StockScanTest` | 6 |
| `ServicioInformeInventarioTest` | 8 |
| **Total de aquella revisión** | **17** |

He retirado los 16 JAR versionados que habían sido sustituidos por dependencias Maven y he conservado un respaldo fuera del repositorio.

La configuración antigua de Ant conserva referencias a bibliotecas retiradas y no debe utilizarse como construcción vigente. Su limpieza se trata por separado.

**Archivos de evidencia registrados:**

- `docs/maven/evidencias/dependencias-unificadas.txt`.
- `docs/maven/evidencias/verificacion-sin-lib.md`.
- Informes de pruebas conservados en `docs/maven/evidencias/`.

### 1.5. JUnit 5 y GitHub Actions

**Aportación: Carmen Monge.**

**Punto de partida**

He revisado cómo quedaron las pruebas y la integración continua después de las tareas de mis compañeros (apartados 1.2 a 1.4).

| Elemento | Situación |
|---|---|
| Pruebas | En `StockScanE/src/test/java`, con los mismos paquetes |
| JUnit Jupiter | 5.10.3, con alcance `test` |
| Maven Surefire | 3.5.2, ya declarado en `StockScanE/pom.xml` |
| Workflow | `pruebas-stockscan.yml` ya llamaba a Maven en lugar de a Ant |

Faltaba poner un límite de tiempo a las pruebas en local, actualizar las acciones del workflow y comprobar el conjunto en local y en GitHub Actions.

**Configuración de Maven Surefire**

Surefire ejecuta las pruebas de JUnit 5 en la fase `test`. Detecta JUnit Jupiter por la dependencia del `pom.xml`, así que ya no hace falta el JAR de JUnit Platform Console que se usaba con Ant.

```xml
<configuration>
    <failIfNoTests>true</failIfNoTests>
    <forkedProcessTimeoutInSeconds>180</forkedProcessTimeoutInSeconds>
</configuration>
```

- `failIfNoTests`: la construcción falla si no se encuentra ninguna prueba.
- `forkedProcessTimeoutInSeconds`: si las pruebas tardan más de 180 segundos, Surefire las detiene y la construcción falla. Así una ventana de Swing bloqueada no deja Maven esperando, tampoco en local.

**Evidencia:** configuración de Surefire en el `pom.xml`.

![configuración de Surefire en el pom.xml](https://github.com/user-attachments/assets/2701f796-43a4-4438-a377-30766d6ce3cd)

**Pruebas conservadas y ejecución local**

He ejecutado desde el POM raíz, en NetBeans, `mvn clean verify`:

| Clase | Pruebas | Fallos | Errores | Omitidas |
|---|---|---|---|---|
| `VisorInformePanelTest` | 3 | 0 | 0 | 0 |
| `StockScanTest` | 6 | 0 | 0 | 0 |
| `ServicioInformeInventarioTest` | 8 | 0 | 0 | 0 |
| `FiltroInventarioTest` | 14 | 0 | 0 | 0 |
| **Total** | **31** | **0** | **0** | **0** |

**Resultado**: BUILD SUCCESS.

Las nueve pruebas que había antes de la migración son las de `VisorInformePanelTest` y `StockScanTest`, y se conservan todas. Las otras 22 se han añadido después. No he eliminado ni desactivado ninguna.

`integraJRViewerAlMostrarJasperPrint` se omite si el equipo no tiene pantalla. Por eso compruebo que haya 0 omitidas, y no solo 0 fallos.

`PruebaBasePanel`, `PruebaNotificacion`, `PruebaFeedbackIntegrado` y `PruebaFeedbackVisual` son programas con `main` que se ejecutan a mano. Surefire no los cuenta como pruebas.

El mensaje del analizador XML sobre el elemento `invalido` es normal: una prueba usa a propósito una plantilla incorrecta.

**Evidencia:** resumen de las 31 pruebas y BUILD SUCCESS en NetBeans.

![resumen de las 31 pruebas y BUILD SUCCESS en NetBeans](https://github.com/user-attachments/assets/e5c4294f-ca90-4ece-b345-85cf535ec0ed)

**Workflow de GitHub Actions**

El archivo es `.github/workflows/pruebas-stockscan.yml`.

| Antes (Ant) | Ahora (Maven) |
|---|---|
| `ant -f StockScanE/build.xml test` | `mvn -B -ntp -f pom.xml clean verify` |
| Resultados en `StockScanE/build/test/results` | Resultados en `target/surefire-reports` de cada módulo |

Se mantiene:

- **Java 21** (Temurin).
- **Xvfb:** `xvfb-run` crea una pantalla virtual para que las pruebas de Swing se ejecuten en el servidor, que no tiene pantalla.
- **Límite de tiempo:** 5 minutos para el paso de pruebas. Surefire corta antes, a los 3 minutos, y el error queda explicado en el registro.
- **Publicación de resultados:** los XML de JUnit se guardan en el artefacto `resultados-junit`, también cuando falla una prueba (`if: always()`).

He cambiado:

- `cache: maven`, para no descargar todas las dependencias en cada ejecución.
- `if-no-files-found: error`, para que el workflow avise si no se genera ningún resultado.
- `checkout`, `setup-java` y `upload-artifact` a versiones preparadas para Node 24, porque GitHub ha retirado Node 20 de sus servidores.

**Verificación en GitHub Actions**

| Comprobación | Resultado |
|---|---|
| Paso «Ejecutar las pruebas JUnit 5» | BUILD SUCCESS |
| Pruebas ejecutadas | 31, con 0 fallos, 0 errores y 0 omitidas |
| Bloqueos de las pruebas gráficas | Ninguno |
| Artefacto `resultados-junit` | Disponible, con 4 archivos XML |

**Ejecución**: <https://github.com/stockscan-team/stockscan-sga/actions/runs/49931627965>

**Evidencia:** ejecución correcta y resumen de las pruebas en GitHub Actions.

![ejecución correcta y resumen de las pruebas en GitHub Actions](https://github.com/user-attachments/assets/063a2658-8080-44ba-91b9-37ebc622810b)

**Evidencia:** artefacto `resultados-junit`.

![artefacto resultados-junit](https://github.com/user-attachments/assets/05e1a23c-b186-4f28-87ec-3ba360604a02)

**Resultado**

- [x] Las nueve pruebas originales se ejecutan correctamente, junto con las 22 añadidas después.
- [x] No se ha eliminado ni desactivado ninguna prueba.
- [x] GitHub Actions completa la ejecución correctamente con Maven.
- [x] Los resultados de las pruebas quedan disponibles en `resultados-junit`.
- [x] Las pruebas gráficas no provocan bloqueos.

Las pruebas de desarrollo que se añadieron después a filtros, totales, agrupación, PDF, gráfico y plantillas se describen en sus respectivos apartados.

**Documentación:** issue [#128](https://github.com/stockscan-team/stockscan-dii/issues/128).

### 1.6. Generación del JAR y JavaDoc

**Aportación: Carmen Monge.**

**Punto de partida**

Con Ant, el proyecto generaba tres resultados. Se han trasladado a Maven así:

| Con Ant | Con Maven |
|---|---|
| `dist/StockScanE.jar` y `dist/lib` | `StockScanE.jar` y `StockScanE-distribucion.zip` |
| Objetivo `jar-componente` | Módulo `stockscan-componente` |
| Objetivo `javadoc-zip` | Un JAR de JavaDoc por módulo |

Todo se genera con una sola orden desde el POM raíz: `mvn clean install`.

**Componente reutilizable**

Al preparar el JAR he visto que `BasePanel`, `ComponenteStockScan`, `StockScanEvent` y `StockScanListener` estaban duplicadas: en `stockscan-componente` y en `StockScanE`. Las copias volvieron a entrar en la aplicación con la subida del proyecto del 16 de diciembre, en la que también se perdió la dependencia del componente.

Lo he corregido:

- He borrado las cuatro copias de `StockScanE`. Eran idénticas a las del componente.
- He vuelto a declarar la dependencia en `StockScanE/pom.xml`:

```xml
<dependency>
    <groupId>com.stockscan</groupId>
    <artifactId>stockscan-componente</artifactId>
    <version>1.0.0</version>
</dependency>
```

El componente se genera en `stockscan-componente-1.0.0.jar`. Conserva el nombre, la versión y los datos del manifiesto que tenía con Ant.

**JAR de la aplicación y dependencias**

Se ha configurado `maven-jar-plugin` en `StockScanE/pom.xml`:

- **Clase principal:** `com.stockscan.view.pages.Login`, la misma que se ejecuta desde NetBeans. Con Ant era `StockPanel`.
- **Dependencias:** el manifiesto busca las librerías en la carpeta `lib`, con rutas relativas. No hay rutas de ningún equipo.

Para repartir la aplicación, `maven-assembly-plugin` crea `StockScanE-distribucion.zip` con esta estructura:

```text
StockScan-SGA/
├── StockScanE.jar
└── lib/
    ├── stockscan-componente-1.0.0.jar
    ├── jasperreports-6.21.3.jar
    └── resto de dependencias
```

Las librerías van en `lib`, como con Ant, y no dentro de un único JAR. Así no se mezclan los archivos de configuración que JasperReports lee de cada librería. JUnit no se incluye porque solo se usa en las pruebas.

**JavaDoc**

`maven-javadoc-plugin` genera el JavaDoc de cada módulo al empaquetar:

| Módulo | Comprobación |
|---|---|
| `stockscan-componente` | `doclint` completo y `-Werror`, igual que con Ant: cualquier aviso detiene la construcción |
| `StockScanE` | `doclint` completo: los errores detienen la construcción y los avisos no |

En `StockScanE` no se ha puesto `-Werror` porque las clases nuevas de informes y filtros (`com.stockscan.service`) tienen documentación incompleta y producen 56 avisos. El JavaDoc se genera, pero queda pendiente completar esos comentarios y activar después `-Werror`.

**Evidencias:** configuración de los plugins en `StockScanE/pom.xml`.

![Configuración de los plugins en StockScanE/pom.xml (1)](https://github.com/user-attachments/assets/dabf8f99-4408-408d-b9c1-7e3a927cbfd3)

![Configuración de los plugins en StockScanE/pom.xml (2)](https://github.com/user-attachments/assets/9504f0f0-3a7e-4a26-b95b-3dab360fe5e7)

![Configuración de los plugins en StockScanE/pom.xml (3)](https://github.com/user-attachments/assets/25899054-a22b-423c-8ab5-0087e82fc8a1)

**Construcción**

Se ha ejecutado `clean install` desde el POM raíz, en NetBeans.

| Comprobación | Resultado |
|---|---|
| `stockscan-componente` | SUCCESS |
| **StockScan SGA** | SUCCESS |
| `stockscan-conjunto` | SUCCESS |
| **Pruebas JUnit** | 31, con 0 fallos, 0 errores y 0 omitidas |
| **Resultado final** | BUILD SUCCESS |

**Evidencias:** resumen de los tres proyectos y BUILD SUCCESS.

![Test 31, con 0 fallos, 0 errores y 0 omitidas](https://github.com/user-attachments/assets/1bb0a180-9b4f-4547-a26e-bd90892c530b)

![tres SUCCESS y BUILD SUCCESS](https://github.com/user-attachments/assets/0cb6caed-ccff-4016-a6aa-6c56b2334602)

**Verificación de los archivos generados**

| ID | Comprobación | Resultado |
|---|---|---|
| JAR-01 | El ZIP contiene `StockScanE.jar` y la carpeta `lib` | Correcto |
| JAR-02 | La aplicación se abre con `java -jar StockScanE.jar` desde una carpeta fuera del proyecto | Se abre la pantalla de acceso |
| JAR-03 | El logotipo se carga desde el JAR | Correcto |
| JAR-04 | `lib` contiene `stockscan-componente-1.0.0.jar` | Correcto |
| JAR-05 | `PruebaBasePanel`, usando el componente como dependencia | PRUEBAS DE BASEPANEL COMPLETADAS |
| DOC-01 | El JavaDoc de la aplicación se abre en el navegador | Correcto |
| DOC-02 | El JavaDoc del componente se abre en el navegador | Correcto |

**Evidencia:** aplicación abierta desde el ZIP descomprimido.

![terminal con ventana de login](https://github.com/user-attachments/assets/0bd52a1c-c3ca-49f7-acbe-718d8ae9b02c)

**Evidencia:** JavaDoc de la aplicación en el navegador.

![index apidoc StockScanE](https://github.com/user-attachments/assets/cf923ad7-ec91-4ac0-9269-477b9cd79c6c)

![index apidoc stockscan-componente](https://github.com/user-attachments/assets/93b4a6ff-14e1-4a62-83c9-3f0968214d3a)

**Procedimiento de compilación y distribución**

Está documentado en `docs/maven/compilacion-distribucion.md`: requisitos, orden de compilación, archivos que se generan e instalación en otro equipo.

**Resultado**

- [x] Maven genera el JAR distribuible de la aplicación.
- [x] La aplicación se ejecuta desde el paquete generado.
- [x] El componente reutilizable conserva su funcionalidad.
- [x] El JavaDoc se genera correctamente.
- [x] El procedimiento de compilación y distribución está documentado.

GitHub Actions ejecuta la misma construcción: <https://github.com/stockscan-team/stockscan-sga/actions/runs/49948957274>

La pantalla de acceso todavía no da paso al resto de pantallas, que de momento se abren por separado. No es un efecto de la migración.

**Documentación:** issue [#129](https://github.com/stockscan-team/stockscan-dii/issues/129).

### 1.7. Verificación tras la migración

**Aportación: Álvaro López de San Román.**

He comprobado la compilación, la resolución de dependencias y las pruebas indicadas en esta memoria.

Estas comprobaciones no sustituyen la revisión de todas las pantallas, la distribución de la aplicación ni su ejecución en otro equipo.

**Aportación: Carmen Monge.**

**Versión comprobada**

La verificación se ha realizado sobre `main`, con las tareas de JUnit 5 y GitHub Actions (apartado 1.5) y de JAR y JavaDoc (apartado 1.6) ya incorporadas.

| Comprobación | Resultado |
|---|---|
| Apertura en NetBeans como proyecto Maven | Correcta |
| `clean install` desde el POM raíz | BUILD SUCCESS |
| Pruebas JUnit | 31, con 0 fallos, 0 errores y 0 omitidas |
| Ejecución desde NetBeans | Se abre la pantalla de acceso |

**Evidencia:** BUILD SUCCESS y aplicación abierta desde NetBeans.

![pantalla login tras ejecutar StockScan SGA](https://github.com/user-attachments/assets/7ceb819d-d171-461e-ba54-6d4ffa4fe7ee)

**Interfaces gráficas, imágenes y recursos**

Se han abierto las diez pantallas desde NetBeans, una por una.

| ID | Pantalla | Qué se ve | Resultado |
|---|---|---|---|
| PAN-01 | `Login` | Acceso, con el logotipo y los dos campos | Correcto |
| PAN-02 | `DashboardPanel` | Panel de control, con los cuatro indicadores | Correcto |
| PAN-03 | `StockPanel` | Stock, con la tabla de productos | Correcto |
| PAN-04 | `MapaAlmacenPanel` | Mapa del almacén, con las estanterías en colores | Correcto |
| PAN-05 | `TrazabilidadPanel` | Trazabilidad, con el historial de movimientos | Correcto |
| PAN-06 | `EtiquetasPanel` | Generador de etiquetas, con dos etiquetas | Correcto |
| PAN-07 | `AlertasPanel` | Alertas de stock, con dos avisos | Correcto |
| PAN-08 | `EquipoPanel` | Gestión de equipo, con la tabla de miembros | Correcto |
| PAN-09 | `AgendaPanel` | Agenda y turnos, con los días de la semana | Correcto |
| PAN-10 | `ChatPanel` | Chat, con los canales y mensajes directos | Correcto |

En todas se cargan los iconos del menú y el logotipo, salvo en `Login`, que no tiene menú, y en `AgendaPanel`, que no incluye logotipo.

También se ha comparado en Git la última versión con Ant (`1ce4491`) con la actual mediante este comando:

```bash
git diff --stat 1ce4491 origin/main -- StockScanE/src/main/java/com/stockscan/view/pages StockScanE/src/main/resources
```

El código de las pantallas, los archivos `.form` y las 19 imágenes son idénticos.

**Evidencias:** capturas de las pantallas.

![salida comando comparativa](https://github.com/user-attachments/assets/978ed278-29fa-40a5-b87c-9459c835f67d)

![Login](https://github.com/user-attachments/assets/888a7941-277e-45d2-a9d1-bbe9706dd37e)

![DashboardPanel](https://github.com/user-attachments/assets/6b8288d2-c43e-4da8-a4df-2bd867f9f78e)

![StockPanel](https://github.com/user-attachments/assets/675929d5-bae7-41d1-b30d-8393f6e51fa9)

![MapaAlmacenPanel](https://github.com/user-attachments/assets/d3ed6b74-a4f6-450a-a291-37ab487c8fa6)

![TrazabilidadPanel](https://github.com/user-attachments/assets/016d2657-290c-49d0-a760-64a8539b1c25)

![EtiquetasPanel](https://github.com/user-attachments/assets/2b8f0a1e-1c32-45d2-a68d-e181e73000c0)

![AlertasPanel](https://github.com/user-attachments/assets/b6a5ea6e-20ea-4292-8609-8923ebdfab2e)

![EquipoPanel](https://github.com/user-attachments/assets/aa78cfd8-b654-4a1f-bc14-09177cd677dc)

![AgendaPanel](https://github.com/user-attachments/assets/a473ce06-9858-4b3f-b0e0-ba767b89ea4e)

![ChatPanel](https://github.com/user-attachments/assets/a0cb73bd-c4ad-472d-928f-d2425d9f7e58)

**Componentes reutilizables**

Se han repetido las comprobaciones con `stockscan-componente` como dependencia de Maven, sin copias de sus clases en la aplicación.

`PruebaFeedbackIntegrado`: PRUEBAS DE FEEDBACK COMPLETADAS.

`PruebaFeedbackVisual`:

| ID | Acción | Resultado |
|---|---|---|
| COM-01 | Pulsar y soltar dentro del botón | El contador aumenta una vez |
| COM-02 | Pulsar dentro y soltar fuera | El contador no aumenta |
| COM-03 | Deshabilitar e intentar activar | El contador no aumenta |
| COM-04 | Habilitar y volver a activar | Recupera el funcionamiento |
| COM-05 | Enfocar con Tab y activar con Espacio | El contador aumenta una vez |

**Evidencia:** salida de `PruebaFeedbackIntegrado`.

![PRUEBAS DE FEEDBACK COMPLETADAS](https://github.com/user-attachments/assets/f5fd7170-ac48-40c1-8748-78acae1378f2)

**Evidencia:** ventana de `PruebaFeedbackVisual`.

https://github.com/user-attachments/assets/901615dd-ff0b-45a6-a0b9-31978d9d22bd

**Visualización de informes con JRViewer**

Se ha ejecutado `EjemploInforme`, que genera un informe de inventario con datos de prueba y lo muestra en JRViewer.

| ID | Comprobación | Resultado |
|---|---|---|
| INF-01 | Generar el informe de inventario | Se muestra en JRViewer con 5 filas y 213 unidades en total |
| INF-02 | Usar el zoom del visor | El informe cambia de tamaño |
| INF-03 | Generar el informe sin registros | Aparece «No hay registros para mostrar.» |
| INF-04 | Pulsar «Comprobar respuesta» | El contador aumenta y la ventana responde |

**Evidencia:** informe generado en JRViewer.

![informe generado](https://github.com/user-attachments/assets/e20bf9a9-ccea-4203-8759-ae73ab79310e)

**Limpieza del archivo .gitignore**

Quedaban en el `.gitignore` de la raíz las rutas de Ant (`build`, `dist` y `nbproject/private`). Se han sustituido por `target/`, la carpeta que genera Maven.

**Incidencias encontradas**

No he encontrado fallos provocados por la migración. Estos detalles ya estaban en la versión con Ant y quedan anotados para más adelante:

- Los títulos de las ventanas muestran nombres internos, por ejemplo «StockScan SGA · jButton1» en la pantalla de acceso.
- La pantalla de acceso no da paso al resto de pantallas.
- `AgendaPanel` muestra el nombre StockScan, pero no el logotipo.

**Resultado**

- [x] La aplicación conserva las funcionalidades anteriores.
- [x] Las interfaces se visualizan correctamente.
- [x] El visor de informes funciona correctamente.
- [x] No se detectan regresiones provocadas por la migración.
- [x] La migración queda documentada y validada.

**Documentación:** issue [#130](https://github.com/stockscan-team/stockscan-dii/issues/130) y documento `docs/maven/verificacion-migracion.md`.

**Ejecución en GitHub Actions**: <https://github.com/stockscan-team/stockscan-sga/actions/runs/50138731729>

---

## 2. Generación y visualización del informe de inventario

### 2.1. Dependencias de JasperReports

**Aportación: Ángel Luis Sánchez.**

Al empezar el sprint, todavía con Ant, me encargué de incorporar JasperReports a StockScanE.

Elegí **JasperReports 6.21.3** porque incluye directamente `net.sf.jasperreports.swing.JRViewer` y es compatible con Java 21. A partir del POM oficial de Maven Central identifiqué los 14 JAR necesarios: `jasperreports-6.21.3.jar`, `commons-beanutils`, `commons-collections`, `commons-collections4`, `commons-digester`, `commons-logging`, `ecj` (para compilar los `.jrxml`), las cuatro de `jackson`, `jcommon`, `jfreechart` y `openpdf`.

Los guardé en `StockScanE/lib/jasperreports/` para no depender de rutas de mi equipo, y en `nbproject/project.properties` declaré una propiedad `file.reference.*` por cada librería y las añadí a `javac.classpath`. Como `run.classpath` y `javac.test.classpath` heredan ese classpath, quedaban disponibles para compilar, ejecutar, probar y para el CI.

Para comprobarlo compilé el proyecto completo con `javac --release 21` y verifiqué que `JasperReport`, `JasperPrint`, `JasperCompileManager`, `JasperFillManager` y `JRViewer` se resolvían sin errores.

Con la migración a Maven, estos JAR manuales se sustituyeron por las dependencias `jasperreports` y `jasperreports-fonts` 6.21.3 del POM, y Álvaro retiró los archivos de `lib/` (apartado 1.4). La revisión del árbol de dependencias se recoge en ese mismo apartado.

**Documentación:** issue [#100](https://github.com/stockscan-team/stockscan-dii/issues/100).

**Evidencia:** pendiente de añadir captura de la compilación con las librerías de JasperReports.

### 2.2. Plantilla definitiva JRXML

**Aportación: Elena Sáez.**

Antes de diseñar, investigué qué es una plantilla JRXML y cómo se trabaja con Jaspersoft Studio. Un `.jrxml` define el diseño del informe; se compila a un `.jasper`, se rellena con datos y parámetros y se exporta. El informe se divide en bandas (*Title*, *Page Header*, *Column Header*, *Detail*, *Page Footer*, *Summary*) y usa parámetros (`$P{}`), campos (`$F{}`) y variables (`$V{}`).

He diseñado la plantilla del **informe de stock y reposición** (RF-16 y HU-16):

- **Columnas:** código, producto, categoría, ubicación, stock, mínimo y estado.
- **Estado:** calculado en el propio informe con la regla RN-02: *Sin stock* si es 0, *Stock bajo* si no supera el mínimo y *En stock* en el resto. Se muestra en color y con palabras.
- **Colores:** azul `#1B4F72` en cabeceras; los estados superan el contraste 4,5:1 de WCAG 2.2 AA.
- **Parámetros:** `TITULO`, `GENERADO_POR`, `FECHA` y `FILTRO`, para reutilizar el diseño en el informe de stock y en el de reposición.
- **Bandas:** barra de título, cabecera de columnas, una fila por producto, pie con «Página X de Y», resumen con cuatro recuadros de totales y banda *No Data* con mensaje propio.
- **Formato:** A4 apaisado, márgenes de 20 pt y tres estilos reutilizables (*Cabecera*, *Celda* y *Estado*).

| Prueba | Resultado |
|---|---|
| Compilar el `.jrxml` | Sin errores |
| 36 productos | 2 páginas; la cabecera de columnas se repite en la segunda |
| Resumen con esos 36 | Total 36 = 22 en stock + 12 stock bajo + 2 sin stock |
| 8 productos con otro título y filtro | 1 página; los parámetros se aplican |
| Lista vacía | Mensaje «No hay productos que mostrar con el filtro indicado» |
| Tipografía | DejaVu Sans incrustada en el PDF; tildes y «ñ» correctas |

La plantilla se probó con JasperReports 6.20.6 y datos de ejemplo; la fuente de datos real queda por conectar.

![Plantilla de stock y reposición](https://github.com/user-attachments/assets/46e1557d-9f5c-458d-9d3e-0489ba4ee9f2)

![Informe generado](https://github.com/user-attachments/assets/5686edab-ec4a-41db-8b39-95fbfd78e362)

![Resumen del informe](https://github.com/user-attachments/assets/98712c56-76b6-4f3f-9e28-19ac5ba9ea38)

Archivos: rama `ElenaSaez` de `stockscan-dii`, carpeta `docs/Sprint4`. Documentación: issue [#101](https://github.com/stockscan-team/stockscan-dii/issues/101).

Esta plantilla es la base de `InformeStockReposicion.jrxml`, que se integró en la aplicación en el apartado 5.3. Los informes descritos en el siguiente apartado son pruebas utilizadas para comprobar fuentes de datos, campos y cálculos.

**Pendiente de incorporar:** captura de la plantilla abierta en Jaspersoft Studio (pestaña *Design*).

### 2.3. Informes de prueba con CSV y JDBC

**Aportación: Álvaro López de San Román.**

**Preparación de CSV**

He preparado datos ficticios con los campos `codigo`, `producto`, `almacen` y `existencias`.

He configurado un adaptador CSV en Jaspersoft Studio y he generado un informe básico mediante el asistente.

Los datos contienen cinco posiciones de producto y almacén. Una de ellas tiene existencias cero.

Archivos de referencia:

- `reports/pruebas/StockScanInformesCSV/InventarioCSV.jrxml`.
- `reports/pruebas/StockScanInformesCSV/InventarioCSV.jrdax`.
- `reports/pruebas/StockScanInformesCSV/datos/inventario_prueba.csv`.

**Prueba inicial con JDBC**

En una fase anterior he preparado una conexión JDBC a una base SQLite de pruebas mediante `org.sqlite.JDBC`.

He comprobado la conexión desde Jaspersoft Studio, la integridad de la base y una consulta con cinco filas y 213 unidades.

Los scripts permiten reproducir los datos. El adaptador local, que contiene rutas del equipo, queda fuera de los archivos que deben versionarse.

Esta prueba corresponde al trabajo inicial con distintas fuentes. Las implementaciones posteriores de filtros, totales y agrupación se han realizado en memoria, sin SQLite.

Archivos de referencia:

- `reports/pruebas/StockScanInformesJDBC/consulta_inventario.sql`.
- `reports/pruebas/StockScanInformesJDBC/datos/datos_prueba.sql`.
- `reports/pruebas/StockScanInformesJDBC/InventarioJDBC.jrxml`.
- `reports/pruebas/StockScanInformesJDBC/InventarioJDBC_StockScan.jrxml`.

**Campos y tipos**

| Campo | Tipo Java | Descripción |
|---|---|---|
| `codigo` | `java.lang.String` | Código del producto. |
| `producto` | `java.lang.String` | Nombre del producto. |
| `almacen` | `java.lang.String` | Nombre del almacén. |
| `existencias` | `java.lang.Integer` | Unidades de la posición. |

He utilizado las expresiones `$F{codigo}`, `$F{producto}`, `$F{almacen}` y `$F{existencias}`.

![Campos del informe](https://github.com/user-attachments/assets/38b2a3ec-63fa-4d4b-8932-4b54dfbc1903)

**Diseño de prueba**

He preparado una variante A4 vertical con colores azules, filas alternas, cantidades alineadas a la derecha y existencias cero destacadas en naranja.

| Banda | Contenido |
|---|---|
| Title | Identidad StockScan y título. |
| Column Header | Encabezados de la tabla. |
| Detail | Una fila por posición producto/almacén. |
| Summary | Unidades, posiciones y posiciones sin existencias. |
| Page Footer | Identificación y número de página. |

Un mismo producto puede aparecer en varios almacenes. Por ello, el número de filas no equivale necesariamente al de productos distintos.

![Diseño del informe de prueba](https://github.com/user-attachments/assets/0dd8cb9e-2b59-4889-b905-c026a1f28c7b)

**Variables de la plantilla de prueba**

| Variable | Tipo | Cálculo |
|---|---|---|
| `TotalUnidades` | `Long` | Suma de unidades. |
| `SinStock` | `Integer` | Suma de las filas con cero unidades. |
| `REPORT_COUNT` | Variable incorporada | Número de registros procesados. |

Expresión de `TotalUnidades`:

```java
$F{existencias} == null ? 0L : $F{existencias}.longValue()
```

Expresión de `SinStock`:

```java
$F{existencias} != null && $F{existencias}.intValue() == 0 ? 1 : 0
```

El pie utiliza:

```java
"Página " + $V{PAGE_NUMBER}
```

**Datos de referencia**

| Código | Producto | Almacén | Unidades |
|---|---|---|---:|
| PR-001 | Tornillos M6 | Principal | 120 |
| PR-002 | Guantes de trabajo | Principal | 35 |
| PR-003 | Cajas de embalaje | Principal | 0 |
| PR-001 | Tornillos M6 | Secundario | 40 |
| PR-004 | Cinta adhesiva | Secundario | 18 |

El resultado esperado es de cinco posiciones, 213 unidades y una posición sin existencias.

### 2.4. Servicio de generación en segundo plano

**Aportación: Álvaro López de San Román.**

He separado la generación del informe de su presentación mediante `ServicioInformeInventario` y `TareaInformeInventario`.

El servicio recibe:

- La plantilla como `InputStream`.
- Los parámetros como `Map<String, Object>`.
- Los registros como `JRDataSource`.

He validado las entradas, compilado la plantilla y rellenado el informe. El resultado es un `JasperPrint`.

He utilizado `SwingWorker` para ejecutar la compilación y el rellenado en `doInBackground()`. En `done()` recojo el resultado o el error para comunicarlo desde el hilo de eventos de Swing.

He definido el cierre del recurso mediante `try-with-resources` en la tarea que abre la plantilla. Si se llama directamente al servicio, el código que abre el flujo es responsable de cerrarlo.

He preparado `EjemploInforme` para comprobar la generación con registros, el caso sin registros y la respuesta de la ventana.

La generación correcta no se comunica cuando se produce un error.

**Archivos de referencia:**

- `StockScanE/src/main/java/com/stockscan/service/ServicioInformeInventario.java`.
- `StockScanE/src/main/java/com/stockscan/service/TareaInformeInventario.java`.
- `StockScanE/src/main/java/com/stockscan/service/EjemploInforme.java`.
- `StockScanE/src/test/java/com/stockscan/service/ServicioInformeInventarioTest.java`.
- `docs/informes/evidencias/pruebas-servicio-inventario.txt`.

### 2.5. Integración de JRViewer y carga de recursos

**Aportación: Ángel Luis Sánchez.**

Para no meter esta lógica dentro de `StockPanel`, he creado un componente reutilizable, `com.stockscan.view.components.VisorInformePanel`.

**Cómo está hecho**

1. **Componente.** Extiende `BasePanel` y usa `BorderLayout`. Muestra un `JLabel` de estado (inicial, carga o error) que se sustituye por `JRViewer` cuando el informe está listo. También tiene un método estático `abrirEnDialogo(...)` para abrirlo en un `JDialog` modal desde cualquier pantalla.
2. **Carga desde el classpath.** `abrirRecursoInforme` normaliza la ruta para que empiece por `/` y abre el flujo con `getResourceAsStream()`. Si el flujo es `null`, lanza `IllegalArgumentException` indicando qué recurso falta. El `InputStream` se cierra con `try-with-resources` y no se usa ninguna ruta de disco.
3. **Compilación y relleno.** Si el recurso es un `.jrxml`, lo compilo en memoria con `JasperCompileManager`; si es un `.jasper`, lo paso directamente a `JasperFillManager`. Acepta un `JRDataSource` (o `JREmptyDataSource` si es `null`) o una `Connection` JDBC, y hago una copia defensiva del mapa de parámetros.
4. **Segundo plano.** La carga se ejecuta en un `SwingWorker<JasperPrint, Void>`. Antes de empezar cancelo cualquier carga anterior y muestro «Generando informe...». En `done()` instalo `new JRViewer(resultado)` con `revalidate()` y `repaint()`, o muestro el error en rojo (`#E74C3C`).

**Pruebas**

He añadido `VisorInformePanelTest` con 3 pruebas JUnit 5, todas superadas:

| Prueba | Comprobación |
|---|---|
| `rechazaRutaVaciaONoExistente` | Rutas vacías o inexistentes lanzan `IllegalArgumentException`. |
| `cargaRecursoDesdeClasspathConGetResourceAsStream` | `getResourceAsStream()` abre un recurso existente del classpath. |
| `integraJRViewerAlMostrarJasperPrint` | En el EDT, `mostrarJasperPrint(...)` integra un `JRViewer` dentro del panel. |

Estas tres pruebas se conservaron tras la migración a Maven (apartado 1.5).

**Evolución durante el sprint**

- En la tarea del gráfico (apartado 5.3) abrí el informe de stock y reposición en una ventana de **JasperViewer** con `AbridorInformeStock`, también en segundo plano.
- En la tarea de empaquetado (apartado 6.3) reuní la carga de plantillas en `PlantillasInforme`, que usa `getResourceAsStream()` y carga directamente los `.jasper` compilados dentro del JAR.

**Aportación: Álvaro López de San Román.**

He preparado los servicios y ejemplos para que puedan recibir la plantilla desde el classpath y devolver el informe generado.

**Archivos de referencia:**

- `StockScanE/src/main/java/com/stockscan/view/components/VisorInformePanel.java`.
- `StockScanE/src/test/java/com/stockscan/view/components/VisorInformePanelTest.java`.

**Documentación:** issue [#104](https://github.com/stockscan-team/stockscan-dii/issues/104).

**Evidencia:** pendiente de añadir captura del informe dentro de `VisorInformePanel` y del resultado de `VisorInformePanelTest`.

---

## 3. Filtrado de informes de inventario

### 3.1. Diseño de los controles

**Aportación: Ángel Luis Sánchez.**

Antes de diseñar el panel revisé lo que ya teníamos. `VisorInformePanel` ya aceptaba un `Map<String, Object>` de parámetros, así que el panel de filtros solo tenía que construir ese mapa. En el esquema de la base de datos no existe proveedor, y las fechas de `movimiento` se guardan en segundos epoch. Además, en el `pom.xml` no hay ninguna librería de calendario, así que usé solo Swing estándar.

**Lista de filtros**

| # | Filtro | Control Swing | Valor por defecto | Notas |
|---|---|---|---|---|
| 1 | Fecha desde | `JSpinner` con `SpinnerDateModel` (`dd/MM/yyyy`) | Día 1 del mes actual | Inicio del periodo. |
| 2 | Fecha hasta | `JSpinner` con `SpinnerDateModel` | Hoy | Fecha de corte. |
| 3 | Almacén | `JComboBox` con «Todos los almacenes» | Todos | Solo almacenes activos. |
| 4 | Ubicación | `JComboBox` con «Todas las ubicaciones» | Todas (deshabilitado) | Se habilita al elegir un almacén. |
| 5 | Categoría | `JComboBox` con «Todas las categorías» | Todas | Ordenadas por nombre. |
| 6 | Proveedor | `JComboBox` con «Todos los proveedores» | Deshabilitado | Pendiente del modelo de datos. |
| 7 | Estado del stock | Tres `JCheckBox`: Normal, Bajo mínimo, Agotado | Las tres marcadas | Casillas para poder combinar estados (bajo + agotado = reposición). |
| 8 | Incluir inactivos | `JCheckBox` | Desmarcada | Coherente con la vista `alertas_stock`. |

Añadí dos botones: **Aplicar** (botón por defecto, valida y genera; se deshabilita mientras se genera) y **Limpiar** (`Alt+L`, restablece los valores sin generar el informe).

El estado se calcula con las existencias totales del almacén: `AGOTADO` si son 0, `BAJO` si son mayores que 0 y menores que el mínimo, y `NORMAL` en el resto.

**Boceto del panel**

El panel va en la parte superior de la pantalla de informes y el visor ocupa el centro:

```
┌─ Filtros del informe de inventario ─────────────────────────────────────────┐
│  Periodo     Desde [ 01/12/2026 ▲▼ ]      Hasta [ 16/12/2026 ▲▼ ]           │
│  Almacén     [ Todos los almacenes      ▼ ]                                 │
│  Ubicación   [ Todas las ubicaciones    ▼ ]   (se habilita al elegir uno)   │
│  Categoría   [ Todas las categorías     ▼ ]                                 │
│  Proveedor   [ Todos los proveedores    ▼ ]   (deshabilitado)               │
│  Estado      [x] Normal   [x] Bajo mínimo   [x] Agotado                     │
│              [ ] Incluir productos inactivos                                │
│  ⚠ La fecha de inicio no puede ser posterior a la fecha de fin.             │
│                                              [ Limpiar ]   [ Aplicar ]      │
└─────────────────────────────────────────────────────────────────────────────┘
┌─ Informe ───────────────────────────────────────────────────────────────────┐
│                VisorInformePanel (JRViewer / mensajes de estado)            │
└─────────────────────────────────────────────────────────────────────────────┘
```

Las etiquetas usan `GridBagLayout` y `setLabelFor(...)` para la accesibilidad. Los errores aparecen en rojo `#E74C3C` y el control con error recibe el foco.

**Validaciones y mensajes**

| # | Regla | Mensaje |
|---|---|---|
| V1 | Fechas informadas | «Indica la fecha de inicio y la fecha de fin.» |
| V2 | Desde ≤ hasta | «La fecha de inicio no puede ser posterior a la fecha de fin.» |
| V3 | Hasta ≤ hoy | «La fecha de fin no puede ser posterior a hoy.» |
| V4 | Periodo máximo de 366 días | «El periodo no puede superar un año. Reduce el rango de fechas.» |
| V5 | Al menos un estado | «Selecciona al menos un estado del stock.» |
| V6 | Ubicación del almacén elegido | «La ubicación seleccionada no pertenece al almacén.» |
| V7 | No se cargan las listas | «No se han podido cargar los filtros. Comprueba la conexión con la base de datos.» |

Si no hay resultados, no se abre el visor y se muestra «No hay productos que cumplan los filtros seleccionados. Prueba a ampliar el periodo o quitar algún filtro.», manteniendo los filtros para que el usuario los ajuste.

**Parámetros para Jasper**

Definí once parámetros en mayúsculas para distinguirlos de los campos: `FECHA_DESDE` y `FECHA_HASTA` (`Date`), `FECHA_DESDE_SEG` y `FECHA_HASTA_SEG` (`Long`, el final es el comienzo del día siguiente, excluido), `ID_ALMACEN`, `ID_UBICACION`, `ID_CATEGORIA` e `ID_PROVEEDOR` (`Integer`, `null` = todos), `ESTADOS_STOCK` (`List<String>`), `INCLUIR_INACTIVOS` (`Boolean`) y `RESUMEN_FILTROS` (`String`, para la cabecera). También dejé propuesta una consulta SQLite parametrizada con `$P{}` y `$X{IN, ...}`, nunca `$P!{}`, para evitar inyección SQL.

Álvaro implementó estos parámetros y el filtrado en memoria a partir de este diseño (apartado 3.2).

**Aportación: Álvaro López de San Román.**

He revisado esta propuesta para preparar los filtros de almacén, ubicación, categoría, estado del stock y productos inactivos. He separado la lógica de los controles Swing para comprobarla sin SQLite. El proveedor queda reservado y las fechas se preparan como parámetros, sin calcular existencias históricas.

**Pendientes del diseño**

- El filtro de proveedor queda deshabilitado hasta que exista en el modelo de datos.
- El boceto está pendiente de aprobación formal por el equipo.

**Documentación:** issue [#106](https://github.com/stockscan-team/stockscan-dii/issues/106) y documento `diseno-filtros-informes.md`.

### 3.2. Parámetros tipados y filtrado en memoria

**Aportación: Álvaro López de San Román.**

**Parámetros tipados**

He creado `FiltrosInventario`:

| Selección | Tipo | Significado |
|---|---|---|
| Almacén | `Integer` | `null` permite todos. |
| Ubicación | `Integer` | `null` permite todas. |
| Categoría | `Integer` | `null` permite todas. |
| Estados | `Set<EstadoStock>` | `null` admite todos los estados. |
| Incluir inactivos | `boolean` | `true` admite activos e inactivos. |
| Fecha desde | `LocalDate` | Inicio del periodo opcional. |
| Fecha hasta | `LocalDate` | Final del periodo opcional. |

He definido los estados `NORMAL`, `BAJO` y `AGOTADO`.

He añadido validaciones para identificadores no positivos, ubicación sin almacén, conjunto de estados vacío o con elementos nulos y periodos incompletos, invertidos o superiores a 366 días.

Un conjunto de estados `null` significa todos los estados; no se rechaza.

Al construir los parámetros compruebo que la fecha final no sea posterior a hoy en la zona horaria indicada.

| Parámetro Jasper | Tipo del valor |
|---|---|
| `ID_ALMACEN` | `Integer` |
| `ID_UBICACION` | `Integer` |
| `ID_CATEGORIA` | `Integer` |
| `ID_PROVEEDOR` | `null`, reservado |
| `ESTADOS_STOCK` | `List<String>` |
| `INCLUIR_INACTIVOS` | `Boolean` |
| `FECHA_DESDE` | `Date` |
| `FECHA_HASTA` | `Date` |
| `FECHA_DESDE_SEG` | `Long` |
| `FECHA_HASTA_SEG` | `Long` |
| `RESUMEN_FILTROS` | `String` |

El inicio temporal es incluido y el final corresponde al comienzo del día siguiente, excluido. Sin periodo, los parámetros de fechas contienen `null`.

**Evidencia: parámetros tipados.**

![Atributos de FiltrosInventario](https://github.com/user-attachments/assets/9dd22fec-3f34-47fd-bed0-1b6e55a3bc9a)

![Mapa de parámetros](https://github.com/user-attachments/assets/9f3d25e9-1b64-4e93-ba61-1e606eaa3949)

**Filtrado**

He creado `RegistroInventario` para representar las filas y `FiltroInventario` para aplicar las selecciones.

El método `filtrar()` recorre la colección, descarta los registros que incumplen alguna condición y devuelve una lista nueva. No modifico los datos originales.

Combino los filtros de tipos distintos mediante AND. Dentro de los estados, admito cualquiera de los seleccionados.

El estado depende de las existencias totales del producto en el almacén:

| Estado | Condición |
|---|---|
| AGOTADO | Total igual a cero. |
| BAJO | Total mayor que cero y menor que el mínimo. |
| NORMAL | Total igual o superior al mínimo. |

Compruebo primero el cero para considerar agotado un producto sin existencias aunque su mínimo sea cero.

El total del almacén se recibe como dato; no se obtiene de consultas o movimientos.

![Condiciones del filtrado](https://github.com/user-attachments/assets/b2f60d2f-4db9-4b2c-908b-c51ab22f2cf1)

![Continuación del filtrado](https://github.com/user-attachments/assets/fd68654d-cc70-4a1a-8c76-ecf57a67b5be)

**Sin filtros y sin coincidencias**

He añadido `sinFiltros()` para admitir todos los identificadores, estados y productos inactivos.

Esta selección es distinta de los valores iniciales del panel, que excluyen inactivos.

Si no hay coincidencias, devuelvo una colección vacía. El ejemplo muestra:

> No hay productos que cumplan los filtros seleccionados.

El mensaje de la pantalla corresponde a la integración de la interfaz.

**Ejemplo de prueba**

| Código | Almacén | Ubicación | Categoría | Unidades | Mínimo | Activo | Estado |
|---|---|---:|---:|---:|---:|---|---|
| PR-001 | Principal | 11 | 1 | 120 | 20 | Sí | NORMAL |
| PR-002 | Principal | 12 | 2 | 5 | 10 | Sí | BAJO |
| PR-003 | Principal | 11 | 2 | 0 | 10 | Sí | AGOTADO |
| PR-004 | Secundario | 21 | 2 | 3 | 10 | Sí | BAJO |
| PR-005 | Principal | 11 | 2 | 2 | 10 | No | BAJO |
| PR-006 | Principal | 12 | 1 | 4 | 10 | Sí | BAJO |

En estos datos, las existencias de la fila coinciden con el total del producto en su almacén.

| Caso ejecutado | Resultado |
|---|---|
| Sin filtros | 6 registros. |
| Principal, categoría 2, BAJO/AGOTADO y activos | PR-002 y PR-003. |
| Almacén 99 | 0 registros. |

He ejecutado el ejemplo con Java 21 y ha terminado con `BUILD SUCCESS`.

![Resultados del ejemplo de filtros](https://github.com/user-attachments/assets/2277f294-646e-46af-83d4-8009e2c08c7d)

**Pruebas automatizadas de desarrollo**

He preparado `FiltroInventarioTest` con 14 pruebas sobre:

- Ausencia de filtros y filtros individuales.
- Combinación de filtros y estados.
- Exclusión de inactivos.
- Ausencia de coincidencias y entrada vacía.
- Conservación de la colección original.
- Estados vacíos y ubicación sin almacén.
- Estado calculado mediante el total del almacén.
- Tipos de parámetros y límite temporal exclusivo.
- Fechas invertidas.

**Resultado numérico de JUnit: pendiente de transcribir desde la ejecución.**

![Pruebas del filtrado](https://github.com/user-attachments/assets/0cd34fea-dcf4-4753-a235-729aa3917e9c)

**Ejemplo de uso para Ángel**

```java
import com.stockscan.service.filtros.*;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.sf.jasperreports.engine.data.JRMapCollectionDataSource;
```

```java
FiltroInventario filtro = new FiltroInventario();

FiltrosInventario seleccion = new FiltrosInventario(
        1, null, 2,
        Set.of(EstadoStock.BAJO, EstadoStock.AGOTADO),
        false, null, null);

Map<String, Object> parametros = seleccion.parametros(
        ZoneId.systemDefault(),
        "Principal · Categoría 2 · Bajo y Agotado");

List<RegistroInventario> resultado = filtro.filtrar(
        EjemploFiltrosInventario.datosPrueba(),
        seleccion);

JRMapCollectionDataSource fuente = new JRMapCollectionDataSource(
        filtro.camposInforme(resultado));
```

He mantenido los campos `codigo`, `producto`, `almacen` y `existencias`.

Antes de cargar el informe, la interfaz debe comprobar si la colección está vacía. Si contiene registros, puede utilizar:

```java
visor.cargarInformeDesdeRecurso(
        "/reports/InventarioPrueba.jrxml",
        parametros,
        fuente);
```

Pasar un mapa de parámetros no filtra automáticamente un `JRDataSource`; por eso aplico el filtrado antes de crearlo.

Las fechas no reconstruyen existencias históricas. Tampoco he modificado la plantilla para mostrar automáticamente el resumen de filtros.

### 3.3. Conexión con el servicio de informes

**Aportación: Ángel Luis Sánchez.**

La lógica de filtrado ya estaba hecha por Álvaro (`FiltrosInventario`, `FiltroInventario` y `RegistroInventario`) y el servicio de informes también (`ServicioInformeInventario` y `TareaInformeInventario`). Faltaba unir las dos partes para que los filtros elegidos llegaran al informe Jasper, como parámetros y como filas filtradas.

**Clase conectora `InformeInventarioFiltrado`**

He creado `StockScanE/src/main/java/com/stockscan/service/filtros/InformeInventarioFiltrado.java`:

| Método | Qué hace |
|---|---|
| `preparar(registros, filtros)` | Valida los filtros, construye los parámetros tipados, filtra los registros, los convierte en campos del informe y devuelve un objeto `Preparacion` con `sinResultados()` y `fuenteDatos()`. |
| `generar(plantilla, registros, filtros)` | Prepara los datos y llama a `ServicioInformeInventario`. No se puede llamar desde el EDT. |
| `crearTarea(...)` | Crea la tarea que genera el informe en segundo plano. Si un filtro no es válido (por ejemplo, una fecha futura), el error salta antes de crear la tarea. |
| `resumen(filtros)` | Texto legible de los filtros aplicados para la cabecera. |
| `AVISO_SIN_RESULTADOS` | Mensaje para cuando ningún registro cumple los filtros. |

Las validaciones se lanzan como `IllegalArgumentException` antes de empezar la generación, para que la interfaz pueda mostrar el mensaje junto a los controles.

**Parámetros en la plantilla**

En `StockScanE/src/main/resources/reports/InventarioPrueba.jrxml` he declarado los 11 parámetros del diseño 3.1 y he añadido a la cabecera una línea que muestra «Filtros: …» (o «sin filtros» si no se aplica ninguno).

**Pruebas**

He creado `InformeInventarioFiltradoTest` con 8 pruebas JUnit 5:

1. Sin filtros se envían todos los registros.
2. Filas y parámetros coinciden con los filtros elegidos.
3. Las fechas se convierten a `Date` y a segundos epoch.
4. Un filtro sin coincidencias se marca como `sinResultados()`.
5. Una fecha de fin futura se rechaza antes de generar.
6. El informe contiene solo las filas filtradas y el resumen en la cabecera.
7. Un informe sin resultados se genera sin errores.
8. La tarea en segundo plano entrega el informe en el EDT.

**Resultado:** `mvn test` con 64 pruebas y 0 fallos (8 nuevas). El cambio se integró en `main` mediante el pull request [#230](https://github.com/stockscan-team/stockscan-sga/pull/230).

**Pendiente**

- El resumen muestra el almacén y la categoría por su identificador; mostrará el nombre cuando el panel tenga los desplegables cargados desde la base de datos.
- El panel visual de filtros (`PanelFiltrosInforme`) del diseño 3.1 todavía no está montado en una pantalla; la conexión está hecha a nivel de servicio y la usé después en el informe con gráfico (apartado 5.3).
- La validación de selecciones vacías corresponde a la verificación del apartado 3.4.

**Documentación:** issue [#108](https://github.com/stockscan-team/stockscan-dii/issues/108).

**Evidencia:** pendiente de añadir captura del resultado de `mvn test` y del informe con la línea «Filtros: …».

### 3.4. Verificación de los filtros

**Aportación: Carmen Monge.**

Las pruebas de los apartados 3.2 y 3.3 son comprobaciones de desarrollo. Aquí se recoge la validación independiente.

**Alcance de la validación**

Se han validado los filtros del informe de inventario implementados por Álvaro (`FiltrosInventario` y `FiltroInventario`, apartado 3.2) y conectados por Ángel (`InformeInventarioFiltrado`, apartado 3.3).

Se han utilizado los seis registros de `EjemploFiltrosInventario`, sin conexión a SQLite:

| Código | Almacén | Ubicación | Categoría | Activo | Estado |
|---|---|---|---|---|---|
| PR-001 | Principal | 11 | 1 | Sí | NORMAL |
| PR-002 | Principal | 12 | 2 | Sí | BAJO |
| PR-003 | Principal | 11 | 2 | Sí | AGOTADO |
| PR-004 | Secundario | 21 | 2 | Sí | BAJO |
| PR-005 | Principal | 11 | 2 | No | BAJO |
| PR-006 | Principal | 12 | 1 | Sí | BAJO |

**Ventana de prueba**

El panel definitivo de filtros todavía no está en la aplicación. Para poder validar los filtros de forma visual se ha creado `EjemploFiltrosInforme`, una ventana con:

- Desplegables de almacén y categoría.
- Casillas de estado: Normal, Bajo mínimo y Agotado.
- Casilla «Incluir inactivos».
- Botones Limpiar y Aplicar.
- El visor `VisorInformePanel`, que muestra el informe filtrado.

Se ha añadido la opción «Almacén sin registros» (identificador 99) para provocar una consulta sin resultados.

**Incidencias detectadas**

| Nº | Prueba | Resultado esperado | Resultado obtenido |
|---|---|---|---|
| I1 | Desmarcar todos los estados en `EjemploAbridorInformeStock` y pulsar «Ver informe» | Mensaje «Selecciona al menos un estado del stock.» | Excepción `IllegalArgumentException` sin capturar. El botón queda deshabilitado y no se puede volver a filtrar. |
| I2 | Aplicar filtros sin coincidencias en `VisorInformePanel` | Aviso «No hay productos que cumplan los filtros seleccionados…» definido en el diseño | Diálogo genérico de JasperReports, que no explica al usuario qué ocurre. |

**Evidencias:** Selección vacía antes de la corrección.

![Mensaje de carga infinito](https://github.com/user-attachments/assets/cd090e8a-0960-456b-a954-82318811035b)

![Excepción mínimo un stock](https://github.com/user-attachments/assets/c0b7a5dd-b419-4d7f-b495-08251e041cf8)

**Evidencia:** Consulta sin resultados antes de la corrección.

![Alerta documento sin páginas](https://github.com/user-attachments/assets/5f594b90-9c06-43bf-95dc-354b63f1ff40)

**Correcciones realizadas**

- I1, selección vacía de estados (`EjemploAbridorInformeStock`): los filtros se crean antes de deshabilitar el botón. Si la selección no es válida, se muestra el mensaje en la ventana y el botón sigue activo, por lo que el usuario puede corregir los filtros y volver a intentarlo.

- I2, aviso sin resultados (`VisorInformePanel`): he añadido el método `mostrarResultado()`. Si el informe no tiene páginas, el visor muestra `AVISO_SIN_RESULTADOS`. Si tiene páginas, abre el `JRViewer` como hasta ahora.

**Pruebas automatizadas**

Se han creado 14 pruebas JUnit 5 repartidas en dos clases.

**ValidacionFiltrosInformeTest (10 pruebas)**

| Comprobación | Prueba |
|---|---|
| Cada estado devuelve solo sus productos | `cadaEstadoDevuelveSoloSusProductos` |
| El informe imprime las mismas filas que devuelve el filtro | `elInformeImprimeLasMismasFilasQueElFiltro` |
| Sin filtros se imprimen los seis registros | `sinFiltrosElInformeImprimeTodosLosRegistros` |
| Las selecciones vacías no restringen | `lasSeleccionesVaciasNoRestringen` |
| Las selecciones incompletas se rechazan con un mensaje claro | `lasSeleccionesIncompletasSeRechazanConUnMensaje` |
| Todos los filtros a la vez devuelven solo la coincidencia | `todosLosFiltrosALaVezDevuelvenSoloLaCoincidencia` |
| 728 combinaciones de filtros sin excepciones | `cualquierCombinacionFuncionaSinExcepciones` |
| Cuatro consultas sin resultados sin excepciones | `lasConsultasSinResultadosNoLanzanExcepciones` |
| Un inventario vacío no provoca errores | `unInventarioVacioNoLanzaExcepciones` |
| Los filtros se modifican y se aplican de nuevo | `losFiltrosSePuedenModificarYAplicarDeNuevo` |

**AvisoFiltrosInformeTest (4 pruebas)**

| Comprobación | Prueba |
|---|---|
| El visor muestra el aviso y permite volver a filtrar | `elVisorMuestraElAvisoYSePuedeVolverAFiltrar` |
| Un informe sin páginas muestra el aviso | `unInformeSinPaginasMuestraElAviso` |
| Sin estados marcados, el informe de stock avisa y no se bloquea | `sinEstadosMarcadosElInformeDeStockAvisaYNoSeBloquea` |
| Sin estados marcados, el informe de inventario avisa y no se bloquea | `sinEstadosMarcadosElInformeDeInventarioAvisaYNoSeBloquea` |

Al ejecutar todas las pruebas en Windows fallaba `lasRutasConMayusculasDistintasNoSeEncuentran`, de `PlantillasInformeTest`. La prueba espera que una ruta con mayúsculas distintas no se encuentre, pero Windows no distingue mayúsculas en los nombres de archivo. No está relacionada con los filtros. Se ha limitado con `@DisabledOnOs` para que se omita en Windows y macOS y se siga ejecutando en GitHub Actions, que usa Linux.

**Resultado en Windows:** 128 pruebas, 0 fallos, 0 errores y 1 omitida (114 anteriores y 14 nuevas).

**Evidencia:** Resultado de las pruebas automatizadas.

![Resultado de las pruebas automatizadas](https://github.com/user-attachments/assets/17d78113-bf0b-4564-b87d-5b4579120788)

**Validación manual**

Se han realizado los casos, seguidos, en `EjemploFiltrosInforme`, sin cerrar la ventana:

| Caso | Filtros aplicados | Resultado observado |
|---|---|---|
| 1 | Ningún filtro, incluidos los inactivos | 6 registros |
| 2 | Limpiar y aplicar los valores por defecto | 5 registros, PR-005 no aparece porque está inactivo |
| 3 | Principal, categoría 2, Bajo mínimo y Agotado | PR-002 y PR-003 |
| 4 | Almacén sin registros | Aviso «No hay productos que cumplan los filtros seleccionados…» |
| 5 | Ningún estado marcado | Mensaje «Selecciona al menos un estado del stock.» |
| 6 | Limpiar y aplicar de nuevo | 5 registros, la ventana sigue funcionando |

**Evidencia:** Informe sin filtros.

![caso1](https://github.com/user-attachments/assets/62ab77d8-920a-4275-9406-2e1629cf68d0)

**Evidencia:** Combinación de filtros.

![caso3](https://github.com/user-attachments/assets/866a776e-dfa2-4000-a9e3-15bb4b6c934f)

**Evidencia:** Aviso de consulta sin resultados.

![caso4](https://github.com/user-attachments/assets/e801de92-8a18-4b35-8e35-7df0dcf7fd17)

**Evidencia:** Selección vacía de estados.

![caso5](https://github.com/user-attachments/assets/2bb48aaf-0cb9-4873-b5cc-5a3bb1e05c5d)

**Resultado de la validación**

| Criterio de aceptación | Resultado | Comprobación |
|---|---|---|
| Los resultados corresponden a los filtros seleccionados | Correcto | Pruebas y caso 3 |
| Sin filtros se muestran todos los registros | Correcto | Pruebas y caso 1 |
| Las selecciones vacías no provocan errores | Correcto tras corregir I1 | Pruebas y caso 5 |
| La combinación de filtros devuelve lo esperado | Correcto | 728 combinaciones y caso 3 |
| Se muestra un aviso cuando no hay resultados | Correcto tras corregir I2 | Pruebas y caso 4 |
| Las consultas sin resultados no provocan excepciones | Correcto | Pruebas y caso 4 |
| La aplicación funciona con cualquier combinación | Correcto | 728 combinaciones y caso 6 |

**Observaciones**

- La validación se ha hecho con datos en memoria y ventanas de prueba. Habrá que repetir los casos manuales cuando el panel definitivo esté integrado en la aplicación.
- Las fechas se validan y llegan al informe, pero no filtran registros. Mientras sea así, la parte «Prueba a ampliar el periodo» del aviso no ayuda al usuario.
- Los valores por defecto del diseño excluyen los productos inactivos. Para ver todos los registros hay que marcar «Incluir inactivos».
- El filtro de proveedor sigue sin efecto porque no existe en el modelo.

**Cambios realizados**

- `VisorInformePanel`: muestra el aviso acordado cuando el informe no tiene resultados.
- `EjemploAbridorInformeStock`: ya no se bloquea al desmarcar todos los estados.
- `EjemploFiltrosInforme`: ventana para validar los filtros de forma manual.
- 14 pruebas JUnit 5 nuevas en `ValidacionFiltrosInformeTest` y `AvisoFiltrosInformeTest`.
- `PlantillasInformeTest`: la prueba de mayúsculas en rutas se omite en Windows y macOS.

**Ejecución en GitHub Actions:** <https://github.com/stockscan-team/stockscan-sga/actions/runs/50169623280>

**Documentación:** issue [#109](https://github.com/stockscan-team/stockscan-dii/issues/109).

---

## 4. Cálculo de totales y recuentos

### 4.1. Implementación de los cálculos

**Aportación: Álvaro López de San Román.**

He implementado los cálculos de productos distintos, unidades y registros utilizando los datos en memoria.

He separado estos conceptos:

- Un producto se identifica por su código.
- Un registro es una fila recibida.
- Las unidades se obtienen sumando las existencias de cada fila.

Un producto en dos almacenes cuenta una vez como producto y dos veces como registro.

Supongo que cada código identifica un único producto. Las filas deben representar posiciones que puedan sumarse sin duplicar existencias. La calculadora no elimina filas repetidas.

**Resultados y parámetros**

He creado `TotalesInventario`:

| Resultado | Tipo | Parámetro Jasper |
|---|---|---|
| `totalProductos` | `int` | `TOTAL_PRODUCTOS`, `Integer` |
| `totalUnidades` | `long` | `TOTAL_UNIDADES`, `Long` |
| `totalRegistros` | `int` | `TOTAL_REGISTROS`, `Integer` |

![Estructura de los totales](https://github.com/user-attachments/assets/d9641487-8544-487d-8f44-c57e12c511cb)

**Método de cálculo**

He creado `CalculadoraInventario.calcular()`.

Recorro la colección una vez:

1. Añado los códigos a un `HashSet`.
2. Sumo `existencias()` utilizando `long`.
3. Incremento el contador de registros.

No sumo `existenciasAlmacen()`, porque podría repetir el total al recibir varias ubicaciones.

Cada llamada empieza desde cero. No modifico la colección y rechazo colecciones o registros `null`.

![Método de cálculo](https://github.com/user-attachments/assets/501a27b8-cd15-4ead-b9a9-26c853ecc7cf)

**Actualización con filtros**

Primero filtro y después calculo:

```java
List<RegistroInventario> seleccionados =
        filtro.filtrar(datos, filtros);

TotalesInventario totales =
        new CalculadoraInventario().calcular(seleccionados);
```

Los cálculos y la fuente del informe deben utilizar la misma colección.

Un registro agotado cuenta como producto y registro, pero aporta cero unidades. Una colección vacía produce los tres resultados a cero.

**Datos de prueba**

He reutilizado los cinco registros de referencia del informe.

| Selección | Productos distintos | Unidades | Registros |
|---|---:|---:|---:|
| Sin filtros | 4 | 213 | 5 |
| Principal | 3 | 155 | 3 |
| Solo agotados | 1 | 0 | 1 |
| Sin coincidencias | 0 | 0 | 0 |

Sumas utilizadas como referencia:

- Completo: 120 + 35 + 0 + 40 + 18 = 213.
- Principal: 120 + 35 + 0 = 155.
- PR-001 en ambos almacenes: 120 + 40 = 160.

**Resultado observado del ejemplo: pendiente de transcribir desde la ejecución.**

![Ejemplo de totales](https://github.com/user-attachments/assets/c92ddc6f-595e-44de-b1ce-ab450ce01ebb)

**Pruebas automatizadas**

He preparado 11 pruebas en `CalculadoraInventarioTest`:

1. Totales completos.
2. Producto presente en dos almacenes.
3. Totales después de filtrar.
4. Producto agotado.
5. Sin coincidencias.
6. Colección vacía.
7. Independencia entre llamadas.
8. Suma superior al máximo de `Integer`.
9. Conservación de los datos.
10. Rechazo de entradas `null`.
11. Nombres, valores y tipos de parámetros.

**Resultado numérico de JUnit: pendiente de transcribir desde la ejecución.**

![Pruebas de totales](https://github.com/user-attachments/assets/03f14255-8588-4741-9da7-b11d28e4220e)

**Uso para la plantilla**

```java
import com.stockscan.service.filtros.*;
import com.stockscan.service.totales.*;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import net.sf.jasperreports.engine.data.JRMapCollectionDataSource;
```

```java
List<RegistroInventario> seleccionados =
        filtro.filtrar(datos, filtros);

TotalesInventario totales =
        new CalculadoraInventario().calcular(seleccionados);

Map<String, Object> parametros = filtros.parametros(
        ZoneId.systemDefault(),
        "Resumen de la selección");

parametros.putAll(totales.parametros());

JRMapCollectionDataSource fuente =
        new JRMapCollectionDataSource(
                filtro.camposInforme(seleccionados));
```

En el ejemplo, `datos` es la colección inicial, `filtros` es la selección y `filtro` es una instancia de `FiltroInventario`.

Las expresiones que puede utilizar Elena son:

- `$P{TOTAL_PRODUCTOS}`.
- `$P{TOTAL_UNIDADES}`.
- `$P{TOTAL_REGISTROS}`.

Son resultados finales y no deben sumarse de nuevo por fila.

`REPORT_COUNT` cuenta registros, no productos distintos.

### 4.2. Incorporación a la plantilla

**Aportación: Elena Sáez.**

Antes de tocar la plantilla decidí qué datos aportan algo a quien lee el informe y en qué banda deben ir. Una variable de JasperReports puede contar, sumar o hacer la media, y se puede reiniciar por página, columna o grupo; eso decide dónde se imprime cada una.

| Dato | Cálculo | Banda | Reinicio |
|---|---|---|---|
| Total de productos | Contar filas | Resumen final | Nunca |
| Productos por estado (en stock, stock bajo, sin stock) | Contar según el estado | Resumen final | Nunca |
| Unidades totales en el almacén | Sumar el stock | Resumen final | Nunca |
| Productos en esta página | Contar filas | Pie de página | En cada página |

He añadido las unidades totales al resumen y el contador «Productos en esta página: N» al pie, que se pone a cero en cada página.

He comparado los números del informe con un cálculo hecho aparte, con los mismos 36 productos de ejemplo:

| Dato | Informe | Cálculo aparte |
|---|---|---|
| Total de productos | 36 | 36 |
| En stock / Stock bajo / Sin stock | 22 / 12 / 2 | 22 / 12 / 2 |
| Unidades totales | 1950 | 1950 |
| Productos en la página 1 | 21 | 21 |
| Productos en la página 2 | 15 | 15 |

Coinciden todos, y 21 + 15 suman los 36 del total. El recuento de productos se ajustó después para los que están en varios almacenes (apartado 4.3).

![Pie de página con el contador](https://github.com/user-attachments/assets/b34934b2-a078-4a7a-8b56-284374e34688)

![Resumen con las unidades totales](https://github.com/user-attachments/assets/3bf3b183-6dfa-4ef7-ab87-9ebd99368644)

Documentación: issue [#112](https://github.com/stockscan-team/stockscan-dii/issues/112).

Estos recuentos se calculan como variables dentro de la plantilla de stock y reposición, que es la que se integró en la aplicación como `InformeStockReposicion.jrxml` (apartado 5.3). Los parámetros `TOTAL_PRODUCTOS`, `TOTAL_UNIDADES` y `TOTAL_REGISTROS` del apartado 4.1 todavía no se utilizan en ninguna de las plantillas del repositorio.

### 4.3. Verificación independiente

**Aportación: Carmen Monge.**

Las sumas del apartado 4.1 sirven como referencia de desarrollo. Aquí se recoge la comprobación independiente.

**Objetivo**

Se ha comprobado que los totales y recuentos del informe de stock coinciden con los datos originales. Para ello se han calculado los resultados a mano y se han comparado con los números que imprime `InformeStockReposicion.jrxml`.

**Criterio de recuento**

| Dato | Qué cuenta |
|---|---|
| Total de productos | Códigos distintos. Un producto en dos almacenes cuenta una vez. |
| Registros | Filas del informe: una por cada producto y almacén. |
| Unidades | Suma de las existencias de todas las filas. |

Cuando ningún producto se repite, el número de productos y el de registros coinciden.

**Datos originales y cálculos manuales**

**Conjunto A: 5 registros en dos almacenes (`EjemploTotalesInventario`)**

| Código | Producto | Almacén | Categoría | Unidades | Estado |
|---|---|---|---|---|---|
| PR-001 | Tornillos M6 | Principal | 1 | 120 | En stock |
| PR-002 | Guantes | Principal | 2 | 35 | En stock |
| PR-003 | Cajas | Principal | 2 | 0 | Sin stock |
| PR-001 | Tornillos M6 | Secundario | 1 | 40 | En stock |
| PR-004 | Cinta | Secundario | 2 | 18 | En stock |

- **Registros:** 5.
- **Productos distintos:** PR-001, PR-002, PR-003 y PR-004 = **4**.
- **Unidades:** 120 + 35 + 0 + 40 + 18 = **213**.

**Conjunto B: 8 productos en un almacén (`EjemploInformeStockReposicion.datosPrueba()`)**

- **Productos y registros:** de ART-001 a ART-008 = **8**.
- **Unidades:** 240 + 18 + 0 + 12 + 35 + 4 + 90 + 0 = **399**.

**Conjunto C: 40 productos en varias páginas (`EjemploInformeStockReposicion.datosVariasPaginas()`)**

- **Productos y registros:** de ART-001 a ART-040 = **40**.
- **25 productos con existencias de 51 a 75:** 25 × (51 + 75) / 2 = 1575.
- **10 productos con existencias de 1 a 10:** 10 × (1 + 10) / 2 = 55.
- **5 productos sin existencias:** 0.
- **Unidades:** 1575 + 55 + 0 = **1630**.

**Primer contraste con el informe**

Se ha generado el informe con los tres conjuntos, sin filtros, y he comparado los números impresos con mis cálculos.

| Conjunto | Dato | Cálculo manual | Informe | ¿Coincide? |
|---|---|---|---|---|
| A | Total de productos | 4 | 5 | **No** |
| A | Unidades | 213 | 213 | Sí |
| B | Total de productos | 8 | 8 | Sí |
| B | Unidades | 399 | 399 | Sí |
| C | Total de productos | 40 | 40 | Sí |
| C | Unidades | 1630 | 1630 | Sí |

**Discrepancia detectada**

El informe contaba dos veces PR-001 porque está en el almacén Principal y en el Secundario.

- **Causa:** la plantilla mostraba «Total productos» con `$V{REPORT_COUNT}`, que cuenta filas y no productos distintos. El pie «Productos en esta página» tenía el mismo problema con `$V{PAGE_COUNT}`.
- **Por qué no se había visto:** la calculadora de Álvaro (apartado 4.1) sí devuelve 4, pero la plantilla no usa ese resultado. Las pruebas del informe de stock solo usaban conjuntos sin productos repetidos.
- **Alcance:** solo afecta al recuento de productos. Las unidades eran correctas.

**Evidencia:** La prueba esperaba 4 productos y el informe imprimía 5.

![error unProductoEnDosAlmacenesSeCuentaUnaVez](https://github.com/user-attachments/assets/192844bc-d935-4fb4-ac0b-4bef42716dd7)

**Evidencia:** Informe del conjunto A antes de la corrección.

![informe A](https://github.com/user-attachments/assets/0ffdcde6-a021-4721-bd34-f2776fac9810)

**Corrección**

Se ha corregido `InformeStockReposicion.jrxml`:

| Elemento | Antes | Ahora |
|---|---|---|
| Total productos | `REPORT_COUNT` | Variable `PRODUCTOS_DISTINTOS` |
| Productos en esta página | `PAGE_COUNT` | Variable `PRODUCTOS_PAGINA`, que se reinicia en cada página |
| Registros producto / almacén | No se mostraba | `REPORT_COUNT` |

Las dos variables usan `DistinctCount` sobre el código del producto:

```xml
<variable name="PRODUCTOS_DISTINTOS" class="java.lang.Integer" calculation="DistinctCount">
	<variableExpression><![CDATA[$F{codigo}]]></variableExpression>
	<initialValueExpression><![CDATA[0]]></initialValueExpression>
</variable>
```

Se ha añadido la línea de registros porque los recuadros «En stock», «Stock bajo» y «Sin stock» cuentan filas: un mismo producto puede tener existencias en un almacén y estar agotado en otro. Por eso la suma de los tres estados coincide con los registros y no siempre con el total de productos.

**Verificación después de la corrección**

Se ha repetido la comparación con el informe corregido, sin filtros y con distintos filtros. En cada caso he calculado primero el resultado a mano.

| Conjunto | Filtro | Suma manual de unidades | Productos (manual / informe) | Unidades (manual / informe) | Registros (manual / informe) |
|---|---|---|---|---|---|
| A | Sin filtros | 120 + 35 + 0 + 40 + 18 | 4 / 4 | 213 / 213 | 5 / 5 |
| A | Almacén Principal | 120 + 35 + 0 | 3 / 3 | 155 / 155 | 3 / 3 |
| A | Almacén Secundario | 40 + 18 | 2 / 2 | 58 / 58 | 2 / 2 |
| A | Categoría 1 | 120 + 40 | 1 / 1 | 160 / 160 | 2 / 2 |
| A | Categoría 2 | 35 + 0 + 18 | 3 / 3 | 53 / 53 | 3 / 3 |
| B | Sin filtros | 240 + 18 + 0 + 12 + 35 + 4 + 90 + 0 | 8 / 8 | 399 / 399 | 8 / 8 |
| B | Stock bajo y sin stock | 18 + 0 + 4 + 0 | 4 / 4 | 22 / 22 | 4 / 4 |
| C | Sin filtros | 1575 + 55 + 0 | 40 / 40 | 1630 / 1630 | 40 / 40 |

Todos los resultados coinciden. También se ha comprobado que:

- Los totales cambian al aplicar un filtro y vuelven a 4, 213 y 5 al quitarlo, sin acumularse.
- Si ningún registro cumple el filtro, la aplicación muestra un aviso y no abre un informe con totales.

**Evidencia:** Conjunto A sin filtros con 4 productos, 213 unidades y 5 registros.

![conjunto A, Sin filtros](https://github.com/user-attachments/assets/2be65944-cdd1-43be-93d0-9f610c549483)

**Evidencia:** Conjunto A con el filtro Almacén Principal con 3 productos, 155 unidades y 3 registros.

![conjunto A, Almacén Principal](https://github.com/user-attachments/assets/9b0b9fa9-250f-4261-9f41-69cea1b44968)

**Evidencia:** Aviso cuando no hay coincidencias.

![conjunto A, Sin coincidencias](https://github.com/user-attachments/assets/3a5149ba-c70a-4b60-84b0-c58f7b4b7b8c)

**Pruebas automatizadas**

Se ha creado `VerificacionTotalesInformeTest` con 10 pruebas. Generan el informe real, leen los números impresos y los comparan con los valores calculados a mano:

1. Un producto en dos almacenes se cuenta una vez.
2. Los totales coinciden con otros conjuntos de datos.
3. Filtro por almacén.
4. Filtro por categoría.
5. Filtro por estado del stock.
6. Los productos inactivos solo suman si se incluyen.
7. Al cambiar de filtro no se acumulan los totales.
8. Sin coincidencias no se imprimen totales.
9. El resumen indica el número de registros.
10. El pie cuenta los productos distintos de cada página.

| Momento | Resultado de las 10 pruebas |
|---|---|
| Antes de la corrección | 5 correctas y 5 fallidas |
| Después de la corrección | 10 correctas |

Se han ejecutado además todas las pruebas de la aplicación para comprobar que el cambio no afecta al resto del proyecto: 138 pruebas, sin fallos ni errores, con 1 omitida porque solo se ejecuta en Linux.

Al ejecutarlas el 18 de diciembre falló `rechazaFiltrosNoValidosAntesDeGenerar`, una prueba anterior a la verificación de los cálculos. Calculaba la fecha «futura» a partir de un reloj fijo del 17 de diciembre, por lo que al día siguiente esa fecha ya no era futura. Se ha cambiado `LocalDate.now(RELOJ)` por `LocalDate.now(ZONA)` para que use la fecha real. El error estaba en la prueba, no en la aplicación.

Además se ha creado `PruebaTotalesInforme`, una ventana de prueba para abrir el informe eligiendo el conjunto de datos y el filtro.

**Evidencia:** Resultado de las pruebas.

![Test SUCCESS](https://github.com/user-attachments/assets/3204fa6d-956b-4bee-b6ae-813d580b9621)

**Conclusión**

Se ha detectado y corregido una discrepancia en el recuento de productos. Después de la corrección, los totales y recuentos del informe coinciden con los datos originales en todos los casos comprobados.

Dos aspectos que conviene tener en cuenta al leer el informe:

- Los estados y el gráfico «Productos por estado» cuentan registros de producto y almacén.
- Si un producto aparece en dos páginas, cuenta una vez en el pie de cada una. La suma de los pies puede ser mayor que el total de productos.

La verificación se ha hecho con datos de prueba en memoria. Habrá que repetirla cuando el informe se conecte a SQLite.

**Ejecución en GitHub Actions:** <https://github.com/stockscan-team/stockscan-sga/actions/runs/50191982222>

**Documentación:** issue [#113](https://github.com/stockscan-team/stockscan-dii/issues/113).

---

## 5. Gráficos estadísticos

### 5.1. Preparación de los datos agrupados

**Aportación: Álvaro López de San Román.**

He preparado los datos agrupados por almacén para representar la distribución de existencias.

**Estructura**

He creado `DatoGraficoAlmacen`:

| Campo | Tipo Java | Tipo en el mapa |
|---|---|---|
| `idAlmacen` | `Integer` | `Integer` |
| `almacen` | `String` | `String` |
| `totalUnidades` | `long` | `Long` |

`camposInforme()` convierte el resultado en un mapa con estos nombres.

![Datos agrupados](https://github.com/user-attachments/assets/03cfe840-c37a-4c63-b570-894e3f66a8a6)

**Agrupación**

He implementado `AgrupadorInventario.agruparPorAlmacen()` utilizando un mapa cuya clave es el identificador del almacén.

Sumo `existencias()` mediante `long`. No sumo `existenciasAlmacen()`, para evitar repetir el total cuando hay varias ubicaciones.

Dos almacenes con el mismo nombre permanecen separados si tienen identificadores distintos.

Si recibo nombres distintos para un mismo identificador, rechazo los datos mediante una excepción.

Ordeno por nombre y, en caso de empate, por identificador. No modifico la colección original y cada llamada utiliza un mapa nuevo.

La agrupación suma las filas recibidas; no elimina duplicados.

![Agrupación y ordenación](https://github.com/user-attachments/assets/caca6d74-4285-45b9-a26c-8a4717ce9323)

**Filtros, ceros y ausencia de resultados**

He aplicado los filtros antes de agrupar.

La agrupación debe recibir la misma colección que utiliza el informe.

Mantengo un grupo con cero unidades si existen registros seleccionados de ese almacén. Si no hay registros, devuelvo una colección vacía y no creo grupos ficticios.

**Ejemplo**

He preparado `EjemploGraficoInventario` reutilizando los datos de `EjemploTotalesInventario`.

| Selección | Grupos esperados | Suma |
|---|---|---:|
| Sin filtros | Principal: 155; Secundario: 58 | 213 |
| Principal | Principal: 155 | 155 |
| Solo agotados | Principal: 0 | 0 |
| Sin coincidencias | Colección vacía | 0 |

Las sumas de referencia son:

- Principal: 120 + 35 + 0 = 155.
- Secundario: 40 + 18 = 58.
- Total: 155 + 58 = 213.

**Resultado observado del ejemplo: pendiente de transcribir desde la ejecución.**

![Ejemplo de agrupación](https://github.com/user-attachments/assets/5d1c1ea7-c4f6-4301-a9a6-92ada912f822)

**Pruebas automatizadas**

He preparado 14 pruebas en `AgrupadorInventarioTest`:

1. Agrupación y suma.
2. Coincidencia con el total del inventario.
3. Agrupación después de filtrar.
4. Grupo con cero unidades.
5. Sin coincidencias.
6. Entrada vacía.
7. Orden estable.
8. Almacenes distintos con el mismo nombre.
9. Nombres contradictorios para un identificador.
10. Suma superior al máximo de `Integer`.
11. Conservación de los datos.
12. Independencia entre llamadas.
13. Nombres, valores y tipos de campos.
14. Rechazo de entradas `null`.

**Resultado numérico de JUnit: pendiente de transcribir desde la ejecución.**

![Pruebas de agrupación](https://github.com/user-attachments/assets/ef52edb2-c42f-4c5c-bc0a-b1967a41ca50)

**Ejemplo de uso para Elena**

```java
import com.stockscan.service.filtros.*;
import com.stockscan.service.graficos.*;
import com.stockscan.service.totales.EjemploTotalesInventario;
import java.util.List;
import net.sf.jasperreports.engine.data.JRMapCollectionDataSource;
```

```java
List<RegistroInventario> datos =
        EjemploTotalesInventario.datosPrueba();

FiltrosInventario seleccion =
        FiltrosInventario.sinFiltros();

List<RegistroInventario> filtrados =
        new FiltroInventario().filtrar(datos, seleccion);

AgrupadorInventario agrupador = new AgrupadorInventario();

List<DatoGraficoAlmacen> grupos =
        agrupador.agruparPorAlmacen(filtrados);

JRMapCollectionDataSource fuenteGrafico =
        new JRMapCollectionDataSource(
                agrupador.camposInforme(grupos));
```

Campos del dataset del gráfico:

```xml
<field name="idAlmacen" class="java.lang.Integer"/>
<field name="almacen" class="java.lang.String"/>
<field name="totalUnidades" class="java.lang.Long"/>
```

El almacén sirve como etiqueta y `totalUnidades` como valor.

Si existen nombres repetidos, la categoría debe distinguir también el identificador: por ejemplo, “Central (1)” y “Central (2)”.

La fuente del gráfico se prepara por separado y debe conectarse al dataset correspondiente. No sustituye automáticamente la fuente de productos.

Debe crearse una fuente nueva para cada generación.

### 5.2. Diseño del gráfico

**Aportación: Elena Sáez.**

He elegido un gráfico circular, «Productos por estado», que reparte los productos del informe entre *En stock*, *Stock bajo* y *Sin stock*.

- Son solo tres categorías y lo que interesa es qué parte del total es cada una, que es lo que enseña un circular de un vistazo.
- Los datos son las mismas variables que usan los recuadros del resumen, así que el gráfico y los números no pueden contradecirse.
- Va en la banda del resumen, a la derecha de los recuadros, con los colores de estado del proyecto (verde, ámbar y rojo). Cada porción lleva nombre, cantidad y porcentaje, y hay leyenda para no depender solo del color.

JasperReports no dibuja los gráficos él mismo: usa la librería JFreeChart, por eso el gráfico tiene su propio conjunto de datos.

**Un problema por el camino**

La primera ejecución dio el error «Key En stock is duplicated in pie dataset»: el gráfico añadía una porción por cada fila. Lo arreglé indicando que el conjunto de datos se incrementa una sola vez, al final del informe, y que el gráfico se evalúa también al final.

| Prueba | Recuadros | Gráfico |
|---|---|---|
| 36 productos | 22 / 12 / 2 | 61 % / 33 % / 6 % |
| 8 productos | 4 / 2 / 2 | 50 % / 25 % / 25 % |

Con la lista vacía sigue saliendo solo el mensaje de «sin datos».

![Gráfico circular en el resumen](https://github.com/user-attachments/assets/e0114500-ad7f-4b3d-a140-5c7b175701f3)

![Comprobación del gráfico](https://github.com/user-attachments/assets/dfe649e1-8987-48fd-b14b-ba5dc9252d95)

Documentación: issue [#115](https://github.com/stockscan-team/stockscan-dii/issues/115).

Este gráfico es el que se integró en la aplicación en el apartado 5.3. La agrupación por almacén del apartado 5.1 está preparada, pero ningún gráfico la utiliza todavía.

### 5.3. Integración de la visualización

**Aportación: Ángel Luis Sánchez.**

En esta tarea he conectado el «Informe de stock y reposición» con la aplicación para que se abra en **JasperViewer**, con el gráfico circular «Productos por estado» que diseñó Elena (apartado 5.2) y el bloque de resumen. He partido de los filtros que conecté en el apartado 3.3 y de la forma en que Álvaro organizó la agrupación en el 5.1, y he seguido trabajando con datos en memoria, sin SQLite.

**Cómo lo he organizado**

Para que el código se pareciera al resto del proyecto, he seguido la misma estructura que usó Álvaro: una clase que prepara los datos, un `record` con el resultado, un ejemplo para probarlo a mano y sus pruebas.

| Clase | Responsabilidad |
|---|---|
| `AgrupadorEstadoStock` | Cuenta cuántos productos hay en cada estado y prepara las filas del informe. |
| `ResumenEstadoStock` | Guarda los contadores: total, en stock, stock bajo, sin stock y unidades. |
| `InformeStockReposicion` | Aplica los filtros, prepara los parámetros y rellena la plantilla. |
| `AbridorInformeStock` | Parte de la interfaz: genera el informe sin bloquear la ventana y abre JasperViewer. |

La plantilla es `InformeStockReposicion.jrxml` y se carga desde el classpath con `getResourceAsStream()`.

![E01: clases nuevas en el proyecto](https://github.com/user-attachments/assets/ab7f2308-ec3c-4132-ace9-77efcdef26eb)

**La plantilla y el gráfico**

He montado la plantilla siguiendo el diseño de Elena, en A4 apaisado: cabecera con quién lo genera, la fecha y el filtro aplicado; tabla con la columna de estado coloreada; y al final el resumen con los recuadros a la izquierda y el gráfico a la derecha. En el pie de cada página se ve cuántos productos hay en esa página y «Página X de Y».

Del diseño solo he cambiado una cosa: donde Elena tenía «Categoría» y «Ubicación» he puesto «Almacén», porque nuestros registros solo guardan el número de la categoría y de la ubicación, no su nombre, y un número suelto no le dice nada a quien lee el informe. Cuando tengamos los nombres desde SQLite se pueden añadir sin tocar lo demás.

Como Elena ya se había encontrado el error «Key En stock is duplicated in pie dataset», configuré desde el principio que el gráfico se rellene una sola vez, al final del informe. Además, puse las tres porciones siempre en el mismo orden para que cada estado tenga siempre su color: verde para *En stock*, naranja para *Stock bajo* y rojo para *Sin stock*. Los recuadros del resumen y el gráfico salen de los mismos contadores, así que no pueden dar cifras distintas.

![E02: el pieChart dentro de la plantilla](https://github.com/user-attachments/assets/fa74350a-50fa-4df5-ab48-362d25e37bbf)

**Conexión con los filtros**

El informe usa exactamente los productos que quedan después de aplicar los filtros. Primero compruebo que los filtros sean válidos, después los aplico, cuento los estados y, por último, relleno la plantilla con `JasperFillManager`. El texto del filtro de la cabecera es el mismo que ya generaba `InformeInventarioFiltrado`, así que los dos informes lo muestran igual.

**Abrir el informe sin congelar la aplicación**

Esto era lo que más me preocupaba, porque generar un informe con gráfico tarda un poco. Al pulsar el botón, primero miro si los filtros son correctos y si hay algún producto que mostrar. Si no hay resultados, aparece un aviso y no se abre ningún informe vacío. Si todo está bien, el informe se genera en segundo plano con un `SwingWorker` y, cuando termina, se abre el visor desde el hilo de la interfaz:

```java
JasperViewer.viewReport(jasperPrint, false);
```

El `false` es importante: sin él, al cerrar el visor se cerraría toda la aplicación. JasperViewer ya trae los botones de imprimir y guardar, y al guardar se puede elegir PDF.

Para usarlo desde cualquier pantalla basta con esto:

```java
AbridorInformeStock abridor = new AbridorInformeStock(this);

btnInforme.addActionListener(e -> {
    btnInforme.setEnabled(false);
    abridor.abrir(registros, filtros, "Responsable de almacén",
            () -> btnInforme.setEnabled(true));
});
```

El último bloque vuelve a activar el botón cuando termina, tanto si se ha abierto el informe como si no.

![E03: JasperViewer abierto desde la ventana de ejemplo](https://github.com/user-attachments/assets/49d5c6d6-94db-467c-99b3-6dbd966ea973)

**Comprobación con datos de prueba**

He usado los mismos 8 productos de la captura de Elena: 4 en stock, 2 con stock bajo, 2 sin stock y 399 unidades (240 + 18 + 0 + 12 + 35 + 4 + 90 + 0). El gráfico marca 50 %, 25 % y 25 %, igual que el suyo.

| Caso | Resultado |
|---|---|
| 8 productos sin filtro | 4 / 2 / 2 y 399 unidades; gráfico al 50 % / 25 % / 25 %. |
| Solo stock bajo y sin stock | 4 productos; gráfico al 50 % y la porción «En stock» a 0, visible a propósito para que la leyenda y los colores no cambien. |
| 40 productos | 3 páginas; resumen y gráfico solo en la última. |
| Ningún producto cumple el filtro | Aparece el aviso y no se abre nada. |

Con 40 productos me di cuenta de que el gráfico redondea 62,5 % a 62 % y 12,5 % a 12 %, así que ajusté mi cálculo para que redondeara igual y las pruebas compararan lo mismo que se ve.

![E04: informe con 8 productos](https://github.com/user-attachments/assets/72ac6de7-694d-443e-b0e7-7c5fd502ff22)

![E05: informe filtrado por stock bajo y sin stock](https://github.com/user-attachments/assets/ea3c5510-ab0d-46ee-b75c-092b598176ab)

![E06: informe de 40 productos, primera página](https://github.com/user-attachments/assets/953e8801-ca23-41f6-955e-74e6bbcaa5e3)

![E06: informe de 40 productos, última página con el resumen](https://github.com/user-attachments/assets/4ca69b60-29ba-469c-b4f4-79694ff2a128)

**Pruebas automatizadas**

He añadido 28 pruebas en `AgrupadorEstadoStockTest`, `InformeStockReposicionTest` y `AbridorInformeStockTest`. Comprueban que los contadores coinciden con las filas, que los porcentajes son los del gráfico, que la plantilla tiene el gráfico con sus tres colores, que el resumen solo sale en la última página, que el informe se puede guardar en PDF y que nunca se genera en el hilo de la interfaz.

Para probar la apertura del visor sin pantalla, sustituí JasperViewer por un visor de prueba que solo apunta lo que habría mostrado. Así compruebo que la ventana sigue respondiendo mientras se genera el informe y que el visor se abre en el hilo correcto.

Al ejecutar `mvn test` pasan las 99 pruebas del proyecto sin fallos. Solo se omite una, de una tarea anterior, porque necesita pantalla.

![E07: resultado de mvn test](https://github.com/user-attachments/assets/c8d91dba-661c-4c15-986f-ef0f8965ce98)

El cambio se integró en `main` mediante el pull request [#236](https://github.com/stockscan-team/stockscan-sga/pull/236).

**Pendiente:** el botón que abre el informe está probado desde la ventana de ejemplo (`EjemploAbridorInformeStock`); falta colocarlo en la pantalla definitiva de la aplicación y alimentarlo con datos reales de SQLite.

**Documentación:** issue [#116](https://github.com/stockscan-team/stockscan-dii/issues/116).

### 5.4. Verificación del gráfico

**Aportación: Carmen Monge.**

**Objetivo**

En esta tarea se comprueba el gráfico circular «Productos por estado» del informe de stock y reposición, diseñado por Elena (apartado 5.2) e integrado en la aplicación por Ángel (apartado 5.3). Se revisará que los valores sean correctos, que se lea bien, que respete los colores de StockScan y que no falle cuando no hay resultados.

**Método de comprobación**

La verificación se realizará de dos formas:

- **A mano:** abriendo el informe en JasperViewer con `PruebaTotalesInforme`, la ventana preparada para verificar los totales (apartado 4.3), y comparando el gráfico con los datos originales.
- **Con pruebas automatizadas:** la clase `VerificacionGraficoInformeTest` genera el informe y lee los datos del gráfico ya creado, no solo los recuadros del resumen.

Para no dar por buenos los cálculos del propio informe, se ha contado antes a mano los registros de cada estado.

| Conjunto | Contenido |
|---|---|
| A | 5 registros repartidos en dos almacenes |
| B | 8 productos |
| C | 40 productos, en varias páginas |

**Valores coincidentes con datos originales**

He contado los registros de cada conjunto y los he comparado con los recuadros del resumen y con el gráfico:

| Conjunto | Recuento a mano (en stock / bajo / sin stock) | Recuadros | Gráfico |
|---|---|---|---|
| A | 4 / 0 / 1 | 4 / 0 / 1 | 80 % / 0 % / 20 % |
| B | 4 / 2 / 2 | 4 / 2 / 2 | 50 % / 25 % / 25 % |
| C | 25 / 10 / 5 | 25 / 10 / 5 | 62 % / 25 % / 12 % |

Las cantidades coinciden en los tres casos. En el conjunto C los porcentajes suman 99 % y no 100 %, porque el gráfico los muestra sin decimales: 62,5 % aparece como 62 % y 12,5 % como 12 %. Es solo el redondeo y las cantidades suman 40.

**Evidencia:** conjunto A sin filtros.

![caso A sin filtro](https://github.com/user-attachments/assets/e200bf49-b0c8-4599-b2ba-098f2f4cac89)

**Evidencia:** conjunto B sin filtros.

![caso B sin filtro](https://github.com/user-attachments/assets/4de7f725-66d2-42b5-9c1d-1b47bf525bf2)

**Evidencia:** conjunto C, última página.

![caso C sin filtro](https://github.com/user-attachments/assets/a5baffcc-e1d6-469d-b1a0-78a6d0c8cd27)

**El gráfico se genera a partir de los datos**

Se ha cambiado el filtro en la misma ventana, sin reiniciar el programa, y el gráfico se ha actualizado en cada consulta:

| Conjunto | Filtro | En stock | Stock bajo | Sin stock |
|---|---|---|---|---|
| A | Sin filtros | 4 (80 %) | 0 (0 %) | 1 (20 %) |
| A | Almacén Principal | 2 (67 %) | 0 (0 %) | 1 (33 %) |
| A | Almacén Secundario | 2 (100 %) | 0 (0 %) | 0 (0 %) |
| B | Stock bajo y sin stock | 0 (0 %) | 2 (50 %) | 2 (50 %) |

También lo he probado con un solo producto, cambiando sus existencias de 25 a 5 y a 0 con un mínimo de 20. Pasa de «En stock» a «Stock bajo» y a «Sin stock», así que los valores no están escritos en la plantilla.

Al volver a la consulta sin filtros aparecen otra vez los valores iniciales, por lo que no se acumulan datos entre informes.

**Evidencia:** conjunto A filtrado por Almacén Principal.

![A almacén principal](https://github.com/user-attachments/assets/95be98ad-fc00-4598-950b-c2ef3607624a)

**Evidencia:** conjunto B filtrado por stock bajo y sin stock.

![B con stock bajo o sin stock](https://github.com/user-attachments/assets/de747210-a0b3-4249-ab9a-70c0032b079f)

**Categorías y agrupaciones**

El gráfico tiene siempre tres categorías y en el mismo orden: «En stock», «Stock bajo» y «Sin stock». Se han probado los valores límite con un mínimo de 20 unidades, que es donde más fácil sería clasificar mal un producto:

| Existencias | Estado | ¿Correcto? |
|---|---|---|
| 0 | Sin stock | Sí |
| 1 | Stock bajo | Sí |
| 19 | Stock bajo | Sí |
| 20 | En stock | Sí |
| 21 | En stock | Sí |

Cada registro se cuenta una sola vez y la suma de las tres categorías coincide con el número de registros del informe.

**Legibilidad**

| Elemento | Qué he comprobado | Resultado |
|---|---|---|
| Título | «Productos por estado», DejaVu Sans negrita de 10 pt | Se lee completo |
| Etiquetas | Nombre, cantidad y porcentaje, a 8 pt | No se cortan ni se solapan |
| Leyenda | Los tres estados con su color, a 9 pt | Completa y debajo del gráfico |
| Contraste del texto | Texto `#24364B` sobre blanco | 12,3:1 (el mínimo de WCAG es 4,5:1) |

Las categorías que valen 0 no dibujan porción, pero mantienen su etiqueta y su lugar en la leyenda. Así se ve que el dato es cero y no que falta.

**Evidencia:** detalle del título, las etiquetas y la leyenda.

![Detalle del título, las etiquetas y la leyenda](https://github.com/user-attachments/assets/c0792f5d-7813-462a-a903-ab6f437a1cb2)

**Identidad visual de StockScan**

Se han comparado los colores del gráfico con la paleta del proyecto:

| Estado | Color de StockScan | Color del gráfico | Coincide |
|---|---|---|---|
| En stock | `#27AE60` | `#27AE60` | Sí |
| Stock bajo | `#F39C12` | `#F39C12` | Sí |
| Sin stock | `#E74C3C` | `#E74C3C` | Sí |

Los colores de las porciones son los mismos que los de la leyenda y no cambian al filtrar. La tipografía es DejaVu Sans, igual que en el resto del informe.

El verde y el ámbar tienen poco contraste sobre fondo blanco (2,9:1 y 2,2:1). No impide entender el gráfico, porque cada porción lleva su nombre y su cantidad y no depende solo del color.

**Comportamiento sin resultados**

| Caso | Resultado |
|---|---|
| El filtro no encuentra productos | Aparece un aviso y no se abre JasperViewer |
| La lista de productos está vacía | No se genera ninguna página ni se produce una excepción |
| Nueva consulta con resultados después del aviso | El informe y el gráfico se generan con normalidad |

El aviso que ve el usuario es «No hay productos que cumplan los filtros seleccionados. Prueba a ampliar el periodo o quitar algún filtro.»

No se muestra un gráfico vacío, que podría confundirse con un inventario a cero. El botón vuelve a activarse al cerrar el aviso.

**Evidencia:** aviso sin resultados.

![aviso](https://github.com/user-attachments/assets/da678adb-3e3d-41da-b036-a3e2a1598494)

**Pruebas automatizadas**

Se ha creado `VerificacionGraficoInformeTest` con 9 pruebas:

1. Los valores del gráfico coinciden con los datos originales y con los recuadros.
2. El gráfico cambia con cada filtro y no acumula datos.
3. El gráfico cambia al modificar las existencias.
4. Cada producto se agrupa en su estado, también en los valores límite.
5. Las etiquetas muestran nombre, cantidad y porcentaje.
6. El título, las etiquetas y la leyenda tienen tamaño y contraste suficientes.
7. Los colores son los de StockScan y coinciden con la leyenda.
8. Sin resultados no hay gráfico ni excepciones.
9. Después de una consulta vacía, el gráfico vuelve a generarse.

El porcentaje se escribe «50 %» o «50%» según el idioma del equipo. La prueba acepta las dos formas para que funcione igual en nuestros ordenadores y en GitHub Actions.

Al ejecutar todas las pruebas de `StockScanE` pasan las 147, incluidas estas 9, sin fallos ni errores y con 1 omitida porque solo se ejecuta en Linux.

**Evidencia:** resultado de las pruebas.

![resultado test](https://github.com/user-attachments/assets/d98b38fc-7e30-499f-9222-c386ef7ed99a)

**Observaciones**

1. **El gráfico cuenta registros, no productos distintos.** En el conjunto A, el resumen indica «Total productos: 4» y el gráfico suma 5, porque el producto PR-001 está en dos almacenes. Las dos cifras son correctas, pero el título «Productos por estado» puede confundir. Propongo cambiarlo por «Registros por estado».
2. **El límite de stock bajo no está documentado igual que en el código.** El diseño de la plantilla (apartado 2.2) dice que hay stock bajo cuando las existencias **no superan** el mínimo. El código y la base de datos solo lo consideran cuando son **menores**. Con 20 unidades y un mínimo de 20, el gráfico muestra «En stock». Hay que acordar cuál es la regla correcta.
3. **Los porcentajes no tienen decimales.** Pueden sumar 99 %, y un estado con muy pocos productos puede aparecer como 0 %. La cantidad que hay al lado evita el error de interpretación.

Ninguno de los tres provoca errores al generar el informe.

**Conclusión**

El gráfico representa correctamente los datos de cada consulta, se lee bien, usa los colores de StockScan y gestiona la falta de resultados sin excepciones. Queda pendiente que el equipo decida sobre las observaciones 1 y 2.

**Ejecución en GitHub Actions:** <https://github.com/stockscan-team/stockscan-sga/actions/runs/50205239038>

**Documentación:** issue [#117](https://github.com/stockscan-team/stockscan-dii/issues/117).

---

## 6. Exportación a PDF

### 6.1. Servicio de exportación

**Aportación: Álvaro López de San Román.**

He implementado un servicio que exporta un informe ya generado mediante `JasperExportManager`.

Recibo un `JasperPrint` y una ruta. Exporto ese mismo informe sin consultar datos, aplicar filtros ni recalcular resultados.

También he preparado un ejemplo que muestra el mismo `JasperPrint` en `JasperViewer`.

**Clases**

| Clase | Responsabilidad |
|---|---|
| `ServicioExportacionPdf` | Validar y exportar. |
| `EjemploExportacionPdf` | Generar, exportar y mostrar el informe. |
| `ServicioExportacionPdfTest` | Comprobar la exportación y errores. |

Las clases se encuentran en `com.stockscan.service.pdf`.

**Método**

```java
public Path exportar(JasperPrint informe, Path destino)
        throws JRException, IOException
```

| Elemento | Significado |
|---|---|
| `informe` | Páginas ya generadas. |
| `destino` | Ruta del PDF. |
| Resultado | Ruta devuelta al finalizar correctamente. |
| `JRException` | Error de JasperReports. |
| `IOException` | Error de acceso, escritura, cierre o movimiento. |

El servicio no crea ventanas. Propaga los errores para que el código que lo llama pueda comunicarlos.

**Validaciones**

| Comprobación | Comportamiento |
|---|---|
| Informe `null` | Rechazo la operación. |
| Informe sin páginas | Rechazo la exportación. |
| Destino `null` o extensión incorrecta | Rechazo el destino. |
| Carpeta inexistente | Comunico el problema mediante `IOException`. |
| Archivo existente | Conservo el archivo y rechazo la operación. |

Acepto `.pdf` sin distinguir mayúsculas y minúsculas.

Una página que indique que no hay datos puede exportarse. Es diferente de un informe con cero páginas.

![Validaciones de exportación](https://github.com/user-attachments/assets/640d7f90-e88a-4083-bd44-f240c222e788)

**Escritura y cierre**

He utilizado:

```java
JasperExportManager.exportReportToPdfStream(informe, salida);
```

Creo un temporal en la carpeta de destino. Escribo el PDF, cierro el flujo mediante `try-with-resources` y muevo el temporal al nombre definitivo.

No utilizo la opción de reemplazar archivos existentes.

Devuelvo la ruta únicamente después de completar la exportación y el movimiento.

![Exportación y cierre del flujo](https://github.com/user-attachments/assets/dbf3c08f-146e-42de-88fb-99832e8e0e3c)

**Errores**

Si falla la exportación o el movimiento, intento eliminar el temporal y propago la excepción.

Si también falla la limpieza, añado ese fallo como excepción suprimida para conservar el error original.

En el ejemplo muestro un mensaje explicativo. Solo comunico “PDF exportado correctamente” después de recibir la ruta del servicio.

Como el ejemplo captura las excepciones, `BUILD SUCCESS` no basta para demostrar la exportación. Compruebo también el mensaje y el archivo.

**Conservación del contenido**

Los productos, filtros, totales y gráficos deben estar incorporados al `JasperPrint` antes de exportar.

El servicio no añade elementos que todavía no existan en el informe. La revisión de todos ellos se realizará sobre la plantilla integrada.

**Ejemplo ejecutable**

He utilizado:

- `/reports/InventarioPrueba.jrxml` desde el classpath.
- `EjemploInforme.datosPrueba()`.
- `ServicioInformeInventario`.
- `ServicioExportacionPdf`.

El ejemplo crea `target/exportaciones` y utiliza una marca de tiempo en el nombre.

Muestra confirmación, ruta, número de páginas y tamaño del archivo.

No he escrito rutas absolutas locales en el servicio. La ruta completa se calcula durante la ejecución.

`target` se elimina al ejecutar `clean`; las evidencias deben conservarse fuera de esa carpeta.

**Resultado observado de la ejecución: pendiente de transcribir.**

![Salida del ejemplo de exportación](https://github.com/user-attachments/assets/1706408c-bdcc-4497-bd82-9c2406b5e3b7)

**JasperViewer**

Después de exportar, muestro el mismo `JasperPrint`:

```java
SwingUtilities.invokeLater(() -> {
    JasperViewer ventana = new JasperViewer(informe, false);
    ventana.setTitle("StockScan · Informe de inventario");
    ventana.setLocationRelativeTo(null);
    ventana.setVisible(true);
});
```

Creo la ventana en el hilo de eventos de Swing. En este ejemplo, la generación y la exportación se realizan en `main`, fuera de ese hilo.

El argumento `false` evita solicitar la finalización de toda la aplicación al cerrar el visor.

La ventana muestra el `JasperPrint`; no abre el PDF guardado.

**Evidencia: visualización mediante JasperViewer.**

![Informe en JasperViewer](https://github.com/user-attachments/assets/10321563-c5d5-4ee3-af64-35a9cd78f901)

**Archivo PDF**

La comprobación del archivo requiere abrir el PDF indicado por la consola y revisar páginas, productos, cantidades y caracteres visibles.

Con los datos originales, el resultado esperado es de cinco registros y 213 unidades.

La captura del visor y la del PDF acreditan aspectos diferentes.

**Resultado detallado de la revisión visual: pendiente de registrar.**

![PDF abierto](https://github.com/user-attachments/assets/08aa11d5-5d41-4819-b9ff-1e74f3cff012)

**Pruebas automatizadas**

He preparado siete pruebas:

| Prueba | Comprobación |
|---|---|
| `generaPdfLegibleConTextoYUnidades` | Lectura, texto y datos del PDF. |
| `rechazaInformeNulo` | Informe `null`. |
| `rechazaInformeSinPaginas` | Informe sin páginas. |
| `rechazaDestinoNuloOExtensionIncorrecta` | Destinos inválidos. |
| `noSobrescribeArchivoExistente` | Conservación del archivo anterior. |
| `rechazaCarpetaInexistente` | Carpeta que no existe. |
| `noDejaTemporalesTrasExportar` | Limpieza tras una exportación correcta. |

En la primera prueba leo el PDF con `PdfReader` y extraigo el texto para comprobar:

- `PDF-001`.
- `Piñón áéíóú ñ €`.
- `Principal`.
- La presencia del valor `7`.
- La coincidencia del número de páginas.

Las pruebas utilizan una carpeta temporal gestionada por JUnit.

La extracción del texto no sustituye la revisión visual de tipografías ni la prueba en otro equipo.

**Resultado numérico de JUnit: pendiente de transcribir desde la ejecución.**

![Pruebas de exportación](https://github.com/user-attachments/assets/958d5936-2d20-47a7-8310-08ae42a3b75c)

**Uso desde la aplicación**

```java
Path guardado = new ServicioExportacionPdf()
        .exportar(informeActual, destinoSeleccionado);
```

`informeActual` debe ser el informe mostrado y `destinoSeleccionado` la ruta elegida por el usuario.

Desde un botón Swing, la exportación debe ejecutarse en segundo plano, por ejemplo en `doInBackground()` de un `SwingWorker`.

El resultado o error se recoge en `done()`. Si se cancela la selección del destino, no se llama al servicio.

### 6.2. Controles de exportación

**Aportación: Elena Sáez.**

He hecho un componente nuevo, `ComponenteExportacionStockScan`, con tres elementos en una fila: la etiqueta «Exportar informe:», un desplegable con el formato (PDF, Excel o CSV) y el botón «Exportar».

- **Un desplegable y un botón**, en vez de tres botones, para que añadir otro formato no obligue a cambiar el diseño.
- **Sigue el patrón del resto de componentes**: hereda de `ComponenteStockScan` y avisa con el mismo sistema de notificaciones (`EXPORTAR-PDF`, `EXPORTAR-XLSX` o `EXPORTAR-CSV`).
- **La vista no sabe nada de JasperReports.** Quien genera el fichero es `ExportacionController`, que escucha esos avisos.
- **Accesibilidad:** etiqueta asociada al desplegable, atajo `Alt+E`, nombre y descripción accesibles, y los tres controles se bloquean juntos al deshabilitarlos.

![Componente de exportación](https://github.com/user-attachments/assets/b366c3eb-7a31-4a48-ae24-eddb82f78006)

El controlador rellena la plantilla de stock y reposición y guarda el fichero como `informe_stock_AAAAMMDD_HHMMSS` con la extensión del formato. Si algo falla, no lanza excepciones: guarda el motivo para que la pantalla lo muestre.

**Problemas encontrados**

1. **Carpeta de destino inexistente:** la excepción se escapaba sin controlar. Ahora el controlador comprueba la carpeta antes y guarda un mensaje de error.
2. **Excel y CSV con cabeceras y pies repetidos:** JasperReports exporta a esos formatos con la misma cuadrícula que el PDF. Lo resolví con propiedades en la plantilla que quitan pies y cabeceras repetidas solo en esos dos formatos; el PDF no cambia.

**Pruebas:** 22 pruebas (13 del componente y 9 del controlador), todas superadas. Están escritas con JUnit 5, pero en mi entorno las ejecuté con JUnit 4.13.2 con las mismas comprobaciones, porque no pude descargar JUnit 5.

Archivos: rama `ElenaSaez` de `stockscan-dii`, carpeta `docs/Sprint4`. Documentación: issue [#119](https://github.com/stockscan-team/stockscan-dii/issues/119).

**Pendiente de incorporar:** el componente y el controlador todavía no están en el proyecto StockScanE de `stockscan-sga`. Falta integrarlos en una pantalla, ejecutarlos con JUnit 5 mediante Maven y conectarlos con el `JasperPrint` que se muestra (o con el servicio de exportación del apartado 6.1).

### 6.3. Empaquetado de recursos

**Aportación: Ángel Luis Sánchez.**

**Lo que encontré al revisar el JAR**

Lo primero que hice fue construir el proyecto con `mvn package` y mirar qué había dentro de `StockScanE.jar`. En la carpeta `reports` solo estaban los dos `.jrxml` (`InventarioPrueba.jrxml` e `InformeStockReposicion.jrxml`) y **no había ningún `.jasper`**.

Hasta entonces funcionaba porque `ServicioInformeInventario` compilaba la plantilla con `JasperCompileManager.compileReport()` cada vez que se pedía un informe. Eso tenía tres problemas: cada informe tardaba más de lo necesario, la aplicación dependía del compilador `ecj` en tiempo de ejecución y, si una plantilla tenía un error, no nos enterábamos al compilar el proyecto, sino cuando alguien pulsaba el botón del informe.

![E01: contenido del JAR antes del cambio](https://github.com/user-attachments/assets/23988468-d310-402d-a1ea-281066a4d2ad)

**Compilar las plantillas al construir el proyecto**

He añadido al `pom.xml` una ejecución de `exec-maven-plugin` 3.5.1 en la fase `process-classes`. En ese momento Maven ya ha copiado los recursos a `target/classes/reports`, así que ejecuto una clase pequeña, `CompiladorPlantillas`, que recorre esa carpeta y compila cada `.jrxml` a un `.jasper` con el mismo nombre y en el mismo sitio. Como quedan en `target/classes/reports`, el `maven-jar-plugin` los mete en el JAR sin tocar nada más. Si una plantilla tiene un error, la construcción se para y dice qué archivo es.

Tuve en cuenta NetBeans: al darle a *Run* ejecuta `process-classes` con sus propias propiedades `exec.args` y `exec.mainClass`. Para que no cambiaran la clase ni los argumentos de mi ejecución, los dejé fijados en su configuración, y lo probé lanzando Maven con esas mismas propiedades.

![E02: mvn package compilando las plantillas](https://github.com/user-attachments/assets/ac9a4747-02fe-42d1-92ea-ff7e939dd1ff)

![E03: contenido del JAR después del cambio](https://github.com/user-attachments/assets/eff0e1ff-b5e6-4774-a254-b7688c556742)

**Cargar los `.jasper` con `getResourceAsStream()`**

He creado `PlantillasInforme`, que reúne en un solo sitio las rutas de las plantillas y cómo se abren:

- `abrir(ruta)` usa `getResourceAsStream()` y, si no encuentra la plantilla, da un mensaje que dice cuál falta.
- `cargar(...)` mira los primeros bytes del archivo: si es un `.jasper` lo carga con `JRLoader`; si es un `.jrxml` lo compila. Así no se rompe nada de lo que ya usaba `.jrxml`, como las pruebas de Álvaro o `VisorInformePanel`.
- `ubicacion(ruta)` dice de dónde sale la plantilla, y lo uso para comprobar que se lee desde el JAR.

Después cambié el informe de stock y reposición y los ejemplos para que usen los `.jasper`. En `ServicioInformeInventario` añadí `generarCompilado()`, que recibe la plantilla ya cargada, y el método que ya existía sigue funcionando igual.

También revisé las plantillas por si tenían rutas que no funcionaran fuera de mi equipo (imágenes, subinformes…) y no tienen ninguna. Las fuentes son DejaVu Sans, que vienen en `jasperreports-fonts`, así que también están dentro de la distribución.

**Generar el informe desde el JAR**

Para comprobarlo fuera de NetBeans preparé `EjemploPlantillasEmpaquetadas` y lo ejecuté desde la carpeta descomprimida de `StockScanE-distribucion.zip`:

```bash
java -cp StockScanE.jar com.stockscan.service.plantillas.EjemploPlantillasEmpaquetadas
```

Muestra que cada `.jasper` sale «dentro del JAR», los carga y genera en PDF el informe de inventario y el de stock y reposición en la carpeta `comprobacion-informes`. Para asegurarme de que ya no se compila nada al abrir un informe, quité `ecj` de la carpeta `lib` y lo volví a ejecutar: los dos PDF se generan igual. Antes del cambio eso no habría funcionado.

![E04: ejecución desde la carpeta de la distribución](https://github.com/user-attachments/assets/f20f0640-f7ed-4c38-b796-c99b7f2acc9e)

![E05: PDF de stock y reposición generado desde el JAR](https://github.com/user-attachments/assets/7f145c82-40a1-4e71-be72-a33dc0f87654)

**Pruebas automatizadas**

He añadido 19 pruebas nuevas:

| Clase | Pruebas | Comprobación |
|---|---:|---|
| `PlantillasInformeTest` | 11 | Cada `.jrxml` tiene su `.jasper`, el `.jasper` se carga sin compilar y coincide con su diseño, mensajes cuando falta una plantilla y rutas con mayúsculas distintas (dentro del JAR sí se distinguen, aunque en Windows no). |
| `CompiladorPlantillasTest` | 4 | Compila una carpeta entera, se para si una plantilla tiene errores y dice cuál, y falla si no hay carpeta o plantillas. |
| `PlantillasEmpaquetadasIT` | 4 | Con `mvn verify`, después de crear el JAR: el JAR contiene los `.jasper`, se leen desde dentro y los dos informes se generan y exportan a PDF desde ahí. |

Para la última añadí `maven-failsafe-plugin` 3.5.2, que ejecuta las pruebas `*IT` contra el JAR ya empaquetado en lugar de usar `target/classes`.

Con `mvn verify` pasan las 114 pruebas unitarias (antes había 99) y las 4 de integración. Solo se sigue omitiendo la de una tarea anterior que necesita pantalla.

![E06: resultado de mvn verify](https://github.com/user-attachments/assets/bccf581f-db4c-46f8-b08b-1f845779f59e)

El cambio está en `main` (commit «Compilar las plantillas .jasper al empaquetar y cargarlas desde el JAR»).

**Documentación:** issue [#120](https://github.com/stockscan-team/stockscan-dii/issues/120).

### 6.4. Verificación visual y portabilidad

**Aportación: Carmen Monge.**

**Objetivo**

Se ha verificado el PDF que genera la aplicación a partir del «Informe de stock y reposición». Se ha comprobado el archivo, los filtros, los totales, el gráfico, las tipografías, los caracteres especiales, la carga de recursos desde el JAR y la gestión de errores.

Se ha probado el trabajo ya integrado en `stockscan-sga`: `ServicioExportacionPdf` (Álvaro, apartado 6.1) y las plantillas `.jasper` empaquetadas (Ángel, apartado 6.3).

**Preparación**

Se han añadido tres clases en `src/test/java`, paquete `com.stockscan.service.pdf`:

| Clase | Para qué sirve |
|---|---|
| `PruebaExportacionPdf` | Ventana para elegir datos, filtro y destino, exportar y ver el resultado o el error. |
| `VerificacionExportacionPdfTest` | 10 pruebas sobre el contenido del PDF y los errores. |
| `PortabilidadDistribucionIT` | Descomprime la distribución en otra carpeta y exporta desde un proceso de Java independiente. |

**Exportación a PDF**

Se ha exportado el informe con dos conjuntos de datos y he abierto los archivos guardados:

| Datos | Páginas esperadas | Páginas obtenidas | Se abre sin errores |
|---|---|---|---|
| 8 productos | 1 | 1 | Sí |
| 40 productos | 3 | 3 | Sí |

En el informe de 40 productos se conservan todas las páginas, y el resumen y el gráfico aparecen en la última.

**Evidencia:** Exportación completada desde la ventana de prueba.

![mensaje exportación exitosa](https://github.com/user-attachments/assets/7f491490-d35e-4036-ae3d-c5afac400f4a)

**Evidencias:** PDF abierto en el lector.

![01-ocho.pdf](https://github.com/user-attachments/assets/c9c7d056-9d8e-41f9-a705-cd30b37bdaf2)

![02-cuarenta.pdf](https://github.com/user-attachments/assets/288265f3-d477-454a-8f00-378475a606d1)

**Conservación de los filtros**

| Filtro aplicado | Productos en el PDF | Resultado |
|---|---|---|
| Stock bajo y sin stock | ART-002, ART-003, ART-006 y ART-008 | Correcto |
| Categoría 3 | ART-005 y ART-006 | Correcto |

Los productos que no cumplen el filtro no aparecen, y la cabecera del PDF indica el filtro aplicado.

**Evidencia:** PDF filtrado por stock bajo y sin stock.

![03-reposicion.pdf](https://github.com/user-attachments/assets/1cd1849f-5159-4278-a23a-ff9089f42fc6)

**Totales y gráfico**

Se han comparado los totales del PDF con los calculados a partir de los datos de prueba:

| Caso | Productos | En stock | Stock bajo | Sin stock | Unidades | Resultado |
|---|---|---|---|---|---|---|
| 8 productos, sin filtros | 8 | 4 | 2 | 2 | 399 | Correcto |
| 8 productos, stock bajo y sin stock | 4 | 0 | 2 | 2 | 22 | Correcto |
| 40 productos, sin filtros | 40 | 25 | 10 | 5 | 1630 | Correcto |

El gráfico «Productos por estado» se conserva con su título, etiquetas, leyenda y los tres colores. Sus cantidades coinciden con los recuadros del resumen.

El gráfico se exporta como dibujo vectorial, por lo que sigue nítido al ampliar el PDF. Su texto no se puede seleccionar ni buscar.

**Evidencia:** Totales y gráfico en la última página del informe de 40 productos.

![02-cuarenta.pdf resumen y grafo](https://github.com/user-attachments/assets/5e97d1ef-7796-4ca7-b04a-2a1744470f68)

**Tipografías**

La plantilla utiliza DejaVu Sans, incluida en `jasperreports-fonts`. En las propiedades del PDF he comprobado las fuentes:

| Fuente | Uso | Incrustada |
|---|---|---|
| DejaVuSans | Texto normal | Sí, subconjunto |
| DejaVuSans-Bold | Títulos, cabeceras, estados y totales | Sí, subconjunto |

Como las fuentes van dentro del archivo, el PDF no depende de las que tenga instaladas cada equipo. Al 200 % de ampliación, el texto y el gráfico siguen siendo legibles.

**Evidencia:** Fuentes incrustadas en las propiedades del PDF.

![fuentes](https://github.com/user-attachments/assets/fdc756de-39b3-4441-9f33-e8438162f205)

**Tildes, eñes y caracteres especiales**

Se han exportado siete productos preparados para esta comprobación:

| Grupo | Texto comprobado | Resultado |
|---|---|---|
| Tildes | `áéíóú ÁÉÍÓÚ` | Correcto |
| Eñes y diéresis | `piñón, AÑO, pingüino, ÜBER` | Correcto |
| Signos españoles | `¿Cuánto? ¡Atención! «frágil» 1.º 2.ª` | Correcto |
| Monedas | `12,50 € · 10 £ · 5 $` | Correcto |
| Medidas | `Ø 8 mm ± 0,5 × 20 m² ½ 25 °C µm` | Correcto |
| Símbolos y etiquetas | `<b>A&B</b> "C" 'D' 100 % #1 @ / \` | Correcto |
| Otros idiomas europeos | `façade, Œuvre, Straße, Łódź, Škoda` | Correcto |

El nombre del almacén, `Almacén Nº 1 – Logroño`, también se conserva. Las etiquetas `<b>` se muestran como texto y no alteran el formato.

**Evidencia:** PDF con caracteres especiales.

![caracteres especiales](https://github.com/user-attachments/assets/86b05cbd-1894-4030-adc2-a3672d22a9b1)

**Gestión de errores**

Se han provocado los errores desde la ventana de prueba, que exporta en segundo plano con `SwingWorker`:

| Error provocado | Mensaje mostrado | La ventana sigue abierta |
|---|---|---|
| El archivo ya existe | «El archivo ya existe. Selecciona otro nombre.» | Sí |
| Extensión `.txt` | «Selecciona un archivo con extensión .pdf.» | Sí |
| Carpeta inexistente | «La carpeta de destino no existe.» | Sí |
| Informe sin resultados | «El informe no contiene páginas para exportar.» | Sí |
| Carpeta sin permisos | Solo muestra la ruta del temporal | Sí |

Después de los errores se ha vuelto a exportar un informe correctamente. No ha habido cierres inesperados, el archivo que ya existía se ha conservado y no han quedado temporales.

**Evidencia:** Aviso de archivo existente.

![error archivo existente](https://github.com/user-attachments/assets/29a0b626-3cb0-4d7b-a85c-54a2fad85441)

**Evidencia:** Aviso de extensión diferente a pdf.

![error selecciona pdf](https://github.com/user-attachments/assets/321b003d-6267-4c4e-80c7-6c5a160d29ba)

**Evidencia:** Aviso de informe sin resultados.

![error sin paginas](https://github.com/user-attachments/assets/2a085be1-fb36-44f6-ba2c-3130fa2821b7)

**Plantillas y recursos desde el archivo empaquetado**

Se ha copiado `StockScanE-distribucion.zip` a una carpeta fuera del proyecto, con un espacio y una tilde en el nombre, y se ha ejecutado sin NetBeans:

```bash
java -cp StockScanE.jar com.stockscan.service.plantillas.EjemploPlantillasEmpaquetadas
```

| Recurso | Origen | Resultado |
|---|---|---|
| `InventarioPrueba.jasper` | Dentro del JAR | Cargado y exportado |
| `InformeStockReposicion.jasper` | Dentro del JAR | Cargado y exportado |
| Fuentes DejaVu Sans | `lib/jasperreports-fonts-6.21.3.jar` | Incrustadas en el PDF |

**Evidencia:** Ejecución desde la distribución, fuera del proyecto.

![origenes JAR](https://github.com/user-attachments/assets/0b9463c4-209a-4406-b4c5-0f5f630796e1)

**Pruebas automatizadas**

| Prueba de VerificacionExportacionPdfTest | Comprobación |
|---|---|
| `elPdfSeAbreYConservaTodasLasPaginas` | El PDF se lee y tiene 1 y 3 páginas. |
| `elPdfConservaLosFiltros` | Están los productos filtrados y no el resto. |
| `elPdfConservaLosTotales` | Coinciden los totales de tres casos. |
| `elPdfConservaElGrafico` | El gráfico está, con los colores de los tres estados. |
| `todasLasTipografiasEstanIncrustadas` | Las dos fuentes DejaVu Sans van dentro del PDF. |
| `losCaracteresEspecialesSeConservan` | El texto extraído coincide con el original. |
| `seExportaEnUnaCarpetaConEspaciosYTildes` | La ruta admite espacios, tildes y eñes. |
| `siLaExportacionFallaNoQuedanArchivos` | Un fallo no deja PDF ni temporales. |
| `sinResultadosNoSeCreaElPdf` | Un informe vacío se rechaza con un mensaje. |
| `unErrorEnSegundoPlanoNoDetieneLaInterfaz` | El hilo de Swing sigue respondiendo tras un error. |

`PortabilidadDistribucionIT` añade una prueba de integración: descomprime el ZIP en una carpeta temporal y exporta los dos informes desde allí.

Resultado de `mvn clean verify` en StockScan SGA: 157 pruebas unitarias y 5 de integración, sin fallos. `BUILD SUCCESS`.

**Evidencia:** Pruebas de verificación del PDF.

![resultado VerificacionExportacionPdfTest](https://github.com/user-attachments/assets/89cc900f-283d-413e-8594-fc2508f3634e)

**Evidencia:** Resultado de `clean verify`.

![resultado pruebas unitarias](https://github.com/user-attachments/assets/2fabcfc6-d589-4070-9b85-50e8c5da853f)

![resultado puebas integración](https://github.com/user-attachments/assets/a59af968-eb60-49a1-9436-2e45a54ebb90)

![BUILD SUCCESS](https://github.com/user-attachments/assets/5a675c40-5a9d-4f91-9887-ad00f768b074)

**Conclusión**

El PDF se genera y se abre correctamente. Conserva los filtros, los totales y el gráfico, lleva las tipografías incrustadas y muestra bien las tildes, las eñes y los símbolos comprobados. Las plantillas se cargan desde el JAR, sin rutas locales.

Los errores probados no cierran la ventana ni dejan archivos incompletos. Queda pendiente repetir esa comprobación en la pantalla definitiva cuando se integren los controles de exportación.

**Ejecución en GitHub Actions:** <https://github.com/stockscan-team/stockscan-sga/actions/runs/50225962965>

**Documentación:** issue [#121](https://github.com/stockscan-team/stockscan-dii/issues/121).

---

## 7. Balance y revisión final

### 7.1. Valoración individual y aportaciones clave

- **Álvaro López:** Me he encargado de configurar Maven y revisar las dependencias necesarias para los informes. He preparado informes de prueba con CSV y JDBC y he implementado el servicio de generación en segundo plano para mantener la interfaz operativa. También he desarrollado los filtros en memoria, los cálculos de productos y unidades, la agrupación de existencias por almacén y la exportación a PDF, con un ejemplo de visualización mediante JasperViewer. He acompañado estas aportaciones con pruebas automatizadas, ejemplos ejecutables y documentación con evidencias. Además, he definido los campos y parámetros para facilitar la integración de la lógica con la interfaz y las plantillas.

- **Carmen Monge:** Me he encargado de cerrar la migración a Maven y de validar los informes. Adapté la ejecución de JUnit 5 y el workflow de GitHub Actions, configuré la generación del JAR, el ZIP de distribución y el JavaDoc, y eliminé las clases duplicadas del componente reutilizable. Después comprobé que las diez pantallas, los componentes y `JRViewer` seguían funcionando igual que con Ant. En los informes, validé los filtros y los totales, y corregí tres incidencias: el bloqueo al desmarcar todos los estados, la falta de un aviso claro cuando no hay resultados y el recuento doble de los productos que están en varios almacenes. También verifiqué los datos, la legibilidad y los colores del gráfico de stock, y la exportación a PDF: filtros, totales, tipografías, caracteres especiales, gestión de errores y funcionamiento fuera de NetBeans. He acompañado este trabajo con 43 pruebas unitarias y una de integración, ventanas de prueba y documentación con evidencias. Me queda pendiente repetir las comprobaciones manuales de filtros y exportación cuando estén integrados en la pantalla definitiva.

- **Ángel Luis Sánchez:** Además de coordinar el sprint como Scrum Master, me he encargado de que los informes llegaran a la aplicación y funcionaran también desde el JAR, fuera de NetBeans. Empecé analizando la configuración de Ant y reorganizando el proyecto a la estructura de Maven sin perder archivos ni historial. Después incorporé JasperReports, creé `VisorInformePanel` con `JRViewer` y la carga de plantillas desde el classpath, y diseñé los controles y parámetros de filtrado que luego implementó Álvaro. Conecté esos filtros con el servicio de informes, integré el informe de stock y reposición con el gráfico de Elena en JasperViewer sin bloquear la interfaz y, por último, hice que las plantillas se compilen a `.jasper` al empaquetar y se carguen desde el JAR, comprobándolo desde la distribución y con pruebas de integración. Me queda pendiente, para el próximo Sprint 5, montar el panel de filtros y el botón del informe en una pantalla definitiva y conectarlos con datos reales.

- **Elena Sáez:** Pendiente de incorporar su valoración.

## 8. Referencias y archivos de consulta

**Repositorio**

- [StockScan SGA](https://github.com/stockscan-team/stockscan-sga).

**Configuración**

- `pom.xml`.
- `StockScanE/pom.xml`.
- `stockscan-componente/pom.xml`.

**Servicios**

- `StockScanE/src/main/java/com/stockscan/service/`.
- `StockScanE/src/main/java/com/stockscan/service/filtros/`.
- `StockScanE/src/main/java/com/stockscan/service/totales/`.
- `StockScanE/src/main/java/com/stockscan/service/graficos/`.
- `StockScanE/src/main/java/com/stockscan/service/pdf/`.

**Pruebas**

- `StockScanE/src/test/java/com/stockscan/service/`.

**Plantilla de prueba**

- `StockScanE/src/main/resources/reports/InventarioPrueba.jrxml`.

**Informes y evidencias**

- `reports/pruebas/StockScanInformesCSV/`.
- `reports/pruebas/StockScanInformesJDBC/`.
- `docs/maven/evidencias/`.
- `docs/informes/evidencias/`.

**Visualización, filtros conectados, gráfico y plantillas (Ángel)**

- `StockScanE/src/main/java/com/stockscan/view/components/VisorInformePanel.java`.
- `StockScanE/src/main/java/com/stockscan/view/components/AbridorInformeStock.java`.
- `StockScanE/src/main/java/com/stockscan/service/filtros/InformeInventarioFiltrado.java`.
- `StockScanE/src/main/java/com/stockscan/service/graficos/AgrupadorEstadoStock.java`, `ResumenEstadoStock.java` e `InformeStockReposicion.java`.
- `StockScanE/src/main/java/com/stockscan/service/plantillas/`.
- `StockScanE/src/main/resources/reports/InformeStockReposicion.jrxml`.

**Distribución**

- `docs/maven/compilacion-distribucion.md`.

**Verificación (Carmen)**

- `docs/maven/verificacion-migracion.md`.
- `StockScanE/src/test/java/com/stockscan/service/pdf/`.

**Issues del sprint (stockscan-dii)**

- 4.0 Migración a Maven: [#123](https://github.com/stockscan-team/stockscan-dii/issues/123) (subtareas #124–#130).
- 4.1 Generación y visualización: [#94](https://github.com/stockscan-team/stockscan-dii/issues/94) (subtareas #100–#105).
- 4.2 Filtrado: [#95](https://github.com/stockscan-team/stockscan-dii/issues/95) (subtareas #106–#109).
- 4.3 Totales y recuentos: [#96](https://github.com/stockscan-team/stockscan-dii/issues/96) (subtareas #111–#113).
- 4.4 Gráficos: [#97](https://github.com/stockscan-team/stockscan-dii/issues/97) (subtareas #114–#117).
- 4.5 Exportación a PDF: [#98](https://github.com/stockscan-team/stockscan-dii/issues/98) (subtareas #118–#121).
- Presentación y defensa: [#99](https://github.com/stockscan-team/stockscan-dii/issues/99).
