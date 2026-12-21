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

**Fecha de edición:** 18 de diciembre de 2026  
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
    - [6.2.1. Resultado](#621-resultado)
    - [6.2.2. Alcance](#622-alcance)
    - [6.2.3. Compilación y pruebas](#623-compilación-y-pruebas)
    - [6.2.4. Revisión de cada criterio](#624-revisión-de-cada-criterio)
    - [6.2.5. Incumplimientos](#625-incumplimientos)
    - [6.2.6. Resultado final](#626-resultado-final)
    - [6.2.7. Cierre de la verificación](#627-cierre-de-la-verificación)
    - [6.2.8. Tareas a futuro](#628-tareas-a-futuro)
  - [6.3. Revisión de diagramas y documentación](#63-revisión-de-diagramas-y-documentación)
    - [6.3.1. Resultado](#631-resultado)
    - [6.3.2. Diagramas revisados](#632-diagramas-revisados)
    - [6.3.3. Correspondencia entre el modelo de datos y el DDL](#633-correspondencia-entre-el-modelo-de-datos-y-el-ddl)
    - [6.3.4. Errores corregidos](#634-errores-corregidos)
    - [6.3.5. Pendiente o aplazado](#635-pendiente-o-aplazado)
  - [6.4. Verificación del script DDL](#64-verificación-del-script-ddl)
    - [6.4.1. Resultado de la ejecución](#641-resultado-de-la-ejecución)
    - [6.4.2. Comprobación de la estructura](#642-comprobación-de-la-estructura)
    - [6.4.3. Errores encontrados](#643-errores-encontrados)
  - [6.5. Revisión de requisitos de seguridad](#65-revisión-de-requisitos-de-seguridad)
    - [6.5.1. Registro de la revisión](#651-registro-de-la-revisión)
    - [6.5.2. Alcance](#652-alcance)
    - [6.5.3. Revisión de cada punto](#653-revisión-de-cada-punto)
    - [6.5.4. Observaciones](#654-observaciones)
    - [6.5.5. Vulnerabilidades](#655-vulnerabilidades)
  - [6.6. Comprobación de Pull Requests](#66-comprobación-de-pull-requests)
    - [6.6.1. Resultado](#661-resultado)
    - [6.6.2. Pull Requests de los entregables](#662-pull-requests-de-los-entregables)
    - [6.6.3. Comprobación de los cambios](#663-comprobación-de-los-cambios)
    - [6.6.4. Contenido subido directamente a main](#664-contenido-subido-directamente-a-main)
    - [6.6.5. Incumplimiento y solución](#665-incumplimiento-y-solución)
  - [6.7. Verificación de la integración en develop](#67-verificación-de-la-integración-en-develop)
    - [6.7.1. Registro](#671-registro)
    - [6.7.2. Situación antes de integrar](#672-situación-antes-de-integrar)
    - [6.7.3. Comprobaciones](#673-comprobaciones)
    - [6.7.4. Incidencias](#674-incidencias)
  - [6.8. Etiquetado de la versión v0.4.0](#68-etiquetado-de-la-versión-v040)
    - [6.8.1. Registro](#681-registro)
    - [6.8.2. Comprobaciones antes de etiquetar](#682-comprobaciones-antes-de-etiquetar)
    - [6.8.3. Creación y publicación](#683-creación-y-publicación)
    - [6.8.4. Memoria](#684-memoria)
    - [6.8.5. Contenido de la versión](#685-contenido-de-la-versión)
  - [6.9. Revisión y finalización del SOW](#69-revisión-y-finalización-del-sow)
  - [6.10. Entrega en Classroom](#610-entrega-en-classroom)
  - [6.11. Aportación individual de Álvaro López de San Román](#611-aportación-individual-de-álvaro-lópez-de-san-román)
- [7. Referencias](#7-referencias)

---

## 1. Perfiles, requisitos (RF/RNF), reglas de negocio y priorización MoSCoW

**Responsable:** Elena Sáez (Product Owner y UI Lead) · Issue [#169](https://github.com/stockscan-team/stockscan-sga/issues/169).

Este apartado define quién va a usar StockScan SGA, qué tiene que hacer la aplicación, con qué condiciones de calidad y en qué orden se va a desarrollar. Es la base del resto del sprint: las historias de usuario (apartado 2), el diseño de datos (apartado 3), la arquitectura (apartado 4), la seguridad (apartado 5) y la matriz de trazabilidad (apartado 6) parten de estos identificadores.

### 1.1. Identificación de usuarios y perfiles

**Aportación: Elena Sáez.**

Se ha partido de las funciones reales de un almacén y de los permisos que separan los SGA habituales [1]. Hay tres decisiones de entrada:

- **No hay perfil «Invitado».** StockScan es de uso interno: todo acceso exige iniciar sesión (RF-01).
- **Dirección, proveedores y transportistas no son usuarios.** Son partes interesadas, pero no usan la aplicación.
- **No hay perfil de sistema externo.** No se consumen servicios de terceros; los tickets de proveedor los importa un usuario (RF-15).

| ID | Perfil | Qué hace | Alcance |
|---|---|---|---|
| USR-01 | Administrador | Gestiona cuentas, roles y parámetros [1]. | Configuración y usuarios. |
| USR-02 | Responsable de almacén | Supervisa movimientos, asigna tareas y revisa alertas e historial [1], [2]. | Consulta completa; autoriza ajustes. |
| USR-03 | Responsable de inventario | Hace recuentos y propone ajustes [1]. | Consulta y recuentos; ajustes autorizados por USR-02. |
| USR-04 | Operario de recepción | Registra y confirma las entradas [1]. | Solo sus recepciones pendientes. |
| USR-05 | Operario de almacén | Ubica, traslada y registra movimientos [1]. | Movimientos y tareas asignadas. |
| USR-06 | Operario de expedición | Verifica y confirma las salidas [1]. | Salidas asignadas. |

Los operarios (USR-04 a USR-06) trabajan con la aplicación móvil. USR-01 a USR-03 usan el panel de gestión de escritorio. La matriz de permisos detallada se elabora en el diseño de seguridad (apartado 5.2) a partir de estos seis perfiles.

### 1.2. Definición de requisitos funcionales

**Aportación: Elena Sáez.**

Cada requisito funcional es atómico y lleva un criterio que permite comprobar si está cumplido [3], [4]. Los módulos corresponden a las secciones de la aplicación: Acceso, Equipo, Stock, Escaneo, Movimientos, Alertas, Trazabilidad, Etiquetas, Inventario, Tickets, Informes, Mapa, Chat y Agenda.

| ID | Módulo | Requisito | Perfiles | Se da por bueno si… |
|---|---|---|---|---|
| RF-01 | Acceso | Iniciar y cerrar sesión con usuario y contraseña. | Todos | Credenciales válidas abren sesión; las erróneas dan un mensaje genérico; tras cerrar sesión se pide login otra vez. |
| RF-02 | Acceso | Cada perfil solo usa las funciones de su rol, comprobado en el servidor. | Todos | Una petición sin permiso se rechaza y no cambia datos. |
| RF-03 | Equipo | Crear, modificar y desactivar cuentas y asignar rol. | USR-01 | Una cuenta desactivada no entra y conserva su historial. |
| RF-04 | Stock | Consultar stock por producto y ubicación, buscando por nombre o código y filtrando por categoría. | Todos | Buscar un código existente devuelve su stock, mínimo y ubicación; uno inexistente da «sin resultados». |
| RF-05 | Stock | Mostrar el estado de cada producto (En stock, Stock bajo, Sin stock). | Todos | Coincide con RN-02 en todos los productos de prueba. |
| RF-06 | Stock | Alta y edición de productos. | USR-01, 02 | Un código repetido se rechaza (RN-06). |
| RF-07 | Escaneo | Identificar un producto escaneando QR o código de barras con la cámara. | USR-03 a 06 | Un código registrado muestra el producto; uno desconocido da un aviso y no toca el stock. |
| RF-08 | Movimientos | Registrar entradas con el flujo Escanear > Confirmar > Actualizar. | USR-04, 05 | Tras confirmar N unidades el stock sube N; sin confirmar no cambia. |
| RF-09 | Movimientos | Registrar salidas con el mismo flujo. | USR-05, 06 | Tras confirmar baja N; si N supera el stock se rechaza (RN-03). |
| RF-10 | Movimientos | Registrar traspasos entre ubicaciones. | USR-05 | Resta en origen y suma en destino a la vez, o no cambia nada. |
| RF-11 | Alertas | Generar alerta cuando un producto pasa a Stock bajo o Sin stock, y poder consultarla y marcarla como atendida. | USR-02, 03 | Se crea la alerta al bajar del mínimo; al atenderla deja de contar y queda registrado quién y cuándo. |
| RF-12 | Trazabilidad | Registrar cada movimiento y consultarlo con filtros y exportación. | USR-01 a 03 | Cada movimiento confirmado genera un registro; la exportación coincide con la vista filtrada. |
| RF-13 | Etiquetas | Generar etiquetas imprimibles con QR o código de barras para productos y estanterías. | USR-01, 02 | Al escanear la etiqueta (RF-07) sale el producto o la ubicación correctos. |
| RF-14 | Inventario | Registrar recuentos físicos y diferencias; los ajustes necesitan autorización. | USR-03, 02 | El ajuste solo se aplica tras autorizarlo USR-02 (RN-08). |
| RF-15 | Tickets | Importar el ticket de un proveedor para crear entradas pendientes de confirmar. | USR-04, 02 | Un ticket válido crea las entradas; uno con formato incorrecto se rechaza sin crear nada. |
| RF-16 | Informes | Listado de stock actual y de productos a reponer, exportables. | USR-02, 03 | El de reposición solo incluye productos en Stock bajo o Sin stock. |
| RF-17 | Mapa | Consultar dónde está un producto y qué hay en una ubicación. | Todos | Dada una ubicación `PAS-XX-EST-XX` lista sus productos. |
| RF-18 | Chat | Mensajería interna entre administradores y equipo. | Todos | El mensaje llega con autor y hora y solo lo ven los participantes. |
| RF-19 | Agenda | Asignar y consultar turnos y tareas. | USR-02 asigna; USR-04 a 06 consultan | La tarea asignada aparece en la agenda del operario. |

### 1.3. Definición de requisitos no funcionales

**Aportación: Elena Sáez.**

Cada requisito no funcional tiene una métrica y una forma de medirla [3]. Lo marcado como *orientativo* procede de la selección de métricas del proyecto, que lo plantea como un objetivo inicial que habrá que validar con pruebas.

| ID | Requisito | Umbral y cómo se comprueba |
|---|---|---|
| RNF-01 | Rendimiento | ≤ 1000 ms al confirmar; percentil 95 < 2 s en el resto (orientativo). Cronometrado en hoja de cálculo. |
| RNF-02 | Contraseñas con hash y *salt* | Argon2id (≥ 19 MiB, 2 iteraciones, paralelismo 1); bcrypt ≥ 10 solo si no hay Argon2id [5]. Revisión de la tabla de usuarios. |
| RNF-03 | Acceso a datos y comunicaciones seguros [6] | 0 accesos directos a SQLite; consultas parametrizadas; TLS ≥ 1.2. Revisión en cada *Pull Request* y prueba con texto malicioso. |
| RNF-04 | Protección de datos | Cada dato personal con finalidad y plazo documentados [7], [8]. Revisión documental. |
| RNF-05 | Usabilidad | ≤ 3 interacciones por confirmación; satisfacción ≥ 80 % (orientativo). Pruebas con el prototipo de Figma. |
| RNF-06 | Accesibilidad WCAG 2.2 AA [9], [10] | Contraste ≥ 4,5:1; 100 % manejable con teclado [9]. Accessibility Insights y NVDA. |
| RNF-07 | Compatibilidad | Android (Flutter 3.35.2) y JDK 21. Prueba en dispositivo real. |
| RNF-08 | Integridad con SQLite [11] | 0 diferencias entre stock y movimientos. Prueba con varios hilos. |
| RNF-09 | Mantenibilidad [3] | 100 % de cambios vía *Pull Request*; cobertura ≥ 80 % (orientativo). Historial de GitHub y SonarQube. |
| RNF-10 | Copias de seguridad | Una copia restaurada es igual al original. Prueba de restauración. |

### 1.4. Definición de reglas de negocio

**Aportación: Elena Sáez.**

Las reglas de negocio son las normas del almacén, independientes de la tecnología [3]. Las aplicará la capa de servicios de la aplicación, con el apoyo de las restricciones de la base de datos (apartado 3).

| ID | Regla | Requisitos |
|---|---|---|
| RN-01 | Cuenta única: no hay dos cuentas activas con el mismo usuario. | RF-01, 03 |
| RN-02 | Estado de stock: **En stock** si supera el mínimo; **Stock bajo** si es mayor que 0 y no supera el mínimo; **Sin stock** si es 0. | RF-04, 05, 11, 16 |
| RN-03 | Cantidades: enteros mayores que 0; una salida o traspaso no supera el stock de origen; un traspaso se aplica completo o no se aplica. | RF-08 a 10 |
| RN-04 | Movimientos inalterables: no se editan ni se borran; se corrigen con un ajuste. | RF-12, 14 |
| RN-05 | Ubicaciones con formato `PAS-XX-EST-XX`. | RF-04, 13, 17 |
| RN-06 | Código de producto único. | RF-06, 07 |
| RN-07 | Borrado lógico de usuarios y productos con historial. | RF-03, 06, 12 |
| RN-08 | Los ajustes los autoriza el responsable de almacén [1]. | RF-02, 14 |
| RN-09 | Ningún escaneo cambia el stock sin confirmación; una entrada pendiente solo la edita su autor. | RF-07 a 10, 15 |
| RN-10 | Una alerta activa como máximo por producto. | RF-11 |

### 1.5. Priorización mediante MoSCoW

**Aportación: Elena Sáez.**

Los requisitos se han ordenado según lo que pasaría si no se llegara a hacerlos [12]. Es una primera propuesta que el equipo revisa en la planificación.

| Prioridad | Qué entra | Cuándo | Valor de negocio (1-5) | Esfuerzo (1-5) |
|---|---|---|---|---|
| **Imprescindible (Must)** | RF-01 a RF-09, RF-11, RF-12 y RNF-01 a 05, 07 y 08 | Sprint 5 | 5 | 4 |
| **Importante (Should)** | RF-10, RF-13, RF-14, RF-16, RF-17 y RNF-06, 09 y 10 | Sprint 6 | 3 | 3 |
| **Si hay tiempo (Could)** | RF-15, RF-18 y RF-19 | Si hay capacidad | 2 | 3 |
| **Fuera por ahora (Won't)** | Ver más abajo | No se hace | 1 | 5 |

*Valor de negocio: 1 = aporta poco, 5 = imprescindible para la operativa del almacén. Esfuerzo: 1 = muy bajo, 5 = muy alto. Valores orientativos por grupo.*

**Qué es imprescindible y por qué.** Lo que hace falta para que un operario pueda entrar, escanear un producto, confirmarlo y ver el stock actualizado [2]. También entran aquí las alertas y el historial, porque el responsable de almacén los necesita para fiarse de los datos, y la seguridad básica, la velocidad al escanear (menos de 1 segundo) y que el stock no se descuadre. El escaneo es la parte que más cuesta, porque Flutter es nuevo para el equipo, y por eso se planifica desde el Sprint 5.

**Qué puede esperar.** Traspasos, etiquetas, mapa e informes son útiles, pero tienen alternativas mientras tanto: un traspaso se puede registrar como una salida y una entrada, y las etiquetas se pueden preparar fuera de la aplicación. El chat, la agenda y la importación de tickets son lo primero que se recortaría si el calendario aprieta [12].

**Lo que queda fuera.** Control de asistencia, pedidos de cliente, modo sin conexión, etiquetas RFID/NFC, publicación en tiendas de aplicaciones e integración con ERP o IA. Es demasiado para el tiempo disponible y no es necesario para el MVP.

**Carga de trabajo.** Lo imprescindible supone el 59,5 % del esfuerzo estimado, justo por debajo del 60 % recomendado [12]. El margen es pequeño, así que si el calendario aprieta se empezaría quitando RF-13, RF-17 y RNF-10. El reparto entre el Sprint 5 y el Sprint 6 es provisional hasta comprobar el avance real.

**Aplazamiento del RF-19 (agenda).** El RF-19 permite asignar y consultar turnos y tareas: USR-02 las asigna desde el panel de gestión y los operarios (USR-04 a USR-06) las consultan en la aplicación móvil. Se da por bueno cuando la tarea asignada aparece en la agenda del operario.

Se aplaza: queda en "Si hay tiempo" (Could), fuera de los Sprint 5 y 6, y solo se abordará si hay capacidad. No es necesario para el flujo central del MVP (escanear, confirmar y ver el stock actualizado) y ninguna regla de negocio depende de él, por lo que su valor de negocio es bajo (2). Su esfuerzo es medio (3), porque afecta a las dos aplicaciones, y el margen de lo imprescindible es pequeño. Por eso, junto con el chat (RF-18) y la importación de tickets (RF-15), es de los primeros que se recortarían.

Mientras no se implemente, los operarios siguen registrando entradas y salidas con el flujo Escanear > Confirmar > Actualizar (RF-08 y RF-09), y las referencias a tareas asignadas de los perfiles USR-02, USR-05 y USR-06 quedan pendientes de este requisito.

---

## 2. Historias de usuario, casos de uso y diagrama UML

**Responsable:** Elena Sáez (Product Owner y UI Lead) · Issue [#170](https://github.com/stockscan-team/stockscan-sga/issues/170).

En este apartado los requisitos funcionales del apartado 1 se convierten en historias de usuario, con sus criterios de aceptación y sus diagramas de casos de uso.

### 2.1. Elaboración de historias de usuario (INVEST)

**Aportación: Elena Sáez.**

Los requisitos funcionales se han convertido en historias de usuario con el formato «Como [perfil], quiero [qué], para [por qué]» [13]. Hay una historia por requisito (HU-01 a HU-19) y se han revisado con los criterios INVEST [14]: independiente, negociable, valiosa, estimable, pequeña y testable.

| ID | Historia |
|---|---|
| HU-01 | Como usuario, quiero iniciar y cerrar sesión, para que solo yo use mi cuenta. |
| HU-02 | Como administrador, quiero que cada rol solo vea sus funciones, para evitar accesos indebidos. |
| HU-03 | Como administrador, quiero crear y desactivar cuentas y asignar roles, para controlar quién usa la aplicación. |
| HU-04 | Como operario, quiero consultar el stock de un producto por código o nombre, para saber cuánto hay y dónde. |
| HU-05 | Como operario, quiero ver si un producto está en stock, con stock bajo o sin stock, para reconocerlo de un vistazo. |
| HU-06 | Como responsable de almacén, quiero dar de alta y editar productos, para mantener el catálogo al día. |
| HU-07 | Como operario, quiero escanear un QR o código de barras con el móvil, para identificar el producto sin teclear. |
| HU-08 | Como operario de recepción, quiero registrar una entrada escaneando y confirmando, para que el stock se actualice sin errores. |
| HU-09 | Como operario de expedición, quiero registrar una salida, para descontar lo que sale del almacén. |
| HU-10 | Como operario de almacén, quiero traspasar productos entre ubicaciones, para reflejar dónde están realmente. |
| HU-11 | Como responsable de almacén, quiero recibir alertas de stock bajo, para reponer a tiempo. |
| HU-12 | Como responsable de almacén, quiero consultar el historial de movimientos con filtros, para saber quién hizo qué y cuándo. |
| HU-13 | Como responsable de almacén, quiero generar etiquetas con QR o código de barras, para identificar los productos. |
| HU-14 | Como responsable de inventario, quiero registrar recuentos y ajustes, para corregir las diferencias de stock. |
| HU-15 | Como operario de recepción, quiero importar el ticket del proveedor, para no teclear la entrada a mano. |
| HU-16 | Como responsable de inventario, quiero ver informes de stock y de reposición, para decidir qué pedir. |
| HU-17 | Como operario, quiero consultar qué hay en cada ubicación, para encontrar los productos antes. |
| HU-18 | Como usuario, quiero enviar mensajes a mis compañeros dentro de la aplicación, para coordinarnos sin otras herramientas. |
| HU-19 | Como operario, quiero ver mis turnos y tareas, para saber qué tengo que hacer cada día. |

Como resultado de la revisión INVEST, la recepción, la expedición y el traspaso se han mantenido como historias separadas para que cada una pueda desarrollarse y probarse por su cuenta. La historia más grande es HU-07 (escaneo), porque Flutter es la tecnología que más esfuerzo de aprendizaje requiere para el equipo [15]; si en la estimación no cabe en un sprint, se dividirá en escanear y buscar el producto escaneado. HU-08, HU-09 y HU-10 dependen de HU-07, por lo que no son completamente independientes y se abordarán después de ella.

### 2.2. Definición de criterios de aceptación (Gherkin)

**Aportación: Elena Sáez.**

Cada historia tiene dos escenarios en lenguaje Gherkin con la estructura Dado / Cuando / Entonces [4]: el caso correcto y el caso de error. Los datos de los ejemplos son orientativos y pueden cambiar sin modificar la historia.

```gherkin
Escenario: HU-01 Acceso correcto
  Dado un usuario con cuenta activa
  Cuando inicia sesión con su usuario y contraseña
  Entonces entra en la aplicación con las funciones de su rol

Escenario: HU-01 Contraseña incorrecta
  Dado un usuario con cuenta activa
  Cuando inicia sesión con una contraseña incorrecta
  Entonces no se abre la sesión y se le avisa del error

Escenario: HU-02 Función permitida
  Dado un operario con sesión iniciada
  Cuando usa una función de su rol
  Entonces el servidor atiende la petición

Escenario: HU-02 Función sin permiso
  Dado un operario con sesión iniciada
  Cuando intenta usar una función de administrador
  Entonces el servidor rechaza la petición

Escenario: HU-03 Cuenta desactivada
  Dado un administrador que desactiva la cuenta de un operario
  Cuando ese operario intenta iniciar sesión
  Entonces no puede entrar

Escenario: HU-03 Usuario repetido
  Dado un usuario con una cuenta activa
  Cuando un administrador intenta crear otra cuenta con el mismo usuario
  Entonces se rechaza la creación

Escenario: HU-04 Producto existente
  Dado un producto con código "ART-01" en el almacén
  Cuando un operario lo busca por su código
  Entonces ve su stock y su ubicación

Escenario: HU-04 Producto inexistente
  Dado un código que no pertenece a ningún producto del almacén
  Cuando un operario lo busca
  Entonces se muestra "sin resultados"

Escenario: HU-05 Estado del producto
  Dado un producto con stock igual a su mínimo
  Cuando un operario consulta el producto
  Entonces se muestra como "Stock bajo"

Escenario: HU-05 Producto sin stock
  Dado un producto con stock igual a 0
  Cuando un operario consulta el producto
  Entonces se muestra como "Sin stock"

Escenario: HU-06 Alta correcta
  Dado un código de producto que aún no está registrado
  Cuando el responsable da de alta el producto
  Entonces el producto queda registrado en el catálogo

Escenario: HU-06 Código repetido
  Dado un producto ya registrado con código "ART-01"
  Cuando el responsable intenta dar de alta otro con ese código
  Entonces se rechaza el alta

Escenario: HU-07 Código conocido
  Dado un código que pertenece a un producto registrado
  Cuando un operario lo escanea
  Entonces se muestra el producto

Escenario: HU-07 Código desconocido
  Dado un código que no pertenece a ningún producto
  Cuando un operario lo escanea
  Entonces se le avisa y el stock no cambia

Escenario: HU-08 Entrada confirmada
  Dado un operario que ha escaneado un producto y ha indicado la cantidad
  Cuando confirma la entrada
  Entonces el stock aumenta esa cantidad y queda en el historial

Escenario: HU-08 Entrada sin confirmar
  Dado un operario que ha escaneado un producto
  Cuando sale sin confirmar
  Entonces el stock no cambia

Escenario: HU-09 Salida confirmada
  Dado un producto con 8 unidades
  Cuando un operario confirma una salida de 3
  Entonces el stock baja a 5 y queda en el historial

Escenario: HU-09 Salida mayor que el stock
  Dado un producto con 5 unidades
  Cuando un operario intenta registrar una salida de 8
  Entonces se rechaza y el stock sigue en 5

Escenario: HU-10 Traspaso completo
  Dado un producto con 10 unidades en la ubicación de origen
  Cuando un operario traspasa 4 a otra ubicación
  Entonces quedan 6 en el origen y 4 en el destino, o no cambia nada

Escenario: HU-10 Traspaso mayor que el stock
  Dado un producto con 10 unidades en la ubicación de origen
  Cuando un operario intenta traspasar 12 a otra ubicación
  Entonces se rechaza y no cambia ninguna ubicación

Escenario: HU-11 Alerta de stock bajo
  Dado un producto con stock por encima de su mínimo
  Cuando una salida lo deja en el mínimo o por debajo
  Entonces se crea una alerta para el responsable de almacén

Escenario: HU-11 Alerta ya activa
  Dado un producto que ya tiene una alerta activa
  Cuando otra salida lo deja de nuevo en el mínimo o por debajo
  Entonces no se crea una segunda alerta para ese producto

Escenario: HU-12 Historial filtrado
  Dado un historial con movimientos de varios productos
  Cuando el responsable filtra por un producto y exporta
  Entonces el archivo contiene exactamente lo que ve en pantalla

Escenario: HU-12 Movimiento inalterable
  Dado un movimiento confirmado en el historial
  Cuando alguien intenta editarlo o borrarlo
  Entonces se rechaza y la corrección se hace con un ajuste

Escenario: HU-13 Etiqueta legible
  Dado un producto existente
  Cuando el responsable genera su etiqueta y alguien la escanea
  Entonces la aplicación identifica ese producto

Escenario: HU-13 Ubicación con formato incorrecto
  Dado una ubicación cuyo código no tiene el formato PAS-XX-EST-XX
  Cuando el responsable intenta generar su etiqueta
  Entonces se rechaza y no se genera la etiqueta

Escenario: HU-14 Ajuste autorizado
  Dado un recuento que difiere del stock registrado
  Cuando el responsable de almacén autoriza el ajuste
  Entonces el stock se corrige y queda registrado como ajuste

Escenario: HU-14 Ajuste sin autorizar
  Dado un recuento que difiere del stock registrado
  Cuando el ajuste no ha sido autorizado por el responsable de almacén
  Entonces el stock no cambia

Escenario: HU-15 Ticket válido
  Dado un archivo de ticket con el formato correcto
  Cuando un operario lo importa
  Entonces se crean las entradas pendientes de confirmar

Escenario: HU-15 Ticket inválido
  Dado un archivo de ticket con un formato incorrecto
  Cuando un operario lo importa
  Entonces se le avisa y no se crea ninguna entrada

Escenario: HU-16 Informe de reposición
  Dado productos con stock normal, bajo y sin stock
  Cuando el responsable abre el informe de reposición
  Entonces solo aparecen los de stock bajo y sin stock

Escenario: HU-16 Informe sin permiso
  Dado un operario con sesión iniciada
  Cuando intenta abrir el informe de reposición
  Entonces el servidor rechaza la petición

Escenario: HU-17 Contenido de una ubicación
  Dado una ubicación con varios productos
  Cuando un operario la consulta
  Entonces ve la lista de esos productos

Escenario: HU-17 Ubicación no válida
  Dado un código de ubicación que no tiene el formato PAS-XX-EST-XX
  Cuando un operario la consulta
  Entonces se le avisa y no se muestra ningún producto

Escenario: HU-18 Mensaje enviado
  Dado dos compañeros con sesión iniciada
  Cuando uno envía un mensaje al otro
  Entonces al otro le llega con el autor y la hora

Escenario: HU-18 Mensaje privado
  Dado un mensaje enviado entre dos compañeros
  Cuando un tercer usuario abre la mensajería
  Entonces no puede ver ese mensaje

Escenario: HU-19 Tarea asignada
  Dado un responsable que asigna una tarea a un operario
  Cuando el operario abre su agenda
  Entonces la tarea aparece en ella

Escenario: HU-19 Asignación sin permiso
  Dado un operario con sesión iniciada
  Cuando intenta asignar una tarea a un compañero
  Entonces el servidor rechaza la petición
```

### 2.3. Vinculación de historias y requisitos

**Aportación: Elena Sáez.**

Cada historia deriva del requisito funcional del mismo número, definido en el análisis de requisitos [16]. La siguiente tabla recoge además la regla de negocio que más la condiciona y su prioridad MoSCoW. Los requisitos no funcionales afectan a todas las historias, por lo que no se repiten en cada fila.

| Historia | Requisito | Reglas | Prioridad |
|---|---|---|---|
| HU-01 | RF-01 | RN-01 | Must |
| HU-02 | RF-02 | RN-08 | Must |
| HU-03 | RF-03 | RN-01, RN-07 | Must |
| HU-04 | RF-04 | RN-05 | Must |
| HU-05 | RF-05 | RN-02 | Must |
| HU-06 | RF-06 | RN-06, RN-07 | Must |
| HU-07 | RF-07 | RN-06, RN-09 | Must |
| HU-08 | RF-08 | RN-03, RN-04, RN-09 | Must |
| HU-09 | RF-09 | RN-03, RN-04, RN-09 | Must |
| HU-10 | RF-10 | RN-03, RN-04 | Should |
| HU-11 | RF-11 | RN-02, RN-10 | Must |
| HU-12 | RF-12 | RN-04 | Must |
| HU-13 | RF-13 | RN-05 | Should |
| HU-14 | RF-14 | RN-04, RN-08 | Should |
| HU-15 | RF-15 | RN-09 | Could |
| HU-16 | RF-16 | RN-02 | Should |
| HU-17 | RF-17 | RN-05 | Should |
| HU-18 | RF-18 | – | Could |
| HU-19 | RF-19 | – | Could |

### 2.4. Elaboración del diagrama UML

**Aportación: Elena Sáez.**

Las funcionalidades se han representado con diagramas de casos de uso de UML [17], que muestran quién usa el sistema y qué puede hacer cada perfil. Se han dividido en dos para facilitar la lectura, siguiendo el reparto del proyecto entre el panel de gestión de escritorio y la aplicación móvil [15]: el de la Figura 2.1 recoge al administrador y a los responsables, y el de la Figura 2.2, a los operarios.

![Casos de uso del panel de gestión](https://github.com/stockscan-team/stockscan-sga/blob/main/docs/diagrams/casos_de_uso_gestion.png?raw=true)

*Figura 2.1. Casos de uso del panel de gestión (administrador y responsables).*

![Casos de uso de la app móvil](https://github.com/stockscan-team/stockscan-sga/blob/main/docs/diagrams/casos_de_uso_operarios.png?raw=true)

*Figura 2.2. Casos de uso de la aplicación móvil (operarios).*

Los seis perfiles del proyecto aparecen como actores. Lo que comparten se ha agrupado en actores genéricos (*Usuario*, *Responsable* y *Operario*) mediante generalización, para no repetir las mismas relaciones. Los casos de uso se agrupan por zonas funcionales: acceso, catálogo y stock, control del almacén, escaneo y movimientos, y organización. No se ha representado el control de permisos por rol (HU-02), porque es una norma que se aplica en toda la aplicación y no una acción de un actor; tampoco hay actor «invitado», porque todo acceso exige iniciar sesión, ni actores externos, porque el proyecto no consume servicios de terceros [15]. Los diagramas se han elaborado con Graphviz [18].

### 2.5. Incorporación de diagramas al repositorio

**Aportación: Elena Sáez.**

Los diagramas de casos de uso están en la carpeta `docs/diagrams/` del repositorio `stockscan-sga`:

| Fichero | Contenido |
|---|---|
| [`casos_de_uso_gestion.png`](https://github.com/stockscan-team/stockscan-sga/blob/main/docs/diagrams/casos_de_uso_gestion.png) | Panel de gestión: administrador y responsables. |
| [`casos_de_uso_operarios.png`](https://github.com/stockscan-team/stockscan-sga/blob/main/docs/diagrams/casos_de_uso_operarios.png) | Aplicación móvil: operarios. |

Junto a cada imagen está su fuente de Graphviz, "[casos_de_uso_gestion.dot](https://github.com/stockscan-team/stockscan-sga/blob/main/docs/diagrams/casos_de_uso_gestion.dot)" y "[casos_de_uso_operarios.dot](https://github.com/stockscan-team/stockscan-sga/blob/main/docs/diagrams/casos_de_uso_operarios.dot)", para poder actualizar los diagramas cuando cambien los requisitos.

---

## 3. Diseño de base de datos (E/R, lógico, físico DDL y diccionario)

**Responsable:** Álvaro López de San Román (Backend y Data Lead) · Issue [#173](https://github.com/stockscan-team/stockscan-sga/issues/173).

**Objetivo y responsabilidad**

Como desarrollador backend del equipo, me encargo de diseñar la estructura de datos de StockScan SGA y de definir las reglas necesarias para mantener la información organizada y coherente.

El diseño parte de las funciones de la aplicación de escritorio y de la aplicación móvil para operarios. Primero se identifica qué información necesita cada función; después se definen las entidades, sus relaciones y las tablas que se crearán en SQLite.

El trabajo incluye:

- El modelo conceptual.
- El modelo lógico.
- El modelo físico.
- El script de creación de la base de datos.
- El diccionario de datos.
- Las comprobaciones de coherencia y funcionamiento.

Este apartado recoge las decisiones de diseño. La conexión de las aplicaciones con la base de datos y su comprobación se realizarán durante la implementación.

**Organización de los almacenes**

StockScan SGA se diseña para gestionar el inventario de una empresa que puede disponer de uno o varios almacenes.

Cada almacén tendrá sus propias ubicaciones. Una ubicación representará una posición identificable, como un pasillo y una estantería, y pertenecerá a un único almacén.

El catálogo de productos será común. Un mismo producto podrá estar repartido entre varias ubicaciones, por lo que las existencias se distinguirán por producto y ubicación.

Las entradas, salidas y traspasos permitirán conocer los cambios del inventario y el usuario responsable de cada operación. Los traspasos identificarán una ubicación de origen y otra de destino.

Esta organización permite incorporar nuevos almacenes sin duplicar el catálogo de productos. No se contempla la gestión de varias empresas en esta primera versión.

**Funciones incluidas**

| Función | Información necesaria |
|---|---|
| Acceso y perfiles | Usuarios, credenciales, roles y estado de las cuentas. |
| Inventario | Productos, categorías y códigos de identificación. |
| Organización del almacén | Almacenes y ubicaciones. |
| Control de existencias | Movimientos y límites de stock por producto y almacén. |
| Agenda | Turnos y tareas asignadas. |
| Asistencia | Fichajes de entrada y salida. |
| Comunicación | Mensajes del chat general. |
| Alertas | Existencias comparadas con los mínimos establecidos. |
| Etiquetas y escáner | Nombre y códigos de identificación de los productos. |

El escáner, las etiquetas y el panel de control utilizarán la información de estas entidades. No se crearán tablas únicamente por existir una pantalla con ese nombre.

**Límites de esta primera versión**

Se establecen las siguientes condiciones:

- Las cantidades de inventario se expresarán en unidades enteras.
- El chat será general, sin conversaciones privadas ni archivos adjuntos.
- Cada tarea tendrá un único responsable.
- Los traspasos representarán traslados completados.
- No se gestionará mercancía en tránsito entre almacenes.
- No se incluyen pedidos con varias líneas, proveedores, lotes ni caducidades.

Si el equipo incorpora alguna de estas funciones a los requisitos obligatorios, será necesario ampliar el modelo antes de aprobar su versión definitiva.

**Responsabilidad del backend**

StockScan no dispone actualmente de un servidor independiente. En este proyecto, el trabajo de backend comprende la lógica interna de la aplicación Java, los controladores y la capa de acceso a datos.

La organización prevista es la siguiente:

| Elemento | Responsabilidad |
|---|---|
| `DatabaseConnection` | Centralizar la apertura y configuración de las conexiones con SQLite. |
| DAO del paquete `model.dao` | Ejecutar las consultas y operaciones de persistencia. |
| Controladores y lógica de aplicación | Comprobar permisos, validar datos y coordinar las operaciones. |
| Base de datos | Aplicar las restricciones y reglas definidas en el esquema SQL. |

Las operaciones que deban confirmarse conjuntamente se realizarán dentro de una transacción, utilizando una misma conexión.

Esta distribución representa el diseño previsto; no significa que todas estas funciones estén implementadas.

La aplicación móvil no comparte automáticamente el archivo SQLite del escritorio. Para compartir información entre dispositivos haría falta un servicio común o un mecanismo de sincronización, cuya implementación queda fuera de esta tarea.

**Ubicación de los archivos**

Los archivos de esta tarea se organizan en dos carpetas del repositorio:

| Carpeta | Contenido |
|---|---|
| `database/` | Código SQL de creación de la base de datos y datos de prueba. |
| `docs/` | Documentación del diseño, diagramas, diccionario de datos e instrucciones de verificación. |

El script principal de creación se encuentra en `database/schema.sql`.

La memoria explica las decisiones tomadas y el funcionamiento del diseño. El código y la documentación detallada se consultan en estas carpetas, evitando repetir el script completo dentro del documento.

### 3.1. Diseño del modelo conceptual E/R

**Aportación: Álvaro López de San Román.**

**Identificación de las entidades**

Se han identificado diez entidades principales y una entidad asociativa, `ProductoAlmacén`, que permite configurar un producto en distintos almacenes.

| Entidad | Finalidad |
|---|---|
| Usuario | Identificar a las personas que utilizan la aplicación y su perfil. |
| Almacén | Representar los centros de almacenamiento de la empresa. |
| Ubicación | Identificar las posiciones dentro de cada almacén. |
| Categoría | Agrupar los productos por familias. |
| Producto | Mantener la ficha común de cada artículo. |
| ProductoAlmacén | Establecer los límites de stock de un producto en un almacén. |
| Movimiento | Registrar entradas, salidas y traspasos. |
| Turno | Organizar el horario previsto de trabajo. |
| Tarea | Registrar el trabajo asignado a una persona. |
| Fichaje | Registrar la entrada y salida reales del trabajador. |
| Mensaje | Conservar las comunicaciones del chat general. |

Los turnos y los fichajes se mantienen separados porque representan información diferente: el turno es una planificación y el fichaje es un registro de la actividad real.

**Relaciones del inventario**

| Relación | Regla de negocio |
|---|---|
| Almacén — Ubicación | Un almacén puede tener varias ubicaciones. Cada ubicación pertenece a un único almacén. |
| Categoría — Producto | Una categoría puede agrupar varios productos. Cada producto pertenece a una categoría. |
| Producto — ProductoAlmacén | Un producto puede configurarse en varios almacenes. |
| Almacén — ProductoAlmacén | Un almacén puede tener configurados varios productos. |
| Producto — Movimiento | Cada movimiento corresponde a un producto. Un producto puede tener varios movimientos. |
| Usuario — Movimiento | Cada movimiento tiene un responsable. Un usuario puede registrar varios movimientos. |
| Ubicación — Movimiento | Una ubicación puede intervenir como origen o destino en varios movimientos. |

La relación entre productos y almacenes es de muchos a muchos y se representa mediante `ProductoAlmacén`.

Cada registro de esta entidad corresponde a un único producto y a un único almacén. La misma combinación no podrá repetirse.

**Relaciones de organización y comunicación**

| Relación | Regla de negocio |
|---|---|
| Usuario — Turno | Cada turno pertenece a un usuario. |
| Almacén — Turno | Cada turno indica dónde se realizará el trabajo. |
| Usuario — Tarea | Cada tarea tiene un responsable asignado. |
| Almacén — Tarea | Cada tarea pertenece a un almacén. |
| Ubicación — Tarea | Una tarea puede referirse a una ubicación concreta o ser general. |
| Producto — Tarea | Una tarea puede referirse a un producto concreto o no necesitarlo. |
| Usuario — Fichaje | Cada fichaje corresponde a una persona. |
| Almacén — Fichaje | Cada fichaje indica dónde se registra. |
| Usuario — Mensaje | Cada mensaje tiene un autor. |

Si una tarea indica una ubicación, esta deberá pertenecer al almacén de la tarea.

Si indica un producto, ese producto deberá estar configurado en el almacén correspondiente.

**Reglas de inventario**

El catálogo de productos será común para toda la empresa. Un artículo tendrá una sola ficha, aunque se encuentre en varios almacenes.

Los límites de stock se definirán por producto y almacén:

| Producto | Almacén | Stock mínimo | Stock máximo |
|---|---|---:|---:|
| Tornillo M8 | Principal | 100 | 1.000 |
| Tornillo M8 | Secundario | 20 | 200 |

El mínimo será cero o positivo. El máximo deberá ser igual o superior al mínimo.

Las existencias actuales se calcularán a partir de los movimientos:

- Una entrada suma unidades en el destino.
- Una salida resta unidades en el origen.
- Un traspaso resta unidades en el origen y las suma en el destino.

`ProductoAlmacén` guardará los límites, no una segunda copia de las unidades actuales.

| Movimiento | Origen | Destino |
|---|---|---|
| Entrada | Sin ubicación interna de origen. | Obligatorio. |
| Salida | Obligatorio. | Sin ubicación interna de destino. |
| Traspaso | Obligatorio. | Obligatorio y diferente del origen. |

El almacén de origen o destino se conocerá mediante la ubicación correspondiente. No se repetirá ese dato en el movimiento.

En un traspaso entre almacenes se comprobarán las existencias del origen y el máximo permitido en el destino. Un traspaso entre ubicaciones del mismo almacén no modificará su cantidad total.

Los diagramas entidad-relación, con los atributos y las claves de cada entidad, se muestran en el apartado 3.2. Su código fuente en Mermaid está en `docs/database/diagramas/`.

### 3.2. Diseño del modelo lógico

**Aportación: Álvaro López de San Román.**

**Organización de las tablas**

El modelo lógico transforma las entidades en tablas e identifica sus campos y claves.

Se utilizan nombres en español, en singular y con guiones bajos: `almacen`, `producto_almacen` o `id_usuario`.

| Clave | Significado |
|---|---|
| PK | Clave primaria: identifica un registro. |
| FK | Clave foránea: relaciona un registro con otra tabla. |
| UK | Valor o combinación que no puede repetirse. |

Los diagramas se dividen en inventario y organización del equipo para facilitar su lectura. Las entidades repetidas son las mismas tablas, no copias independientes.

Los tipos `integer` y `text` anticipan su correspondencia con el modelo físico de SQLite.

**Diagrama del inventario**

```mermaid
erDiagram
    direction TB

    ALMACEN ||--o{ UBICACION : tiene
    CATEGORIA ||--o{ PRODUCTO : agrupa
    PRODUCTO ||--o{ PRODUCTO_ALMACEN : configura
    ALMACEN ||--o{ PRODUCTO_ALMACEN : contiene
    PRODUCTO ||--o{ MOVIMIENTO : aparece
    USUARIO ||--o{ MOVIMIENTO : registra
    UBICACION |o--o{ MOVIMIENTO : origen
    UBICACION |o--o{ MOVIMIENTO : destino

    ALMACEN {
        integer id_almacen PK
        text codigo UK
        text nombre
        text direccion
        integer activo
    }

    UBICACION {
        integer id_ubicacion PK
        integer id_almacen FK
        text codigo
        text descripcion
        integer activa
    }

    CATEGORIA {
        integer id_categoria PK
        text nombre UK
        text descripcion
    }

    PRODUCTO {
        integer id_producto PK
        integer id_categoria FK
        text codigo UK
        text codigo_barras UK
        text nombre
        integer activo
    }

    PRODUCTO_ALMACEN {
        integer id_producto PK, FK
        integer id_almacen PK, FK
        integer stock_minimo
        integer stock_maximo
    }

    USUARIO {
        integer id_usuario PK
        text nombre
        text correo UK
        text clave_hash
        text rol
        integer activo
    }

    MOVIMIENTO {
        integer id_movimiento PK
        integer id_producto FK
        integer id_usuario FK
        text tipo
        integer cantidad
        integer id_origen FK
        integer id_destino FK
        integer fecha
        text observaciones
    }
```

En `producto_almacen`, la clave primaria está formada conjuntamente por `id_producto` e `id_almacen`.

En `ubicacion`, el código es único dentro de cada almacén. La restricción corresponde a la pareja `id_almacen` y `codigo`; no al código por separado.

Las relaciones de origen y destino admiten cero o una ubicación por movimiento. Las combinaciones concretas se restringen según el tipo de operación.

**Diagrama de organización y comunicación**

En este segundo diagrama se muestran completos los campos de Turno, Tarea, Fichaje y Mensaje. Las entidades representadas anteriormente se resumen para evitar repetir toda su ficha.

```mermaid
erDiagram
    direction TB

    USUARIO ||--o{ TURNO : tiene
    ALMACEN ||--o{ TURNO : organiza
    USUARIO ||--o{ TAREA : realiza
    ALMACEN ||--o{ TAREA : contiene
    UBICACION |o--o{ TAREA : localiza
    PRODUCTO_ALMACEN |o--o{ TAREA : relaciona
    USUARIO ||--o{ FICHAJE : registra
    ALMACEN ||--o{ FICHAJE : localiza
    USUARIO ||--o{ MENSAJE : escribe

    USUARIO {
        integer id_usuario PK
        text nombre
        text correo UK
        text rol
    }

    ALMACEN {
        integer id_almacen PK
        text nombre
    }

    TURNO {
        integer id_turno PK
        integer id_usuario FK
        integer id_almacen FK
        integer inicio
        integer fin
    }

    TAREA {
        integer id_tarea PK
        integer id_usuario FK
        integer id_almacen FK
        integer id_ubicacion FK
        integer id_producto FK
        text titulo
        text descripcion
        integer prevista
        text estado
    }

    FICHAJE {
        integer id_fichaje PK
        integer id_usuario FK
        integer id_almacen FK
        integer entrada
        integer salida
    }

    MENSAJE {
        integer id_mensaje PK
        integer id_usuario FK
        text contenido
        integer fecha
    }

    UBICACION {
        integer id_ubicacion PK
        text codigo
    }

    PRODUCTO_ALMACEN {
        integer id_producto PK, FK
        integer id_almacen PK, FK
        integer stock_minimo
        integer stock_maximo
    }
```

La relación de Tarea con Producto y Almacén se comprueba conjuntamente en el modelo físico mediante una referencia a `producto_almacen`.

La relación con Ubicación también utiliza el almacén para impedir que una tarea señale una posición de otra nave.

**Normalización**

Se ha utilizado como referencia la explicación de normalización de Microsoft [19].

| Forma normal | Aplicación en el diseño |
|---|---|
| Primera forma normal | Cada columna contiene un solo valor. No se guardan listas de productos o ubicaciones dentro de un campo. |
| Segunda forma normal | Los datos dependen de la clave completa. En `producto_almacen`, los límites corresponden a la pareja de producto y almacén. |
| Tercera forma normal | Los datos descriptivos se mantienen en su entidad. Un movimiento no almacena otra copia del nombre o correo del usuario. |

Esta organización reduce la repetición de información y facilita su mantenimiento.

Por ejemplo, cambiar el nombre de una categoría requiere modificar una sola fila. Los productos mantienen su referencia a esa categoría.

**Conservación de referencias**

Las relaciones impiden eliminar registros que siguen siendo necesarios para interpretar otros datos.

Almacenes, ubicaciones, productos y usuarios disponen de un estado de actividad. Esta baja lógica permite conservar sus referencias.

El historial de movimientos no se modifica ni se elimina mediante las operaciones ordinarias de la aplicación. Una corrección requiere registrar una nueva operación válida.

### 3.3. Diseño del modelo físico

**Aportación: Álvaro López de San Román.**

**Motor seleccionado**

Se utiliza SQLite para esta primera versión.

El esquema requiere SQLite 3.37.0 o posterior porque emplea tablas `STRICT`, que comprueban que los valores puedan almacenarse con el tipo declarado [20].

El controlador JDBC utilizado por la aplicación Java deberá incorporar una versión de SQLite compatible con este requisito.

SQLite permite trabajar con un archivo local. No proporciona por sí mismo la sincronización entre el escritorio y el móvil. Además, admite un único escritor simultáneo, por lo que su adecuación deberá revisarse si aumenta significativamente la concurrencia [21].

**Tipos y convenciones**

| Información | Representación |
|---|---|
| Identificadores | `INTEGER PRIMARY KEY`, excepto la clave compuesta de `producto_almacen`. |
| Nombres, códigos y mensajes | `TEXT`. |
| Cantidades y límites | `INTEGER`. |
| Actividad | `INTEGER`: 1 para activo y 0 para inactivo. |
| Fechas | Segundos desde el 1 de enero de 1970 en UTC. |
| Datos opcionales | `NULL`. |
| Codificación | UTF-8. |

Los códigos de barras se guardan como texto para conservar los ceros iniciales.

Las fechas se convierten al formato y zona horaria adecuados al mostrarlas. Para revisar una fecha en UTC puede utilizarse [22]:

```sql
SELECT datetime(fecha, 'unixepoch')
FROM movimiento;
```

**Restricciones**

El script aplica `PRIMARY KEY`, `FOREIGN KEY`, `NOT NULL`, `UNIQUE`, `CHECK` y `DEFAULT` para definir la estructura y las condiciones de los datos [23].

Las claves foráneas deben activarse y comprobarse en cada conexión, antes de iniciar una transacción [24]:

```sql
PRAGMA foreign_keys = ON;
PRAGMA foreign_keys;
```

La segunda instrucción debe devolver `1`.

Las referencias usan `ON DELETE RESTRICT`. No se aplican borrados automáticos en cascada.

**Reglas automáticas**

Las reglas que requieren consultar otras filas o proteger el historial se implementan mediante triggers [25].

| Trigger | Finalidad |
|---|---|
| `validar_movimiento` | Comprobar actividad, configuración, existencias y máximo del destino, además de impedir reemplazos del historial. |
| `no_editar_movimiento` | Impedir cambios en movimientos registrados. |
| `no_borrar_movimiento` | Impedir el borrado de movimientos. |
| `no_cambiar_almacen` | Evitar que una ubicación con historial cambie de almacén. |
| `validar_maximo` | Impedir que el máximo se reduzca por debajo del stock actual. |
| `no_cambiar_configuracion` | Impedir cambios en las claves de una configuración. |
| `no_borrar_configuracion` | Conservar configuraciones que tengan historial. |
| `no_reemplazar_configuracion` | Exigir el uso de `UPDATE` para cambiar los límites, en lugar de reemplazar la fila. |

Un índice único parcial impide que un usuario tenga dos fichajes abiertos.

Estas medidas protegen las operaciones normales sobre los datos. No sustituyen los permisos de acceso al archivo ni el control de quién puede modificar el esquema.

**Tratamiento de elementos inactivos**

Se diferencia entre recibir unidades nuevas y retirar las que todavía quedan almacenadas.

| Elemento inactivo | Comportamiento |
|---|---|
| Usuario | No puede registrar movimientos. |
| Ubicación o almacén de destino | No puede recibir unidades. |
| Ubicación o almacén de origen | Puede vaciarse mediante una salida o un traspaso a un destino válido. |
| Producto | Solo permite salidas para retirar las unidades restantes. |

Estas excepciones no eliminan las demás validaciones: debe existir saldo suficiente y la operación debe realizarla un usuario autorizado.

La regla evita que una ubicación desactivada conserve unidades que no puedan retirarse. En el caso de un producto inactivo, el diseño permite retirarlo mediante salida, pero no redistribuirlo mediante traspaso.

**Vistas de consulta**

Las existencias se obtienen del historial para evitar almacenar cantidades independientes que puedan contradecirse.

| Vista | Finalidad |
|---|---|
| `existencias` | Calcular el saldo de cada producto por ubicación. |
| `stock_almacen` | Calcular el saldo de cada producto por almacén. |
| `alertas_stock` | Mostrar productos agotados o por debajo del mínimo. |

Una pareja producto–ubicación sin movimientos no aparece en `existencias`; su saldo se interpreta como cero.

`stock_almacen` incluye las parejas configuradas aunque todavía no hayan recibido mercancía. Por ello, un producto configurado y sin existencias puede aparecer como `AGOTADO`.

Las vistas son de lectura en este diseño. Las cantidades se modifican registrando movimientos.

### 3.4. Generación y verificación del script DDL

**Aportación: Álvaro López de San Román.**

**Creación y conservación del script**

El DDL completo se encuentra en `database/schema.sql`.

Este archivo contiene las instrucciones para crear las once tablas, los índices, las vistas y los triggers sobre una base vacía.

Los datos ficticios de demostración se mantienen separados del esquema, dentro de `database/`, para poder crear la estructura sin cargar ejemplos automáticamente.

Para revisar su ejecución se utiliza DB Browser for SQLite, que permite abrir la base, examinar su estructura y ejecutar consultas [26].

El script no debe ejecutarse de nuevo sobre una base que ya contenga las tablas del proyecto.

Si en el futuro existen datos reales y cambia el esquema, deberá prepararse una migración. No se sustituirá la base por una nueva sin conservar sus datos.

**Validaciones de la aplicación**

Los controladores y la capa de acceso a datos deberán comprobar:

- Que el usuario esté identificado y tenga permiso para la operación.
- Que no se puedan registrar movimientos en nombre de otra persona sin autorización.
- El formato y la normalización del correo.
- La creación y comprobación segura de las credenciales.
- Las longitudes de los textos y los mensajes de error.
- Las asignaciones de tareas y turnos.
- Los posibles solapamientos de turnos y fichajes cerrados.
- La prevención de operaciones repetidas por un doble envío.
- La configuración de cada conexión y el tratamiento de las transacciones.

El campo `clave_hash` no garantiza por sí solo un inicio de sesión seguro. Una cuenta con ese campo a `NULL` no debe poder acceder mediante contraseña.

**Plan de verificación del script**

**Plan de pruebas**

Las comprobaciones se realizarán en una base de pruebas con datos ficticios.

El ejemplo principal utiliza:

- Dos almacenes.
- Tres ubicaciones: dos en el principal y una en el secundario.
- Un producto configurado en ambos almacenes.
- Un usuario de prueba sin credencial de acceso.

| Prueba | Resultado esperado |
|---|---|
| Crear el esquema | Once tablas y tres vistas, sin errores. |
| Consultar el saldo inicial | Cero unidades en ambos almacenes. |
| Registrar una entrada de 100 unidades al principal | Saldos de 100 y 0. |
| Traspasar 30 unidades al secundario | Saldos de 70 y 30. |
| Retirar 10 unidades del secundario | Saldos de 70 y 20. |
| Traspasar 10 unidades entre ubicaciones del principal | El principal conserva 70 unidades. |
| Retirar más unidades de las disponibles | Operación rechazada. |
| Superar el máximo del destino | Operación rechazada. |
| Asignar una tarea a una ubicación de otro almacén | Operación rechazada. |
| Editar o borrar un movimiento | Operación rechazada. |
| Abrir dos fichajes del mismo usuario | Segundo fichaje rechazado. |
| Vaciar una ubicación inactiva hacia un destino válido | Operación permitida, si cumple las demás reglas. |
| Introducir unidades en un destino inactivo | Operación rechazada. |
| Registrar un movimiento con usuario inactivo | Operación rechazada. |
| Registrar una entrada o traspaso de un producto inactivo | Operación rechazada. |
| Registrar una salida de un producto inactivo | Permitida si existe saldo y se cumplen las demás condiciones. |

Las instrucciones de verificación se documentan en `docs/`. El esquema y los datos de demostración se conservan en `database/`.

**Comprobaciones de integridad**

Se ejecutarán las siguientes consultas [27]:

```sql
PRAGMA foreign_key_check;

PRAGMA integrity_check;
```

Resultados esperados:

- `foreign_key_check`: ninguna fila.
- `integrity_check`: una fila con el valor `ok`.

Estas consultas comprueban aspectos diferentes y no sustituyen las pruebas de las reglas de negocio ni la revisión de permisos.

**Scripts de verificación en el repositorio**

Las pruebas del plan se han guardado como scripts en `database/tests/` para poder repetirlas sobre una base recién creada:

| Script | Qué comprueba |
|---|---|
| `ejecución_inicial.sql` | Versión de SQLite, claves foráneas activas, tablas, vistas y saldo inicial. |
| `Prueba1_entrada.sql` | Entrada de 100 unidades en el almacén principal. |
| `Prueba2_raspaso_entre_almacenes.sql` | Traspaso de 30 unidades al almacén secundario. |
| `Prueba3_Salida.sql` | Salida de 10 unidades del almacén secundario. |
| `Prueba4_traspaso_interno.sql` | Traspaso entre ubicaciones del mismo almacén. |
| `PruebasActividad.sql` | Vaciado de una ubicación inactiva y rechazo de entradas en ella. |
| `Comprobación-de_integridad.sql` | `PRAGMA foreign_key_check` e `integrity_check`. |

Los resultados y las capturas de la ejecución de esta versión del esquema se recogen en el apartado 6.4.

### 3.5. Elaboración del diccionario de datos

**Aportación: Álvaro López de San Román.**

**Finalidad**

El diccionario describe el significado de cada columna y permite comprobar que la aplicación utiliza los datos de forma consistente.

Para cada campo se documenta:

- Nombre exacto.
- Tipo.
- Si admite `NULL`.
- Valor inicial.
- Clave o referencia.
- Significado.
- Restricciones aplicables.

También se identifica el responsable funcional de mantener la información.

El diccionario completo, con todas las tablas campo a campo, está en la issue [#173](https://github.com/stockscan-team/stockscan-sga/issues/173) (apartado 2.3.5) y acompaña al script SQL de `database/`. Ambos deben actualizarse juntos cuando cambie el esquema.

**Ejemplos de interpretación**

| Campo | Tipo | Admite NULL | Significado y regla |
|---|---|---|---|
| `ubicacion.id_almacen` | INTEGER | No | Identifica el almacén al que pertenece la ubicación. |
| `producto.codigo_barras` | TEXT | Sí | Código de barras único cuando exista; conserva ceros iniciales. |
| `producto_almacen.stock_minimo` | INTEGER | No | Umbral de aviso de un producto en un almacén. |
| `movimiento.cantidad` | INTEGER | No | Entre 1 y 1.000.000 unidades. |
| `movimiento.id_origen` | INTEGER | Sí | Obligatorio en salidas y traspasos; ausente en entradas. |
| `movimiento.id_destino` | INTEGER | Sí | Obligatorio en entradas y traspasos; ausente en salidas. |
| `tarea.id_ubicacion` | INTEGER | Sí | Ubicación concreta de la tarea, si la necesita. |
| `fichaje.salida` | INTEGER | Sí | Permanece a `NULL` mientras el fichaje esté abierto. |
| `mensaje.contenido` | TEXT | No | Texto de entre 1 y 2.000 caracteres después de aplicar `trim`. |
| `alertas_stock.estado` | TEXT calculado | No en el resultado previsto | `BAJO` o `AGOTADO`. No es una columna almacenada en una tabla. |

Estos ejemplos muestran cómo debe interpretarse el diccionario, pero no sustituyen su contenido completo.

**Mantenimiento**

Para revisar la estructura real se utilizarán las consultas de metadatos de SQLite [27]:

```sql
PRAGMA table_info(producto);
PRAGMA foreign_key_list(producto);

PRAGMA table_info(tarea);
PRAGMA foreign_key_list(tarea);
```

La comprobación técnica se complementará con una revisión del significado de los campos. Una columna puede tener el tipo correcto y, aun así, estar mal explicada o utilizarse para una finalidad diferente de la prevista.

Cuando se modifique una tabla deberán revisarse también el modelo lógico, el diccionario y las pruebas relacionadas.

### 3.6. Comprobación de coherencia de los modelos

**Aportación: Álvaro López de San Román.**

**Coherencia entre los modelos**

| Elemento | Modelo conceptual | Aplicación en el esquema |
|---|---|---|
| Almacén y ubicación | Cada ubicación pertenece a un almacén. | Clave foránea y código único por almacén. |
| Categoría y producto | Cada producto pertenece a una categoría. | Referencia desde `producto` a `categoria`. |
| ProductoAlmacén | Configura un producto en un almacén. | Clave primaria compuesta y límites de stock. |
| Movimiento | Relaciona producto, responsable y ubicaciones. | Claves foráneas, condiciones de origen y destino y validación de saldos. |
| Turno y fichaje | Se vinculan a usuario y almacén. | Referencias obligatorias y comprobaciones de fechas. |
| Tarea | Tiene responsable y almacén; producto y ubicación son opcionales. | Referencias simples y compuestas. |
| Mensaje | Tiene un autor. | Referencia a `usuario`. |
| Existencias | Se obtienen de las operaciones. | Vistas calculadas a partir de `movimiento`. |

En Tarea, las referencias compuestas añaden una condición del negocio: no basta con que el producto o la ubicación existan; deben corresponder al almacén de la tarea.

**Correspondencia con las pantallas**

La siguiente tabla indica cómo se prevé utilizar el esquema desde las vistas. No acredita que las consultas estén conectadas todavía.

| Pantalla | Tablas o vistas principales | Uso previsto |
|---|---|---|
| `Login` | `usuario` | Identificar la cuenta y comprobar credenciales y actividad. |
| `DashboardPanel` | `stock_almacen`, `alertas_stock`, `movimiento` | Mostrar resúmenes y operaciones recientes. |
| `StockPanel` | `producto`, `categoria`, `producto_almacen`, `stock_almacen` | Consultar artículos y cantidades por almacén. |
| `MapaAlmacenPanel` | `almacen`, `ubicacion`, `existencias` | Mostrar posiciones y existencias. |
| `AlertasPanel` | `alertas_stock`, `producto`, `almacen` | Consultar productos con stock bajo o agotado. |
| `TrazabilidadPanel` | `movimiento`, `usuario`, `producto`, `ubicacion` | Mostrar el historial y sus responsables. |
| `EtiquetasPanel` | `producto` | Obtener nombre y códigos. |
| `AgendaPanel` | `turno`, `tarea` | Consultar planificación y actividades. |
| `EquipoPanel` | `usuario`, `fichaje` | Consultar trabajadores y fichajes abiertos. |
| `ChatPanel` | `mensaje`, `usuario` | Mostrar mensajes con su autor. |

Las clases de la aplicación deberán adaptarse al modelo aprobado. Los cambios de nombre o estructura se revisarán antes de modificar el código que ya las utiliza.

**Evidencias y estado de revisión**

Se conservarán capturas de:

- La estructura creada.
- Los saldos después de las operaciones válidas.
- Los errores esperados en las operaciones rechazadas.
- La retirada de stock desde una ubicación inactiva.
- Las comprobaciones de integridad.

Los resultados de la ejecución de esta versión del esquema se recogen en el apartado 6.4. Las pruebas de versiones anteriores no se utilizarán como evidencia de las reglas actuales.

| Elemento | Estado de esta memoria |
|---|---|
| Alcance y entidades | Documentados. |
| Relaciones y modelo lógico | Documentados. |
| Modelo físico y DDL | Definidos en el script correspondiente. |
| Diccionario de datos | Documentado junto al esquema. |
| Plan de verificación | Definido. |
| Ejecución local de esta versión | Realizada. Resultados en el apartado 6.4. |
| Revisión del equipo | Pendiente de aprobación. |
| Conexión con Swing y Flutter | Pendiente de implementación. |

Como responsable de backend, me corresponde presentar el diseño, resolver las incidencias encontradas y mantener la correspondencia entre las tablas, el código y la documentación.

La revisión de calidad deberá comprobar el resultado antes de dar por cerrada la tarea.

---

## 4. Visión general, arquitectura software y comunicación entre componentes

**Responsables:** Ángel Luis Sánchez (Frontend Lead y Scrum Master) y Álvaro López de San Román (Backend y Data Lead) · Issue [#171](https://github.com/stockscan-team/stockscan-sga/issues/171).

Este apartado describe cómo se organiza StockScan SGA por dentro: qué aplicaciones lo forman, qué patrón sigue cada una, qué componentes hay y cómo se pasan la información. Nos repartimos el trabajo por capas: yo me encargué de la visión general, los componentes y la parte de interfaz, y Álvaro de la capa de acceso a datos, las validaciones y las transacciones. El patrón y los diagramas de secuencia los hicimos entre los dos. La documentación completa está en `docs/architecture/ArquitecturaFrontend.md` y `docs/architecture/ArquitecturaBackend.md`.

### 4.1. Definición de la visión general

**Aportación: Ángel Luis Sánchez.**

StockScan SGA es un sistema de gestión de almacenes pensado para digitalizar el control de inventario, la trazabilidad de los movimientos (entradas, salidas y traspasos) y la coordinación del equipo en el almacén. El sistema se divide en dos aplicaciones cliente, adaptadas a perfiles de uso distintos, y una capa de datos local:

1. **StockScanE (escritorio, Java 21 + Swing).** Es la aplicación de gestión: supervisión de stock, mapa de estanterías, trazabilidad, alertas, etiquetas, informes y coordinación del equipo. Sigue el patrón MVC + DAO e integra nuestro componente visual propio (`stockscan-componente`), que se comunica por eventos. La usan el administrador y los responsables (USR-01 a USR-03).
2. **StockScanM (móvil, Flutter / Dart).** Es la aplicación de los operarios (USR-04 a USR-06): consultas rápidas de inventario, escaneo con la cámara (`mobile_scanner`), entradas, salidas, traspasos, chat y agenda del turno. En esta fase trabaja con el estado en memoria, para validar los flujos y la interfaz.
3. **Capa de datos (SQLite).** Definida en `database/schema.sql` con tablas `STRICT`, integridad referencial (`PRAGMA foreign_keys = ON`) y reglas de validación en el propio esquema (apartado 3).

```mermaid
flowchart TB
    subgraph Escritorio["StockScanE (Java 21 · Swing)"]
        VE["Vistas y componente StockScan\n(pages / components / events)"]
        CE["Controladores\n(controller)"]
        ME["Modelo y DAO\n(model / model.dao)"]
    end

    subgraph Datos["Persistencia local"]
        DB[("SQLite\n(database/schema.sql)")]
    end

    subgraph Movil["StockScanM (Flutter · Dart)"]
        PM["Pantallas y widgets\n(pantallas / componentes)"]
        EM["Estado en memoria\n(modelos/sesion.dart)"]
    end

    VE <-->|"StockScanEvent / Listeners"| CE
    CE <-->|"Objetos del modelo"| ME
    ME <-->|"SQL parametrizado (JDBC)"| DB
    PM <-->|"Eventos táctiles / cámara / setState"| EM
```

*Figura 4.1. Visión general de la arquitectura de StockScan SGA. Elaboración propia.*

**Alcance de esta fase.** No hay un servidor central desplegado. StockScanE trabaja contra SQLite en local y StockScanM mantiene su estado en memoria, así que las dos aplicaciones funcionan de forma independiente. La sincronización entre escritorio y móvil se plantea como una evolución futura mediante un servicio o API común (apartado 4.4).

### 4.2. Justificación del patrón arquitectónico

**Aportación: Ángel Luis Sánchez y Álvaro López de San Román.**

**MVC + DAO en StockScanE.** En la aplicación de escritorio se combina el patrón Modelo-Vista-Controlador con objetos de acceso a datos (DAO):

- **Vista (`com.stockscan.view`):** pantallas Swing (`pages`), componentes reutilizables (`components`) y eventos propios (`events`). Solo muestra información, recoge las acciones del usuario y emite eventos.
- **Controlador (`com.stockscan.controller`):** recibe las acciones de la vista, valida la sesión, los permisos y los datos, coordina las llamadas a los DAO y decide qué respuesta visual se muestra.
- **Modelo (`com.stockscan.model`):** entidades del dominio (`Producto`, `Estanteria`, `Movimiento`, `Alerta`, `Operario`, `MensajeChat`) sin dependencias de la interfaz.
- **DAO (`com.stockscan.model.dao`):** reúne las consultas y operaciones sobre SQLite (`DatabaseConnection`, `ProductoDAO`), de forma que no hay SQL en las pantallas ni en los controladores. Por ejemplo, `ProductoDAO` permite consultar productos sin escribir SQL en `StockPanel`.

| Criterio | Beneficio en StockScan SGA |
|---|---|
| Desacoplamiento | Se pueden cambiar las pantallas Swing o las consultas SQL sin afectar al resto de capas. |
| Trabajo en paralelo | El equipo se reparte por roles (interfaz, controladores, acceso a datos y base de datos) sin bloquearse. |
| Testabilidad | Los eventos del componente visual y la lógica se prueban con JUnit sin depender de la base de datos. |
| Reutilización | El componente propio (`stockscan-componente-1.0.0.jar`) se integra mediante un contrato estable de eventos (`StockScanEvent` y `StockScanListener`). |
| Mantenibilidad | El control de errores y de transacciones se centraliza en la capa de datos, en lugar de repetirse en cada formulario. |

**Organización modular en StockScanM.** En Flutter se sigue una organización por responsabilidades (`pantallas`, `componentes`, `modelos` y `tema`), con el estado gestionado mediante `StatefulWidget` y `setState` sobre `lib/modelos/sesion.dart`. Así se evita sobredimensionar un prototipo funcional, la curva de aprendizaje es baja para un equipo que empieza con Flutter, y más adelante se puede añadir un gestor de estado o una capa de repositorio/API sin rehacer las pantallas.

### 4.3. Identificación de componentes y módulos

**Aportación: Ángel Luis Sánchez.**

**Módulos de StockScanE**

| Módulo o paquete | Elementos principales | Responsabilidad |
|---|---|---|
| Raíz (`com.stockscan`) | `MainFrame` | Ventana principal que contiene la aplicación. |
| Vista: páginas (`view.pages`) | `Login`, `DashboardPanel`, `StockPanel`, `MapaAlmacenPanel`, `TrazabilidadPanel`, `AlertasPanel`, `EtiquetasPanel`, `AgendaPanel`, `ChatPanel`, `EquipoPanel` | Pantallas funcionales (Swing con formularios `.form` de NetBeans). |
| Vista: componentes (`view.components`) | `BasePanel`, `ComponenteStockScan`, `ComponenteAccionStockScan`, `FeedbackStockScan`, `VisorInformePanel` | Componentes reutilizables, *feedback* visual y visor de informes de JasperReports. |
| Vista: eventos (`view.events`) | `StockScanEvent`, `StockScanListener` | Contrato de comunicación desacoplada entre componentes y controladores. |
| Controladores (`controller`) | `MainController`, `StockController`, `ChatController`, `FeedbackController` | Navegación, validaciones previas y coordinación con el modelo y los DAO. |
| Modelo (`model`) | `Producto`, `Estanteria`, `Movimiento`, `Alerta`, `Operario`, `MensajeChat` | Entidades de negocio del almacén. |
| Persistencia (`model.dao`) | `DatabaseConnection`, `ProductoDAO` (y los DAO futuros de movimientos, usuarios, etc.) | Conexiones centralizadas a SQLite, consultas parametrizadas y transacciones. |
| Servicios (`service`) | `ServicioInformeInventario` y los paquetes `filtros`, `totales`, `graficos`, `pdf` y `plantillas` | Generación, filtrado, cálculos y exportación de informes (desarrollados en el Sprint 04 de DII). |

**Módulos de StockScanM (`StockScanM/lib/`)**

| Módulo | Elementos principales | Responsabilidad |
|---|---|---|
| Entrada y tema | `main.dart`, `main_vista_previa.dart`, `tema.dart` | Arranque (normal y vista previa) y paleta de estilos. |
| Pantallas (`pantallas/`) | `acceso.dart`, `principal.dart`, `inventario.dart`, `operaciones.dart`, `camara.dart`, `chat.dart`, `agenda.dart` | Vistas táctiles de los operarios, incluido el escaneo con `mobile_scanner`. |
| Componentes (`componentes/`) | `comunes.dart`, `marco_adaptable.dart` | Tarjetas, etiquetas, avisos y contenedor adaptable a distintas pantallas. |
| Estado local (`modelos/`) | `sesion.dart` | Catálogo, movimientos, mensajes y agenda en memoria. |

**Base de datos y pruebas**

- **Persistencia (`database/`):** `schema.sql`, `datos_prueba.sql`, `comprobacion_inicial.sql` y los scripts de verificación de `database/tests/` (entrada, traspasos, salida, actividad e integridad).
- **Pruebas:** JUnit 5 en `StockScanE/src/test/java` (eventos, componentes e informes) y pruebas de Flutter en `StockScanM/test` (`login_test.dart`, `sesion_test.dart`).

Álvaro completó esta identificación con las responsabilidades de la capa de datos:

| Componente | Responsabilidad |
|---|---|
| Controladores | Comprobar la sesión, los permisos y los datos recibidos, y coordinar la operación. |
| Objetos del modelo | Representar y transportar los datos de productos, usuarios, movimientos y otras entidades. |
| DAO | Ejecutar consultas parametrizadas y transformar sus resultados en datos de la aplicación. |
| `DatabaseConnection` | Centralizar la apertura y configuración de las conexiones con SQLite. |
| SQLite | Guardar la información y aplicar las restricciones del esquema. |

En el código ya existen `DatabaseConnection`, `ProductoDAO` y `StockController`; su funcionamiento con el esquema definitivo se comprobará al implementarlos. Para completar las funciones habrá que añadir el acceso a movimientos, usuarios, tareas, turnos, fichajes y mensajes, que se incorporará de forma progresiva sin dar por creadas clases que todavía no existen.

### 4.4. Comunicación entre componentes

**Aportación: Álvaro López de San Román.** El flujo general de la interfaz lo describí yo (Ángel) en la documentación de frontend.

**Flujo en StockScanE.** La comunicación entre capas es unidireccional y se basa en eventos. La vista nunca accede a la base de datos y el DAO nunca muestra ventanas:

1. **Interacción en la vista.** El usuario hace una acción en un panel (`StockPanel`, `MapaAlmacenPanel`…) o en un `ComponenteStockScan`.
2. **Emisión del evento.** El componente crea un `StockScanEvent` y avisa a los `StockScanListener` registrados, que son los controladores.
3. **Validación en el controlador.** El controlador comprueba la sesión, los permisos y el formato de los datos.
4. **Acceso a datos.** Si todo es correcto, el controlador llama al DAO, que pide una conexión a `DatabaseConnection` (con las claves foráneas activadas), ejecuta la consulta o la transacción y devuelve los datos o el error.
5. **Respuesta visual.** El controlador interpreta el resultado y actualiza la vista o muestra la confirmación o el motivo del rechazo con `FeedbackController` / `FeedbackStockScan`.

```mermaid
flowchart TB
    C["Controladores"] --> D["DAO"]
    C --> M["Objetos del modelo"]
    D --> M
    D --> CN["DatabaseConnection"]
    CN --> B[("SQLite")]
    D --> B
```

*Figura 4.2. Dependencias entre los componentes de la capa de datos. Elaboración de Álvaro López.*

**Validaciones.** Las comprobaciones se reparten entre la aplicación y la base de datos. La validación previa permite explicar al usuario qué tiene que corregir; las restricciones de SQLite protegen los datos aunque falle una comprobación anterior.

| Comprobación | Responsable |
|---|---|
| Sesión válida | Lógica de sesión y controlador. |
| Permiso para la operación | Controlador. |
| Formato de los datos recibidos | Controlador. |
| Usuario responsable del movimiento | Se obtiene de la sesión, nunca de un campo editable. |
| Consultas parametrizadas | DAO. |
| Existencia de los registros relacionados | Claves foráneas de SQLite. |
| Cantidad y tipo de movimiento | Restricciones del esquema y validación previa. |
| Saldo suficiente y máximo permitido | Reglas de inventario de SQLite. |
| Confirmación o cancelación de los cambios | Capa de acceso a datos. |

**Conexiones y transacciones.** Las conexiones se abren solo desde `DatabaseConnection`; cada una usa el archivo SQLite configurado, activa las claves foráneas antes de iniciar una transacción y cierra sus recursos al terminar. Una operación solo se comunica como guardada después de confirmar la transacción. Un traspaso se guarda en una sola fila de movimiento con origen y destino, y las existencias se calculan a partir de los movimientos, así que no hay dos saldos que actualizar por separado.

**Gestión de errores.** El acceso a datos comunica los errores al controlador sin mostrarlos en ventanas:

| Situación | Tratamiento |
|---|---|
| Datos incorrectos | Rechazar la solicitud antes de guardar. |
| Existencias insuficientes | Informar del rechazo y conservar el saldo. |
| Máximo de stock superado | Rechazar la operación. |
| Registro relacionado inexistente | Indicar que hay que revisar los datos. |
| Base no disponible | Informar de que la operación no se ha podido completar. |
| Error en la transacción | Cancelar cuando corresponda y no comunicar éxito. |

**Relación con el *feedback* visual.** Recibir un `StockScanEvent` solo indica que el usuario ha hecho una acción en el componente, no que se hayan guardado datos. Si la acción registra un movimiento, el controlador tiene que validar, llamar al DAO y esperar al resultado; la confirmación que ve el usuario depende de la base de datos y no solo del evento.

**Flujo en StockScanM.** El operario interactúa con una pantalla o lee un código con `camara.dart`; la pantalla valida la operación, actualiza los datos temporales de `lib/modelos/sesion.dart` y `setState` reconstruye los widgets afectados.

**Entre escritorio y móvil.** Ahora mismo no hay comunicación entre StockScanE y StockScanM, porque SQLite es un archivo local del escritorio. Para conectarlos más adelante habrá que exponer un servicio intermedio (API REST sobre HTTP/JSON) que centralice la autenticación y los datos compartidos. Esta es la principal limitación de la arquitectura actual y está recogida también en el diseño de seguridad (apartado 5.7).

### 4.5. Elaboración de diagramas de secuencia

**Aportación: Ángel Luis Sánchez y Álvaro López de San Román.**

Hemos representado tres flujos con diagramas de secuencia UML. El primero, que preparé yo, resume el recorrido de cualquier acción de la interfaz. Los otros dos, de Álvaro, detallan los dos flujos críticos de datos: la consulta del inventario y el registro de un movimiento. Los nombres de las operaciones describen el comportamiento previsto; no son métodos ya implementados.

**Flujo general de una acción en StockScanE**

```mermaid
sequenceDiagram
    actor U as Usuario
    participant V as Vista / ComponenteStockScan
    participant C as Controlador
    participant D as DAO
    participant DB as SQLite

    U->>V: Acción (escaneo / filtro / movimiento)
    V->>C: Emite StockScanEvent (StockScanListener)
    C->>C: Valida sesión, permisos y datos
    alt Datos válidos
        C->>D: Solicita operación con modelo
        D->>DB: Obtiene conexión y ejecuta SQL/transacción
        DB-->>D: Resultado o error de restricción
        D-->>C: Devuelve datos o estado de error
        C-->>V: Actualiza vista y muestra feedback
    else Datos inválidos
        C-->>V: Muestra aviso de validación
    end
```

*Figura 4.3. Secuencia general de una acción del usuario en StockScanE. Elaboración propia.*

**Consulta del inventario**

El controlador pide los productos y las existencias del almacén seleccionado y el DAO ejecuta una consulta parametrizada. Una consulta sin productos es un resultado válido y se distingue de un error de acceso a la base de datos.

```mermaid
sequenceDiagram
    participant C as StockController
    participant D as ProductoDAO
    participant B as SQLite

    C->>C: Comprueba acceso y filtros

    alt Solicitud válida
        C->>D: Solicita inventario del almacén
        D->>B: Ejecuta consulta parametrizada

        alt Consulta correcta
            B-->>D: Devuelve registros
            D-->>C: Devuelve datos del inventario
        else Error de consulta
            B-->>D: Informa del error
            D-->>C: Comunica fallo de acceso a datos
        end
    else Solicitud incorrecta
        C->>C: Prepara respuesta de validación
    end
```

*Figura 4.4. Secuencia de consulta del inventario. Elaboración de Álvaro López.*

**Registro de un movimiento**

El controlador comprueba la solicitud y toma de la sesión el usuario responsable. El DAO registra la operación dentro de una transacción y SQLite aplica las restricciones de inventario.

```mermaid
sequenceDiagram
    participant C as Controlador
    participant D as DAO de movimientos
    participant B as SQLite

    C->>C: Comprueba sesión, permisos y datos

    alt Solicitud válida
        C->>D: Solicita registrar movimiento
        D->>B: Inicia transacción
        D->>B: Inserta movimiento
        B->>B: Comprueba referencias, actividad y stock

        alt Movimiento aceptado
            B-->>D: Inserción correcta
            D->>B: Confirma transacción

            alt Confirmación correcta
                B-->>D: Cambios confirmados
                D-->>C: Devuelve operación guardada
            else Error al confirmar
                B-->>D: Informa del error
                D->>B: Cancela si la transacción sigue abierta
                D-->>C: Comunica fallo de guardado
            end
        else Movimiento rechazado
            B-->>D: Comunica restricción incumplida
            D->>B: Cancela transacción
            D-->>C: Comunica el motivo del rechazo
        end
    else Solicitud incorrecta
        C->>C: Prepara respuesta de validación
    end
```

*Figura 4.5. Secuencia de registro de un movimiento. Elaboración de Álvaro López.*

### 4.6. Incorporación de diagramas al repositorio

**Aportación: Ángel Luis Sánchez.**

He dejado la documentación y los diagramas de arquitectura en la carpeta `docs/architecture/` del repositorio, dividida en dos documentos que se enlazan entre sí:

| Archivo | Contenido |
|---|---|
| [`docs/architecture/ArquitecturaFrontend.md`](https://github.com/stockscan-team/stockscan-sga/blob/main/docs/architecture/ArquitecturaFrontend.md) | Visión general, patrón y justificación, componentes y módulos, comunicación en escritorio y móvil, y diagrama de secuencia general. |
| [`docs/architecture/ArquitecturaBackend.md`](https://github.com/stockscan-team/stockscan-sga/blob/main/docs/architecture/ArquitecturaBackend.md) | Organización del acceso a datos, validaciones, conexiones y transacciones, diagramas de secuencia de consulta y de registro de movimientos, y gestión de errores. |

Los diagramas están escritos en Mermaid dentro de los propios documentos, de modo que GitHub los dibuja directamente y se pueden modificar como texto cuando cambie el diseño, sin tener que regenerar imágenes.

Al elaborar la matriz de trazabilidad (apartado 6.1, incoherencia I-06) vi que estos documentos todavía citan las rutas anteriores a la migración a Maven (`StockScanE/src/com/stockscan` y `StockScanE/test`), que ahora son `StockScanE/src/main/java/com/stockscan` y `StockScanE/src/test/java`. En esta memoria ya aparecen las rutas nuevas; queda pendiente actualizarlas en `docs/architecture/`.

---

## 5. Diseño de seguridad (RBAC, RGPD, validaciones) e integraciones/APIs

**Responsables:** Álvaro López de San Román (Backend) y Carmen Monge (DevOps y QA Engineer) · Issue [#174](https://github.com/stockscan-team/stockscan-sga/issues/174). Documento completo: [`docs/security/DisenoSeguridad.md`](https://github.com/stockscan-team/stockscan-sga/blob/main/docs/security/DisenoSeguridad.md).

**Objetivo**

Definir cómo se protegerá el acceso a StockScan, qué operaciones podrá realizar cada perfil y cómo se tratarán los datos de usuarios e inventario.

Como desarrollador backend, me encargo del diseño de autenticación, autorización, validaciones y comunicación de errores.

DevOps y QA completará las medidas del entorno, la gestión operativa de secretos, las copias de seguridad y su verificación.

Las medidas descritas son requisitos para la implementación. Este documento no acredita que estén programadas ni que el sistema haya superado pruebas de seguridad.

**Alcance y límites**

La arquitectura prevista utiliza una aplicación Java de escritorio con acceso a SQLite. No existe un servidor independiente que centralice la seguridad.

Los permisos de la aplicación controlan las operaciones realizadas a través de StockScan. Sin embargo, una persona que pueda modificar directamente el archivo SQLite puede saltarse esos controles.

Por ello, la protección también depende de los permisos del sistema operativo y del acceso al equipo, medidas que revisará DevOps y QA.

SQLite no cifra automáticamente el archivo por utilizar una contraseña de acceso a StockScan.

La aplicación móvil no comparte automáticamente la base de datos del escritorio. Una futura comunicación entre dispositivos requerirá un diseño específico de autenticación, permisos y transporte seguro.

**Reparto de responsabilidades**

| Área | Álvaro — Backend | Carmen — DevOps |
|---|---|---|
| Autenticación | Diseñar la comprobación de credenciales y la sesión. | Revisar configuración y procedimiento de alta inicial. |
| Permisos | Definir la matriz y los controles por operación. | Revisar su coherencia y preparar comprobaciones. |
| Protección de datos | Identificar datos y limitar su uso en consultas y registros. | Definir protección de archivos, accesos y conservación operativa. |
| Credenciales | Definir almacenamiento y comprobación de contraseñas. | Definir custodia de secretos y actuación ante filtraciones. |
| Copias | Identificar los datos que deben recuperarse. | Concretar almacenamiento, ejecución y restauración. |
| Errores | Diseñar validaciones y respuestas de la aplicación. | Revisar los registros técnicos y sus permisos. |
| Integraciones | Documentar las necesidades de comunicación. | Revisar dependencias y configuración. |
| Aprobación | Corregir los problemas de mi parte. | Coordinar la revisión DevOps y QA. |

Este reparto se revisará conjuntamente antes de cerrar la tarea.

### 5.1. Diseño de autenticación y autorización

**Aportación: Álvaro López de San Román.**

**Autenticación: comprobar quién accede**

**Acceso mediante correo y contraseña**

El acceso previsto utiliza el correo y la contraseña de una cuenta existente.

El proceso será:

1. Recibir los datos introducidos.
2. Comprobar que los campos obligatorios están informados.
3. Buscar la cuenta mediante una consulta parametrizada.
4. Comprobar que está activa y tiene una credencial configurada.
5. Verificar la contraseña.
6. Crear la sesión si todas las comprobaciones son correctas.

Un valor `NULL` en `clave_hash` significa que no existe una contraseña configurada. No debe permitir entrar con una contraseña vacía.

Para un correo inexistente, una contraseña incorrecta o una cuenta inactiva se utilizará el mismo mensaje:

> No se ha podido iniciar sesión. Revisa tus credenciales.

Esta respuesta evita indicar mediante el mensaje si una cuenta existe. La recomendación se recoge en OWASP [28].

**Contraseñas**

Las contraseñas no se almacenarán como texto legible ni mediante un SHA-256 simple.

Para la implementación Java se propone PBKDF2-HMAC-SHA-256, con una sal aleatoria distinta por contraseña y un coste inicial de 600.000 iteraciones. Se medirá su tiempo de ejecución en el equipo de pruebas.

La elección busca utilizar un mecanismo disponible en Java. OWASP recomienda preferentemente Argon2id y también documenta PBKDF2; no se presenta PBKDF2 como su primera opción general [5].

El campo `clave_hash` guardará una representación que incluya:

- Identificador del algoritmo.
- Número de iteraciones.
- Sal.
- Resultado del cálculo.

La comprobación utilizará funciones adecuadas de comparación, sin registrar la contraseña ni el hash en la consola.

El alta y la recuperación de cuentas serán operaciones autorizadas. No habrá contraseñas universales ni cuentas administrativas con credenciales escritas en el código.

El procedimiento concreto de entrega de una nueva credencial se acordará con DevOps antes de implementar la recuperación.

**Sesión**

La sesión mantendrá en memoria el identificador de usuario y su rol. No guardará la contraseña.

Se cerrará al salir de la aplicación o al pulsar «Cerrar sesión». Se propone además cerrarla tras 15 minutos de inactividad.

Antes de una operación protegida se comprobará que la cuenta continúa activa y se consultará el rol vigente. De esta manera, una desactivación o un cambio de permisos no dependerán únicamente del estado conservado al iniciar sesión.

**Intentos fallidos**

Se propone una espera temporal de 15 minutos después de cinco intentos fallidos consecutivos por cuenta.

Son valores del proyecto pendientes de revisión, no cifras exigidas por OWASP. La fuente recomienda limitar los intentos y considerar los riesgos de bloqueo [28].

El esquema actual no incluye el estado necesario para mantener este control entre reinicios. Antes de implementarlo habrá que definir su almacenamiento.

Un contador solo en memoria no ofrecería esa garantía.

**Autorización: comprobar qué puede hacer cada usuario**

Se utilizarán los roles `OPERARIO`, `SUPERVISOR` y `ADMIN`.

La regla será denegar una operación cuando no exista un permiso explícito. Cada perfil recibirá únicamente los permisos necesarios para sus funciones, siguiendo el principio de mínimo privilegio [1].

Los controles se realizarán antes de ejecutar la operación de datos. Ocultar un botón ayuda a presentar la interfaz, pero no sustituye la comprobación del permiso.

### 5.2. Elaboración de la matriz de permisos RBAC

**Aportación: Álvaro López de San Román.**

**Matriz de permisos propuesta**

| Operación | Operario | Supervisor | Administrador |
|---|---|---|---|
| Consultar productos y existencias | Sí | Sí | Sí |
| Buscar productos mediante escáner | Sí | Sí | Sí |
| Registrar entradas, salidas y traspasos | Sí | Sí | Sí |
| Crear o modificar productos y categorías | No | Sí | Sí |
| Modificar límites de stock | No | Sí | Sí |
| Crear o desactivar almacenes | No | No | Sí |
| Gestionar ubicaciones | No | Sí | Sí |
| Consultar historial completo de movimientos | No | Sí | Sí |
| Generar informes de inventario | No | Sí | Sí |
| Consultar tareas y turnos | Solo propios | Todos | Todos |
| Asignar tareas y turnos | No | Sí | Sí |
| Actualizar el estado de tareas | Solo propias | Todas | Todas |
| Registrar fichajes | Solo propios | Solo propios | Solo propios |
| Consultar fichajes | Solo propios | Todos | Todos |
| Leer y enviar mensajes del chat general | Sí | Sí | Sí |
| Crear cuentas y cambiar roles | No | No | Sí |
| Desactivar cuentas | No | No | Sí |
| Editar o borrar movimientos históricos | No | No | No |

La matriz es una decisión propuesta para StockScan y debe ser revisada por el equipo.

En esta versión, los permisos de inventario se aplican a los almacenes de la empresa. El esquema actual no contiene una asignación de usuarios a almacenes.

Si se decide restringir el acceso por almacén, habrá que añadir esa relación y comprobarla en cada operación. Seleccionar un almacén en pantalla no demuestra que el usuario tenga permiso para utilizarlo.

**Propiedad de los datos**

Un operario no podrá cambiar una tarea ajena utilizando su identificador.

Para actualizar una tarea, el backend comprobará tanto el rol como la relación entre la tarea y el usuario de la sesión.

El responsable de un movimiento o fichaje se obtendrá de la sesión. No se aceptará un identificador de usuario enviado desde un campo editable sin contrastarlo.

### 5.3. Protección de datos y RGPD

**Aportación: Álvaro López de San Román y Carmen Monge.**

**Protección de datos personales**

**Datos tratados**

| Datos | Finalidad en StockScan |
|---|---|
| Nombre y correo | Identificación y acceso. |
| Hash de contraseña | Comprobación de credenciales. |
| Turnos y tareas | Organización del trabajo. |
| Fichajes | Registro de asistencia. |
| Autor de movimientos | Trazabilidad de las operaciones. |
| Mensajes | Comunicación interna. |

No se incorporarán DNI, datos médicos u otros datos personales que las funciones actuales no necesitan.

**Medidas previstas**

El diseño contempla minimización, acceso limitado y conservación justificada.

La empresa que utilice StockScan deberá identificar al responsable del tratamiento, documentar la base jurídica y facilitar la información correspondiente a los usuarios.

No se utilizará el consentimiento como justificación automática para todos los datos laborales. Tampoco se fijará un plazo legal único para fichajes, mensajes e historial.

Antes del uso real se definirán los plazos y el procedimiento para atender solicitudes de acceso, rectificación o supresión, considerando las obligaciones aplicables.

Estas decisiones se apoyan en los artículos 5, 6, 13, 25 y 32 del RGPD [7]. El documento no constituye una certificación de cumplimiento.

**Aplicación al proyecto**

- Usar datos ficticios en pruebas, capturas e informes de clase.
- No subir bases reales ni exportaciones personales a GitHub.
- Excluir contraseñas, hashes y contenido del chat de los registros técnicos.
- Limitar los informes a la información necesaria.
- Evitar que un operario consulte credenciales, correos o fichajes ajenos sin una necesidad autorizada.
- Mostrar únicamente la identificación necesaria de otros usuarios, por ejemplo, el nombre del autor de un mensaje del chat general.

Desactivar una cuenta no equivale a borrar sus datos. La conservación del historial y las solicitudes de supresión requieren un procedimiento específico que revise las relaciones de la base.

DevOps completará las medidas sobre permisos de archivos, cifrado del equipo y protección de copias.

### 5.4. Gestión de credenciales y secretos

**Aportación: Carmen Monge** (con la parte de backend de Álvaro López).

**Credenciales y secretos**

**Parte backend**

- Guardar hashes de contraseña, nunca contraseñas legibles.
- No incluir credenciales en clases Java, scripts SQL o documentación.
- Separar la configuración local del código compartido.
- No utilizar datos reales como ejemplos.
- Evitar imprimir información de acceso en mensajes de error.

La conexión normal al archivo SQLite no utiliza un usuario y contraseña de servidor. La contraseña de StockScan protege el acceso mediante la aplicación, pero no cifra por sí misma la base.

**Gestión operativa de secretos y configuración**

La configuración local de StockScan deberá mantenerse separada del código fuente y de los archivos compartidos mediante Git.

Se establecen las siguientes medidas:

- Los archivos de configuración que contengan información sensible se almacenarán fuera del repositorio y de las carpetas compartidas del proyecto.
- Se utilizará una ubicación de datos de aplicación correspondiente al usuario del sistema operativo que ejecute StockScan.
- El acceso a estos archivos estará limitado a las cuentas del sistema operativo que necesiten utilizar la aplicación.
- No se guardarán contraseñas en texto legible, credenciales de acceso ni claves privadas dentro de clases Java, scripts SQL, documentación o archivos versionados.
- Los archivos de ejemplo que se incorporen al repositorio utilizarán exclusivamente valores ficticios y no contendrán secretos reales.
- Las credenciales necesarias para futuras integraciones externas deberán almacenarse fuera del código y contar con un procedimiento de custodia y renovación.

En la versión actual, la aplicación utiliza SQLite local y no dispone de credenciales de conexión a un servidor de base de datos. La contraseña de acceso a StockScan y los hashes almacenados en la base de datos no deben confundirse con un mecanismo de cifrado del archivo SQLite.

**Protección del repositorio**

El archivo `.gitignore` excluirá los archivos locales que puedan contener información sensible o datos de trabajo, incluyendo:

- Bases de datos SQLite locales y sus archivos auxiliares.
- Copias de seguridad de bases de datos.
- Archivos de configuración local.
- Archivos de variables de entorno.
- Registros técnicos generados durante la ejecución.

Antes de realizar un commit se revisarán los archivos incluidos mediante Git para comprobar que no se incorporan bases de datos reales, credenciales, secretos ni registros con información personal.

La exclusión mediante `.gitignore` evita incorporar nuevos archivos no versionados, pero no elimina los archivos que ya estén registrados en Git.

**Procedimiento ante una filtración**

Si se detecta que una credencial o secreto ha sido publicado accidentalmente:

1. Identificar el secreto afectado y los servicios o sistemas a los que permite acceder.
2. Revocar o sustituir la credencial comprometida lo antes posible.
3. Revisar el repositorio y su historial para determinar qué información se ha expuesto.
4. Comprobar si existen accesos o usos no autorizados.
5. Eliminar la información expuesta del repositorio cuando corresponda, teniendo en cuenta que eliminar un archivo de un commit posterior no borra necesariamente su historial.
6. Documentar la incidencia y las medidas adoptadas.

La revisión del repositorio y la custodia operativa de secretos serán responsabilidad de DevOps, coordinándose con el responsable de la parte backend cuando la incidencia afecte a credenciales de la aplicación.

Añadir un archivo a `.gitignore` no elimina las versiones que ya se hayan subido. Si se publica un secreto, habrá que revocarlo o cambiarlo y revisar el historial [29].

**Reglas añadidas a `.gitignore`**

Para aplicar la protección del repositorio, Carmen añadió estas reglas al [`.gitignore`](https://github.com/stockscan-team/stockscan-sga/blob/main/.gitignore):

| Grupo | Reglas | Motivo |
|---|---|---|
| Bases de datos SQLite | `*.db`, `*.sqlite`, `*.sqlite3`, `*.db-journal`, `*.db-wal`, `*.db-shm` | Bases locales y sus archivos auxiliares (diario, WAL y memoria compartida). |
| Copias de seguridad | `*.bak`, `*.backup`, `*.db-backup` | Copias que pueden contener datos reales. |
| Configuración local | `.env`, `.env.*`, `!.env.example`, `*.local.properties` | Variables de entorno y configuración privada; se permite `.env.example` como plantilla sin secretos. |
| Registros | `*.log` | Pueden contener rutas locales o datos sensibles. |

Estas reglas excluyen archivos por su nombre o extensión, no por su contenido, así que sigue siendo necesario revisar los archivos antes de cada commit.

### 5.5. Estrategia de copias de seguridad

**Aportación: Carmen Monge.**

**Copias de seguridad y restauración**

**Estrategia de copias de seguridad**

Las copias de seguridad de StockScan deberán permitir recuperar la información almacenada en SQLite ante pérdidas, daños o errores durante las operaciones.

Se establecen las siguientes medidas:

| Aspecto | Medida prevista |
|---|---|
| Frecuencia | Realizar una copia diaria cuando existan datos de trabajo y otra antes de modificar el esquema de la base de datos. |
| Método | Utilizar un mecanismo de copia consistente de SQLite, como SQLite Backup API o `VACUUM INTO`. |
| Ubicación | Guardar las copias fuera del repositorio y separadas de la carpeta de trabajo de la aplicación. |
| Acceso | Limitar el acceso a las copias mediante los permisos del sistema operativo. |
| Protección | Utilizar almacenamiento cifrado o cifrar las copias para evitar accesos no autorizados. |
| Identificación | Registrar la fecha de creación y la versión del esquema correspondiente a cada copia. |
| Retención de pruebas | Mantener siete copias diarias de prueba con datos ficticios. |

Las copias de datos reales tendrán un plazo de conservación que deberá decidirse según las necesidades de la empresa y las obligaciones aplicables. No se establece un plazo único para todos los datos.

La ubicación definitiva dependerá del sistema operativo y del entorno donde se instale StockScan, pero nunca deberá encontrarse dentro del repositorio Git ni en una carpeta compartida públicamente.

**Ejecución y consistencia**

Las copias deberán generarse mediante un mecanismo que garantice la consistencia de la base de datos.

No se copiará únicamente el archivo principal de SQLite mientras existan escrituras activas sin garantizar previamente que la copia sea consistente, especialmente cuando se utilice el modo WAL.

Antes de realizar cambios importantes en el esquema se generará una copia que permita recuperar el estado anterior si la modificación falla.

Cada copia deberá comprobarse para detectar errores durante su creación y evitar considerar válida una copia incompleta.

**Procedimiento de restauración**

En caso de pérdida, corrupción o modificación accidental de la base de datos, se seguirá este procedimiento:

1. Detener la aplicación para evitar nuevas escrituras durante la recuperación.
2. Identificar la última copia válida anterior al incidente.
3. Comprobar que la copia corresponde a la versión del esquema que se necesita recuperar.
4. Conservar, cuando sea posible, el archivo afectado para facilitar el análisis del incidente.
5. Restaurar la copia en la ubicación correspondiente de la base de datos.
6. Comprobar la integridad de SQLite mediante `PRAGMA integrity_check`.
7. Iniciar la aplicación y verificar que las operaciones principales funcionan correctamente.
8. Registrar la restauración, indicando la fecha, la copia utilizada y el resultado de las comprobaciones.

Si la copia no supera las comprobaciones de integridad, no deberá considerarse válida para recuperar el servicio.

**Verificación de las copias**

La existencia de una copia no garantiza que los datos puedan recuperarse. Por ello, se realizarán pruebas periódicas de restauración en un entorno de prueba, utilizando datos ficticios.

La verificación deberá comprobar:

- Que la copia se ha generado correctamente.
- Que el archivo restaurado supera la comprobación de integridad.
- Que los datos de prueba esperados están disponibles.
- Que la aplicación puede abrir la base de datos restaurada y realizar operaciones básicas.

La prueba de restauración deberá repetirse después de cambios importantes en el procedimiento de copias o en el esquema de la base de datos.

La ejecución de estas medidas y su verificación quedan pendientes de implementación en las tareas correspondientes. Esta documentación define el procedimiento previsto, no garantiza que ya se esté realizando.

### 5.6. Gestión de errores y validaciones

**Aportación: Álvaro López de San Román.**

**Validaciones y gestión de errores**

**Validaciones backend**

| Dato u operación | Comprobación |
|---|---|
| Correo | Campo obligatorio y formato válido; normalización acordada. |
| Contraseña | No vacía; no recortarla ni modificarla silenciosamente. |
| Cantidad | Número entero dentro del intervalo permitido por el esquema. |
| Movimiento | Tipo reconocido y combinación correcta de origen y destino. |
| Tarea propia | Comprobar responsable antes de modificarla. |
| Rol | Admitir únicamente los valores previstos. |
| Informe de inventario | Comprobar permiso antes de consultar y exportar. |

SQLite seguirá comprobando las referencias, el saldo disponible, los límites y las demás restricciones del esquema.

Las consultas utilizarán parámetros mediante `PreparedStatement`, sin concatenar los valores introducidos por el usuario dentro del SQL. OWASP recomienda este mecanismo para separar instrucciones y datos [30].

**Errores y registros**

| Situación | Respuesta prevista |
|---|---|
| Fallo de acceso | Mensaje general de credenciales incorrectas. |
| Falta de permiso | Rechazo de la operación. |
| Datos inválidos | Indicar el campo o condición que debe corregirse. |
| Existencias insuficientes | Rechazar el movimiento y conservar los datos. |
| Error al guardar | Cancelar la transacción cuando corresponda y no comunicar éxito. |
| Base no disponible | Informar de que la operación no pudo completarse. |

**Formato común de errores**

Todos los errores que la lógica de la aplicación comunica a la interfaz siguen un formato común con tres campos:

| Campo | Tipo | Contenido |
|---|---|---|
| codigo | String | Identificador estable del error. |
| mensaje | String | Explicación comprensible para el usuario. |
| fecha | String | Fecha y hora del error en formato ISO 8601, con offset. |

El código permite identificar la situación sin depender del texto del mensaje. La fecha corresponde al momento en que se registra el error.

| Código | Situación | Mensaje para el usuario |
|---|---|---|
| CREDENCIALES_INVALIDAS | Fallo de autenticación. | No se ha podido iniciar sesión con las credenciales indicadas. |
| ACCESO_DENEGADO | El usuario no tiene permiso. | No tienes permiso para realizar esta operación. |
| DATOS_INVALIDOS | Una entrada incumple una validación. | Revisa los datos introducidos. |
| STOCK_INSUFICIENTE | No hay unidades suficientes en el origen. | No hay existencias suficientes para completar el movimiento. |
| BASE_DATOS_NO_DISPONIBLE | No se puede acceder a la base de datos. | No se ha podido acceder a los datos. Inténtalo de nuevo más tarde. |
| ERROR_GUARDADO | La operación de escritura ha fallado. | No se ha podido guardar la información. |
| ERROR_EXPORTACION | No se puede completar la exportación. | No se ha podido exportar el informe. |
| ERROR_INTERNO | Fallo inesperado. | No se ha podido completar la operación. |

```json
{
  "codigo": "STOCK_INSUFICIENTE",
  "mensaje": "No hay existencias suficientes para completar el movimiento.",
  "fecha": "2026-12-20T11:30:00+01:00"
}
```

El ejemplo JSON solo documenta la estructura. No implica que exista una API web ni obliga a usar JSON dentro de la aplicación Java.

**Tratamiento de los errores**

- La lógica de la aplicación prepara el código, el mensaje y la fecha. La interfaz muestra el mensaje y permite consultar el código.
- Un fallo de autenticación usa el mismo mensaje para un correo inexistente, una contraseña incorrecta o una cuenta inactiva.
- Los mensajes no incluyen contraseñas, hashes, consultas SQL, rutas internas ni trazas de excepciones. Los detalles técnicos se registran por separado.
- Si falla una operación, no se comunica que ha terminado correctamente. Si falla una escritura dentro de una transacción, se intenta revertirla antes de comunicar el error; si también falla la reversión, se registran los dos fallos y no se garantiza al usuario que los datos se hayan restaurado.
- Una consulta válida sin resultados no es un error: se devuelve una colección vacía y la interfaz lo indica. La cancelación voluntaria tampoco se presenta como un fallo.

Este diseño completa la incidencia INC-05. No acredita que el formato esté implementado; las comprobaciones se harán cuando se implemente y su aceptación queda pendiente de QA. El detalle está en `docs/security/DisenoSeguridad.md`.

Los registros técnicos incluirán fecha, tipo de operación, identificador interno del usuario cuando proceda y resultado.

No incluirán contraseñas, hashes ni el contenido completo del chat.

Los archivos de registro también necesitan permisos y un plazo de conservación, que DevOps definirá.

### 5.7. Documentación de integraciones y APIs

**Aportación: Álvaro López de San Román.**

**Integraciones y APIs externas**

Para el alcance actual no se propone una API externa de negocio ni una API propia entre escritorio y móvil.

| Elemento | Uso previsto | Consideración |
|---|---|---|
| SQLite y controlador JDBC | Acceso local a datos. | Dependencia local; no es una API web. |
| JasperReports | Generación de informes. | Biblioteca local; utilizar plantillas controladas por el equipo. |
| Cámara y lector de códigos del móvil | Identificar productos. | Solicitar permiso; no guardar imágenes por defecto. |
| GitHub | Desarrollo y documentación. | No almacenar datos reales de trabajo. |
| Servicio entre dispositivos | Fuera del alcance actual. | Requerirá diseño de autenticación, autorización y transporte seguro. |

La ausencia de APIs remotas se justifica por el alcance local de esta versión. No significa que las dependencias queden libres de riesgos.

 QA revisará versiones y avisos de seguridad. Antes de añadir una integración se documentarán los datos enviados, su finalidad y las credenciales necesarias.

El comportamiento real de las dependencias móviles y cualquier conexión de red deberá comprobarse durante la revisión.

**Dónde se implementará posteriormente**

Esta tarea es de diseño. La implementación de las medidas se realizará en sus tareas correspondientes.

| Elemento previsto | Ubicación o responsabilidad |
|---|---|
| Comprobación de credenciales | Lógica de autenticación y DAO de usuarios que se implementen. |
| Sesión y permisos | Lógica compartida utilizada por los controladores. |
| Consultas parametrizadas | Paquete `com.stockscan.model.dao`. |
| Configuración de conexiones | `DatabaseConnection`. |
| Restricciones de los datos | `database/schema.sql`. |
| Procedimiento de copias y entorno | Documentación que complete QA. |

Se evitará repetir reglas de permisos diferentes en cada pantalla.

La limitación de intentos y el procedimiento de recuperación requieren decisiones adicionales de almacenamiento. No se consideran resueltos únicamente con el esquema actual.

La documentación de esta tarea se guarda en:

`docs/security/DisenoSeguridad.md`

### 5.8. Revisión y aprobación de seguridad

**Responsable: Carmen Monge** · Issue [#212](https://github.com/stockscan-team/stockscan-sga/issues/212).

La revisión se apoya en el plan de verificación que definió Álvaro. Las pruebas se ejecutarán cuando las medidas estén implementadas; en este sprint se revisa el diseño.

**Plan de verificación**

| ID | Prueba | Resultado esperado | Estado |
|---|---|---|---|
| SEG-01 | Acceso con credenciales correctas y cuenta activa. | Sesión creada. | Pendiente. |
| SEG-02 | Contraseña incorrecta o correo inexistente. | Acceso rechazado con mensaje general. | Pendiente. |
| SEG-03 | Cuenta inactiva o sin hash configurado. | Acceso rechazado. | Pendiente. |
| SEG-04 | Operario intenta cambiar un rol. | Operación rechazada. | Pendiente. |
| SEG-05 | Operario intenta modificar una tarea ajena. | Operación rechazada. | Pendiente. |
| SEG-06 | Operario intenta generar el informe de supervisor. | Operación rechazada. | Pendiente. |
| SEG-07 | Se desactiva una cuenta que tenía sesión abierta. | La siguiente operación protegida se rechaza. | Pendiente. |
| SEG-08 | Introducir texto con comillas en una consulta. | Se trata como dato; no modifica la instrucción SQL. | Pendiente. |
| SEG-09 | Error durante un movimiento. | No se comunica éxito ni quedan cambios parciales. | Pendiente. |
| SEG-10 | Revisar código, registros y archivos del repositorio. | No contienen secretos ni datos reales. | Pendiente. |
| SEG-11 | Restaurar una copia. | Integridad correcta y datos recuperables. | Pendiente. |
| SEG-12 | Alcanzar el límite de intentos de acceso. | Se aplica la espera definida. | Pendiente. |

Estas pruebas se ejecutarán cuando las medidas estén implementadas.

La revisión del diseño se puede realizar antes, dejando constancia de las decisiones pendientes. La aprobación de DevOps y QA deberá registrar quién revisa, la fecha y las observaciones.

**Registro de la aprobación**

| Dato | Valor |
|---|---|
| Revisión | Carmen Monge (DevOps & QA Engineer) |
| Fechas | 19 de diciembre de 2026, primera revisión, y 21 de diciembre de 2026, revisión final |
| Versión revisada | Rama **main**, commit 2f9cc90 |
| Resultado | **Diseño aprobado con observaciones** |

**Observaciones**

1. Al fallar la generación de un informe, **AbridorInformeStock** y **VisorInformePanel** muestran al usuario el texto de la excepción. Se sustituirá por el mensaje del código ERROR_EXPORTACION al implementar el formato común de errores.
2. En "Login.java", el campo de contraseña aparece relleno con el texto "jPasswordField1". Hay que dejarlo vacío.
3. El algoritmo de contraseñas se decidirá al implementar el acceso: RNF-02 pide Argon2id y el diseño propone PBKDF2 (I-02).
4. Falta definir dónde se guardan los intentos fallidos de acceso para mantener el bloqueo entre reinicios.

No se han encontrado vulnerabilidades. La revisión de cada punto, del diseño y del código actual, se recoge en el apartado 6.5.

---

## 6. Matriz de trazabilidad, revisión de calidad (DoD) y cierre del SOW

**Responsables:** Ángel Luis Sánchez (Scrum Master) y Carmen Monge (DevOps y QA Engineer) · Issue [#172](https://github.com/stockscan-team/stockscan-sga/issues/172).

Este apartado cierra el sprint: comprueba que lo diseñado en los apartados 1 a 5 está trazado y es coherente, verifica la calidad de los entregables y deja preparada la entrega.

### 6.1. Elaboración de la matriz de trazabilidad

**Aportación: Ángel Luis Sánchez.** Issue [#213](https://github.com/stockscan-team/stockscan-sga/issues/213).

Esta tarea es la primera de la issue 4.6 del Sprint 04 [31]. Su criterio de aceptación pide que la matriz de trazabilidad vincule los requisitos con las historias de usuario, las reglas de negocio, los componentes y las pruebas correspondientes. Además, la matriz es la base de las tareas que vienen después en la misma issue, como la revisión de la Definition of Done o la comprobación de que los documentos y diagramas son coherentes entre sí, así que he intentado que sirva también para eso.

Antes de montar la tabla he investigado qué es exactamente una matriz de trazabilidad, qué recomiendan las normas y guías de referencia y cómo se lleva en un proyecto ágil que trabaja con GitHub, como el nuestro. Después he cruzado lo que el equipo ha producido en las tareas 4.1 a 4.5 con el código, los scripts SQL y las pruebas que hay ahora mismo en la rama main del repositorio. Las referencias siguen el estilo IEEE, tomando como guía el manual de estilo oficial de IEEE para autores [32].

#### 6.1.1. Investigación sobre la trazabilidad de requisitos

**Qué es la trazabilidad de requisitos**

La definición que más se repite en la bibliografía es la de Gotel y Finkelstein, que entienden la trazabilidad de requisitos como la capacidad de describir y seguir la vida de un requisito hacia delante y hacia atrás: desde su origen, pasando por su desarrollo y especificación, hasta su puesta en uso y todas las revisiones posteriores [33]. En el mismo trabajo distinguen entre la trazabilidad anterior a la especificación (de dónde sale un requisito y quién lo pidió) y la posterior (en qué se convierte después), y defienden que buena parte de los problemas vienen de descuidar la primera [33].

La herramienta habitual para llevar esto a la práctica es la matriz de trazabilidad de requisitos (RTM, *Requirements Traceability Matrix*). Según la guía de Jama Software, la matriz relaciona cada requisito hacia atrás con la necesidad o la norma que lo originó, y hacia delante con los elementos de diseño, los casos de prueba y las actividades de verificación asociadas [34]. Atlassian la describe de forma parecida, como una manera organizada de relacionar los requisitos con el trabajo necesario para cumplirlos, desde la necesidad de negocio hasta el diseño, el desarrollo, las pruebas y el despliegue [35].

**Sentidos de la trazabilidad**

En casi todas las fuentes aparecen tres sentidos:

- **Hacia delante (forward):** parte del requisito y comprueba que se ha implementado y verificado [36].
- **Hacia atrás (backward):** parte de lo que se ha construido (código, tablas, pruebas) y comprueba que cada pieza responde a un requisito. Lo que no tiene requisito detrás se considera trabajo añadido sin justificar, lo que en inglés llaman *gold plating* [36].
- **Bidireccional:** combina las dos. El manual de ingeniería de software de la NASA la define como una asociación entre dos o más entidades que se puede seguir en cualquiera de los dos sentidos, y le atribuye tres ventajas: detectar funcionalidad que falta, detectar funcionalidad que sobra y ver el impacto que tiene un cambio en un requisito [37].

Aplicado a StockScan, esto se traduce en dos preguntas que he usado para organizar el trabajo: ¿cada requisito funcional tiene su historia de usuario, su componente, su soporte en la base de datos y su prueba? Y, al revés, ¿cada pantalla, tabla o prueba del repositorio responde a algún requisito?

**Buenas prácticas para la matriz**

El manual de la NASA da una serie de recomendaciones bastante concretas [37]:

- Crear la matriz al principio del proyecto y mantenerla durante todo el ciclo de vida.
- Dar a cada requisito un identificador único y registrar su origen.
- Poner cada requisito una sola vez, con todas sus relaciones, en lugar de repetirlo.
- Que haya una persona responsable de la matriz y que se revise en los hitos importantes.
- En proyectos pequeños basta con una hoja de cálculo, pero como no se actualiza sola hay que ser disciplinado al mantenerla.

Jama Software insiste en la misma idea de los identificadores únicos, apoyándose en la norma ISO/IEC/IEEE 29148:2018 de ingeniería de requisitos [3], y avisa de que renumerar requisitos entre versiones de un documento rompe la trazabilidad [34]. También recomienda fijar desde el principio qué relaciones debe tener cada tipo de elemento, apuntar el método de verificación en el momento de escribir el requisito y vigilar tres tipos de problema: requisitos sin verificar, elementos huérfanos y trabajo que se ha hecho fuera del flujo previsto [34]. Por último, advierte de que una matriz en una hoja de cálculo es una foto fija y se desactualiza con facilidad [34], algo que hay que tener en cuenta en un proyecto que cambia cada sprint como el nuestro.

**Trazabilidad en un proyecto ágil con GitHub**

En Scrum, la Definition of Done es la descripción formal del estado en el que debe estar el incremento para cumplir las medidas de calidad del producto, y si un elemento del backlog no la cumple no se puede publicar ni presentar en la Sprint Review [38]. La matriz no sustituye a la DoD, pero da la evidencia para comprobarla: dice qué requisito tiene prueba y cuál no. Por eso tiene sentido que la tarea 4.6.1 vaya antes de la verificación de la DoD.

Para unir historias de usuario y pruebas he revisado la documentación de Gherkin. Cucumber explica que los escenarios escritos con Dado / Cuando / Entonces son especificaciones ejecutables, es decir, son a la vez documentación y prueba, y que se pueden agrupar con etiquetas que empiezan por @ [4]. En la tarea 4.2 ya hay al menos un escenario Gherkin por historia [39], así que en la matriz los he usado como el criterio de aceptación de cada requisito.

En el lado del código, la guía de JUnit 5 indica que las clases y los métodos de prueba se pueden etiquetar con la anotación `@Tag` y que esas etiquetas sirven luego para filtrar qué pruebas se ejecutan [40]. Es la versión que usa el proyecto (5.10.3, definida en el pom.xml), así que podríamos etiquetar cada prueba con el identificador del requisito que verifica.

Por último, GitHub permite enlazar un Pull Request con una issue usando palabras clave como *closes*, *fixes* o *resolves* en la descripción, o a mano desde el apartado Development de la barra lateral. El enlace aparece en la issue y, al fusionar el PR, la issue se cierra sola [41]. Hay un detalle importante para nosotros: las palabras clave solo funcionan si el PR va contra la rama por defecto [41], y en la tarea 4.6 integramos en develop, de modo que en esos PR el enlace habrá que hacerlo a mano.

#### 6.1.2. Elaboración de la matriz

He partido de los documentos del propio proyecto, que son la fuente de cada fila de la matriz:

- Requisitos funcionales (RF-01 a RF-19), no funcionales (RNF-01 a RNF-10), reglas de negocio (RN-01 a RN-10), perfiles y prioridad MoSCoW, de la tarea 4.1 [16].
- Historias de usuario HU-01 a HU-19 con sus escenarios Gherkin y su relación con los RF y las RN, de la tarea 4.2 [39].
- Modelo de datos, script DDL, vistas, triggers y scripts de prueba SQL, de la tarea 4.3 [42].
- Componentes MVC + DAO del escritorio, estructura de la app móvil y diagramas de secuencia, de la tarea 4.4 [43].
- Matriz de permisos (RBAC) y plan de verificación de seguridad SEG-01 a SEG-12, de la tarea 4.5 [44].
- El código real de la rama main a fecha de 13 de diciembre de 2026: clases Java en `StockScanE/src/main/java`, pruebas JUnit en `StockScanE/src/test/java`, pruebas Flutter en `StockScanM/test`, scripts de `database/tests` y el workflow de GitHub Actions [45].

Siguiendo las recomendaciones del apartado 6.1.1, he puesto una fila por requisito funcional, sin repetir requisitos, y he mantenido los identificadores que ya usaba el equipo. Cada fila recoge la historia de usuario, la prioridad, las reglas de negocio, los componentes de escritorio y móvil, el soporte en la base de datos, el rol que puede usarlo según la matriz RBAC y las pruebas. En la última columna he clasificado la cobertura con tres niveles:

- **Parcial:** existe al menos una prueba ejecutable (JUnit, prueba Flutter o script SQL) que verifica una parte del requisito.
- **Solo diseño:** el requisito tiene historia, escenario Gherkin y componente o tabla asignados, pero todavía no hay ninguna prueba ejecutable.
- **Sin cobertura:** falta el componente o el soporte en la base de datos para poder implementarlo.

Los identificadores SEG-xx son las pruebas del plan de verificación de seguridad de la tarea 4.5, que de momento están todas pendientes. Para la columna de roles he hecho una correspondencia que no está escrita en ningún documento y que conviene confirmar: Operario agrupa a USR-04, USR-05 y USR-06; Supervisor a USR-02 y USR-03, y Administrador a USR-01. Los problemas que han ido saliendo los he numerado como incoherencias (I-xx) y huecos (H-xx), y se explican en el apartado 6.1.6.

#### 6.1.3. Matriz de trazabilidad de requisitos funcionales

Matriz hacia delante: de cada requisito funcional a su historia, sus reglas, su diseño y sus pruebas.

| Requisito | HU | Prioridad | Reglas | Componentes | Datos (SQLite) | Rol (RBAC) | Pruebas y verificación | Cobertura |
|---|---|---|---|---|---|---|---|---|
| RF-01 Iniciar y cerrar sesión | HU-01 | Must | RN-01 | Esc.: `Login`, `MainController`<br>Móvil: `acceso.dart`, `sesion.dart` | `usuario` (correo UNIQUE, `clave_hash`, `activo`) | Todos | Gherkin HU-01 (2 escenarios)<br>SEG-01, SEG-02, SEG-03, SEG-12<br>`login_test.dart` (validación de campos) | Parcial |
| RF-02 Permisos por rol en el servidor | HU-02 | Must | RN-08 | Controladores (`MainController`, `StockController`, `ChatController`); lógica de sesión compartida (pendiente) | `usuario.rol` (OPERARIO, SUPERVISOR, ADMIN) | Matriz RBAC completa | Gherkin HU-02<br>SEG-04 a SEG-07 | Solo diseño (I-04) |
| RF-03 Gestión de cuentas y roles | HU-03 | Must | RN-01, RN-07 | Esc.: `EquipoPanel`; DAO de usuarios (pendiente) | `usuario` (`activo`, `rol`); ON DELETE RESTRICT | Admin | Gherkin HU-03<br>SEG-03, SEG-04, SEG-07 | Solo diseño |
| RF-04 Consultar stock | HU-04 | Must | RN-05 | Esc.: `StockPanel`, `StockController`, `ProductoDAO`, `DatabaseConnection`<br>Móvil: `inventario.dart` | `producto`, `categoria`; vistas `existencias` y `stock_almacen` | Todos | Gherkin HU-04<br>Diagrama de secuencia de consulta (4.4)<br>`ejecución_inicial.sql` | Parcial |
| RF-05 Estado del producto | HU-05 | Must | RN-02 | Esc.: `StockPanel`, `DashboardPanel` | Vista `alertas_stock` (BAJO / AGOTADO) | Todos | Gherkin HU-05 | Solo diseño (I-01) |
| RF-06 Alta y edición de productos | HU-06 | Must | RN-06, RN-07 | Esc.: `StockPanel`, `StockController`, `ProductoDAO` | `producto` (`codigo` UNIQUE, `activo`), `producto_almacen`; triggers `validar_maximo` y `no_reemplazar_configuracion` | Supervisor, Admin | Gherkin HU-06 | Solo diseño (I-04) |
| RF-07 Escaneo QR / código de barras | HU-07 | Must | RN-06, RN-09 | Móvil: `camara.dart` (mobile_scanner)<br>Esc.: `ComponenteStockScan`, `StockScanEvent`, `StockScanListener` | `producto.codigo_barras` UNIQUE | Todos | Gherkin HU-07<br>`StockScanTest` (6 pruebas JUnit del componente) | Parcial |
| RF-08 Registrar entradas | HU-08 | Must | RN-03, RN-04, RN-09 | Móvil: `operaciones.dart`, `sesion.dart`<br>Esc.: `StockController`, `FeedbackController`; DAO de movimientos (pendiente) | `movimiento` (ENTRADA, CHECK de cantidad); trigger `validar_movimiento` | Todos | Gherkin HU-08 (2 escenarios)<br>`Prueba1_entrada.sql`<br>`sesion_test.dart` (cantidades inválidas)<br>SEG-09 | Parcial |
| RF-09 Registrar salidas | HU-09 | Must | RN-03, RN-04, RN-09 | Móvil: `operaciones.dart`, `sesion.dart`<br>Esc.: `StockController`; DAO de movimientos (pendiente) | `movimiento` (SALIDA); `validar_movimiento` comprueba el saldo | Todos | Gherkin HU-09<br>`Prueba3_Salida.sql`<br>`sesion_test.dart` (salida sin existencias) | Parcial |
| RF-10 Traspasos entre ubicaciones | HU-10 | Should | RN-03, RN-04 | Móvil: `operaciones.dart`<br>Esc.: `MapaAlmacenPanel`, `StockController` | `movimiento` (TRASPASO en una sola fila, origen distinto de destino) | Todos | Gherkin HU-10<br>`Prueba2`, `Prueba4`, `PruebasActividad.sql`<br>`sesion_test.dart` (el traspaso conserva el total) | Parcial |
| RF-11 Alertas de stock | HU-11 | Must | RN-02, RN-10 | Esc.: `AlertasPanel`, `Alerta`, `DashboardPanel` | Vista `alertas_stock` | Supervisor, Admin | Gherkin HU-11 | Solo diseño (I-01, H-02) |
| RF-12 Historial de movimientos | HU-12 | Must | RN-04, RN-07 | Esc.: `TrazabilidadPanel`, `Movimiento` | `movimiento`; triggers `no_editar_movimiento` y `no_borrar_movimiento`; índice por producto y fecha | Supervisor, Admin | Gherkin HU-12<br>`Comprobación-de_integridad.sql` | Parcial |
| RF-13 Etiquetas QR / barras | HU-13 | Should | RN-05 | Esc.: `EtiquetasPanel` | `producto.codigo`, `codigo_barras`; `ubicacion.codigo` | Supervisor, Admin | Gherkin HU-13 | Solo diseño (H-04) |
| RF-14 Recuentos y ajustes autorizados | HU-14 | Should | RN-04, RN-08 | Sin componente asignado | No modelado: `movimiento` solo admite ENTRADA, SALIDA y TRASPASO | No definido en RBAC | Gherkin HU-14 | Sin cobertura (H-01) |
| RF-15 Importar ticket de proveedor | HU-15 | Could | RN-09 | Sin componente asignado | No modelado (entradas pendientes de confirmar) | No definido en RBAC | Gherkin HU-15 | Sin cobertura (H-03) |
| RF-16 Informes de stock y reposición | HU-16 | Should | RN-02 | Esc.: `ServicioInformeInventario`, `TareaInformeInventario`, `VisorInformePanel`; plantillas JRXML en `reports/pruebas` | Vistas `stock_almacen` y `alertas_stock` | Supervisor, Admin | Gherkin HU-16<br>`ServicioInformeInventarioTest` (7 pruebas)<br>`VisorInformePanelTest` (3 pruebas)<br>SEG-06 | Parcial (falta el informe de reposición) |
| RF-17 Mapa de ubicaciones | HU-17 | Should | RN-05 | Esc.: `MapaAlmacenPanel`, `Estanteria` | `ubicacion`; vista `existencias` | Todos | Gherkin HU-17 | Solo diseño |
| RF-18 Chat interno | HU-18 | Could | – | Esc.: `ChatPanel`, `ChatController`, `MensajeChat`<br>Móvil: `chat.dart` | `mensaje` (sin destinatario) | Todos (chat general) | Gherkin HU-18 | Solo diseño (I-03) |
| RF-19 Agenda de turnos y tareas | HU-19 | Could | – | Esc.: `AgendaPanel`<br>Móvil: `agenda.dart` | `turno`, `tarea` | Supervisor y Admin asignan; Operario ve las suyas | Gherkin HU-19<br>SEG-05 | Solo diseño |

*Tabla 1. Matriz de trazabilidad de los requisitos funcionales de StockScan SGA. Elaboración propia a partir de [39], [16], [42], [43], [44], [45].*

#### 6.1.4. Trazabilidad de los requisitos no funcionales

Los requisitos no funcionales afectan a todas las historias, como ya se indicó en la tarea 4.2, así que no tiene sentido repetirlos en cada fila de la tabla anterior. Los he llevado a una tabla aparte, relacionando cada uno con el elemento del diseño que lo aborda y con la forma de comprobarlo.

| Requisito | Dónde se aborda | Cómo se verifica | Cobertura |
|---|---|---|---|
| RNF-01 Rendimiento | Índices del esquema; generación de informes en un hilo secundario | `ServicioInformeInventarioTest` (no bloquea la interfaz); falta medir tiempos | Parcial |
| RNF-02 Contraseñas con hash y salt | `usuario.clave_hash`; diseño de la tarea 4.5 (PBKDF2-HMAC-SHA-256) | SEG-01 a SEG-03 | Solo diseño (I-02) |
| RNF-03 Acceso a datos seguro | DAO con `PreparedStatement`; `DatabaseConnection` activa las claves foráneas | SEG-08; revisión en cada PR | Solo diseño |
| RNF-04 Protección de datos | Minimización y datos ficticios (tarea 4.5, apartado 6) | SEG-10; revisión documental | Pendiente (parte DevOps) |
| RNF-05 Usabilidad | `FeedbackStockScan`, `FeedbackController`; flujo Escanear > Confirmar > Actualizar | `PruebaFeedbackVisual` y `PruebaFeedbackIntegrado` (manuales); prototipo de Figma | Parcial |
| RNF-06 Accesibilidad WCAG 2.2 AA | Ningún elemento asignado todavía | Sin evidencia | Sin cobertura |
| RNF-07 Compatibilidad | Java 21 en `pom.xml` y en el workflow; Flutter en la app móvil | Ejecución del workflow en GitHub Actions; falta probar en dispositivo real | Parcial |
| RNF-08 Integridad | Tablas STRICT, claves foráneas, triggers; traspaso en una sola fila | `Comprobación-de_integridad.sql`, `PruebasActividad.sql`, `sesion_test.dart` | Parcial |
| RNF-09 Mantenibilidad | Plantilla de PR; workflow de pruebas en cada push y PR | Historial de PR; la cobertura no se mide (no hay JaCoCo ni SonarQube configurados) | Parcial |
| RNF-10 Copias de seguridad | Propuesta de la tarea 4.5, apartado 8 | SEG-11 | Pendiente (parte DevOps) |

*Tabla 2. Trazabilidad de los requisitos no funcionales. Elaboración propia.*

#### 6.1.5. Trazabilidad inversa

Para la comprobación hacia atrás he recorrido las clases de `StockScanE/src/main/java`, las pantallas de la app móvil y las tablas de `database/schema.sql`, buscando para cada elemento el requisito que lo justifica. Casi todo encaja, pero hay dos elementos sin requisito detrás.

| Elemento del repositorio | Requisito que lo justifica | Resultado |
|---|---|---|
| `Login`, `acceso.dart` | RF-01 | Correcto |
| `EquipoPanel` | RF-03 | Correcto |
| `StockPanel`, `ProductoDAO`, `inventario.dart` | RF-04, RF-05, RF-06 | Correcto |
| `DashboardPanel` | RF-05, RF-11 (resumen) | Correcto |
| `ComponenteStockScan`, `StockScanEvent`, `camara.dart` | RF-07, RNF-05 | Correcto |
| `operaciones.dart`, `sesion.dart` | RF-08, RF-09, RF-10 | Correcto |
| `MapaAlmacenPanel`, `Estanteria` | RF-17, RF-10 | Correcto |
| `AlertasPanel`, `Alerta` | RF-11 | Correcto |
| `TrazabilidadPanel`, `Movimiento` | RF-12 | Correcto |
| `EtiquetasPanel` | RF-13 | Correcto |
| `ServicioInformeInventario`, `VisorInformePanel` | RF-16 | Correcto |
| `ChatPanel`, `ChatController`, `chat.dart` | RF-18 | Correcto |
| `AgendaPanel`, `agenda.dart`; tablas `turno` y `tarea` | RF-19 | Correcto |
| Tabla `fichaje` e índice `un_fichaje_abierto`; filas de fichajes en la matriz RBAC | Ninguno | Huérfano (I-05) |
| `EjemploInforme` | Ninguno (demostración de la tarea de DII) | Revisar: es una clase de prueba dentro de `src/main` |

*Tabla 3. Trazabilidad inversa de componentes y datos. Elaboración propia.*

#### 6.1.6. Resultados: cobertura, incoherencias y huecos

**Cobertura**

Hacia delante, los 19 requisitos funcionales tienen su historia de usuario y al menos un escenario Gherkin, de modo que la relación entre requisitos e historias está completa. La situación cambia cuando se baja a componentes y pruebas:

- **8 de 19 RF (42 %)** tienen cobertura parcial con alguna prueba ejecutable: RF-01, RF-04, RF-07, RF-08, RF-09, RF-10, RF-12 y RF-16.
- **9 de 19 RF (47 %)** están solo en diseño: RF-02, RF-03, RF-05, RF-06, RF-11, RF-13, RF-17, RF-18 y RF-19.
- **2 de 19 RF (11 %)** no tienen ni componente ni soporte en la base de datos: RF-14 y RF-15.
- De los 12 RF con prioridad Must, 6 tienen alguna prueba ejecutable y los otros 6 están solo en diseño. Ninguno se puede dar por verificado del todo.

Es un resultado razonable para el punto en el que estamos, porque el Sprint 04 es sobre todo de análisis y diseño y la propia priorización MoSCoW deja la implementación de lo imprescindible para el Sprint 5. Aun así, conviene tenerlo presente al revisar la DoD: lo que se puede afirmar hoy es que el diseño está trazado, no que los requisitos estén probados.

**Incoherencias y huecos detectados**

Al cruzar documentos han salido algunos problemas. Los dejo aquí con una propuesta para que los revisemos en equipo, ya que la tarea 4.6 incluye comprobar la coherencia entre documentos y diagramas.

| ID | Problema | Dónde | Propuesta |
|---|---|---|---|
| I-01 | La regla RN-02 y el escenario de HU-05 dicen que un producto con stock igual al mínimo está en "Stock bajo", pero la vista `alertas_stock` usa `cantidad < stock_minimo`, así que ese producto no aparecería como alerta. | RN-02, HU-05, HU-11, `schema.sql` | Cambiar la condición a `<=` o ajustar la regla. Lo tienen que acordar Elena y Álvaro. |
| I-02 | RNF-02 pide Argon2id (bcrypt solo como alternativa) y el diseño de seguridad propone PBKDF2-HMAC-SHA-256 con 600 000 iteraciones. | RNF-02, tarea 4.5 | Elegir uno y actualizar el otro documento. PBKDF2 está disponible en Java sin dependencias extra. |
| I-03 | RF-18 y el escenario de HU-18 hablan de mensajes que solo ven los participantes, pero la tabla `mensaje` no tiene destinatario y la matriz RBAC habla de un chat general. | RF-18, HU-18, `mensaje`, RBAC | Decidir si el chat es general o privado y corregir la historia o el modelo. |
| I-04 | En 4.1 hay seis perfiles, pero el esquema y el RBAC solo tienen tres roles. USR-02 y USR-03 quedan como Supervisor, así que no se puede aplicar RN-08 (los ajustes solo los autoriza el responsable de almacén) ni limitar RF-06 a USR-01 y USR-02. | RF-02, RF-06, RF-14, RN-08, `usuario.rol` | Documentar la correspondencia entre perfiles y roles o añadir un rol más. |
| I-05 | Existe la tabla `fichaje` y la matriz RBAC tiene permisos de fichajes, pero el control de asistencia está en "Won't" en la priorización MoSCoW y ningún RF lo pide. | MoSCoW, `fichaje`, RBAC | Quitarla del alcance o crear el requisito que la justifique. |
| I-06 | La documentación de arquitectura de la tarea 4.4 sigue citando `StockScanE/src/com/stockscan` y `StockScanE/test`, que tras la migración a Maven son `src/main/java` y `src/test/java`. El workflow de GitHub Actions sigue lanzando las pruebas con Ant. | Tarea 4.4, workflow | Actualizar las rutas en `docs/architecture` y pasar el workflow a `mvn test` cuando cierre la tarea 4.0 de DII. |
| H-01 | RN-04 dice que los movimientos se corrigen con un ajuste, pero `movimiento` no tiene tipo AJUSTE y RF-14 no tiene componente ni permiso en la matriz RBAC. | RF-14, RN-04, RN-08 | Añadir el tipo AJUSTE (o un mecanismo equivalente) y su fila en el RBAC. |
| H-02 | RF-11 pide marcar una alerta como atendida y guardar quién y cuándo, pero las alertas son una vista calculada y no se puede guardar ese dato. | RF-11, `alertas_stock` | Añadir una tabla de alertas atendidas o rebajar el requisito. |
| H-03 | RF-15 (Could) necesita entradas pendientes de confirmar y no están modeladas. | RF-15, RN-09 | Aceptable por ser Could; dejarlo indicado. |
| H-04 | RN-05 exige el formato `PAS-XX-EST-XX` para las ubicaciones, pero `ubicacion.codigo` solo comprueba que no esté vacío. | RN-05, `ubicacion` | Añadir un CHECK con GLOB o validarlo en el controlador. |
| H-05 | Ninguna prueba hace referencia al requisito que verifica y RNF-06 (accesibilidad) no tiene ninguna evidencia. | Pruebas, RNF-06 | Ver propuestas del apartado 6.1.7. |

*Tabla 4. Incoherencias (I) y huecos (H) detectados al elaborar la matriz. Elaboración propia.*

#### 6.1.7. Mantenimiento de la matriz

Lo que más se repite en las fuentes es que una matriz que no se actualiza deja de servir [34], [37]. Con lo que ya usamos en el proyecto se puede mantener sin mucho esfuerzo:

- Etiquetar cada prueba JUnit con el requisito que verifica, por ejemplo `@Tag("RF-08")`, y usar `@DisplayName` con el escenario Gherkin [40]. Así se puede ejecutar solo lo relacionado con un requisito y la columna de pruebas se rellena casi sola.
- Usar las mismas etiquetas (@RF-08, @HU-08) si en algún momento pasamos los escenarios Gherkin a Cucumber [4].
- Escribir en cada PR la issue que resuelve y el RF afectado, y enlazarla desde Development cuando el PR vaya contra develop [41].
- Añadir a la plantilla de PR una casilla del tipo "He actualizado la matriz de trazabilidad" e incluirla en la DoD.
- Revisar la matriz al cerrar cada sprint, con un responsable fijo, como recomienda la NASA. Propongo encargarme yo, ya que he preparado esta primera versión.

**Conclusiones**

La matriz cumple lo que pide el criterio de aceptación de la tarea 4.6: los 19 requisitos funcionales quedan vinculados con sus historias de usuario, sus reglas de negocio, sus componentes y sus pruebas, y los no funcionales con el diseño que los aborda. Lo más útil de hacerla no ha sido la tabla en sí, sino lo que ha salido al cruzar los documentos: seis incoherencias entre tareas que se hicieron por separado y cinco huecos que conviene resolver antes de empezar la implementación del Sprint 5. La más urgente es la I-01, porque afecta a la regla del estado de stock, que es el núcleo de la aplicación.

También me ha servido para entender que la trazabilidad no es un documento que se entrega una vez. Si cada prueba y cada PR llevan el identificador del requisito, la matriz se puede mantener casi al día sin trabajo extra, y la revisión de la DoD deja de ser una comprobación a ojo.

### 6.2. Verificación de la Definition of Done

**Responsable: Carmen Monge** · Issue [#214](https://github.com/stockscan-team/stockscan-sga/issues/214).

**Versión revisada:** rama **main**, commit [7ec13e5](https://github.com/stockscan-team/stockscan-sga/commit/7ec13e5dcb2178435e7f49be62269969352191de), 20 de diciembre de 2026

#### 6.2.1. Resultado

> **El Sprint 4 todavía no cumple la Definition of Done completa.** Se cumplen 3 de los 5 criterios del SOW. Ya se han corregido siete de los trece incumplimientos detectados en la revisión del 18 de diciembre. Quedan por resolver la imagen del diagrama E/R, la revisión en equipo y la integración en **develop**.

| ID | Criterio de la DoD | Resultado | Motivo principal |
|---|---|---|---|
| DoD-1 | Trazabilidad completa | **Cumple** | Los 19 requisitos funcionales tienen historia de usuario y fila en la matriz. |
| DoD-2 | Coherencia arquitectónica | **No cumple** | Una imagen del diagrama E/R está desactualizada y no coincide con el esquema. |
| DoD-3 | Modelo físico ejecutable | **Cumple** | El script se ejecuta sin errores. El diccionario de datos completo se desarrollará más adelante. |
| DoD-4 | Seguridad verificada por diseño | **Cumple** | Están definidos los cuatro elementos que se exigen. |
| DoD-5 | Validación en equipo | **No cumple** | Hay contenido que se ha subido a **main** sin la revisión de otra persona. |

#### 6.2.2. Alcance

Se han revisado los entregables de las tareas 4.1 a 4.5 frente a los cinco criterios de la DoD definida en el SOW. El Sprint 4 es de análisis y diseño, y los requisitos imprescindibles se implementan a partir del Sprint 5. Por eso se comprueba que cada historia esté definida, tenga criterios de aceptación y esté trazada, no que esté programada.

#### 6.2.3. Compilación y pruebas

Se ha ejecutado **clean verify** en NetBeans sobre **stockscan-conjunto**. Este proceso compila los dos módulos desde cero y lanza todas las pruebas.

| Comprobación | Resultado |
|---|---|
| Compilación | "BUILD SUCCESS" |
| Pruebas unitarias | "Tests run: 157, Failures: 0, Errors: 0, Skipped: 1" |
| Pruebas de integración | "Tests run: 5, Failures: 0, Errors: 0, Skipped: 0" |
| GitHub Actions en **main** | Correcto: ejecución n.º 184, commit 7ec13e5 |

La prueba omitida comprueba las mayúsculas y minúsculas de las rutas. Está desactivada en Windows y macOS, y se ejecuta en GitHub Actions, que utiliza Linux.

**Evidencias:** Resultado en NetBeans.

<div align="center">

<img width="396" height="61" alt="resultado test 157 correctas" src="https://github.com/user-attachments/assets/f915a80d-b4a7-4d5e-a2e8-b643ec6b2fbf" /><br/>

<img width="515" height="369" alt="resultado test y build success" src="https://github.com/user-attachments/assets/a57ddd7e-bd29-407e-8b8e-9b610e9506f3" />

</div>

**Evidencia:** Ejecución en GitHub Actions.

<div align="center">

<img width="1016" height="390" alt="marca verde actions main" src="https://github.com/user-attachments/assets/85667d46-099d-4eed-a3c0-d7b82cdc2fdf" />

</div>

**Límite de estas pruebas:** cubren sobre todo el componente visual y los informes, por lo que no demuestran que las historias de usuario estén implementadas. Las clases **ProductoDAO** y **DatabaseConnection** siguen pendientes de desarrollo. Las pruebas de la aplicación móvil no se han ejecutado en esta revisión.

#### 6.2.4. Revisión de cada criterio

##### DoD-1. Trazabilidad completa: cumple

Cada requisito, de RF-01 a RF-19, tiene su historia de usuario (HU-01 a HU-19), dos escenarios Gherkin (caso correcto y caso de error) y una fila en la matriz de trazabilidad (#213).

##### DoD-2. Coherencia arquitectónica: no cumple

Los cinco tipos de diagrama que pide la DoD están en el repositorio: casos de uso, arquitectura, secuencia, E/R y modelo lógico. Los diagramas E/R en Mermaid ya coinciden con las 11 tablas de "schema.sql", y "ArquitecturaFrontend.md" ya utiliza las rutas de Maven.

Queda una diferencia entre los diagramas (INC-10):

- **Imagen del diagrama E/R.** Los archivos "er-bloque2-equipo-comunicacion.svg" y "er-bloque2-equipo-comunicacion.png" se exportaron antes de corregir el diagrama. No muestran el campo **descripcion** de **TAREA** y la relacionan con **PRODUCTO** en lugar de con **PRODUCTO_ALMACEN**.

También se han detectado estas diferencias entre los requisitos y el diseño (INC-02). El equipo ha decidido mantener los documentos como están en este sprint, por lo que quedan registradas para revisarlas al implementar cada función:

- **Regla de stock (I-01).** Con un stock igual al mínimo, RN-02 indica "Stock bajo", pero la vista **alertas_stock** no genera la alerta.
- **Contraseñas (I-02).** RNF-02 pide Argon2id y el diseño de seguridad propone PBKDF2.
- **Chat (I-03).** RF-18 y HU-18 describen mensajes que solo ven los participantes, pero el diseño de la base de datos y la matriz RBAC contemplan un chat general.
- **Perfiles y roles (I-04).** Los casos de uso tienen seis perfiles y la base de datos, tres roles. La correspondencia no está documentada en los requisitos ni en el diseño.
- **Fichajes (I-05).** El control de asistencia está fuera del alcance en MoSCoW, pero existen la tabla **fichaje** y sus permisos en la matriz RBAC.

La asignación de turnos y tareas (RF-19) se ha aplazado por escrito en "PerfilesRequisitosMoSCoW.md", con su motivo. El diagrama de casos de uso se ampliará cuando se aborde ese requisito.

##### DoD-3. Modelo físico ejecutable: cumple

El script "schema.sql" se ha ejecutado sobre una base SQLite vacía sin errores. Crea 11 tablas, 3 vistas, 8 triggers y 16 índices, y la comprobación **PRAGMA integrity_check** devuelve "ok". El detalle y las capturas se recogen en #216.

El diccionario de datos completo se desarrollará en un sprint posterior, junto con su comparación con "schema.sql" (ver "Tareas a futuro").

##### DoD-4. Seguridad verificada por diseño: cumple

| Elemento que exige la DoD | Estado |
|---|---|
| Matriz RBAC | **Cumple.** Definida para los tres roles. |
| Reglas de validación | **Cumple.** Definidas en "DisenoSeguridad.md" y reforzadas con restricciones en SQLite. |
| Gestión de secretos | **Cumple.** El procedimiento y las exclusiones de ".gitignore" están definidos, y ".env.example" contiene valores ficticios. |
| Formato estándar de errores | **Cumple.** "DisenoSeguridad.md" define los campos **codigo**, **mensaje** y **fecha**, y ocho códigos de error. |

Se comprueba el diseño, no su implementación. La revisión de seguridad de QA se documenta en #217.

##### DoD-5. Validación en equipo: no cumple

- **Pull Requests de los entregables.** Se han localizado ocho: #177 a #180, de base de datos; #181, de seguridad; y #238 a #240, con las últimas correcciones. El resto del contenido se subió directamente a **main**, incluidas las correcciones INC-04, INC-08, INC-09 e INC-13.
- **Aprobaciones.** Ninguno de los ocho tiene revisión: en todos aparece "No reviews". El detalle se recoge en #218.
- **Sprint Board.** Las tareas 4.1 a 4.4 (#169, #170, #171 y #173) están cerradas y en la columna "Done".

##### Integración en develop: pendiente

A la rama **develop** le faltan 448 commits de **main** y sigue en uno del 28 de septiembre. No tiene cambios propios, por lo que se puede actualizar sin conflictos. El detalle se documenta en #219.

**Evidencias:** Comprobaciones en la terminal.

<div align="center">

<img width="558" height="353" alt="salida comandos terminal" src="https://github.com/user-attachments/assets/04ae1256-bd7a-4270-8efb-9f570dfe854c" />

</div>

#### 6.2.5. Incumplimientos

Se mantiene la numeración de la revisión anterior.

##### 6.2.5.1. Resueltos

| ID | Corrección comprobada | Evidencia |
|---|---|---|
| INC-01 | El diagrama E/R coincide con el esquema y los dos archivos tienen la extensión ".md". | #239 |
| INC-03 | "ArquitecturaFrontend.md" utiliza las rutas de Maven. | #238 |
| INC-04 | Se ha creado ".env.example" con valores ficticios. | Commit 69b406e |
| INC-05 | Se ha definido el formato estándar de errores. | #240 |
| INC-08 | La tabla MoSCoW incluye el valor de negocio y el esfuerzo de 1 a 5 de cada grupo de prioridad. | "PerfilesRequisitosMoSCoW.md", commit 59e553c |
| INC-09 | Las 19 historias tienen dos escenarios: el caso correcto y el de error. | "HistoriasCasosdeUso.md", commit 9b8459a |
| INC-13 | Se han completado "pull_request_template.md" y el estado del sprint en "README.md". | Commits c1522e0 y 61c7f8a |

##### 6.2.5.2. Pendientes antes de etiquetar la versión v0.4.0

| ID | Qué falta | Solución | Responsable | Issue |
|---|---|---|---|---|
| INC-06 | Hay contenido sin la revisión de otra persona. | Revisarlo y aprobarlo en un Pull Request de **main** a **develop**. | Todo el equipo | Tareas 4.1 a 4.5 |
| INC-07 | La rama **develop** no contiene los entregables. | Fusionar ese mismo Pull Request. | Carmen | Tareas 4.1 a 4.5 |
| INC-10 | Los diagramas ya están en SVG y PNG, pero la imagen del bloque 2 del E/R está desactualizada. | Volver a exportar ese diagrama en los dos formatos. | Ángel | 4.3 (#173) |

##### 6.2.5.3. Aplazado por decisión del equipo

| ID | Qué queda registrado | Motivo | Cuándo se revisa |
|---|---|---|---|
| INC-02 | Las diferencias I-01 a I-05 entre los requisitos y el diseño, y la asignación de turnos y tareas en el diagrama (RF-19). | El Sprint 4 es de análisis y diseño, y la mayoría de esas funciones todavía no están implementadas. | Al implementar cada función, a partir del Sprint 5. |

##### 6.2.5.4. Conviene resolverlo antes de la entrega

No forma parte de los cinco criterios de la DoD, pero está anotado como pendiente en la memoria.

| ID | Qué falta | Solución | Responsable |
|---|---|---|---|
| INC-11 | De los cuatro apartados pendientes en la memoria, ya están en el repositorio las fuentes y los archivos ".dot" de los casos de uso. Faltan la ejecución del DDL y la aprobación de seguridad. | Completar los dos apartados con los resultados de #216 y #217. | Carmen |

##### 6.2.5.5. Puede esperar al Sprint 5

| ID | Qué falta | Solución | Responsable |
|---|---|---|---|
| INC-12 | La matriz no recoge los cambios posteriores al 13 de diciembre. | Actualizar RF-16 e I-06, que ya está corregida. | Ángel |

##### 6.2.5.6. Seguimiento de los incumplimientos

| ID | Solución aplicada | Evidencia |
|---|---|---|
| INC-06 | Contenido revisado por el equipo y aprobado en GitHub por Ángel. | #242 |
| INC-07 | Entregables integrados en **develop**. | #242 |
| INC-10 | Imagen del diagrama E/R exportada de nuevo. | #241 |

#### 6.2.6. Resultado final

Se han resuelto los incumplimientos que impedían cumplir la DoD. **El Sprint 4 cumple los cinco criterios de la Definition of Done** y la versión queda preparada para crear la etiqueta v0.4.0 (#220). La unificación de las diferencias de INC-02 y el diccionario de datos completo quedan previstos para sprints posteriores.

#### 6.2.7. Cierre de la verificación

La revisión está hecha y los incumplimientos quedan registrados. La Definition of Done se confirmará cuando se completen estos puntos:

- [x] Imagen del diagrama E/R actualizada (#215).
- [x] Contenido revisado y aprobado mediante Pull Request (#218).
- [x] Entregables integrados en **develop** (#219).

Esta lista se volverá a comprobar antes de crear la etiqueta v0.4.0 (#220).

#### 6.2.8. Tareas a futuro

No son incumplimientos de este sprint, sino trabajo previsto para sprints posteriores:

- Unificar las diferencias I-01 a I-05 entre los requisitos y el diseño.
- Desarrollar el diccionario de datos completo y comprobar que coincide con "schema.sql".
- Implementar la comprobación de permisos en el servidor descrita en RF-02 y HU-02, cuando exista el servidor.

### 6.3. Revisión de diagramas y documentación

**Responsables: Ángel Luis Sánchez y Carmen Monge** · Issue [#215](https://github.com/stockscan-team/stockscan-sga/issues/215).

**Fecha de la revisión:** 20 de diciembre de 2026

#### 6.3.1. Resultado

> **Los diagramas coinciden con el modelo de datos y con la organización del proyecto.** Los errores encontrados en los diagramas y en los documentos técnicos se han corregido. Quedan registradas las diferencias aplazadas por el equipo (INC-02).

#### 6.3.2. Diagramas revisados

| Diagrama | Ubicación | Con qué se ha comparado | Resultado |
|---|---|---|---|
| Casos de uso, panel de gestión | "docs/diagrams" | Perfiles y requisitos de "PerfilesRequisitosMoSCoW.md" | Correcto. La asignación de turnos y tareas (RF-19) está aplazada. |
| Casos de uso, aplicación móvil | "docs/diagrams" | Perfiles y requisitos de "PerfilesRequisitosMoSCoW.md" | Correcto |
| Visión general de la arquitectura | "ArquitecturaFrontend.md" | Módulos y carpetas del repositorio | Correcto |
| Secuencia general de una acción | "ArquitecturaFrontend.md" | Capas descritas en la arquitectura | Correcto |
| Comunicación entre componentes | "ArquitecturaBackend.md" | Controladores y clases de acceso a datos | Correcto |
| Secuencia de consulta del inventario | "ArquitecturaBackend.md" | Capas descritas en la arquitectura | Correcto |
| Secuencia de registro de un movimiento | "ArquitecturaBackend.md" | Restricciones de "schema.sql" | Correcto |
| E/R, bloque 1: inventario | "docs/database/diagramas" | "schema.sql" | Correcto |
| E/R, bloque 2: equipo y comunicación | "docs/database/diagramas" | "schema.sql" | Corregido |

Los diagramas de secuencia describen el comportamiento previsto. Las clases **ProductoDAO** y **DatabaseConnection** todavía no tienen desarrollada su lógica, por lo que esa parte se comprobará cuando se implemente.

#### 6.3.3. Correspondencia entre el modelo de datos y el DDL

Se han comparado los dos bloques del diagrama E/R con la estructura que crea "schema.sql":

| Comprobación | Resultado |
|---|---|
| Tablas | Las 11 tablas aparecen en los diagramas con el mismo nombre. |
| Atributos | Los campos de cada tabla coinciden. |
| Relaciones | Las claves foráneas de las 11 tablas coinciden con las relaciones dibujadas. |

#### 6.3.4. Errores corregidos

| Error | Corrección |
|---|---|
| La imagen del bloque 2 del diagrama E/R era anterior a la última corrección. No mostraba el campo **descripcion** de **TAREA** ni su relación con **PRODUCTO_ALMACEN** (INC-10). | Se ha vuelto a exportar el diagrama en SVG y PNG (#241). |
| "ArquitecturaFrontend.md" situaba **ComponenteStockScan**, **BasePanel** y los eventos dentro de StockScanE, y no mencionaba el paquete **service**. | Se ha añadido una aclaración con la ubicación actual de esas clases. |
| "README.md" y "docs/README.md" enlazaban a "desarrollo_mvc.md", que está vacío. | Los enlaces llevan ahora a "ArquitecturaFrontend.md". |

#### 6.3.5. Pendiente o aplazado

| Punto | Situación |
|---|---|
| Diferencias I-01 a I-05 entre los requisitos y el diseño (INC-02) | Aplazadas por decisión del equipo. Se revisarán al implementar cada función. Están detalladas en #214. |
| Memoria del Sprint 4 | Recoge la nueva tabla MoSCoW, los escenarios y el formato de errores (1.5, 2.2 y 5.6). Se ha corregido el diagrama del apartado 3.2, que relacionaba **TAREA** con **PRODUCTO**, y el apartado 2.5 ya enlaza los archivos ".dot". El apartado 1 tiene ya la lista de fuentes de Elena, con sus citas. |
| Matriz de trazabilidad (INC-12) | Falta actualizar RF-16 e I-06. |

### 6.4. Verificación del script DDL

**Responsable: Carmen Monge** · Issue [#216](https://github.com/stockscan-team/stockscan-sga/issues/216).

#### 6.4.1. Resultado de la ejecución

Se ha ejecutado "schema.sql" en DB Browser for SQLite sobre una base vacía y, a continuación, los datos de demostración y los scripts de prueba.

| Script | Principal | Secundario | Resultado |
|---|---|---|---|
| "schema.sql" | - | - | 11 tablas, 3 vistas, 8 triggers y 16 índices, sin errores. |
| "ejecución_inicial.sql" | 0 | 0 | Saldo inicial correcto. |
| "Prueba1_entrada.sql" | 100 | 0 | Entrada de 100 unidades. |
| "Prueba2_raspaso_entre_almacenes.sql" | 70 | 30 | Traspaso de 30 unidades. |
| "Prueba3_Salida.sql" | 70 | 20 | Salida de 10 unidades. |
| "Prueba4_traspaso_interno.sql" | 70 | 20 | El traspaso interno no cambia el total. |
| "PruebasActividad.sql" | 70 | 20 | La ubicación inactiva se vacía y la entrada posterior se rechaza con "Ubicacion o almacen de destino inactivos". |
| "Comprobación-de_integridad.sql" | 70 | 20 | **foreign_key_check** no devuelve filas e **integrity_check** devuelve "ok". |

Los resultados coinciden con los previstos en el plan de pruebas para estas operaciones.

Salida de schema: sin errores
<div align="center">
  <img width="274" height="75" alt="salida schema" src="https://github.com/user-attachments/assets/2ce828b3-dadf-4467-bac6-47268fdc0573" />
</div>

Salida de ejecución_inicial: saldo inicial correcto
<div align="center">
  <img width="342" height="266" alt="salida y tabla ejecución_inicial" src="https://github.com/user-attachments/assets/3492cf68-53b3-4c87-acdd-bed1c7ad1d55" />
</div>

Salida de Prueba1_entrada: entrada de 100 unidades
<div align="center">
  <img width="501" height="118" alt="salida Prueba1" src="https://github.com/user-attachments/assets/01c01447-6fb3-4cfd-9fd1-89bb83a4c79d" /><br/>
  <img width="348" height="265" alt="tabla Prueba1" src="https://github.com/user-attachments/assets/275e3f08-5a58-403a-bffb-c33a83c8d445" />
</div>

Salida de Prueba2_raspaso_entre_almacenes: traspaso de 30 unidades
<div align="center">
  <img width="503" height="119" alt="salida Prueba2" src="https://github.com/user-attachments/assets/051671fa-d494-47c1-ae4d-5ef2edb73c89" /><br/>
  <img width="369" height="275" alt="tabla Prueba2" src="https://github.com/user-attachments/assets/ffc46bbf-733e-4ba7-b298-d882499f9aaa" />
</div>

Salida de Prueba3_Salida: salida de 10 unidades
<div align="center">
  <img width="498" height="125" alt="salida Prueba3" src="https://github.com/user-attachments/assets/8ddfe60d-738a-4141-907a-dea95ba3006d" /><br/>
  <img width="351" height="266" alt="tabla Prueba3" src="https://github.com/user-attachments/assets/d277cc9e-5eb9-46fe-b231-9449afe75964" />
</div>

Salida de Prueba4_traspaso_interno: traspaso interno no cambia el total
<div align="center">
  <img width="364" height="272" alt="salida Prueba4" src="https://github.com/user-attachments/assets/f02fac97-1ae1-4436-9638-9a9772493e7b" /><br/>
  <img width="352" height="277" alt="tabla Prueba4" src="https://github.com/user-attachments/assets/937493cb-b504-4f85-b258-39de9304ac97" />
</div>

Salida de PruebasActividad: ubicación inactiva se vacía y la entrada posterior se rechaza con "Ubicacion o almacen de destino inactivos"
<div align="center">
  <img width="406" height="141" alt="salida PruebasActividad" src="https://github.com/user-attachments/assets/a01b67e9-f1a8-4649-8430-856f2125f8c0" />
</div>

Salida Comprobación-de_integridad: **foreign_key_check** no devuelve filas e **integrity_check** devuelve "ok"
<div align="center">
  <img width="296" height="281" alt="salida ComprobaciónIntegridad" src="https://github.com/user-attachments/assets/be239269-521a-4580-9ceb-8d6ee871fba6" />
</div>

#### 6.4.2. Comprobación de la estructura

Se ha comprobado que la estructura que crea "schema.sql" coincide con el modelo de datos documentado (diagramas E/R de "docs/database/diagramas").

| Comprobación | Resultado |
|---|---|
| Tablas | Se crean las 11 tablas del modelo, todas de tipo STRICT, que obliga a respetar el tipo de cada columna. |
| Claves primarias | Cada tabla tiene su clave primaria. **producto_almacen** usa una clave compuesta por **id_producto** e **id_almacen**. |
| Claves foráneas | Hay 17 claves foráneas, todas con **ON DELETE RESTRICT**. Coinciden con las relaciones de los diagramas. **tarea** se relaciona con **producto_almacen** para que el producto esté configurado en el almacén de la tarea. |
| Restricciones | Cada tabla tiene restricciones CHECK sobre cantidades, estados, fechas y textos. Los códigos de almacén, categoría, producto y correo son únicos, y el código de ubicación es único dentro de cada almacén. |
| Reglas automáticas | 8 triggers protegen el historial de movimientos, las existencias y los límites de stock. Un índice único impide dos fichajes abiertos del mismo usuario. |
| Claves foráneas activas | **PRAGMA foreign_keys** devuelve 1. |

#### 6.4.3. Errores encontrados

No se han encontrado errores en el script. En las versiones anteriores el diagrama E/R no coincidía con el esquema en la tabla **tarea**; se corrigió en #239 y la imagen se volvió a exportar en #241.

Queda pendiente para un sprint posterior el diccionario de datos completo, con el que se comparará el script campo a campo.

**Evidencia.** Recuento de objetos creados.

<div align="center">
<img width="147" height="133" alt="image" src="https://github.com/user-attachments/assets/c3d8ebad-de5f-42b8-a064-57cefe5fc5fc" />
</div>

### 6.5. Revisión de requisitos de seguridad

**Responsable: Carmen Monge** · Issue [#217](https://github.com/stockscan-team/stockscan-sga/issues/217).

La primera revisión, del 19 de diciembre, dejaba pendiente el formato estándar de errores. Esta es la revisión final, hecha después de las correcciones del equipo.

#### 6.5.1. Registro de la revisión

| Dato | Valor |
|---|---|
| Revisión | Carmen Monge (DevOps & QA Engineer) |
| Fecha | 21 de diciembre de 2026 |
| Versión revisada | Rama **main**, commit 2f9cc90 |
| Documentos | "DisenoSeguridad.md", ".env.example", ".gitignore" y código de StockScanE y StockScanM |
| Resultado | **Diseño aprobado con observaciones** |

#### 6.5.2. Alcance

El Sprint 4 es de análisis y diseño. Se ha comprobado que cada medida de seguridad está definida y que el código actual no introduce riesgos. La implementación del acceso, los permisos y las consultas empieza en el Sprint 5, y las pruebas SEG-01 a SEG-12 se ejecutarán entonces.

#### 6.5.3. Revisión de cada punto

| Punto | Diseño | Código actual |
|---|---|---|
| Requisitos de seguridad | Revisados RNF-02, RNF-03, RNF-04 y RNF-10, y la matriz RBAC. | - |
| Autenticación | Definida: correo y contraseña, mensaje genérico ante cualquier fallo, sesión con cierre por inactividad y límite de intentos. | Sin implementar. Las pantallas de acceso de escritorio y móvil todavía no comprueban credenciales. |
| Permisos | Definidos en la matriz RBAC para los tres roles, con denegación por defecto. | Sin implementar. |
| Contraseñas | Definido el almacenamiento con hash y sal. Algoritmo pendiente: RNF-02 pide Argon2id y el diseño propone PBKDF2 (I-02, aplazada). | No hay contraseñas escritas en el código. |
| Validación de datos | Definida en el diseño y reforzada con las restricciones CHECK de SQLite (#216). | - |
| Inyección SQL | El diseño exige consultas parametrizadas con **PreparedStatement**. | Correcto. No hay ninguna consulta SQL en el código: **ProductoDAO** y **DatabaseConnection** están vacías. |
| Información sensible | ".gitignore" excluye bases de datos, copias, configuración local y registros. ".env.example" solo tiene valores ficticios. | Correcto. No hay bases de datos, contraseñas ni claves en el repositorio. |
| Gestión de errores | Definido el formato común con **codigo**, **mensaje** y **fecha**, y ocho códigos de error (INC-05). | Ver observación 1. |

#### 6.5.4. Observaciones

1. **Mensajes técnicos.** Al fallar la generación de un informe, **AbridorInformeStock** y **VisorInformePanel** muestran al usuario el texto de la excepción. Debe sustituirse por el mensaje del código ERROR_EXPORTACION al implementar el formato común de errores.
2. **Campo de contraseña.** En "Login.java", el campo de contraseña aparece relleno con el texto de NetBeans "jPasswordField1". Hay que dejarlo vacío.
3. **Algoritmo de contraseñas.** Se decidirá al implementar el acceso (I-02).
4. **Intentos fallidos.** Falta definir dónde se guardan para mantener el bloqueo entre reinicios.

#### 6.5.5. Vulnerabilidades

No se han encontrado vulnerabilidades en el código revisado. Las observaciones 1 y 2 se corregirán en el Sprint 5, junto con la implementación de las medidas.

### 6.6. Comprobación de Pull Requests

**Responsable: Carmen Monge** · Issue [#218](https://github.com/stockscan-team/stockscan-sga/issues/218).

**Fecha de la comprobación:** 20 de diciembre de 2026

#### 6.6.1. Resultado

> **Los Pull Requests del sprint están fusionados en main, pero ninguno tiene la aprobación de otra persona.** La revisión del equipo se hará en el Pull Request final de **main** a **develop** (#219).

#### 6.6.2. Pull Requests de los entregables

| Pull Request | Autor | Tarea | Contenido | Fusionado en **main** | Revisión |
|---|---|---|---|---|---|
| #177 | Álvaro | 4.3 (#173) | "schema.sql" | 7 de diciembre | "No reviews" |
| #178 | Álvaro | 4.3 (#173) | "datos_prueba.sql" | 7 de diciembre | "No reviews" |
| #179 | Álvaro | 4.3 (#173) | "comprobacion_inicial.sql" | 7 de diciembre | "No reviews" |
| #180 | Álvaro | 4.3 (#173) | "diseno_base_datos.md" | 7 de diciembre | "No reviews" |
| #181 | Álvaro | 4.5 (#174) | "DisenoSeguridad.md" | 8 de diciembre | "No reviews" |
| #238 | Ángel | 4.4 (#171) | "ArquitecturaFrontend.md" y diagramas exportados | 20 de diciembre | "No reviews" |
| #239 | Álvaro | 4.3 (#173) | Diagramas E/R en Mermaid | 20 de diciembre | "No reviews" |
| #240 | Álvaro | 4.5 (#174) | Formato común de errores en "DisenoSeguridad.md" | 20 de diciembre | "No reviews" |
| #241 | Ángel | 4.3 (#173) | Imagen del diagrama E/R y apartados 1.5, 2.2 y 5.6 de la memoria | 20 de diciembre | "No reviews" |

#### 6.6.3. Comprobación de los cambios

- **Base de datos (#177 a #179).** Los tres scripts se ejecutan sin errores sobre una base vacía.
- **Diagrama E/R (#239).** Coincide con las 11 tablas de "schema.sql".
- **Arquitectura (#238).** Las rutas ya son las de Maven. La imagen del bloque 2 del diagrama E/R se exportó antes de la corrección del #239 y se ha vuelto a exportar en el #241 (INC-10).
- **Seguridad (#181 y #240).** El documento define la matriz RBAC, las validaciones y el formato común de errores.
- **Comprobaciones automáticas.** En los nueve aparece "2 checks passed".
- **Relación con las tareas.** La columna "Tarea" de la tabla anterior indica la issue a la que corresponde cada uno.
- **Conflictos.** No queda ninguno pendiente, porque los nueve ya están fusionados.

#### 6.6.4. Contenido subido directamente a main

Estos entregables no pasaron por un Pull Request:

- **Requisitos, historias de usuario y casos de uso:** carpetas "docs/incidencias" y "docs/diagrams".
- **Primera versión de los documentos de arquitectura:** "ArquitecturaFrontend.md" y "ArquitecturaBackend.md".
- **Parte de la documentación de seguridad:** cambios posteriores en "DisenoSeguridad.md" y el archivo ".env.example".
- **Memoria del Sprint 4 y matriz de trazabilidad:** carpeta "docs/sprints/sprint-04/pi".

#### 6.6.5. Incumplimiento y solución

La DoD exige que todo el contenido se revise mediante un Pull Request aprobado. Este punto está registrado como INC-06 en #214.

Para resolverlo, se abrirá un Pull Request de **main** a **develop** con todos los entregables del sprint. Cada integrante revisará los documentos que no ha elaborado y dejará su aprobación antes de la fusión.

A partir de ahora, cada Pull Request tendrá la aprobación de otra persona antes de fusionarse.

### 6.7. Verificación de la integración en develop

**Responsable: Carmen Monge** · Issue [#219](https://github.com/stockscan-team/stockscan-sga/issues/219).

#### 6.7.1. Registro

| Dato | Valor |
|---|---|
| Revisión | Carmen Monge (DevOps & QA Engineer) |
| Fecha | 21 de diciembre de 2026 |
| Pull Request | #242, de **main** a **develop** |
| Revisión del equipo | Aprobado en GitHub por Ángel Luis Sánchez. Álvaro López lo revisó con un comentario favorable y lo fusionó. Elena Sáez dio su conformidad en un comentario. |
| Resultado | **Integración correcta** |

#### 6.7.2. Situación antes de integrar

**develop** seguía en el commit a7ff18f del 28 de septiembre, sin cambios propios. Los Pull Requests del Sprint 4 se fusionaron directamente en **main**, así que a **develop** le faltaban 456 commits. Esta desviación del flujo de trabajo se registró como INC-07 en #214.

#### 6.7.3. Comprobaciones

| Punto | Resultado |
|---|---|
| Rama **develop** | Existe. |
| Pull Requests aprobados | El #242 ha sido aprobado y fusionado en **develop** el 21 de diciembre. Los anteriores (#177 a #181 y #238 a #241) se fusionaron en **main** sin revisión, como se documenta en #218, y se han revisado dentro de este. |
| Cambios del Sprint 4 | **develop** contiene los requisitos, los diagramas, "schema.sql", el diseño de seguridad, ".env.example", la matriz de trazabilidad y la memoria. |
| Historial | El commit de fusión 3ccdca7 aparece en **develop** con el mensaje "Merge pull request #242 from stockscan-team/main". |
| Conflictos | Ninguno. La comparación de ramas devuelve "1  0": **develop** solo tiene de más el commit de fusión y no le falta nada de **main**. |
| Compilación | La ejecución #199 de GitHub Actions sobre **develop**, del commit 3ccdca7, termina correctamente. |
| Pruebas | La misma ejecución pasa las 157 pruebas unitarias y las 5 de integración sin fallos. |

#### 6.7.4. Incidencias

Con esta integración quedan resueltas INC-06 (Pull Requests sin aprobar) e INC-07 (**develop** desactualizada), registradas en #214. No se han encontrado incidencias nuevas.

**Evidencias.** Comparación de ramas y ejecución de GitHub Actions.
<div align="center">

<img width="489" height="49" alt="salida bash" src="https://github.com/user-attachments/assets/ccb704b7-c7ba-46a3-b77c-b9e0f0c6eb7d" />

<img width="1010" height="369" alt="action 3ccdca7" src="https://github.com/user-attachments/assets/a449cfed-08ce-4e1d-982c-ec7c40887ffd" />

</div>

### 6.8. Etiquetado de la versión v0.4.0

**Responsable: Carmen Monge** · Issue [#220](https://github.com/stockscan-team/stockscan-sga/issues/220).

#### 6.8.1. Registro

| Dato | Valor |
|---|---|
| Responsable | Carmen Monge (DevOps & QA Engineer) |
| Fecha | 21 de diciembre de 2026 |
| Etiqueta | v0.4.0 |
| Rama y commit | **develop**, commit 3ccdca7 (fusión del #242) |
| Versión publicada | [v0.4.0](https://github.com/stockscan-team/stockscan-sga/releases/tag/v0.4.0) |
| Resultado | **Versión etiquetada** |

#### 6.8.2. Comprobaciones antes de etiquetar

| Punto | Resultado |
|---|---|
| Entregables en **develop** | Integrados con el #242, aprobado por el equipo (#219). |
| Versión preparada | Se cumplen los cinco criterios de la Definition of Done (#214). La ejecución #199 de GitHub Actions sobre **develop** compila el proyecto y pasa las pruebas sin fallos. |
| Cambios pendientes de integración | Ninguno. La comparación de **develop** con **main** devuelve "1  0": a **develop** no le falta nada. |

#### 6.8.3. Creación y publicación

| Punto | Resultado |
|---|---|
| Commit de la etiqueta | El commit de fusión del #242 en **develop**, que contiene todos los entregables del Sprint 4. |
| Descripción | La versión publicada resume el contenido del sprint, su verificación y lo previsto para el Sprint 5. |
| Publicación en GitHub | La etiqueta se ha publicado en el repositorio remoto al crear la versión. |
| Etiqueta en el repositorio | v0.4.0 aparece en el apartado de etiquetas y en el de versiones. GitHub Actions ha vuelto a comprobarla en la ejecución #200, con resultado correcto. |
| Commit correcto | La etiqueta y la rama **develop** apuntan al mismo commit. |
| Historial de versiones | v0.4.0 figura después de v0.3.0, del 15 de noviembre de 2026. |

#### 6.8.4. Memoria

Los apartados 6.7 y 6.8 de la memoria se han completado después de crear la etiqueta, porque documentan la integración y esta misma versión. Por eso están en **main**, y no en el commit de la etiqueta.

#### 6.8.5. Contenido de la versión

La versión reúne los entregables de las tareas 4.1 a 4.6: requisitos, historias de usuario, diagramas, diseño de la base de datos, arquitectura, diseño de seguridad, matriz de trazabilidad y memoria. La descripción completa está en la versión publicada.

**Evidencias.** Versión publicada en GitHub y commit de la etiqueta.

<div align="center">

<img width="1211" height="701" alt="version4" src="https://github.com/user-attachments/assets/2e52e192-effa-442b-b0f2-8bf606c34d68" /><br/>

<img width="498" height="169" alt="bah version4" src="https://github.com/user-attachments/assets/8800648c-af0d-40ad-b961-692e4cba53ce" />

</div>

### 6.9. Revisión y finalización del SOW

**Responsable: Ángel Luis Sánchez** · Issue [#221](https://github.com/stockscan-team/stockscan-sga/issues/221).

> **Pendiente de incorporar:** la revisión final del documento SOW del Sprint 04 con los resultados de los apartados 1 a 6 y las decisiones que salgan de la revisión de incoherencias del apartado 6.3. La tarea sigue abierta.

### 6.10. Entrega en Classroom

**Responsable: Ángel Luis Sánchez** · Issue [#222](https://github.com/stockscan-team/stockscan-sga/issues/222).

> **Pendiente de incorporar:** la fecha de entrega, los archivos entregados y el enlace a la versión etiquetada. La tarea sigue abierta.

---

### 6.11. Aportación individual de Álvaro López de San Román

**Rol en el Sprint 04:** Backend y Data Lead.

Durante este sprint me he encargado del diseño de la base de datos, la organización del acceso a datos y la parte de backend del diseño de seguridad. Mi objetivo ha sido definir cómo se guarda y consulta la información de StockScan y qué comprobaciones necesita cada operación antes de incorporarla a la aplicación.

#### 6.11.1. Diseño y organización de los datos

He preparado el modelo conceptual, el modelo lógico y el esquema físico de SQLite. He organizado los diagramas en dos bloques para facilitar su lectura: inventario y equipo/comunicación. Ambos representan una misma base de datos; las entidades compartidas no son tablas duplicadas.

He definido las relaciones entre almacenes, ubicaciones, categorías, productos y movimientos. El catálogo de productos es común a la empresa y la tabla `producto_almacen` permite establecer los límites de stock de cada producto en cada almacén.

He planteado las existencias como un resultado del historial de movimientos. Una entrada suma unidades en el destino, una salida las resta del origen y un traspaso registra ambas ubicaciones en una única fila. De esta forma, no mantengo una segunda cantidad de stock independiente del historial.

El script `database/schema.sql` reúne las tablas, las claves, las restricciones, los índices, las vistas y los triggers. He separado los datos ficticios del script de creación y he documentado las comprobaciones previstas para poder repetirlas sobre una base de pruebas.

La ejecución independiente realizada por Carmen está recogida en el apartado 6.4: se crearon 11 tablas, 3 vistas, 8 triggers y 16 índices. Las operaciones comprobadas produjeron los saldos esperados y las consultas de integridad no detectaron incidencias. Estos resultados corresponden a las pruebas documentadas, no a todas las funcionalidades futuras de la aplicación.

He documentado el significado y las reglas de varios campos. El diccionario completo, campo a campo, queda pendiente para un sprint posterior, tal como recoge el cierre de QA.

#### 6.11.2. Arquitectura y acceso a datos

He definido las responsabilidades de los controladores, los objetos del modelo, los DAO y `DatabaseConnection`. Los controladores validan y coordinan; los DAO ejecutan consultas parametrizadas; la clase de conexión centraliza la apertura y configuración de SQLite.

He elaborado los diagramas de comunicación entre componentes y las secuencias de consulta de inventario y registro de movimientos. También he explicado el reparto de validaciones y el tratamiento de las transacciones: la aplicación solo debe comunicar un guardado correcto después de confirmar los cambios.

He diferenciado una acción visual del resultado de persistencia. Recibir un `StockScanEvent` no demuestra que los datos se hayan guardado: el controlador debe esperar al resultado de la operación.

Este trabajo describe el comportamiento previsto. La presencia de `ProductoDAO`, `DatabaseConnection` y `StockController` en el proyecto no acredita que su lógica esté integrada con el esquema definitivo. También he dejado documentado que el archivo SQLite local no se comparte automáticamente con la aplicación móvil.

#### 6.11.3. Seguridad, validaciones y errores

He preparado la propuesta de autenticación, sesión y autorización, junto con la matriz de permisos de backend. He definido las comprobaciones previas a las operaciones y la necesidad de obtener el usuario responsable desde la sesión.

En colaboración con Carmen, he documentado las medidas previstas para limitar el uso de datos personales y separar los mensajes de la interfaz de los registros técnicos. La revisión de seguridad y las medidas operativas del entorno corresponden a su parte de DevOps y QA.

He completado el formato común de errores con los campos `codigo`, `mensaje` y `fecha`. He incluido situaciones de validación, permisos, stock insuficiente, acceso a datos, guardado y exportación. Los mensajes dirigidos al usuario no deben mostrar contraseñas, hashes, SQL ni detalles internos.

También he definido que una consulta sin coincidencias devuelve una colección vacía y que una operación fallida nunca debe anunciarse como correcta. El formato de errores está documentado; su implementación y sus pruebas se realizarán en las tareas correspondientes.

#### 6.11.4. Correcciones y coordinación con el equipo

Tras la revisión de Carmen, he corregido los diagramas para incluir el campo `descripcion` de `TAREA` y representar su relación con `PRODUCTO_ALMACEN`. También he incorporado la extensión `.md` a los archivos de los diagramas y he completado el diseño del formato de errores.

| Aportación | Dónde se desarrolla en esta memoria | Evidencia registrada |
|---|---|---|
| Modelo de datos, DDL y plan de comprobación | Apartados 3.1–3.6 | Issue [#173](https://github.com/stockscan-team/stockscan-sga/issues/173), `database/schema.sql` y `database/tests/`. |
| Arquitectura de backend y diagramas de secuencia | Apartados 4.3–4.5 | Issue [#171](https://github.com/stockscan-team/stockscan-sga/issues/171) y `docs/architecture/ArquitecturaBackend.md`. |
| Propuesta de seguridad y validaciones | Apartados 5.1, 5.2, 5.3, 5.6 y 5.7 | Issue [#174](https://github.com/stockscan-team/stockscan-sga/issues/174) y `docs/security/DisenoSeguridad.md`. |
| Corrección de los diagramas E/R | Apartados 6.2 y 6.3 | Pull request [#239](https://github.com/stockscan-team/stockscan-sga/pull/239). |
| Formato común de errores | Apartado 5.6 | Pull request [#240](https://github.com/stockscan-team/stockscan-sga/pull/240). |
| Verificación independiente del DDL | Apartado 6.4 | Resultados y capturas de Carmen, issue [#216](https://github.com/stockscan-team/stockscan-sga/issues/216). |

Las diferencias funcionales agrupadas en INC-02 permanecen aplazadas por decisión del equipo. No las presento como resueltas: deberán unificarse al implementar las funciones afectadas, incluyendo las reglas de stock, las credenciales, el chat, los perfiles y los fichajes.

#### 6.11.5. Valoración personal

Mi principal aportación ha sido dejar una base documentada para implementar las operaciones de inventario y revisar su coherencia entre requisitos, diagramas y SQL. He procurado distinguir lo diseñado, lo comprobado y lo pendiente, para que el equipo pueda continuar sin confundir documentación con funcionalidad terminada.

La revisión conjunta me ha servido para detectar diferencias entre documentos y corregir relaciones que no estaban representadas correctamente. Para el siguiente sprint, debo completar el diccionario de datos, participar en la unificación de las decisiones pendientes y adaptar el acceso a datos al modelo que apruebe el equipo.

---

## 7. Referencias

Referencias en formato IEEE, numeradas por orden de aparición en la memoria.

[1] OWASP, «Authorization Cheat Sheet», *OWASP Cheat Sheet Series*. Disponible en: https://cheatsheetseries.owasp.org/cheatsheets/Authorization_Cheat_Sheet.html

[2] Oracle, «Warehouse Management: Receiving, Putaway, Replenishment, Picking and Shipping», *JD Edwards EnterpriseOne Documentation*. Disponible en: https://docs.oracle.com/cd/B28730_01/jded/acrobat/e1-80ewm0502.pdf

[3] *Systems and Software Engineering — Life Cycle Processes — Requirements Engineering*, ISO/IEC/IEEE 29148:2018, ISO, Ginebra, Suiza, nov. 2018. Disponible en: https://www.iso.org/standard/72089.html

[4] Cucumber, «Gherkin Reference», *Cucumber Documentation*. Disponible en: https://cucumber.io/docs/gherkin/reference/

[5] OWASP, «Password Storage Cheat Sheet», *OWASP Cheat Sheet Series*. Disponible en: https://cheatsheetseries.owasp.org/cheatsheets/Password_Storage_Cheat_Sheet.html

[6] OWASP, «Transport Layer Security Cheat Sheet», *OWASP Cheat Sheet Series*. Disponible en: https://cheatsheetseries.owasp.org/cheatsheets/Transport_Layer_Security_Cheat_Sheet.html

[7] Parlamento Europeo y Consejo de la Unión Europea, «Reglamento (UE) 2016/679 relativo a la protección de las personas físicas en lo que respecta al tratamiento de datos personales (RGPD)», *DOUE* L 119, 4 may. 2016. Disponible en: https://eur-lex.europa.eu/legal-content/ES/TXT/?uri=CELEX:32016R0679

[8] Comité Europeo de Protección de Datos, «Data protection basics», *EDPB*. Disponible en: https://www.edpb.europa.eu/sme/learn-the-basics/data-protection-basics_en

[9] W3C, «Web Content Accessibility Guidelines (WCAG) 2.2», *W3C Recommendation*. Disponible en: https://www.w3.org/TR/WCAG22/

[10] Microsoft, «Accessibility Insights for Windows», *Accessibility Insights*. Disponible en: https://accessibilityinsights.io/docs/windows/overview/

[11] SQLite, «Atomic Commit In SQLite». Disponible en: https://www.sqlite.org/atomiccommit.html

[12] Atlassian, «Prioritization frameworks: How to choose the right one», *Atlassian Agile Coach*. Disponible en: https://www.atlassian.com/agile/product-management/prioritization-framework

[13] M. Cohn, *User Stories Applied: For Agile Software Development*. Boston, MA, EE. UU.: Addison-Wesley, 2004.

[14] B. Wake, «INVEST in Good Stories, and SMART Tasks», *XP123*, 2003. Disponible en: https://xp123.com/invest-in-good-stories-and-smart-tasks/

[15] Equipo StockScan, «Estudio de viabilidad técnica de StockScan SGA», memoria del proyecto, 2026.

[16] Equipo StockScan, «4.1 Perfiles, requisitos (RF/RNF), reglas de negocio y priorización MoSCoW», issue #169, *stockscan-team/stockscan-sga*, GitHub, dic. 2026. Disponible en: https://github.com/stockscan-team/stockscan-sga/issues/169

[17] Object Management Group, «Unified Modeling Language (UML), versión 2.5.1», OMG, 2017. Disponible en: https://www.omg.org/spec/UML/2.5.1

[18] Graphviz, «Graphviz Documentation». Disponible en: https://graphviz.org/documentation/

[19] Microsoft, «Description of the database normalization basics», *Microsoft Learn*. Disponible en: https://learn.microsoft.com/en-us/office/troubleshoot/access/database-normalization-description

[20] SQLite, «STRICT Tables». Disponible en: https://www.sqlite.org/stricttables.html

[21] SQLite, «Appropriate Uses For SQLite». Disponible en: https://www.sqlite.org/whentouse.html

[22] SQLite, «Date And Time Functions». Disponible en: https://www.sqlite.org/lang_datefunc.html

[23] SQLite, «CREATE TABLE». Disponible en: https://www.sqlite.org/lang_createtable.html

[24] SQLite, «SQLite Foreign Key Support». Disponible en: https://www.sqlite.org/foreignkeys.html

[25] SQLite, «CREATE TRIGGER». Disponible en: https://www.sqlite.org/lang_createtrigger.html

[26] DB Browser for SQLite, sitio oficial. Disponible en: https://sqlitebrowser.org/

[27] SQLite, «PRAGMA Statements». Disponible en: https://www.sqlite.org/pragma.html

[28] OWASP, «Authentication Cheat Sheet», *OWASP Cheat Sheet Series*. Disponible en: https://cheatsheetseries.owasp.org/cheatsheets/Authentication_Cheat_Sheet.html

[29] OWASP, «Secrets Management Cheat Sheet», *OWASP Cheat Sheet Series*. Disponible en: https://cheatsheetseries.owasp.org/cheatsheets/Secrets_Management_Cheat_Sheet.html

[30] OWASP, «SQL Injection Prevention Cheat Sheet», *OWASP Cheat Sheet Series*. Disponible en: https://cheatsheetseries.owasp.org/cheatsheets/SQL_Injection_Prevention_Cheat_Sheet.html

[31] Equipo StockScan, «4.6 Matriz de trazabilidad, revisión de calidad (DoD) y cierre del SOW», issue #172, *stockscan-team/stockscan-sga*, GitHub, dic. 2026. Disponible en: https://github.com/stockscan-team/stockscan-sga/issues/172

[32] IEEE, *IEEE Reference Style Guide for Authors*, V 3.28.2025. Disponible en: https://docs.google.com/document/d/e/2PACX-1vSBoV_hTIURPZKtQkxI6bAONJtjyDLxQIUvCHi-XPzD8NKLcxRfZrpvQLFrjWZ3M6FFR_Obau3R-t63/pub

[33] O. C. Z. Gotel y A. C. W. Finkelstein, «An analysis of the requirements traceability problem», en *Proc. 1st Int. Conf. Requirements Engineering (ICRE)*, Colorado Springs, CO, EE. UU., 1994, pp. 94–101, doi: 10.1109/ICRE.1994.292398.

[34] Jama Software, «What is traceability? A guide for regulated product teams», *Requirements Management Guide*. Disponible en: https://www.jamasoftware.com/requirements-management-guide/requirements-traceability/

[35] Atlassian, «Requirements traceability matrix template», *Jira Templates*. Disponible en: https://www.atlassian.com/software/jira/templates/requirements-traceability-matrix

[36] Jama Software, «Bidirectional traceability: What it is and how to implement it», *Requirements Management Guide*. Disponible en: https://www.jamasoftware.com/requirements-management-guide/requirements-traceability/bidirectional-traceability/

[37] NASA, «SWE-052 - Bidirectional traceability between higher level requirements and software requirements», *NASA Software Engineering Handbook (SWEHB), NPR 7150.2B*. Disponible en: https://swehb.nasa.gov/display/SWEHBVB/SWE-052+-+Bidirectional+Traceability+Between+Higher+Level+Requirements+and+Software+Requirements

[38] K. Schwaber y J. Sutherland, «The 2020 Scrum Guide», *Scrum Guides*, nov. 2020. Disponible en: https://www.scrumguides.org/scrum-guide.html

[39] Equipo StockScan, «4.2 Historias de usuario / casos de uso y diagrama UML», issue #170, *stockscan-team/stockscan-sga*, GitHub, dic. 2026. Disponible en: https://github.com/stockscan-team/stockscan-sga/issues/170

[40] S. Bechtold *et al.*, *JUnit 5 User Guide*, versión 5.10.3. Disponible en: https://docs.junit.org/5.10.3/user-guide/

[41] GitHub, «Linking a pull request to an issue», *GitHub Docs*. Disponible en: https://docs.github.com/en/issues/tracking-your-work-with-issues/using-issues/linking-a-pull-request-to-an-issue

[42] Equipo StockScan, «4.3 Diseño de base de datos (E/R, lógico, físico DDL y diccionario)», issue #173, *stockscan-team/stockscan-sga*, GitHub, dic. 2026. Disponible en: https://github.com/stockscan-team/stockscan-sga/issues/173

[43] Equipo StockScan, «4.4 Visión general, arquitectura software y comunicación entre componentes», issue #171, *stockscan-team/stockscan-sga*, GitHub, dic. 2026. Disponible en: https://github.com/stockscan-team/stockscan-sga/issues/171

[44] Equipo StockScan, «4.5 Diseño de seguridad (RBAC, RGPD, validaciones) e integraciones/APIs», issue #174, *stockscan-team/stockscan-sga*, GitHub, dic. 2026. Disponible en: https://github.com/stockscan-team/stockscan-sga/issues/174

[45] Equipo StockScan, *stockscan-sga*, repositorio de GitHub, rama main, commit 1308012, 13 dic. 2026. Disponible en: https://github.com/stockscan-team/stockscan-sga

**Documentación del proyecto**

- Requisitos, historias, diseño y matriz: issues [#169](https://github.com/stockscan-team/stockscan-sga/issues/169), [#170](https://github.com/stockscan-team/stockscan-sga/issues/170), [#173](https://github.com/stockscan-team/stockscan-sga/issues/173), [#171](https://github.com/stockscan-team/stockscan-sga/issues/171), [#174](https://github.com/stockscan-team/stockscan-sga/issues/174) y [#172](https://github.com/stockscan-team/stockscan-sga/issues/172).
- Diagramas de casos de uso: `docs/diagrams/`.
- Base de datos: `database/schema.sql`, `database/datos_prueba.sql`, `database/tests/` y `docs/database/`.
- Arquitectura: `docs/architecture/ArquitecturaFrontend.md` y `docs/architecture/ArquitecturaBackend.md`.
- Seguridad: `docs/security/DisenoSeguridad.md` y `.gitignore`.
