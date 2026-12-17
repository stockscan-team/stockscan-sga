package com.stockscan.service.graficos;

import com.stockscan.service.filtros.EstadoStock;
import com.stockscan.service.filtros.RegistroInventario;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Prepara las filas del «Informe de stock y reposición» y cuenta los
 * productos de cada estado para el gráfico circular.
 *
 * <p>Recibe la misma colección filtrada que el informe (#108), igual que
 * {@link AgrupadorInventario}.</p>
 *
 * @author Ángel Luis Sánchez
 */
public class AgrupadorEstadoStock {

    /**
     * Crea el agrupador.
     */
    public AgrupadorEstadoStock() {
        // Sin estado: se puede reutilizar entre llamadas.
    }

    /**
     * Texto de cada estado en la tabla, el resumen y el gráfico.
     *
     * @param estado estado del stock
     * @return etiqueta que se muestra en el informe
     */
    public static String etiqueta(EstadoStock estado) {
        Objects.requireNonNull(estado, "Falta el estado.");

        return switch (estado) {
            case NORMAL -> "En stock";
            case BAJO -> "Stock bajo";
            case AGOTADO -> "Sin stock";
        };
    }

    /**
     * Cuenta los productos de cada estado y suma sus existencias.
     *
     * @param registros registros ya filtrados
     * @return contadores del resumen
     */
    public ResumenEstadoStock contar(Collection<RegistroInventario> registros) {
        Objects.requireNonNull(registros, "La colección no puede ser null.");

        int enStock = 0;
        int stockBajo = 0;
        int sinStock = 0;
        long unidades = 0;

        for (RegistroInventario registro : registros) {
            Objects.requireNonNull(
                    registro, "La colección contiene un registro null.");

            switch (registro.estado()) {
                case NORMAL -> enStock++;
                case BAJO -> stockBajo++;
                case AGOTADO -> sinStock++;
            }

            unidades += registro.existencias();
        }

        return new ResumenEstadoStock(
                enStock + stockBajo + sinStock,
                enStock, stockBajo, sinStock, unidades);
    }

    /**
     * Convierte los registros en las filas que espera la plantilla
     * {@code InformeStockReposicion.jrxml}.
     *
     * @param registros registros ya filtrados
     * @return una fila por registro, en el mismo orden
     */
    public List<Map<String, ?>> camposInforme(
            Collection<RegistroInventario> registros) {
        Objects.requireNonNull(registros, "La colección no puede ser null.");

        List<Map<String, ?>> filas = new ArrayList<>();

        for (RegistroInventario registro : registros) {
            Objects.requireNonNull(
                    registro, "La colección contiene un registro null.");

            Map<String, Object> fila = new LinkedHashMap<>();
            fila.put("codigo", registro.codigo());
            fila.put("producto", registro.producto());
            fila.put("almacen", registro.almacen());
            fila.put("existencias", registro.existencias());
            fila.put("stockMinimo", registro.stockMinimo());
            fila.put("estado", etiqueta(registro.estado()));
            filas.add(Map.copyOf(fila));
        }

        return filas;
    }
}
