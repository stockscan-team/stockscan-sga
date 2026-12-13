package com.stockscan.service;

import java.io.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import javax.swing.SwingUtilities;
import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.engine.data.JRMapCollectionDataSource;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ServicioInformeInventarioTest {
    private InputStream plantilla() {
        return getClass().getResourceAsStream("/reports/InventarioPrueba.jrxml");
    }

    private String texto(JasperPrint informe) {
        StringBuilder resultado = new StringBuilder();
        for (JRPrintPage pagina : informe.getPages()) {
            for (JRPrintElement elemento : pagina.getElements()) {
                if (elemento instanceof JRPrintText) {
                    resultado.append(((JRPrintText) elemento).getFullText()).append('\n');
                }
            }
        }
        return resultado.toString();
    }

    @Test void generaProductosYTotales() throws Exception {
        try (InputStream entrada = plantilla()) {
            JasperPrint informe = new ServicioInformeInventario().generar(entrada,
                    Collections.emptyMap(), new JRMapCollectionDataSource(EjemploInforme.datosPrueba()));
            String contenido = texto(informe);
            assertEquals(1, informe.getPages().size());
            assertTrue(contenido.contains("Tornillos M6"));
            assertTrue(contenido.contains("Cajas de embalaje"));
            assertTrue(contenido.contains("213\n"));
            assertTrue(contenido.contains("5 posiciones producto / almacén"));
            assertTrue(contenido.contains("Posiciones sin existencias: 1"));
        }
    }

    @Test void fuenteVaciaNoInventaFilas() throws Exception {
        try (InputStream entrada = plantilla()) {
            JasperPrint informe = new ServicioInformeInventario().generar(entrada, null,
                    new JRMapCollectionDataSource(Collections.emptyList()));
            assertTrue(informe.getPages().isEmpty());
        }
    }

    @Test void rechazaEntradasNulas() throws Exception {
        ServicioInformeInventario servicio = new ServicioInformeInventario();
        assertThrows(IllegalArgumentException.class,
                () -> servicio.generar(null, null, new JREmptyDataSource(0)));
        try (InputStream entrada = plantilla()) {
            assertThrows(IllegalArgumentException.class, () -> servicio.generar(entrada, null, null));
        }
    }

    @Test void rechazaGeneracionEnEdt() throws Exception {
        try (InputStream entrada = plantilla()) {
            SwingUtilities.invokeAndWait(() -> assertThrows(IllegalStateException.class,
                    () -> new ServicioInformeInventario().generar(entrada, null, new JREmptyDataSource(0))));
        }
    }

    private static class ReceptorPrueba implements TareaInformeInventario.Receptor {
        final CountDownLatch terminado = new CountDownLatch(1);
        volatile JasperPrint informe;
        volatile Throwable error;
        volatile boolean edt;
        volatile boolean cancelado;
        public void completado(JasperPrint resultado) {
            informe = resultado; finalizar();
        }
        public void fallido(Throwable causa) { error = causa; finalizar(); }
        public void cancelado() { cancelado = true; finalizar(); }
        private void finalizar() {
            edt = SwingUtilities.isEventDispatchThread(); terminado.countDown();
        }
    }

    @Test void workerMantieneEdtDisponibleYCierraFlujo() throws Exception {
        CountDownLatch leyendo = new CountDownLatch(1);
        CountDownLatch continuar = new CountDownLatch(1);
        AtomicBoolean cerrado = new AtomicBoolean();
        AtomicBoolean aperturaEdt = new AtomicBoolean(true);
        ReceptorPrueba receptor = new ReceptorPrueba();
        JRDataSource fuente = new JRDataSource() {
            public boolean next() throws JRException {
                leyendo.countDown();
                try {
                    if (!continuar.await(20, TimeUnit.SECONDS)) throw new JRException("Tiempo de prueba agotado");
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt(); throw new JRException(ex);
                }
                return false;
            }
            public Object getFieldValue(JRField campo) { return null; }
        };
        TareaInformeInventario tarea = new TareaInformeInventario(() -> {
            aperturaEdt.set(SwingUtilities.isEventDispatchThread());
            return new FilterInputStream(plantilla()) {
                public void close() throws IOException { super.close(); cerrado.set(true); }
            };
        }, null, fuente, receptor);
        SwingUtilities.invokeAndWait(tarea::execute);
        try {
            assertTrue(leyendo.await(30, TimeUnit.SECONDS));
            CountDownLatch evento = new CountDownLatch(1);
            SwingUtilities.invokeLater(evento::countDown);
            assertTrue(evento.await(2, TimeUnit.SECONDS), "El EDT debe responder durante el rellenado");
            assertFalse(tarea.isDone());
        } finally { continuar.countDown(); }
        assertTrue(receptor.terminado.await(30, TimeUnit.SECONDS));
        assertFalse(aperturaEdt.get());
        assertTrue(receptor.edt);
        assertNull(receptor.error);
        assertNotNull(receptor.informe);
        assertTrue(cerrado.get());
    }

    @Test void errorDePlantillaSeNotificaSinExitoYCierraFlujo() throws Exception {
        AtomicBoolean cerrado = new AtomicBoolean();
        ReceptorPrueba receptor = new ReceptorPrueba();
        TareaInformeInventario tarea = new TareaInformeInventario(() ->
                new ByteArrayInputStream("<invalido/>".getBytes(java.nio.charset.StandardCharsets.UTF_8)) {
                    public void close() throws IOException { super.close(); cerrado.set(true); }
                }, null, new JREmptyDataSource(0), receptor);
        tarea.execute();
        assertTrue(receptor.terminado.await(30, TimeUnit.SECONDS));
        assertNotNull(receptor.error);
        assertNull(receptor.informe);
        assertTrue(receptor.edt);
        assertTrue(cerrado.get());
    }

    @Test void recursoAusenteSeNotificaComoError() throws Exception {
        ReceptorPrueba receptor = new ReceptorPrueba();
        new TareaInformeInventario(() -> null, null, new JREmptyDataSource(0), receptor).execute();
        assertTrue(receptor.terminado.await(10, TimeUnit.SECONDS));
        assertInstanceOf(IllegalArgumentException.class, receptor.error);
        assertNull(receptor.informe);
        assertTrue(receptor.edt);
    }

    @Test void cancelacionDuranteGeneracionNoNotificaExito() throws Exception {
        CountDownLatch leyendo = new CountDownLatch(1);
        CountDownLatch cerrado = new CountDownLatch(1);
        ReceptorPrueba receptor = new ReceptorPrueba();
        JRDataSource fuente = new JRDataSource() {
            public boolean next() throws JRException {
                leyendo.countDown();
                try {
                    new CountDownLatch(1).await(20, TimeUnit.SECONDS);
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    throw new JRException(ex);
                }
                return false;
            }
            public Object getFieldValue(JRField campo) { return null; }
        };
        TareaInformeInventario tarea = new TareaInformeInventario(() ->
                new FilterInputStream(plantilla()) {
                    public void close() throws IOException {
                        try { super.close(); } finally { cerrado.countDown(); }
                    }
                }, null, fuente, receptor);
        tarea.execute();
        assertTrue(leyendo.await(30, TimeUnit.SECONDS));
        assertTrue(tarea.cancel(true));
        assertTrue(receptor.terminado.await(10, TimeUnit.SECONDS));
        assertTrue(cerrado.await(10, TimeUnit.SECONDS));
        assertTrue(receptor.cancelado);
        assertTrue(receptor.edt);
        assertNull(receptor.informe);
        assertNull(receptor.error);
    }
}
