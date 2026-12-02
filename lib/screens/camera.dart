import 'package:flutter/material.dart';
import 'package:mobile_scanner/mobile_scanner.dart';

// La cámara se abre solo al pulsar Escanear y se libera al salir.
class CameraScreen extends StatefulWidget {
  const CameraScreen({super.key});
  @override
  State<CameraScreen> createState() => _CameraScreenState();
}

class _CameraScreenState extends State<CameraScreen> {
  bool recibido = false;
  @override
  Widget build(BuildContext context) => Scaffold(
    backgroundColor: Colors.black,
    appBar: AppBar(title: const Text('Escanear código')),
    body: Stack(children: [
      MobileScanner(onDetect: (captura) {
        if (recibido) return;
        for (final codigo in captura.barcodes) {
          final valor = codigo.rawValue;
          if (valor != null && valor.trim().isNotEmpty) {
            recibido = true;
            Navigator.pop(context, valor.trim());
            return;
          }
        }
      }, errorBuilder: (context, error) => Center(child: Padding(
        padding: const EdgeInsets.all(28), child: Column(mainAxisSize: MainAxisSize.min,
        children: [const Icon(Icons.no_photography_outlined, color: Colors.white, size: 48),
          const SizedBox(height: 20),
          const Text('No se pudo abrir la cámara. Revisa el permiso en los ajustes del teléfono o introduce el código manualmente.',
            textAlign: TextAlign.center, style: TextStyle(color: Colors.white)),
          const SizedBox(height: 16),
          FilledButton(onPressed: () => Navigator.pop(context), child: const Text('Volver'))])))),
      const IgnorePointer(child: Align(alignment: Alignment.bottomCenter,
        child: SafeArea(child: Padding(padding: EdgeInsets.all(24),
          child: Text('Acerca el código de barras o QR a la cámara.',
            textAlign: TextAlign.center, style: TextStyle(color: Colors.white,
              backgroundColor: Colors.black54)))))),
    ]),
  );
}
