package com.stockscan.service.filtros;

import java.util.List;
import java.util.Set;

/**
 *
 * @author Álvaro López De San Román
 */
public class EjemploFiltrosInventario {

    public static List<RegistroInventario> datosPrueba() {
        return List.of(
                new RegistroInventario(
                        "PR-001", "Tornillos M6",
                        1, "Principal", 11, 1,
                        120, 120, 20, true),

                new RegistroInventario(
                        "PR-002", "Guantes",
                        1, "Principal", 12, 2,
                        5, 5, 10, true),

                new RegistroInventario(
                        "PR-003", "Cajas",
                        1, "Principal", 11, 2,
                        0, 0, 10, true),

                new RegistroInventario(
                        "PR-004", "Cinta",
                        2, "Secundario", 21, 2,
                        3, 3, 10, true),

                new RegistroInventario(
                        "PR-005", "Producto inactivo",
                        1, "Principal", 11, 2,
                        2, 2, 10, false),

                new RegistroInventario(
                        "PR-006", "Tuercas",
                        1, "Principal", 12, 1,
                        4, 4, 10, true));
    }

    public static void main(String[] args) {
        FiltroInventario servicio = new FiltroInventario();
        List<RegistroInventario> datos = datosPrueba();

        mostrar("Sin filtros",
                servicio.filtrar(
                        datos, FiltrosInventario.sinFiltros()));

        FiltrosInventario reposicion = new FiltrosInventario(
                1, null, 2,
                Set.of(EstadoStock.BAJO, EstadoStock.AGOTADO),
                false, null, null);

        mostrar("Principal + categoría 2 + Bajo/Agotado + activos",
                servicio.filtrar(datos, reposicion));

        FiltrosInventario sinCoincidencias = new FiltrosInventario(
                99, null, null, null, true, null, null);

        mostrar("Almacén sin coincidencias",
                servicio.filtrar(datos, sinCoincidencias));
    }

    private static void mostrar(
            String caso, List<RegistroInventario> resultado) {

        System.out.println();
        System.out.println(caso + ": "
                + resultado.size() + " registros");

        for (RegistroInventario fila : resultado) {
            System.out.println(
                    "  " + fila.codigo()
                    + " | " + fila.almacen()
                    + " | " + fila.estado());
        }

        if (resultado.isEmpty()) {
            System.out.println(
                    "  No hay productos que cumplan los filtros seleccionados.");
        }
    }
}