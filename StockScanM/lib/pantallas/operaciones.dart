import 'package:flutter/material.dart';
import '../modelos/sesion.dart';
import '../tema.dart';
import '../componentes/comunes.dart';
import 'camara.dart';

class PantallaOperaciones extends StatelessWidget {
  final Sesion sesion;
  const PantallaOperaciones({super.key, required this.sesion});
  @override
  Widget build(BuildContext context) => ListView(padding: const EdgeInsets.all(20), children: [
    const Text('Cada movimiento cuenta.', style: TextStyle(fontSize: 28,
      fontWeight: FontWeight.w800, color: azulOscuro)),
    const SizedBox(height: 8),
    const Text('Elige la operación y sigue los pasos.', style: TextStyle(color: gris)),
    const SizedBox(height: 24),
    for (final tipo in ['Entrada', 'Salida', 'Traspaso']) Padding(
      padding: const EdgeInsets.only(bottom: 14), child: Tarjeta(child: ListTile(
        contentPadding: EdgeInsets.zero,
        leading: Icon(tipo == 'Entrada' ? Icons.add_box_outlined : tipo == 'Salida'
          ? Icons.outbox_outlined : Icons.swap_horiz, color: azul, size: 32),
        title: Text(tipo, style: const TextStyle(fontWeight: FontWeight.bold, fontSize: 18)),
        subtitle: Text(tipo == 'Entrada' ? 'Recibir productos en una ubicación'
          : tipo == 'Salida' ? 'Recoger los productos del pedido' : 'Mover unidades entre estanterías'),
        trailing: const Icon(Icons.arrow_forward),
        onTap: () => Navigator.push(context, MaterialPageRoute<void>(builder: (_) =>
          tipo == 'Salida' ? PantallaRecogida(sesion: sesion)
            : PantallaMovimiento(sesion: sesion, tipo: tipo))),
      ))),
    const Tarjeta(child: Row(crossAxisAlignment: CrossAxisAlignment.start, children: [
      Icon(Icons.info_outline, color: azul), SizedBox(width: 12),
      Expanded(child: Text('Puedes usar la cámara o escribir el código de la ubicación y del producto.')),
    ])),
  ]);
}

// Reutiliza el mismo recorrido para validar entradas, salidas y traspasos.
class PantallaMovimiento extends StatefulWidget {
  final Sesion sesion;
  final String tipo;
  final String? productoEsperado, ubicacionEsperada;
  final int? cantidadPedido;
  const PantallaMovimiento({super.key, required this.sesion, required this.tipo,
    this.productoEsperado, this.ubicacionEsperada, this.cantidadPedido});
  @override
  State<PantallaMovimiento> createState() => _PantallaMovimientoState();
}

class _PantallaMovimientoState extends State<PantallaMovimiento> {
  int paso = 0;
  String origen = '', destino = '', codigo = '';
  final entrada = TextEditingController();
  final cantidad = TextEditingController(text: '1');
  String? error;
  bool guardando = false;

  List<String> get pasos => widget.tipo == 'Traspaso'
    ? ['Origen', 'Producto', 'Destino', 'Confirmar']
    : ['Ubicación', 'Producto', 'Confirmar'];

  @override
  void initState() {
    super.initState();
    cantidad.text = '${widget.cantidadPedido ?? 1}';
  }
  @override
  void dispose() {
    entrada.dispose(); cantidad.dispose(); super.dispose();
  }

  void continuar() {
    final valor = entrada.text.trim().toUpperCase();
    String? fallo;
    if (paso == 1) {
      if (widget.sesion.buscar(valor) == null) fallo = 'Producto desconocido.';
      if (widget.productoEsperado != null && valor != widget.productoEsperado) {
        fallo = 'Este pedido requiere ${widget.productoEsperado}.';
      }
    } else {
      if (!widget.sesion.ubicaciones.contains(valor)) fallo = 'Ubicación desconocida.';
      if (paso == 0 && widget.ubicacionEsperada != null && valor != widget.ubicacionEsperada) {
        fallo = 'Estantería incorrecta. Se esperaba ${widget.ubicacionEsperada}.';
      }
      if (paso == 2 && valor == origen) fallo = 'El destino debe ser distinto del origen.';
    }
    setState(() {
      error = fallo;
      if (fallo != null) return;
      if (paso == 1) { codigo = valor; }
      else if (widget.tipo == 'Entrada' || paso == 2) { destino = valor; }
      else { origen = valor; }
      paso++;
      entrada.clear();
    });
  }

  Future<void> escanear() async {
    final valor = await Navigator.push<String>(context,
      MaterialPageRoute<String>(builder: (_) => const PantallaCamara()));
    if (!mounted || valor == null) return;
    entrada.text = valor;
    continuar();
  }

  void confirmar() {
    if (guardando) return;
    final unidades = int.tryParse(cantidad.text.trim());
    if (unidades == null) { setState(() => error = 'Introduce una cantidad entera.'); return; }
    guardando = true;
    final fallo = widget.sesion.mover(widget.tipo, codigo, origen, destino, unidades);
    if (fallo != null) {
      setState(() { error = fallo; guardando = false; });
      return;
    }
    aviso(context, '${widget.tipo} aplicada en la vista previa. No se ha enviado al almacén.');
    Navigator.pop(context, true);
  }

