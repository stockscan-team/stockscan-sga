
## Análisis de requisitos de StockScan SGA

### Identificación de usuarios y perfiles

Hemos partido de las funciones reales de un almacén y de los permisos que separan los SGA habituales [5]. Tres decisiones de entrada:

- **No hay perfil "Invitado".** StockScan es de uso interno: todo acceso exige iniciar sesión (RF-01).
- **Dirección, proveedores y transportistas no son usuarios.** Son partes interesadas, pero no usan la app.
- **No hay perfil de sistema externo.** No consumimos servicios de terceros; los tickets de proveedor los importa un usuario (RF-15).

| ID | Perfil | Qué hace | Alcance |
|---|---|---|---|
| USR-01 | Administrador | Gestiona cuentas, roles y parámetros [5] | Configuración y usuarios |
| USR-02 | Responsable de almacén | Supervisa movimientos, asigna tareas y revisa alertas e historial [5], [6] | Consulta completa; autoriza ajustes |
| USR-03 | Responsable de inventario | Hace recuentos y propone ajustes [5] | Consulta y recuentos; ajustes autorizados por USR-02 |
| USR-04 | Operario de recepción | Registra y confirma las entradas [5] | Solo sus recepciones pendientes |
| USR-05 | Operario de almacén | Ubica, traslada y registra movimientos [5] | Movimientos y tareas asignadas |
| USR-06 | Operario de expedición | Verifica y confirma las salidas [5] | Salidas asignadas |

Los operarios (USR-04 a 06) trabajan con la app móvil. USR-01 a 03 usan el panel de gestión de escritorio. La matriz de permisos detallada se hará en el diseño de seguridad a partir de estos seis perfiles.

### Requisitos funcionales (RF)

Cada RF es atómico y lleva un criterio con el que podemos comprobar si está hecho [1], [2]. Los módulos son las secciones de la app: Acceso, Equipo, Stock, Escaneo, Movimientos, Alertas, Trazabilidad, Etiquetas, Inventario, Tickets, Informes, Mapa, Chat y Agenda.

| ID | Módulo | Requisito | Perfiles | Se da por bueno si… |
|---|---|---|---|---|
| RF-01 | Acceso | Iniciar y cerrar sesión con usuario y contraseña. | Todos | Credenciales válidas abren sesión; las erróneas dan un mensaje genérico; tras cerrar sesión se pide login otra vez. |
| RF-02 | Acceso | Cada perfil solo usa las funciones de su rol, comprobado en el servidor. | Todos | Una petición sin permiso se rechaza y no cambia datos. |
| RF-03 | Equipo | Crear, modificar y desactivar cuentas y asignar rol. | USR-01 | Una cuenta desactivada no entra y conserva su historial. |
| RF-04 | Stock | Consultar stock por producto y ubicación, buscando por nombre o código y filtrando por categoría. | Todos | Buscar un código existente devuelve su stock, mínimo y ubicación; uno inexistente da "sin resultados". |
| RF-05 | Stock | Mostrar el estado de cada producto (En stock, Stock bajo, Sin stock). | Todos | Coincide con RN-02 en todos los productos de prueba. |
| RF-06 | Stock | Alta y edición de productos. | USR-01, 02 | Un código repetido se rechaza (RN-06). |
| RF-07 | Escaneo | Identificar un producto escaneando QR o código de barras con la cámara. | USR-03 a 06 | Un código registrado muestra el producto; uno desconocido da un aviso y no toca el stock. |
| RF-08 | Movimientos | Registrar entradas con el flujo Escanear > Confirmar > Actualizar. | USR-04, 05 | Tras confirmar N unidades, el stock sube N; sin confirmar no cambia. |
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

### Requisitos no funcionales (RNF)

Cada RNF tiene una métrica y una forma de medirla [1]. Lo marcado como *orientativo* viene de la selección de métricas del proyecto y se plantea como objetivo inicial a validar con pruebas; estos umbrales son decisiones del proyecto, no valores impuestos por las fuentes externas.

