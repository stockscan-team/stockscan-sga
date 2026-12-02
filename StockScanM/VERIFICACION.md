# Revisión de la interfaz móvil

## Comprobaciones realizadas en la preparación

- Lectura del archivo MobileApp.tsx facilitado por el equipo.
- Separación de pantallas y eliminación de dependencias de SQLite en esta versión.
- Análisis sintáctico de los archivos Dart con Tree-sitter. Esto no comprueba tipos ni sustituye a `flutter analyze`.
- Validación de sintaxis Bash del preparador y Python del configurador de permisos.

## Pendiente de ejecutar con Flutter

```bash
flutter analyze --no-fatal-infos
flutter test
```

Los avisos informativos de obsolescencia se deben revisar, aunque no detengan el script. No actualizar dependencias ni imports automáticamente sin comprobar la versión del SDK.

| Caso | Acción | Resultado esperado | Estado |
|---|---|---|---|
| Acceso | Enviar campos vacíos | Errores bajo ambos campos | Pendiente |
| Acceso | Introducir correo válido y contraseña | Aviso de servicio no conectado; no entra | Pendiente |
| Pantallas | Abrir main_vista_previa.dart y recorrer las cuatro pestañas | Navegación sin errores | Pendiente |
| Stock | Buscar PRD-0087 y filtrar Electrónica | Se muestra el cable, con 8 unidades | Pendiente |
| Entrada | Añadir 10 tornillos en PAS-01-EST-03 | Total 350, movimiento local registrado | Pendiente |
| Límite | Añadir 61 tornillos en una sesión nueva | Error de capacidad; total sigue en 340 | Pendiente |
| Traspaso | Mover 25 tornillos a PAS-01-EST-03 | 315 en origen y 25 en destino | Pendiente |
| Picking | Introducir otra estantería o producto | Error; no avanza ni descuenta | Pendiente |
| Picking | Recoger la misma línea dos veces | No se ofrece repetir una línea recogida | Pendiente |
| Cámara | Autorizar cámara y leer un identificador | Rellena el paso una sola vez | Pendiente |
| Cámara | Denegar permiso | Mensaje y retorno a entrada manual | Pendiente |
| Chat | Escribir mensaje y adjuntar referencia | Aparece localmente, sin confirmación falsa de envío | Pendiente |
| Agenda | Fichar, cambiar pestaña y volver | Conserva tiempo de la sesión | Pendiente |
| Cierre | Salir y abrir otra vista previa | Datos iniciales, sin cambios de la sesión anterior | Pendiente |
| Accesibilidad | Teclado visible, texto grande y pantalla estrecha | Formulario desplazable y controles accesibles | Pendiente |

## Evidencias recomendadas

1. Captura del login con los errores de validación.
2. Vídeo corto: buscar producto, traspasar 25 unidades y consultar la ficha.
3. Vídeo de cámara en dispositivo físico y de permiso denegado.
4. Captura del resultado de análisis y pruebas.

No marcar PASS hasta ejecutar y observar cada resultado.

## Revisión de esta actualización

- Estructura e importaciones adaptadas a carpetas en español.
- Marco de contenido limitado en ventanas grandes.
- Preparación de seis plataformas y permisos de cámara de Apple y Android.
- Entrada manual disponible donde el lector no tiene soporte.
- Pendiente: ejecutar el análisis y las pruebas Flutter, comprobar cámara real y revisar cada plataforma de destino.
