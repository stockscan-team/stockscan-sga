package com.stockscan.service.plantillas;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;

/**
 * Compila las plantillas {@code .jrxml} a {@code .jasper} durante la
 * construcción del proyecto.
 *
 * <p>Maven lo ejecuta en la fase {@code process-classes}, después de copiar
 * los recursos a {@code target/classes/reports}. Cada {@code .jasper} se
 * guarda junto a su {@code .jrxml}, así que el {@code maven-jar-plugin} lo
 * mete en la carpeta {@code reports} del JAR sin más configuración.</p>
 *
 * <p>Si una plantilla tiene un error, la construcción se para con el nombre
 * del archivo, en lugar de descubrirlo al abrir el informe.</p>
 *
 * @author Ángel Luis Sánchez
 */
public final class CompiladorPlantillas {

    private CompiladorPlantillas() {
    }

    /**
     * Compila todas las plantillas {@code .jrxml} de una carpeta.
     *
     * @param carpeta carpeta con las plantillas, normalmente
     *                {@code target/classes/reports}
     * @return los {@code .jasper} generados, ordenados por nombre
     * @throws IOException si la carpeta no existe o no se puede leer
     * @throws JRException si alguna plantilla no compila
     */
    public static List<Path> compilarCarpeta(Path carpeta)
            throws IOException, JRException {
        if (carpeta == null || !Files.isDirectory(carpeta)) {
            throw new IOException(
                    "No existe la carpeta de plantillas: " + carpeta);
        }

        List<Path> disenos;
        try (Stream<Path> archivos = Files.list(carpeta)) {
            disenos = archivos
                    .filter(Files::isRegularFile)
                    .filter(p -> p.getFileName().toString()
                            .endsWith(PlantillasInforme.EXTENSION_DISENO))
                    .sorted()
                    .toList();
        }

        List<Path> compiladas = new ArrayList<>();
        for (Path diseno : disenos) {
            compiladas.add(compilar(diseno));
        }
        return compiladas;
    }

    /**
     * Compila una plantilla y deja el {@code .jasper} a su lado.
     *
     * @param diseno archivo {@code .jrxml}
     * @return el {@code .jasper} generado
     * @throws JRException si la plantilla no compila
     */
    public static Path compilar(Path diseno) throws JRException {
        Path destino = diseno.resolveSibling(PlantillasInforme.rutaCompilada(
                diseno.getFileName().toString()));
        try {
            JasperCompileManager.compileReportToFile(
                    diseno.toString(), destino.toString());
        } catch (JRException error) {
            throw new JRException("No se ha podido compilar la plantilla "
                    + diseno.getFileName() + ": " + error.getMessage(), error);
        }
        return destino;
    }

    /**
     * Punto de entrada que usa Maven.
     *
     * @param args carpeta de las plantillas
     * @throws Exception si falta la carpeta o alguna plantilla no compila,
     *                   para que falle la construcción
     */
    public static void main(String[] args) throws Exception {
        if (args.length != 1) {
            throw new IllegalArgumentException(
                    "Uso: CompiladorPlantillas <carpeta de plantillas>");
        }

        Path carpeta = Path.of(args[0]);
        List<Path> compiladas = compilarCarpeta(carpeta);

        if (compiladas.isEmpty()) {
            throw new IOException(
                    "No hay plantillas .jrxml en " + carpeta.toAbsolutePath());
        }

        for (Path compilada : compiladas) {
            System.out.println("[plantillas] Compilada "
                    + compilada.getFileName() + " ("
                    + Files.size(compilada) + " bytes)");
        }
    }
}
