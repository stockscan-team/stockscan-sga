package com.stockscan.service.filtros;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 *
 * @author Álvaro López De San Román
 */
public record FiltrosInventario(
        Integer idAlmacen,
        Integer idUbicacion,
        Integer idCategoria,
        Set<EstadoStock> estados,
        boolean incluirInactivos,
        LocalDate fechaDesde,
        LocalDate fechaHasta) {

    public FiltrosInventario {
        comprobarId(idAlmacen);
        comprobarId(idUbicacion);
        comprobarId(idCategoria);

        if (idUbicacion != null && idAlmacen == null) {
            throw new IllegalArgumentException(
                    "Selecciona un almacén para filtrar por ubicación.");
        }

        if (estados == null) {
            estados = Set.of(EstadoStock.values());
        } else {
            if (estados.isEmpty()) {
                throw new IllegalArgumentException(
                        "Selecciona al menos un estado del stock.");
            }

            for (EstadoStock estado : estados) {
                if (estado == null) {
                    throw new IllegalArgumentException(
                            "Los estados seleccionados no pueden contener null.");
                }
            }

            estados = Set.copyOf(estados);
        }

        if ((fechaDesde == null) != (fechaHasta == null)) {
            throw new IllegalArgumentException(
                    "Indica las dos fechas o deja ambas sin seleccionar.");
        }

        if (fechaDesde != null) {
            if (fechaDesde.isAfter(fechaHasta)) {
                throw new IllegalArgumentException(
                        "La fecha de inicio no puede ser posterior a la de fin.");
            }

            long dias = ChronoUnit.DAYS.between(
                    fechaDesde, fechaHasta) + 1;

            if (dias > 366) {
                throw new IllegalArgumentException(
                        "El periodo no puede superar 366 días.");
            }
        }
    }

    private static void comprobarId(Integer id) {
        if (id != null && id <= 0) {
            throw new IllegalArgumentException(
                    "El identificador debe ser positivo o null.");
        }
    }

    public static FiltrosInventario sinFiltros() {
        return new FiltrosInventario(
                null, null, null, null, true, null, null);
    }


    public Map<String, Object> parametros(
            ZoneId zona, String resumen) {

        Objects.requireNonNull(zona, "Falta la zona horaria.");
        Objects.requireNonNull(resumen, "Falta el resumen de filtros.");

        if (fechaHasta != null
                && fechaHasta.isAfter(LocalDate.now(zona))) {
            throw new IllegalArgumentException(
                    "La fecha de fin no puede ser posterior a hoy.");
        }

        List<String> nombresEstados = new ArrayList<>();

        for (EstadoStock estado : EstadoStock.values()) {
            if (estados.contains(estado)) {
                nombresEstados.add(estado.name());
            }
        }

        Date desde = null;
        Date hasta = null;
        Long desdeSegundos = null;
        Long hastaSegundos = null;

        if (fechaDesde != null) {
            desde = Date.from(
                    fechaDesde.atStartOfDay(zona).toInstant());

            hasta = Date.from(
                    fechaHasta.atStartOfDay(zona).toInstant());

            desdeSegundos = fechaDesde
                    .atStartOfDay(zona)
                    .toEpochSecond();

            hastaSegundos = fechaHasta
                    .plusDays(1)
                    .atStartOfDay(zona)
                    .toEpochSecond();
        }

        Map<String, Object> resultado = new LinkedHashMap<>();

        resultado.put("ID_ALMACEN", idAlmacen);
        resultado.put("ID_UBICACION", idUbicacion);
        resultado.put("ID_CATEGORIA", idCategoria);
        resultado.put("ID_PROVEEDOR", null);
        resultado.put("ESTADOS_STOCK", nombresEstados);
        resultado.put("INCLUIR_INACTIVOS", incluirInactivos);
        resultado.put("RESUMEN_FILTROS", resumen);
        resultado.put("FECHA_DESDE", desde);
        resultado.put("FECHA_HASTA", hasta);
        resultado.put("FECHA_DESDE_SEG", desdeSegundos);
        resultado.put("FECHA_HASTA_SEG", hastaSegundos);

        return resultado;
    }
}