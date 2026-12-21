import 'package:flutter/material.dart';
import '../tema.dart';
import '../componentes/comunes.dart';

// Valida los campos del formulario antes de solicitar el acceso.
class PantallaAcceso extends StatefulWidget {
  final VoidCallback? abrirVistaPrevia;
  const PantallaAcceso({super.key, this.abrirVistaPrevia});
  @override
  State<PantallaAcceso> createState() => _PantallaAccesoState();
}

class _PantallaAccesoState extends State<PantallaAcceso> {
  final formulario = GlobalKey<FormState>();
  final correo = TextEditingController();
  final clave = TextEditingController();
  bool ocultar = true;

  @override
  void dispose() {
    correo.dispose();
    clave.dispose();
    super.dispose();
  }

  void entrar() {
    if (!formulario.currentState!.validate()) return;
    // La validación de cuentas se conectará cuando exista el servicio de acceso.
    aviso(context, 'El servicio de acceso aún no está conectado.');
  }

  @override
  Widget build(BuildContext context) => Scaffold(
    body: SafeArea(child: Center(child: SingleChildScrollView(
      padding: const EdgeInsets.all(28),
      child: ConstrainedBox(constraints: const BoxConstraints(maxWidth: 440),
        child: Form(key: formulario, child: Column(
          crossAxisAlignment: CrossAxisAlignment.stretch, children: [
          Center(child: Container(width: 76, height: 76,
            decoration: BoxDecoration(color: azulOscuro,
              borderRadius: BorderRadius.circular(24)),
            child: const Icon(Icons.inventory_2_outlined, color: Colors.white, size: 38))),
          const SizedBox(height: 22),
          const Text('StockScan', textAlign: TextAlign.center,
            style: TextStyle(fontSize: 34, fontWeight: FontWeight.w800, color: azulOscuro)),
          const Text('Tu almacén, contigo.', textAlign: TextAlign.center,
            style: TextStyle(color: gris, fontSize: 16)),
          const SizedBox(height: 42),
          const Text('Bienvenido de nuevo', style: TextStyle(fontSize: 24,
            fontWeight: FontWeight.w700, color: texto)),
          const SizedBox(height: 8),
          const Text('Accede con tu cuenta de operario.', style: TextStyle(color: gris)),
          const SizedBox(height: 24),
          TextFormField(controller: correo, keyboardType: TextInputType.emailAddress,
            textInputAction: TextInputAction.next, autofillHints: const [AutofillHints.username],
            decoration: const InputDecoration(labelText: 'Correo electrónico',
              prefixIcon: Icon(Icons.alternate_email)),
            validator: (value) => RegExp(r'^[^\s@]+@[^\s@]+\.[^\s@]+$').hasMatch(value!.trim())
                ? null : 'Introduce un correo válido.'),
          const SizedBox(height: 16),
          TextFormField(controller: clave, obscureText: ocultar,
            enableSuggestions: false, autocorrect: false,
            autofillHints: const [AutofillHints.password],
            onFieldSubmitted: (_) => entrar(),
            decoration: InputDecoration(labelText: 'Contraseña',
              prefixIcon: const Icon(Icons.lock_outline),
              suffixIcon: IconButton(tooltip: ocultar ? 'Mostrar contraseña' : 'Ocultar contraseña',
                onPressed: () => setState(() => ocultar = !ocultar),
                icon: Icon(ocultar ? Icons.visibility_outlined : Icons.visibility_off_outlined))),
            validator: (value) => value == null || value.isEmpty ? 'Introduce tu contraseña.' : null),
          Align(alignment: Alignment.centerRight, child: TextButton(
            onPressed: () => aviso(context, 'Contacta con el responsable del almacén para recuperar el acceso.'),
            child: const Text('¿Olvidaste tu contraseña?'))),
          const SizedBox(height: 10),
          FilledButton(onPressed: entrar, child: const Text('Iniciar sesión')),
          // Esta entrada solo está disponible al ejecutar main_vista_previa.dart.
          if (widget.abrirVistaPrevia != null) ...[
            const SizedBox(height: 16),
            OutlinedButton(onPressed: widget.abrirVistaPrevia,
              child: const Text('Ver interfaz sin iniciar sesión')),
          ],
          const SizedBox(height: 32),
          const Text('STOCKSCAN · OPERARIOS', textAlign: TextAlign.center,
            style: TextStyle(color: gris, fontSize: 11, letterSpacing: 2)),
        ])),
      ),
    ))),
  );
}
