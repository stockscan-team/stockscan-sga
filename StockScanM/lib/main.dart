import 'package:flutter/material.dart';
import 'package:flutter_localizations/flutter_localizations.dart';
import 'pantallas/acceso.dart';
import 'tema.dart';
import 'componentes/marco_adaptable.dart';

void main() => runApp(const AplicacionStockScan());

class AplicacionStockScan extends StatelessWidget {
  const AplicacionStockScan({super.key});
  @override
  Widget build(BuildContext context) => MaterialApp(
    title: 'StockScan', debugShowCheckedModeBanner: false,
    builder: (context, child) => MarcoAdaptable(child: child ?? const SizedBox.shrink()),
    theme: temaStockScan(), locale: const Locale('es'),
    localizationsDelegates: GlobalMaterialLocalizations.delegates,
    supportedLocales: const [Locale('es')],
    home: const PantallaAcceso(),
  );
}
