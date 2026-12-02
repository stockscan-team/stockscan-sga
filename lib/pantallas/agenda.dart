import 'dart:async';
import 'package:flutter/material.dart';
import '../modelos/sesion.dart';
import '../tema.dart';
import '../componentes/comunes.dart';

// Muestra las tareas y calcula el tiempo de la jornada actual.
class PantallaAgenda extends StatefulWidget {
  final Sesion sesion;
  const PantallaAgenda({super.key, required this.sesion});
  @override
  State<PantallaAgenda> createState() => _PantallaAgendaState();
}

class _PantallaAgendaState extends State<PantallaAgenda> {
  DateTime dia = DateUtils.dateOnly(DateTime.now());
  late final Timer reloj;
  final tareas = ['Revisar el muelle de entrada', 'Preparar el pedido ORD-2024-089',
    'Comprobar las ubicaciones de stock bajo'];
  @override
  void initState() {
    super.initState();
    // Se calcula el tiempo con la hora de entrada, no contando ticks.
    reloj = Timer.periodic(const Duration(seconds: 1), (_) { if (mounted) setState(() {}); });
  }
  @override
  void dispose() { reloj.cancel(); super.dispose(); }

  @override
  Widget build(BuildContext context) {
    final clave = '${dia.year}-${dia.month}-${dia.day}';
    final hechas = widget.sesion.tareas.putIfAbsent(clave, () => <int>{});
    final tiempo = widget.sesion.tiempo;
    final duracion = '${tiempo.inHours.toString().padLeft(2, '0')}:'
      '${(tiempo.inMinutes % 60).toString().padLeft(2, '0')}:'
      '${(tiempo.inSeconds % 60).toString().padLeft(2, '0')}';
    final hoy = DateUtils.isSameDay(dia, DateTime.now());
    return ListView(padding: const EdgeInsets.all(20), children: [
      const Text('Tu jornada, organizada.', style: TextStyle(fontSize: 28,
        fontWeight: FontWeight.w800, color: azulOscuro)),
      const SizedBox(height: 18),
      Row(children: [IconButton(tooltip: 'Día anterior',
        onPressed: () => setState(() => dia = dia.subtract(const Duration(days: 1))),
        icon: const Icon(Icons.chevron_left)),
        Expanded(child: TextButton(onPressed: () async {
          final elegido = await showDatePicker(context: context, initialDate: dia,
            firstDate: DateTime(2000), lastDate: DateTime(2100));
          if (mounted && elegido != null) setState(() => dia = elegido);
        }, child: Text(MaterialLocalizations.of(context).formatMediumDate(dia)))),
        IconButton(tooltip: 'Día siguiente',
          onPressed: () => setState(() => dia = dia.add(const Duration(days: 1))),
          icon: const Icon(Icons.chevron_right))]),
      const SizedBox(height: 12),
      if (hoy) ...[
        Tarjeta(color: azulOscuro, child: Column(crossAxisAlignment: CrossAxisAlignment.start, children: [
          const Text('JORNADA DE HOY', style: TextStyle(color: Colors.white70, letterSpacing: 1.8)),
          const SizedBox(height: 12),
          Text(widget.sesion.entrada == null ? 'Fuera de turno' : 'En turno',
            style: const TextStyle(color: Colors.white, fontSize: 23, fontWeight: FontWeight.bold)),
          const SizedBox(height: 22),
          Text(duracion, style: const TextStyle(color: Colors.white, fontSize: 38,
            fontWeight: FontWeight.w700, fontFamily: 'monospace')),
          const Text('Tiempo acumulado en esta sesión', style: TextStyle(color: Colors.white70)),
          const SizedBox(height: 22),
          SizedBox(width: double.infinity, child: FilledButton(
            style: FilledButton.styleFrom(backgroundColor: Colors.white, foregroundColor: azulOscuro),
            onPressed: () => setState(widget.sesion.fichar),
            child: Text(widget.sesion.entrada == null ? 'Fichar entrada' : 'Fichar salida'))),
        ])),
        TituloSeccion('Tareas · ${hechas.length}/${tareas.length}'),
        for (int i = 0; i < tareas.length; i++) Padding(
          padding: const EdgeInsets.only(bottom: 10), child: Tarjeta(
            child: CheckboxListTile(contentPadding: EdgeInsets.zero, value: hechas.contains(i),
              title: Text(tareas[i]), controlAffinity: ListTileControlAffinity.leading,
              onChanged: (v) => setState(() { v == true ? hechas.add(i) : hechas.remove(i); })))),
      ] else const Tarjeta(child: Text('No hay turnos asignados para este día.')),
      const SizedBox(height: 18),
      const Text('Los fichajes y las tareas se muestran de forma local; no son registros de asistencia enviados a la empresa.',
        style: TextStyle(color: gris, fontSize: 12)),
    ]);
  }
}
