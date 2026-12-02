import 'package:flutter/material.dart';
import '../theme.dart';

class Tarjeta extends StatelessWidget {
  final Widget child;
  final Color color;
  const Tarjeta({super.key, required this.child, this.color = Colors.white});
  @override
  Widget build(BuildContext context) => Container(
    padding: const EdgeInsets.all(18),
    decoration: BoxDecoration(color: color, borderRadius: BorderRadius.circular(20),
      border: Border.all(color: color == Colors.white ? borde : color)),
    child: child,
  );
}

class Etiqueta extends StatelessWidget {
  final String label;
  final Color color;
  const Etiqueta(this.label, {super.key, this.color = azul});
  @override
  Widget build(BuildContext context) => Container(
    padding: const EdgeInsets.symmetric(horizontal: 10, vertical: 5),
    decoration: BoxDecoration(color: color.withAlpha(22),
        borderRadius: BorderRadius.circular(8)),
    child: Text(label, style: TextStyle(color: color, fontSize: 12,
        fontWeight: FontWeight.w700)),
  );
}

class TituloSeccion extends StatelessWidget {
  final String title;
  const TituloSeccion(this.title, {super.key});
  @override
  Widget build(BuildContext context) => Padding(
    padding: const EdgeInsets.only(top: 24, bottom: 12),
    child: Text(title, style: const TextStyle(fontSize: 19,
        fontWeight: FontWeight.w800, color: texto)),
  );
}

void aviso(BuildContext context, String mensaje) {
  ScaffoldMessenger.of(context).showSnackBar(SnackBar(content: Text(mensaje)));
}

class AvisoLocal extends StatelessWidget {
  const AvisoLocal({super.key});
  @override
  Widget build(BuildContext context) => const Padding(
    padding: EdgeInsets.fromLTRB(20, 8, 20, 8),
    child: Text('Vista previa · Los cambios duran hasta cerrar esta sesión.',
      style: TextStyle(color: gris, fontSize: 12)),
  );
}
