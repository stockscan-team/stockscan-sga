package com.stockscan.service.pdf;

import com.lowagie.text.pdf.PdfReader;
import com.lowagie.text.pdf.parser.PdfTextExtractor;
import com.stockscan.service.ServicioInformeInventario;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.data.JRMapCollectionDataSource;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

/**
 *
 * @author Álvaro López De San Román
 */
class ServicioExportacionPdfTest {

    @TempDir
    Path carpeta;

    private static JasperPrint informe;

    private final ServicioExportacionPdf servicio =
            new ServicioExportacionPdf();

    @BeforeAll
    static void prepararInforme() throws Exception {
        List<Map<String, ?>> filas = List.of(
                Map.of(
                        "codigo", "PDF-001",
                        "producto", "Piñón áéíóú ñ €",
                        "almacen", "Principal",
                        "existencias", 7));

        try (InputStream plantilla =
                ServicioExportacionPdfTest.class.getResourceAsStream(
                        "/reports/InventarioPrueba.jrxml")) {

            informe = new ServicioInformeInventario().generar(
                    plantilla,
                    Map.of(),
                    new JRMapCollectionDataSource(filas));
        }
    }

    @Test
    void generaPdfLegibleConTextoYUnidades() throws Exception {
        Path archivo = servicio.exportar(
                informe, carpeta.resolve("inventario.pdf"));

        assertTrue(Files.size(archivo) > 0);

        PdfReader lector =
                new PdfReader(Files.readAllBytes(archivo));

        try {
            assertEquals(
                    informe.getPages().size(),
                    lector.getNumberOfPages());

            String texto =
                    new PdfTextExtractor(lector).getTextFromPage(1);

            assertTrue(texto.contains("PDF-001"));
            assertTrue(texto.contains("Piñón áéíóú ñ €"));
            assertTrue(texto.contains("Principal"));
            assertTrue(texto.contains("7"));

        } finally {
            lector.close();
        }
    }

    @Test
    void rechazaInformeNulo() {
        assertThrows(
                IllegalArgumentException.class,
                () -> servicio.exportar(
                        null, carpeta.resolve("informe.pdf")));
    }

    @Test
    void rechazaInformeSinPaginas() {
        assertThrows(
                IllegalArgumentException.class,
                () -> servicio.exportar(
                        new JasperPrint(),
                        carpeta.resolve("vacio.pdf")));
    }

    @Test
    void rechazaDestinoNuloOExtensionIncorrecta() {
        assertThrows(
                IllegalArgumentException.class,
                () -> servicio.exportar(informe, null));

        assertThrows(
                IllegalArgumentException.class,
                () -> servicio.exportar(
                        informe, carpeta.resolve("informe.txt")));
    }

    @Test
    void noSobrescribeArchivoExistente() throws Exception {
        Path archivo = carpeta.resolve("existente.pdf");
        Files.writeString(archivo, "Contenido anterior");

        assertThrows(
                IOException.class,
                () -> servicio.exportar(informe, archivo));

        assertEquals(
                "Contenido anterior",
                Files.readString(archivo));
    }

    @Test
    void rechazaCarpetaInexistente() {
        Path archivo = carpeta.resolve("no-existe")
                .resolve("informe.pdf");

        assertThrows(
                IOException.class,
                () -> servicio.exportar(informe, archivo));

        assertFalse(Files.exists(archivo));
    }

    @Test
    void noDejaTemporalesTrasExportar() throws Exception {
        servicio.exportar(
                informe, carpeta.resolve("informe.pdf"));

        try (var archivos = Files.list(carpeta)) {
            assertEquals(
                    List.of("informe.pdf"),
                    archivos.map(
                            p -> p.getFileName().toString()).toList());
        }
    }
}