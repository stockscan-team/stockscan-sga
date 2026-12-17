package com.stockscan.service.pdf;

import com.stockscan.service.EjemploInforme;
import com.stockscan.service.ServicioInformeInventario;
import com.stockscan.service.plantillas.PlantillasInforme;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import javax.swing.SwingUtilities;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.data.JRMapCollectionDataSource;
import net.sf.jasperreports.view.JasperViewer;

/**
 * Genera un informe, lo exporta a PDF y lo muestra en JasperViewer.
 *
 * @author Álvaro López De San Román
 */
public class EjemploExportacionPdf {

    public static void main(String[] args) {
        try (InputStream plantilla = PlantillasInforme.abrir(
                PlantillasInforme.INVENTARIO)) {

            JasperPrint informe =
                    new ServicioInformeInventario().generar(
                            plantilla,
                            Map.of(),
                            new JRMapCollectionDataSource(
                                    EjemploInforme.datosPrueba()));

            Path carpeta = Path.of("target", "exportaciones");
            Files.createDirectories(carpeta);

            Path destino = carpeta.resolve(
                    "inventario-"
                    + System.currentTimeMillis()
                    + ".pdf");

            Path guardado =
                    new ServicioExportacionPdf().exportar(
                            informe, destino);

            System.out.println("PDF exportado correctamente.");
            System.out.println("Archivo: " + guardado);
            System.out.println(
                    "Páginas: " + informe.getPages().size());
            System.out.println(
                    "Tamaño: " + Files.size(guardado) + " bytes");

            SwingUtilities.invokeLater(() -> {
                JasperViewer ventana = new JasperViewer(informe, false);
                ventana.setTitle("StockScan · Informe de inventario");
                ventana.setLocationRelativeTo(null);
                ventana.setVisible(true);
            });

        } catch (JRException ex) {
            System.err.println(
                    "No se pudo generar o exportar el informe: "
                    + ex.getMessage());

        } catch (IOException ex) {
            System.err.println(
                    "No se pudo guardar el PDF: "
                    + ex.getMessage());

        } catch (RuntimeException ex) {
            System.err.println(
                    "No se pudo completar la exportación: "
                    + ex.getMessage());
        }
    }
}