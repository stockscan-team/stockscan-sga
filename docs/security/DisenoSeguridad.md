# 4.5. Diseño de seguridad e integraciones de StockScan SGA

## 1. Objetivo

Definir cómo se protegerá el acceso a StockScan, qué operaciones podrá realizar cada perfil y cómo se tratarán los datos de usuarios e inventario.

Como desarrollador backend, me encargo del diseño de autenticación, autorización, validaciones y comunicación de errores.

Carmen completará las medidas del entorno, la gestión operativa de secretos, las copias de seguridad y su verificación.

Las medidas descritas son requisitos para la implementación. Este documento no acredita que estén programadas ni que el sistema haya superado pruebas de seguridad.

## 2. Alcance y límites

La arquitectura prevista utiliza una aplicación Java de escritorio con acceso a SQLite. No existe un servidor independiente que centralice la seguridad.

Los permisos de la aplicación controlan las operaciones realizadas a través de StockScan. Sin embargo, una persona que pueda modificar directamente el archivo SQLite puede saltarse esos controles.

Por ello, la protección también depende de los permisos del sistema operativo y del acceso al equipo, medidas que revisará Carmen.

SQLite no cifra automáticamente el archivo por utilizar una contraseña de acceso a StockScan.

La aplicación móvil no comparte automáticamente la base de datos del escritorio. Una futura comunicación entre dispositivos requerirá un diseño específico de autenticación, permisos y transporte seguro.

## 3. Reparto de responsabilidades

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

## 4. Autenticación: comprobar quién accede

### 4.1. Acceso mediante correo y contraseña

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

Esta respuesta evita indicar mediante el mensaje si una cuenta existe. La recomendación se recoge en OWASP [1].

### 4.2. Contraseñas

Las contraseñas no se almacenarán como texto legible ni mediante un SHA-256 simple.

Para la implementación Java se propone PBKDF2-HMAC-SHA-256, con una sal aleatoria distinta por contraseña y un coste inicial de 600.000 iteraciones. Se medirá su tiempo de ejecución en el equipo de pruebas.

La elección busca utilizar un mecanismo disponible en Java. OWASP recomienda preferentemente Argon2id y también documenta PBKDF2; no se presenta PBKDF2 como su primera opción general [2].

El campo `clave_hash` guardará una representación que incluya:

- Identificador del algoritmo.
- Número de iteraciones.
- Sal.
- Resultado del cálculo.

La comprobación utilizará funciones adecuadas de comparación, sin registrar la contraseña ni el hash en la consola.

El alta y la recuperación de cuentas serán operaciones autorizadas. No habrá contraseñas universales ni cuentas administrativas con credenciales escritas en el código.

El procedimiento concreto de entrega de una nueva credencial se acordará con Carmen antes de implementar la recuperación.

### 4.3. Sesión

La sesión mantendrá en memoria el identificador de usuario y su rol. No guardará la contraseña.

Se cerrará al salir de la aplicación o al pulsar «Cerrar sesión». Se propone además cerrarla tras 15 minutos de inactividad.

Antes de una operación protegida se comprobará que la cuenta continúa activa y se consultará el rol vigente. De esta manera, una desactivación o un cambio de permisos no dependerán únicamente del estado conservado al iniciar sesión.

### 4.4. Intentos fallidos

Se propone una espera temporal de 15 minutos después de cinco intentos fallidos consecutivos por cuenta.

Son valores del proyecto pendientes de revisión, no cifras exigidas por OWASP. La fuente recomienda limitar los intentos y considerar los riesgos de bloqueo [1].

El esquema actual no incluye el estado necesario para mantener este control entre reinicios. Antes de implementarlo habrá que definir su almacenamiento.

Un contador solo en memoria no ofrecería esa garantía.

## 5. Autorización: comprobar qué puede hacer cada usuario

Se utilizarán los roles `OPERARIO`, `SUPERVISOR` y `ADMIN`.

