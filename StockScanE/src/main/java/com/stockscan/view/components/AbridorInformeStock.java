package com.stockscan.view.components;

import com.stockscan.service.filtros.FiltrosInventario;
import com.stockscan.service.filtros.RegistroInventario;
import com.stockscan.service.graficos.InformeStockReposicion;
import java.awt.Component;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.view.JasperViewer;

/**
 * Abre el «Informe de stock y reposición» en una ventana de JasperViewer.
 *
 * <p>Se llama desde el EDT, por ejemplo al pulsar un botón. Valida los
 * filtros y comprueba que haya resultados antes de empezar; genera el
 * informe en un {@link SwingWorker} y abre el visor en el EDT con
 * {@code JasperViewer.viewReport(jasperPrint, false)}, de modo que cerrar el
 * visor no cierra la aplicación. Desde la barra del visor se puede imprimir
 * y guardar en PDF.</p>
 *
 * @author Ángel Luis Sánchez
 */
public class AbridorInformeStock {

    /** Muestra el informe generado. Se llama siempre en el EDT. */
    @FunctionalInterface
    public interface Visor {
        /**
         * Muestra el informe.
         *
         * @param informe informe generado, con al menos una página
         */
        void mostrar(JasperPrint informe);
    }

    /** Muestra los avisos al usuario. Se llama siempre en el EDT. */
    public interface Avisos {
        /**
         * Avisa de que ningún producto cumple los filtros.
         *
         * @param mensaje texto del aviso
         */
        void sinResultados(String mensaje);

        /**
         * Muestra un error de validación o de generación.
         *
         * @param mensaje texto del error
         */
        void error(String mensaje);
    }

    private final InformeStockReposicion informe;
    private final Visor visor;
    private final Avisos avisos;

    /**
     * Crea el abridor con JasperViewer y diálogos centrados en {@code padre}.
     *
     * @param padre componente sobre el que se centran los avisos; puede ser null
     */
    public AbridorInformeStock(Component padre) {
        this(new InformeStockReposicion(),
                jasperPrint -> JasperViewer.viewReport(jasperPrint, false),
                avisosConDialogo(padre));
    }

    /**
     * Crea el abridor con sus dependencias.
     *
     * @param informe servicio que prepara y genera el informe
     * @param visor   muestra el informe generado
     * @param avisos  muestra los avisos
     */
    public AbridorInformeStock(InformeStockReposicion informe, Visor visor,
            Avisos avisos) {
        this.informe = Objects.requireNonNull(informe, "Falta el informe.");
        this.visor = Objects.requireNonNull(visor, "Falta el visor.");
        this.avisos = Objects.requireNonNull(avisos, "Faltan los avisos.");
    }

    /**
     * Genera el informe en segundo plano y lo abre en el visor.
     *
     * @param registros   registros del inventario
     * @param filtros     filtros seleccionados en la interfaz
     * @param generadoPor usuario que pide el informe
     * @param alTerminar  se ejecuta en el EDT al terminar, haya informe o no;
     *                    sirve para volver a habilitar el botón (puede ser null)
     * @return la tarea en marcha, o {@code null} si no se ha iniciado porque
     *         los filtros no son válidos o no hay resultados
     * @throws IllegalStateException si no se llama desde el EDT
     */
    public SwingWorker<JasperPrint, Void> abrir(
            Collection<RegistroInventario> registros,
            FiltrosInventario filtros, String generadoPor,
            Runnable alTerminar) {
        if (!SwingUtilities.isEventDispatchThread()) {
            throw new IllegalStateException(
                    "El informe se debe pedir desde el hilo de la interfaz.");
        }

        Runnable fin = alTerminar == null ? () -> { } : alTerminar;
        InformeStockReposicion.Preparacion preparacion;

        try {
            // Copia los registros para que la tarea no vea cambios posteriores.
            preparacion = informe.preparar(
                    List.copyOf(registros), filtros, generadoPor);
        } catch (IllegalArgumentException | NullPointerException ex) {
            avisos.error(ex.getMessage());
            fin.run();
            return null;
        }

        if (preparacion.sinResultados()) {
            avisos.sinResultados(InformeStockReposicion.AVISO_SIN_RESULTADOS);
            fin.run();
            return null;
        }

        SwingWorker<JasperPrint, Void> tarea = new SwingWorker<>() {
            @Override
            protected JasperPrint doInBackground() throws Exception {
                return informe.generar(preparacion);
            }

            @Override
            protected void done() {
                try {
                    JasperPrint generado = get();

                    if (generado.getPages().isEmpty()) {
                        avisos.sinResultados(
                                InformeStockReposicion.AVISO_SIN_RESULTADOS);
                    } else {
                        visor.mostrar(generado);
                    }
                } catch (CancellationException ex) {
                    // Cancelada por el usuario: no se muestra nada.
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    avisos.error("Se ha interrumpido la generación del informe.");
                } catch (ExecutionException ex) {
                    Throwable causa = ex.getCause() == null ? ex : ex.getCause();
                    avisos.error("No se pudo generar el informe: "
                            + causa.getMessage());
                } finally {
                    fin.run();
                }
            }
        };

        tarea.execute();
        return tarea;
    }

    private static Avisos avisosConDialogo(Component padre) {
        return new Avisos() {
            @Override
            public void sinResultados(String mensaje) {
                JOptionPane.showMessageDialog(padre, mensaje,
                        "Informe de stock y reposición",
                        JOptionPane.INFORMATION_MESSAGE);
            }

            @Override
            public void error(String mensaje) {
                JOptionPane.showMessageDialog(padre, mensaje,
                        "Informe de stock y reposición",
                        JOptionPane.ERROR_MESSAGE);
            }
        };
    }
}
