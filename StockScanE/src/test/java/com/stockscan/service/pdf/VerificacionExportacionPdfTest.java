package com.stockscan.service.pdf;

import com.lowagie.text.pdf.PRStream;
import com.lowagie.text.pdf.PdfDictionary;
import com.lowagie.text.pdf.PdfName;
import com.lowagie.text.pdf.PdfObject;
import com.lowagie.text.pdf.PdfReader;
import com.lowagie.text.pdf.parser.PdfTextExtractor;
import com.stockscan.service.filtros.EstadoStock;
import com.stockscan.service.filtros.FiltrosInventario;
import com.stockscan.service.filtros.RegistroInventario;
import com.stockscan.service.graficos.EjemploInformeStockReposicion;
import com.stockscan.service.graficos.InformeStockReposicion;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ExecutionException;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import net.sf.jasperreports.engine.JRPrintElement;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.base.JRBasePrintPage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Verificación del PDF exportado del informe de stock: páginas, filtros,
 * totales, gráfico, tipografías, caracteres especiales y errores.
 *
 * @author Carmen Monge Montes
 */
class VerificacionExportacionPdfTest {

    private static final FiltrosInventario SIN_FILTROS =
            FiltrosInventario.sinFiltros();

    private static final FiltrosInventario REPOSICION =
            new FiltrosInventario(null, null, null,
                    Set.of(EstadoStock.BAJO, EstadoStock.AGOTADO),
                    true, null, null);

    private static final Pattern COLOR_RELLENO =
            Pattern.compile("([\\d.]+) ([\\d.]+) ([\\d.]+) rg");

    @TempDir
    Path carpeta;

    private final InformeStockReposicion informe = new InformeStockReposicion();
    private final ServicioExportacionPdf servicio = new ServicioExportacionPdf();

    private final List<RegistroInventario> ochoProductos =
            EjemploInformeStockReposicion.datosPrueba();

    private final List<RegistroInventario> cuarentaProductos =
            EjemploInformeStockReposicion.datosVariasPaginas();

    @Test
    void elPdfSeAbreYConservaTodasLasPaginas() throws Exception {
        assertEquals(1, paginas(ochoProductos));
        assertEquals(3, paginas(cuarentaProductos));
    }

    private int paginas(List<RegistroInventario> datos) throws Exception {
        PdfReader lector = exportar(datos, SIN_FILTROS);
        try {
            return lector.getNumberOfPages();
        } finally {
            lector.close();
        }
    }

    private PdfReader exportar(List<RegistroInventario> datos,
            FiltrosInventario filtros) throws Exception {
        Path pdf = servicio.exportar(generar(datos, filtros),
                carpeta.resolve("informe-" + System.nanoTime() + ".pdf"));
        return new PdfReader(Files.readAllBytes(pdf));
    }

    private JasperPrint generar(List<RegistroInventario> datos,
            FiltrosInventario filtros) throws Exception {
        return informe.generar(informe.preparar(datos, filtros, "Carmen"));
    }

    @Test
    void elPdfConservaLosFiltros() throws Exception {
        String texto = texto(ochoProductos, REPOSICION);

        assertTrue(texto.contains("Estado: Bajo mínimo, Agotado"), texto);

        for (String incluido : List.of("ART-002", "ART-003", "ART-006", "ART-008")) {
            assertTrue(texto.contains(incluido), "Falta " + incluido);
        }
        for (String excluido : List.of("ART-001", "ART-004", "ART-005", "ART-007")) {
            assertFalse(texto.contains(excluido), "Sobra " + excluido);
        }
    }

    private String texto(List<RegistroInventario> datos,
            FiltrosInventario filtros) throws Exception {
        PdfReader lector = exportar(datos, filtros);
        try {
            PdfTextExtractor extractor = new PdfTextExtractor(lector);
            StringBuilder texto = new StringBuilder();
            for (int i = 1; i <= lector.getNumberOfPages(); i++) {
                texto.append(extractor.getTextFromPage(i)).append('\n');
            }
            return texto.toString();
        } finally {
            lector.close();
        }
    }

    @Test
    void elPdfConservaLosTotales() throws Exception {
        comprobarTotales(texto(ochoProductos, SIN_FILTROS), 8, 4, 2, 2, 399);
        comprobarTotales(texto(ochoProductos, REPOSICION), 4, 0, 2, 2, 22);
        comprobarTotales(texto(cuarentaProductos, SIN_FILTROS), 40, 25, 10, 5, 1630);
    }

    private static void comprobarTotales(String texto, int productos,
            int enStock, int stockBajo, int sinStock, int unidades) {
        assertTrue(texto.contains("Total productos: " + productos), texto);
        assertTrue(texto.contains("En stock: " + enStock), texto);
        assertTrue(texto.contains("Stock bajo: " + stockBajo), texto);
        assertTrue(texto.contains("Sin stock: " + sinStock), texto);
        assertTrue(texto.contains(
                "Unidades totales en el almacén: " + unidades), texto);
    }

