# StockScan · Aplicación móvil

Interfaz Flutter para operarios, adaptada del archivo `MobileApp.tsx` de Figma Make facilitado por el equipo. La aplicación utiliza widgets nativos de Flutter y conserva las vistas de acceso, stock, entrada, salida, traspaso, chat y agenda.

## Alcance

Esta entrega contiene la interfaz y su comportamiento local. No incluye SQLite, servidor ni cuentas reales. Los productos de referencia proceden del diseño; los cambios se mantienen en memoria hasta cerrar la sesión. No es una versión de producción.

El formulario **Iniciar sesión** valida el formato de los campos, pero no concede acceso sin un servicio de autenticación. No hay contraseñas fijas ni se guardan las introducidas. Para revisar el resto de pantallas se incluye una entrada de desarrollo separada, `lib/main_vista_previa.dart`.

## Abrir en Android Studio

1. Descomprime el proyecto en una carpeta nueva. Conserva tu versión anterior.
2. Abre esa carpeta en Android Studio.
3. En Terminal, dentro del proyecto, ejecuta:

```bash
bash preparar.command
```

El script genera las carpetas de Android, iOS, web, macOS, Windows y Linux con tu Flutter instalado, configura los permisos de cámara, descarga dependencias y ejecuta el análisis y las pruebas. Necesita Flutter y Python 3. Cada plataforma requiere también sus herramientas de compilación.

Para abrir el login:

```bash
flutter devices
flutter run -d emulator-5554
```

Para recorrer todas las pantallas sin un servicio de acceso:

```bash
flutter run -d emulator-5554 -t lib/main_vista_previa.dart
```

Pulsa **Ver interfaz sin iniciar sesión**. No utilices credenciales reales para revisar la interfaz. Si tu dispositivo tiene otro identificador, sustituye `emulator-5554` por el que muestre `flutter devices`.

En Android Studio, selecciona el emulador Android en la barra superior. Para iOS y macOS hacen falta Xcode y la configuración correspondiente de Flutter. Generar las carpetas no instala esas herramientas.

## Pantallas y funciones

| Pantalla | Qué se puede hacer | Límite actual |
|---|---|---|
| Acceso | Validar correo y contraseña no vacía, mostrar u ocultar contraseña y consultar ayuda | No autentica usuarios |
| Stock | Buscar por nombre, código o ubicación; filtrar categorías; consultar ficha y cantidades | Catálogo inicial de referencia |
| Entrada | Leer ubicación y producto con cámara o teclado; validar cantidad y máximo | Cambio solo en memoria |
| Salida | Recorrer el pedido de picking, verificar estantería y producto, descontar unidades | Pedido de referencia, no conectado |
| Traspaso | Validar origen, producto, destino y cantidad; conservar el total | Cambio solo en memoria |
| Estado | Ver movimientos locales y su condición de no enviados | No detecta la red ni sincroniza |
| Chat | Redactar mensajes y adjuntar referencias de productos o ubicaciones | Los mensajes no se envían a otras personas |
| Agenda | Seleccionar fecha, marcar tareas y fichar entrada/salida con contador | No constituye un registro de asistencia de empresa |

## Organización

- `lib/main.dart`: aplicación y acceso normal.
- `lib/main_vista_previa.dart`: recorrido de interfaz sin autenticación.
- `lib/tema.dart`: colores y apariencia comunes.
- `lib/pantallas/`: cada pantalla en su archivo.
- `lib/componentes/comunes.dart`: tarjetas, etiquetas y avisos compartidos.
- `lib/modelos/sesion.dart`: productos, mensajes y operaciones temporales.
- `test/`: comprobaciones del formulario y de las operaciones.
- `tools/configurar_permisos.py`: permisos de cámara de Android, iOS y macOS.

Se utilizan `StatefulWidget`, `setState`, listas y clases sencillas. No se añaden gestores de estado ni capas de persistencia.

## Decisiones de diseño

Se conserva la navegación Stock / Escanear / Chat / Agenda, las tarjetas blancas, los pasos de escaneo y la identificación de estados por color y texto. Se aumenta el tamaño de los controles respecto al prototipo para facilitar su uso táctil. El contenido tiene desplazamiento y el login limita el ancho en pantallas grandes.

No se dibuja un marco de iPhone ni una hora o batería falsas: esas zonas pertenecen al dispositivo. La cámara utiliza el plugin `mobile_scanner`, no el botón «Simular escaneo» del original.

El archivo recibido importa `shared.tsx`, que no se ha facilitado. Los colores comunes se han adaptado a la paleta azul y naranja previa de StockScan y se han usado iconos de Material. No se afirma una reproducción exacta de recursos que faltan.

El diseño original mostraba una conexión cifrada, usuarios activos y sincronización automática. Se han retirado esas afirmaciones porque esta entrega no implementa esos servicios.

## Códigos para revisar la navegación

- Producto: `PRD-0041` — Tornillo M8 inox. 25mm.
- Origen: `PAS-02-EST-04`, inicialmente 340 unidades.
- Destino de un traspaso: `PAS-01-EST-03`.
- Cantidad de traspaso: 25. Deben quedar 315 y 25, con total 340.
- Producto con stock bajo: `PRD-0087`, 8 unidades en `PAS-01-EST-02`.

El lector admite códigos que contengan esos identificadores. No se ha añadido una tabla de correspondencia entre EAN comerciales y los códigos internos.

## Verificación

Consulta `VERIFICACION.md`. La sintaxis Dart y el script se han revisado en el entorno de preparación. **No se han ejecutado Flutter, el emulador ni las pruebas Flutter en ese entorno**: no hay SDK Flutter disponible. El resultado previo de `flutter test` de la primera aplicación no valida esta nueva versión.

Ejecuta `bash preparar.command` en tu Mac y conserva la salida de `flutter analyze` y `flutter test` antes de incorporar la versión a la rama principal.

## Otras plataformas

La interfaz ocupa el ancho del teléfono y limita su contenido a 720 píxeles en ventanas grandes. Mantiene las mismas pantallas y operaciones locales.

| Plataforma | Ejecución | Cámara |
|---|---|---|
| Android | `flutter run -d emulator-5554 -t lib/main_vista_previa.dart` | Requiere permiso y una cámara disponible |
| iOS | Seleccionar el dispositivo en `flutter devices` | Revisar en iPhone físico |
| macOS | `flutter run -d macos -t lib/main_vista_previa.dart` | Permiso de cámara y Xcode configurado |
| Web | `flutter run -d chrome -t lib/main_vista_previa.dart` | Requiere permiso; usar localhost o HTTPS |
| Windows | `flutter run -d windows -t lib/main_vista_previa.dart` | Entrada manual de códigos |
| Linux | `flutter run -d linux -t lib/main_vista_previa.dart` | Entrada manual de códigos |

Windows y Linux se compilan desde sus sistemas correspondientes. En ellos ejecuta `python preparar.py` o `python3 preparar.py`, según tu instalación. La compatibilidad prevista no sustituye las pruebas en cada dispositivo.

Referencia del lector: https://pub.dev/packages/mobile_scanner.
