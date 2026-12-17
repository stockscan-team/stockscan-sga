package com.stockscan.service.graficos;

import com.stockscan.service.filtros.EstadoStock;
import com.stockscan.service.filtros.FiltroInventario;
import com.stockscan.service.filtros.FiltrosInventario;
import com.stockscan.service.filtros.RegistroInventario;
import com.stockscan.service.totales.EjemploTotalesInventario;
import java.util.List;
import java.util.Set;

/**
 *
 * @author Álvaro López De San Román
 */
public class EjemploGraficoInventario {

    public static void main(String[] args) {
        List<RegistroInventario> datos =
                EjemploTotalesInventario.datosPrueba();

        FiltroInventario filtro = new FiltroInventario();

        mostrar(
                "Sin filtros",
                filtro.filtrar(
                        datos, FiltrosInventario.sinFiltros()));

        FiltrosInventario principal = new FiltrosInventario(
                1, null, null, null, true, null, null);

        mostrar(
                "Solo Principal",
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

        List<DatoGraficoAlmacen> grupos =
                new AgrupadorInventario().agruparPorAlmacen(registros);

        System.out.println();
        System.out.println(caso);

        long total = 0;

        for (DatoGraficoAlmacen grupo : grupos) {
            System.out.println(
                    grupo.almacen() + ": "
                    + grupo.totalUnidades() + " unidades");

            total += grupo.totalUnidades();
        }

        if (grupos.isEmpty()) {
            System.out.println("No hay datos para representar.");
        }

        System.out.println("Total agrupado: " + total);
    }
}