import 'package:flutter/material.dart';

// Colores comunes a todas las pantallas.
const azul = Color(0xFF1B4F72);
const azulOscuro = Color(0xFF123A57);
const naranja = Color(0xFFF39C12);
const fondo = Color(0xFFF5F7FA);
const borde = Color(0xFFE2E8F0);
const texto = Color(0xFF172B3A);
const gris = Color(0xFF617382);
const verde = Color(0xFF168567);
const rojo = Color(0xFFBA384B);

ThemeData temaStockScan() {
  return ThemeData(
    useMaterial3: true,
    colorScheme: ColorScheme.fromSeed(seedColor: azul, primary: azul,
        secondary: naranja, surface: Colors.white),
    scaffoldBackgroundColor: fondo,
    appBarTheme: const AppBarTheme(backgroundColor: fondo,
        foregroundColor: texto, elevation: 0, scrolledUnderElevation: 0),
    inputDecorationTheme: InputDecorationTheme(
      filled: true, fillColor: Colors.white,
      contentPadding: const EdgeInsets.symmetric(horizontal: 16, vertical: 17),
      border: OutlineInputBorder(borderRadius: BorderRadius.circular(14),
          borderSide: const BorderSide(color: borde)),
      enabledBorder: OutlineInputBorder(borderRadius: BorderRadius.circular(14),
          borderSide: const BorderSide(color: borde)),
    ),
    filledButtonTheme: FilledButtonThemeData(style: FilledButton.styleFrom(
      minimumSize: const Size(48, 52),
      shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(14)),
      textStyle: const TextStyle(fontSize: 16, fontWeight: FontWeight.w700),
    )),
    navigationBarTheme: NavigationBarThemeData(
      backgroundColor: Colors.white, indicatorColor: azul.withAlpha(25),
      labelTextStyle: WidgetStateProperty.all(const TextStyle(fontSize: 12)),
    ),
  );
}
