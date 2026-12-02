import 'package:flutter/material.dart';
import 'package:flutter_localizations/flutter_localizations.dart';
import 'screens/login.dart';
import 'theme.dart';

void main() => runApp(const StockScanApp());

class StockScanApp extends StatelessWidget {
  const StockScanApp({super.key});
  @override
  Widget build(BuildContext context) => MaterialApp(
    title: 'StockScan', debugShowCheckedModeBanner: false,
    theme: temaStockScan(), locale: const Locale('es'),
    localizationsDelegates: GlobalMaterialLocalizations.delegates,
    supportedLocales: const [Locale('es')],
    home: const LoginScreen(),
  );
}
