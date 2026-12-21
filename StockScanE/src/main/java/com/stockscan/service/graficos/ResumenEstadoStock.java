package com.stockscan.service.graficos;

import com.stockscan.service.filtros.EstadoStock;
import java.util.Objects;

/**
 * Contadores del bloque «Resumen» y del gráfico «Productos por estado».
 *
 * <p>Se calculan a partir de las mismas filas que muestra el informe, por lo
 * que los recuadros, el gráfico y la tabla no pueden contradecirse.</p>
 *
 * @param totalProductos filas incluidas en el informe
 * @param enStock        productos con existencias suficientes
 * @param stockBajo      productos por debajo del mínimo
 * @param sinStock       productos sin existencias
 * @param totalUnidades  suma de las existencias de las filas
 *
 * @author Ángel Luis Sánchez
 */
public record ResumenEstadoStock(
        int totalProductos,
        int enStock,
        int stockBajo,
        int sinStock,
        long totalUnidades) {

    /**
     * Comprueba que los contadores sean coherentes.
     */
    public ResumenEstadoStock {
        if (totalProductos < 0 || enStock < 0 || stockBajo < 0
                || sinStock < 0 || totalUnidades < 0) {
            throw new IllegalArgumentException(
                    "Los contadores no pueden ser negativos.");
        }

        if (enStock + stockBajo + sinStock != totalProductos) {
            throw new IllegalArgumentException(
                    "La suma de los estados no coincide con el total.");
        }
    }

    /**
     * Productos que tienen un estado.
     *
     * @param estado estado del stock
     * @return productos que tienen ese estado
     */
    public int productos(EstadoStock estado) {
        Objects.requireNonNull(estado, "Falta el estado.");

        return switch (estado) {
            case NORMAL -> enStock;
            case BAJO -> stockBajo;
            case AGOTADO -> sinStock;
        };
    }

    /**
     * Porcentaje redondeado al entero con el mismo criterio que la etiqueta
     * del gráfico (JFreeChart redondea al par: 62,5 % se muestra como 62 %).
     *
     * @param estado estado del stock
     * @return porcentaje de productos con ese estado; 0 si no hay productos
     */
    public int porcentaje(EstadoStock estado) {
        if (totalProductos == 0) {
            return 0;
        }

        return (int) Math.rint(productos(estado) * 100.0 / totalProductos);
    }

    /**
     * Indica si no hay productos.
     *
     * @return {@code true} si no hay productos que mostrar
     */
    public boolean vacio() {
        return totalProductos == 0;
    }
}
