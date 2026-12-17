package com.stockscan.service;

import com.stockscan.service.plantillas.PlantillasInforme;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.HashMap;
import java.util.Map;
import javax.swing.SwingUtilities;
import net.sf.jasperreports.engine.*;

/**
 *
 * @author Álvaro López De San Román
 */
public class ServicioInformeInventario {
    /**
     * @param plantilla flujo de la plantilla: un .jasper compilado o un .jrxml
     * @param parametros parámetros del informe; null equivale a mapa vacío
     * @param datos fuente de datos no nula, de uso exclusivo durante la llamada
     * @return informe generado; puede tener cero páginas si no hay registros
     * @throws JRException si falla la carga, la compilación o el rellenado
     */
    public JasperPrint generar(InputStream plantilla, Map<String, Object> parametros,
            JRDataSource datos) throws JRException {
        if (plantilla == null) {
            throw new IllegalArgumentException("No se ha encontrado la plantilla del informe.");
        }
        comprobar(datos);
        JasperReport informe;
        try {
            informe = PlantillasInforme.cargar(plantilla);
        } catch (IOException error) {
            throw new UncheckedIOException("No se ha podido leer la plantilla.", error);
        }
        return rellenar(informe, parametros, datos);
    }

    /**
     * @param plantilla plantilla ya cargada, normalmente desde un .jasper
     * @param parametros parámetros del informe; null equivale a mapa vacío
     * @param datos fuente de datos no nula, de uso exclusivo durante la llamada
     * @return informe generado; puede tener cero páginas si no hay registros
     * @throws JRException si falla el rellenado
     */
    public JasperPrint generarCompilado(JasperReport plantilla, Map<String, Object> parametros,
            JRDataSource datos) throws JRException {
        if (plantilla == null) {
            throw new IllegalArgumentException("No se ha encontrado la plantilla del informe.");
        }
        comprobar(datos);
        return rellenar(plantilla, parametros, datos);
    }

    private static void comprobar(JRDataSource datos) {
        if (datos == null) {
            throw new IllegalArgumentException("La fuente de datos no puede ser nula.");
        }
        if (SwingUtilities.isEventDispatchThread()) {
            throw new IllegalStateException("El informe debe generarse en un hilo secundario.");
        }
    }

    private static JasperPrint rellenar(JasperReport informe,
            Map<String, Object> parametros, JRDataSource datos) throws JRException {
        Map<String, Object> copia = parametros == null
                ? new HashMap<>() : new HashMap<>(parametros);
        return JasperFillManager.fillReport(informe, copia, datos);
    }
}
