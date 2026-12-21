package com.stockscan.view.components;

import java.awt.Component;
import java.io.InputStream;
import javax.swing.SwingUtilities;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.base.JRBasePrintPage;
import net.sf.jasperreports.swing.JRViewer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.DisabledIf;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Pruebas unitarias para {@link VisorInformePanel}.
 *
 * @author Ángel Luis Sánchez
 */
public class VisorInformePanelTest {

    @Test
    void rechazaRutaVaciaONoExistente() {
        assertThrows(IllegalArgumentException.class,
                () -> VisorInformePanel.abrirRecursoInforme(""));
        assertThrows(IllegalArgumentException.class,
                () -> VisorInformePanel.abrirRecursoInforme("/com/stockscan/reports/inexistente.jasper"));
    }

    @Test
    void cargaRecursoDesdeClasspathConGetResourceAsStream() throws Exception {
        try (InputStream flujo = VisorInformePanel.abrirRecursoInforme("/com/stockscan/view/pages/Logo.png")) {
            assertNotNull(flujo);
        }
    }

    @Test
    @DisabledIf("java.awt.GraphicsEnvironment#isHeadless")
    void integraJRViewerAlMostrarJasperPrint() throws Exception {
        JasperPrint informe = new JasperPrint();
        informe.setPageWidth(595);
        informe.setPageHeight(842);
        // JRViewer abre un diálogo modal si el informe no tiene páginas.
        informe.addPage(new JRBasePrintPage());

        SwingUtilities.invokeAndWait(() -> {
            VisorInformePanel panel = new VisorInformePanel();
            panel.mostrarJasperPrint(informe);

            Component central = panel.getComponent(0);
            assertInstanceOf(JRViewer.class, central);
        });
    }
}
