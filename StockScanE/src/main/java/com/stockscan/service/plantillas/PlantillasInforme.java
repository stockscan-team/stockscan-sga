package com.stockscan.service.plantillas;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.List;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.util.JRLoader;

/**
 * Carga las plantillas de los informes desde el classpath.
 *
 * <p>Al construir el proyecto, {@link CompiladorPlantillas} compila cada
 * {@code .jrxml} de {@code src/main/resources/reports} a un {@code .jasper}
 * que queda en la misma carpeta {@code reports} del JAR. La aplicación abre
 * siempre esas plantillas con {@code getResourceAsStream()}, nunca con rutas
 * de disco, para que funcionen igual desde NetBeans que desde el JAR.</p>
 *
 * <p>{@link #cargar(InputStream)} admite las dos versiones de una plantilla:
 * si el flujo es un {@code .jasper} ya compilado lo carga directamente y, si
 * es un {@code .jrxml}, lo compila en ese momento.</p>
 *
 * @author Ángel Luis Sánchez
 */
public final class PlantillasInforme {

    /** Carpeta del classpath donde están las plantillas. */
    public static final String CARPETA = "/reports/";

    /** Plantilla compilada del informe de inventario. */
    public static final String INVENTARIO =
            CARPETA + "InventarioPrueba.jasper";

    /** Plantilla compilada del «Informe de stock y reposición». */
    public static final String STOCK_REPOSICION =
            CARPETA + "InformeStockReposicion.jasper";

    /** Plantillas compiladas que tienen que viajar dentro del JAR. */
    public static final List<String> COMPILADAS =
            List.of(INVENTARIO, STOCK_REPOSICION);

    /** Extensión de las plantillas compiladas. */
    public static final String EXTENSION_COMPILADA = ".jasper";

    /** Extensión de las plantillas de diseño. */
    public static final String EXTENSION_DISENO = ".jrxml";

    /**
     * Cabecera de un objeto Java serializado (0xACED): así empiezan
     * todos los {@code .jasper}.
     */
    private static final int CABECERA_1 = 0xAC;
    private static final int CABECERA_2 = 0xED;

    private PlantillasInforme() {
    }

    /**
     * Abre una plantilla del classpath con {@code getResourceAsStream()}.
     *
     * @param ruta ruta absoluta en el classpath, por ejemplo
     *             {@code /reports/InformeStockReposicion.jasper}
     * @return flujo abierto; quien lo pide tiene que cerrarlo
     * @throws IllegalArgumentException si la ruta está vacía
     * @throws IllegalStateException si la plantilla no está en el classpath
     */
    public static InputStream abrir(String ruta) {
        String normalizada = normalizar(ruta);
        InputStream flujo = PlantillasInforme.class
                .getResourceAsStream(normalizada);

        if (flujo == null) {
            throw new IllegalStateException(
                    "No se ha encontrado la plantilla " + normalizada
                    + " en el classpath. Comprueba que se ha compilado"
                    + " con «mvn package».");
        }

        return flujo;
    }

    /**
     * Indica dónde se ha encontrado una plantilla. Sirve para comprobar si
     * se está leyendo desde el JAR ({@code jar:file:...}) o desde la carpeta
     * {@code target/classes} ({@code file:...}).
     *
     * @param ruta ruta absoluta en el classpath
     * @return ubicación de la plantilla, o {@code null} si no existe
     * @throws IllegalArgumentException si la ruta está vacía
     */
    public static URL ubicacion(String ruta) {
        return PlantillasInforme.class.getResource(normalizar(ruta));
    }

    /**
     * Abre y carga una plantilla del classpath.
     *
     * @param ruta ruta absoluta en el classpath
     * @return plantilla lista para rellenar
     * @throws JRException si la plantilla está dañada o no compila
     * @throws IOException si no se puede leer
     */
    public static JasperReport cargar(String ruta)
            throws JRException, IOException {
        try (InputStream flujo = abrir(ruta)) {
            return cargar(flujo);
        }
    }

    /**
     * Carga una plantilla a partir de un flujo ya abierto. Si el flujo es un
     * {@code .jasper} lo deserializa con {@link JRLoader}; si es un
     * {@code .jrxml} lo compila con {@link JasperCompileManager}.
     *
     * @param flujo flujo de la plantilla; no se cierra
     * @return plantilla lista para rellenar
     * @throws JRException si la plantilla está dañada o no compila
     * @throws IOException si no se puede leer el flujo
     * @throws IllegalArgumentException si el flujo es {@code null}
     */
    public static JasperReport cargar(InputStream flujo)
            throws JRException, IOException {
        if (flujo == null) {
            throw new IllegalArgumentException(
                    "No se ha encontrado la plantilla del informe.");
        }

        InputStream lector = flujo.markSupported()
                ? flujo : new BufferedInputStream(flujo);

        if (esCompilada(lector)) {
            Object objeto = JRLoader.loadObject(lector);
            if (!(objeto instanceof JasperReport informe)) {
                throw new JRException("El archivo .jasper no contiene"
                        + " una plantilla de JasperReports.");
            }
            return informe;
        }

        return JasperCompileManager.compileReport(lector);
    }

    /**
     * Devuelve la ruta del {@code .jasper} que corresponde a un
     * {@code .jrxml}.
     *
     * @param diseno ruta o nombre de un {@code .jrxml}
     * @return la misma ruta con la extensión {@code .jasper}
     * @throws IllegalArgumentException si no termina en {@code .jrxml}
     */
    public static String rutaCompilada(String diseno) {
        if (diseno == null || !diseno.endsWith(EXTENSION_DISENO)) {
            throw new IllegalArgumentException(
                    "La plantilla de diseño debe terminar en .jrxml: "
                    + diseno);
        }
        return diseno.substring(0, diseno.length() - EXTENSION_DISENO.length())
                + EXTENSION_COMPILADA;
    }

    /**
     * Mira los dos primeros bytes sin consumirlos.
     */
    private static boolean esCompilada(InputStream flujo) throws IOException {
        flujo.mark(2);
        try {
            return flujo.read() == CABECERA_1 && flujo.read() == CABECERA_2;
        } finally {
            flujo.reset();
        }
    }

    private static String normalizar(String ruta) {
        if (ruta == null || ruta.isBlank()) {
            throw new IllegalArgumentException(
                    "La ruta de la plantilla no puede estar vacía.");
        }
        return ruta.startsWith("/") ? ruta : "/" + ruta;
    }
}
