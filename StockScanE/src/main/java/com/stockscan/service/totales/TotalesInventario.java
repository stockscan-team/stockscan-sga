package com.stockscan.service.totales;

import java.util.Map;

/**
 *
 * @author Álvaro López De San Román
 */
public record TotalesInventario(
        int totalProductos,
        long totalUnidades,
        int totalRegistros) {

    public Map<String, Object> parametros() {
        return Map.of(
                "TOTAL_PRODUCTOS", totalProductos,
                "TOTAL_UNIDADES", totalUnidades,
                "TOTAL_REGISTROS", totalRegistros);
    }
}