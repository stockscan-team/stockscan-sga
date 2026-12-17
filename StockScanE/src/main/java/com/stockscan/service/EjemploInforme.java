package com.stockscan.service;

import com.stockscan.service.plantillas.PlantillasInforme;
import java.awt.BorderLayout;
import java.util.*;
import javax.swing.*;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.data.JRMapCollectionDataSource;
import net.sf.jasperreports.swing.JRViewer;

/**
 * @author Álvaro López De San Román
 */
public class EjemploInforme extends JFrame {
    private final JButton generar = new JButton("Generar informe");
    private final JCheckBox vacio = new JCheckBox("Sin registros");
    private final JLabel estado = new JLabel("Preparado");
    private final JLabel contador = new JLabel("Pulsaciones: 0");
    private final JPanel contenido = new JPanel(new BorderLayout());
    private int pulsaciones;

    public EjemploInforme() {
        super("StockScan · Prueba del servicio #103");
        JButton comprobar = new JButton("Comprobar respuesta");
        comprobar.addActionListener(e -> contador.setText("Pulsaciones: " + (++pulsaciones)));
        JPanel controles = new JPanel();
        controles.add(generar);
        controles.add(vacio);
        controles.add(comprobar);
        controles.add(contador);
        add(controles, BorderLayout.NORTH);
        add(contenido, BorderLayout.CENTER);
        add(estado, BorderLayout.SOUTH);
        generar.addActionListener(e -> generarInforme());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 750);
        setLocationRelativeTo(null);
    }

    private void generarInforme() {
        generar.setEnabled(false);
        estado.setText("Generando informe...");
        contenido.removeAll();
        contenido.revalidate();
        contenido.repaint();
        List<Map<String, ?>> filas = vacio.isSelected() ? new ArrayList<>() : datosPrueba();
        TareaInformeInventario tarea = new TareaInformeInventario(
                () -> PlantillasInforme.abrir(PlantillasInforme.INVENTARIO),
                Collections.emptyMap(), new JRMapCollectionDataSource(filas),
                new TareaInformeInventario.Receptor() {
                    public void completado(JasperPrint informe) {
                        generar.setEnabled(true);
                        if (informe.getPages().isEmpty()) {
                            estado.setText("No hay registros para mostrar.");
                            return;
                        }
                        contenido.add(new JRViewer(informe), BorderLayout.CENTER);
                        contenido.revalidate();
                        contenido.repaint();
                        estado.setText("Informe generado correctamente.");
                    }
                    public void fallido(Throwable error) {
                        generar.setEnabled(true);
                        estado.setText("No se pudo generar el informe: " + error.getMessage());
                    }
                    public void cancelado() {
                        generar.setEnabled(true);
                        estado.setText("Generación cancelada.");
                    }
                });
        tarea.execute();
    }

    public static List<Map<String, ?>> datosPrueba() {
        List<Map<String, ?>> filas = new ArrayList<>();
        filas.add(Map.of("codigo", "PR-001", "producto", "Tornillos M6", "almacen", "Principal", "existencias", 120));
        filas.add(Map.of("codigo", "PR-002", "producto", "Guantes de trabajo", "almacen", "Principal", "existencias", 35));
        filas.add(Map.of("codigo", "PR-003", "producto", "Cajas de embalaje", "almacen", "Principal", "existencias", 0));
        filas.add(Map.of("codigo", "PR-001", "producto", "Tornillos M6", "almacen", "Secundario", "existencias", 40));
        filas.add(Map.of("codigo", "PR-004", "producto", "Cinta adhesiva", "almacen", "Secundario", "existencias", 18));
        return filas;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new EjemploInforme().setVisible(true));
    }
}
