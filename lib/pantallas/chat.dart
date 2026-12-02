import 'package:flutter/material.dart';
import '../modelos/sesion.dart';
import '../tema.dart';
import '../componentes/comunes.dart';

// Conserva los mensajes de la sesión y permite adjuntar referencias.
class PantallaChat extends StatefulWidget {
  final Sesion sesion;
  const PantallaChat({super.key, required this.sesion});
  @override
  State<PantallaChat> createState() => _PantallaChatState();
}

class _PantallaChatState extends State<PantallaChat> {
  final textoMensaje = TextEditingController();
  final scroll = ScrollController();
  String? enlace;
  @override
  void dispose() { textoMensaje.dispose(); scroll.dispose(); super.dispose(); }

  void enviar() {
    final contenido = textoMensaje.text.trim();
    if (contenido.isEmpty && enlace == null) return;
    setState(() {
      widget.sesion.mensajes.add(Mensaje(contenido, enlace));
      textoMensaje.clear(); enlace = null;
    });
    WidgetsBinding.instance.addPostFrameCallback((_) {
      if (mounted && scroll.hasClients) scroll.animateTo(scroll.position.maxScrollExtent,
        duration: const Duration(milliseconds: 220), curve: Curves.easeOut);
    });
  }

  Future<void> adjuntar() async {
    final valor = await showModalBottomSheet<String>(context: context,
      showDragHandle: true, isScrollControlled: true, builder: (context) => SafeArea(
        child: SizedBox(height: MediaQuery.sizeOf(context).height * 0.6,
          child: ListView(padding: const EdgeInsets.all(20), children: [
            const TituloSeccion('Enlazar producto o ubicación'),
            ...widget.sesion.productos.map((p) => ListTile(
              leading: const Icon(Icons.inventory_2_outlined), title: Text(p.nombre),
              subtitle: Text(p.codigo), onTap: () => Navigator.pop(context, p.codigo))),
            ...widget.sesion.ubicaciones.map((u) => ListTile(
              leading: const Icon(Icons.location_on_outlined), title: Text(u),
              onTap: () => Navigator.pop(context, u))),
          ]))));
    if (mounted && valor != null) setState(() => enlace = valor);
  }

  @override
  Widget build(BuildContext context) => Column(children: [
    const ListTile(leading: CircleAvatar(child: Icon(Icons.forum_outlined)),
      title: Text('Almacén Central', style: TextStyle(fontWeight: FontWeight.bold)),
      subtitle: Text('Mensajes locales · Sin envío al equipo')),
    Expanded(child: widget.sesion.mensajes.isEmpty
      ? const Center(child: Padding(padding: EdgeInsets.all(28),
          child: Text('Todavía no hay mensajes. Puedes redactar uno y adjuntar una referencia.',
            textAlign: TextAlign.center, style: TextStyle(color: gris))))
      : ListView.builder(controller: scroll, padding: const EdgeInsets.all(20),
        itemCount: widget.sesion.mensajes.length, itemBuilder: (context, index) {
          final mensaje = widget.sesion.mensajes[index];
          return Align(alignment: Alignment.centerRight, child: Container(
            constraints: BoxConstraints(maxWidth: MediaQuery.sizeOf(context).width * 0.8),
            margin: const EdgeInsets.only(bottom: 12), padding: const EdgeInsets.all(16),
            decoration: const BoxDecoration(color: azul, borderRadius: BorderRadius.only(
              topLeft: Radius.circular(18), topRight: Radius.circular(18),
              bottomLeft: Radius.circular(18), bottomRight: Radius.circular(4))),
            child: Column(crossAxisAlignment: CrossAxisAlignment.end, children: [
              if (mensaje.texto.isNotEmpty) Text(mensaje.texto, style: const TextStyle(color: Colors.white)),
              if (mensaje.enlace != null) Padding(padding: const EdgeInsets.only(top: 8),
                child: Text('↗ ${mensaje.enlace}', style: const TextStyle(color: Colors.white,
                  fontWeight: FontWeight.bold))),
              const SizedBox(height: 8),
              Text('${mensaje.fecha.hour.toString().padLeft(2, '0')}:${mensaje.fecha.minute.toString().padLeft(2, '0')} · Solo local',
                style: const TextStyle(color: Colors.white70, fontSize: 11)),
            ]),
          ));
        })),
    if (enlace != null) Padding(padding: const EdgeInsets.symmetric(horizontal: 20),
      child: InputChip(label: Text(enlace!), onDeleted: () => setState(() => enlace = null))),
    Container(color: Colors.white, padding: const EdgeInsets.all(12), child: Row(children: [
      IconButton(tooltip: 'Adjuntar referencia', onPressed: adjuntar, icon: const Icon(Icons.add_link)),
      Expanded(child: TextField(controller: textoMensaje, minLines: 1, maxLines: 4,
        maxLength: 2000, decoration: const InputDecoration(hintText: 'Escribe un mensaje…', counterText: ''),
        textInputAction: TextInputAction.send, onSubmitted: (_) => enviar())),
      IconButton.filled(tooltip: 'Añadir mensaje local', onPressed: enviar,
        icon: const Icon(Icons.send_outlined)),
    ])),
  ]);
}