La regla será denegar una operación cuando no exista un permiso explícito. Cada perfil recibirá únicamente los permisos necesarios para sus funciones, siguiendo el principio de mínimo privilegio [3].

Los controles se realizarán antes de ejecutar la operación de datos. Ocultar un botón ayuda a presentar la interfaz, pero no sustituye la comprobación del permiso.

### 5.1. Matriz de permisos propuesta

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

### 5.2. Propiedad de los datos

Un operario no podrá cambiar una tarea ajena utilizando su identificador.

Para actualizar una tarea, el backend comprobará tanto el rol como la relación entre la tarea y el usuario de la sesión.

El responsable de un movimiento o fichaje se obtendrá de la sesión. No se aceptará un identificador de usuario enviado desde un campo editable sin contrastarlo.

## 6. Protección de datos personales

### 6.1. Datos tratados

| Datos | Finalidad en StockScan |
|---|---|
| Nombre y correo | Identificación y acceso. |
| Hash de contraseña | Comprobación de credenciales. |
| Turnos y tareas | Organización del trabajo. |
| Fichajes | Registro de asistencia. |
| Autor de movimientos | Trazabilidad de las operaciones. |
| Mensajes | Comunicación interna. |

No se incorporarán DNI, datos médicos u otros datos personales que las funciones actuales no necesitan.

### 6.2. Medidas previstas

El diseño contempla minimización, acceso limitado y conservación justificada.

La empresa que utilice StockScan deberá identificar al responsable del tratamiento, documentar la base jurídica y facilitar la información correspondiente a los usuarios.

No se utilizará el consentimiento como justificación automática para todos los datos laborales. Tampoco se fijará un plazo legal único para fichajes, mensajes e historial.

Antes del uso real se definirán los plazos y el procedimiento para atender solicitudes de acceso, rectificación o supresión, considerando las obligaciones aplicables.

Estas decisiones se apoyan en los artículos 5, 6, 13, 25 y 32 del RGPD [4]. El documento no constituye una certificación de cumplimiento.

### 6.3. Aplicación al proyecto

- Usar datos ficticios en pruebas, capturas e informes de clase.
- No subir bases reales ni exportaciones personales a GitHub.
- Excluir contraseñas, hashes y contenido del chat de los registros técnicos.
- Limitar los informes a la información necesaria.
- Evitar que un operario consulte credenciales, correos o fichajes ajenos sin una necesidad autorizada.
- Mostrar únicamente la identificación necesaria de otros usuarios, por ejemplo, el nombre del autor de un mensaje del chat general.

Desactivar una cuenta no equivale a borrar sus datos. La conservación del historial y las solicitudes de supresión requieren un procedimiento específico que revise las relaciones de la base.

Carmen completará las medidas sobre permisos de archivos, cifrado del equipo y protección de copias.

## 7. Credenciales y secretos

### 7.1. Parte backend

- Guardar hashes de contraseña, nunca contraseñas legibles.
- No incluir credenciales en clases Java, scripts SQL o documentación.
- Separar la configuración local del código compartido.
- No utilizar datos reales como ejemplos.
- Evitar imprimir información de acceso en mensajes de error.

La conexión normal al archivo SQLite no utiliza un usuario y contraseña de servidor. La contraseña de StockScan protege el acceso mediante la aplicación, pero no cifra por sí misma la base.

### 7.2. Gestión operativa de secretos y configuración

La configuración local de StockScan deberá mantenerse separada del código fuente y de los archivos compartidos mediante Git.

Se establecen las siguientes medidas:

- Los archivos de configuración que contengan información sensible se almacenarán fuera del repositorio y de las carpetas compartidas del proyecto.
- Se utilizará una ubicación de datos de aplicación correspondiente al usuario del sistema operativo que ejecute StockScan.
- El acceso a estos archivos estará limitado a las cuentas del sistema operativo que necesiten utilizar la aplicación.
- No se guardarán contraseñas en texto legible, credenciales de acceso ni claves privadas dentro de clases Java, scripts SQL, documentación o archivos versionados.
- Los archivos de ejemplo que se incorporen al repositorio utilizarán exclusivamente valores ficticios y no contendrán secretos reales.
- Las credenciales necesarias para futuras integraciones externas deberán almacenarse fuera del código y contar con un procedimiento de custodia y renovación.