| ID | Requisito | Umbral y cómo se comprueba |
|---|---|---|
| RNF-01 | Rendimiento | ≤ 1000 ms al confirmar; percentil 95 < 2 s en el resto (orientativo). Cronometrado en hoja de cálculo. |
| RNF-02 | Contraseñas con hash y *salt* | Argon2id (≥ 19 MiB, 2 iteraciones, paralelismo 1); bcrypt ≥ 10 solo sin Argon2id [9]. Revisión de la tabla de usuarios. |
| RNF-03 | Acceso a datos y comunicaciones seguros [4] | 0 accesos directos a SQLite; consultas parametrizadas; TLS ≥ 1.2. Revisión en cada *Pull Request* y prueba con texto malicioso. |
| RNF-04 | Protección de datos | Cada dato personal con finalidad y plazo documentados [10], [11]. Revisión documental. |
| RNF-05 | Usabilidad | ≤ 3 interacciones por confirmación; satisfacción ≥ 80 % (orientativo). Pruebas con el prototipo de Figma. |
| RNF-06 | Accesibilidad WCAG 2.2 AA [7], [8] | Contraste ≥ 4,5:1; 100 % con teclado [7]. Accessibility Insights y NVDA. |
| RNF-07 | Compatibilidad | Android (Flutter 3.35.2) y JDK 21. Prueba en dispositivo real. |
| RNF-08 | Integridad con SQLite [12] | 0 diferencias entre stock y movimientos. Prueba con varios hilos. |
| RNF-09 | Mantenibilidad [1] | 100 % de cambios vía *Pull Request*; cobertura ≥ 80 % (orientativo). Historial de GitHub y SonarQube. |
| RNF-10 | Copias de seguridad | Una copia restaurada es igual al original. Prueba de restauración. |

### Reglas de negocio

Son las normas del almacén, independientes de la tecnología [1]. Las implementará la capa de servicios del servidor.

| ID | Regla | Requisitos |
|---|---|---|
| RN-01 | Cuenta única: no hay dos cuentas activas con el mismo usuario. | RF-01, 03 |
| RN-02 | Estado de stock: **En stock** si se supera el mínimo; **Stock bajo** si es mayor que 0 y no supera el mínimo; **Sin stock** si es 0. | RF-04, 05, 11, 16 |
| RN-03 | Cantidades: enteros mayores que 0; una salida o traspaso no supera el stock de origen; un traspaso se aplica completo o no se aplica. | RF-08 a 10 |
| RN-04 | Movimientos inalterables: no se editan ni se borran; se corrigen con un ajuste. | RF-12, 14 |
| RN-05 | Ubicaciones con formato `PAS-XX-EST-XX`. | RF-04, 13, 17 |
| RN-06 | Código de producto único. | RF-06, 07 |
| RN-07 | Borrado lógico de usuarios y productos con historial. | RF-03, 06, 12 |
| RN-08 | Los ajustes los autoriza el responsable de almacén [5]. | RF-02, 14 |
| RN-09 | Ningún escaneo cambia el stock sin confirmación; una entrada pendiente solo la edita su autor. | RF-07 a 10, 15 |
| RN-10 | Una alerta activa como máximo por producto. | RF-11 |

### Priorización de requisitos (MoSCoW)

He ordenado los requisitos según lo que pasaría si no llegásemos a hacerlos [3]. Es una primera propuesta y la revisamos juntos en la planificación.

