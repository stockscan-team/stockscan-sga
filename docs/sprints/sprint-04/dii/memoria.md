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
  - [2.6. Verificación en otro equipo](#26-verificación-en-otro-equipo)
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

He revisado cómo quedaron las pruebas y la integración continua después de la migración. Las pruebas ya estaban en `StockScanE/src/test/java` con sus paquetes, JUnit Jupiter 5.10.3 con alcance `test` y Maven Surefire 3.5.2 declarado en el POM. Faltaba limitar el tiempo de las pruebas, actualizar el workflow y comprobarlo todo en local y en GitHub Actions.

**Configuración de Maven Surefire**

Surefire ejecuta las pruebas de JUnit 5 en la fase `test` y detecta JUnit Jupiter por la dependencia, así que ya no hace falta el JAR de JUnit Platform Console que se usaba con Ant.

```xml
<configuration>
    <failIfNoTests>true</failIfNoTests>
    <forkedProcessTimeoutInSeconds>180</forkedProcessTimeoutInSeconds>
</configuration>
```

- `failIfNoTests`: la construcción falla si no se encuentra ninguna prueba.
- `forkedProcessTimeoutInSeconds`: si las pruebas tardan más de 180 segundos, Surefire las detiene. Así una ventana de Swing bloqueada no deja Maven esperando.

![Configuración de Surefire en el pom.xml](https://github.com/user-attachments/assets/2701f796-43a4-4438-a377-30766d6ce3cd)

**Pruebas conservadas y ejecución local**

He ejecutado `mvn clean verify` desde el POM raíz en NetBeans:

| Clase | Pruebas | Fallos | Errores | Omitidas |
|---|---:|---:|---:|---:|
| `VisorInformePanelTest` | 3 | 0 | 0 | 0 |
| `StockScanTest` | 6 | 0 | 0 | 0 |
| `ServicioInformeInventarioTest` | 8 | 0 | 0 | 0 |
| `FiltroInventarioTest` | 14 | 0 | 0 | 0 |
| **Total** | **31** | **0** | **0** | **0** |

Las nueve pruebas anteriores a la migración se conservan todas; las otras 22 se añadieron después. No he eliminado ni desactivado ninguna. `integraJRViewerAlMostrarJasperPrint` se omite si el equipo no tiene pantalla, por eso compruebo que haya 0 omitidas y no solo 0 fallos. Los cuatro programas con `main` se ejecutan a mano y Surefire no los cuenta.

![Resumen de las 31 pruebas y BUILD SUCCESS](https://github.com/user-attachments/assets/e5c4294f-ca90-4ece-b345-85cf535ec0ed)

**Workflow de GitHub Actions**

| Antes (Ant) | Ahora (Maven) |
|---|---|
| `ant -f StockScanE/build.xml test` | `mvn -B -ntp -f pom.xml clean verify` |
| Resultados en `StockScanE/build/test/results` | Resultados en `target/surefire-reports` de cada módulo |

Se mantienen Java 21 (Temurin), Xvfb mediante `xvfb-run`, el límite de 5 minutos del paso de pruebas y la publicación de los XML en el artefacto `resultados-junit` también cuando falla una prueba. He añadido `cache: maven`, `if-no-files-found: error` y he actualizado `checkout`, `setup-java` y `upload-artifact` a versiones preparadas para Node 24.

| Comprobación en GitHub Actions | Resultado |
|---|---|
| Paso «Ejecutar las pruebas JUnit 5» | `BUILD SUCCESS` |
| Pruebas ejecutadas | 31, con 0 fallos, 0 errores y 0 omitidas |
| Bloqueos de las pruebas gráficas | Ninguno |
| Artefacto `resultados-junit` | Disponible, con 4 archivos XML |

Ejecución: <https://github.com/stockscan-team/stockscan-sga/actions/runs/49931627965>

![Ejecución correcta en GitHub Actions](https://github.com/user-attachments/assets/063a2658-8080-44ba-91b9-37ebc622810b)

![Artefacto resultados-junit](https://github.com/user-attachments/assets/05e1a23c-b186-4f28-87ec-3ba360604a02)

Las pruebas de desarrollo que se añadieron después a filtros, totales, agrupación, PDF, gráfico y plantillas se describen en sus respectivos apartados.

### 1.6. Generación del JAR y JavaDoc

**Aportación: Carmen Monge.**

Con Ant el proyecto generaba tres resultados. Los he trasladado a Maven así:

| Con Ant | Con Maven |
|---|---|
| `dist/StockScanE.jar` y `dist/lib` | `StockScanE.jar` y `StockScanE-distribucion.zip` |
| Objetivo `jar-componente` | Módulo `stockscan-componente` |
| Objetivo `javadoc-zip` | Un JAR de JavaDoc por módulo |

Todo se genera con una sola orden desde el POM raíz: `mvn clean install`.

**Componente reutilizable**

Al preparar el JAR vi que `BasePanel`, `ComponenteStockScan`, `StockScanEvent` y `StockScanListener` estaban duplicadas en `stockscan-componente` y en `StockScanE`, y que se había perdido la dependencia del componente. He borrado las cuatro copias de `StockScanE` (eran idénticas) y he vuelto a declarar `com.stockscan:stockscan-componente:1.0.0` en `StockScanE/pom.xml`.

**JAR de la aplicación y distribución**

He configurado `maven-jar-plugin` con la clase principal `com.stockscan.view.pages.Login` (con Ant era `StockPanel`) y un manifiesto que busca las librerías en `lib/` con rutas relativas. `maven-assembly-plugin` crea `StockScanE-distribucion.zip`:

```text
StockScan-SGA/
├── StockScanE.jar
└── lib/
    ├── stockscan-componente-1.0.0.jar
    ├── jasperreports-6.21.3.jar
    └── resto de dependencias
```

Las librerías van en `lib/` y no dentro de un único JAR, para que no se mezclen los archivos de configuración que JasperReports lee de cada librería. JUnit no se incluye.

**JavaDoc**

| Módulo | Comprobación |
|---|---|
| `stockscan-componente` | `doclint` completo y `-Werror`, igual que con Ant |
| `StockScanE` | `doclint` completo: los errores detienen la construcción y los avisos no |

En `StockScanE` no he puesto `-Werror` porque las clases nuevas de `com.stockscan.service` producían 56 avisos de documentación incompleta. Queda pendiente completarlos y activar `-Werror`.

**Construcción y verificación**

| ID | Comprobación | Resultado |
|---|---|---|
| — | `clean install` desde el POM raíz | `BUILD SUCCESS` en los tres proyectos; 31 pruebas sin fallos |
| JAR-01 | El ZIP contiene `StockScanE.jar` y la carpeta `lib` | Correcto |
| JAR-02 | `java -jar StockScanE.jar` desde una carpeta fuera del proyecto | Se abre la pantalla de acceso |
| JAR-03 | El logotipo se carga desde el JAR | Correcto |
| JAR-04 | `lib` contiene `stockscan-componente-1.0.0.jar` | Correcto |
| JAR-05 | `PruebaBasePanel` con el componente como dependencia | PRUEBAS DE BASEPANEL COMPLETADAS |
| DOC-01 / DOC-02 | JavaDoc de la aplicación y del componente en el navegador | Correcto |

![Aplicación abierta desde el ZIP descomprimido](https://github.com/user-attachments/assets/0bd52a1c-c3ca-49f7-acbe-718d8ae9b02c)

![JavaDoc de StockScanE](https://github.com/user-attachments/assets/cf923ad7-ec91-4ac0-9269-477b9cd79c6c)

El procedimiento está documentado en `docs/maven/compilacion-distribucion.md`. GitHub Actions ejecuta la misma construcción: <https://github.com/stockscan-team/stockscan-sga/actions/runs/49948957274>

La pantalla de acceso todavía no da paso al resto de pantallas, que de momento se abren por separado. No es un efecto de la migración.

### 1.7. Verificación tras la migración

**Aportación: Álvaro López de San Román.**

He comprobado la compilación, la resolución de dependencias y las pruebas indicadas en esta memoria.

Estas comprobaciones no sustituyen la revisión de todas las pantallas, la distribución de la aplicación ni su ejecución en otro equipo.

**Aportación: Carmen Monge.**

He realizado la verificación sobre `main`, con las tareas de JUnit/GitHub Actions y JAR/JavaDoc ya incorporadas.

| Comprobación | Resultado |
|---|---|
| Apertura en NetBeans como proyecto Maven | Correcta |
| `clean install` desde el POM raíz | `BUILD SUCCESS` |
| Pruebas JUnit | 31, con 0 fallos, 0 errores y 0 omitidas |
| Ejecución desde NetBeans | Se abre la pantalla de acceso |

![BUILD SUCCESS y aplicación abierta desde NetBeans](https://github.com/user-attachments/assets/7ceb819d-d171-461e-ba54-6d4ffa4fe7ee)

He abierto las diez pantallas una por una (`Login`, `DashboardPanel`, `StockPanel`, `MapaAlmacenPanel`, `TrazabilidadPanel`, `EtiquetasPanel`, `AlertasPanel`, `EquipoPanel`, `AgendaPanel` y `ChatPanel`) y todas se ven correctamente, con los iconos del menú y el logotipo (salvo `Login`, que no tiene menú, y `AgendaPanel`, que no incluye logotipo).

También he comparado en Git la última versión con Ant (`1ce4491`) con la actual:

```bash
git diff --stat 1ce4491 origin/main -- StockScanE/src/main/java/com/stockscan/view/pages StockScanE/src/main/resources
```

El código de las pantallas, los `.form` y las 19 imágenes son idénticos.

![Comparación con la versión Ant](https://github.com/user-attachments/assets/978ed278-29fa-40a5-b87c-9459c835f67d)

Con `stockscan-componente` como dependencia de Maven, `PruebaFeedbackIntegrado` termina con «PRUEBAS DE FEEDBACK COMPLETADAS» y `PruebaFeedbackVisual` supera las cinco comprobaciones manuales (COM-01 a COM-05).

**Pendiente de incorporar** (la tarea 4.0.7 sigue abierta):

- Verificación de la visualización de informes mediante JRViewer tras la migración.
- Ejecución del JAR en otro equipo.
- Retirada de la configuración antigua de Ant una vez validada la migración.
- Documentación final de los resultados de la migración.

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

### 2.6. Verificación en otro equipo

**Aportación: Carmen Monge.**

He preparado el plan de verificación, dividido en cinco categorías con 22 comprobaciones:

| Categoría | Comprobaciones |
|---|---|
| A. Ejecución en otro equipo | P01–P04: arranque, dependencias de JasperReports, acceso a informes y ausencia de configuraciones locales. |
| B. Carga de recursos | P05–P08: plantilla, otros recursos, uso de `getResourceAsStream()` y ausencia de rutas absolutas. |
| C. Generación y contenido | P09–P14: productos, existencias, bandas, inventario vacío y formato de valores. |
| D. Visualización e integración | P15–P18: apertura desde StockScan, JRViewer, navegación entre páginas y maquetación. |
| E. Rendimiento y concurrencia | P19–P22: la interfaz sigue respondiendo y los errores se gestionan sin bloquear. |

También he preparado una guía de siete pasos (preparar el equipo, ejecutar StockScan, generar el informe, verificar contenido, visualización y segundo plano, y registrar resultados) y una plantilla de registro.

**Pendiente de incorporar:** el entorno utilizado, los resultados de P01–P22 y las evidencias de portabilidad (la tarea sigue abierta, issue [#105](https://github.com/stockscan-team/stockscan-dii/issues/105)).

Como dato relacionado, la ejecución desde la carpeta de la distribución, fuera de NetBeans, la comprobó Ángel en su equipo en la tarea de empaquetado (apartado 6.3), pero eso no sustituye la prueba en otro equipo.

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

La validación independiente de filtros, selecciones vacías y resultados corresponde a Carmen.

Las pruebas de los apartados 3.2 y 3.3 son comprobaciones de desarrollo.

**Pendiente de incorporar:** documentación y evidencias de Carmen (issue [#109](https://github.com/stockscan-team/stockscan-dii/issues/109), todavía abierta y sin documentación).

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

Coinciden todos, y 21 + 15 suman los 36 del total.

![Pie de página con el contador](https://github.com/user-attachments/assets/b34934b2-a078-4a7a-8b56-284374e34688)

![Resumen con las unidades totales](https://github.com/user-attachments/assets/3bf3b183-6dfa-4ef7-ab87-9ebd99368644)

Documentación: issue [#112](https://github.com/stockscan-team/stockscan-dii/issues/112).

Estos recuentos se calculan como variables dentro de la plantilla de stock y reposición, que es la que se integró en la aplicación como `InformeStockReposicion.jrxml` (apartado 5.3). Los parámetros `TOTAL_PRODUCTOS`, `TOTAL_UNIDADES` y `TOTAL_REGISTROS` del apartado 4.1 todavía no se utilizan en ninguna de las plantillas del repositorio.

### 4.3. Verificación independiente

La comprobación independiente con los datos originales corresponde a Carmen.

Las sumas del apartado 4.1 sirven como referencia de desarrollo.

**Pendiente de incorporar:** documentación y evidencias de Carmen (issue [#113](https://github.com/stockscan-team/stockscan-dii/issues/113), todavía abierta y sin documentación).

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

La revisión de valores representados, legibilidad, identidad visual y comportamiento sin resultados corresponde a Carmen.

**Pendiente de incorporar:** documentación y evidencias de Carmen (issue [#117](https://github.com/stockscan-team/stockscan-dii/issues/117), todavía abierta y sin documentación).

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

La comprobación independiente de exportación, tipografías, caracteres especiales y portabilidad corresponde a Carmen.

**Pendiente de incorporar:** documentación y evidencias de Carmen sobre la versión integrada (issue [#121](https://github.com/stockscan-team/stockscan-dii/issues/121), todavía abierta y sin documentación).

---

## 7. Balance y revisión final

### 7.1. Valoración individual y aportaciones clave

- **Álvaro López:** Me he encargado de configurar Maven y revisar las dependencias necesarias para los informes. He preparado informes de prueba con CSV y JDBC y he implementado el servicio de generación en segundo plano para mantener la interfaz operativa. También he desarrollado los filtros en memoria, los cálculos de productos y unidades, la agrupación de existencias por almacén y la exportación a PDF, con un ejemplo de visualización mediante JasperViewer. He acompañado estas aportaciones con pruebas automatizadas, ejemplos ejecutables y documentación con evidencias. Además, he definido los campos y parámetros para facilitar la integración de la lógica con la interfaz y las plantillas.

- **Carmen Monge:** Pendiente de incorporar su valoración.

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

**Issues del sprint (stockscan-dii)**

- 4.0 Migración a Maven: [#123](https://github.com/stockscan-team/stockscan-dii/issues/123) (subtareas #124–#130).
- 4.1 Generación y visualización: [#94](https://github.com/stockscan-team/stockscan-dii/issues/94) (subtareas #100–#105).
- 4.2 Filtrado: [#95](https://github.com/stockscan-team/stockscan-dii/issues/95) (subtareas #106–#109).
- 4.3 Totales y recuentos: [#96](https://github.com/stockscan-team/stockscan-dii/issues/96) (subtareas #111–#113).
- 4.4 Gráficos: [#97](https://github.com/stockscan-team/stockscan-dii/issues/97) (subtareas #114–#117).
- 4.5 Exportación a PDF: [#98](https://github.com/stockscan-team/stockscan-dii/issues/98) (subtareas #118–#121).
- Presentación y defensa: [#99](https://github.com/stockscan-team/stockscan-dii/issues/99).
