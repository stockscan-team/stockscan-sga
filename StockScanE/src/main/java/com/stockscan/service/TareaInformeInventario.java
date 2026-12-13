package com.stockscan.service;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.Callable;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import javax.swing.SwingWorker;
import net.sf.jasperreports.engine.JRDataSource;
import net.sf.jasperreports.engine.JasperPrint;

/**
 * @author Álvaro López De San Román
 */
public class TareaInformeInventario extends SwingWorker<JasperPrint, Void> {
    public interface Receptor {
        void completado(JasperPrint informe);
        void fallido(Throwable error);
        void cancelado();
    }

    private final Callable<InputStream> abrirPlantilla;
    private final Map<String, Object> parametros;
    private final JRDataSource datos;
    private final Receptor receptor;

    public TareaInformeInventario(Callable<InputStream> abrirPlantilla,
            Map<String, Object> parametros, JRDataSource datos, Receptor receptor) {
        this.abrirPlantilla = Objects.requireNonNull(abrirPlantilla);
        this.datos = Objects.requireNonNull(datos);
        this.receptor = Objects.requireNonNull(receptor);
        this.parametros = parametros == null ? new HashMap<>() : new HashMap<>(parametros);
    }

    protected JasperPrint doInBackground() throws Exception {
        try (InputStream plantilla = abrirPlantilla.call()) {
            return new ServicioInformeInventario().generar(plantilla, parametros, datos);
        }
    }

    protected void done() {
        JasperPrint informe;
        try {
            informe = get();
        } catch (CancellationException ex) {
            receptor.cancelado();
            return;
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            receptor.fallido(ex);
            return;
        } catch (ExecutionException ex) {
            receptor.fallido(ex.getCause());
            return;
        }
        receptor.completado(informe);
    }
}