En la versión actual, la aplicación utiliza SQLite local y no dispone de credenciales de conexión a un servidor de base de datos. La contraseña de acceso a StockScan y los hashes almacenados en la base de datos no deben confundirse con un mecanismo de cifrado del archivo SQLite.

### 7.3. Protección del repositorio

El archivo `.gitignore` excluirá los archivos locales que puedan contener información sensible o datos de trabajo, incluyendo:

- Bases de datos SQLite locales y sus archivos auxiliares.
- Copias de seguridad de bases de datos.
- Archivos de configuración local.
- Archivos de variables de entorno.
- Registros técnicos generados durante la ejecución.

Antes de realizar un commit se revisarán los archivos incluidos mediante Git para comprobar que no se incorporan bases de datos reales, credenciales, secretos ni registros con información personal.

La exclusión mediante `.gitignore` evita incorporar nuevos archivos no versionados, pero no elimina los archivos que ya estén registrados en Git.

### 7.4. Procedimiento ante una filtración

Si se detecta que una credencial o secreto ha sido publicado accidentalmente:

1. Identificar el secreto afectado y los servicios o sistemas a los que permite acceder.
2. Revocar o sustituir la credencial comprometida lo antes posible.
3. Revisar el repositorio y su historial para determinar qué información se ha expuesto.
4. Comprobar si existen accesos o usos no autorizados.
5. Eliminar la información expuesta del repositorio cuando corresponda, teniendo en cuenta que eliminar un archivo de un commit posterior no borra necesariamente su historial.
6. Documentar la incidencia y las medidas adoptadas.

La revisión del repositorio y la custodia operativa de secretos serán responsabilidad de DevOps, coordinándose con el responsable de la parte backend cuando la incidencia afecte a credenciales de la aplicación.

Añadir un archivo a `.gitignore` no elimina las versiones que ya se hayan subido. Si se publica un secreto, habrá que revocarlo o cambiarlo y revisar el historial [5].

## 8. Copias de seguridad y restauración

### 8.1. Estrategia de copias de seguridad — Carmen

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

### 8.2. Ejecución y consistencia

Las copias deberán generarse mediante un mecanismo que garantice la consistencia de la base de datos.

No se copiará únicamente el archivo principal de SQLite mientras existan escrituras activas sin garantizar previamente que la copia sea consistente, especialmente cuando se utilice el modo WAL.

Antes de realizar cambios importantes en el esquema se generará una copia que permita recuperar el estado anterior si la modificación falla.

Cada copia deberá comprobarse para detectar errores durante su creación y evitar considerar válida una copia incompleta.

### 8.3. Procedimiento de restauración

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

### 8.4. Verificación de las copias

La existencia de una copia no garantiza que los datos puedan recuperarse. Por ello, se realizarán pruebas periódicas de restauración en un entorno de prueba, utilizando datos ficticios.

La verificación deberá comprobar:

- Que la copia se ha generado correctamente.
- Que el archivo restaurado supera la comprobación de integridad.
- Que los datos de prueba esperados están disponibles.
- Que la aplicación puede abrir la base de datos restaurada y realizar operaciones básicas.

La prueba de restauración deberá repetirse después de cambios importantes en el procedimiento de copias o en el esquema de la base de datos.

La ejecución de estas medidas y su verificación quedan pendientes de implementación en las tareas correspondientes. Esta documentación define el procedimiento previsto, no garantiza que ya se esté realizando.

## 9. Validaciones y gestión de errores

### 9.1. Validaciones backend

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

Las consultas utilizarán parámetros mediante `PreparedStatement`, sin concatenar los valores introducidos por el usuario dentro del SQL. OWASP recomienda este mecanismo para separar instrucciones y datos [7].

