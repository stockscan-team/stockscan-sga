package com.stockscan.service.graficos;

import com.stockscan.service.filtros.EstadoStock;
import com.stockscan.service.filtros.FiltroInventario;
import com.stockscan.service.filtros.FiltrosInventario;
import com.stockscan.service.filtros.RegistroInventario;
import com.stockscan.service.totales.CalculadoraInventario;
import com.stockscan.service.totales.EjemploTotalesInventario;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 *
 * @author Álvaro López De San Román
 */
class AgrupadorInventarioTest {

    private final AgrupadorInventario agrupador =
            new AgrupadorInventario();

    private final List<RegistroInventario> datos =
            EjemploTotalesInventario.datosPrueba();

    @Test
    void agrupaYSumaPorAlmacen() {
        List<DatoGraficoAlmacen> resultado =
                agrupador.agruparPorAlmacen(datos);

        assertEquals(
                List.of(
                        new DatoGraficoAlmacen(1, "Principal", 155L),
                        new DatoGraficoAlmacen(2, "Secundario", 58L)),
                resultado);
    }

    @Test
    void sumaDeGruposCoincideConTotalDelInventario() {
        List<DatoGraficoAlmacen> resultado =
                agrupador.agruparPorAlmacen(datos);

        long suma = 0;

        for (DatoGraficoAlmacen grupo : resultado) {
            suma += grupo.totalUnidades();
        }

        long totalInventario =
                new CalculadoraInventario()
                        .calcular(datos)
                        .totalUnidades();

        assertEquals(totalInventario, suma);
        assertEquals(213L, suma);
    }

    @Test
    void agrupaSoloLosRegistrosFiltrados() {
        FiltrosInventario filtros = new FiltrosInventario(
                1, null, null, null, true, null, null);

        List<RegistroInventario> seleccion =
                new FiltroInventario().filtrar(datos, filtros);

        assertEquals(
                List.of(new DatoGraficoAlmacen(
                        1, "Principal", 155L)),
                agrupador.agruparPorAlmacen(seleccion));
    }

    @Test
    void conservaElGrupoConCeroUnidades() {
        FiltrosInventario filtros = new FiltrosInventario(
                null, null, null,
                Set.of(EstadoStock.AGOTADO),
                true, null, null);

        List<RegistroInventario> seleccion =
                new FiltroInventario().filtrar(datos, filtros);

        assertEquals(
                List.of(new DatoGraficoAlmacen(
                        1, "Principal", 0L)),
                agrupador.agruparPorAlmacen(seleccion));
    }

    @Test
    void sinCoincidenciasDevuelveColeccionVacia() {
        FiltrosInventario filtros = new FiltrosInventario(
                99, null, null, null, true, null, null);

        List<RegistroInventario> seleccion =
                new FiltroInventario().filtrar(datos, filtros);

        assertTrue(
                agrupador.agruparPorAlmacen(seleccion).isEmpty());
    }

    @Test
    void aceptaEntradaVacia() {
        assertTrue(
                agrupador.agruparPorAlmacen(List.of()).isEmpty());
    }

    @Test
    void mantieneElOrdenAunqueCambieLaEntrada() {
        List<RegistroInventario> invertidos =
                new ArrayList<>(datos);

        Collections.reverse(invertidos);

        assertEquals(
                List.of(
                        new DatoGraficoAlmacen(1, "Principal", 155L),
                        new DatoGraficoAlmacen(2, "Secundario", 58L)),
                agrupador.agruparPorAlmacen(invertidos));
    }

    @Test
    void separaAlmacenesConElMismoNombreYOrdenaPorId() {
        RegistroInventario primero = new RegistroInventario(
                "A", "Producto A",
                2, "Central", 21, 1,
                7, 7, 0, true);

        RegistroInventario segundo = new RegistroInventario(
                "B", "Producto B",
                1, "Central", 11, 1,
                5, 5, 0, true);

        assertEquals(
                List.of(
                        new DatoGraficoAlmacen(1, "Central", 5L),
                        new DatoGraficoAlmacen(2, "Central", 7L)),
                agrupador.agruparPorAlmacen(
                        List.of(primero, segundo)));
    }

    @Test
    void rechazaNombresDiferentesParaElMismoAlmacen() {
        RegistroInventario primero = new RegistroInventario(
                "A", "Producto A",
                1, "Principal", 11, 1,
                5, 5, 0, true);

        RegistroInventario segundo = new RegistroInventario(
                "B", "Producto B",
                1, "Otro nombre", 12, 1,
                7, 7, 0, true);

        assertThrows(
                IllegalArgumentException.class,
                () -> agrupador.agruparPorAlmacen(
                        List.of(primero, segundo)));
    }

    @Test
    void sumaCantidadesSuperioresAlMaximoDeInteger() {
        RegistroInventario primero = new RegistroInventario(
                "A", "Producto A",
                1, "Principal", 11, 1,
                Integer.MAX_VALUE, Integer.MAX_VALUE,
                0, true);

        RegistroInventario segundo = new RegistroInventario(
                "B", "Producto B",
                1, "Principal", 11, 1,
                Integer.MAX_VALUE, Integer.MAX_VALUE,
                0, true);

        assertEquals(
                List.of(new DatoGraficoAlmacen(
                        1, "Principal", 4294967294L)),
                agrupador.agruparPorAlmacen(
                        List.of(primero, segundo)));
    }

    @Test
    void noModificaLaColeccionOriginal() {
        List<RegistroInventario> copia = new ArrayList<>(datos);

        agrupador.agruparPorAlmacen(copia);

        assertEquals(datos, copia);
    }

    @Test
    void noAcumulaResultadosEntreLlamadas() {
        agrupador.agruparPorAlmacen(datos);

        assertEquals(
                List.of(new DatoGraficoAlmacen(
                        1, "Principal", 35L)),
                agrupador.agruparPorAlmacen(
                        List.of(datos.get(1))));
    }

    @Test
    void preparaCamposParaElInforme() {
        List<DatoGraficoAlmacen> grupos =
                agrupador.agruparPorAlmacen(datos);

        List<Map<String, ?>> filas =
                agrupador.camposInforme(grupos);

        assertEquals(2, filas.size());

        Map<String, ?> primera = filas.get(0);

        assertEquals(
                Set.of("idAlmacen", "almacen", "totalUnidades"),
                primera.keySet());

        assertEquals(1, primera.get("idAlmacen"));
        assertEquals("Principal", primera.get("almacen"));
        assertEquals(155L, primera.get("totalUnidades"));

        assertInstanceOf(
                Integer.class, primera.get("idAlmacen"));

        assertInstanceOf(
                String.class, primera.get("almacen"));

        assertInstanceOf(
                Long.class, primera.get("totalUnidades"));
    }

    @Test
    void rechazaColeccionYRegistrosNulos() {
        assertThrows(
                NullPointerException.class,
                () -> agrupador.agruparPorAlmacen(null));

        List<RegistroInventario> invalidos = new ArrayList<>();
        invalidos.add(null);

        assertThrows(
                NullPointerException.class,
                () -> agrupador.agruparPorAlmacen(invalidos));
    }
}