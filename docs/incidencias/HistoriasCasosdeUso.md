
### 1.5. Historias de usuario

#### 1.5.1. Redacción de las historias

Los requisitos funcionales se han convertido en historias de usuario con el formato «Como [perfil], quiero [qué], para [por qué]» [2]. Hay una historia por requisito (HU-01 a HU-19) y se han revisado con los criterios INVEST [1]: independiente, negociable, valiosa, estimable, pequeña y testable.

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

Como resultado de la revisión INVEST, la recepción, la expedición y el traspaso se han mantenido como historias separadas para que cada una pueda desarrollarse y probarse por su cuenta. La historia más grande es HU-07 (escaneo), porque Flutter es la tecnología que más esfuerzo de aprendizaje requiere para el equipo, según la valoración técnica realizada durante el proyecto; si en la estimación no cabe en un sprint, se dividirá en escanear y buscar el producto escaneado. HU-08, HU-09 y HU-10 dependen de HU-07, por lo que no son completamente independientes y se abordarán después de ella.

#### 1.5.2. Criterios de aceptación

Cada historia tiene dos escenarios en lenguaje Gherkin con la estructura Dado / Cuando / Entonces [3]: el caso correcto y el caso de error. Los datos de los ejemplos son orientativos y pueden cambiar sin modificar la historia.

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

#### 1.5.3. Vinculación con los requisitos

Cada historia deriva del requisito funcional del mismo número, definido en el análisis de requisitos. La siguiente tabla recoge además la regla de negocio que más la condiciona y su prioridad MoSCoW. La relación entre requisitos y elementos derivados permite mantener la trazabilidad durante el desarrollo y la validación del sistema [5]. Los requisitos no funcionales afectan a todas las historias, por lo que no se repiten en cada fila.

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

#### 1.5.4. Diagramas de casos de uso

Las funcionalidades se han representado con diagramas de casos de uso de UML [4], que muestran quién usa el sistema y qué puede hacer cada perfil. Se han dividido en dos para facilitar la lectura, siguiendo el reparto del proyecto entre el panel de gestión de escritorio y la aplicación móvil: el de la Figura 1 recoge al administrador y a los responsables, y el de la Figura 2, a los operarios.

[Casos de uso del panel de gestión](https://github.com/stockscan-team/stockscan-sga/blob/main/docs/diagrams/casos_de_uso_gestion.png)

[Casos de uso de la app móvil](https://github.com/stockscan-team/stockscan-sga/blob/main/docs/diagrams/casos_de_uso_operarios.png)

Los seis perfiles del proyecto aparecen como actores. Lo que comparten se ha agrupado en actores genéricos (*Usuario*, *Responsable* y *Operario*) mediante generalización, para no repetir las mismas relaciones. Los casos de uso se agrupan por zonas funcionales: acceso, catálogo y stock, control del almacén, escaneo y movimientos, y organización. No se ha representado el control de permisos por rol (HU-02), porque es una norma que se aplica en toda la aplicación y no una acción de un actor; tampoco hay actor «invitado», porque todo acceso exige iniciar sesión, ni actores externos, porque el proyecto no consume servicios de terceros. Los diagramas se han elaborado con Graphviz [6] y se conservan sus ficheros fuente en `docs/diagrams/` para poder actualizarlos cuando cambien los requisitos.

### Referencias

[1] B. Wake, «INVEST in Good Stories, and SMART Tasks», XP123, 17 de agosto de 2003. [En línea]. Disponible en: https://xp123.com/invest-in-good-stories-and-smart-tasks/. [Accedido: 4-dic-2026].

[2] Cucumber, «User story». [En línea]. Disponible en: https://cucumber.io/docs/terms/user-story/. [Accedido: 5-dic-2026].

[3] Cucumber, «Gherkin Reference». [En línea]. Disponible en: https://cucumber.io/docs/gherkin/reference/. [Accedido: 6-dic-2026].

[4] Object Management Group, «Unified Modeling Language (UML), versión 2.5.1», diciembre de 2017. [En línea]. Disponible en: https://www.omg.org/spec/UML/2.5.1. [Accedido: 7-dic-2026].

[5] ISO/IEC/IEEE, *ISO/IEC/IEEE 29148:2018: Systems and software engineering — Life cycle processes — Requirements engineering*, 2018. [En línea]. Disponible en: https://www.iso.org/obp/ui/. [Accedido: 8-dic-2026].

[6] Graphviz, «Graphviz Documentation». [En línea]. Disponible en: https://graphviz.org/documentation/. [Accedido: 9-dic-2026].
