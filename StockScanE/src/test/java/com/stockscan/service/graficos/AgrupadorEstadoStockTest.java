package com.stockscan.service.graficos;

import com.stockscan.service.filtros.EstadoStock;
import com.stockscan.service.filtros.FiltroInventario;
import com.stockscan.service.filtros.FiltrosInventario;
import com.stockscan.service.filtros.RegistroInventario;
import com.stockscan.service.totales.CalculadoraInventario;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas de los contadores y las filas del informe de stock y reposición.
 *
 * @author Ángel Luis Sánchez
 */
class AgrupadorEstadoStockTest {

    private final AgrupadorEstadoStock agrupador = new AgrupadorEstadoStock();

    private final List<RegistroInventario> datos =
            EjemploInformeStockReposicion.datosPrueba();

    @Test
    void cuentaLosProductosDeCadaEstado() {
        assertEquals(new ResumenEstadoStock(8, 4, 2, 2, 399L),
                agrupador.contar(datos));
    }

    @Test
    void lasUnidadesCoincidenConLaCalculadoraDelInventario() {
        assertEquals(
                new CalculadoraInventario().calcular(datos).totalUnidades(),
                agrupador.contar(datos).totalUnidades());
    }

    @Test
    void losPorcentajesCoincidenConElDisenoDeElena() {
        ResumenEstadoStock resumen = agrupador.contar(datos);

        assertEquals(50, resumen.porcentaje(EstadoStock.NORMAL));
        assertEquals(25, resumen.porcentaje(EstadoStock.BAJO));
        assertEquals(25, resumen.porcentaje(EstadoStock.AGOTADO));
    }

    @Test
    void redondeaLosPorcentajesComoElGrafico() {
        ResumenEstadoStock resumen = agrupador.contar(
                EjemploInformeStockReposicion.datosVariasPaginas());

        assertEquals(new ResumenEstadoStock(40, 25, 10, 5, 1630L), resumen);
        assertEquals(62, resumen.porcentaje(EstadoStock.NORMAL));
        assertEquals(25, resumen.porcentaje(EstadoStock.BAJO));
        assertEquals(12, resumen.porcentaje(EstadoStock.AGOTADO));
    }

    @Test
    void cuentaSoloLosRegistrosFiltrados() {
        FiltrosInventario reposicion = new FiltrosInventario(
                null, null, null,
                Set.of(EstadoStock.BAJO, EstadoStock.AGOTADO),
                true, null, null);

        List<RegistroInventario> seleccion =
                new FiltroInventario().filtrar(datos, reposicion);

        assertEquals(new ResumenEstadoStock(4, 0, 2, 2, 22L),
                agrupador.contar(seleccion));
    }

    @Test
    void sinRegistrosDevuelveContadoresACero() {
        ResumenEstadoStock resumen = agrupador.contar(Collections.emptyList());

        assertTrue(resumen.vacio());
        assertEquals(0, resumen.porcentaje(EstadoStock.NORMAL));
        assertTrue(agrupador.camposInforme(Collections.emptyList()).isEmpty());
    }

    @Test
    void preparaUnaFilaPorRegistroConSusCampos() {
        List<Map<String, ?>> filas = agrupador.camposInforme(datos);

        assertEquals(datos.size(), filas.size());
        assertEquals(Map.of(
                "codigo", "ART-002",
                "producto", "Tuerca hexagonal M8",
                "almacen", "Principal",
                "existencias", 18,
                "stockMinimo", 20,
                "estado", "Stock bajo"), filas.get(1));
        assertInstanceOf(Integer.class, filas.get(0).get("existencias"));
        assertInstanceOf(Integer.class, filas.get(0).get("stockMinimo"));
    }

    @Test
    void lasEtiquetasDeLasFilasCoincidenConLosContadores() {
        List<Map<String, ?>> filas = agrupador.camposInforme(datos);
        ResumenEstadoStock resumen = agrupador.contar(datos);

        for (EstadoStock estado : EstadoStock.values()) {
            String etiqueta = AgrupadorEstadoStock.etiqueta(estado);
            long filasConEstado = filas.stream()
                    .filter(fila -> etiqueta.equals(fila.get("estado")))
                    .count();
            assertEquals(resumen.productos(estado), filasConEstado, etiqueta);
        }
    }

    @Test
    void usaLasEtiquetasDelDiseno() {
        assertEquals("En stock", AgrupadorEstadoStock.etiqueta(EstadoStock.NORMAL));
        assertEquals("Stock bajo", AgrupadorEstadoStock.etiqueta(EstadoStock.BAJO));
        assertEquals("Sin stock", AgrupadorEstadoStock.etiqueta(EstadoStock.AGOTADO));
    }

    @Test
    void conservaElOrdenYNoModificaLaColeccion() {
        List<RegistroInventario> copia = new ArrayList<>(datos);
        List<Map<String, ?>> filas = agrupador.camposInforme(copia);

        assertEquals(datos, copia);
        for (int i = 0; i < datos.size(); i++) {
            assertEquals(datos.get(i).codigo(), filas.get(i).get("codigo"));
        }
    }

    @Test
    void rechazaColeccionYRegistrosNull() {
        List<RegistroInventario> conNull = new ArrayList<>(datos);
        conNull.add(null);

        assertThrows(NullPointerException.class, () -> agrupador.contar(null));
        assertThrows(NullPointerException.class, () -> agrupador.contar(conNull));
        assertThrows(NullPointerException.class, () -> agrupador.camposInforme(null));
        assertThrows(NullPointerException.class, () -> agrupador.camposInforme(conNull));
    }

    @Test
    void elResumenRechazaContadoresIncoherentes() {
        assertThrows(IllegalArgumentException.class,
                () -> new ResumenEstadoStock(5, 4, 2, 2, 10L));
        assertThrows(IllegalArgumentException.class,
                () -> new ResumenEstadoStock(-1, 0, 0, 0, 0L));
    }
}
