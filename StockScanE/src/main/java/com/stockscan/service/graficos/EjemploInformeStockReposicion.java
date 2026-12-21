package com.stockscan.service.graficos;

import com.stockscan.service.filtros.EstadoStock;
import com.stockscan.service.filtros.FiltroInventario;
import com.stockscan.service.filtros.FiltrosInventario;
import com.stockscan.service.filtros.RegistroInventario;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Datos de prueba del «Informe de stock y reposición» y comprobación de los
 * contadores por consola.
 *
 * @author Ángel Luis Sánchez
 */
public class EjemploInformeStockReposicion {

    private EjemploInformeStockReposicion() {
    }

    /**
     * Ocho productos del diseño de Elena: 4 en stock, 2 con stock bajo,
     * 2 sin stock y 399 unidades.
     *
     * @return registros de prueba
     */
    public static List<RegistroInventario> datosPrueba() {
        return List.of(
                registro("ART-001", "Tornillo M8 x 40", 1, 240, 100),
                registro("ART-002", "Tuerca hexagonal M8", 1, 18, 20),
                registro("ART-003", "Arandela plana 8 mm", 1, 0, 50),
                registro("ART-004", "Taladro percutor 700 W", 2, 12, 5),
                registro("ART-005", "Guantes de seguridad talla L", 3, 35, 30),
                registro("ART-006", "Casco de obra blanco", 3, 4, 10),
                registro("ART-007", "Cinta de embalar 48 mm", 4, 90, 40),
                registro("ART-008", "Caja de cartón 40x30x20", 4, 0, 25));
    }

    /**
     * 40 productos que ocupan más de una página: 25 en stock, 10 con stock
     * bajo y 5 sin stock.
     *
     * @return registros de prueba
     */
    public static List<RegistroInventario> datosVariasPaginas() {
        List<RegistroInventario> datos = new ArrayList<>();

        for (int i = 1; i <= 40; i++) {
            int existencias;

            if (i <= 25) {
                existencias = 50 + i;
            } else if (i <= 35) {
                existencias = i - 25;
            } else {
                existencias = 0;
            }

            datos.add(registro(String.format("ART-%03d", i),
                    "Producto de prueba " + i, 1 + i % 4, existencias, 20));
        }

        return datos;
    }

    private static RegistroInventario registro(String codigo,
            String producto, int categoria, int existencias, int minimo) {
        return new RegistroInventario(codigo, producto,
                1, "Principal", 11, categoria,
                existencias, existencias, minimo, true);
    }

    /**
     * Muestra por consola los contadores de tres casos de prueba.
     *
     * @param args no se usan
     */
    public static void main(String[] args) {
        FiltroInventario filtro = new FiltroInventario();

        mostrar("Sin filtros", filtro.filtrar(
                datosPrueba(), FiltrosInventario.sinFiltros()));

        FiltrosInventario reposicion = new FiltrosInventario(
                null, null, null,
                Set.of(EstadoStock.BAJO, EstadoStock.AGOTADO),
                true, null, null);

        mostrar("Solo stock bajo y sin stock",
                filtro.filtrar(datosPrueba(), reposicion));

        mostrar("Varias páginas", filtro.filtrar(
                datosVariasPaginas(), FiltrosInventario.sinFiltros()));
    }

    private static void mostrar(String caso,
            List<RegistroInventario> registros) {
        ResumenEstadoStock resumen =
                new AgrupadorEstadoStock().contar(registros);

        System.out.println();
        System.out.println(caso);
        System.out.println("Total productos: " + resumen.totalProductos());

        for (EstadoStock estado : EstadoStock.values()) {
            System.out.println(AgrupadorEstadoStock.etiqueta(estado) + ": "
                    + resumen.productos(estado)
                    + " (" + resumen.porcentaje(estado) + " %)");
        }

        System.out.println("Unidades totales: " + resumen.totalUnidades());
    }
}
