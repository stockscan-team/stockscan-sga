package com.stockscan.service.filtros;

import com.stockscan.service.ServicioInformeInventario;
import com.stockscan.service.TareaInformeInventario;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import javax.swing.SwingUtilities;
import net.sf.jasperreports.engine.JRPrintElement;
import net.sf.jasperreports.engine.JRPrintPage;
import net.sf.jasperreports.engine.JRPrintText;
import net.sf.jasperreports.engine.JasperPrint;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas de la conexión entre los filtros y el servicio de informes.
 *
 * @author Ángel Luis Sánchez
 */
class InformeInventarioFiltradoTest {

    private static final ZoneId ZONA = ZoneId.of("Europe/Madrid");

    private final InformeInventarioFiltrado informe = new InformeInventarioFiltrado(
            new FiltroInventario(), new ServicioInformeInventario(), ZONA);

    private final List<RegistroInventario> datos =
            EjemploFiltrosInventario.datosPrueba();

    private InputStream plantilla() {
        return getClass().getResourceAsStream("/reports/InventarioPrueba.jrxml");
    }

    private static String texto(JasperPrint impreso) {
        StringBuilder resultado = new StringBuilder();
        for (JRPrintPage pagina : impreso.getPages()) {
            for (JRPrintElement elemento : pagina.getElements()) {
                if (elemento instanceof JRPrintText textoImpreso) {
                    resultado.append(textoImpreso.getFullText()).append('\n');
                }
            }
        }
        return resultado.toString();
    }

    private static List<Object> codigos(InformeInventarioFiltrado.Preparacion p) {
        return p.filas().stream().map(fila -> (Object) fila.get("codigo")).toList();
    }

    private static FiltrosInventario reposicionPrincipal() {
        return new FiltrosInventario(1, null, null,
                Set.of(EstadoStock.BAJO, EstadoStock.AGOTADO), false, null, null);
    }

    @Test
    void sinFiltrosEnviaTodosLosRegistros() {
        InformeInventarioFiltrado.Preparacion p =
                informe.preparar(datos, FiltrosInventario.sinFiltros());

        assertEquals(datos.size(), p.filas().size());
        assertFalse(p.sinResultados());
        assertEquals(List.of("NORMAL", "BAJO", "AGOTADO"),
                p.parametros().get("ESTADOS_STOCK"));
        assertNull(p.parametros().get("ID_ALMACEN"));
        assertEquals(Boolean.TRUE, p.parametros().get("INCLUIR_INACTIVOS"));
    }

    @Test
    void filasYParametrosCoincidenConLosFiltros() {
        InformeInventarioFiltrado.Preparacion p =
                informe.preparar(datos, reposicionPrincipal());

        assertEquals(List.of("PR-002", "PR-003", "PR-006"), codigos(p));
        assertEquals(1, p.parametros().get("ID_ALMACEN"));
        assertEquals(List.of("BAJO", "AGOTADO"), p.parametros().get("ESTADOS_STOCK"));
        assertEquals(Boolean.FALSE, p.parametros().get("INCLUIR_INACTIVOS"));
        assertEquals("Almacén 1 · Todas las categorías · Estado: Bajo mínimo, Agotado",
                p.parametros().get("RESUMEN_FILTROS"));
    }

    @Test
    void fechasSeConviertenEnParametrosTipados() {
        LocalDate desde = LocalDate.of(2026, 12, 1);
        LocalDate hasta = LocalDate.of(2026, 12, 15);
        FiltrosInventario filtros = new FiltrosInventario(
                null, null, null, null, true, desde, hasta);

        Map<String, Object> parametros = informe.preparar(datos, filtros).parametros();

        assertInstanceOf(Date.class, parametros.get("FECHA_DESDE"));
        assertEquals(desde.atStartOfDay(ZONA).toEpochSecond(),
                parametros.get("FECHA_DESDE_SEG"));
        assertEquals(hasta.plusDays(1).atStartOfDay(ZONA).toEpochSecond(),
                parametros.get("FECHA_HASTA_SEG"));
        assertTrue(((String) parametros.get("RESUMEN_FILTROS"))
                .startsWith("Del 01/12/2026 al 15/12/2026"));
    }

    @Test
    void sinCoincidenciasSeMarcaSinResultados() {
        FiltrosInventario filtros = new FiltrosInventario(
                99, null, null, null, true, null, null);

        assertTrue(informe.preparar(datos, filtros).sinResultados());
    }

    @Test
    void fechaFuturaSeRechazaAntesDeGenerar() {
        LocalDate manana = LocalDate.now(ZONA).plusDays(1);
        FiltrosInventario filtros = new FiltrosInventario(
                null, null, null, null, true, manana, manana);

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> informe.crearTarea(this::plantilla, datos, filtros,
                        new ReceptorPrueba()));
        assertEquals("La fecha de fin no puede ser posterior a hoy.", error.getMessage());
    }

    @Test
    void generaInformeConLasFilasFiltradasYElResumen() throws Exception {
        try (InputStream entrada = plantilla()) {
            JasperPrint impreso = informe.generar(entrada, datos, reposicionPrincipal());
            String contenido = texto(impreso);

            assertEquals(1, impreso.getPages().size());
            assertTrue(contenido.contains("Guantes"));
            assertTrue(contenido.contains("Tuercas"));
            assertFalse(contenido.contains("Tornillos M6"));
            assertFalse(contenido.contains("Cinta"));
            assertTrue(contenido.contains("3 posiciones producto / almacén"));
            assertTrue(contenido.contains(
                    "Filtros: Almacén 1 · Todas las categorías · Estado: Bajo mínimo, Agotado"));
        }
    }

    @Test
    void generaInformeVacioSinExcepciones() throws Exception {
        FiltrosInventario filtros = new FiltrosInventario(
                99, null, null, null, true, null, null);
        try (InputStream entrada = plantilla()) {
            assertTrue(informe.generar(entrada, datos, filtros).getPages().isEmpty());
        }
    }

    @Test
    void tareaEntregaElInformeFiltradoEnElEdt() throws Exception {
        ReceptorPrueba receptor = new ReceptorPrueba();
        TareaInformeInventario tarea = informe.crearTarea(
                this::plantilla, datos, reposicionPrincipal(), receptor);

        tarea.execute();

        assertTrue(receptor.terminado.await(30, TimeUnit.SECONDS));
        assertNull(receptor.error);
        assertTrue(receptor.edt);
        assertTrue(texto(receptor.informe).contains("3 posiciones producto / almacén"));
    }

    private static class ReceptorPrueba implements TareaInformeInventario.Receptor {
        final CountDownLatch terminado = new CountDownLatch(1);
        volatile JasperPrint informe;
        volatile Throwable error;
        volatile boolean edt;

        @Override
        public void completado(JasperPrint resultado) {
            informe = resultado;
            finalizar();
        }

        @Override
        public void fallido(Throwable causa) {
            error = causa;
            finalizar();
        }

        @Override
        public void cancelado() {
            finalizar();
        }

        private void finalizar() {
            edt = SwingUtilities.isEventDispatchThread();
            terminado.countDown();
        }
    }
}
