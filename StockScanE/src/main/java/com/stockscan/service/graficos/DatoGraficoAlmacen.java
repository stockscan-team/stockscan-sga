package com.stockscan.service.graficos;

import java.util.Map;
import java.util.Objects;

/**
 *
 * @author Álvaro López De San Román
 */
public record DatoGraficoAlmacen(
        Integer idAlmacen,
        String almacen,
        long totalUnidades) {

    public DatoGraficoAlmacen {
        Objects.requireNonNull(idAlmacen, "Falta el identificador del almacén.");
        Objects.requireNonNull(almacen, "Falta el nombre del almacén.");

        if (idAlmacen <= 0 || totalUnidades < 0) {
            throw new IllegalArgumentException(
                    "El identificador o las unidades no son válidos.");
        }
    }

    public Map<String, ?> camposInforme() {
        return Map.of(
                "idAlmacen", idAlmacen,
                "almacen", almacen,
                "totalUnidades", totalUnidades);
    }
}