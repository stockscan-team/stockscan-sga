// Datos de la interfaz. No se guardan ni se envían a un servidor.
class Producto {
  final String codigo, nombre, categoria;
  final int maximo;
  final Map<String, int> existencias;
  Producto(this.codigo, this.nombre, this.categoria, this.maximo, this.existencias);
  int get total => existencias.values.fold(0, (a, b) => a + b);
  bool get bajo => total > 0 && total / maximo < 0.2;
}

class Movimiento {
  final String tipo, codigo, origen, destino;
  final int cantidad;
  final DateTime fecha = DateTime.now();
  Movimiento(this.tipo, this.codigo, this.origen, this.destino, this.cantidad);
}

class Mensaje {
  final String texto;
  final String? enlace;
  final DateTime fecha = DateTime.now();
  Mensaje(this.texto, this.enlace);
}

class Sesion {
  final ubicaciones = ['PAS-01-EST-02', 'PAS-01-EST-03', 'PAS-01-EST-05',
    'PAS-02-EST-04', 'PAS-03-EST-01', 'PAS-04-EST-02'];
  final productos = [
    Producto('PRD-0041', 'Tornillo M8 inox. 25mm', 'Ferretería', 400, {'PAS-02-EST-04': 340}),
    Producto('PRD-0087', 'Cable UTP Cat6 305m', 'Electrónica', 60, {'PAS-01-EST-02': 8}),
    Producto('PRD-0123', 'Guante nitrilo talla M', 'EPI', 200, {'PAS-03-EST-01': 0}),
    Producto('PRD-0156', 'Cinta embalaje 48mm', 'Consumibles', 120, {'PAS-01-EST-05': 62}),
    Producto('PRD-0201', 'Caja cartón 40×30×25', 'Embalaje', 500, {'PAS-04-EST-02': 187}),
  ];
  final movimientos = <Movimiento>[];
  final mensajes = <Mensaje>[];
  final tareas = <String, Set<int>>{};
  final recogidos = <String>{};
  DateTime? entrada;
  Duration acumulado = Duration.zero;

  Producto? buscar(String codigo) {
    for (final producto in productos) {
      if (producto.codigo == codigo.trim().toUpperCase()) return producto;
    }
    return null;
  }

  // Se validan todos los datos antes de cambiar las cantidades.
  String? mover(String tipo, String codigo, String origen, String destino, int cantidad) {
    final producto = buscar(codigo);
    if (!['Entrada', 'Salida', 'Traspaso'].contains(tipo)) return 'Operación no válida.';
    if (producto == null) return 'El producto no existe.';
    if (cantidad <= 0 || cantidad > 1000000) return 'Introduce entre 1 y 1.000.000 unidades.';
    if (tipo != 'Entrada' && !ubicaciones.contains(origen)) return 'Origen no válido.';
    if (tipo != 'Salida' && !ubicaciones.contains(destino)) return 'Destino no válido.';
    if (tipo == 'Traspaso' && origen == destino) return 'El destino debe ser distinto del origen.';
    if (tipo != 'Entrada' && (producto.existencias[origen] ?? 0) < cantidad) {
      return 'No hay suficientes unidades en esa ubicación.';
    }
    if (tipo == 'Entrada' && producto.total + cantidad > producto.maximo) {
      return 'Se supera el máximo del producto: ${producto.maximo} unidades.';
    }
    if (tipo != 'Entrada') {
      producto.existencias[origen] = producto.existencias[origen]! - cantidad;
    }
    if (tipo != 'Salida') {
      producto.existencias[destino] = (producto.existencias[destino] ?? 0) + cantidad;
    }
    movimientos.insert(0, Movimiento(tipo, codigo, origen, destino, cantidad));
    return null;
  }

  Duration get tiempo => acumulado + (entrada == null ? Duration.zero : DateTime.now().difference(entrada!));
  void fichar() {
    if (entrada == null) {
      entrada = DateTime.now();
    } else {
      acumulado += DateTime.now().difference(entrada!);
      entrada = null;
    }
  }
}
