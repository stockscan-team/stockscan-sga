package com.stockscan.view.events;

import com.stockscan.view.components.ComponenteStockScan;
import com.stockscan.view.components.FeedbackStockScan;
import java.awt.Dimension;
import java.util.ArrayList;
import java.util.List;
import javax.swing.ButtonModel;
import javax.swing.JButton;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class StockScanTest {

    @Test
    void entregaElOrigenElCodigoYElMensaje() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            ComponenteStockScan panel = new ComponenteStockScan();
            List<StockScanEvent> avisos = new ArrayList<>();
            panel.addStockScanListener(avisos::add);
            panel.notificarObservadores("ART-02", "Stock actualizado");
            assertEquals(1, avisos.size());
            StockScanEvent aviso = avisos.get(0);
            assertSame(panel, aviso.getSource());
            assertEquals("ART-02", aviso.getCodigo());
            assertEquals("Stock actualizado", aviso.getMensaje());
        });
    }

    @Test
    void registrarDosVecesEntregaUnSoloAviso() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            ComponenteStockScan panel = new ComponenteStockScan();
            List<StockScanEvent> avisos = new ArrayList<>();
            StockScanListener oyente = avisos::add;
            panel.addStockScanListener(oyente);
            panel.addStockScanListener(oyente);
            panel.notificarObservadores("ART-02", "Alta");
            assertEquals(1, avisos.size());
        });
    }

    @Test
    void retirarUnOyenteConservaLosDemas() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            ComponenteStockScan panel = new ComponenteStockScan();
            List<StockScanEvent> retirado = new ArrayList<>();
            List<StockScanEvent> activo = new ArrayList<>();
            StockScanListener oyente = retirado::add;
            panel.addStockScanListener(oyente);
            panel.addStockScanListener(activo::add);
            panel.notificarObservadores("A", "Antes de la retirada");
            panel.removeStockScanListener(oyente);
            panel.notificarObservadores("B", "Después de la retirada");
            assertEquals(1, retirado.size());
            assertEquals(2, activo.size());
            assertEquals("B", activo.get(1).getCodigo());
        });
    }

    @Test
    void elBotonSoloNotificaAlCompletarLaActivacion() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            JButton boton = new JButton("Confirmar");
            FeedbackStockScan feedback = new FeedbackStockScan();
            List<StockScanEvent> avisos = new ArrayList<>();
            feedback.addStockScanListener(avisos::add);
            feedback.instalar(boton, "CONFIRMAR", null);
            ButtonModel modelo = boton.getModel();
            assertEquals(FeedbackStockScan.Estado.REPOSO, FeedbackStockScan.estado(boton));
            modelo.setRollover(true);
            assertEquals(FeedbackStockScan.Estado.HOVER, FeedbackStockScan.estado(boton));
            modelo.setArmed(true);
            modelo.setPressed(true);
            assertEquals(FeedbackStockScan.Estado.PULSADO, FeedbackStockScan.estado(boton));
            assertTrue(avisos.isEmpty());
            modelo.setPressed(false);
            modelo.setArmed(false);
            assertEquals(1, avisos.size());
            assertEquals("CONFIRMAR", avisos.get(0).getCodigo());
        });
    }

    @Test
    void deshabilitarElBotonImpideElAviso() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            JButton boton = new JButton("Confirmar");
            FeedbackStockScan feedback = new FeedbackStockScan();
            List<StockScanEvent> avisos = new ArrayList<>();
            feedback.addStockScanListener(avisos::add);
            feedback.instalar(boton, "CONFIRMAR", null);
            boton.setEnabled(false);
            boton.doClick(0);
            assertEquals(FeedbackStockScan.Estado.DESHABILITADO, FeedbackStockScan.estado(boton));
            assertTrue(avisos.isEmpty());
            boton.setEnabled(true);
            boton.doClick(0);
            assertEquals(1, avisos.size());
        });
    }

    @Test
    void unTamanoInvalidoConservaElValorAnterior() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            ComponenteStockScan panel = new ComponenteStockScan();
            Dimension valido = new Dimension(300, 100);
            panel.setPreferredSize(valido);
            assertThrows(IllegalArgumentException.class,
                    () -> panel.setPreferredSize(new Dimension(-1, 100)));
            assertEquals(valido, panel.getPreferredSize());
        });
    }
}
