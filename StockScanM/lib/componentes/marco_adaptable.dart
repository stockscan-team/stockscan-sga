import 'package:flutter/material.dart';
import '../tema.dart';

// En móvil se usa todo el ancho. En escritorio se limita para facilitar la lectura.
class MarcoAdaptable extends StatelessWidget {
  final Widget child;

  const MarcoAdaptable({super.key, required this.child});

  @override
  Widget build(BuildContext context) {
    return ColoredBox(
      color: borde,
      child: Align(
        alignment: Alignment.topCenter,
        child: ConstrainedBox(
          constraints: const BoxConstraints(maxWidth: 720),
          child: child,
        ),
      ),
    );
  }
}
