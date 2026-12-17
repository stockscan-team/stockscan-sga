package com.stockscan.view.components;

import com.stockscan.service.filtros.EstadoStock;
import com.stockscan.service.filtros.FiltrosInventario;
import com.stockscan.service.graficos.EjemploInformeStockReposicion;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.EnumSet;
import java.util.Set;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/**
 * Ventana de prueba: elige los estados y abre el informe en JasperViewer.
 *
 * <p>Cerrar el visor no cierra esta ventana. Mientras se genera el informe,
 * el botón «Comprobar respuesta» sigue funcionando.</p>
 *
 * @author Ángel Luis Sánchez
 */
public class EjemploAbridorInformeStock extends JFrame {

    private final JCheckBox enStock = new JCheckBox("En stock", true);
    private final JCheckBox stockBajo = new JCheckBox("Stock bajo", true);
    private final JCheckBox sinStock = new JCheckBox("Sin stock", true);
    private final JCheckBox variasPaginas = new JCheckBox("40 productos");
    private final JButton ver = new JButton("Ver informe");
    private final JLabel estado = new JLabel("Preparado");
    private int pulsaciones;

    /**
     * Crea la ventana de prueba.
     */
    public EjemploAbridorInformeStock() {
        super("StockScan · Informe de stock y reposición (#116)");

        JButton comprobar = new JButton("Comprobar respuesta");
        JLabel contador = new JLabel("Pulsaciones: 0");
        comprobar.addActionListener(e ->
                contador.setText("Pulsaciones: " + (++pulsaciones)));

        JPanel controles = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controles.add(enStock);
        controles.add(stockBajo);
        controles.add(sinStock);
        controles.add(variasPaginas);
        controles.add(ver);
        controles.add(comprobar);
        controles.add(contador);

        add(controles, BorderLayout.CENTER);
        add(estado, BorderLayout.SOUTH);

        AbridorInformeStock abridor = new AbridorInformeStock(this);
        ver.addActionListener(e -> {
            FiltrosInventario filtros;
            try {
                filtros = new FiltrosInventario(null, null, null,
                        estados(), true, null, null);
            } catch (IllegalArgumentException ex) {
                estado.setText(ex.getMessage());
                return;
            }

            ver.setEnabled(false);
            estado.setText("Generando informe...");
            abridor.abrir(
                    variasPaginas.isSelected()
                    ? EjemploInformeStockReposicion.datosVariasPaginas()
                    : EjemploInformeStockReposicion.datosPrueba(),
                    filtros,
                    "Responsable de almacén",
                    () -> {
                        ver.setEnabled(true);
                        estado.setText("Preparado");
                    });
        });

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);
    }

    private Set<EstadoStock> estados() {
        Set<EstadoStock> seleccion = EnumSet.noneOf(EstadoStock.class);
        if (enStock.isSelected()) {
            seleccion.add(EstadoStock.NORMAL);
        }
        if (stockBajo.isSelected()) {
            seleccion.add(EstadoStock.BAJO);
        }
        if (sinStock.isSelected()) {
            seleccion.add(EstadoStock.AGOTADO);
        }
        return seleccion;
    }

    /**
     * Abre la ventana de prueba.
     *
     * @param args no se usan
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(
                () -> new EjemploAbridorInformeStock().setVisible(true));
    }
}
