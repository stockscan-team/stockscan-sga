import 'package:flutter_test/flutter_test.dart';
import 'package:stockscan_movil/modelos/sesion.dart';

void main() {
  test('Un traspaso conserva el total y reparte las existencias', () {
    final s = Sesion();
    final error = s.mover('Traspaso', 'PRD-0041', 'PAS-02-EST-04', 'PAS-01-EST-03', 25);
    expect(error, isNull);
    expect(s.buscar('PRD-0041')!.total, 340);
    expect(s.buscar('PRD-0041')!.existencias['PAS-01-EST-03'], 25);
    expect(s.buscar('PRD-0041')!.existencias['PAS-02-EST-04'], 315);
    expect(s.movimientos.length, 1);
  });
  test('Una salida sin existencias no cambia los datos', () {
    final s = Sesion();
    expect(s.mover('Salida', 'PRD-0087', 'PAS-01-EST-02', '', 9), isNotNull);
    expect(s.buscar('PRD-0087')!.total, 8);
    expect(s.movimientos, isEmpty);
  });
  test('No se aceptan cantidades, destinos ni operaciones inválidas', () {
    final s = Sesion();
    expect(s.mover('Entrada', 'PRD-0041', '', 'PAS-01-EST-03', 0), isNotNull);
    expect(s.mover('Entrada', 'PRD-0041', '', 'PAS-01-EST-03', 61), isNotNull);
    expect(s.mover('Entrada', 'PRD-0041', '', 'DESCONOCIDO', 1), isNotNull);
    expect(s.mover('Traspaso', 'PRD-0041', 'PAS-02-EST-04', 'PAS-02-EST-04', 1), isNotNull);
    expect(s.mover('Borrar', 'PRD-0041', '', '', 1), isNotNull);
    expect(s.buscar('PRD-0041')!.total, 340);
    expect(s.movimientos, isEmpty);
  });
  test('Las sesiones no comparten sus cambios', () {
    final primera = Sesion();
    primera.mover('Entrada', 'PRD-0087', '', 'PAS-01-EST-02', 2);
    expect(primera.buscar('PRD-0087')!.total, 10);
    expect(Sesion().buscar('PRD-0087')!.total, 8);
  });
}
