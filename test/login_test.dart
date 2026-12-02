import 'package:flutter/material.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:stockscan_movil/main.dart';

void main() {
  testWidgets('El login exige campos válidos y no concede acceso sin servicio', (tester) async {
    await tester.pumpWidget(const AplicacionStockScan());
    await tester.ensureVisible(find.text('Iniciar sesión'));
    await tester.tap(find.text('Iniciar sesión'));
    await tester.pump();
    expect(find.text('Introduce un correo válido.'), findsOneWidget);
    expect(find.text('Introduce tu contraseña.'), findsOneWidget);
    await tester.enterText(find.byType(TextFormField).at(0), 'operario@example.com');
    await tester.enterText(find.byType(TextFormField).at(1), 'clave-ejemplo');
    await tester.ensureVisible(find.text('Iniciar sesión'));
    await tester.tap(find.text('Iniciar sesión'));
    await tester.pump();
    expect(find.text('El servicio de acceso aún no está conectado.'), findsOneWidget);
    expect(find.text('Ver interfaz sin iniciar sesión'), findsNothing);
  });
}
