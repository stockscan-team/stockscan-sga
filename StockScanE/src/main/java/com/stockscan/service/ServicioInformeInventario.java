package com.stockscan.service;

import java.io.InputStream;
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
     * @param plantilla flujo JRXML abierto
     * @param parametros parámetros del informe; null equivale a mapa vacío
     * @param datos fuente de datos no nula, de uso exclusivo durante la llamada
     * @return informe generado; puede tener cero páginas si no hay registros
     * @throws JRException si falla la compilación o el rellenado
     */
    public JasperPrint generar(InputStream plantilla, Map<String, Object> parametros,
            JRDataSource datos) throws JRException {
        if (plantilla == null) {
            throw new IllegalArgumentException("No se ha encontrado la plantilla del informe.");
        }
        if (datos == null) {
            throw new IllegalArgumentException("La fuente de datos no puede ser nula.");
        }
        if (SwingUtilities.isEventDispatchThread()) {
            throw new IllegalStateException("El informe debe generarse en un hilo secundario.");
        }
        Map<String, Object> copia = parametros == null
                ? new HashMap<>() : new HashMap<>(parametros);
        JasperReport informe = JasperCompileManager.compileReport(plantilla);
        return JasperFillManager.fillReport(informe, copia, datos);
    }
}
