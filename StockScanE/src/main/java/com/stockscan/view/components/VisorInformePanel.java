package com.stockscan.view.components;

import com.stockscan.service.filtros.InformeInventarioFiltrado;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Window;
import java.io.InputStream;
import java.io.Serial;
import java.sql.Connection;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import net.sf.jasperreports.engine.JRDataSource;
import net.sf.jasperreports.engine.JREmptyDataSource;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.swing.JRViewer;

/**
 * Componente Swing reutilizable para cargar y visualizar informes JasperReports
 * mediante {@link JRViewer} sin bloquear el hilo de interfaz (EDT).
 *
 * <p>Las plantillas ({@code .jasper} o {@code .jrxml}) se cargan siempre desde
 * el classpath mediante {@link Class#getResourceAsStream(String)}, evitando
 * rutas absolutas locales.</p>
 *
 * @author Ángel Luis Sánchez
 */
public class VisorInformePanel extends BasePanel {

    @Serial
    private static final long serialVersionUID = 1L;

    /** Etiqueta que muestra el estado de carga o el error de generación. */
    private final JLabel estadoLabel;
    /** Visor del informe instalado en el panel. */
    private JRViewer visorActual;
    /** Tarea activa que genera el informe en segundo plano. */
    private SwingWorker<JasperPrint, Void> tareaActual;

    /**
     * Crea un visor de informes vacío listo para cargar un {@link JasperPrint}
     * o una plantilla desde el classpath.
     */
    public VisorInformePanel() {
        super();
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(900, 620));

