package com.stockscan.view.components;

import com.stockscan.service.filtros.FiltrosInventario;
import com.stockscan.service.graficos.EjemploInformeStockReposicion;
import com.stockscan.service.graficos.InformeStockReposicion;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import net.sf.jasperreports.engine.JasperPrint;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas de la apertura del informe en JasperViewer.
 *
 * <p>El visor real se sustituye por uno de prueba para poder ejecutar las
 * pruebas sin pantalla.</p>
 *
 * @author Ángel Luis Sánchez
 */
class AbridorInformeStockTest {

    /** Registra lo que la interfaz habría mostrado. */
    private static class Registro implements AbridorInformeStock.Visor,
            AbridorInformeStock.Avisos {
        final CountDownLatch terminado = new CountDownLatch(1);
        volatile JasperPrint mostrado;
        volatile Boolean visorEnEdt;
        volatile String aviso;
        volatile String error;
        volatile Boolean finEnEdt;

        @Override
        public void mostrar(JasperPrint informe) {
            mostrado = informe;
            visorEnEdt = SwingUtilities.isEventDispatchThread();
        }

        @Override
        public void sinResultados(String mensaje) {
            aviso = mensaje;
        }

        @Override
        public void error(String mensaje) {
            error = mensaje;
        }

        void fin() {
            finEnEdt = SwingUtilities.isEventDispatchThread();
            terminado.countDown();
        }
    }

    private static SwingWorker<JasperPrint, Void> abrirEnEdt(
            AbridorInformeStock abridor, FiltrosInventario filtros,
            Registro registro) throws Exception {
        AtomicReference<SwingWorker<JasperPrint, Void>> tarea = new AtomicReference<>();
        SwingUtilities.invokeAndWait(() -> tarea.set(abridor.abrir(
                EjemploInformeStockReposicion.datosPrueba(), filtros,
                "Responsable de almacén", registro::fin)));
        return tarea.get();
    }

    @Test
    void generaEnSegundoPlanoYAbreElVisorEnElEdt() throws Exception {
        CountDownLatch generando = new CountDownLatch(1);
        CountDownLatch continuar = new CountDownLatch(1);
        AtomicReference<Boolean> generacionEnEdt = new AtomicReference<>();

        InformeStockReposicion informe = new InformeStockReposicion() {
            @Override
            public JasperPrint generar(Preparacion preparacion) throws java.io.IOException,
                    net.sf.jasperreports.engine.JRException {
                generacionEnEdt.set(SwingUtilities.isEventDispatchThread());
                generando.countDown();
                try {
                    assertTrue(continuar.await(20, TimeUnit.SECONDS));
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                }
                return super.generar(preparacion);
            }
        };
        Registro registro = new Registro();
        AbridorInformeStock abridor = new AbridorInformeStock(informe, registro, registro);

        SwingWorker<JasperPrint, Void> tarea =
                abrirEnEdt(abridor, FiltrosInventario.sinFiltros(), registro);
        assertNotNull(tarea);

        try {
            assertTrue(generando.await(30, TimeUnit.SECONDS));
            CountDownLatch evento = new CountDownLatch(1);
            SwingUtilities.invokeLater(evento::countDown);
            assertTrue(evento.await(2, TimeUnit.SECONDS),
                    "La interfaz debe responder mientras se genera el informe.");
            assertNull(registro.mostrado);
        } finally {
            continuar.countDown();
        }

        assertTrue(registro.terminado.await(60, TimeUnit.SECONDS));
        assertFalse(generacionEnEdt.get());
        assertNotNull(registro.mostrado);
        assertEquals(1, registro.mostrado.getPages().size());
        assertTrue(registro.visorEnEdt);
        assertTrue(registro.finEnEdt);
        assertNull(registro.aviso);
        assertNull(registro.error);
    }

    @Test
    void sinResultadosAvisaYNoAbreElVisor() throws Exception {
        Registro registro = new Registro();
        AbridorInformeStock abridor = new AbridorInformeStock(
                new InformeStockReposicion(), registro, registro);
        FiltrosInventario inexistente = new FiltrosInventario(
                99, null, null, null, true, null, null);

        assertNull(abrirEnEdt(abridor, inexistente, registro));
        assertTrue(registro.terminado.await(5, TimeUnit.SECONDS));
        assertEquals(InformeStockReposicion.AVISO_SIN_RESULTADOS, registro.aviso);
        assertNull(registro.mostrado);
        assertNull(registro.error);
    }

    @Test
    void filtrosNoValidosMuestranElErrorSinGenerar() throws Exception {
        Registro registro = new Registro();
        AbridorInformeStock abridor = new AbridorInformeStock(
                new InformeStockReposicion(), registro, registro);
        LocalDate hoy = LocalDate.now();
        FiltrosInventario futuro = new FiltrosInventario(
                null, null, null, null, true, hoy, hoy.plusDays(1));

        assertNull(abrirEnEdt(abridor, futuro, registro));
        assertEquals("La fecha de fin no puede ser posterior a hoy.", registro.error);
        assertNull(registro.mostrado);
    }

    @Test
    void unFalloAlGenerarSeMuestraComoError() throws Exception {
        InformeStockReposicion falla = new InformeStockReposicion() {
            @Override
            public JasperPrint generar(Preparacion preparacion) {
                throw new IllegalStateException("plantilla dañada");
            }
        };
        Registro registro = new Registro();
        AbridorInformeStock abridor = new AbridorInformeStock(falla, registro, registro);

        assertNotNull(abrirEnEdt(abridor, FiltrosInventario.sinFiltros(), registro));
        assertTrue(registro.terminado.await(30, TimeUnit.SECONDS));
        assertEquals("No se pudo generar el informe: plantilla dañada", registro.error);
        assertNull(registro.mostrado);
        assertTrue(registro.finEnEdt);
    }

    @Test
    void soloSePuedePedirDesdeElEdt() {
        Registro registro = new Registro();
        AbridorInformeStock abridor = new AbridorInformeStock(
                new InformeStockReposicion(), registro, registro);

        assertThrows(IllegalStateException.class, () -> abridor.abrir(
                List.of(), FiltrosInventario.sinFiltros(), "Ana", null));
    }
}
