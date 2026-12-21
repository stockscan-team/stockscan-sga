package com.stockscan.service.totales;

import com.stockscan.service.filtros.EstadoStock;
import com.stockscan.service.filtros.FiltroInventario;
import com.stockscan.service.filtros.FiltrosInventario;
import com.stockscan.service.filtros.RegistroInventario;
import java.util.List;
import java.util.Set;

/**
 *
 * @author Álvaro López De San Román
 */
public class EjemploTotalesInventario {

    public static List<RegistroInventario> datosPrueba() {
        return List.of(
                new RegistroInventario(
                        "PR-001", "Tornillos M6",
                        1, "Principal", 11, 1,
                        120, 120, 20, true),

                new RegistroInventario(
                        "PR-002", "Guantes",
                        1, "Principal", 11, 2,
                        35, 35, 10, true),

                new RegistroInventario(
                        "PR-003", "Cajas",
                        1, "Principal", 12, 2,
                        0, 0, 10, true),

                new RegistroInventario(
                        "PR-001", "Tornillos M6",
                        2, "Secundario", 21, 1,
                        40, 40, 20, true),

                new RegistroInventario(
                        "PR-004", "Cinta",
                        2, "Secundario", 21, 2,
                        18, 18, 10, true));
    }

    public static void main(String[] args) {
        List<RegistroInventario> datos = datosPrueba();
        FiltroInventario filtro = new FiltroInventario();

        mostrar(
                "Sin filtros",
                filtro.filtrar(
                        datos, FiltrosInventario.sinFiltros()));

        FiltrosInventario principal = new FiltrosInventario(
                1, null, null, null, true, null, null);

        mostrar(
                "Almacén Principal",
                filtro.filtrar(datos, principal));

        FiltrosInventario agotados = new FiltrosInventario(
                null, null, null,
                Set.of(EstadoStock.AGOTADO),
                true, null, null);

        mostrar(
                "Solo agotados",
                filtro.filtrar(datos, agotados));

        FiltrosInventario inexistente = new FiltrosInventario(
                99, null, null, null, true, null, null);

        mostrar(
                "Sin coincidencias",
                filtro.filtrar(datos, inexistente));
    }

    private static void mostrar(
            String caso, List<RegistroInventario> registros) {

        TotalesInventario totales =
                new CalculadoraInventario().calcular(registros);

        System.out.println();
        System.out.println(caso);

        System.out.println(
                "Productos distintos: " + totales.totalProductos());

        System.out.println(
                "Unidades: " + totales.totalUnidades());

        System.out.println(
                "Registros: " + totales.totalRegistros());
    }
}