package com.stockscan.view.components;

import com.stockscan.service.filtros.EjemploFiltrosInventario;
import com.stockscan.service.filtros.EstadoStock;
import com.stockscan.service.filtros.FiltrosInventario;
import com.stockscan.service.filtros.InformeInventarioFiltrado;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.EnumSet;
import java.util.Set;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/**
 * Ventana de prueba para validar los filtros del informe de inventario.
 *
 * <p>Usa los seis registros de {@link EjemploFiltrosInventario} y muestra el
 * resultado en un {@link VisorInformePanel}.</p>
 *
 * @author Carmen Monge Montes
 */
public class EjemploFiltrosInforme extends JFrame {

    private static final String PLANTILLA = "/reports/InventarioPrueba.jrxml";

    private final JComboBox<Opcion> almacen = new JComboBox<>(new Opcion[] {
        new Opcion(null, "Todos los almacenes"),
        new Opcion(1, "Principal"),
        new Opcion(2, "Secundario"),
        new Opcion(99, "Almacén sin registros")});
    private final JComboBox<Opcion> categoria = new JComboBox<>(new Opcion[] {
        new Opcion(null, "Todas las categorías"),
        new Opcion(1, "Categoría 1"),
        new Opcion(2, "Categoría 2")});
    private final JCheckBox normal = new JCheckBox("Normal", true);
    private final JCheckBox bajo = new JCheckBox("Bajo mínimo", true);
    private final JCheckBox agotado = new JCheckBox("Agotado", true);
    private final JCheckBox inactivos = new JCheckBox("Incluir inactivos");
    private final JButton limpiar = new JButton("Limpiar");
    private final JButton aplicar = new JButton("Aplicar");
    private final JLabel estado = new JLabel("Preparado");
    private final VisorInformePanel visor = new VisorInformePanel();
    private final InformeInventarioFiltrado informe = new InformeInventarioFiltrado();

    private record Opcion(Integer id, String texto) {
        @Override
        public String toString() {
            return texto;
        }
    }

    /**
     * Crea la ventana de prueba.
     */
    public EjemploFiltrosInforme() {
        super("StockScan · Validación de filtros del informe (#109)");

        JPanel controles = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controles.add(almacen);
        controles.add(categoria);
        controles.add(normal);
        controles.add(bajo);
        controles.add(agotado);
        controles.add(inactivos);
        controles.add(limpiar);
        controles.add(aplicar);

        add(controles, BorderLayout.NORTH);
        add(visor, BorderLayout.CENTER);
        add(estado, BorderLayout.SOUTH);

        aplicar.addActionListener(e -> aplicarFiltros());
        limpiar.addActionListener(e -> limpiarFiltros());

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);
    }

    private void aplicarFiltros() {
        try {
            InformeInventarioFiltrado.Preparacion preparacion = informe.preparar(
                    EjemploFiltrosInventario.datosPrueba(), leerFiltros());
            estado.setText("Registros encontrados: " + preparacion.filas().size());
            visor.cargarInformeDesdeRecurso(PLANTILLA,
                    preparacion.parametros(), preparacion.fuenteDatos());
        } catch (IllegalArgumentException ex) {
            estado.setText(ex.getMessage());
        }
    }

    private FiltrosInventario leerFiltros() {
        return new FiltrosInventario(
                ((Opcion) almacen.getSelectedItem()).id(), null,
                ((Opcion) categoria.getSelectedItem()).id(),
                leerEstados(), inactivos.isSelected(), null, null);
    }

    private Set<EstadoStock> leerEstados() {
        Set<EstadoStock> seleccion = EnumSet.noneOf(EstadoStock.class);
        if (normal.isSelected()) {
            seleccion.add(EstadoStock.NORMAL);
        }
        if (bajo.isSelected()) {
            seleccion.add(EstadoStock.BAJO);
        }
        if (agotado.isSelected()) {
            seleccion.add(EstadoStock.AGOTADO);
        }
        return seleccion;
    }

    private void limpiarFiltros() {
        almacen.setSelectedIndex(0);
        categoria.setSelectedIndex(0);
        normal.setSelected(true);
        bajo.setSelected(true);
        agotado.setSelected(true);
        inactivos.setSelected(false);
        estado.setText("Preparado");
    }

    /**
     * Abre la ventana de prueba.
     *
     * @param args no se usan
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(
                () -> new EjemploFiltrosInforme().setVisible(true));
    }
}