| Prioridad | Qué entra | Cuándo | Valor de negocio (1-5) | Esfuerzo (1-5) |
|---|---|---|---|---|
| **Imprescindible (Must)** | RF-01 a RF-09, RF-11, RF-12 y RNF-01 a 05, 07 y 08. | Sprint 5 | 5 | 4 |
| **Importante (Should)** | RF-10, RF-13, RF-14, RF-16, RF-17 y RNF-06, 09 y 10. | Sprint 6 | 3 | 3 |
| **Si hay tiempo (Could)** | RF-15, RF-18 y RF-19 | Si hay capacidad | 2 | 3 |
| **Fuera por ahora (Won't)** | Ver más abajo | No se hace | 1 | 5 |

*Valor de negocio: 1 = aporta poco, 5 = imprescindible para la operativa del almacén. Esfuerzo: 1 = muy bajo, 5 = muy alto. Valores orientativos por grupo.*

#### Qué es imprescindible y por qué

Lo que hace falta para que un operario pueda entrar, escanear un producto, confirmarlo y ver el stock actualizado [6]. También van aquí las alertas y el historial, porque el responsable de almacén las necesita para fiarse de los datos. Y la seguridad básica, la velocidad al escaneo (menos de 1 segundo ) y que el stock no se descuadre.

La parte del escaneo es la que más nos cuesta, porque Flutter es nuevo para el equipo. Por eso la dejo desde el Sprint 5.

#### Qué puede esperar

Traspasos, etiquetas, mapa e informes son útiles, pero hay alternativas mientras tanto: un traspaso se puede hacer como una salida y una entrada, y las etiquetas se pueden preparar fuera de la app. El chat, la agenda y la importación de tickets son los primeros que recortaría si vamos justos [3].

#### Lo que dejamos fuera

Control de asistencia, pedidos de cliente, modo sin conexión, etiquetas RFID/NFC, publicar en tiendas de apps e integración con ERP o IA. Es demasiado para el tiempo que tenemos y no es necesario para el MVP.

#### ¿Vamos bien de carga?

Más o menos. Lo imprescindible es el 59,5 % del esfuerzo estimado, justo por debajo del 60 % que se recomendaba [3]. Es un margen pequeño, así que si el calendario aprieta, empezaría quitando RF-13, RF-17 y RNF-10. El reparto entre Sprint 5 y 6 es provisional hasta que veamos cuánto avanzamos de verdad.

### Aplazamiento del RF-19 (Agenda)

El RF-19 permite asignar y consultar turnos y tareas: USR-02 las asigna desde el panel de gestión y los operarios (USR-04 a 06) las consultan en la app móvil. Se da por bueno cuando la tarea asignada aparece en la agenda del operario.

Se aplaza: queda en "Si hay tiempo" (Could), fuera de los Sprint 5 y 6, y solo se abordará si hay capacidad. No es necesario para el flujo central del MVP (escanear, confirmar y ver el stock actualizado) y ninguna regla de negocio depende de él, por lo que su valor de negocio es bajo (2). Su esfuerzo es medio (3), porque afecta a las dos aplicaciones, y el margen de lo imprescindible es pequeño (59,5 % frente al 60 % recomendado) con Flutter nuevo para el equipo. Por eso, junto con el chat (RF-18) y la importación de tickets (RF-15), es de los primeros que se recortarían.

Mientras no se implemente, los operarios siguen registrando entradas y salidas con el flujo Escanear > Confirmar > Actualizar (RF-08 y RF-09), y las referencias a tareas asignadas de los perfiles USR-02, USR-05 y USR-06 quedan pendientes de este requisito.

### Referencias

[1] ISO/IEC/IEEE, *ISO/IEC/IEEE 29148:2018 — Systems and software engineering — Life cycle processes — Requirements engineering*. [En línea]. Disponible en: https://www.iso.org/standard/72089.html. [Accedido: 2-dic-2026].

[2] Cucumber, “Gherkin Reference.” [En línea]. Disponible en: https://cucumber.io/docs/gherkin/reference/. [Accedido: 2-dic-2026].

[3] Atlassian, “Prioritization Frameworks: How to Choose the Right One.” [En línea]. Disponible en: https://www.atlassian.com/agile/product-management/prioritization-framework. [Accedido: 3-dic-2026].

[4] OWASP Foundation, “Transport Layer Security Cheat Sheet.” [En línea]. Disponible en: https://cheatsheetseries.owasp.org/cheatsheets/Transport_Layer_Security_Cheat_Sheet.html. [Accedido: 3-dic-2026].

[5] OWASP Foundation, “Authorization Cheat Sheet.” [En línea]. Disponible en: https://cheatsheetseries.owasp.org/cheatsheets/Authorization_Cheat_Sheet.html. [Accedido: 3-dic-2026].

[6] Oracle, “Warehouse Management — Receiving, Putaway, Replenishment, Picking and Shipping.” [En línea]. Disponible en: https://docs.oracle.com/cd/B28730_01/jded/acrobat/e1-80ewm0502.pdf. [Accedido: 4-dic-2026].

[7] World Wide Web Consortium (W3C), “Web Content Accessibility Guidelines (WCAG) 2.2.” [En línea]. Disponible en: https://www.w3.org/TR/WCAG22/. [Accedido: 4-dic-2026].

[8] Microsoft, “Accessibility Insights for Windows.” [En línea]. Disponible en: https://accessibilityinsights.io/docs/windows/overview/. [Accedido: 4-dic-2026].

[9] OWASP Foundation, “Password Storage Cheat Sheet.” [En línea]. Disponible en: https://cheatsheetseries.owasp.org/cheatsheets/Password_Storage_Cheat_Sheet.html. [Accedido: 2-dic-2026].

[10] Unión Europea, “Reglamento (UE) 2016/679 del Parlamento Europeo y del Consejo (Reglamento General de Protección de Datos), artículo 5.” [En línea]. Disponible en: https://eur-lex.europa.eu/legal-content/ES/TXT/?uri=CELEX%3A32016R0679. [Accedido: 3-dic-2026].

[11] Comité Europeo de Protección de Datos, “Data Protection Basics.” [En línea]. Disponible en: https://www.edpb.europa.eu/sme/learn-the-basics/data-protection-basics_en. [Accedido: 4-dic-2026].

[12] SQLite, “Atomic Commit In SQLite.” [En línea]. Disponible en: https://www.sqlite.org/atomiccommit.html. [Accedido: 4-dic-2026].
