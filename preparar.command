#!/bin/bash
set -euo pipefail
cd "$(dirname "$0")"
# Crea las carpetas nativas sin sustituir el código Dart de la aplicación.
flutter create --platforms=android,ios --org com.stockscan --project-name stockscan_movil --no-pub .
python3 tools/configurar_permisos.py
flutter pub get
flutter analyze --no-fatal-infos
flutter test
