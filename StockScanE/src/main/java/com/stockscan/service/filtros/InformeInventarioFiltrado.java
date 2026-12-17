package com.stockscan.service.filtros;

import com.stockscan.service.ServicioInformeInventario;
import com.stockscan.service.TareaInformeInventario;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.Callable;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.data.JRMapCollectionDataSource;

/**
 * Conecta los filtros del inventario con el servicio de informes.
 *
 * <p>Aplica un {@link FiltrosInventario} sobre los registros, construye los
 * parámetros tipados del informe y entrega las filas resultantes a
 * {@link ServicioInformeInventario} o a {@link TareaInformeInventario}.</p>
 *
 * <p>Las validaciones de los filtros se lanzan antes de empezar la generación,
 * como {@link IllegalArgumentException}, para que la interfaz pueda mostrar
 * el mensaje junto a los controles.</p>
 *
 * @author Ángel Luis Sánchez
 */
public class InformeInventarioFiltrado {

    /** Mensaje que se muestra cuando ningún registro cumple los filtros. */
    public static final String AVISO_SIN_RESULTADOS =
            "No hay productos que cumplan los filtros seleccionados. "
            + "Prueba a ampliar el periodo o quitar algún filtro.";

    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final FiltroInventario filtro;
    private final ServicioInformeInventario servicio;
    private final ZoneId zona;

    /**
     * Crea el conector con la zona horaria del equipo.
     */
    public InformeInventarioFiltrado() {
        this(new FiltroInventario(), new ServicioInformeInventario(),
                ZoneId.systemDefault());
    }

    /**
     * Crea el conector con sus dependencias.
     *
     * @param filtro   lógica de filtrado en memoria
     * @param servicio servicio que genera el informe
     * @param zona     zona horaria para convertir las fechas
     */
    public InformeInventarioFiltrado(FiltroInventario filtro,
            ServicioInformeInventario servicio, ZoneId zona) {
        this.filtro = Objects.requireNonNull(filtro, "Falta el filtro.");
        this.servicio = Objects.requireNonNull(servicio, "Falta el servicio.");
        this.zona = Objects.requireNonNull(zona, "Falta la zona horaria.");
    }

    /**
     * Datos listos para rellenar el informe.
     *
     * @param parametros parámetros tipados del informe
     * @param filas      filas que cumplen los filtros, con los campos del informe
     */
    public record Preparacion(Map<String, Object> parametros,
            List<Map<String, ?>> filas) {

        public Preparacion {
            parametros = Objects.requireNonNull(parametros);
            filas = List.copyOf(filas);
        }

        /**
         * @return {@code true} si ningún registro cumple los filtros
         */
        public boolean sinResultados() {
            return filas.isEmpty();
        }

        /**
         * @return nueva fuente de datos para un único rellenado
         */
        public JRMapCollectionDataSource fuenteDatos() {
            return new JRMapCollectionDataSource(new ArrayList<>(filas));
        }
    }

    /**
     * Filtra los registros y construye los parámetros del informe.
     *
     * @param registros registros del inventario
     * @param filtros   filtros seleccionados
     * @return parámetros y filas filtradas
     * @throws IllegalArgumentException si los filtros no son válidos
     */
    public Preparacion preparar(Collection<RegistroInventario> registros,
            FiltrosInventario filtros) {
        Objects.requireNonNull(filtros, "Los filtros no pueden ser null.");
        Map<String, Object> parametros =
                filtros.parametros(zona, resumen(filtros));
        List<RegistroInventario> seleccion = filtro.filtrar(registros, filtros);
        return new Preparacion(parametros, filtro.camposInforme(seleccion));
    }

    /**
     * Genera el informe filtrado en el hilo actual, que no puede ser el EDT.
     *
     * @param plantilla flujo de la plantilla abierto (.jasper o .jrxml)
     * @param registros registros del inventario
     * @param filtros   filtros seleccionados
     * @return informe generado; sin páginas si no hay resultados
     * @throws JRException si falla la compilación o el rellenado
     */
    public JasperPrint generar(InputStream plantilla,
            Collection<RegistroInventario> registros,
            FiltrosInventario filtros) throws JRException {
        Preparacion preparacion = preparar(registros, filtros);
        return servicio.generar(plantilla, preparacion.parametros(),
                preparacion.fuenteDatos());
    }

    /**
     * Crea la tarea en segundo plano que genera el informe filtrado.
     *
     * <p>Los filtros se validan y se aplican al crear la tarea; si no son
     * válidos se lanza la excepción y no se crea ninguna tarea.</p>
     *
     * @param abrirPlantilla abre el flujo de la plantilla (.jasper o .jrxml)
     *                       en el hilo secundario
     * @param registros      registros del inventario
     * @param filtros        filtros seleccionados
     * @param receptor       recibe el resultado en el EDT
     * @return tarea lista para {@code execute()}
     * @throws IllegalArgumentException si los filtros no son válidos
     */
    public TareaInformeInventario crearTarea(
            Callable<InputStream> abrirPlantilla,
            Collection<RegistroInventario> registros,
            FiltrosInventario filtros,
            TareaInformeInventario.Receptor receptor) {
        Preparacion preparacion = preparar(registros, filtros);
        return new TareaInformeInventario(abrirPlantilla,
                preparacion.parametros(), preparacion.fuenteDatos(), receptor);
    }

    /**
     * Texto que resume los filtros aplicados, para la cabecera del informe.
     *
     * @param filtros filtros seleccionados
     * @return resumen legible de los filtros
     */
    public static String resumen(FiltrosInventario filtros) {
        Objects.requireNonNull(filtros, "Los filtros no pueden ser null.");
        List<String> partes = new ArrayList<>();

        if (filtros.fechaDesde() != null) {
            partes.add("Del " + fecha(filtros.fechaDesde())
                    + " al " + fecha(filtros.fechaHasta()));
        }

        partes.add(filtros.idAlmacen() == null
                ? "Todos los almacenes"
                : "Almacén " + filtros.idAlmacen());

        if (filtros.idUbicacion() != null) {
            partes.add("Ubicación " + filtros.idUbicacion());
        }

        partes.add(filtros.idCategoria() == null
                ? "Todas las categorías"
                : "Categoría " + filtros.idCategoria());

        partes.add(estados(filtros));

        if (filtros.incluirInactivos()) {
            partes.add("Incluye inactivos");
        }

        return String.join(" · ", partes);
    }

    private static String estados(FiltrosInventario filtros) {
        if (filtros.estados().size() == EstadoStock.values().length) {
            return "Todos los estados";
        }
        List<String> nombres = new ArrayList<>();
        for (EstadoStock estado : EstadoStock.values()) {
            if (filtros.estados().contains(estado)) {
                nombres.add(etiqueta(estado));
            }
        }
        return "Estado: " + String.join(", ", nombres);
    }

    private static String etiqueta(EstadoStock estado) {
        return switch (estado) {
            case NORMAL -> "Normal";
            case BAJO -> "Bajo mínimo";
            case AGOTADO -> "Agotado";
        };
    }

    private static String fecha(LocalDate fecha) {
        return FORMATO_FECHA.format(fecha);
    }
}