        estadoLabel = new JLabel("Sin informe cargado", SwingConstants.CENTER);
        estadoLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        estadoLabel.setForeground(new Color(0x1B, 0x4F, 0x72));
        add(estadoLabel, BorderLayout.CENTER);
    }

    /**
     * Carga y muestra de forma asíncrona un informe ubicado en el classpath
     * utilizando una fuente de datos {@link JRDataSource}.
     *
     * @param rutaRecurso ruta en el classpath (por ejemplo,
     *                    {@code /com/stockscan/reports/inventario.jasper})
     * @param parametros  mapa de parámetros para el informe (puede ser {@code null})
     * @param dataSource  fuente de datos; si es {@code null} se usa {@link JREmptyDataSource}
     */
    public void cargarInformeDesdeRecurso(
            String rutaRecurso,
            Map<String, Object> parametros,
            JRDataSource dataSource) {
        Objects.requireNonNull(rutaRecurso, "La ruta del recurso no puede ser null.");
        Map<String, Object> paramsCopia = copiarParametros(parametros);
        JRDataSource fuente = dataSource != null ? dataSource : new JREmptyDataSource();

        ejecutarEnSegundoPlano(() -> rellenarDesdeRecurso(rutaRecurso, paramsCopia, fuente, null));
    }

    /**
     * Carga y muestra de forma asíncrona un informe ubicado en el classpath
     * utilizando una conexión JDBC activa.
     *
     * @param rutaRecurso ruta en el classpath (por ejemplo,
     *                    {@code /com/stockscan/reports/inventario.jasper})
     * @param parametros  mapa de parámetros para el informe (puede ser {@code null})
     * @param conexion    conexión JDBC abierta (no puede ser {@code null})
     */
    public void cargarInformeDesdeRecurso(
            String rutaRecurso,
            Map<String, Object> parametros,
            Connection conexion) {
        Objects.requireNonNull(rutaRecurso, "La ruta del recurso no puede ser null.");
        Objects.requireNonNull(conexion, "La conexión JDBC no puede ser null.");
        Map<String, Object> paramsCopia = copiarParametros(parametros);

        ejecutarEnSegundoPlano(() -> rellenarDesdeRecurso(rutaRecurso, paramsCopia, null, conexion));
    }

    /**
     * Muestra directamente un {@link JasperPrint} ya generado.
     *
     * @param jasperPrint informe relleno listo para visualizar (no puede ser {@code null})
     */
    public void mostrarJasperPrint(JasperPrint jasperPrint) {
        Objects.requireNonNull(jasperPrint, "El JasperPrint no puede ser null.");
        Runnable actualizar = () -> mostrarResultado(jasperPrint);
        if (SwingUtilities.isEventDispatchThread()) {
            actualizar.run();
        } else {
            SwingUtilities.invokeLater(actualizar);
        }
    }

    /**
     * Abre un diálogo modal con el visor de informes cargando la plantilla desde
     * el classpath en segundo plano.
     *
     * @param padre       componente padre para centrar el diálogo
     * @param titulo      título de la ventana del visor
     * @param rutaRecurso ruta del informe en el classpath
     * @param parametros  parámetros del informe (puede ser {@code null})
     * @param dataSource  fuente de datos (puede ser {@code null})
     * @return instancia del diálogo creado y visible
     */
    public static JDialog abrirEnDialogo(
            Component padre,
            String titulo,
            String rutaRecurso,
            Map<String, Object> parametros,
            JRDataSource dataSource) {
        Window ventanaPadre = padre != null ? SwingUtilities.getWindowAncestor(padre) : null;
        JDialog dialogo = new JDialog(ventanaPadre, titulo, JDialog.ModalityType.APPLICATION_MODAL);
        VisorInformePanel visor = new VisorInformePanel();

        dialogo.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialogo.getContentPane().setLayout(new BorderLayout());
        dialogo.getContentPane().add(visor, BorderLayout.CENTER);
        dialogo.pack();
        dialogo.setLocationRelativeTo(padre);

        visor.cargarInformeDesdeRecurso(rutaRecurso, parametros, dataSource);
        dialogo.setVisible(true);
        return dialogo;
    }

    /**
     * Abre un flujo de lectura del recurso desde el classpath mediante
     * {@link Class#getResourceAsStream(String)}.
     *
     * @param rutaRecurso ruta del recurso en el classpath
     * @return flujo abierto listo para su lectura
     * @throws IllegalArgumentException si la ruta está vacía o el recurso no existe
     */
    public static InputStream abrirRecursoInforme(String rutaRecurso) {
        if (rutaRecurso == null || rutaRecurso.isBlank()) {
            throw new IllegalArgumentException("La ruta del recurso de informe no puede estar vacía.");
        }
        String rutaNormalizada = rutaRecurso.startsWith("/") ? rutaRecurso : "/" + rutaRecurso;
        InputStream flujo = VisorInformePanel.class.getResourceAsStream(rutaNormalizada);
        if (flujo == null) {
            throw new IllegalArgumentException(
                    "No se encontró el recurso del informe en el classpath: " + rutaNormalizada
            );
        }
        return flujo;
    }

    private JasperPrint rellenarDesdeRecurso(
            String rutaRecurso,
            Map<String, Object> parametros,
            JRDataSource dataSource,
            Connection conexion) throws Exception {
        try (InputStream flujo = abrirRecursoInforme(rutaRecurso)) {
            if (rutaRecurso.toLowerCase().endsWith(".jrxml")) {
                JasperReport compilado = JasperCompileManager.compileReport(flujo);
                return rellenarInforme(compilado, parametros, dataSource, conexion);
            }
            return rellenarFlujoCompilado(flujo, parametros, dataSource, conexion);
        }
    }

    private JasperPrint rellenarInforme(
            JasperReport reporte,
            Map<String, Object> parametros,
            JRDataSource dataSource,
            Connection conexion) throws JRException {
        if (conexion != null) {
            return JasperFillManager.fillReport(reporte, parametros, conexion);
        }
        return JasperFillManager.fillReport(reporte, parametros, dataSource);
    }

    private JasperPrint rellenarFlujoCompilado(
            InputStream flujo,
            Map<String, Object> parametros,
            JRDataSource dataSource,
            Connection conexion) throws JRException {
        if (conexion != null) {
            return JasperFillManager.fillReport(flujo, parametros, conexion);
        }
        return JasperFillManager.fillReport(flujo, parametros, dataSource);
    }

    private void ejecutarEnSegundoPlano(CargaInforme tarea) {
        if (tareaActual != null && !tareaActual.isDone()) {
            tareaActual.cancel(true);
        }
        mostrarEstado("Generando informe...", new Color(0x1B, 0x4F, 0x72));

        tareaActual = new SwingWorker<>() {
            @Override
            protected JasperPrint doInBackground() throws Exception {
                return tarea.ejecutar();
            }

            @Override
            protected void done() {
                if (isCancelled()) {
                    return;
                }
                try {
                    mostrarResultado(get());
                } catch (Exception ex) {
                    Throwable causa = ex.getCause() != null ? ex.getCause() : ex;
                    mostrarEstado(
                            "No se pudo cargar el informe: " + causa.getMessage(),
                            new Color(0xE7, 0x4C, 0x3C)
                    );
                }
            }
        };
        tareaActual.execute();
    }
    
    private void mostrarResultado(JasperPrint informe) {
        if (informe.getPages().isEmpty()) {
            mostrarEstado(InformeInventarioFiltrado.AVISO_SIN_RESULTADOS,
                    new Color(0x1B, 0x4F, 0x72));
        } else {
            instalarVisor(new JRViewer(informe));
        }
    }
    
    private void instalarVisor(JRViewer nuevoVisor) {
        removeAll();
        visorActual = nuevoVisor;
        add(visorActual, BorderLayout.CENTER);
        revalidate();
        repaint();
    }

    private void mostrarEstado(String mensaje, Color color) {
        removeAll();
        visorActual = null;
        estadoLabel.setText(mensaje);
        estadoLabel.setForeground(color);
        add(estadoLabel, BorderLayout.CENTER);
        revalidate();
        repaint();
    }

    private static Map<String, Object> copiarParametros(Map<String, Object> parametros) {
        return parametros != null ? new HashMap<>(parametros) : new HashMap<>();
    }

    @FunctionalInterface
    private interface CargaInforme {
        JasperPrint ejecutar() throws Exception;
    }
}
