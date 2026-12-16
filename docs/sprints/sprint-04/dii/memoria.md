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

**Fecha de edición:** 16 de diciembre de 2026  
**Fecha de cierre del sprint:** 18 de diciembre de 2026

**Estado del documento:** en elaboración

</div>

---

## Índice

- [1. Migración del proyecto de Ant a Maven](#1-migración-del-proyecto-de-ant-a-maven)
  - [1.1. Análisis de la configuración actual de Ant y sus dependencias](#11-análisis-de-la-configuración-actual-de-ant-y-sus-dependencias)
    - [1.1.1. Objetivo y responsabilidad](#111-objetivo-y-responsabilidad)
    - [1.1.2. Archivos de configuración revisados](#112-archivos-de-configuración-revisados)
    - [1.1.3. Configuración de compilación](#113-configuración-de-compilación)
    - [1.1.4. Objetivos Ant personalizados](#114-objetivos-ant-personalizados)
    - [1.1.5. Inventario de dependencias](#115-inventario-de-dependencias)
    - [1.1.6. Problemas detectados en la configuración Ant](#116-problemas-detectados-en-la-configuración-ant)
    - [1.1.7. Decisiones pendientes para el equipo](#117-decisiones-pendientes-para-el-equipo)
    - [1.1.8. Conclusión](#118-conclusión)
  - [1.2. Configuración del proyecto Maven mediante pom.xml](#12-configuración-del-proyecto-maven-mediante-pomxml)
  - [1.3. Adaptación de la estructura del proyecto y sus recursos a Maven](#13-adaptación-de-la-estructura-del-proyecto-y-sus-recursos-a-maven)
    - [1.3.1. Objetivo](#131-objetivo)
    - [1.3.2. Estructura antes y después](#132-estructura-antes-y-después)
    - [1.3.3. Decisiones](#133-decisiones)
    - [1.3.4. Cambios en el pom.xml](#134-cambios-en-el-pomxml)
    - [1.3.5. Verificación](#135-verificación)
  - [1.4. Migración y verificación de las dependencias del proyecto](#14-migración-y-verificación-de-las-dependencias-del-proyecto)
  - [1.5. Adaptación de JUnit 5 y GitHub Actions a Maven](#15-adaptación-de-junit-5-y-github-actions-a-maven)
  - [1.6. Configuración de la generación del JAR y JavaDoc](#16-configuración-de-la-generación-del-jar-y-javadoc)
  - [1.7. Verificación del funcionamiento del proyecto tras la migración](#17-verificación-del-funcionamiento-del-proyecto-tras-la-migración)
- [2. Generación y visualización del informe de inventario](#2-generación-y-visualización-del-informe-de-inventario)
  - [2.1. Configuración de las dependencias de JasperReports](#21-configuración-de-las-dependencias-de-jasperreports)
  - [2.2. Diseño de la plantilla JRXML mediante Jaspersoft Studio](#22-diseño-de-la-plantilla-jrxml-mediante-jaspersoft-studio)
  - [2.3. Generación de informes básicos mediante asistentes con distintas fuentes de datos](#23-generación-de-informes-básicos-mediante-asistentes-con-distintas-fuentes-de-datos)
  - [2.4. Servicio Java de generación de informes en un hilo secundario](#24-servicio-java-de-generación-de-informes-en-un-hilo-secundario)
  - [2.5. Integración de JRViewer y carga de recursos mediante getResourceAsStream()](#25-integración-de-jrviewer-y-carga-de-recursos-mediante-getresourceasstream)
  - [2.6. Verificación del funcionamiento en otro equipo](#26-verificación-del-funcionamiento-en-otro-equipo)
- [3. Filtrado de informes de inventario](#3-filtrado-de-informes-de-inventario)
  - [3.1. Diseño de los controles de filtrado](#31-diseño-de-los-controles-de-filtrado)
    - [3.1.1. Punto de partida](#311-punto-de-partida)
    - [3.1.2. Lista de filtros](#312-lista-de-filtros)
    - [3.1.3. Boceto del panel de filtros](#313-boceto-del-panel-de-filtros)
    - [3.1.4. Validaciones y mensajes](#314-validaciones-y-mensajes)
    - [3.1.5. Comportamiento sin resultados y con errores](#315-comportamiento-sin-resultados-y-con-errores)
    - [3.1.6. Tabla de parámetros para Jasper](#316-tabla-de-parámetros-para-jasper)
    - [3.1.7. Integración en el código](#317-integración-en-el-código)
    - [3.1.8. Pendientes y riesgos](#318-pendientes-y-riesgos)
  - [3.2. Parámetros tipados y filtros dinámicos](#32-parámetros-tipados-y-filtros-dinámicos)
  - [3.3. Conexión de los filtros con el servicio de informes](#33-conexión-de-los-filtros-con-el-servicio-de-informes)
  - [3.4. Validación de filtros, selecciones vacías y consultas sin resultados](#34-validación-de-filtros-selecciones-vacías-y-consultas-sin-resultados)
- [4. Cálculo de totales y recuentos de existencias](#4-cálculo-de-totales-y-recuentos-de-existencias)
  - [4.1. Variables y cálculos del informe](#41-variables-y-cálculos-del-informe)
  - [4.2. Recuentos y totales en las bandas de la plantilla JRXML](#42-recuentos-y-totales-en-las-bandas-de-la-plantilla-jrxml)
  - [4.3. Verificación de los resultados mediante cálculos manuales](#43-verificación-de-los-resultados-mediante-cálculos-manuales)
- [5. Visualización de gráficos estadísticos](#5-visualización-de-gráficos-estadísticos)
  - [5.1. Preparación de los datos agrupados para los gráficos](#51-preparación-de-los-datos-agrupados-para-los-gráficos)
  - [5.2. Diseño e incorporación de un gráfico estadístico en el informe](#52-diseño-e-incorporación-de-un-gráfico-estadístico-en-el-informe)
  - [5.3. Integración de la visualización del informe con gráficos](#53-integración-de-la-visualización-del-informe-con-gráficos)
  - [5.4. Verificación de los datos representados, la legibilidad y el comportamiento sin resultados](#54-verificación-de-los-datos-representados-la-legibilidad-y-el-comportamiento-sin-resultados)
- [6. Exportación de informes a PDF](#6-exportación-de-informes-a-pdf)
  - [6.1. Exportación mediante JasperExportManager y gestión de excepciones](#61-exportación-mediante-jasperexportmanager-y-gestión-de-excepciones)
  - [6.2. Controles de exportación en la interfaz](#62-controles-de-exportación-en-la-interfaz)
  - [6.3. Empaquetado de las plantillas .jasper y portabilidad de los recursos](#63-empaquetado-de-las-plantillas-jasper-y-portabilidad-de-los-recursos)
  - [6.4. Comprobación de la exportación, las tipografías, los caracteres especiales y la portabilidad](#64-comprobación-de-la-exportación-las-tipografías-los-caracteres-especiales-y-la-portabilidad)
- [7. Balance y revisión final](#7-balance-y-revisión-final)
  - [7.1. Lista de comprobación para la entrega](#71-lista-de-comprobación-para-la-entrega)
- [8. Referencias](#8-referencias)

---
