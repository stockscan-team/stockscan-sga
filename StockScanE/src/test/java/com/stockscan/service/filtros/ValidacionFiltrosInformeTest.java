package com.stockscan.service.filtros;

import java.io.InputStream;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import net.sf.jasperreports.engine.JRPrintElement;
import net.sf.jasperreports.engine.JRPrintPage;
import net.sf.jasperreports.engine.JRPrintText;
import net.sf.jasperreports.engine.JasperPrint;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Validación de los filtros, las selecciones vacías y las consultas sin
 * resultados del informe de inventario.
 *
 * @author Carmen Monge Montes
 */
class ValidacionFiltrosInformeTest {

    private final InformeInventarioFiltrado informe = new InformeInventarioFiltrado();

    private final List<RegistroInventario> datos =
            EjemploFiltrosInventario.datosPrueba();

    @Test
    void cadaEstadoDevuelveSoloSusProductos() {
        assertEquals(List.of("PR-001"), codigos(porEstado(EstadoStock.NORMAL)));
        assertEquals(List.of("PR-002", "PR-004", "PR-005", "PR-006"),
                codigos(porEstado(EstadoStock.BAJO)));
        assertEquals(List.of("PR-003"), codigos(porEstado(EstadoStock.AGOTADO)));
    }

    private static FiltrosInventario porEstado(EstadoStock estado) {
        return new FiltrosInventario(
                null, null, null, Set.of(estado), true, null, null);
    }

    private List<String> codigos(FiltrosInventario filtros) {
        return informe.preparar(datos, filtros).filas().stream()
                .map(fila -> (String) fila.get("codigo"))
                .toList();
    }

    @Test
    void elInformeImprimeLasMismasFilasQueElFiltro() throws Exception {
        FiltrosInventario filtros = new FiltrosInventario(
                1, 12, null, Set.of(EstadoStock.BAJO), false, null, null);

        assertEquals(List.of("PR-002", "PR-006"), codigos(filtros));
        assertEquals(List.of("PR-002", "PR-006"), codigosImpresos(generar(filtros)));
    }

    private JasperPrint generar(FiltrosInventario filtros) throws Exception {
        try (InputStream plantilla = getClass().getResourceAsStream(
                "/reports/InventarioPrueba.jrxml")) {
            return informe.generar(plantilla, datos, filtros);
        }
    }

    private static List<String> codigosImpresos(JasperPrint impreso) {
        List<String> codigos = new ArrayList<>();
        for (JRPrintPage pagina : impreso.getPages()) {
            for (JRPrintElement elemento : pagina.getElements()) {
                if (elemento instanceof JRPrintText texto
                        && texto.getFullText().startsWith("PR-")) {
                    codigos.add(texto.getFullText());
                }
            }
        }
        return codigos;
    }

    @Test
    void sinFiltrosElInformeImprimeTodosLosRegistros() throws Exception {
        assertEquals(
                List.of("PR-001", "PR-002", "PR-003", "PR-004", "PR-005", "PR-006"),
                codigosImpresos(generar(FiltrosInventario.sinFiltros())));
    }

    @Test
    void lasSeleccionesVaciasNoRestringen() {
        FiltrosInventario todoVacio = new FiltrosInventario(
                null, null, null, null, true, null, null);
        FiltrosInventario soloAlmacen = new FiltrosInventario(
                1, null, null, null, true, null, null);

        assertEquals(FiltrosInventario.sinFiltros(), todoVacio);
        assertEquals(6, codigos(todoVacio).size());
        assertEquals(List.of("PR-001", "PR-002", "PR-003", "PR-005", "PR-006"),
                codigos(soloAlmacen));
    }

    @Test
    void lasSeleccionesIncompletasSeRechazanConUnMensaje() {
        LocalDate dia = LocalDate.of(2026, 12, 1);

        assertEquals("Selecciona al menos un estado del stock.",
                mensajeDeError(null, null, Set.of(), null, null));
        assertEquals("Selecciona un almacén para filtrar por ubicación.",
                mensajeDeError(null, 11, null, null, null));
        assertEquals("Indica las dos fechas o deja ambas sin seleccionar.",
                mensajeDeError(null, null, null, dia, null));
        assertEquals("Indica las dos fechas o deja ambas sin seleccionar.",
                mensajeDeError(null, null, null, null, dia));
    }

