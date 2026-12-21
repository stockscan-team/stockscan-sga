# Arquitectura Frontend y Visión General de StockScan SGA

> Documento complementario a [ArquitecturaBackend.md](ArquitecturaBackend.md) para completar la tarea **Visión General, Arquitectura Software y Comunicación entre Componentes** (Sprint 04 PI — Issue #171).

---

## 1. Visión general de la arquitectura

**StockScan SGA** es un Sistema de Gestión de Almacenes diseñado para digitalizar el control de inventario, la trazabilidad de movimientos (entradas, salidas y traspasos) y la coordinación operativa en almacén.

A nivel de sistema, la solución se estructura en **dos aplicaciones cliente** adaptadas a distintos perfiles de uso y una **capa de persistencia relacional local**:

1. **StockScanE (Aplicación de escritorio — Java 21 + Swing):**
   Orientada a la gestión integral del almacén, supervisión de stock, mapa de estanterías, trazabilidad, alertas, etiquetado y coordinación del equipo. Sigue una arquitectura en capas **MVC + DAO** e integra un componente visual propio (`stockscan-componente`) basado en eventos.
2. **StockScanM (Aplicación móvil — Flutter / Dart):**
   Orientada a los operarios de almacén en movilidad para realizar consultas rápidas de inventario, escaneo de códigos con cámara (`mobile_scanner`), entradas, salidas, traspasos, chat y agenda de turno. En la fase actual opera con estado local en memoria para validación de flujos e interfaz.
3. **Capa de datos (SQLite):**
   Definida en [`database/schema.sql`](../../database/schema.sql) mediante tablas `STRICT` con integridad referencial (`PRAGMA foreign_keys = ON`) y reglas de validación directamente en el esquema.

```mermaid
flowchart TB
    subgraph Escritorio["StockScanE (Java 21 · Swing)"]
        VE["Vistas y Componente StockScan\n(pages / components / events)"]
        CE["Controladores\n(controller)"]
        ME["Modelo y DAOs\n(model / model.dao)"]
    end

    subgraph Datos["Persistencia Local"]
        DB[("SQLite\n(database/schema.sql)")]
    end

    subgraph Movil["StockScanM (Flutter · Dart)"]
        PM["Pantallas y Widgets\n(pantallas / componentes)"]
        EM["Estado en Memoria\n(modelos/sesion.dart)"]
    end

    VE <-->|"StockScanEvent / Listeners"| CE
    CE <-->|"Objetos del modelo"| ME
    ME <-->|"SQL parametrizado (JDBC)"| DB
    PM <-->|"Eventos táctiles / Cámara / setState"| EM
```

> **Alcance de la fase actual:** En esta iteración no existe un servidor central desplegado. `StockScanE` trabaja contra SQLite local y `StockScanM` mantiene su estado en memoria. La sincronización compartida entre escritorio y móvil se plantea como evolución futura mediante un servicio/API común.

---

## 2. Patrón arquitectónico utilizado y justificación

### 2.1. Patrón MVC + DAO en StockScanE (Escritorio)

Para la aplicación principal de escritorio se adopta el patrón **Modelo-Vista-Controlador (MVC)** combinado con **Data Access Object (DAO)**:

- **Modelo (`com.stockscan.model`):** encapsula las entidades del dominio (`Producto`, `Estanteria`, `Movimiento`, `Alerta`, `Operario`, `MensajeChat`) sin dependencias de la interfaz gráfica.
- **DAO (`com.stockscan.model.dao`):** aísla toda la lógica de acceso a SQLite (`DatabaseConnection`, `ProductoDAO`), evitando sentencias SQL en vistas o controladores.
- **Vista (`com.stockscan.view`):** reúne las pantallas Swing (`pages`), los componentes reutilizables (`components`) y los eventos propios (`events`). Su única responsabilidad es mostrar información, capturar la interacción del usuario y emitir eventos.
- **Controlador (`com.stockscan.controller`):** recibe las acciones de la vista, valida sesión, permisos y formato de datos, coordina las llamadas a los DAO y decide qué respuesta visual mostrar.

#### Justificación de la elección

| Criterio | Beneficio en StockScan SGA |
| :--- | :--- |
| **Desacoplamiento** | Permite modificar pantallas Swing o cambiar consultas SQL sin afectar al resto de capas. |
| **Trabajo en paralelo** | Facilita la división del equipo por roles (UI/Frontend, Controladores, Backend/DAO y Base de Datos) sin bloqueos continuos. |
| **Testabilidad** | Los eventos del componente visual y la lógica de negocio pueden probarse con JUnit (`StockScanE/src/test/java/`) de forma aislada respecto a la base de datos. |
| **Reutilización** | El componente visual propio (`stockscan-componente-1.0.0.jar`) se integra mediante un contrato estable de eventos (`StockScanEvent` y `StockScanListener`). |
| **Mantenibilidad** | Centraliza el control de errores y transacciones en Backend/DAO, evitando duplicar lógica en cada formulario `.form`. |

### 2.2. Arquitectura modular basada en widgets en StockScanM (Móvil)

En la aplicación móvil en Flutter se sigue una **organización modular por responsabilidades** (`pantallas`, `componentes`, `modelos` y `tema`), gestionando el estado con `StatefulWidget` y `setState` sobre `lib/modelos/sesion.dart`.

Esta decisión evita sobreingeniería en la fase actual de prototipo funcional, manteniendo una curva de aprendizaje baja para el equipo y permitiendo incorporar en el futuro un gestor de estado o una capa de repositorio/API sin reescribir las pantallas.

---

## 3. Componentes y módulos del sistema

### 3.1. Módulos de StockScanE (`StockScanE/src/main/java/com/stockscan/`)

| Módulo / Paquete | Elementos principales | Responsabilidad |
| :--- | :--- | :--- |
| **Raíz (`com.stockscan`)** | `MainFrame` | Ventana principal contenedora de la aplicación de escritorio. |
| **Vista — Páginas (`view.pages`)** | `Login`, `DashboardPanel`, `StockPanel`, `MapaAlmacenPanel`, `TrazabilidadPanel`, `AlertasPanel`, `EtiquetasPanel`, `AgendaPanel`, `ChatPanel`, `EquipoPanel` | Pantallas funcionales de la aplicación (Swing + formularios `.form` de NetBeans). |
| **Vista — Componentes (`view.components`)** | `BasePanel`, `ComponenteStockScan`, `ComponenteAccionStockScan`, `FeedbackStockScan` | Componentes visuales reutilizables y sistema de feedback visual (empaquetados también en `stockscan-componente-1.0.0.jar`). |
| **Vista — Eventos (`view.events`)** | `StockScanEvent`, `StockScanListener` | Contrato de comunicación desacoplada entre los componentes visuales y los controladores. |
| **Controladores (`controller`)** | `MainController`, `StockController`, `ChatController`, `FeedbackController` | Coordinación de navegación, validaciones previas, gestión de flujo y comunicación con el modelo/DAO. |
| **Modelo (`model`)** | `Producto`, `Estanteria`, `Movimiento`, `Alerta`, `Operario`, `MensajeChat` | Representación de las entidades de negocio del almacén. |
| **Persistencia (`model.dao`)** | `DatabaseConnection`, `ProductoDAO` *(y futuros DAOs de movimientos, usuarios, etc.)* | Apertura centralizada de conexiones SQLite, ejecución de consultas parametrizadas y control transaccional. |

**BasePanel**, **ComponenteStockScan**, **StockScanEvent** y **StockScanListener** se encuentran en el módulo "stockscan-componente", dentro de la carpeta "stockscan-componente/src/main/java/com/stockscan/view". StockScanE los utiliza como dependencia de Maven.

El paquete **service** de StockScanE contiene la generación de informes: las clases **ServicioInformeInventario** y **TareaInformeInventario** y los paquetes **filtros**, **graficos**, **pdf**, **plantillas** y **totales**.

### 3.2. Módulos de StockScanM (`StockScanM/lib/`)

| Módulo | Elementos principales | Responsabilidad |
| :--- | :--- | :--- |
| **Entrada y tema** | `main.dart`, `main_vista_previa.dart`, `tema.dart` | Arranque de la app (flujo normal y modo vista previa) y definición de paleta/estilos. |
| **Pantallas (`pantallas/`)** | `acceso.dart`, `principal.dart`, `inventario.dart`, `operaciones.dart`, `camara.dart`, `chat.dart`, `agenda.dart` | Vistas táctiles para operarios, incluido el escaneo con cámara (`mobile_scanner`). |
| **Componentes (`componentes/`)** | `comunes.dart`, `marco_adaptable.dart` | Tarjetas, etiquetas, avisos y contenedor adaptable para distintas pantallas. |
| **Estado local (`modelos/`)** | `sesion.dart` | Almacenamiento temporal en memoria de catálogo, movimientos, mensajes y agenda. |

### 3.3. Módulos de Base de Datos y Calidad

- **Base de datos (`database/`):** `schema.sql` (definición de tablas y restricciones), `datos_prueba.sql`, `comprobacion_inicial.sql` y scripts de validación en `database/tests/` (`Prueba1_entrada.sql` a `Prueba4_traspaso_interno.sql`, integridad y actividad).
- **Pruebas (`StockScanE/src/test/java/`, `StockScanM/test/`):** baterías JUnit sobre eventos/componentes de escritorio (`StockScanTest`, `PruebaBasePanel`, `PruebaFeedbackIntegrado`, etc.) y pruebas de formulario/sesión en Flutter (`login_test.dart`, `sesion_test.dart`).

---

## 4. Comunicación entre componentes

### 4.1. Flujo de comunicación en StockScanE

La comunicación entre capas sigue un flujo unidireccional controlado por eventos, garantizando que la vista nunca acceda directamente a la base de datos y que el DAO nunca manipule ventanas ni diálogos visuales:

1. **Interacción en la Vista:** El usuario realiza una acción en un panel (`StockPanel`, `MapaAlmacenPanel`, etc.) o en un componente `ComponenteStockScan`.
2. **Emisión de evento:** El componente construye un `StockScanEvent` y notifica a los `StockScanListener` registrados (controladores).
3. **Validación y coordinación en el Controlador:** El controlador correspondiente (`StockController`, `MainController`, etc.) valida la sesión activa, los permisos del operario y el formato de los datos de entrada.
4. **Acceso a datos en el DAO:** Si la validación es correcta, el controlador invoca al DAO (`ProductoDAO`, etc.), que solicita una conexión a `DatabaseConnection` (con `PRAGMA foreign_keys = ON`), ejecuta la consulta o transacción SQL parametrizada y devuelve los objetos del modelo o informa del error.
5. **Respuesta y feedback visual:** El controlador interpreta el resultado del DAO y actualiza la vista o invoca a `FeedbackController` / `FeedbackStockScan` para mostrar al usuario la confirmación o el motivo del rechazo.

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

*(El detalle interno de conexiones, transacciones y los diagramas de secuencia específicos de consulta de inventario y registro de movimientos se encuentran documentados en [ArquitecturaBackend.md](ArquitecturaBackend.md).)*

### 4.2. Flujo de comunicación en StockScanM

En la aplicación móvil, la comunicación se resuelve de forma local dentro del árbol de widgets de Flutter:

1. El operario interactúa con una pantalla (`inventario.dart`, `operaciones.dart`, etc.) o captura un código mediante `camara.dart` (`mobile_scanner`).
2. La pantalla valida la operación y actualiza los datos temporales en `lib/modelos/sesion.dart`.
3. Mediante `setState`, Flutter reconstruye los widgets afectados y refleja al instante el nuevo stock o movimiento en la interfaz.

### 4.3. Comunicación entre StockScanE y StockScanM

Actualmente **no existe comunicación directa** en tiempo real entre `StockScanE` y `StockScanM`, ya que la base de datos SQLite reside en local junto a la aplicación de escritorio. Para conectar ambos entornos en fases posteriores será necesario exponer un servicio intermedio (API REST sobre HTTP/JSON) que centralice la autenticación y la persistencia compartida.
