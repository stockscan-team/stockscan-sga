from pathlib import Path
import plistlib
p = Path('android/app/src/main/AndroidManifest.xml')
s = p.read_text()
if 'android.permission.CAMERA' not in s:
    pos = s.index('>') + 1
    s = s[:pos] + '\n    <uses-permission android:name="android.permission.CAMERA" />\n    <uses-feature android:name="android.hardware.camera" android:required="false" />' + s[pos:]
s = s.replace('android:label="stockscan_movil"', 'android:label="StockScan"')
p.write_text(s)
p = Path('ios/Runner/Info.plist')
with p.open('rb') as f:
    data = plistlib.load(f)
data['NSCameraUsageDescription'] = 'StockScan necesita la cámara para leer códigos de productos.'
data['CFBundleDisplayName'] = 'StockScan'
with p.open('wb') as f:
    plistlib.dump(data, f)
# La prueba predeterminada del contador no corresponde a esta aplicación.
p = Path('test/widget_test.dart')
if p.exists() and 'Counter increments smoke test' in p.read_text():
    p.unlink()
