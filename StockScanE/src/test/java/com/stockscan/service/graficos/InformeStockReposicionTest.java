package com.stockscan.service.graficos;

import com.stockscan.service.ServicioInformeInventario;
import com.stockscan.service.filtros.EstadoStock;
import com.stockscan.service.filtros.FiltroInventario;
import com.stockscan.service.filtros.FiltrosInventario;
import com.stockscan.service.pdf.ServicioExportacionPdf;
import java.awt.Color;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Set;
import javax.swing.SwingUtilities;
import net.sf.jasperreports.engine.JRChart;
import net.sf.jasperreports.engine.JRElement;
import net.sf.jasperreports.engine.JRPrintElement;
import net.sf.jasperreports.engine.JRPrintImage;
import net.sf.jasperreports.engine.JRPrintPage;
import net.sf.jasperreports.engine.JRPrintText;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.design.JRDesignChart;
import net.sf.jasperreports.engine.design.JasperDesign;
import net.sf.jasperreports.engine.type.IncrementTypeEnum;
import net.sf.jasperreports.charts.JRPieDataset;
import net.sf.jasperreports.charts.JRPiePlot;
import net.sf.jasperreports.charts.JRPieSeries;
import net.sf.jasperreports.engine.JRChartPlot.JRSeriesColor;
import net.sf.jasperreports.engine.xml.JRXmlLoader;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas del «Informe de stock y reposición» con el gráfico y el resumen.
 *
 * @author Ángel Luis Sánchez
 */
class InformeStockReposicionTest {

    private static final ZoneId ZONA = ZoneId.of("Europe/Madrid");

    private static final Clock RELOJ = Clock.fixed(
            Instant.parse("2026-12-17T12:20:00Z"), ZONA);

    private final InformeStockReposicion informe = new InformeStockReposicion(
            new FiltroInventario(), new AgrupadorEstadoStock(),
            new ServicioInformeInventario(), RELOJ);

    private static FiltrosInventario reposicion() {
        return new FiltrosInventario(null, null, null,
                Set.of(EstadoStock.BAJO, EstadoStock.AGOTADO),
                true, null, null);
    }

    private static List<String> textos(JRPrintPage pagina) {
        List<String> textos = new ArrayList<>();
        for (JRPrintElement elemento : pagina.getElements()) {
            if (elemento instanceof JRPrintText texto) {
                textos.add(texto.getFullText());
            }
        }
        return textos;
    }

    private static List<String> textos(JasperPrint impreso) {
        List<String> textos = new ArrayList<>();
        for (JRPrintPage pagina : impreso.getPages()) {
            textos.addAll(textos(pagina));
        }
        return textos;
    }

    private static long imagenes(JRPrintPage pagina) {
        return pagina.getElements().stream()
                .filter(JRPrintImage.class::isInstance).count();
    }

    private JasperPrint generar(List<com.stockscan.service.filtros.RegistroInventario> datos,
            FiltrosInventario filtros) throws Exception {
        return informe.generar(informe.preparar(datos, filtros, "Responsable de almacén"));
    }

    @Test
    void laPlantillaTieneElGraficoCircularConLosTresEstadosYSusColores() throws Exception {
        JasperDesign diseno;
        try (InputStream plantilla = InformeStockReposicion.class
                .getResourceAsStream(InformeStockReposicion.DISENO)) {
            diseno = JRXmlLoader.load(plantilla);
        }

        JRDesignChart grafico = null;
        for (JRElement elemento : diseno.getSummary().getElements()) {
            if (elemento instanceof JRDesignChart chart) {
                grafico = chart;
            }
        }

        assertNotNull(grafico, "El summary debe contener el gráfico.");
        assertEquals(JRChart.CHART_TYPE_PIE, grafico.getChartType());

        JRPieDataset datos = (JRPieDataset) grafico.getDataset();
        assertEquals(IncrementTypeEnum.REPORT, datos.getIncrementTypeValue());
        List<String> claves = new ArrayList<>();
        for (JRPieSeries serie : datos.getSeries()) {
            claves.add(serie.getKeyExpression().getText());
        }
        assertEquals(List.of("\"En stock\"", "\"Stock bajo\"", "\"Sin stock\""), claves);

        JRPiePlot plot = (JRPiePlot) grafico.getPlot();
        List<Color> colores = new ArrayList<>();
        for (JRSeriesColor color : plot.getSeriesColors()) {
            colores.add(color.getColor());
        }
        assertEquals(List.of(new Color(0x27AE60), new Color(0xF39C12),
                new Color(0xE74C3C)), colores);
        assertEquals("{0}: {1} ({2})", plot.getLabelFormat());
        assertTrue(grafico.getShowLegend());
    }

    @Test
    void preparaParametrosDeCabeceraYFiltros() {
        InformeStockReposicion.Preparacion preparacion = informe.preparar(
                EjemploInformeStockReposicion.datosPrueba(), reposicion(), "  Ana  ");

        assertEquals("Ana", preparacion.parametros().get("GENERADO_POR"));
        assertEquals(Date.from(RELOJ.instant()),
                preparacion.parametros().get("FECHA_GENERACION"));
        assertEquals("Todos los almacenes · Todas las categorías · "
                + "Estado: Bajo mínimo, Agotado · Incluye inactivos",
                preparacion.parametros().get("RESUMEN_FILTROS"));
        assertEquals(new ResumenEstadoStock(4, 0, 2, 2, 22L), preparacion.resumen());
        assertEquals(4, preparacion.filas().size());
    }

