package com.stockscan.service.totales;

import com.stockscan.service.filtros.EjemploFiltrosInventario;
import com.stockscan.service.filtros.EstadoStock;
import com.stockscan.service.filtros.FiltrosInventario;
import com.stockscan.service.filtros.RegistroInventario;
import com.stockscan.service.graficos.EjemploInformeStockReposicion;
import com.stockscan.service.graficos.InformeStockReposicion;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.sf.jasperreports.engine.JRPrintElement;
import net.sf.jasperreports.engine.JRPrintPage;
import net.sf.jasperreports.engine.JRPrintText;
import net.sf.jasperreports.engine.JasperPrint;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Verificación de los totales impresos en el informe de stock con valores
 * calculados a mano a partir de los datos originales.
 *
 * @author Carmen Monge Montes
 */
class VerificacionTotalesInformeTest {

    private static final FiltrosInventario SIN_FILTROS =
            FiltrosInventario.sinFiltros();

    private final InformeStockReposicion informe = new InformeStockReposicion();

    private final List<RegistroInventario> dosAlmacenes =
            EjemploTotalesInventario.datosPrueba();

    private final List<RegistroInventario> ochoProductos =
            EjemploInformeStockReposicion.datosPrueba();

    private final List<RegistroInventario> cuarentaProductos =
            EjemploInformeStockReposicion.datosVariasPaginas();

    private final List<RegistroInventario> conInactivo =
            EjemploFiltrosInventario.datosPrueba();

    @Test
    void unProductoEnDosAlmacenesSeCuentaUnaVez() throws Exception {
        comprobar(dosAlmacenes, SIN_FILTROS, 4, 213, 5);
    }

    private void comprobar(List<RegistroInventario> datos, FiltrosInventario filtros,
            int productos, long unidades, int registros) throws Exception {
        JasperPrint impreso = generar(datos, filtros);

        assertEquals(productos, numero(impreso, "Total productos: "), "Productos");
        assertEquals(unidades,
                numero(impreso, "Unidades totales en el almacén: "), "Unidades");
        assertEquals(registros, numero(impreso, "En stock: ")
                + numero(impreso, "Stock bajo: ")
                + numero(impreso, "Sin stock: "), "Registros");
    }

    private JasperPrint generar(List<RegistroInventario> datos,
            FiltrosInventario filtros) throws Exception {
        return informe.generar(informe.preparar(datos, filtros, "Carmen"));
    }

    private static long numero(JasperPrint impreso, String etiqueta) {
        List<Long> numeros = numeros(impreso, etiqueta);
        assertEquals(1, numeros.size(), "Apariciones de «" + etiqueta + "»");
        return numeros.get(0);
    }

    private static List<Long> numeros(JasperPrint impreso, String etiqueta) {
        List<Long> numeros = new ArrayList<>();
        for (JRPrintPage pagina : impreso.getPages()) {
            for (JRPrintElement elemento : pagina.getElements()) {
                if (elemento instanceof JRPrintText texto
                        && texto.getFullText().startsWith(etiqueta)) {
                    numeros.add(Long.valueOf(
                            texto.getFullText().substring(etiqueta.length())));
                }
            }
        }
        return numeros;
    }

    @Test
    void losTotalesCoincidenConOtrosConjuntosDeDatos() throws Exception {
        comprobar(ochoProductos, SIN_FILTROS, 8, 399, 8);
        comprobar(cuarentaProductos, SIN_FILTROS, 40, 1630, 40);
        comprobar(conInactivo, SIN_FILTROS, 6, 134, 6);
    }

    @Test
    void losTotalesSeActualizanAlFiltrarPorAlmacen() throws Exception {
        comprobar(dosAlmacenes, porAlmacen(1), 3, 155, 3);
        comprobar(dosAlmacenes, porAlmacen(2), 2, 58, 2);
    }

    private static FiltrosInventario porAlmacen(int almacen) {
        return new FiltrosInventario(
                almacen, null, null, null, true, null, null);
    }

    @Test
    void losTotalesSeActualizanAlFiltrarPorCategoria() throws Exception {
        comprobar(dosAlmacenes, porCategoria(1), 1, 160, 2);
        comprobar(dosAlmacenes, porCategoria(2), 3, 53, 3);
    }

    private static FiltrosInventario porCategoria(int categoria) {
        return new FiltrosInventario(
                null, null, categoria, null, true, null, null);
    }

    @Test
    void losTotalesSeActualizanAlFiltrarPorEstado() throws Exception {
        comprobar(dosAlmacenes, porEstado(EstadoStock.AGOTADO), 1, 0, 1);
        comprobar(ochoProductos,
                porEstado(EstadoStock.BAJO, EstadoStock.AGOTADO), 4, 22, 4);
    }

    private static FiltrosInventario porEstado(EstadoStock... estados) {
        return new FiltrosInventario(
                null, null, null, Set.of(estados), true, null, null);
    }

    @Test
    void losProductosInactivosSoloSumanSiSeIncluyen() throws Exception {
        FiltrosInventario soloActivos = new FiltrosInventario(
                null, null, null, null, false, null, null);

        comprobar(conInactivo, soloActivos, 5, 132, 5);
    }

    @Test
    void alCambiarDeFiltroNoSeAcumulanLosTotales() throws Exception {
        comprobar(dosAlmacenes, SIN_FILTROS, 4, 213, 5);
        comprobar(dosAlmacenes, porAlmacen(1), 3, 155, 3);
        comprobar(dosAlmacenes, SIN_FILTROS, 4, 213, 5);
    }

    @Test
    void sinCoincidenciasNoSeImprimenTotales() throws Exception {
        assertTrue(generar(dosAlmacenes, porAlmacen(99)).getPages().isEmpty());
    }

    @Test
    void elResumenIndicaElNumeroDeRegistros() throws Exception {
        String registros = "Registros producto / almacén: ";

        assertEquals(5, numero(generar(dosAlmacenes, SIN_FILTROS), registros));
        assertEquals(3, numero(generar(dosAlmacenes, porAlmacen(1)), registros));
    }

    @Test
    void elPieCuentaLosProductosDistintosDeCadaPagina() throws Exception {
        String pie = "Productos en esta página: ";

        assertEquals(List.of(4L), numeros(generar(dosAlmacenes, SIN_FILTROS), pie));
        assertEquals(40, numeros(generar(cuarentaProductos, SIN_FILTROS), pie)
                .stream().mapToLong(Long::longValue).sum());
    }
}