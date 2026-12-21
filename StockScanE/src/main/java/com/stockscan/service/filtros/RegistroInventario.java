package com.stockscan.service.filtros;

import java.util.Map;
import java.util.Objects;

/**
 *
 * @author Álvaro López De San Román
 */

public record RegistroInventario(
        String codigo,
        String producto,
        Integer idAlmacen,
        String almacen,
        Integer idUbicacion,
        Integer idCategoria,
        int existencias,
        int existenciasAlmacen,
        int stockMinimo,
        boolean activo) {

    public RegistroInventario {
        Objects.requireNonNull(codigo, "Falta el código.");
        Objects.requireNonNull(producto, "Falta el producto.");
        Objects.requireNonNull(almacen, "Falta el almacén.");

        if (idAlmacen == null || idAlmacen <= 0
                || idUbicacion == null || idUbicacion <= 0
                || idCategoria == null || idCategoria <= 0) {
            throw new IllegalArgumentException(
                    "Los identificadores deben ser positivos.");
        }

        if (existencias < 0
                || existenciasAlmacen < existencias
                || stockMinimo < 0) {
            throw new IllegalArgumentException(
                    "Las cantidades del registro no son válidas.");
        }
    }

    public EstadoStock estado() {
        if (existenciasAlmacen == 0) {
            return EstadoStock.AGOTADO;
        }

        if (existenciasAlmacen < stockMinimo) {
            return EstadoStock.BAJO;
        }

        return EstadoStock.NORMAL;
    }

    public Map<String, ?> camposInforme() {
        return Map.of(
                "codigo", codigo,
                "producto", producto,
                "almacen", almacen,
                "existencias", existencias);
    }
}