    @Test
    void usaUnUsuarioPorDefectoSiNoSeIndica() {
        assertEquals("Usuario de StockScan", informe.preparar(
                EjemploInformeStockReposicion.datosPrueba(),
                FiltrosInventario.sinFiltros(), " ")
                .parametros().get("GENERADO_POR"));
    }

    @Test
    void rechazaFiltrosNoValidosAntesDeGenerar() {
        LocalDate hoy = LocalDate.now(RELOJ);
        FiltrosInventario futuro = new FiltrosInventario(null, null, null,
                null, true, hoy, hoy.plusDays(1));

        assertThrows(IllegalArgumentException.class, () -> informe.preparar(
                EjemploInformeStockReposicion.datosPrueba(), futuro, "Ana"));
    }

    @Test
    void sinResultadosLaPreparacionLoIndica() {
        FiltrosInventario inexistente = new FiltrosInventario(
                99, null, null, null, true, null, null);

        assertTrue(informe.preparar(EjemploInformeStockReposicion.datosPrueba(),
                inexistente, "Ana").sinResultados());
    }

    @Test
    void generaLaCabeceraElResumenYElGrafico() throws Exception {
        JasperPrint impreso = generar(EjemploInformeStockReposicion.datosPrueba(),
                FiltrosInventario.sinFiltros());
        List<String> textos = textos(impreso);

        assertEquals(1, impreso.getPages().size());
        assertTrue(textos.contains("StockScan SGA"));
        assertTrue(textos.contains("Generado por: Responsable de almacén"));
        assertTrue(textos.contains("Fecha: 17/12/2026 13:20"));
        assertTrue(textos.contains("Filtro: Todos los almacenes · Todas las categorías · "
                + "Todos los estados · Incluye inactivos"));
        assertTrue(textos.contains("Total productos: 8"));
        assertTrue(textos.contains("En stock: 4"));
        assertTrue(textos.contains("Stock bajo: 2"));
        assertTrue(textos.contains("Sin stock: 2"));
        assertTrue(textos.contains("Unidades totales en el almacén: 399"));
        assertTrue(textos.contains("Productos en esta página: 8"));
        assertEquals(1, imagenes(impreso.getPages().get(0)), "Falta el gráfico.");
    }

    @Test
    void losContadoresDelResumenCoincidenConLasFilas() throws Exception {
        JasperPrint impreso = generar(EjemploInformeStockReposicion.datosPrueba(),
                reposicion());
        List<String> textos = textos(impreso);

        assertTrue(textos.contains("Total productos: 4"));
        assertTrue(textos.contains("En stock: 0"));
        assertEquals(2, textos.stream().filter("Stock bajo"::equals).count());
        assertEquals(2, textos.stream().filter("Sin stock"::equals).count());
        assertTrue(textos.contains("Stock bajo: 2"));
        assertTrue(textos.contains("Sin stock: 2"));
        assertTrue(textos.contains("Unidades totales en el almacén: 22"));
    }

    @Test
    void conVariasPaginasElResumenYElGraficoSalenSoloEnLaUltima() throws Exception {
        JasperPrint impreso = generar(
                EjemploInformeStockReposicion.datosVariasPaginas(),
                FiltrosInventario.sinFiltros());
        List<JRPrintPage> paginas = impreso.getPages();
        int ultima = paginas.size() - 1;

        assertTrue(paginas.size() > 1);
        for (int i = 0; i < paginas.size(); i++) {
            List<String> textos = textos(paginas.get(i));
            boolean esUltima = i == ultima;

            assertEquals(esUltima, textos.contains("Resumen"), "Página " + (i + 1));
            assertEquals(esUltima ? 1 : 0, imagenes(paginas.get(i)), "Página " + (i + 1));
            assertTrue(textos.contains(" " + paginas.size()), "Total de páginas");
        }

        List<String> ultimaPagina = textos(paginas.get(ultima));
        assertTrue(ultimaPagina.contains("Total productos: 40"));
        assertTrue(ultimaPagina.contains("En stock: 25"));
        assertTrue(ultimaPagina.contains("Stock bajo: 10"));
        assertTrue(ultimaPagina.contains("Sin stock: 5"));
        assertTrue(ultimaPagina.contains("Unidades totales en el almacén: 1630"));
    }

    @Test
    void lasFilasDeCadaPaginaSumanElTotal() throws Exception {
        JasperPrint impreso = generar(
                EjemploInformeStockReposicion.datosVariasPaginas(),
                FiltrosInventario.sinFiltros());
        int suma = 0;

        for (JRPrintPage pagina : impreso.getPages()) {
            for (String texto : textos(pagina)) {
                if (texto.startsWith("Productos en esta página: ")) {
                    suma += Integer.parseInt(texto.substring(26));
                }
            }
        }

        assertEquals(40, suma);
    }

    @Test
    void elInformeSePuedeGuardarEnPdf(@TempDir Path carpeta) throws Exception {
        JasperPrint impreso = generar(EjemploInformeStockReposicion.datosPrueba(),
                FiltrosInventario.sinFiltros());

        Path pdf = new ServicioExportacionPdf().exportar(
                impreso, carpeta.resolve("informe-stock.pdf"));

        byte[] inicio = Files.readAllBytes(pdf);
        assertTrue(inicio.length > 1000);
        assertEquals("%PDF", new String(inicio, 0, 4));
    }

    @Test
    void noSeGeneraEnElEdt() throws Exception {
        InformeStockReposicion.Preparacion preparacion = informe.preparar(
                EjemploInformeStockReposicion.datosPrueba(),
                FiltrosInventario.sinFiltros(), "Ana");

        SwingUtilities.invokeAndWait(() -> assertThrows(
                IllegalStateException.class, () -> informe.generar(preparacion)));
    }
}
