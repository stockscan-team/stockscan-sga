package com.stockscan.service.graficos;

import com.stockscan.service.filtros.EstadoStock;
import com.stockscan.service.filtros.FiltrosInventario;
import com.stockscan.service.filtros.RegistroInventario;
import com.stockscan.service.totales.EjemploTotalesInventario;
import java.awt.Color;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.sf.jasperreports.charts.util.DrawChartRendererImpl;
import net.sf.jasperreports.engine.JRPrintElement;
import net.sf.jasperreports.engine.JRPrintImage;
import net.sf.jasperreports.engine.JRPrintPage;
import net.sf.jasperreports.engine.JRPrintText;
import net.sf.jasperreports.engine.JasperPrint;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.LegendItemCollection;
import org.jfree.chart.plot.PiePlot;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Verificación del gráfico «Productos por estado» ya generado: valores,
 * etiquetas, legibilidad, colores y comportamiento sin resultados.
 *
 * @author Carmen Monge Montes
 */
class VerificacionGraficoInformeTest {

    private static final FiltrosInventario SIN_FILTROS =
            FiltrosInventario.sinFiltros();

    private final InformeStockReposicion informe = new InformeStockReposicion();

    private final List<RegistroInventario> dosAlmacenes =
            EjemploTotalesInventario.datosPrueba();

    private final List<RegistroInventario> ochoProductos =
            EjemploInformeStockReposicion.datosPrueba();

    private final List<RegistroInventario> cuarentaProductos =
            EjemploInformeStockReposicion.datosVariasPaginas();

    @Test
    void losValoresCoincidenConLosDatosOriginales() throws Exception {
        comprobar(dosAlmacenes, SIN_FILTROS, 4, 0, 1);
        comprobar(ochoProductos, SIN_FILTROS, 4, 2, 2);
        comprobar(cuarentaProductos, SIN_FILTROS, 25, 10, 5);
    }

    private void comprobar(List<RegistroInventario> datos, FiltrosInventario filtros,
            int enStock, int stockBajo, int sinStock) throws Exception {
        JasperPrint impreso = generar(datos, filtros);
        PiePlot circular = circular(impreso);
        List<String> textos = textos(impreso);

        assertEquals(List.of("En stock", "Stock bajo", "Sin stock"),
                circular.getDataset().getKeys());
        assertEquals(enStock, valor(circular, "En stock"), "En stock");
        assertEquals(stockBajo, valor(circular, "Stock bajo"), "Stock bajo");
        assertEquals(sinStock, valor(circular, "Sin stock"), "Sin stock");
        assertTrue(textos.contains("En stock: " + enStock));
        assertTrue(textos.contains("Stock bajo: " + stockBajo));
        assertTrue(textos.contains("Sin stock: " + sinStock));
    }

    private JasperPrint generar(List<RegistroInventario> datos,
            FiltrosInventario filtros) throws Exception {
        return informe.generar(informe.preparar(datos, filtros, "Carmen"));
    }

    private static PiePlot circular(JasperPrint impreso) throws Exception {
        return (PiePlot) grafico(impreso).getPlot();
    }

    private static JFreeChart grafico(JasperPrint impreso) throws Exception {
        List<JFreeChart> graficos = new ArrayList<>();
        for (JRPrintPage pagina : impreso.getPages()) {
            for (JRPrintElement elemento : pagina.getElements()) {
                if (elemento instanceof JRPrintImage imagen
                        && imagen.getRenderer() instanceof DrawChartRendererImpl dibujo) {
                    Field campo = DrawChartRendererImpl.class.getDeclaredField("chart");
                    campo.setAccessible(true);
                    graficos.add((JFreeChart) campo.get(dibujo));
                }
            }
        }
        assertEquals(1, graficos.size(), "Gráficos del informe");
        return graficos.get(0);
    }

    private static List<String> textos(JasperPrint impreso) {
        List<String> textos = new ArrayList<>();
        for (JRPrintPage pagina : impreso.getPages()) {
            for (JRPrintElement elemento : pagina.getElements()) {
                if (elemento instanceof JRPrintText texto) {
                    textos.add(texto.getFullText());
                }
            }
        }
        return textos;
    }

    private static int valor(PiePlot circular, String estado) {
        return circular.getDataset().getValue(estado).intValue();
    }

    @Test
    void elGraficoCambiaConCadaFiltro() throws Exception {
        comprobar(dosAlmacenes, SIN_FILTROS, 4, 0, 1);
        comprobar(dosAlmacenes, porAlmacen(1), 2, 0, 1);
        comprobar(dosAlmacenes, porAlmacen(2), 2, 0, 0);
        comprobar(ochoProductos,
                porEstado(EstadoStock.BAJO, EstadoStock.AGOTADO), 0, 2, 2);
        comprobar(dosAlmacenes, SIN_FILTROS, 4, 0, 1);
    }

