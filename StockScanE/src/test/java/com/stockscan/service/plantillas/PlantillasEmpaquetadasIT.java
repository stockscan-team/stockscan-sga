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
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.data.JRMapCollectionDataSource;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Comprueba el StockScanE.jar ya empaquetado. Lo ejecuta
 * maven-failsafe-plugin con {@code mvn verify}, que pone el JAR en el
 * classpath en lugar de la carpeta target/classes.
 *
 * @author Ángel Luis Sánchez
 */
class PlantillasEmpaquetadasIT {

    @TempDir
    Path carpeta;

    private static Path jar() {
        String ruta = System.getProperty("stockscan.jar");
        assertNotNull(ruta, "Falta la propiedad stockscan.jar");
        return Path.of(ruta);
    }

    @Test
    void elJarContieneLasPlantillasCompiladasEnReports() throws Exception {
        try (JarFile jar = new JarFile(jar().toFile())) {
            for (String ruta : PlantillasInforme.COMPILADAS) {
                JarEntry entrada = jar.getJarEntry(ruta.substring(1));
                assertNotNull(entrada, "El JAR no contiene " + ruta);
                assertTrue(entrada.getSize() > 0, ruta + " está vacío");
            }
        }
    }

    @Test
    void lasPlantillasSeLeenDesdeDentroDelJar() throws Exception {
        for (String ruta : PlantillasInforme.COMPILADAS) {
            URL ubicacion = PlantillasInforme.ubicacion(ruta);
            assertTrue(EjemploPlantillasEmpaquetadas.esJar(ubicacion),
                    ruta + " no sale del JAR: " + ubicacion);
            assertTrue(ubicacion.toString().contains(
                    jar().getFileName().toString()), ubicacion.toString());
            assertNotNull(PlantillasInforme.cargar(ruta).getName());
        }
    }

    @Test
    void elInformeDeStockSeGeneraYExportaDesdeElJar() throws Exception {
        InformeStockReposicion informe = new InformeStockReposicion();
        JasperPrint resultado = informe.generar(informe.preparar(
                EjemploInformeStockReposicion.datosPrueba(),
                FiltrosInventario.sinFiltros(), "Prueba del JAR"));

        assertFalse(resultado.getPages().isEmpty());
        Path pdf = new ServicioExportacionPdf().exportar(
                resultado, carpeta.resolve("stock.pdf"));
        assertTrue(Files.size(pdf) > 0);
        try (var flujo = Files.newInputStream(pdf)) {
            assertEquals("%PDF", new String(flujo.readNBytes(4)));
        }
    }

    @Test
    void elInformeDeInventarioSeGeneraDesdeElJar() throws Exception {
        JasperPrint resultado = new ServicioInformeInventario().generarCompilado(
                PlantillasInforme.cargar(PlantillasInforme.INVENTARIO),
                Map.of(),
                new JRMapCollectionDataSource(EjemploInforme.datosPrueba()));

        assertFalse(resultado.getPages().isEmpty());
        assertTrue(Files.size(new ServicioExportacionPdf().exportar(
                resultado, carpeta.resolve("inventario.pdf"))) > 0);
    }
}
