from pathlib import Path
import plistlib


def actualizar_plist(ruta, valores):
    """Añade los permisos sin borrar la configuración existente."""
    if not ruta.exists():
        return
    with ruta.open('rb') as archivo:
        datos = plistlib.load(archivo)
    datos.update(valores)
    with ruta.open('wb') as archivo:
        plistlib.dump(datos, archivo)


# El permiso solo se solicita cuando el operario abre la cámara.
manifest = Path('android/app/src/main/AndroidManifest.xml')
if manifest.exists():
    contenido = manifest.read_text()
    if 'android.permission.CAMERA' not in contenido:
        posicion = contenido.index('>') + 1
        permiso = '\n    <uses-permission android:name="android.permission.CAMERA" />'
        permiso += '\n    <uses-feature android:name="android.hardware.camera" android:required="false" />'
        contenido = contenido[:posicion] + permiso + contenido[posicion:]
    contenido = contenido.replace('android:label="stockscan_movil"', 'android:label="StockScan"')
    manifest.write_text(contenido)

explicacion = 'StockScan utiliza la cámara para leer códigos de productos y ubicaciones.'
actualizar_plist(Path('ios/Runner/Info.plist'), {
    'NSCameraUsageDescription': explicacion,
    'CFBundleDisplayName': 'StockScan',
})
actualizar_plist(Path('macos/Runner/Info.plist'), {'NSCameraUsageDescription': explicacion})
for nombre in ['DebugProfile.entitlements', 'Release.entitlements']:
    actualizar_plist(Path('macos/Runner') / nombre, {'com.apple.security.device.camera': True})

# Flutter crea una prueba del contador que no corresponde a StockScan.
prueba = Path('test/widget_test.dart')
if prueba.exists() and 'Counter increments smoke test' in prueba.read_text():
    prueba.unlink()
