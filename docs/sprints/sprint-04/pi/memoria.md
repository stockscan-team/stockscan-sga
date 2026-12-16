<div align="center">
 
# STOCKSCAN
 
## Memoria del Sprint 04 · Análisis, diseño técnico y cierre del SOW
 
### Proyecto Intermodular
 
**Proyecto transversal · StockScan SGA**
 
---
 
**Equipo**
 
Carmen Monge · Álvaro López de San Román  
Elena Sáez · Ángel Luis Sánchez
 
**Scrum Master:** Ángel Luis Sánchez
 
**Fecha de edición:** 16 de diciembre de 2026  
**Fecha de cierre del sprint:** 21 de diciembre de 2026
 
**Estado del documento:** en elaboración
 
</div>
 
---
 
## Índice
 
- [1. Perfiles, requisitos (RF/RNF), reglas de negocio y priorización MoSCoW](#1-perfiles-requisitos-rfrnf-reglas-de-negocio-y-priorización-moscow)
  - [1.1. Identificación de usuarios y perfiles](#11-identificación-de-usuarios-y-perfiles)
  - [1.2. Definición de requisitos funcionales](#12-definición-de-requisitos-funcionales)
  - [1.3. Definición de requisitos no funcionales](#13-definición-de-requisitos-no-funcionales)
  - [1.4. Definición de reglas de negocio](#14-definición-de-reglas-de-negocio)
  - [1.5. Priorización mediante MoSCoW](#15-priorización-mediante-moscow)
- [2. Historias de usuario, casos de uso y diagrama UML](#2-historias-de-usuario-casos-de-uso-y-diagrama-uml)
  - [2.1. Elaboración de historias de usuario (INVEST)](#21-elaboración-de-historias-de-usuario-invest)
  - [2.2. Definición de criterios de aceptación (Gherkin)](#22-definición-de-criterios-de-aceptación-gherkin)
  - [2.3. Vinculación de historias y requisitos](#23-vinculación-de-historias-y-requisitos)
  - [2.4. Elaboración del diagrama UML](#24-elaboración-del-diagrama-uml)
  - [2.5. Incorporación de diagramas al repositorio](#25-incorporación-de-diagramas-al-repositorio)
- [3. Diseño de base de datos (E/R, lógico, físico DDL y diccionario)](#3-diseño-de-base-de-datos-er-lógico-físico-ddl-y-diccionario)
  - [3.1. Diseño del modelo conceptual E/R](#31-diseño-del-modelo-conceptual-er)
  - [3.2. Diseño del modelo lógico](#32-diseño-del-modelo-lógico)
  - [3.3. Diseño del modelo físico](#33-diseño-del-modelo-físico)
  - [3.4. Generación y verificación del script DDL](#34-generación-y-verificación-del-script-ddl)
  - [3.5. Elaboración del diccionario de datos](#35-elaboración-del-diccionario-de-datos)
  - [3.6. Comprobación de coherencia de los modelos](#36-comprobación-de-coherencia-de-los-modelos)
- [4. Visión general, arquitectura software y comunicación entre componentes](#4-visión-general-arquitectura-software-y-comunicación-entre-componentes)
  - [4.1. Definición de la visión general](#41-definición-de-la-visión-general)
  - [4.2. Justificación del patrón arquitectónico](#42-justificación-del-patrón-arquitectónico)
  - [4.3. Identificación de componentes y módulos](#43-identificación-de-componentes-y-módulos)
  - [4.4. Comunicación entre componentes](#44-comunicación-entre-componentes)
  - [4.5. Elaboración de diagramas de secuencia](#45-elaboración-de-diagramas-de-secuencia)
  - [4.6. Incorporación de diagramas al repositorio](#46-incorporación-de-diagramas-al-repositorio)
- [5. Diseño de seguridad (RBAC, RGPD, validaciones) e integraciones/APIs](#5-diseño-de-seguridad-rbac-rgpd-validaciones-e-integracionesapis)
  - [5.1. Diseño de autenticación y autorización](#51-diseño-de-autenticación-y-autorización)
  - [5.2. Elaboración de la matriz de permisos RBAC](#52-elaboración-de-la-matriz-de-permisos-rbac)
  - [5.3. Protección de datos y RGPD](#53-protección-de-datos-y-rgpd)
  - [5.4. Gestión de credenciales y secretos](#54-gestión-de-credenciales-y-secretos)
  - [5.5. Estrategia de copias de seguridad](#55-estrategia-de-copias-de-seguridad)
  - [5.6. Gestión de errores y validaciones](#56-gestión-de-errores-y-validaciones)
  - [5.7. Documentación de integraciones y APIs](#57-documentación-de-integraciones-y-apis)
  - [5.8. Revisión y aprobación de seguridad](#58-revisión-y-aprobación-de-seguridad)
- [6. Matriz de trazabilidad, revisión de calidad (DoD) y cierre del SOW](#6-matriz-de-trazabilidad-revisión-de-calidad-dod-y-cierre-del-sow)
  - [6.1. Elaboración de la matriz de trazabilidad](#61-elaboración-de-la-matriz-de-trazabilidad)
    - [6.1.1. Investigación sobre la trazabilidad de requisitos](#611-investigación-sobre-la-trazabilidad-de-requisitos)
    - [6.1.2. Elaboración de la matriz](#612-elaboración-de-la-matriz)
    - [6.1.3. Matriz de trazabilidad de requisitos funcionales](#613-matriz-de-trazabilidad-de-requisitos-funcionales)
    - [6.1.4. Trazabilidad de los requisitos no funcionales](#614-trazabilidad-de-los-requisitos-no-funcionales)
    - [6.1.5. Trazabilidad inversa](#615-trazabilidad-inversa)
    - [6.1.6. Resultados: cobertura, incoherencias y huecos](#616-resultados-cobertura-incoherencias-y-huecos)
    - [6.1.7. Mantenimiento de la matriz](#617-mantenimiento-de-la-matriz)
  - [6.2. Verificación de la Definition of Done](#62-verificación-de-la-definition-of-done)
  - [6.3. Revisión de diagramas y documentación](#63-revisión-de-diagramas-y-documentación)
  - [6.4. Verificación del script DDL](#64-verificación-del-script-ddl)
  - [6.5. Revisión de requisitos de seguridad](#65-revisión-de-requisitos-de-seguridad)
  - [6.6. Comprobación de Pull Requests](#66-comprobación-de-pull-requests)
  - [6.7. Verificación de la integración en develop](#67-verificación-de-la-integración-en-develop)
  - [6.8. Etiquetado de la versión v0.4.0](#68-etiquetado-de-la-versión-v040)
  - [6.9. Revisión y finalización del SOW](#69-revisión-y-finalización-del-sow)
  - [6.10. Entrega en Classroom](#610-entrega-en-classroom)
- [7. Referencias](#7-referencias)
 
---
 
