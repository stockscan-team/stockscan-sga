import 'package:flutter/material.dart';
import 'package:flutter_localizations/flutter_localizations.dart';
import 'pantallas/principal.dart';
import 'pantallas/acceso.dart';
import 'tema.dart';
import 'componentes/marco_adaptable.dart';

// Entrada para revisar la interfaz mientras se prepara la autenticación.
void main() => runApp(const VistaPreviaStockScan());

class VistaPreviaStockScan extends StatelessWidget {
  const VistaPreviaStockScan({super.key});
  @override
  Widget build(BuildContext context) => MaterialApp(
    title: 'StockScan', debugShowCheckedModeBanner: false,
    builder: (context, child) => MarcoAdaptable(child: child ?? const SizedBox.shrink()),
    theme: temaStockScan(), locale: const Locale('es'),
    localizationsDelegates: GlobalMaterialLocalizations.delegates,
    supportedLocales: const [Locale('es')],
    home: Builder(builder: (context) => PantallaAcceso(abrirVistaPrevia: () =>
      Navigator.push(context, MaterialPageRoute<void>(builder: (_) => const PantallaPrincipal())))),
  );
}
