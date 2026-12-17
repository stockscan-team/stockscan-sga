package com.stockscan.service.graficos;

import com.stockscan.service.ServicioInformeInventario;
import com.stockscan.service.filtros.FiltroInventario;
import com.stockscan.service.filtros.FiltrosInventario;
import com.stockscan.service.filtros.InformeInventarioFiltrado;
import com.stockscan.service.filtros.RegistroInventario;
import java.io.IOException;
import java.io.InputStream;
import java.time.Clock;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TimeZone;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JRParameter;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.data.JRMapCollectionDataSource;

/**
 * Genera el «Informe de stock y reposición» con el gráfico circular
 * «Productos por estado» y el bloque «Resumen».
 *
 * <p>Aplica los filtros con {@link FiltroInventario}, reutiliza el resumen
 * de filtros de {@link InformeInventarioFiltrado} para la cabecera y rellena
 * la plantilla con {@link ServicioInformeInventario}, que usa
 * {@code JasperFillManager} en un hilo secundario.</p>
 *
 * @author Ángel Luis Sánchez
 */
public class InformeStockReposicion {

    /** Plantilla del informe en el classpath. */
    public static final String PLANTILLA =
            "/reports/InformeStockReposicion.jrxml";

    /** Mensaje que se muestra cuando ningún registro cumple los filtros. */
    public static final String AVISO_SIN_RESULTADOS =
            InformeInventarioFiltrado.AVISO_SIN_RESULTADOS;

    private final FiltroInventario filtro;
    private final AgrupadorEstadoStock agrupador;
    private final ServicioInformeInventario servicio;
    private final Clock reloj;

    /**
     * Crea el informe con la zona horaria y el reloj del equipo.
     */
    public InformeStockReposicion() {
        this(new FiltroInventario(), new AgrupadorEstadoStock(),
                new ServicioInformeInventario(), Clock.systemDefaultZone());
    }

    /**
     * Crea el informe con sus dependencias.
     *
     * @param filtro    lógica de filtrado en memoria
     * @param agrupador cuenta los estados y prepara las filas
     * @param servicio  servicio que rellena la plantilla
     * @param reloj     fecha de generación y zona horaria
     */
    public InformeStockReposicion(FiltroInventario filtro,
            AgrupadorEstadoStock agrupador,
            ServicioInformeInventario servicio, Clock reloj) {
        this.filtro = Objects.requireNonNull(filtro, "Falta el filtro.");
        this.agrupador = Objects.requireNonNull(agrupador, "Falta el agrupador.");
        this.servicio = Objects.requireNonNull(servicio, "Falta el servicio.");
        this.reloj = Objects.requireNonNull(reloj, "Falta el reloj.");
    }

    /**
     * Datos listos para rellenar el informe.
     *
     * @param parametros parámetros de la plantilla
     * @param filas      filas que cumplen los filtros
     * @param resumen    contadores del resumen y del gráfico
     */
    public record Preparacion(Map<String, Object> parametros,
            List<Map<String, ?>> filas, ResumenEstadoStock resumen) {

        /**
         * Copia las filas y comprueba que no falte nada.
         */
        public Preparacion {
            parametros = Objects.requireNonNull(parametros);
            filas = List.copyOf(filas);
            Objects.requireNonNull(resumen);
        }

        /**
         * Indica si ningún registro cumple los filtros.
         *
         * @return {@code true} si ningún registro cumple los filtros
         */
        public boolean sinResultados() {
            return filas.isEmpty();
        }

        /**
         * Crea la fuente de datos del informe.
         *
         * @return nueva fuente de datos para un único rellenado
         */
        public JRMapCollectionDataSource fuenteDatos() {
            return new JRMapCollectionDataSource(new ArrayList<>(filas));
        }
    }

    /**
     * Filtra los registros y construye los parámetros del informe.
     *
     * @param registros   registros del inventario
     * @param filtros     filtros seleccionados
     * @param generadoPor usuario que pide el informe
     * @return parámetros, filas y resumen
     * @throws IllegalArgumentException si los filtros no son válidos
     */
    public Preparacion preparar(Collection<RegistroInventario> registros,
            FiltrosInventario filtros, String generadoPor) {
        Objects.requireNonNull(filtros, "Los filtros no pueden ser null.");

        Map<String, Object> parametros = new HashMap<>(filtros.parametros(
                reloj.getZone(), InformeInventarioFiltrado.resumen(filtros)));
        parametros.put("GENERADO_POR",
                generadoPor == null || generadoPor.isBlank()
                        ? "Usuario de StockScan" : generadoPor.strip());
        parametros.put("FECHA_GENERACION", Date.from(reloj.instant()));
        parametros.put(JRParameter.REPORT_TIME_ZONE,
                TimeZone.getTimeZone(reloj.getZone()));

        List<RegistroInventario> seleccion = filtro.filtrar(registros, filtros);

        return new Preparacion(parametros,
                agrupador.camposInforme(seleccion),
                agrupador.contar(seleccion));
    }

    /**
     * Rellena la plantilla en el hilo actual, que no puede ser el EDT.
     *
     * @param preparacion datos preparados con {@link #preparar}
     * @return informe generado
     * @throws JRException si falla la compilación o el rellenado
     * @throws IOException si no se puede leer la plantilla
     */
    public JasperPrint generar(Preparacion preparacion)
            throws JRException, IOException {
        Objects.requireNonNull(preparacion, "Faltan los datos del informe.");

        try (InputStream plantilla = abrirPlantilla()) {
            return servicio.generar(plantilla, preparacion.parametros(),
                    preparacion.fuenteDatos());
        }
    }

    /**
     * Abre la plantilla con {@code getResourceAsStream()}.
     *
     * @return flujo de la plantilla desde el classpath
     */
    public static InputStream abrirPlantilla() {
        InputStream flujo = InformeStockReposicion.class
                .getResourceAsStream(PLANTILLA);

        if (flujo == null) {
            throw new IllegalStateException(
                    "No se ha encontrado la plantilla " + PLANTILLA + ".");
        }

        return flujo;
    }
}