### 9.2. Errores y registros

| Situación | Respuesta prevista |
|---|---|
| Fallo de acceso | Mensaje general de credenciales incorrectas. |
| Falta de permiso | Rechazo de la operación. |
| Datos inválidos | Indicar el campo o condición que debe corregirse. |
| Existencias insuficientes | Rechazar el movimiento y conservar los datos. |
| Error al guardar | Cancelar la transacción cuando corresponda y no comunicar éxito. |
| Base no disponible | Informar de que la operación no pudo completarse. |

Los registros técnicos incluirán fecha, tipo de operación, identificador interno del usuario cuando proceda y resultado.

No incluirán contraseñas, hashes ni el contenido completo del chat.

Los archivos de registro también necesitan permisos y un plazo de conservación, que Carmen definirá.

## 10. Integraciones y APIs externas

Para el alcance actual no se propone una API externa de negocio ni una API propia entre escritorio y móvil.

| Elemento | Uso previsto | Consideración |
|---|---|---|
| SQLite y controlador JDBC | Acceso local a datos. | Dependencia local; no es una API web. |
| JasperReports | Generación de informes. | Biblioteca local; utilizar plantillas controladas por el equipo. |
| Cámara y lector de códigos del móvil | Identificar productos. | Solicitar permiso; no guardar imágenes por defecto. |
| GitHub | Desarrollo y documentación. | No almacenar datos reales de trabajo. |
| Servicio entre dispositivos | Fuera del alcance actual. | Requerirá diseño de autenticación, autorización y transporte seguro. |

La ausencia de APIs remotas se justifica por el alcance local de esta versión. No significa que las dependencias queden libres de riesgos.

Carmen revisará versiones y avisos de seguridad. Antes de añadir una integración se documentarán los datos enviados, su finalidad y las credenciales necesarias.

El comportamiento real de las dependencias móviles y cualquier conexión de red deberá comprobarse durante la revisión.

## 11. Dónde se implementará posteriormente

Esta tarea es de diseño. La implementación de las medidas se realizará en sus tareas correspondientes.

| Elemento previsto | Ubicación o responsabilidad |
|---|---|
| Comprobación de credenciales | Lógica de autenticación y DAO de usuarios que se implementen. |
| Sesión y permisos | Lógica compartida utilizada por los controladores. |
| Consultas parametrizadas | Paquete `com.stockscan.model.dao`. |
| Configuración de conexiones | `DatabaseConnection`. |
| Restricciones de los datos | `database/schema.sql`. |
| Procedimiento de copias y entorno | Documentación que complete Carmen. |

Se evitará repetir reglas de permisos diferentes en cada pantalla.

La limitación de intentos y el procedimiento de recuperación requieren decisiones adicionales de almacenamiento. No se consideran resueltos únicamente con el esquema actual.

La documentación de esta tarea se guarda en:

`docs/security/DisenoSeguridad.md`

## 12. Plan de verificación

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

## 13. Fuentes consultadas

[1] OWASP, “Authentication Cheat Sheet”.
Secciones sobre respuestas de autenticación y limitación de intentos:

- https://cheatsheetseries.owasp.org/cheatsheets/Authentication_Cheat_Sheet.html#authentication-and-error-messages
- https://cheatsheetseries.owasp.org/cheatsheets/Authentication_Cheat_Sheet.html#login-throttling

[2] OWASP, “Password Storage Cheat Sheet”.
Algoritmos y configuración de PBKDF2:

- https://cheatsheetseries.owasp.org/cheatsheets/Password_Storage_Cheat_Sheet.html#password-hashing-algorithms
- https://cheatsheetseries.owasp.org/cheatsheets/Password_Storage_Cheat_Sheet.html#pbkdf2

[3] OWASP, “Authorization Cheat Sheet”.
Mínimo privilegio y denegación por defecto:

