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

## Subirlo al repositorio del equipo: opción sencilla

1. Abre tu copia del repositorio y comprueba que no hay cambios pendientes:

```bash
cd "$HOME/Documents/StockScan-Git/stockscan-sga"
git status
```

2. Con la copia limpia, crea una rama desde la versión actual del equipo:

```bash
git fetch origin
git switch -c alvaro/stockscan-movil-interfaz origin/main
```

3. Copia con Finder la carpeta del proyecto descomprimido dentro de `stockscan-sga` y llámala `StockScanM`. Si ya existe esa carpeta, no la sustituyas: compara primero ambas versiones. No copies una carpeta `.git` ni las carpetas generadas `build` y `.dart_tool`.

4. Abre `StockScanM` en Android Studio y ejecuta `bash preparar.command`. Revisa la aplicación en el emulador. Cuando las comprobaciones terminen correctamente:

```bash
git add StockScanM
git diff --cached --stat
git commit -m "Añade aplicación Flutter de StockScan para operarios"
git push -u origin alvaro/stockscan-movil-interfaz
```

5. Abre en GitHub una pull request hacia `main`. La aplicación estará en la rama hasta que el equipo la revise y fusione.

Título: **Añade interfaz Flutter de StockScan para operarios**.

Descripción:

> Incorpora acceso, inventario, escaneo, picking, traspaso, chat y agenda. Las operaciones se mantienen en memoria. El acceso real y los servicios compartidos quedan pendientes de integración. Incluye documentación y comprobaciones del formulario y de los movimientos.

Esta opción crea un commit de incorporación en el repositorio del equipo. El bundle conserva aparte los commits de preparación; copiar la carpeta no importa ese historial. No se ha realizado ninguna subida automática a GitHub.
