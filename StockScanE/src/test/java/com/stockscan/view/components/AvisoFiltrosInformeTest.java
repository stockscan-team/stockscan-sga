package com.stockscan.view.components;

import com.stockscan.service.filtros.EjemploFiltrosInventario;
import com.stockscan.service.filtros.FiltrosInventario;
import com.stockscan.service.filtros.InformeInventarioFiltrado;
import java.awt.Component;
import java.awt.Container;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;
import javax.swing.AbstractButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.swing.JRViewer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.DisabledIf;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Validación de los avisos que ve el usuario al aplicar los filtros.
 *
 * @author Carmen Monge Montes
 */
@DisabledIf("java.awt.GraphicsEnvironment#isHeadless")
class AvisoFiltrosInformeTest {

    private static final int ESPERA_MAXIMA = 30_000;

    @Test
    void elVisorMuestraElAvisoYSePuedeVolverAFiltrar() throws Exception {
        VisorInformePanel visor = enEdt(VisorInformePanel::new);

        aplicar(visor, 99);
        esperarTexto(visor, InformeInventarioFiltrado.AVISO_SIN_RESULTADOS);

        aplicar(visor, 1);
        esperarInforme(visor);

        aplicar(visor, 99);
        esperarTexto(visor, InformeInventarioFiltrado.AVISO_SIN_RESULTADOS);
    }

    private static <T> T enEdt(Supplier<T> accion) throws Exception {
        AtomicReference<T> resultado = new AtomicReference<>();
        SwingUtilities.invokeAndWait(() -> resultado.set(accion.get()));
        return resultado.get();
    }

    private static void aplicar(VisorInformePanel visor, int idAlmacen) throws Exception {
        InformeInventarioFiltrado.Preparacion preparacion =
                new InformeInventarioFiltrado().preparar(
                        EjemploFiltrosInventario.datosPrueba(),
                        new FiltrosInventario(idAlmacen, null, null, null,
                                true, null, null));
        SwingUtilities.invokeAndWait(() -> visor.cargarInformeDesdeRecurso(
                "/reports/InventarioPrueba.jrxml",
                preparacion.parametros(), preparacion.fuenteDatos()));
    }

    private static void esperarTexto(Container contenedor, String texto) throws Exception {
        esperar(() -> contieneTexto(contenedor, texto), "No se muestra: " + texto);
    }

    private static void esperar(Supplier<Boolean> condicion, String error) throws Exception {
        long limite = System.currentTimeMillis() + ESPERA_MAXIMA;
        while (!enEdt(condicion)) {
            assertTrue(System.currentTimeMillis() < limite, error);
            Thread.sleep(50);
        }
    }

    private static boolean contieneTexto(Container contenedor, String texto) {
        for (Component componente : contenedor.getComponents()) {
            if (componente instanceof JLabel etiqueta
                    && texto.equals(etiqueta.getText())) {
                return true;
            }
            if (componente instanceof Container hijo && contieneTexto(hijo, texto)) {
                return true;
            }
        }
        return false;
    }

    private static void esperarInforme(VisorInformePanel visor) throws Exception {
        esperar(() -> visor.getComponent(0) instanceof JRViewer,
                "No se muestra el informe.");
    }

    @Test
    void unInformeSinPaginasMuestraElAviso() throws Exception {
        VisorInformePanel visor = enEdt(VisorInformePanel::new);

        SwingUtilities.invokeLater(() -> visor.mostrarJasperPrint(new JasperPrint()));

        esperarTexto(visor, InformeInventarioFiltrado.AVISO_SIN_RESULTADOS);
    }

    @Test
    void sinEstadosMarcadosElInformeDeStockAvisaYNoSeBloquea() throws Exception {
        comprobarSinEstados(enEdt(EjemploAbridorInformeStock::new), "Ver informe",
                "En stock", "Stock bajo", "Sin stock");
    }

    private static void comprobarSinEstados(JFrame ventana, String boton,
            String... estados) throws Exception {
        try {
            for (String estado : estados) {
                pulsar(ventana, estado);
            }
            pulsar(ventana, boton);

            esperarTexto(ventana.getContentPane(),
                    "Selecciona al menos un estado del stock.");
            assertTrue(enEdt(() -> buscarBoton(ventana.getContentPane(), boton).isEnabled()));
        } finally {
            SwingUtilities.invokeAndWait(ventana::dispose);
        }
    }

    private static void pulsar(JFrame ventana, String texto) throws Exception {
        SwingUtilities.invokeAndWait(
                () -> buscarBoton(ventana.getContentPane(), texto).doClick());
    }

    private static AbstractButton buscarBoton(Container contenedor, String texto) {
        for (Component componente : contenedor.getComponents()) {
            if (componente instanceof AbstractButton boton
                    && texto.equals(boton.getText())) {
                return boton;
            }
            if (componente instanceof Container hijo) {
                AbstractButton encontrado = buscarBoton(hijo, texto);
                if (encontrado != null) {
                    return encontrado;
                }
            }
        }
        return null;
    }

    @Test
    void sinEstadosMarcadosElInformeDeInventarioAvisaYNoSeBloquea() throws Exception {
        comprobarSinEstados(enEdt(EjemploFiltrosInforme::new), "Aplicar",
                "Normal", "Bajo mínimo", "Agotado");
    }
}