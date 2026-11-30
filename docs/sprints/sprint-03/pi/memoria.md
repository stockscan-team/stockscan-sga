<div align="center">

# STOCKSCAN

## Memoria del Sprint 03 · Planificación y gestión del proyecto

### Proyecto Intermodular

**Proyecto transversal · StockScan SGA**

---

**Equipo**

Carmen Monge · Álvaro López de San Román  
Elena Sáez · Ángel Luis Sánchez

**Scrum Master:** Carmen Monge

**Fecha de edición:** 30 de noviembre de 2026  
**Fecha de cierre del sprint:** 30 de noviembre de 2026

**Estado del documento:** finalizado

</div>

---

## Índice

1. [Definición de especificaciones y API pública del componente](#1-definición-de-especificaciones-y-api-pública-del-componente)
   - [1.1. Objetivo y alcance](#11-objetivo-y-alcance)
   - [1.2. Investigación y justificación técnica](#12-investigación-y-justificación-técnica)
   - [1.3. Estructura y responsabilidades](#13-estructura-y-responsabilidades)
   - [1.4. Apariencia y comportamiento](#14-apariencia-y-comportamiento)
     - [1.4.1. Diseño visual](#141-diseño-visual)
     - [1.4.2. Reglas de interacción](#142-reglas-de-interacción)
     - [1.4.3. Accesibilidad básica](#143-accesibilidad-básica)
   - [1.5. Propiedades y valores iniciales](#15-propiedades-y-valores-iniciales)
     - [1.5.1. Validaciones y efectos de los setters](#151-validaciones-y-efectos-de-los-setters)
   - [1.6. Constructores](#16-constructores)
   - [1.7. Métodos públicos](#17-métodos-públicos)
   - [1.8. Evento público y receptores](#18-evento-público-y-receptores)
   - [1.9. Compatibilidad con JavaBeans](#19-compatibilidad-con-javabeans)
   - [1.10. Ejemplo previsto de utilización](#110-ejemplo-previsto-de-utilización)
   - [1.11. Relación con el trabajo previo](#111-relación-con-el-trabajo-previo)
   - [1.12. Criterios de aceptación](#112-criterios-de-aceptación)
   - [1.13. Conclusión](#113-conclusión)
2. [Codificación de la clase base y propiedades del componente](#2-codificación-de-la-clase-base-y-propiedades-del-componente)
   - [2.1. Creación de la clase base del componente](#21-creación-de-la-clase-base-del-componente)
   - [2.2. Propiedades y valores por defecto](#22-propiedades-y-valores-por-defecto)
   - [2.3. Constructores](#23-constructores)
   - [2.4. Métodos de acceso y modificación](#24-métodos-de-acceso-y-modificación)
   - [2.5. Configuración desde código y desde editores visuales](#25-configuración-desde-código-y-desde-editores-visuales)
   - [2.6. Documentación y verificación](#26-documentación-y-verificación)
3. [Implementación del sistema de eventos y listeners](#3-implementación-del-sistema-de-eventos-y-listeners)
   - [3.1. Detección de las interacciones del usuario](#31-detección-de-las-interacciones-del-usuario)
   - [3.2. Eventos y listeners propios](#32-eventos-y-listeners-propios)
   - [3.3. Registro y eliminación de listeners](#33-registro-y-eliminación-de-listeners)
   - [3.4. Desacoplamiento de la lógica de negocio](#34-desacoplamiento-de-la-lógica-de-negocio)
   - [3.5. Comprobación de las notificaciones](#35-comprobación-de-las-notificaciones)
4. [Configuración de adaptadores y enlace con la capa de persistencia](#4-configuración-de-adaptadores-y-enlace-con-la-capa-de-persistencia)
   - [4.1. Objetivo](#41-objetivo)
   - [4.2. Estado de partida](#42-estado-de-partida)
   - [4.3. Adaptadores](#43-adaptadores)
   - [4.4. Enlace de datos](#44-enlace-de-datos)
   - [4.5. Conexión con los modelos de dominio](#45-conexión-con-los-modelos-de-dominio)
   - [4.6. Lectura y escritura](#46-lectura-y-escritura)
   - [4.7. Ejecución asíncrona](#47-ejecución-asíncrona)
5. [Diseño y ejecución de pruebas unitarias sobre eventos y estados](#5-diseño-y-ejecución-de-pruebas-unitarias-sobre-eventos-y-estados)
   - [5.1. Repetir la prueba en NetBeans](#51-repetir-la-prueba-en-netbeans)
   - [5.2. Para qué sirve el archivo de GitHub Actions](#52-para-qué-sirve-el-archivo-de-github-actions)
6. [Integración del componente en la aplicación principal](#6-integración-del-componente-en-la-aplicación-principal)
   - [6.1. Objetivo](#61-objetivo)
   - [6.2. Incorporación del componente](#62-incorporación-del-componente)
   - [6.3. Conexión de propiedades y eventos](#63-conexión-de-propiedades-y-eventos)
   - [6.4. Verificación en el entorno real](#64-verificación-en-el-entorno-real)
   - [6.5. Comunicación entre capas](#65-comunicación-entre-capas)
   - [6.6. Problemas de integración y su corrección](#66-problemas-de-integración-y-su-corrección)
7. [Empaquetado modular (JAR/AAR) y documentación técnica](#7-empaquetado-modular-jaraar-y-documentación-técnica)
   - [7.1. Repetir el empaquetado en NetBeans](#71-repetir-el-empaquetado-en-netbeans)
   - [7.2. Evidencias obtenidas](#72-evidencias-obtenidas)
   - [7.3. Comandos equivalentes desde la raíz del repositorio](#73-comandos-equivalentes-desde-la-raíz-del-repositorio)
8. [Referencias](#8-referencias)

---

## 1. Definición de especificaciones y API pública del componente

### 1.1. Objetivo y alcance

El objetivo de esta tarea es definir el funcionamiento, la apariencia y la API pública de "ComponenteAccionStockScan", estableciendo cómo podrá utilizarse desde otras partes de la aplicación.

El componente permitirá representar una acción mediante un botón reutilizable, mostrar feedback visual y comunicar su activación a un receptor externo.

Se especifican:

- La estructura y las responsabilidades del componente.
- Los estados visuales y las reglas de interacción.
- Las propiedades y sus valores iniciales.
- Los constructores, getters y setters.
- Los métodos públicos y los eventos disponibles.
- Las convenciones necesarias para su utilización como JavaBean.

Este documento define el contrato previsto. La existencia de una especificación no implica que todos los métodos descritos estén implementados ni que se hayan ejecutado todas las pruebas de aceptación.

### 1.2. Investigación y justificación técnica

Se revisó la documentación oficial de Oracle sobre propiedades, eventos e introspección JavaBeans.

Las propiedades se exponen mediante métodos públicos con nombres convencionales, como **getTexto()** y **setTexto(...)**. Para propiedades booleanas se admite el prefijo **is**, como en **isEnabled()** [1].

Para los eventos se utilizan métodos de registro y eliminación con el patrón **add...Listener(...)** y **remove...Listener(...)**. La interfaz del receptor debe derivar de "EventListener" [2].

Estas convenciones permiten que las herramientas identifiquen propiedades, métodos y eventos mediante introspección. **Introspector** analiza la clase y sus superclases para obtener esa información [3].

También se consultó **ButtonModel** para distinguir entre una pulsación y una activación completada [4].

Los tutoriales JavaBeans utilizados corresponden a JDK 8. Las referencias de introspección y del modelo del botón corresponden a Java SE 21.

Los nombres, colores y dimensiones definidos en esta memoria son decisiones del proyecto.

### 1.3. Estructura y responsabilidades

| Elemento | Paquete | Responsabilidad |
|---|---|---|
| **ComponenteStockScan** | "com.stockscan.view.components" | Gestionar los receptores y distribuir notificaciones. |
| **ComponenteAccionStockScan** | "com.stockscan.view.components" | Mostrar el botón, gestionar su apariencia y exponer propiedades configurables. |
| **StockScanEvent** | "com.stockscan.view.events" | Transportar el origen, el código y el mensaje. |
| **StockScanListener** | "com.stockscan.view.events" | Definir cómo recibe una notificación el código cliente. |

"ComponenteAccionStockScan" heredará de "ComponenteStockScan" y utilizará la base visual Swing de su jerarquía de herencia.

Contendrá un **JButton** privado. El botón interno y el estado visual no se expondrán directamente al consumidor.

Se reutilizarán las clases de eventos existentes, evitando introducir un segundo mecanismo de suscripción.

El componente no consultará bases de datos ni ejecutará operaciones de inventario. La aplicación receptora decidirá cómo tratar cada notificación.

### 1.4. Apariencia y comportamiento

#### 1.4.1. Diseño visual

Para esta especificación se propone un tamaño preferido inicial de **260 × 54 píxeles**. El gestor de distribución podrá asignar otro tamaño según el espacio disponible.

Este valor pertenece al contrato propuesto. La integración visual documentada anteriormente utilizaba **260 × 60 píxeles**, ambos valores deberán unificarse al implementar la versión definitiva.

| Estado | Condición | Fondo | Texto |
|---|---|---|---|
| Reposo | Habilitado y sin interacción activa. | Azul `#1E40AF`. | Blanco `#FFFFFF`. |
| Hover | Puntero sobre el botón habilitado. | Azul `#2563EB`. | Blanco `#FFFFFF`. |
| Pulsado | Modelo presionado y armado. | Azul oscuro `#172554`. | Blanco `#FFFFFF`. |
| Deshabilitado | Componente deshabilitado. | Gris `#E2E8F0`. | Gris oscuro `#475569`. |

El foco será independiente de estos estados. Cuando el botón habilitado tenga el foco, mostrará un borde naranja `#F59E0B` de tres píxeles.

Se mantendrá el mismo espacio de borde cuando pierda el foco para evitar desplazamientos del contenido.

Los colores de reposo, hover y pulsado serán configurables. Los colores de foco y deshabilitación permanecerán fijos en esta primera especificación.

#### 1.4.2. Reglas de interacción

Se define el siguiente comportamiento:

1. Entrar o salir con el ratón actualiza la apariencia sin emitir una notificación de acción.
2. Mantener una pulsación válida muestra el estado pulsado.
3. Pulsar dentro y soltar dentro completa la activación.
4. Pulsar dentro y soltar fuera cancela la activación.
5. Si el puntero vuelve a entrar antes de soltar, la activación puede completarse.
6. Después de la interacción, se recupera el estado visual correspondiente.
7. El control debe poder alcanzarse mediante Tab y activarse con la asociación de teclado del botón, normalmente Espacio.
8. Deshabilitar el componente deshabilita también el botón interno.

Estas reglas se apoyan en la distinción entre los estados **pressed** y **armed** de **ButtonModel** [4].

La actualización de colores o del foco no emitirá por sí misma un evento de acción.

#### 1.4.3. Accesibilidad básica

El nombre accesible del botón se actualizará con su texto.

La descripción accesible explicará que la activación comunica una acción a un receptor externo.

Se comprobarán el foco visible y la activación mediante teclado. Estas comprobaciones constituyen una revisión básica, no una certificación completa de accesibilidad.

### 1.5. Propiedades y valores iniciales

| Propiedad | Tipo | Valor inicial | Getter | Setter |
|---|---|---|---|---|
| **texto** | **String** | "Confirmar artículo" | **getTexto()** | **setTexto(String texto)** |
| **codigo** | **String** | "ART-01" | **getCodigo()** | **setCodigo(String codigo)** |
| **mensaje** | **String** | "Acción confirmada" | **getMensaje()** | **setMensaje(String mensaje)** |
| **enabled** | **boolean** | **true** | **isEnabled()** | **setEnabled(boolean enabled)** |
| **colorReposo** | **Color** | **new Color(30, 64, 175)** | **getColorReposo()** | **setColorReposo(Color color)** |
| **colorHover** | **Color** | **new Color(37, 99, 235)** | **getColorHover()** | **setColorHover(Color color)** |
| **colorPulsado** | **Color** | **new Color(23, 37, 84)** | **getColorPulsado()** | **setColorPulsado(Color color)** |

**enabled** es una propiedad heredada. Se reutilizará su getter y se adaptará su setter para propagar el estado al botón interno, sin crear un atributo que duplique su significado.

Los getters y setters de las propiedades propias seguirán las convenciones JavaBeans [1].

No se define un setter público para el estado visual: este se calculará a partir de la interacción y de la disponibilidad del control.

El código **ART-01** es un valor de ejemplo. No representa automáticamente el producto seleccionado en una tabla.

#### 1.5.1. Validaciones y efectos de los setters

| Operación | Regla definida |
|---|---|
| Asignar **null** a texto, código o mensaje. | Lanzar **IllegalArgumentException** y conservar el valor anterior. |
| Asignar una cadena vacía. | Permitirla en esta versión del contrato. |
| Asignar **null** a un color configurable. | Lanzar **IllegalArgumentException** y conservar el valor anterior. |
| Cambiar el texto. | Actualizar el botón y su nombre accesible, solicitar actualización de distribución y pintado cuando corresponda. |
| Cambiar el código o el mensaje. | Modificar los datos de las futuras activaciones. |
| Cambiar un color. | Recalcular la apariencia del estado actual. |
| Deshabilitar el componente. | Deshabilitar el botón interno y cancelar su pulsación activa. |

Modificar una propiedad no emitirá un evento de acción.

Las operaciones sobre la interfaz se realizarán en el hilo de eventos de Swing. Los receptores evitarán ejecutar trabajo prolongado que bloquee ese hilo.

### 1.6. Constructores

Se especifican dos constructores:

| Firma | Finalidad |
|---|---|
| **public ComponenteAccionStockScan()** | Crear el componente con todos sus valores iniciales. |
| **public ComponenteAccionStockScan(String texto, String codigo, String mensaje)** | Crear el componente con los datos de la acción configurados. |

El constructor sin argumentos dejará el componente en un estado visual válido y habilitado.

El constructor parametrizado reutilizará la inicialización del constructor sin argumentos y aplicará las mismas validaciones que los setters.

Ningún constructor abrirá ventanas, solicitará credenciales ni necesitará una conexión externa. La construcción no emitirá eventos de acción.

### 1.7. Métodos públicos

Además de los accesores anteriores, se define el siguiente contrato:

| Método | Responsabilidad |
|---|---|
| **configurarNotificacion(String codigo, String mensaje)** | Configurar conjuntamente los datos de futuras activaciones. |
| **addStockScanListener(StockScanListener listener)** | Registrar un receptor, ignorando valores nulos y evitando registrar dos veces la misma instancia. |
| **removeStockScanListener(StockScanListener listener)** | Eliminar un receptor si está registrado. |
| **notificarObservadores(String codigo, String mensaje)** | Emitir una notificación explícita según la visibilidad y el contrato de la clase base. |

**configurarNotificacion(...)** validará ambos argumentos antes de modificar cualquiera de las propiedades. Si uno no es válido, conservará los dos valores anteriores.

Los métodos de registro y eliminación se heredarán de "ComponenteStockScan".

La visibilidad de **notificarObservadores(...)** deberá contrastarse con la versión de la clase base utilizada en la implementación. Si se mantiene público, su llamada directa será una emisión programática, no una simulación del clic.

En ese caso, no se supondrá que **enabled** impide las emisiones directas ni que los setters de la subclase validan los argumentos recibidos por el método heredado.

**actualizarEstadoVisual()** permanecerá privado. Tampoco se expondrá el botón interno.

### 1.8. Evento público y receptores

La comunicación funcional utilizará el contrato de eventos de StockScan.

| Elemento | Especificación |
|---|---|
| Evento | **StockScanEvent**. |
| Receptor | **StockScanListener**. |
| Método del receptor | **void alNotificarAccion(StockScanEvent evento)**. |
| Origen | Instancia del componente que emite la notificación. |
| Código | Valor configurado al completar la activación. |
| Mensaje | Valor configurado al completar la activación. |
| Momento de emisión | Una vez por activación válida. |
| Sin receptores | La operación finaliza sin entregar notificaciones. |
| Ejecución | Síncrona, en el hilo que realiza la emisión. |

Se mantienen los métodos **addStockScanListener(...)** y **removeStockScanListener(...)**, siguiendo la convención de eventos JavaBeans [2].

**StockScanEvent** conserva el origen del evento y los métodos **getCodigo()** y **getMensaje()**. Sus datos propios no dispondrán de setters.

Mientras la base recorra directamente su colección de receptores, estos no deberán modificar las suscripciones durante la recepción del evento.

Tampoco se garantiza la entrega a los receptores restantes si uno lanza una excepción no controlada. Estas limitaciones deberán revisarse durante la implementación.

### 1.9. Compatibilidad con JavaBeans

La API se define con las siguientes condiciones:

| Condición | Aplicación |
|---|---|
| Clase pública. | Permitir su uso desde otros paquetes. |
| Constructor público sin argumentos. | Facilitar su creación desde código y herramientas visuales. |
| Encapsulación. | Mantener privados el botón y los datos internos. |
| Accesores convencionales. | Utilizar **getX()**, **setX(...)** e **isEnabled()**. |
| Tipos coherentes. | Mantener el mismo tipo en el getter y el setter de cada propiedad. |
| Eventos convencionales. | Utilizar métodos de registro y eliminación de listeners. |
| Construcción independiente. | No depender de servicios externos para crear el componente. |

**Introspector** permite reconocer las propiedades, métodos y eventos a partir de la clase y de su jerarquía [3].

No se prevé una clase **BeanInfo** adicional mientras las convenciones permitan identificar correctamente la API.

Las propiedades propias no se declaran enlazadas en esta primera versión. Esto no elimina el comportamiento de las propiedades heredadas de Swing.

La persistencia del componente y el tratamiento de sus listeners deberán verificarse por separado si se exige guardar y recuperar el bean.

La compatibilidad práctica con el diseñador de NetBeans se comprobará después de implementar el contrato.

### 1.10. Ejemplo previsto de utilización

El siguiente ejemplo muestra cómo se utilizará la API definida. Requiere que los nuevos métodos estén implementados.

```java
ComponenteAccionStockScan componente =
        new ComponenteAccionStockScan();

componente.setTexto("Confirmar artículo");
componente.configurarNotificacion(
        "ART-02",
        "Acción solicitada para ART-02"
);
componente.setEnabled(true);

StockScanListener observador = evento -> {
    System.out.println(
            evento.getCodigo() + " - " + evento.getMensaje()
    );
};

componente.addStockScanListener(observador);

panelContenido.add(componente);
panelContenido.revalidate();
panelContenido.repaint();
```

"panelContenido" representa el contenedor de la aplicación. Este código se ejecutará en el hilo de eventos de Swing.

Al finalizar la suscripción se utilizará:

```java
componente.removeStockScanListener(observador);
```

Asignar un código al componente no lo vincula automáticamente con la selección de una tabla ni confirma una operación de base de datos.

### 1.11. Relación con el trabajo previo

La especificación conserva el componente de acción y el contrato de eventos ya utilizados en las tareas anteriores.

También propone completar la API mediante:

- Propiedades configurables para el código y el mensaje.
- Getters y setters para los colores de interacción.
- Un constructor parametrizado.
- Un método para configurar conjuntamente los datos de la notificación.

Estas ampliaciones deberán contrastarse con el código existente antes de incorporarlas.

Se identifican diferencias entre esta propuesta y la demostración anterior:

| Elemento | Demostración anterior | Propuesta de esta especificación |
|---|---|---|
| Tamaño preferido | 260 × 60 píxeles. | 260 × 54 píxeles. |
| Mensaje inicial | "Artículo confirmado". | "Acción confirmada". |
| Colores | Definidos internamente. | Colores de reposo, hover y pulsado configurables. |
| Código y mensaje | Valores de ejemplo en la acción. | Propiedades configurables. |

Estas diferencias son decisiones de diseño pendientes de unificación con la implementación; no se presentan como cambios ya aplicados.

### 1.12. Criterios de aceptación

| Objetivo | Especificación | Comprobación prevista |
|---|---|---|
| Definir apariencia y comportamiento. | Estados, colores, foco y reglas de interacción. | Revisar reposo, hover, pulsación, deshabilitación y teclado. |
| Establecer propiedades y valores iniciales. | Tabla de propiedades y validaciones. | Instanciar y consultar los valores mediante getters. |
| Especificar constructores y accesores. | Constructor vacío, constructor parametrizado y métodos de acceso. | Comprobar creación y asignaciones válidas e inválidas. |
| Definir métodos públicos y eventos. | Configuración, suscripción, baja y notificación. | Verificar origen, contenido y número de notificaciones. |
| Garantizar compatibilidad JavaBean. | Convenciones de propiedades, construcción y eventos. | Revisar introspección e incorporación al diseñador de NetBeans. |

Las comprobaciones anteriores constituyen el plan de aceptación del contrato. Sus resultados se documentarán al ejecutar las pruebas sobre la versión implementada.

### 1.13. Conclusión

Se ha definido el contrato público del componente de acción de StockScan, separando la presentación visual de la respuesta de la aplicación.

La especificación establece las propiedades, los valores iniciales, las validaciones, los constructores y el mecanismo de notificación. También concreta las convenciones JavaBeans y los criterios que permitirán comprobar su cumplimiento.

Este documento sirve como referencia común para la implementación, la integración y las pruebas posteriores.

---

## 2. Codificación de la clase base y propiedades del componente

### 2.1. Creación de la clase base del componente

Para la clase base del componente, lo que se decidió fue crear "BasePanel", una clase pública y abstracta del paquete "com.stockscan.view.components" que extiende "javax.swing.JPanel" y cuyo único constructor es **protected**, de modo que no puede instanciarse directamente [5], [6].

Para elegir la clase padre, lo que se decidió fue heredar de **JPanel** y no de **JFrame** ni directamente de **JComponent**. **JPanel** es un contenedor ligero y genérico pensado para agrupar componentes mediante un administrador de distribución [7], mientras que **JComponent** es la base de casi todos los componentes Swing y obligaría a implementar desde cero comportamiento que **JPanel** ya ofrece [8].

Para organizar la herencia, lo que se decidió fue la siguiente jerarquía, en la que cada subclase reutiliza el comportamiento de su clase padre [9]:

```text
javax.swing.JPanel
└── BasePanel (abstracta) --> validación de tamaños y copias defensivas
    └── ComponenteStockScan --> registro y notificación de oyentes
        ├── ComponenteAccionStockScan --> botón "Confirmar artículo" con estados visuales
        └── FeedbackStockScan --> feedback visual para botones ya existentes
```

Para delimitar su responsabilidad, lo que se decidió fue que "BasePanel" solo centralice el comportamiento visual compartido (validación y copia de dimensiones) y no asuma acceso a datos ni lógica de negocio, que pertenecen a otras capas. Además, declara **serialVersionUID** con la anotación `@Serial`, ya que **JPanel** implementa **Serializable** [7].

### 2.2. Propiedades y valores por defecto

Para las propiedades que ya proporciona Swing (tamaños, estado habilitado, fondo y borde), lo que se decidió fue no duplicarlas en atributos propios, porque **Component** y **JComponent** ya las almacenan y las exponen mediante métodos públicos [10], [8].

Para el estado propio del componente, lo que se decidió fue declararlo **private**, siguiendo la recomendación de usar el nivel de acceso más restrictivo posible [6]. En "ComponenteAccionStockScan", el botón interno es **private final JButton** y el estado visual se guarda en un **enum** privado "EstadoVisual" con los valores "REPOSO", "HOVER", "PULSADO" y "DESHABILITADO".

Para los valores por defecto, lo que se decidió fue fijarlos en la declaración de los atributos y en el constructor, de manera que el componente presenta un estado válido nada más crearse, como se espera de un componente JavaBeans creado con su constructor sin argumentos [11]:

| Propiedad | Valor por defecto |
|---|---|
| Texto del botón | "Confirmar artículo" |
| Tamaño preferido del botón | 260 × 60 píxeles |
| Estado inicial | Habilitado y en reposo |
| Fondo en reposo / hover / pulsado | RGB (30, 64, 175) / (37, 99, 235) / (23, 37, 84) |
| Fondo deshabilitado | RGB (226, 232, 240), con texto gris oscuro |
| Color del texto | Blanco |
| Borde de foco | Ámbar, RGB (245, 158, 11), 3 px |
| Distribución | **BorderLayout**, con el botón en "CENTER" |
| Descripción accesible | "Confirma el artículo y notifica la acción." |
| Código y mensaje notificados | **ART-01** · "Artículo confirmado" |

Los colores se asignan de forma explícita en el código porque el aspecto visual (*look and feel*) de Swing puede modificar las propiedades iniciales de un componente [8].

Para hacer configurables los colores y el código de acción, lo que haremos será extraer esos valores a constantes **public static final** ("TEXTO_POR_DEFECTO", "FONDO_POR_DEFECTO", "CODIGO_POR_DEFECTO", etc.) y a atributos privados ("colorFondo", "colorTexto", "colorBordeFoco" y "codigoAccion") [6]. Actualmente el código **ART-01** y los colores están escritos dentro del constructor y del método **actualizarEstadoVisual()**.

### 2.3. Constructores

Para el constructor del componente, lo que se decidió fue ofrecer en "ComponenteAccionStockScan" un constructor público sin argumentos, que es un requisito de las convenciones de JavaBeans [11]. Este constructor configura **BorderLayout**, prepara el botón (tamaño, *rollover*, foco, opacidad y descripción accesible), registra los oyentes de cambio, foco y acción, y aplica la apariencia inicial con **actualizarEstadoVisual()**:

```java
ComponenteAccionStockScan componente = new ComponenteAccionStockScan();
```

Para evitar errores durante la construcción, lo que se decidió fue proteger el método sobrescrito **setEnabled(boolean)** con la comprobación **boton != null**, porque, si un constructor llama a un método que una subclase puede redefinir, ese método puede ejecutarse antes de tiempo con resultados no deseados [12]. En este caso, antes de que el botón interno esté inicializado.

Para las clases superiores, lo que se decidió fue un constructor sin argumentos que solo delega en **super()**: en "BasePanel" es **protected**, porque la clase es abstracta, y en "ComponenteStockScan" es **public** [5], [6].

Para reutilizar el componente en otras acciones del almacén, lo que haremos será añadir un constructor **ComponenteAccionStockScan(String texto, String codigoAccion)** que delegue en el constructor sin argumentos mediante **this()** y aplique los valores a través de los **setters**, de modo que no se duplique la configuración ni se omita la validación [13].

### 2.4. Métodos de acceso y modificación

Para las dimensiones, lo que se decidió fue que "BasePanel" sobrescriba **setMinimumSize**, **setPreferredSize** y **setMaximumSize** para rechazar anchos o altos negativos con **IllegalArgumentException**, y sus **getters** para devolver copias de "Dimension". Se admite **null** porque Swing lo utiliza para volver al tamaño calculado automáticamente [10].

Para el texto, lo que se decidió fue exponer **getTexto()** y **setTexto(String)**, que siguen el patrón **get**/**set** de las propiedades JavaBeans [1]. El setter rechaza **null** antes de modificar el botón y después invoca **revalidate()** y **repaint()**, porque un texto distinto puede cambiar el espacio necesario [14], [15].

Para el estado habilitado, lo que se decidió fue sobrescribir **setEnabled(boolean)** para propagar el valor al botón interno y recalcular la apariencia, mientras que la consulta se hace con el método heredado **isEnabled()** [10].

Para proteger el estado interno, lo que se decidió fue no ofrecer ningún **getter** que devuelva el **JButton**, de forma que ninguna clase externa pueda modificarlo sin pasar por la API pública [6].

Para completar la API, lo que se sugiere hacer es lo siguiente:

- Añadir **getColorFondo**/**setColorFondo**, **getColorTexto**/**setColorTexto**, **getColorBordeFoco**/**setColorBordeFoco** y **getCodigoAccion**/**setCodigoAccion** [1].
- Validar los nulos con **Objects.requireNonNull**, que lanza **NullPointerException** [16], y rechazar con **IllegalArgumentException** los textos en blanco y los fondos no opacos.
- Convertirlas en propiedades enlazadas mediante **firePropertyChange**, que **JComponent** ofrece para notificar un **PropertyChangeEvent** a los oyentes registrados [8], [1].
- Añadir en "BasePanel" un método privado que llame a **revalidate()** y **repaint()** tras cada cambio de tamaño válido [14].

### 2.5. Configuración desde código y desde editores visuales

Para la configuración desde código, lo que se decidió fue utilizar únicamente la API pública del componente. En "StockPanel", el método **configurarAccionStockScan()**, invocado después de **initComponents()**, aplica el texto, el tamaño preferido y el estado habilitado, y luego solicita **revalidate()** y **repaint()** sobre el contenedor [14]:

```java
componenteAccionStockScan.setTexto("Confirmar artículo");
componenteAccionStockScan.setPreferredSize(new java.awt.Dimension(260, 60));
componenteAccionStockScan.setEnabled(true);
```

Para la configuración desde el editor visual, lo que se decidió fue respetar las convenciones JavaBeans (constructor sin argumentos y pares **get**/**set**), que son las que permiten a las herramientas de desarrollo reconocer las propiedades de un componente [17], [1]. Gracias a ello, el componente forma parte del formulario "StockPanel.form" del constructor de interfaces de NetBeans [18], y las propiedades **texto** y **preferredSize** se editan desde la ventana de propiedades, NetBeans las convierte en código dentro de **initComponents()**:

```xml
<Component class="com.stockscan.view.components.ComponenteAccionStockScan"
           name="componenteAccionStockScan">
  <Properties>
    <Property name="texto" type="java.lang.String" value="Confirmar artículo"/>
    <Property name="preferredSize" type="java.awt.Dimension"> ... [260, 60] ... </Property>
  </Properties>
</Component>
```

### 2.6. Documentación y verificación

Para la documentación, lo que se decidió fue comentar con Javadoc las clases, los constructores y los métodos públicos, con `@param`, `@return` y `@throws` cuando corresponde [19].

Para comprobar la clase base, lo que se decidió fue mantener la prueba "PruebaBasePanel", que verifica para los tres tamaños que se aceptan dimensiones válidas, que se rechazan anchos y altos negativos conservando el valor anterior, que los getters devuelven copias independientes y que **null** restaura el cálculo automático, sus 20 comprobaciones terminan en "PASS". Además, la suite JUnit 5 "StockScanTest" incluye el caso "unTamanoInvalidoConservaElValorAnterior", basado en **assertThrows** [20].

---

## 3. Implementación del sistema de eventos y listeners

### 3.1. Detección de las interacciones del usuario

Para detectar las interacciones, lo que se decidió fue apoyarse en el modelo del botón (**ButtonModel**) en lugar de interpretar a mano cada evento de ratón. Sus métodos **isEnabled()**, **isRollover()**, **isPressed()** e **isArmed()** indican si el botón está habilitado, bajo el puntero, pulsado y preparado para completar la acción al soltarse [4].

Para traducir esos estados en respuestas, lo que se decidió fue registrar tres oyentes en cada botón [4], [21], [22]:

| Oyente | Qué detecta | Respuesta |
|---|---|---|
| **ChangeListener** sobre el **ButtonModel** | Entrada y salida del puntero, pulsación y cambio de habilitado | Recalcula el estado (reposo, hover, pulsado o deshabilitado) y los colores |
| **FocusListener** (mediante **FocusAdapter**) | Ganancia y pérdida del foco | Muestra u oculta el borde ámbar de foco |
| **ActionListener** | Activación completa del botón | Emite la notificación "StockScanEvent" |

Para resolver los conflictos entre estados, lo que se decidió fue que deshabilitado tenga prioridad sobre pulsado, pulsado sobre hover y hover sobre reposo, ya que un botón deshabilitado no responde a la interacción aunque el puntero esté encima [4].

Para el teclado, lo que se decidió fue mantener los botones enfocables y conservar las asociaciones de teclas que Swing gestiona con **InputMap** y **ActionMap**, de modo que la tecla Espacio activa el botón enfocado igual que un clic [23].

Para decidir cuándo se notifica, lo que se decidió fue emitir el evento únicamente desde el **ActionListener**, que se ejecuta cuando la activación se completa [22]. Así, entrar o salir con el ratón o mantener pulsado no notifica, y pulsar dentro y soltar fuera cancela la activación porque el modelo deja de estar armado [4].

Para los botones que ya existían en las pantallas, lo que se decidió fue no reescribirlos, sino instalar sobre ellos el comportamiento con **FeedbackStockScan.instalar(boton, codigo, seleccionado)** desde un método privado **configurarEfectosVisuales()**, invocado después de **initComponents()**, que mantiene el registro de oyentes separado del código que genera NetBeans [24]. Se aplica en "AgendaPanel", "AlertasPanel", "ChatPanel", "DashboardPanel", "EquipoPanel", "EtiquetasPanel", "Login", "MapaAlmacenPanel", "StockPanel" y "TrazabilidadPanel", y sustituye la gestión anterior de efectos visuales para que dos mecanismos no cambien los colores a la vez.

### 3.2. Eventos y listeners propios

Para elegir el contrato de notificación, lo que se decidió fue crear un evento y una interfaz de escucha propios en lugar de reutilizar "ActionEvent", porque el receptor necesita recibir datos concretos de la acción (un código y un mensaje) sin consultar otros métodos [25]. El diseño sigue el patrón *Observer*, en el que un sujeto mantiene una lista de observadores y les avisa de sus cambios [26]:

| Pieza | Paquete | Responsabilidad |
|---|---|---|
| "StockScanEvent" | "com.stockscan.view.events" | Hereda de **EventObject**, guarda el origen (**getSource()**), "codigo" y "mensaje" como atributos **private final** |
| "StockScanListener" | "com.stockscan.view.events" | Extiende **EventListener**, define el único método **alNotificarAccion(StockScanEvent)** |
| "ComponenteStockScan" | "com.stockscan.view.components" | Fuente de eventos: registra, retira y notifica a los oyentes |

"EventObject" es la clase raíz de la que derivan todos los objetos de evento y "EventListener" es la interfaz de marca que deben extender todas las interfaces de escucha [27], [28].

Como "EventObject" no admite un origen nulo, el constructor de "StockScanEvent" lanza **IllegalArgumentException** si recibe **source == null** [27]. Al tener un único método abstracto, "StockScanListener" puede implementarse de la siguiente manera:

```java
public interface StockScanListener extends EventListener {
    void alNotificarAccion(StockScanEvent evento);
}
```

### 3.3. Registro y eliminación de listeners

Para registrar y eliminar oyentes, lo que se decidió fue seguir el patrón de nombres de JavaBeans para eventos, **add\<Evento\>Listener** y **remove\<Evento\>Listener** [29], [2]. Los oyentes se guardan en una lista **private final List\<StockScanListener\>** que no se expone hacia fuera [6]:

```java
public void addStockScanListener(StockScanListener listener) {
    if (listener != null && !observadores.contains(listener)) {
        observadores.add(listener);
    }
}

public void removeStockScanListener(StockScanListener listener) {
    observadores.remove(listener);
}
```

Para el comportamiento del registro, lo que se decidió fue ignorar los oyentes nulos y los duplicados, usando **contains**, que compara mediante **equals** [30]. Retirar un oyente no registrado no produce cambios [30].

Para la entrega, lo que se decidió fue que **notificarObservadores(codigo, mensaje)** no cree el evento si no hay oyentes y, si los hay, entregue un único "StockScanEvent" a todos en orden de registro y en el mismo hilo de la llamada, del mismo modo que una fuente Swing puede tener varios oyentes para un mismo evento [25]. Si un oyente lanza una excepción, esta se propaga y se interrumpe la entrega a los siguientes.

Para cada pantalla, lo que se decidió fue registrar el receptor una sola vez, al construir la vista, y crear un único "FeedbackStockScan" por pantalla para no duplicar notificaciones, ya que cada oyente registrado recibe su propia notificación de cada evento [25]:

```java
FeedbackStockScan feedback = new FeedbackStockScan();
feedback.addStockScanListener(new FeedbackController());
feedback.instalar(btnFiltroTodos, "StockPanel.btnFiltroTodos",
        () -> btnFiltroTodos == filtroActivo);
```

Para reforzar la encapsulación y la robustez, se han realizado las siguientes propuestas:

- Sustituir **ArrayList** por **CopyOnWriteArrayList** con **addIfAbsent**, que permite recorrer la lista mientras otro oyente se da de baja sin errores de modificación concurrente [31].
- Cambiar **notificarObservadores** a **protected**, para que una clase externa no pueda disparar eventos falsos, adaptando antes las pruebas que lo invocan directamente [6].
- En "FeedbackStockScan", guardar la rutina de actualización de cada botón en un **IdentityHashMap\<JButton, Runnable\>** privado en lugar de en **putClientProperty**, porque las propiedades de cliente son accesibles desde cualquier clase a través de los métodos públicos de **JComponent** [8], [32].

### 3.4. Desacoplamiento de la lógica de negocio

Para separar la interfaz de la lógica de negocio, lo que se decidió fue que los componentes solo notifiquen: no consultan datos, no validan stock y no acceden al DAO. La revisión de importaciones confirma que ningún archivo de "view/components" ni de "view/events" importa "controller", "model" ni "java.sql", y que ninguna clase de "model" importa Swing. Esto respeta la arquitectura MVC, en la que el modelo no conoce la vista [33], y el criterio de que los objetos de dominio no dependan de la presentación [34].

Para recibir los eventos fuera del componente, lo que se decidió fue que una clase del paquete "controller" implemente "StockScanListener", de forma que la interpretación del evento quede en el controlador y no en la vista [33], [28]. **FeedbackController** cuenta las notificaciones y escribe el código y el mensaje en la salida de NetBeans:

```text
StockScan #1 | StockPanel.btnFiltroTodos | Activación: Todos
```

Ese mensaje solo confirma la recepción del evento, la operación de negocio corresponde al controlador y al modelo [33]. Los vínculos actuales son los siguientes:

| Fuente | Código | Oyente | Operación de negocio |
|---|---|---|---|
| "ComponenteAccionStockScan" en "StockPanel" | **ART-01** | "FeedbackController" | Ninguna, solo escribe en la consola |
| Botones con "FeedbackStockScan" | "NombrePanel.btnX" | "FeedbackController" | Ninguna, solo escribe en la consola |

Como propuesta para conectar el evento con la lógica de negocio, lo que haremos será que "StockController", que hoy es una clase reservada sin operaciones, implemente "StockScanListener" y actúe como intermediario entre la vista y el modelo [33], [35]:

- Se registrará con **conectar(componente)** y se dará de baja con **desconectar()** al cerrar la vista, para no notificar a objetos obsoletos [25].
- Solo atenderá los eventos cuyo origen sea su componente y cuyo código sea **ART-01**, comprobando el origen con **getSource()** [27].
- Ejecutará el servicio con **SwingWorker**, porque los oyentes se ejecutan en el hilo de eventos y deben terminar rápido [24], [36]. **doInBackground()** se ejecuta en un hilo de trabajo y **done()** en el hilo de eventos, por lo que solo **done()** tocará la interfaz [37].
- Devolverá el resultado a la vista mediante un **Consumer\<String\>**, de modo que el controlador no dependa de ninguna etiqueta concreta y pueda probarse sin la interfaz, como propone *Passive View* [35].
- Para el sentido modelo --> vista se usarán propiedades enlazadas con **PropertyChangeSupport** [38], [33].

```java
@Override
public void alNotificarAccion(StockScanEvent evento) {
    if (evento.getSource() == componente
            && "ART-01".equals(evento.getCodigo())) {
        confirmarArticulo(componente); // SwingWorker -> ServicioStock
    }
}
```

### 3.5. Comprobación de las notificaciones

Para comprobar que los eventos se notifican correctamente, lo que se decidió fue combinar pruebas manuales con método "main" y una suite JUnit 5 [20]:

| Prueba | Qué comprueba | Resultado |
|---|---|---|
| "PruebaNotificacion" | Sin oyentes no falla, el registro duplicado entrega un solo aviso y tras la baja no llega nada | Una única línea: "Código: ART-02 \| Mensaje: Stock actualizado" |
| "PruebaFeedbackIntegrado" | Reposo, hover y pulsación sin aviso anticipado, una notificación al completar, cancelación, botón deshabilitado, baja del receptor y asociaciones de Espacio | 11 comprobaciones en "PASS" |
| "StockScanTest" (JUnit 5) | Origen, código y mensaje, duplicados, baja que conserva al resto, aviso solo al completar la activación y botón deshabilitado sin aviso | 6 pruebas superadas, 0 fallidas |

En "StockScanTest", cada caso crea y manipula los componentes dentro del hilo de eventos con **SwingUtilities.invokeAndWait**, como exige Swing [39], y la activación se simula con **doClick**, que realiza un clic por programa [40]. La suite se lanza con el objetivo **ant test**, que ejecuta el **Console Launcher** de JUnit Platform 1.10.3 en modo **headless**, es decir, sin abrir ventanas [20], [41], [42].

> Para completar la verificación, lo que haremos será ejecutar en la aplicación en marcha el plan manual TC-01 a TC-11 de la memoria del Sprint 03 (navegación con Tab, activación con Espacio y ausencia de notificaciones duplicadas en todas las pantallas), que sigue pendiente, y migrar a JUnit 5 las pruebas que todavía son clases con "main" [20].

---

## 4. Configuración de adaptadores y enlace con la capa de persistencia

### 4.1. Objetivo

Esta tarea conecta el componente reutilizable desarrollado en Desarrollo de Interfaces con la capa de persistencia del proyecto, de modo que ambos módulos se integren sin depender directamente el uno del otro. El objetivo es que las acciones del componente lleguen a la lógica de negocio y que los datos persistidos puedan reflejarse en él, sin bloquear la aplicación.

### 4.2. Estado de partida

El repositorio contiene la estructura MVC + DAO ("controller", "model", "model.dao", "view") y las clases "DatabaseConnection" y "ProductoDAO", reservadas y sin lógica implementada. Del lado del componente existen "ComponenteStockScan", "StockScanEvent" y "StockScanListener". La pila tecnológica es Java 21 y SQLite, accedida mediante **sqlite-jdbc** [43].

### 4.3. Adaptadores

Se definen tres adaptadores [26]: uno de eventos, que traduce un "StockScanEvent" en una operación del controlador, uno de entidades, que convierte filas y objetos de dominio en el DAO (patrón **Data Mapper**) [44], y uno de conexión, que centraliza la apertura de conexiones en "DatabaseConnection". La regla de dependencias es "view" --> "controller" --> "model" --> "model.dao": la vista no importa "java.sql" y el DAO no importa "javax.swing".

### 4.4. Enlace de datos

El enlace es bidireccional y se mantiene desacoplado. En sentido componente --> dominio se usa el patrón **listener** ya implementado. En sentido dominio --> componente se utilizan propiedades enlazadas de JavaBeans (**PropertyChangeSupport**) [38]. El controlador es el único punto que conoce ambos lados, y los cambios que afectan a componentes Swing se aplican siempre en el EDT [45].

### 4.5. Conexión con los modelos de dominio

El evento transporta solo un código y un mensaje, el controlador resuelve el código contra los modelos de dominio ("Producto", "Movimiento", "Alerta", "Estanteria", "Operario", "MensajeChat"). De este modo el componente no depende de ninguna entidad y las entidades no contienen SQL ni lógica de presentación. Los atributos concretos de cada entidad dependen del esquema relacional y están pendientes de confirmar.

### 4.6. Lectura y escritura

El acceso a SQLite se realiza mediante JDBC con URL **jdbc:sqlite:\<ruta\>** [46]. Las consultas usan **PreparedStatement** con parámetros enlazados [47]. Las operaciones que modifican varios registros se ejecutan en una única transacción, con confirmación al final y reversión ante error [48]. Las claves foráneas se activan en cada conexión, ya que SQLite las desactiva por defecto [49]. Como SQLite admite un único escritor simultáneo, y el modo WAL permite lecturas durante una escritura [50], la configuración concreta se fijará tras las pruebas de concurrencia.

### 4.7. Ejecución asíncrona

Para que la interfaz no se bloquee [45], las operaciones de persistencia se ejecutan fuera del EDT mediante un **ExecutorService** [51]. Las escrituras se serializan en un ejecutor de un solo hilo, coherente con el único escritor de SQLite, y los resultados vuelven al EDT antes de actualizar el componente. Los errores se capturan y se notifican al controlador, y el ejecutor se detiene de forma ordenada al cerrar la aplicación.

---

## 5. Diseño y ejecución de pruebas unitarias sobre eventos y estados

El trabajo partió de la revisión `463673a` [52]. La tarea T-3.5 pide comprobar automáticamente los eventos, los oyentes, las propiedades y los estados del componente, e incorporar las pruebas a la integración continua [53]. Se añadieron seis pruebas con JUnit 5. Las interacciones de Swing se ejecutan en el hilo de eventos mediante **SwingUtilities.invokeAndWait**. Las pruebas funcionan sin abrir ventanas y JUnit es una dependencia exclusiva de pruebas [54]–[56].

La tabla recoge las comprobaciones de la suite publicada y los resultados de su ejecución local [56].

| Comprobación | Resultado observado |
|---|---|
| Contenido del evento | El oyente recibe un aviso cuyo origen es el componente, con el código **ART-02** y el mensaje "Stock actualizado". |
| Registro duplicado | Registrar dos veces el mismo oyente produce una sola entrega por aviso. |
| Retirada de un oyente | Al retirar uno de dos oyentes, solo el que sigue registrado recibe el segundo aviso. |
| Activación de un botón | El modelo pasa por reposo, paso del puntero y pulsación. La notificación se emite al completar la activación. |
| Deshabilitación | Un botón deshabilitado no notifica. Al habilitarlo de nuevo, su activación emite un aviso. |
| Validación del tamaño preferido | Un ancho negativo provoca una excepción y se conserva la dimensión válida anterior. |

### 5.1. Repetir la prueba en NetBeans

1. Abrir "StockScanE". En **Test Packages --> com.stockscan.view.events**, abrir "StockScanTest.java" para ver las seis pruebas [56], [57].
2. En la pestaña "Files", pulsar con el botón derecho sobre **build.xml --> Run Target --> test**. El proyecto define este objetivo en su configuración de Ant [56].
3. En "Output", comprobar el total de pruebas ejecutadas, aprobadas y fallidas. La ejecución local registró "6 ejecutadas, 6 aprobadas, 0 fallidas y 0 omitidas". Una segunda ejecución local desde una carpeta de compilación vacía obtuvo el mismo resultado.
4. Para adjuntar la evidencia, abrir "StockScanE/build/test/results/TEST-junit-jupiter.xml" o capturar el resumen de **Output** [54], [56].

### 5.2. Para qué sirve el archivo de GitHub Actions

GitHub busca las definiciones de los flujos de trabajo en ".github/workflows/" [58]. El archivo "pruebas-stockscan.yml" configura la ejecución de las pruebas al subir cambios o abrir, reabrir o actualizar los commits de una **pull request**. GitHub Actions descarga el código, prepara Java 21 y ejecuta **ant -f StockScanE/build.xml test**, el mismo objetivo de Ant que se utiliza en NetBeans [58], [59].

En la pestaña **Actions** del repositorio se puede abrir la ejecución, consultar su salida y descargar el informe XML de JUnit en **Artifacts --> resultados-junit**. El flujo intenta guardar el informe incluso cuando falla una prueba [59], [60].

La primera ejecución del commit `d1509f4` terminó correctamente y guardó el informe [61].

---

## 6. Integración del componente en la aplicación principal

### 6.1. Objetivo

Esta tarea incorpora el componente reutilizable "ComponenteStockScan", desarrollado y probado de forma aislada, a la aplicación principal de StockScan SGA. Se trata de comprobar su compatibilidad con las vistas existentes y su comunicación con el resto de capas de la arquitectura.

### 6.2. Incorporación del componente

El componente se distribuye como biblioteca ("stockscan-componente-1.0.0.jar") y se añade al classpath de la aplicación principal [62]. Al ser un **JPanel**, cada vista de "com.stockscan.view.pages" lo instancia con su constructor y lo añade a su contenedor como cualquier otro componente Swing [63]. Cada vista crea su propia instancia, la creación se realiza en el hilo de despacho de eventos [45] y el componente no depende de ninguna clase de la aplicación.

### 6.3. Conexión de propiedades y eventos

La comunicación del componente hacia la aplicación se basa en el patrón **Observer** [26]. El controlador implementa "StockScanListener" y se registra con "addStockScanListener". Cuando el componente llama a **notificarObservadores(codigo, mensaje)**, genera un único "StockScanEvent" que se entrega a cada oyente en orden de registro mediante "alNotificarAccion". El registro ignora los valores nulos y los duplicados, y "removeStockScanListener" permite anular el registro al cerrar o sustituir una vista. Si un oyente lanza una excepción, esta se propaga y detiene la entrega a los siguientes, por lo que cada controlador gestiona sus propios errores. En sentido inverso, el controlador configura el componente mediante sus métodos públicos, siempre en el EDT [45].

### 6.4. Verificación en el entorno real

La verificación se realiza ejecutando la aplicación principal con el JAR del componente en el classpath [62]. Se comprueba que las vistas que lo contienen se muestran sin errores, que la acción del componente llega al controlador, que el ciclo de registrar, usar y anular el oyente no deja notificaciones residuales y que la aplicación se cierra sin excepciones. Las pruebas unitarias del componente con JUnit 5 [20] deben seguir superándose tras la integración.

### 6.5. Comunicación entre capas

La integración respeta la arquitectura MVC + DAO [64]: la vista se comunica únicamente con el controlador, este con el modelo y el modelo con el DAO, que accede a SQLite mediante JDBC. La vista no accede a la base de datos, y el modelo y el DAO no dependen de Swing. La comprobación es una prueba de integración [65] que recorre cada tramo de la cadena (componente --> controlador, controlador --> modelo --> DAO) y después el recorrido completo.

### 6.6. Problemas de integración y su corrección

Los problemas previsibles son: componente que no se muestra (instanciación fuera del EDT o contenedor inadecuado), controlador que no recibe eventos (registro ausente o anulado antes de tiempo), eventos duplicados (varias instancias del mismo controlador registradas), entrega interrumpida por una excepción en un oyente, bloqueo de la interfaz por operaciones de datos en el EDT [45] y error de clase no encontrada por un JAR ausente o de versión distinta [62]. Cada fallo se reproduce, se localiza en la capa responsable y se corrige en ella, sin modificar el componente para adaptarlo a un caso concreto de la aplicación, y se repiten después las pruebas del componente y de integración.

---

## 7. Empaquetado modular (JAR/AAR) y documentación técnica

El trabajo partió de la revisión `463673a` [52]. El objetivo del trabajo fue empaquetar el componente para reutilizarlo y documentar su API pública. Se reutilizaron los objetivos de Ant del proyecto para regenerar la biblioteca y producir la documentación HTML a partir de los comentarios JavaDoc [66], [67].

### 7.1. Repetir el empaquetado en NetBeans

1. Desde "Files", abrir el menú contextual de "build.xml" y ejecutar **Run Target --> jar-componente**. Ant compila las clases del componente y guarda "stockscan-componente-1.0.0.jar" en "dist" [66], [68].
2. En el mismo menú ejecutar **Run Target --> javadoc-zip**. Ant genera el sitio de JavaDoc y lo guarda en "dist/stockscan-javadoc.zip" [66], [69], [70]. La ejecución local de ambos objetivos terminó con "BUILD SUCCESSFUL". Los paquetes se publicaron en el commit de la tarea [71].
3. Descomprimir el ZIP completo y abrir "index.html". Para enseñar una propiedad, consultar "BasePanel.setPreferredSize". Para enseñar el método de aviso, consultar "ComponenteStockScan.notificarObservadores". El contenido y la recepción del evento se documentan en "StockScanEvent" y "StockScanListener" [71].
4. Para reproducir la prueba de reutilización en el IDE, crear un proyecto Java de prueba y añadir solo el JAR del componente mediante **Libraries --> Add JAR/Folder** [57], [71]. Registrar un oyente, emitir un aviso con **ART-02** y "Stock actualizado" y comprobar que recibe un evento con esos datos y el componente como origen [56].

### 7.2. Evidencias obtenidas

- **Contenido del JAR.** Con **jar tf** se verificó que el archivo publicado contiene "BasePanel", "ComponenteStockScan", "StockScanEvent" y "StockScanListener" [71], [72].
- **Consumo independiente.** Se repitió en PI una comprobación de reutilización como la descrita en DII [73]. En la nueva ejecución local se compiló y ejecutó un programa Java 21 en una carpeta temporal, usando el JAR publicado como única dependencia de StockScan [71]. El programa verificó el número de avisos, su origen y sus datos. La salida local fue "1 evento \| ART-02 \| Stock actualizado".
- **Guía HTML.** Dentro del ZIP publicado se verificaron el índice y las páginas de los cuatro elementos de la API, incluidos los métodos de tamaño, emisión y recepción del evento [71].

### 7.3. Comandos equivalentes desde la raíz del repositorio

Los dos primeros comandos ejecutan objetivos de Ant del proyecto. El último enumera el contenido del archivo JAR [56], [66], [72], [74].

```powershell
ant -f StockScanE/build.xml test
ant -f StockScanE/build.xml jar-componente javadoc-zip
jar tf StockScanE/dist/stockscan-componente-1.0.0.jar
```

---

## 8. Referencias

[1] Oracle Corporation, “Properties,” *The Java Tutorials — Writing JavaBeans Components*. [En línea]. Disponible en: https://docs.oracle.com/javase/tutorial/javabeans/writing/properties.html. [Consulta: 29 de noviembre de 2026].

[2] Oracle Corporation, “Events,” *The Java Tutorials — Writing JavaBeans Components*. [En línea]. Disponible en: https://docs.oracle.com/javase/tutorial/javabeans/writing/events.html. [Consulta: 29 de noviembre de 2026].

[3] Oracle Corporation, “Introspector,” *Java SE 21 API Specification*. [En línea]. Disponible en: https://docs.oracle.com/en/java/javase/21/docs/api/java.desktop/java/beans/Introspector.html. [Consulta: 29 de noviembre de 2026].

[4] Oracle Corporation, “ButtonModel,” *Java SE 21 API Specification*. [En línea]. Disponible en: https://docs.oracle.com/en/java/javase/21/docs/api/java.desktop/javax/swing/ButtonModel.html. [Consulta: 29 de noviembre de 2026].

[5] Oracle, «Abstract Methods and Classes», *The Java Tutorials: Learning the Java Language*. [En línea]. Disponible en: https://docs.oracle.com/javase/tutorial/java/IandI/abstract.html.

[6] Oracle, «Controlling Access to Members of a Class», *The Java Tutorials: Learning the Java Language*. [En línea]. Disponible en: https://docs.oracle.com/javase/tutorial/java/javaOO/accesscontrol.html.

[7] Oracle, «JPanel», *Java SE 21 & JDK 21 API Specification*. [En línea]. Disponible en: https://docs.oracle.com/en/java/javase/21/docs/api/java.desktop/javax/swing/JPanel.html.

[8] Oracle, «JComponent», *Java SE 21 & JDK 21 API Specification*. [En línea]. Disponible en: https://docs.oracle.com/en/java/javase/21/docs/api/java.desktop/javax/swing/JComponent.html.

[9] Oracle, «Inheritance», *The Java Tutorials: Learning the Java Language*. [En línea]. Disponible en: https://docs.oracle.com/javase/tutorial/java/IandI/subclasses.html.

[10] Oracle, «Component», *Java SE 21 & JDK 21 API Specification*. [En línea]. Disponible en: https://docs.oracle.com/en/java/javase/21/docs/api/java.desktop/java/awt/Component.html.

[11] Oracle, «JavaBeans Component Design Conventions», *The Java EE 5 Tutorial*. [En línea]. Disponible en: https://docs.oracle.com/cd/E19316-01/819-3669/bnais/index.html.

[12] Oracle, «Writing Final Classes and Methods», *The Java Tutorials: Learning the Java Language*. [En línea]. Disponible en: https://docs.oracle.com/javase/tutorial/java/IandI/final.html.

[13] Oracle, «Using the this Keyword», *The Java Tutorials: Learning the Java Language*. [En línea]. Disponible en: https://docs.oracle.com/javase/tutorial/java/javaOO/thiskey.html.

[14] Oracle, «Solving Common Layout Problems», *The Java Tutorials: Laying Out Components Within a Container*. [En línea]. Disponible en: https://docs.oracle.com/javase/tutorial/uiswing/layout/problems.html.

[15] A. Fowler, «Painting in AWT and Swing», *Oracle Technical Resources*. [En línea]. Disponible en: https://www.oracle.com/java/technologies/painting.html.

[16] Oracle, «Objects», *Java SE 21 & JDK 21 API Specification*. [En línea]. Disponible en: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/Objects.html.

[17] Oracle, «Writing JavaBeans Components», *The Java Tutorials*. [En línea]. Disponible en: https://docs.oracle.com/javase/tutorial/javabeans/writing/index.html.

[18] Apache NetBeans, «Designing a Swing GUI in NetBeans IDE», *Apache NetBeans Tutorials*. [En línea]. Disponible en: https://netbeans.apache.org/tutorial/main/kb/docs/java/quickstart-gui/.

[19] Oracle, «How to Write Doc Comments for the Javadoc Tool», *Oracle Technical Resources*. [En línea]. Disponible en: https://www.oracle.com/technical-resources/articles/java/javadoc-tool.html.

[20] JUnit Team, «JUnit 5 User Guide». [En línea]. Disponible en: https://junit.org/junit5/docs/current/user-guide/.

[21] Oracle, «FocusAdapter», *Java SE 21 & JDK 21 API Specification*. [En línea]. Disponible en: https://docs.oracle.com/en/java/javase/21/docs/api/java.desktop/java/awt/event/FocusAdapter.html [Accedido: 30-nov-2026].

[22] Oracle, «How to Write an Action Listener», *The Java Tutorials: Creating a GUI With Swing*. [En línea]. Disponible en: https://docs.oracle.com/javase/tutorial/uiswing/events/actionlistener.html [Accedido: 30-nov-2026].

[23] Oracle, «How to Use Key Bindings», *The Java Tutorials: Creating a GUI With Swing*. [En línea]. Disponible en: https://docs.oracle.com/javase/tutorial/uiswing/misc/keybinding.html [Accedido: 30-nov-2026].

[24] Oracle, «General Information about Writing Event Listeners», *The Java Tutorials: Creating a GUI With Swing*. [En línea]. Disponible en: https://docs.oracle.com/javase/tutorial/uiswing/events/generalrules.html [Accedido: 30-nov-2026].

[25] Oracle, «Introduction to Event Listeners», *The Java Tutorials: Creating a GUI With Swing*. [En línea]. Disponible en: https://docs.oracle.com/javase/tutorial/uiswing/events/intro.html [Accedido: 30-nov-2026].

[26] E. Gamma, R. Helm, R. Johnson y J. Vlissides, *Design Patterns: Elements of Reusable Object-Oriented Software*. Reading, MA, EE. UU.: Addison-Wesley, 1994.

[27] Oracle, «EventObject», *Java SE 21 & JDK 21 API Specification*. [En línea]. Disponible en: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/EventObject.html [Accedido: 30-nov-2026].

[28] Oracle, «EventListener», *Java SE 21 & JDK 21 API Specification*. [En línea]. Disponible en: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/EventListener.html [Accedido: 30-nov-2026].

[29] Sun Microsystems, *JavaBeans™ API Specification*, versión 1.01-A, cap. 6 «Events», pp. 26–38, 1997. [En línea]. Disponible en: https://download.oracle.com/otndocs/jcp/7224-javabeans-1.01-fr-spec-oth-JSpec/ [Accedido: 30-nov-2026].

[30] Oracle, «ArrayList», *Java SE 21 & JDK 21 API Specification*. [En línea]. Disponible en: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/ArrayList.html [Accedido: 30-nov-2026].

[31] Oracle, «CopyOnWriteArrayList», *Java SE 21 & JDK 21 API Specification*. [En línea]. Disponible en: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/concurrent/CopyOnWriteArrayList.html [Accedido: 30-nov-2026].

[32] Oracle, «IdentityHashMap», *Java SE 21 & JDK 21 API Specification*. [En línea]. Disponible en: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/IdentityHashMap.html [Accedido: 30-nov-2026].

[33] Oracle, «Java SE Application Design With MVC», *Oracle Technical Resources*. [En línea]. Disponible en: https://www.oracle.com/technical-resources/articles/javase/application-design-with-mvc.html [Accedido: 30-nov-2026].

[34] M. Fowler, «GUI Architectures», *martinfowler.com*, 18-jul-2006. [En línea]. Disponible en: https://www.martinfowler.com/eaaDev/uiArchs.html [Accedido: 30-nov-2026].

[35] M. Fowler, «Passive View», *martinfowler.com*. [En línea]. Disponible en: https://www.martinfowler.com/eaaDev/PassiveScreen.html [Accedido: 30-nov-2026].

[36] Oracle, «Worker Threads and SwingWorker», *The Java Tutorials: Concurrency in Swing*. [En línea]. Disponible en: https://docs.oracle.com/javase/tutorial/uiswing/concurrency/worker.html [Accedido: 30-nov-2026].

[37] Oracle, «SwingWorker», *Java SE 21 & JDK 21 API Specification*. [En línea]. Disponible en: https://docs.oracle.com/en/java/javase/21/docs/api/java.desktop/javax/swing/SwingWorker.html [Accedido: 30-nov-2026].

[38] Oracle, «PropertyChangeSupport», *Java SE 21 & JDK 21 API Specification*. [En línea]. Disponible en: https://docs.oracle.com/en/java/javase/21/docs/api/java.desktop/java/beans/PropertyChangeSupport.html [Accedido: 30-nov-2026].

[39] Oracle, «Initial Threads», *The Java Tutorials: Concurrency in Swing*. [En línea]. Disponible en: https://docs.oracle.com/javase/tutorial/uiswing/concurrency/initial.html [Accedido: 30-nov-2026].

[40] Oracle, «AbstractButton», *Java SE 21 & JDK 21 API Specification*. [En línea]. Disponible en: https://docs.oracle.com/en/java/javase/21/docs/api/java.desktop/javax/swing/AbstractButton.html [Accedido: 30-nov-2026].

[41] Apache Software Foundation, «Java Task», *Apache Ant User Manual*. [En línea]. Disponible en: https://ant.apache.org/manual/Tasks/java.html [Accedido: 30-nov-2026].

[42] Oracle, «Using Headless Mode in the Java SE Platform», *Oracle Technical Resources*. [En línea]. Disponible en: https://www.oracle.com/technical-resources/articles/javase/headless.html [Accedido: 30-nov-2026].

[43] Xerial, *sqlite-jdbc: repositorio y versiones publicadas*. [En línea]. Disponible en: https://github.com/xerial/sqlite-jdbc

[44] M. Fowler, *Patterns of Enterprise Application Architecture*. Boston, MA, EE. UU.: Addison-Wesley, 2002.

[45] Oracle, «Concurrency in Swing», *The Java Tutorials*. [En línea]. Disponible en: https://docs.oracle.com/javase/tutorial/uiswing/concurrency/index.html

[46] Oracle, «JDBC Basics», *The Java Tutorials*. [En línea]. Disponible en: https://docs.oracle.com/javase/tutorial/jdbc/basics/index.html

[47] Oracle, «Using Prepared Statements», *The Java Tutorials*. [En línea]. Disponible en: https://docs.oracle.com/javase/tutorial/jdbc/basics/prepared.html

[48] Oracle, «Using Transactions», *The Java Tutorials*. [En línea]. Disponible en: https://docs.oracle.com/javase/tutorial/jdbc/basics/transactions.html

[49] SQLite Development Team, «SQLite Foreign Key Support», *SQLite Documentation*. [En línea]. Disponible en: https://www.sqlite.org/foreignkeys.html

[50] SQLite Development Team, «Write-Ahead Logging», *SQLite Documentation*. [En línea]. Disponible en: https://www.sqlite.org/wal.html

[51] Oracle, «ExecutorService (Java SE 21)», *Java SE 21 API Specification*. [En línea]. Disponible en: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java.util.concurrent/ExecutorService.html

[52] StockScan Team, «actualizacion aportaciones elena», commit `463673a`, *StockScan SGA*, 2026. [En línea]. Disponible en: <https://github.com/stockscan-team/stockscan-sga/commit/463673ae755c47adc46ac122441d1ea019c50390>.

[53] StockScan Team, «T-3.5. Diseño y ejecución de pruebas unitarias sobre eventos y estados», actividad n.º 125, *StockScan SGA*, GitHub, 2026. [En línea]. Disponible en: <https://api.github.com/repos/stockscan-team/stockscan-sga/issues/125>.

[54] JUnit Team, *JUnit 5 User Guide*, ver. 5.10.3, secciones «Writing Tests» y «Console Launcher». [En línea]. Disponible en: <https://docs.junit.org/5.10.3/user-guide/>.

[55] Oracle, «SwingUtilities», *Java SE 21 & JDK 21 API Specification*, método `invokeAndWait`. [En línea]. Disponible en: <https://docs.oracle.com/en/java/javase/21/docs/api/java.desktop/javax/swing/SwingUtilities.html>.

[56] Á. L. Sánchez Pérez, «pruebas unitarias del componente StockScan», commit `d1509f4`, *StockScan SGA*, GitHub, 2026. [En línea]. Disponible en: <https://github.com/stockscan-team/stockscan-sga/commit/d1509f4a60d0a6f5cdddb1c5ac5da58a1fbb2322>.

[57] Apache Software Foundation, «Developing General Java Applications», *Apache NetBeans Documentation*. [En línea]. Disponible en: <https://netbeans.apache.org/tutorial/main/kb/docs/java/javase-intro/>.

[58] GitHub, «Workflow syntax for GitHub Actions», *GitHub Docs*. [En línea]. Disponible en: <https://docs.github.com/en/actions/reference/workflows-and-actions/workflow-syntax>.

[59] StockScan Team, «pruebas-stockscan.yml», configuración del flujo de pruebas, commit `d1509f4`, *StockScan SGA*, GitHub, 2026. [En línea]. Disponible en: <https://github.com/stockscan-team/stockscan-sga/blob/d1509f4a60d0a6f5cdddb1c5ac5da58a1fbb2322/.github/workflows/pruebas-stockscan.yml>.

[60] GitHub, «Download workflow artifacts», *GitHub Docs*. [En línea]. Disponible en: <https://docs.github.com/en/actions/how-tos/manage-workflow-runs/download-workflow-artifacts>.

[61] StockScan Team, «Pruebas unitarias de StockScan», ejecución n.º 46257516265, *GitHub Actions*, 2026. [En línea]. Disponible en: <https://github.com/stockscan-team/stockscan-sga/actions/runs/46257516265>.

[62] Oracle, «Packaging Programs in JAR Files», *The Java Tutorials*. [En línea]. Disponible en: https://docs.oracle.com/javase/tutorial/deployment/jar/index.html

[63] Oracle, «Using Top-Level Containers / Swing Components», *The Java Tutorials*. [En línea]. Disponible en: https://docs.oracle.com/javase/tutorial/uiswing/components/index.html

[64] G. E. Krasner y S. T. Pope, «A cookbook for using the Model-View-Controller user interface paradigm in Smalltalk-80», *Journal of Object-Oriented Programming*, vol. 1, n.º 3, pp. 26-49, 1988.

[65] G. J. Myers, C. Sandler y T. Badgett, *The Art of Software Testing*, 3.ª ed. Hoboken, NJ, EE. UU.: John Wiley & Sons, 2011.

[66] StockScan Team, «build.xml», objetivos **jar-componente** y **javadoc-zip**, revisión `ea7faef`, *StockScan SGA*, GitHub, 2026. [En línea]. Disponible en: <https://github.com/stockscan-team/stockscan-sga/blob/ea7faefaa702c356593ce4b223ba009aad70280c/StockScanE/build.xml>.

[67] Oracle, «The javadoc Command», *Java Platform, Standard Edition 21 Documentation*. [En línea]. Disponible en: <https://docs.oracle.com/en/java/javase/21/docs/specs/man/javadoc.html>.

[68] Apache Software Foundation, «Jar Task», *Apache Ant User Manual*. [En línea]. Disponible en: <https://ant.apache.org/manual/Tasks/jar.html>.

[69] Apache Software Foundation, «Javadoc Task», *Apache Ant User Manual*. [En línea]. Disponible en: <https://ant.apache.org/manual/Tasks/javadoc.html>.

[70] Apache Software Foundation, «Zip Task», *Apache Ant User Manual*. [En línea]. Disponible en: <https://ant.apache.org/manual/Tasks/zip.html>.

[71] Á. L. Sánchez Pérez, «Actualizar la biblioteca de StockScan y su guía técnica», commit `ea7faef`, *StockScan SGA*, GitHub, 2026. [En línea]. Disponible en: <https://github.com/stockscan-team/stockscan-sga/commit/ea7faefaa702c356593ce4b223ba009aad70280c>.

[72] Oracle, «The jar Command», *Java Platform, Standard Edition 21 Documentation*. [En línea]. Disponible en: <https://docs.oracle.com/en/java/javase/21/docs/specs/man/jar.html>.

[73] StockScan Team, «3.4.2 Compilación del artefacto reutilizable», actividad n.º 72 y descripción de la prueba independiente en DII, *StockScan DII*, GitHub, 2026. [En línea]. Disponible en: <https://api.github.com/repos/stockscan-team/stockscan-dii/issues/72>.

[74] Apache Software Foundation, «Running Apache Ant», *Apache Ant User Manual*. [En línea]. Disponible en: <https://ant.apache.org/manual/running.html>.
