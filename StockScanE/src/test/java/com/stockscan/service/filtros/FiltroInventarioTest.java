package com.stockscan.service.filtros;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 *
 * @author Álvaro López De San Román
 */
class FiltroInventarioTest {

    private final FiltroInventario servicio = new FiltroInventario();

    private final List<RegistroInventario> datos =
            EjemploFiltrosInventario.datosPrueba();

    private List<String> codigos(FiltrosInventario filtros) {
        return servicio.filtrar(datos, filtros)
                .stream()
                .map(RegistroInventario::codigo)
                .toList();
    }

    @Test
    void sinFiltrosDevuelveTodos() {
        assertEquals(
                datos,
                servicio.filtrar(
                        datos, FiltrosInventario.sinFiltros()));
    }

    @Test
    void filtraAlmacen() {
        FiltrosInventario filtros = new FiltrosInventario(
                2, null, null, null, true, null, null);

        assertEquals(
                List.of("PR-004"),
                codigos(filtros));
    }

    @Test
    void filtraUbicacion() {
        FiltrosInventario filtros = new FiltrosInventario(
                1, 11, null, null, true, null, null);

        assertEquals(
                List.of("PR-001", "PR-003", "PR-005"),
                codigos(filtros));
    }

    @Test
    void filtraCategoria() {
        FiltrosInventario filtros = new FiltrosInventario(
                null, null, 1, null, true, null, null);

        assertEquals(
                List.of("PR-001", "PR-006"),
                codigos(filtros));
    }

    @Test
    void combinaFiltrosYVariosEstados() {
        FiltrosInventario filtros = new FiltrosInventario(
                1, null, 2,
                Set.of(EstadoStock.BAJO, EstadoStock.AGOTADO),
                false, null, null);

        assertEquals(
                List.of("PR-002", "PR-003"),
                codigos(filtros));
    }

    @Test
    void excluyeInactivos() {
        FiltrosInventario filtros = new FiltrosInventario(
                null, null, null, null, false, null, null);

        assertEquals(
                List.of(
                        "PR-001",
                        "PR-002",
                        "PR-003",
                        "PR-004",
                        "PR-006"),
                codigos(filtros));
    }

    @Test
    void devuelveVacioSinCoincidencias() {
        FiltrosInventario filtros = new FiltrosInventario(
                99, null, null, null, true, null, null);

        assertTrue(codigos(filtros).isEmpty());
    }

    @Test
    void aceptaEntradaVacia() {
        List<RegistroInventario> resultado = servicio.filtrar(
                List.of(),
                FiltrosInventario.sinFiltros());

        assertTrue(resultado.isEmpty());
    }

    @Test
    void noModificaLaListaOriginal() {
        List<RegistroInventario> entrada = new ArrayList<>(datos);

        List<RegistroInventario> resultado = servicio.filtrar(
                entrada,
                FiltrosInventario.sinFiltros());

        resultado.clear();

        assertEquals(datos, entrada);
    }

    @Test
    void rechazaEstadosVacios() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new FiltrosInventario(
                        null, null, null, Set.of(),
                        true, null, null));
    }

    @Test
    void rechazaUbicacionSinAlmacen() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new FiltrosInventario(
                        null, 11, null, null,
                        true, null, null));
    }

    @Test
    void estadoUtilizaElTotalDelAlmacen() {
        RegistroInventario registro = new RegistroInventario(
                "PR-007", "Producto",
                1, "Principal", 11, 1,
                0, 20, 10, true);

        assertEquals(
                EstadoStock.NORMAL,
                registro.estado());
    }

    @Test
    void parametrosTienenTiposCorrectos() {
        LocalDate dia = LocalDate.of(2024, 3, 31);
        ZoneId zona = ZoneId.of("Europe/Madrid");

        FiltrosInventario filtros = new FiltrosInventario(
                1, 11, 2,
                Set.of(EstadoStock.BAJO),
                false, dia, dia);

        Map<String, Object> mapa = filtros.parametros(
                zona,
                "Principal · Bajo");

        assertInstanceOf(
                Integer.class, mapa.get("ID_ALMACEN"));

        assertInstanceOf(
                Date.class, mapa.get("FECHA_DESDE"));

        assertInstanceOf(
                Long.class, mapa.get("FECHA_DESDE_SEG"));

        assertInstanceOf(
                Boolean.class, mapa.get("INCLUIR_INACTIVOS"));

        assertEquals(
                List.of("BAJO"),
                mapa.get("ESTADOS_STOCK"));

        assertNull(mapa.get("ID_PROVEEDOR"));

        assertEquals(
                dia.plusDays(1)
                        .atStartOfDay(zona)
                        .toEpochSecond(),
                mapa.get("FECHA_HASTA_SEG"));
    }

    @Test
    void rechazaFechasInvertidas() {
        LocalDate dia = LocalDate.of(2024, 1, 10);

        assertThrows(
                IllegalArgumentException.class,
                () -> new FiltrosInventario(
                        null, null, null, null,
                        true, dia, dia.minusDays(1)));
    }
}