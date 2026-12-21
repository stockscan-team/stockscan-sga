package com.stockscan.service.pdf;

import com.stockscan.service.filtros.EstadoStock;
import com.stockscan.service.filtros.FiltrosInventario;
import com.stockscan.service.filtros.RegistroInventario;
import com.stockscan.service.graficos.EjemploInformeStockReposicion;
import com.stockscan.service.graficos.InformeStockReposicion;
import java.awt.FlowLayout;
import java.io.File;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutionException;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;

/**
 * Ventana de prueba: exporta a PDF el informe de stock con los datos, el
 * filtro y el destino elegidos, y muestra el resultado o el error.
 *
 * @author Carmen Monge Montes
 */
public class PruebaExportacionPdf extends JFrame {

    private final Map<String, List<RegistroInventario>> datos = new LinkedHashMap<>();
    private final Map<String, FiltrosInventario> filtros = new LinkedHashMap<>();
    private final JButton exportar = new JButton("Exportar PDF");

    public PruebaExportacionPdf() {
        super("StockScan · Verificación de la exportación a PDF");

        cargarDatos();
        cargarFiltros();

        JComboBox<String> listaDatos = new JComboBox<>(datos.keySet().toArray(new String[0]));
        JComboBox<String> listaFiltros = new JComboBox<>(filtros.keySet().toArray(new String[0]));

        exportar.addActionListener(e -> elegirDestino(
                datos.get((String) listaDatos.getSelectedItem()),
                filtros.get((String) listaFiltros.getSelectedItem())));

        setLayout(new FlowLayout());
        add(listaDatos);
        add(listaFiltros);
        add(exportar);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);
    }

    private void cargarDatos() {
        datos.put("A: 8 productos", EjemploInformeStockReposicion.datosPrueba());
        datos.put("B: 40 productos", EjemploInformeStockReposicion.datosVariasPaginas());
        datos.put("C: caracteres especiales", caracteresEspeciales());
    }

    static List<RegistroInventario> caracteresEspeciales() {
        return List.of(
                registro("ESP-001", "Vocales: áéíóú ÁÉÍÓÚ", 10),
                registro("ESP-002", "Eñes y diéresis: piñón, AÑO, pingüino, ÜBER", 10),
                registro("ESP-003", "Signos: ¿Cuánto? ¡Atención! «frágil» 1.º 2.ª", 10),
                registro("ESP-004", "Precio: 12,50 € · 10 £ · 5 $", 10),
                registro("ESP-005", "Medidas: Ø 8 mm ± 0,5 × 20 m² ½ 25 °C µm", 10),
                registro("ESP-006", "Código: <b>A&B</b> \"C\" 'D' 100 % #1 @ / \\", 10),
                registro("ESP-007", "Europa: façade, Œuvre, Straße, Łódź, Škoda", 10));
    }

    private static RegistroInventario registro(String codigo, String producto,
            int existencias) {
        return new RegistroInventario(codigo, producto, 1, "Almacén Nº 1 – Logroño",
                11, 1, existencias, existencias, 5, true);
    }

    private void cargarFiltros() {
        filtros.put("Sin filtros", FiltrosInventario.sinFiltros());
        filtros.put("Stock bajo y sin stock", new FiltrosInventario(null, null, null,
                Set.of(EstadoStock.BAJO, EstadoStock.AGOTADO), true, null, null));
        filtros.put("Categoría 3", new FiltrosInventario(
                null, null, 3, null, true, null, null));
        filtros.put("Sin coincidencias", new FiltrosInventario(
                99, null, null, null, true, null, null));
    }

    private void elegirDestino(List<RegistroInventario> registros,
            FiltrosInventario filtro) {
        JFileChooser selector = new JFileChooser();
        selector.setSelectedFile(new File("informe-stock.pdf"));

        if (selector.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            exportar(registros, filtro, selector.getSelectedFile().toPath());
        }
    }

    private void exportar(List<RegistroInventario> registros,
            FiltrosInventario filtro, Path destino) {
        exportar.setEnabled(false);

        new SwingWorker<Path, Void>() {
            @Override
            protected Path doInBackground() throws Exception {
                InformeStockReposicion informe = new InformeStockReposicion();
                return new ServicioExportacionPdf().exportar(
                        informe.generar(informe.preparar(
                                registros, filtro, "Carmen Monge")), destino);
            }

            @Override
            protected void done() {
                try {
                    mostrar("PDF exportado correctamente:\n" + get(),
                            JOptionPane.INFORMATION_MESSAGE);
                } catch (ExecutionException ex) {
                    mostrar("No se pudo exportar el PDF:\n"
                            + ex.getCause().getMessage(), JOptionPane.ERROR_MESSAGE);
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } finally {
                    exportar.setEnabled(true);
                }
            }
        }.execute();
    }

    private void mostrar(String mensaje, int tipo) {
        JOptionPane.showMessageDialog(this, mensaje, "Exportación a PDF", tipo);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(
                () -> new PruebaExportacionPdf().setVisible(true));
    }
}
