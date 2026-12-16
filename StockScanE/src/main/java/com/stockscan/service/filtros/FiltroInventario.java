package com.stockscan.service.filtros;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 *
 * @author Álvaro López De San Román
 */
public class FiltroInventario {

    public List<RegistroInventario> filtrar(
            Collection<RegistroInventario> registros,
            FiltrosInventario filtros) {

        Objects.requireNonNull(
                registros, "La colección no puede ser null.");

        Objects.requireNonNull(
                filtros, "Los filtros no pueden ser null.");

        List<RegistroInventario> resultado = new ArrayList<>();

        for (RegistroInventario registro : registros) {
            Objects.requireNonNull(
                    registro, "La colección contiene un registro null.");

            if (filtros.idAlmacen() != null
                    && !filtros.idAlmacen().equals(
                            registro.idAlmacen())) {
                continue;
            }

            if (filtros.idUbicacion() != null
                    && !filtros.idUbicacion().equals(
                            registro.idUbicacion())) {
                continue;
            }

            if (filtros.idCategoria() != null
                    && !filtros.idCategoria().equals(
                            registro.idCategoria())) {
                continue;
            }

            if (!filtros.estados().contains(registro.estado())) {
                continue;
            }

            if (!filtros.incluirInactivos()
                    && !registro.activo()) {
                continue;
            }

            resultado.add(registro);
        }

        return resultado;
    }

    public List<Map<String, ?>> camposInforme(
            Collection<RegistroInventario> registros) {

        Objects.requireNonNull(
                registros, "La colección no puede ser null.");

        List<Map<String, ?>> filas = new ArrayList<>();

        for (RegistroInventario registro : registros) {
            Objects.requireNonNull(
                    registro, "La colección contiene un registro null.");

            filas.add(registro.camposInforme());
        }

        return filas;
    }
}