    private static String mensajeDeError(Integer almacen, Integer ubicacion,
            Set<EstadoStock> estados, LocalDate desde, LocalDate hasta) {
        return assertThrows(IllegalArgumentException.class,
                () -> new FiltrosInventario(almacen, ubicacion, null,
                        estados, true, desde, hasta)).getMessage();
    }

    @Test
    void todosLosFiltrosALaVezDevuelvenSoloLaCoincidencia() {
        FiltrosInventario filtros = new FiltrosInventario(
                1, 11, 2, Set.of(EstadoStock.AGOTADO), false, null, null);

        assertEquals(List.of("PR-003"), codigos(filtros));
    }

    @Test
    void cualquierCombinacionFuncionaSinExcepciones() {
        int combinaciones = 0;

        for (Integer almacen : Arrays.asList(null, 1, 2, 99)) {
            for (Integer ubicacion : Arrays.asList(null, 11, 12, 21)) {
                if (almacen == null && ubicacion != null) {
                    continue;
                }
                for (Integer categoria : Arrays.asList(null, 1, 2, 3)) {
                    for (Set<EstadoStock> estados : combinacionesDeEstados()) {
                        for (boolean inactivos : new boolean[] {true, false}) {
                            FiltrosInventario filtros = new FiltrosInventario(
                                    almacen, ubicacion, categoria,
                                    estados, inactivos, null, null);

                            assertEquals(esperados(filtros), codigos(filtros),
                                    filtros.toString());
                            combinaciones++;
                        }
                    }
                }
            }
        }

        assertEquals(728, combinaciones);
    }

    private static List<Set<EstadoStock>> combinacionesDeEstados() {
        return List.of(
                Set.of(EstadoStock.NORMAL),
                Set.of(EstadoStock.BAJO),
                Set.of(EstadoStock.AGOTADO),
                Set.of(EstadoStock.NORMAL, EstadoStock.BAJO),
                Set.of(EstadoStock.NORMAL, EstadoStock.AGOTADO),
                Set.of(EstadoStock.BAJO, EstadoStock.AGOTADO),
                Set.of(EstadoStock.values()));
    }

    private List<String> esperados(FiltrosInventario f) {
        return datos.stream()
                .filter(r -> f.idAlmacen() == null || f.idAlmacen().equals(r.idAlmacen()))
                .filter(r -> f.idUbicacion() == null || f.idUbicacion().equals(r.idUbicacion()))
                .filter(r -> f.idCategoria() == null || f.idCategoria().equals(r.idCategoria()))
                .filter(r -> f.estados().contains(r.estado()))
                .filter(r -> f.incluirInactivos() || r.activo())
                .map(RegistroInventario::codigo)
                .toList();
    }

    @Test
    void lasConsultasSinResultadosNoLanzanExcepciones() throws Exception {
        List<FiltrosInventario> consultas = List.of(
                new FiltrosInventario(99, null, null, null, true, null, null),
                new FiltrosInventario(2, 11, null, null, true, null, null),
                new FiltrosInventario(null, null, 3, null, true, null, null),
                new FiltrosInventario(2, null, null,
                        Set.of(EstadoStock.NORMAL), true, null, null));

        for (FiltrosInventario filtros : consultas) {
            assertTrue(informe.preparar(datos, filtros).sinResultados());
            assertTrue(generar(filtros).getPages().isEmpty());
        }
    }

    @Test
    void unInventarioVacioNoLanzaExcepciones() {
        assertTrue(informe.preparar(List.of(), FiltrosInventario.sinFiltros())
                .sinResultados());
    }

    @Test
    void losFiltrosSePuedenModificarYAplicarDeNuevo() throws Exception {
        FiltrosInventario sinCoincidencias = new FiltrosInventario(
                99, null, null, null, true, null, null);
        FiltrosInventario secundario = new FiltrosInventario(
                2, null, null, null, true, null, null);

        assertEquals(6, codigosImpresos(generar(FiltrosInventario.sinFiltros())).size());
        assertTrue(generar(sinCoincidencias).getPages().isEmpty());
        assertEquals(List.of("PR-004"), codigosImpresos(generar(secundario)));
        assertEquals(6, codigosImpresos(generar(FiltrosInventario.sinFiltros())).size());
    }
}