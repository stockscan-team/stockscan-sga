# Guardar la aplicación en GitHub

La entrega incluye un archivo `StockScan_Movil_historial.bundle` con commits locales reales, creados durante la preparación. No están atribuidos a un compañero: el autor técnico utilizado es StockScan. No se han inventado fechas de trabajo.

## Recuperar el proyecto y sus commits

Desde la carpeta que contiene el bundle, utiliza un destino que no exista:

```bash
git clone StockScan_Movil_historial.bundle "$HOME/Desktop/stockscan_movil_interfaz"
cd "$HOME/Desktop/stockscan_movil_interfaz"
git log --oneline
bash preparar.command
```

## Incorporarlo al repositorio del equipo conservando los commits

Estos comandos incorporan el historial como una subcarpeta a una nueva rama del repositorio del equipo. No sustituyen StockScanE ni la documentación existente.

Primero, en el checkout del repositorio:

```bash
cd "$HOME/Documents/StockScan-Git/stockscan-sga"
git status
```

Si hay cambios sin guardar, no continúes hasta guardarlos en su rama. Si está limpio:

```bash
git fetch origin
git switch -c alvaro/stockscan-movil-interfaz origin/main
git subtree add --prefix=StockScanM "$HOME/Desktop/stockscan_movil_interfaz" alvaro/interfaz-movil
git diff --stat origin/main
git log --oneline -6
```

La carpeta `StockScanM` debe estar libre. Si ya existe, revisa su contenido antes de integrar; no la borres. Revisa y ejecuta el proyecto desde esa carpeta.

Después de comprobarlo:

```bash
git push -u origin alvaro/stockscan-movil-interfaz
```

Abre una pull request hacia main para que el equipo revise la interfaz. No uses `--force`.

Título sugerido: `Añade interfaz Flutter de StockScan para operarios`.

Descripción sugerida:

> Incorpora el formulario de acceso y las pantallas de stock, escaneo, picking, traspaso, chat y agenda a partir del diseño móvil. La versión trabaja en memoria, sin SQLite ni servicios remotos. El acceso real y la sincronización quedan pendientes. Incluye una entrada separada para revisar la interfaz y pruebas que deben ejecutarse con Flutter antes de fusionar.