    private static FiltrosInventario porAlmacen(int almacen) {
        return new FiltrosInventario(
                almacen, null, null, null, true, null, null);
    }

    private static FiltrosInventario porEstado(EstadoStock... estados) {
        return new FiltrosInventario(
                null, null, null, Set.of(estados), true, null, null);
    }

    @Test
    void elGraficoCambiaAlModificarLasExistencias() throws Exception {
        comprobar(List.of(registro(25)), SIN_FILTROS, 1, 0, 0);
        comprobar(List.of(registro(5)), SIN_FILTROS, 0, 1, 0);
        comprobar(List.of(registro(0)), SIN_FILTROS, 0, 0, 1);
    }

    private static RegistroInventario registro(int existencias) {
        return new RegistroInventario("PR-100", "Producto de prueba",
                1, "Principal", 11, 1, existencias, existencias, 20, true);
    }

    @Test
    void cadaProductoSeAgrupaEnSuEstado() throws Exception {
        comprobar(List.of(registro(0), registro(1), registro(19),
                registro(20), registro(21)), SIN_FILTROS, 2, 2, 1);
    }

    @Test
    void lasEtiquetasMuestranNombreCantidadYPorcentaje() throws Exception {
        PiePlot circular = circular(generar(ochoProductos, SIN_FILTROS));

        assertEquals("En stock: 4 (50%)", etiqueta(circular, "En stock"));
        assertEquals("Stock bajo: 2 (25%)", etiqueta(circular, "Stock bajo"));
        assertEquals("Sin stock: 2 (25%)", etiqueta(circular, "Sin stock"));
    }

    private static String etiqueta(PiePlot circular, String estado) {
        return circular.getLabelGenerator()
                .generateSectionLabel(circular.getDataset(), estado)
                .replaceAll("[\\s\\u00A0]+%", "%");
    }

    @Test
    void elTituloLasEtiquetasYLaLeyendaSonLegibles() throws Exception {
        JFreeChart grafico = grafico(generar(ochoProductos, SIN_FILTROS));
        PiePlot circular = (PiePlot) grafico.getPlot();

        assertEquals("Productos por estado", grafico.getTitle().getText());
        assertTrue(grafico.getTitle().getFont().getSize() >= 10);
        assertTrue(circular.getLabelFont().getSize() >= 8);
        assertTrue(grafico.getLegend().getItemFont().getSize() >= 9);
        assertTrue(contraste(grafico.getTitle().getPaint()) >= 4.5);
        assertTrue(contraste(circular.getLabelPaint()) >= 4.5);
        assertTrue(contraste(grafico.getLegend().getItemPaint()) >= 4.5);
    }

    private static double contraste(Object color) {
        return 1.05 / (luminancia((Color) color) + 0.05);
    }

    private static double luminancia(Color color) {
        return 0.2126 * canal(color.getRed())
                + 0.7152 * canal(color.getGreen())
                + 0.0722 * canal(color.getBlue());
    }

    private static double canal(int valor) {
        double c = valor / 255.0;
        return c <= 0.04045 ? c / 12.92 : Math.pow((c + 0.055) / 1.055, 2.4);
    }

    @Test
    void losColoresSonLosDeStockScanYCoincidenConLaLeyenda() throws Exception {
        comprobarColores(generar(ochoProductos, SIN_FILTROS));
        comprobarColores(generar(ochoProductos, porEstado(EstadoStock.AGOTADO)));
    }

    private static void comprobarColores(JasperPrint impreso) throws Exception {
        PiePlot circular = circular(impreso);
        LegendItemCollection leyenda = circular.getLegendItems();
        List<String> estados = List.of("En stock", "Stock bajo", "Sin stock");
        List<Color> colores = List.of(new Color(0x27AE60),
                new Color(0xF39C12), new Color(0xE74C3C));

        assertEquals(3, leyenda.getItemCount());
        for (int i = 0; i < estados.size(); i++) {
            assertEquals(colores.get(i), circular.getSectionPaint(estados.get(i)));
            assertEquals(estados.get(i), leyenda.get(i).getLabel());
            assertEquals(colores.get(i), leyenda.get(i).getFillPaint());
        }
    }

    @Test
    void sinResultadosNoHayGraficoNiExcepciones() throws Exception {
        assertTrue(generar(dosAlmacenes, porAlmacen(99)).getPages().isEmpty());
        assertTrue(generar(List.of(), SIN_FILTROS).getPages().isEmpty());
    }

    @Test
    void trasUnaConsultaSinResultadosElGraficoVuelveAGenerarse() throws Exception {
        assertTrue(generar(dosAlmacenes, porAlmacen(99)).getPages().isEmpty());
        comprobar(dosAlmacenes, SIN_FILTROS, 4, 0, 1);
    }
}
