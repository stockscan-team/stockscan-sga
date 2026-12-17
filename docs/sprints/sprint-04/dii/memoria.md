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

Pendiente de incorporar la documentación del equipo sobre la revisión de la configuración inicial de Ant, sus objetivos y sus dependencias.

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

La estructura utilizada después de la adaptación es:

| Ruta | Contenido |
|---|---|
| `StockScanE/src/main/java` | Código de la aplicación. |
| `StockScanE/src/main/resources` | Imágenes, plantillas y otros recursos. |
| `StockScanE/src/test/java` | Código de pruebas. |
| `StockScanE/target` | Resultados generados por Maven. |

Pendiente de incorporar la explicación y las evidencias de Ángel sobre la adaptación de carpetas y recursos.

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

Pendiente de incorporar la documentación de Carmen sobre la adaptación de las pruebas y la ejecución automática mediante GitHub Actions.

Las pruebas de desarrollo que he añadido a filtros, totales, agrupación y PDF se describen en sus respectivos apartados.

### 1.6. Generación del JAR y JavaDoc

Pendiente de incorporar la documentación de Carmen sobre el empaquetado y la generación de JavaDoc.

### 1.7. Verificación tras la migración

He comprobado la compilación, la resolución de dependencias y las pruebas indicadas en esta memoria.

Estas comprobaciones no sustituyen la revisión de todas las pantallas, la distribución de la aplicación ni su ejecución en otro equipo.

Pendiente de incorporar la verificación global del equipo.

---

## 2. Generación y visualización del informe de inventario

### 2.1. Dependencias de JasperReports

La configuración utilizada incluye JasperReports 6.21.3 y JasperReports Fonts 6.21.3.

La revisión de dependencias se recoge en el apartado 1.4. La documentación específica de su configuración corresponde al apartado del equipo encargado de esta tarea.

### 2.2. Plantilla definitiva JRXML

La plantilla definitiva y su diseño corresponden a Elena.

Los informes descritos en el siguiente apartado son pruebas utilizadas para comprobar fuentes de datos, campos y cálculos.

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

La integración del visor y la carga de recursos mediante `getResourceAsStream()` corresponden a Ángel.

He preparado los servicios y ejemplos para que puedan recibir la plantilla desde el classpath y devolver el informe generado.

Pendiente de incorporar la documentación de la integración definitiva.

### 2.6. Verificación en otro equipo

La comprobación en otro equipo corresponde a Carmen.

Pendiente de incorporar el entorno utilizado, los resultados y las evidencias de portabilidad.

---

## 3. Filtrado de informes de inventario

### 3.1. Diseño de los controles

El diseño de los controles corresponde a Ángel.

He revisado su propuesta para preparar los filtros de almacén, ubicación, categoría, estado del stock y productos inactivos.

He separado la lógica de los controles Swing para comprobarla sin SQLite. El proveedor queda reservado y las fechas se preparan como parámetros, sin calcular existencias históricas.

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

La conexión de los controles con el servicio corresponde a Ángel.

El ejemplo anterior documenta el contrato de integración, pero no acredita por sí solo que la pantalla definitiva ya esté conectada.

### 3.4. Verificación de los filtros

La validación independiente de filtros, selecciones vacías y resultados corresponde a Carmen.

Las pruebas del apartado 3.2 son comprobaciones de desarrollo.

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

La colocación de los resultados en las bandas JRXML corresponde a Elena.

La lógica y sus pruebas no acreditan por sí solas que los nuevos totales aparezcan ya en la pantalla o en el PDF.

### 4.3. Verificación independiente

La comprobación independiente con los datos originales corresponde a Carmen.

Las sumas del apartado 4.1 sirven como referencia de desarrollo.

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

El diseño y la incorporación del gráfico a la plantilla corresponden a Elena.

La preparación de datos no implica que el gráfico ya esté dibujado en el informe.

### 5.3. Integración de la visualización

La integración de la visualización del informe con gráficos corresponde a Ángel.

Pendiente de incorporar su documentación y evidencias.

### 5.4. Verificación del gráfico

La revisión de valores representados, legibilidad, identidad visual y comportamiento sin resultados corresponde a Carmen.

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

La incorporación de los controles definitivos corresponde a Elena.

El ejemplo con JasperViewer permite comprobar el servicio, pero no sustituye la integración del botón de exportación en la aplicación.

### 6.3. Empaquetado de recursos

La verificación del empaquetado de las plantillas `.jasper` y de la portabilidad de recursos corresponde a Ángel.

El ejemplo de desarrollo carga una plantilla `.jrxml` desde el classpath.

### 6.4. Verificación visual y portabilidad

La comprobación independiente de exportación, tipografías, caracteres especiales y portabilidad corresponde a Carmen.

Pendiente de incorporar su documentación y evidencias sobre la versión integrada.

---

## 7. Balance y revisión final

### 7.1. Valoración individual y aportaciones clave

- **Álvaro López:** Me he encargado de configurar Maven y revisar las dependencias necesarias para los informes. He preparado informes de prueba con CSV y JDBC y he implementado el servicio de generación en segundo plano para mantener la interfaz operativa. También he desarrollado los filtros en memoria, los cálculos de productos y unidades, la agrupación de existencias por almacén y la exportación a PDF, con un ejemplo de visualización mediante JasperViewer. He acompañado estas aportaciones con pruebas automatizadas, ejemplos ejecutables y documentación con evidencias. Además, he definido los campos y parámetros para facilitar la integración de la lógica con la interfaz y las plantillas.

- **Carmen Monge:** Pendiente de incorporar su valoración.

- **Ángel Luis Sánchez:** Pendiente de incorporar su valoración.

- **Elena Sáez:** Pendiente de incorporar su valoración.

### 7.2. Comprobaciones pendientes de documentación

Antes de cerrar la memoria, debo completar los resultados que todavía figuran como pendientes:

- Transcribir los resúmenes de ejecución de las pruebas de filtros, totales, agrupación y exportación.
- Registrar los resultados observados de los ejemplos de totales, agrupación y PDF.
- Completar la revisión visual del PDF.
- Incorporar la documentación de los demás responsables.
- Comprobar la integración de filtros, totales y gráficos en la plantilla definitiva.
- Añadir la verificación de portabilidad y ejecución en otro equipo.

He diferenciado las comprobaciones de desarrollo de la verificación independiente del equipo.

La preparación de parámetros, cálculos y datos agrupados no demuestra por sí sola que todos esos elementos ya estén incorporados a la plantilla definitiva.

---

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
