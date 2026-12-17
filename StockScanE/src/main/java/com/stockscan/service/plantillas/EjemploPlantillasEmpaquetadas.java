package com.stockscan.service.plantillas;

import com.stockscan.service.EjemploInforme;
import com.stockscan.service.ServicioInformeInventario;
import com.stockscan.service.filtros.FiltrosInventario;
import com.stockscan.service.graficos.EjemploInformeStockReposicion;
import com.stockscan.service.graficos.InformeStockReposicion;
import com.stockscan.service.pdf.ServicioExportacionPdf;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRMapCollectionDataSource;

/**
 * Comprueba a mano que las plantillas compiladas viajan dentro del JAR.
 *
 * <p>Se ejecuta desde la carpeta descomprimida de la distribución:</p>
 *
 * <pre>
 * java -cp StockScanE.jar com.stockscan.service.plantillas.EjemploPlantillasEmpaquetadas
 * </pre>
 *
 * <p>Muestra de dónde sale cada {@code .jasper}, lo carga y genera los dos
 * informes en PDF dentro de la carpeta {@code comprobacion-informes}, o en
 * la carpeta que se pase como argumento.</p>
 *
 * @author Ángel Luis Sánchez
 */
public final class EjemploPlantillasEmpaquetadas {

    private EjemploPlantillasEmpaquetadas() {
    }

    /**
     * Ejecuta la comprobación.
     *
     * @param args carpeta opcional donde guardar los PDF
     * @throws Exception si falta una plantilla o falla la generación
     */
    public static void main(String[] args) throws Exception {
        System.setProperty("java.awt.headless", "true");

        System.out.println("Plantillas compiladas:");
        for (String ruta : PlantillasInforme.COMPILADAS) {
            URL ubicacion = PlantillasInforme.ubicacion(ruta);
            if (ubicacion == null) {
                throw new IllegalStateException("Falta " + ruta
                        + " en el classpath.");
            }
            JasperReport plantilla = PlantillasInforme.cargar(ruta);
            System.out.println("  " + ruta);
            System.out.println("    origen: " + ubicacion.getProtocol()
                    + (esJar(ubicacion) ? " (dentro del JAR)" : ""));
            System.out.println("    nombre: " + plantilla.getName());
        }

        Path carpeta = Path.of(args.length > 0
                ? args[0] : "comprobacion-informes");
        Files.createDirectories(carpeta);
        long marca = System.currentTimeMillis();
        ServicioExportacionPdf exportador = new ServicioExportacionPdf();

        JasperPrint inventario = new ServicioInformeInventario().generarCompilado(
                PlantillasInforme.cargar(PlantillasInforme.INVENTARIO),
                Map.of(),
                new JRMapCollectionDataSource(EjemploInforme.datosPrueba()));
        mostrar("Informe de inventario", inventario, exportador.exportar(
                inventario, carpeta.resolve("inventario-" + marca + ".pdf")));

        InformeStockReposicion stock = new InformeStockReposicion();
        JasperPrint reposicion = stock.generar(stock.preparar(
                EjemploInformeStockReposicion.datosPrueba(),
                FiltrosInventario.sinFiltros(), "Comprobación del JAR"));
        mostrar("Informe de stock y reposición", reposicion,
                exportador.exportar(reposicion, carpeta.resolve(
                        "stock-reposicion-" + marca + ".pdf")));
    }

    /**
     * Indica si una ubicación apunta al interior de un JAR.
     *
     * @param ubicacion ubicación de un recurso
     * @return {@code true} si el recurso se lee desde un JAR
     */
    public static boolean esJar(URL ubicacion) {
        return ubicacion != null && "jar".equals(ubicacion.getProtocol());
    }

    private static void mostrar(String titulo, JasperPrint informe,
            Path pdf) throws Exception {
        System.out.println(titulo + ": " + informe.getPages().size()
                + " página(s) -> " + pdf.toAbsolutePath()
                + " (" + Files.size(pdf) + " bytes)");
    }
}
