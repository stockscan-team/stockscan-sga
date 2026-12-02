import 'package:flutter/material.dart';
import '../modelos/sesion.dart';
import '../tema.dart';
import '../componentes/comunes.dart';
import 'agenda.dart';
import 'chat.dart';
import 'operaciones.dart';
import 'inventario.dart';

// Mantiene los datos de la sesión y la navegación entre las cuatro secciones.
class PantallaPrincipal extends StatefulWidget {
  const PantallaPrincipal({super.key});
  @override
  State<PantallaPrincipal> createState() => _PantallaPrincipalState();
}

class _PantallaPrincipalState extends State<PantallaPrincipal> {
  final sesion = Sesion();
  int pagina = 0;
  @override
  Widget build(BuildContext context) {
    final pantallas = [PantallaInventario(sesion: sesion), PantallaOperaciones(sesion: sesion),
      PantallaChat(sesion: sesion), PantallaAgenda(sesion: sesion)];
    return Scaffold(
      appBar: AppBar(title: const Text('StockScan', style: TextStyle(fontWeight: FontWeight.w800)),
        actions: [IconButton(tooltip: 'Estado y movimientos locales', icon: const Icon(Icons.cloud_off_outlined),
          onPressed: () => Navigator.push(context, MaterialPageRoute<void>(builder: (_) => PantallaEstado(sesion: sesion)))),
          IconButton(tooltip: 'Cerrar vista previa', icon: const Icon(Icons.logout), onPressed: () async {
            final salir = await showDialog<bool>(context: context, builder: (context) => AlertDialog(
              title: const Text('¿Cerrar esta sesión?'),
              content: const Text('Se perderán los movimientos, mensajes y fichajes locales.'),
              actions: [TextButton(onPressed: () => Navigator.pop(context, false), child: const Text('Cancelar')),
                FilledButton(onPressed: () => Navigator.pop(context, true), child: const Text('Salir'))]));
            if (context.mounted && salir == true) Navigator.pop(context);
          })]),
      body: SafeArea(child: Column(children: [const AvisoLocal(), Expanded(child: pantallas[pagina])])),
      bottomNavigationBar: NavigationBar(selectedIndex: pagina,
        onDestinationSelected: (index) => setState(() => pagina = index),
        destinations: const [
          NavigationDestination(icon: Icon(Icons.inventory_2_outlined), label: 'Stock'),
          NavigationDestination(icon: Icon(Icons.qr_code_scanner), label: 'Escanear'),
          NavigationDestination(icon: Icon(Icons.chat_bubble_outline), label: 'Chat'),
          NavigationDestination(icon: Icon(Icons.calendar_today_outlined), label: 'Agenda'),
        ]),
    );
  }
}

class PantallaEstado extends StatelessWidget {
  final Sesion sesion;
  const PantallaEstado({super.key, required this.sesion});
  @override
  Widget build(BuildContext context) => Scaffold(
    appBar: AppBar(title: const Text('Estado de la aplicación')),
    body: ListView(padding: const EdgeInsets.all(20), children: [
      const Tarjeta(child: Column(crossAxisAlignment: CrossAxisAlignment.start, children: [
        Icon(Icons.cloud_off_outlined, size: 40, color: azul), SizedBox(height: 16),
        Text('Sin servicio conectado', style: TextStyle(fontSize: 23, fontWeight: FontWeight.bold)),
        SizedBox(height: 10),
        Text('Esta versión no comprueba la conexión a Internet ni sincroniza datos. Los movimientos se conservan solo mientras esta sesión está abierta.'),
      ])),
      TituloSeccion('Movimientos locales · ${sesion.movimientos.length}'),
      if (sesion.movimientos.isEmpty) const Text('Todavía no has realizado movimientos.'),
      ...sesion.movimientos.map((m) => Padding(padding: const EdgeInsets.only(bottom: 10),
        child: Tarjeta(child: Column(crossAxisAlignment: CrossAxisAlignment.start, children: [
          Etiqueta(m.tipo), const SizedBox(height: 8),
          Text('${m.codigo} · ${m.cantidad} uds.', style: const TextStyle(fontWeight: FontWeight.bold)),
          const SizedBox(height: 6), Text([m.origen, m.destino].where((s) => s.isNotEmpty).join(' → ')),
          const SizedBox(height: 6), const Text('No enviado', style: TextStyle(color: gris)),
        ])))),
    ]),
  );
}
