package com.stockscan.service.totales;

import com.stockscan.service.filtros.EstadoStock;
import com.stockscan.service.filtros.FiltroInventario;
import com.stockscan.service.filtros.FiltrosInventario;
import com.stockscan.service.filtros.RegistroInventario;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 *
 * @author Álvaro López De San Román
 */
class CalculadoraInventarioTest {

    private final CalculadoraInventario calculadora =
            new CalculadoraInventario();

    private final List<RegistroInventario> datos =
            EjemploTotalesInventario.datosPrueba();

    @Test
    void calculaTotalesSinFiltros() {
        assertEquals(
                new TotalesInventario(4, 213L, 5),
                calculadora.calcular(datos));
    }

    @Test
    void cuentaUnaVezElProductoDeDosAlmacenes() {
        assertEquals(
                new TotalesInventario(1, 160L, 2),
                calculadora.calcular(
                        List.of(datos.get(0), datos.get(3))));
    }

    @Test
    void actualizaTotalesAlFiltrarAlmacen() {
        FiltrosInventario filtros = new FiltrosInventario(
                1, null, null, null, true, null, null);

        List<RegistroInventario> seleccion =
                new FiltroInventario().filtrar(datos, filtros);

        assertEquals(
                new TotalesInventario(3, 155L, 3),
                calculadora.calcular(seleccion));
    }

    @Test
    void cuentaElProductoAgotadoAunqueNoTengaUnidades() {
        FiltrosInventario filtros = new FiltrosInventario(
                null, null, null,
                Set.of(EstadoStock.AGOTADO),
                true, null, null);

        List<RegistroInventario> seleccion =
                new FiltroInventario().filtrar(datos, filtros);

        assertEquals(
                new TotalesInventario(1, 0L, 1),
                calculadora.calcular(seleccion));
    }

    @Test
    void sinCoincidenciasDevuelveCeros() {
        FiltrosInventario filtros = new FiltrosInventario(
                99, null, null, null, true, null, null);

        List<RegistroInventario> seleccion =
                new FiltroInventario().filtrar(datos, filtros);

        assertEquals(
                new TotalesInventario(0, 0L, 0),
                calculadora.calcular(seleccion));
    }

    @Test
    void listaVaciaDevuelveCeros() {
        assertEquals(
                new TotalesInventario(0, 0L, 0),
                calculadora.calcular(List.of()));
    }

    @Test
    void noAcumulaResultadosEntreLlamadas() {
        calculadora.calcular(datos);

        assertEquals(
                new TotalesInventario(1, 35L, 1),
                calculadora.calcular(List.of(datos.get(1))));
    }

    @Test
    void sumaUnidadesSinDesbordarInteger() {
        RegistroInventario primero = new RegistroInventario(
                "A", "Producto",
                1, "Principal", 11, 1,
                Integer.MAX_VALUE, Integer.MAX_VALUE,
                0, true);

        RegistroInventario segundo = new RegistroInventario(
                "A", "Producto",
                2, "Secundario", 21, 1,
                Integer.MAX_VALUE, Integer.MAX_VALUE,
                0, true);

        assertEquals(
                new TotalesInventario(1, 4294967294L, 2),
                calculadora.calcular(List.of(primero, segundo)));
    }

    @Test
    void noModificaLosDatosOriginales() {
        List<RegistroInventario> copia = new ArrayList<>(datos);

        calculadora.calcular(copia);

        assertEquals(datos, copia);
    }

    @Test
    void rechazaColeccionYRegistrosNulos() {
        assertThrows(
                NullPointerException.class,
                () -> calculadora.calcular(null));

        List<RegistroInventario> invalidos = new ArrayList<>();
        invalidos.add(null);

        assertThrows(
                NullPointerException.class,
                () -> calculadora.calcular(invalidos));
    }

    @Test
    void preparaParametrosConNombresYTiposAcordados() {
        Map<String, Object> parametros =
                calculadora.calcular(datos).parametros();

        assertEquals(4, parametros.get("TOTAL_PRODUCTOS"));
        assertEquals(213L, parametros.get("TOTAL_UNIDADES"));
        assertEquals(5, parametros.get("TOTAL_REGISTROS"));

        assertInstanceOf(
                Integer.class, parametros.get("TOTAL_PRODUCTOS"));

        assertInstanceOf(
                Long.class, parametros.get("TOTAL_UNIDADES"));

        assertInstanceOf(
                Integer.class, parametros.get("TOTAL_REGISTROS"));
    }
}