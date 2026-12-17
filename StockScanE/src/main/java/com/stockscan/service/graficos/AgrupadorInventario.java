package com.stockscan.service.graficos;

import com.stockscan.service.filtros.RegistroInventario;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 *
 * @author Álvaro López De San Román
 */
public class AgrupadorInventario {

    public List<DatoGraficoAlmacen> agruparPorAlmacen(
            Collection<RegistroInventario> registros) {

        Objects.requireNonNull(
                registros, "La colección no puede ser null.");

        Map<Integer, DatoGraficoAlmacen> grupos = new HashMap<>();

        for (RegistroInventario registro : registros) {
            Objects.requireNonNull(
                    registro, "La colección contiene un registro null.");

            Integer id = registro.idAlmacen();
            DatoGraficoAlmacen anterior = grupos.get(id);

            long unidades = registro.existencias();

            if (anterior != null) {
                if (!anterior.almacen().equals(registro.almacen())) {
                    throw new IllegalArgumentException(
                            "El almacén " + id + " tiene nombres diferentes.");
                }

                unidades += anterior.totalUnidades();
            }

            grupos.put(id, new DatoGraficoAlmacen(
                    id, registro.almacen(), unidades));
        }

        List<DatoGraficoAlmacen> resultado =
                new ArrayList<>(grupos.values());

        resultado.sort(
                Comparator.comparing(DatoGraficoAlmacen::almacen)
                        .thenComparing(DatoGraficoAlmacen::idAlmacen));

        return resultado;
    }

    public List<Map<String, ?>> camposInforme(
            Collection<DatoGraficoAlmacen> grupos) {

        Objects.requireNonNull(
                grupos, "La colección de grupos no puede ser null.");

        List<Map<String, ?>> filas = new ArrayList<>();

        for (DatoGraficoAlmacen grupo : grupos) {
            Objects.requireNonNull(
                    grupo, "La colección contiene un grupo null.");

            filas.add(grupo.camposInforme());
        }

        return filas;
    }
}