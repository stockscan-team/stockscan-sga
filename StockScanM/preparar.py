"""Prepara las plataformas de Flutter y comprueba el proyecto."""
from pathlib import Path
import os
import shutil
import subprocess
import sys

raiz = Path(__file__).resolve().parent
os.chdir(raiz)
flutter = shutil.which('flutter')
if flutter is None:
    sys.exit('No se encuentra Flutter. Añade su carpeta bin al PATH y vuelve a intentarlo.')


def ejecutar(argumentos):
    # En Windows Flutter se ejecuta mediante flutter.bat.
    subprocess.run(argumentos, check=True, shell=os.name == 'nt')


try:
    ejecutar([flutter, 'create', '--platforms=android,ios,web,macos,windows,linux',
              '--org', 'com.stockscan', '--project-name', 'stockscan_movil', '--no-pub', '.'])
    ejecutar([sys.executable, 'tools/configurar_permisos.py'])
    ejecutar([flutter, 'pub', 'get'])
    ejecutar([flutter, 'analyze', '--no-fatal-infos'])
    ejecutar([flutter, 'test'])
except subprocess.CalledProcessError as error:
    sys.exit(f'La preparación se ha detenido en un comando. Revisa el error anterior (código {error.returncode}).')