- https://cheatsheetseries.owasp.org/cheatsheets/Authorization_Cheat_Sheet.html#enforce-least-privileges
- https://cheatsheetseries.owasp.org/cheatsheets/Authorization_Cheat_Sheet.html#deny-by-default

[4] Parlamento Europeo y Consejo, Reglamento (UE) 2016/679.
Texto oficial en español. Consultar los artículos 5, 6, 13, 25 y 32:

- https://eur-lex.europa.eu/legal-content/ES/TXT/?uri=CELEX:32016R0679

[5] OWASP, “Secrets Management Cheat Sheet”.
Gestión del ciclo de vida de secretos:

- https://cheatsheetseries.owasp.org/cheatsheets/Secrets_Management_Cheat_Sheet.html#27-secret-lifecycle

[6] SQLite, “SQLite Backup API”.
Copias consistentes y alternativas:

- https://www.sqlite.org/backup.html

[7] OWASP, “SQL Injection Prevention Cheat Sheet”.
Consultas preparadas y parametrizadas:

- https://cheatsheetseries.owasp.org/cheatsheets/SQL_Injection_Prevention_Cheat_Sheet.html#defense-option-1-use-of-prepared-statements-with-parameterized-queries

## Formato común de errores — INC-05

He definido un formato común para comunicar los errores desde
la lógica de la aplicación a la interfaz.

### Campos del error

| Campo | Tipo | Contenido |
|---|---|---|
| codigo | String | Identificador estable del error. |
| mensaje | String | Explicación comprensible para el usuario. |
| fecha | String | Fecha y hora del error en formato ISO 8601, con offset. |

El código permite identificar la situación sin depender del
texto del mensaje. La fecha corresponde al momento en que
se registra el error.

### Códigos previstos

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

### Ejemplo de representación

```json
{
  "codigo": "STOCK_INSUFICIENTE",
  "mensaje": "No hay existencias suficientes para completar el movimiento.",
  "fecha": "2026-12-20T11:30:00+01:00"
}
```

El ejemplo JSON documenta la estructura. No implica que exista
una API web ni obliga a utilizar JSON para comunicar los errores
dentro de la aplicación Java.

### Tratamiento de los errores

- La lógica de la aplicación prepara el código, el mensaje y la fecha.
- La interfaz muestra el mensaje y permite consultar el código.
- Un fallo de autenticación utiliza el mismo mensaje para un correo
  inexistente, una contraseña incorrecta o una cuenta inactiva.
- Los mensajes no incluyen contraseñas, hashes, consultas SQL,
  rutas internas ni trazas de excepciones.
- Los detalles técnicos necesarios se registran por separado,
  sin incluir secretos ni datos personales innecesarios.
- Si falla una operación, no se comunica que ha terminado correctamente.
- Si falla una escritura dentro de una transacción, se intenta
  revertirla antes de comunicar el error.
- Si también falla la reversión, se conserva la información del fallo
  original y se registra el fallo adicional. No se garantiza al usuario
  que los datos hayan quedado restaurados.
- Una consulta válida sin resultados no se considera un error:
  se devuelve una colección vacía y la interfaz informa al usuario.
- La cancelación voluntaria tampoco se presenta como un fallo del sistema.

### Comprobaciones previstas

Cuando se implemente este formato, comprobaré que:

- Los errores contienen codigo, mensaje y fecha.
- Los códigos corresponden a las situaciones documentadas.
- La fecha utiliza el formato indicado.
- Los mensajes no revelan información interna ni sensible.
- Los fallos de autenticación no permiten distinguir si una cuenta existe.
- La interfaz no muestra una confirmación de éxito cuando hay un error.
- Las consultas sin resultados se distinguen de los fallos de acceso.
- Los errores de escritura reciben el tratamiento transaccional previsto.

### Alcance

Este apartado completa el diseño del formato de errores solicitado
en INC-05. No acredita que el formato ya esté implementado ni que
las comprobaciones previstas se hayan ejecutado.

La revisión y aceptación del diseño quedan pendientes de QA.