    @Test
    void elPdfConservaElGrafico() throws Exception {
        String dibujo = dibujos(ochoProductos, SIN_FILTROS);

        assertTrue(tieneColor(dibujo, 0x27, 0xAE, 0x60), "Falta «En stock»");
        assertTrue(tieneColor(dibujo, 0xF3, 0x9C, 0x12), "Falta «Stock bajo»");
        assertTrue(tieneColor(dibujo, 0xE7, 0x4C, 0x3C), "Falta «Sin stock»");
    }

    private String dibujos(List<RegistroInventario> datos,
            FiltrosInventario filtros) throws Exception {
        PdfReader lector = exportar(datos, filtros);
        try {
            StringBuilder dibujos = new StringBuilder();
            for (int i = 0; i < lector.getXrefSize(); i++) {
                if (lector.getPdfObject(i) instanceof PRStream flujo
                        && PdfName.FORM.equals(flujo.get(PdfName.SUBTYPE))) {
                    dibujos.append(new String(PdfReader.getStreamBytes(flujo),
                            StandardCharsets.ISO_8859_1)).append('\n');
                }
            }
            return dibujos.toString();
        } finally {
            lector.close();
        }
    }

    private static boolean tieneColor(String dibujo, int rojo, int verde, int azul) {
        return COLOR_RELLENO.matcher(dibujo).results().anyMatch(color ->
                Math.round(Double.parseDouble(color.group(1)) * 255) == rojo
                && Math.round(Double.parseDouble(color.group(2)) * 255) == verde
                && Math.round(Double.parseDouble(color.group(3)) * 255) == azul);
    }

    @Test
    void todasLasTipografiasEstanIncrustadas() throws Exception {
        PdfReader lector = exportar(ochoProductos, SIN_FILTROS);
        int fuentes = 0;

        try {
            for (int i = 0; i < lector.getXrefSize(); i++) {
                PdfObject objeto = lector.getPdfObject(i);

                if (objeto instanceof PdfDictionary fuente
                        && PdfName.FONTDESCRIPTOR.equals(fuente.get(PdfName.TYPE))) {
                    String nombre = fuente.getAsName(PdfName.FONTNAME).toString();
                    assertTrue(nombre.contains("DejaVuSans"), nombre);
                    assertNotNull(fuente.get(PdfName.FONTFILE2),
                            nombre + " no está incrustada");
                    fuentes++;
                }
            }
        } finally {
            lector.close();
        }

        assertEquals(2, fuentes, "DejaVu Sans normal y negrita");
    }

    @Test
    void losCaracteresEspecialesSeConservan() throws Exception {
        List<RegistroInventario> datos = PruebaExportacionPdf.caracteresEspeciales();
        String texto = texto(datos, SIN_FILTROS);

        for (RegistroInventario registro : datos) {
            assertTrue(texto.contains(registro.producto()),
                    "No se conserva: " + registro.producto() + "\n" + texto);
            assertTrue(texto.contains(registro.almacen()), registro.almacen());
        }
    }

    @Test
    void seExportaEnUnaCarpetaConEspaciosYTildes() throws Exception {
        Path destino = Files.createDirectories(
                carpeta.resolve("Informes de almacén ñ"))
                .resolve("Informe año 2026.pdf");

        assertTrue(Files.size(servicio.exportar(
                generar(ochoProductos, SIN_FILTROS), destino)) > 0);
    }

    @Test
    void siLaExportacionFallaNoQuedanArchivos() throws Exception {
        JasperPrint defectuoso = generar(ochoProductos, SIN_FILTROS);
        defectuoso.addPage(new JRBasePrintPage() {
            @Override
            public List<JRPrintElement> getElements() {
                throw new IllegalStateException("Página dañada");
            }
        });

        assertThrows(Exception.class, () -> servicio.exportar(
                defectuoso, carpeta.resolve("fallido.pdf")));

        try (Stream<Path> archivos = Files.list(carpeta)) {
            assertEquals(0, archivos.count());
        }
    }

    @Test
    void sinResultadosNoSeCreaElPdf() throws Exception {
        JasperPrint vacio = generar(List.of(), SIN_FILTROS);
        Path destino = carpeta.resolve("vacio.pdf");

        IllegalArgumentException error = assertThrows(
                IllegalArgumentException.class,
                () -> servicio.exportar(vacio, destino));

        assertEquals("El informe no contiene páginas para exportar.",
                error.getMessage());
        assertFalse(Files.exists(destino));
    }

    @Test
    void unErrorEnSegundoPlanoNoDetieneLaInterfaz() throws Exception {
        JasperPrint correcto = generar(ochoProductos, SIN_FILTROS);
        Path destino = carpeta.resolve("no-existe").resolve("informe.pdf");

        SwingWorker<Path, Void> tarea = new SwingWorker<>() {
            @Override
            protected Path doInBackground() throws Exception {
                return servicio.exportar(correcto, destino);
            }
        };
        tarea.execute();

        ExecutionException error = assertThrows(
                ExecutionException.class, tarea::get);
        assertInstanceOf(IOException.class, error.getCause());
        assertEquals("La carpeta de destino no existe.",
                error.getCause().getMessage());

        boolean[] responde = {false};
        SwingUtilities.invokeAndWait(() -> responde[0] = true);
        assertTrue(responde[0]);
    }
}