  @override
  Widget build(BuildContext context) {
    final ultimo = paso == pasos.length - 1;
    final producto = widget.sesion.buscar(codigo);
    return Scaffold(appBar: AppBar(title: Text('${widget.tipo} de stock')),
      body: ListView(padding: const EdgeInsets.all(20), children: [
        Text('PASO ${paso + 1} DE ${pasos.length}', style: const TextStyle(
          color: gris, fontWeight: FontWeight.w700, letterSpacing: 1.5, fontSize: 12)),
        const SizedBox(height: 12),
        LinearProgressIndicator(value: (paso + 1) / pasos.length,
          minHeight: 5, borderRadius: BorderRadius.circular(9)),
        TituloSeccion(pasos[paso]),
        if (error != null) Padding(padding: const EdgeInsets.only(bottom: 16),
          child: Text(error!, style: const TextStyle(color: rojo, fontWeight: FontWeight.bold))),
        if (!ultimo) ...[
          Tarjeta(color: azulOscuro, child: Column(children: [
            const SizedBox(height: 16),
            const Icon(Icons.qr_code_scanner, size: 100, color: Colors.white),
            const SizedBox(height: 20),
            Text(paso == 1 ? 'Escanea el producto' : 'Escanea la estantería',
              style: const TextStyle(fontSize: 19, color: Colors.white, fontWeight: FontWeight.bold)),
            const SizedBox(height: 18),
            FilledButton.icon(style: FilledButton.styleFrom(backgroundColor: Colors.white,
              foregroundColor: azulOscuro), onPressed: escanear,
              icon: const Icon(Icons.camera_alt_outlined), label: const Text('Abrir cámara')),
          ])),
          const TituloSeccion('Introducir manualmente'),
          TextField(controller: entrada, textCapitalization: TextCapitalization.characters,
            onSubmitted: (_) => continuar(), decoration: InputDecoration(
              labelText: paso == 1 ? 'Código del producto' : 'Código de ubicación',
              hintText: paso == 1 ? 'PRD-0041' : 'PAS-02-EST-04')),
          const SizedBox(height: 16),
          FilledButton(onPressed: continuar, child: const Text('Continuar')),
          const SizedBox(height: 18),
          ExpansionTile(title: const Text('Consultar códigos disponibles'),
            children: (paso == 1 ? widget.sesion.productos.map((p) => p.codigo).toList()
              : widget.sesion.ubicaciones).map((v) => ListTile(title: Text(v),
                onTap: () { entrada.text = v; })).toList()),
        ] else ...[
          Tarjeta(child: Column(crossAxisAlignment: CrossAxisAlignment.start, children: [
            Text(producto!.nombre, style: const TextStyle(fontSize: 22, fontWeight: FontWeight.bold)),
            const SizedBox(height: 10), Text(codigo, style: const TextStyle(color: gris)),
            const Divider(height: 32),
            if (origen.isNotEmpty) Text('Origen: $origen'),
            if (destino.isNotEmpty) Text('Destino: $destino'),
            const SizedBox(height: 10), Text('Existencias totales: ${producto.total} unidades'),
          ])),
          const TituloSeccion('Cantidad'),
          TextField(controller: cantidad, readOnly: widget.cantidadPedido != null,
            keyboardType: TextInputType.number,
            decoration: const InputDecoration(labelText: 'Unidades', suffixText: 'uds.')),
          const SizedBox(height: 24),
          FilledButton(onPressed: guardando ? null : confirmar,
            child: Text('Confirmar ${widget.tipo.toLowerCase()}')),
          const SizedBox(height: 12),
          const Text('Esta operación solo cambia los datos de esta sesión local.',
            style: TextStyle(color: gris, fontSize: 12)),
        ],
        if (paso > 0) TextButton(onPressed: () => setState(() {
          paso--; error = null; entrada.clear();
        }), child: const Text('Volver al paso anterior')),
      ]),
    );
  }
}

class PantallaRecogida extends StatefulWidget {
  final Sesion sesion;
  const PantallaRecogida({super.key, required this.sesion});
  @override
  State<PantallaRecogida> createState() => _PantallaRecogidaState();
}

class _PantallaRecogidaState extends State<PantallaRecogida> {
  final pedido = {'PRD-0041': 50, 'PRD-0156': 10, 'PRD-0201': 20};
  final ubicacionesPedido = {'PRD-0041': 'PAS-02-EST-04',
    'PRD-0156': 'PAS-01-EST-05', 'PRD-0201': 'PAS-04-EST-02'};
  @override
  Widget build(BuildContext context) => Scaffold(
    appBar: AppBar(title: const Text('Lista de picking')),
    body: ListView(padding: const EdgeInsets.all(20), children: [
      const Etiqueta('ORD-2024-089'),
      const SizedBox(height: 20),
      Text('${widget.sesion.recogidos.length} de ${pedido.length} recogidos',
        style: const TextStyle(fontSize: 25, fontWeight: FontWeight.bold)),
      const SizedBox(height: 20),
      for (final item in pedido.entries) Padding(padding: const EdgeInsets.only(bottom: 12),
        child: Tarjeta(child: Column(crossAxisAlignment: CrossAxisAlignment.start, children: [
          Text(widget.sesion.buscar(item.key)!.nombre,
            style: const TextStyle(fontSize: 18, fontWeight: FontWeight.bold)),
          const SizedBox(height: 8), Text('${ubicacionesPedido[item.key]} · ${item.value} unidades'),
          const SizedBox(height: 14),
          if (widget.sesion.recogidos.contains(item.key)) const Etiqueta('Recogido', color: verde)
          else FilledButton(onPressed: () async {
            final ok = await Navigator.push<bool>(context, MaterialPageRoute<bool>(builder: (_) =>
              PantallaMovimiento(sesion: widget.sesion, tipo: 'Salida', productoEsperado: item.key,
                ubicacionEsperada: ubicacionesPedido[item.key], cantidadPedido: item.value)));
            if (!mounted || ok != true) return;
            setState(() => widget.sesion.recogidos.add(item.key));
          }, child: const Text('Verificar y recoger')),
        ]))),
    ]),
  );
}
