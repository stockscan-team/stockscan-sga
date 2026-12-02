import 'package:flutter/material.dart';
import '../modelos/sesion.dart';
import '../tema.dart';
import '../componentes/comunes.dart';

// Permite buscar productos y consultar sus cantidades por ubicación.
class PantallaInventario extends StatefulWidget {
  final Sesion sesion;
  const PantallaInventario({super.key, required this.sesion});
  @override
  State<PantallaInventario> createState() => _PantallaInventarioState();
}

class _PantallaInventarioState extends State<PantallaInventario> {
  String filtro = 'Todos', busqueda = '';

  @override
  Widget build(BuildContext context) {
    final productos = widget.sesion.productos;
    final visibles = productos.where((p) {
      final categoria = filtro == 'Todos' || (filtro == 'Stock bajo' ? p.bajo : p.categoria == filtro);
      final consulta = '${p.nombre} ${p.codigo} ${p.existencias.keys.join(' ')}'.toLowerCase();
      return categoria && consulta.contains(busqueda.toLowerCase().trim());
    }).toList();
    return ListView(padding: const EdgeInsets.all(20), children: [
      const Text('Todo en su sitio.', style: TextStyle(fontSize: 28,
        fontWeight: FontWeight.w800, color: azulOscuro)),
      const SizedBox(height: 8),
      const Text('Consulta productos y localiza sus existencias.', style: TextStyle(color: gris)),
      const SizedBox(height: 24),
      TextField(onChanged: (v) => setState(() => busqueda = v),
        decoration: const InputDecoration(hintText: 'Buscar producto, código o ubicación',
          prefixIcon: Icon(Icons.search))),
      const SizedBox(height: 12),
      SingleChildScrollView(scrollDirection: Axis.horizontal, child: Row(children:
        ['Todos', 'Stock bajo', 'Ferretería', 'Electrónica', 'EPI', 'Consumibles', 'Embalaje'].map((f) => Padding(
          padding: const EdgeInsets.only(right: 8), child: ChoiceChip(label: Text(f),
            selected: filtro == f, onSelected: (_) => setState(() => filtro = f)))).toList())),
      const SizedBox(height: 18),
      Wrap(spacing: 8, runSpacing: 8, children: [
        Etiqueta('${productos.where((p) => p.total > 0 && !p.bajo).length} en stock', color: verde),
        Etiqueta('${productos.where((p) => p.bajo).length} bajo', color: const Color(0xFF996000)),
        Etiqueta('${productos.where((p) => p.total == 0).length} agotado', color: rojo),
      ]),
      TituloSeccion('Inventario · ${visibles.length}'),
      if (visibles.isEmpty) const Tarjeta(child: Text('No hay productos con esa búsqueda.')),
      ...visibles.map((p) => Padding(padding: const EdgeInsets.only(bottom: 12),
        child: InkWell(borderRadius: BorderRadius.circular(20), onTap: () => detalle(p),
          child: Tarjeta(child: Column(crossAxisAlignment: CrossAxisAlignment.start, children: [
            Row(children: [const Icon(Icons.inventory_2_outlined, color: azul),
              const SizedBox(width: 10), Expanded(child: Text(p.codigo,
                style: const TextStyle(fontFamily: 'monospace', color: gris, fontSize: 12))),
              Icon(Icons.chevron_right, color: gris.withAlpha(160))]),
            const SizedBox(height: 12),
            Text(p.nombre, style: const TextStyle(fontSize: 17, fontWeight: FontWeight.w700)),
            const SizedBox(height: 8),
            Text(p.existencias.keys.join(' · '), style: const TextStyle(color: gris, fontSize: 12)),
            const SizedBox(height: 14),
            Row(children: [Expanded(child: LinearProgressIndicator(
              value: (p.total / p.maximo).clamp(0, 1).toDouble(), minHeight: 6,
              borderRadius: BorderRadius.circular(8), backgroundColor: borde,
              color: p.total == 0 ? rojo : p.bajo ? naranja : verde)),
              const SizedBox(width: 14), Text('${p.total}/${p.maximo}',
                style: const TextStyle(fontWeight: FontWeight.w700))]),
            const SizedBox(height: 12),
            Etiqueta(p.total == 0 ? 'Sin stock' : p.bajo ? 'Stock bajo' : 'En stock',
              color: p.total == 0 ? rojo : p.bajo ? const Color(0xFF996000) : verde),
          ]))),
      )),
    ]);
  }

  void detalle(Producto p) => showModalBottomSheet<void>(context: context,
    isScrollControlled: true, showDragHandle: true, builder: (context) => SafeArea(
      child: SingleChildScrollView(padding: const EdgeInsets.all(24),
        child: Column(mainAxisSize: MainAxisSize.min, crossAxisAlignment: CrossAxisAlignment.start,
          children: [Text(p.nombre, style: const TextStyle(fontSize: 24, fontWeight: FontWeight.bold)),
            const SizedBox(height: 8), Text('${p.codigo} · ${p.categoria}'),
            const TituloSeccion('Existencias por ubicación'),
            ...p.existencias.entries.map((e) => ListTile(contentPadding: EdgeInsets.zero,
              leading: const Icon(Icons.location_on_outlined), title: Text(e.key),
              trailing: Text('${e.value} uds.'))),
            const SizedBox(height: 16), Text('Capacidad de referencia: ${p.maximo} unidades.'),
          ]))));
}
