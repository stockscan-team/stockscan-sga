# Arquitectura backend de StockScan SGA

## 1. Objetivo de mi parte

Como desarrollador backend del equipo, me encargo de definir cómo se consultan y guardan los datos de StockScan, qué comprobaciones necesita cada operación y cómo se comunica su resultado al resto de la aplicación.

Mi parte incluye:

- Organizar el acceso a SQLite.
- Definir las responsabilidades de los DAO.
- Establecer las validaciones y las transacciones.
- Explicar la comunicación entre controladores y acceso a datos.
- Diseñar los flujos de consulta de inventario y registro de movimientos.

Este documento describe el diseño previsto. La implementación y sus pruebas se realizarán en las tareas correspondientes.

## 2. Organización del backend

En esta versión, el backend forma parte de la aplicación de escritorio en Java. No existe un servidor independiente.

Dentro de la organización MVC del proyecto, los controladores coordinan las operaciones y las clases DAO se encargan del acceso a la base de datos.

Un DAO es una clase que reúne las consultas y operaciones necesarias para trabajar con determinados datos. Por ejemplo, `ProductoDAO` permite consultar productos sin escribir SQL en las pantallas.

Esta separación facilita modificar las consultas, revisar errores y comprobar el acceso a datos de forma independiente.

SQLite guarda la información en un archivo local. La aplicación móvil no comparte automáticamente ese archivo con el escritorio. El intercambio de información entre dispositivos requeriría un servicio común, fuera del alcance de este diseño local.

## 3. Componentes y responsabilidades

| Componente | Responsabilidad |
|---|---|
| Controladores | Comprobar la sesión, los permisos y los datos recibidos; coordinar la operación. |
| Objetos del modelo | Representar y transportar los datos de productos, usuarios, movimientos y otras entidades. |
| DAO | Ejecutar consultas parametrizadas y transformar sus resultados en datos de la aplicación. |
| `DatabaseConnection` | Centralizar la apertura y configuración de conexiones con SQLite. |
| SQLite | Guardar la información y aplicar las restricciones del esquema. |

En el proyecto se han identificado `DatabaseConnection`, `ProductoDAO` y `StockController`. Su funcionamiento con el esquema definitivo deberá comprobarse durante la implementación.

Para completar las funciones será necesario incorporar el acceso a movimientos, usuarios, tareas, turnos, fichajes y mensajes. Estas responsabilidades se implementarán progresivamente, sin dar por creadas clases que todavía no estén desarrolladas.

## 4. Comunicación entre componentes

Una operación comienza cuando un controlador recibe una solicitud. Después de comprobarla, llama al DAO correspondiente.

El DAO obtiene una conexión, ejecuta la consulta y devuelve los datos o comunica el error. El controlador interpreta el resultado y decide qué respuesta debe recibir la interfaz.

```mermaid
flowchart TB
    C["Controladores"] --> D["DAO"]
    C --> M["Objetos del modelo"]
    D --> M
    D --> CN["DatabaseConnection"]
    CN --> B[("SQLite")]
    D --> B
```

`DatabaseConnection` proporciona la conexión. El DAO utiliza esa conexión para ejecutar SQL.

Los DAO no muestran ventanas ni mensajes visuales. Los controladores no deben incluir las consultas SQL directamente.

## 5. Validaciones

Las comprobaciones se reparten entre la aplicación y la base de datos.

| Comprobación | Responsable |
|---|---|
| Sesión válida | Lógica de sesión y controlador. |
| Permiso para realizar la operación | Controlador. |
| Formato de los datos recibidos | Controlador. |
| Usuario responsable del movimiento | Se obtiene de la sesión. |
| Consultas parametrizadas | DAO. |
| Existencia de los registros relacionados | Claves foráneas de SQLite. |
| Cantidad y tipo de movimiento válidos | Restricciones del esquema y validación previa. |
| Saldo suficiente y máximo permitido | Reglas de inventario de SQLite. |
| Confirmación o cancelación de los cambios | Capa de acceso a datos. |

La validación previa permite explicar al usuario qué debe corregir. Las restricciones de SQLite protegen los datos aunque falle una comprobación anterior.

El identificador del usuario responsable no debe aceptarse directamente desde un campo editable sin contrastarlo con la sesión.

## 6. Conexiones y transacciones

### Conexiones

La apertura de conexiones se centralizará en `DatabaseConnection`.

Cada conexión debe:

- Utilizar la ubicación configurada del archivo SQLite.
- Activar las claves foráneas antes de iniciar una transacción.
- Utilizar una versión de SQLite compatible con `database/schema.sql`.
- Cerrar sus recursos al finalizar la operación.

### Transacciones

Una transacción permite confirmar una operación completa o cancelar sus cambios si ocurre un error.

El resultado de guardado solo se comunica como correcto después de confirmar la transacción.

En nuestro diseño, un traspaso se registra en una única fila de movimiento con origen y destino. Las existencias se calculan a partir de los movimientos, por lo que no se actualizan dos saldos independientes.

## 7. Flujo de consulta del inventario

El controlador solicita los productos y las existencias del almacén seleccionado. El DAO ejecuta una consulta parametrizada y devuelve los resultados.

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

Una consulta sin productos es un resultado válido. Debe distinguirse de un error al acceder a la base de datos.

## 8. Flujo de registro de movimientos

El controlador comprueba la solicitud y obtiene el usuario responsable de la sesión. El DAO registra la operación y SQLite aplica las restricciones de inventario.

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

Los nombres de las operaciones describen el comportamiento previsto. No representan métodos ya implementados.

## 9. Gestión de errores

El acceso a datos debe comunicar los errores al controlador, sin mostrarlos directamente en ventanas.

Se distinguirán los siguientes casos:

| Situación | Tratamiento |
|---|---|
| Datos incorrectos | Rechazar la solicitud antes de guardar. |
| Existencias insuficientes | Informar del rechazo y conservar el saldo. |
| Máximo de stock superado | Rechazar la operación. |
| Registro relacionado inexistente | Comunicar que los datos deben revisarse. |
| Base no disponible | Informar de que no se pudo completar la operación. |
| Error durante la transacción | Cancelar cuando corresponda y no comunicar éxito. |

Los detalles técnicos podrán utilizarse para diagnosticar el problema, evitando registrar contraseñas u otros datos sensibles.

## 10. Relación con el feedback visual

La recepción de un `StockScanEvent` indica que se ha producido una acción del componente. No confirma que se hayan guardado datos.

Si esa acción debe registrar un movimiento, el controlador tendrá que validar la solicitud, llamar al DAO y esperar al resultado.

La confirmación de guardado debe depender del resultado de la base de datos, no únicamente del evento visual.
