package com.stockscan.service.totales;

import com.stockscan.service.filtros.EstadoStock;
import com.stockscan.service.filtros.FiltrosInventario;
import com.stockscan.service.filtros.RegistroInventario;
import com.stockscan.service.graficos.EjemploInformeStockReposicion;
import com.stockscan.view.components.AbridorInformeStock;
import java.awt.FlowLayout;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

/**
 * Ventana de prueba: abre el informe de stock con el conjunto de datos y el
 * filtro elegidos, para contrastar los totales con los cálculos manuales.
 *
 * @author Carmen Monge Montes
 */
public class PruebaTotalesInforme extends JFrame {

    private final Map<String, List<RegistroInventario>> datos = new LinkedHashMap<>();
    private final Map<String, FiltrosInventario> filtros = new LinkedHashMap<>();

    public PruebaTotalesInforme() {
        super("StockScan · Verificación de totales");

        cargarDatos();
        cargarFiltros();

        JComboBox<String> listaDatos = new JComboBox<>(datos.keySet().toArray(new String[0]));
        JComboBox<String> listaFiltros = new JComboBox<>(filtros.keySet().toArray(new String[0]));
        JButton ver = new JButton("Ver informe");
        AbridorInformeStock abridor = new AbridorInformeStock(this);

        ver.addActionListener(e -> {
            ver.setEnabled(false);
            abridor.abrir(
                    datos.get((String) listaDatos.getSelectedItem()),
                    filtros.get((String) listaFiltros.getSelectedItem()),
                    "Carmen Monge",
                    () -> ver.setEnabled(true));
        });

        setLayout(new FlowLayout());
        add(listaDatos);
        add(listaFiltros);
        add(ver);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);
    }

    private void cargarDatos() {
        datos.put("A: 5 registros, dos almacenes",
                EjemploTotalesInventario.datosPrueba());
        datos.put("B: 8 productos",
                EjemploInformeStockReposicion.datosPrueba());
        datos.put("C: 40 productos",
                EjemploInformeStockReposicion.datosVariasPaginas());
    }

    private void cargarFiltros() {
        filtros.put("Sin filtros", FiltrosInventario.sinFiltros());
        filtros.put("Almacén Principal", filtro(1, null, null));
        filtros.put("Almacén Secundario", filtro(2, null, null));
        filtros.put("Categoría 1", filtro(null, 1, null));
        filtros.put("Categoría 2", filtro(null, 2, null));
        filtros.put("Stock bajo y sin stock", filtro(null, null,
                Set.of(EstadoStock.BAJO, EstadoStock.AGOTADO)));
        filtros.put("Sin coincidencias", filtro(99, null, null));
    }

    private static FiltrosInventario filtro(Integer almacen, Integer categoria,
            Set<EstadoStock> estados) {
        return new FiltrosInventario(
                almacen, null, categoria, estados, true, null, null);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(
                () -> new PruebaTotalesInforme().setVisible(true));
    }
}