import 'package:flutter/material.dart';
import 'package:flutter_localizations/flutter_localizations.dart';
import 'screens/home.dart';
import 'screens/login.dart';
import 'theme.dart';

// Entrada para revisar la interfaz mientras se prepara la autenticación.
void main() => runApp(const VistaPreviaApp());

class VistaPreviaApp extends StatelessWidget {
  const VistaPreviaApp({super.key});
  @override
  Widget build(BuildContext context) => MaterialApp(
    title: 'StockScan', debugShowCheckedModeBanner: false,
    theme: temaStockScan(), locale: const Locale('es'),
    localizationsDelegates: GlobalMaterialLocalizations.delegates,
    supportedLocales: const [Locale('es')],
    home: Builder(builder: (context) => LoginScreen(abrirVistaPrevia: () =>
      Navigator.push(context, MaterialPageRoute<void>(builder: (_) => const HomeScreen())))),
  );
}
