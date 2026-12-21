package com.stockscan.service.pdf;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Descomprime la distribución en otra carpeta, con espacios y tildes, y
 * exporta los informes desde un proceso de Java independiente del proyecto.
 *
 * @author Carmen Monge Montes
 */
class PortabilidadDistribucionIT {

    @TempDir
    Path temporal;

    @Test
    void laDistribucionExportaLosPdfFueraDelProyecto() throws Exception {
        Path destino = Files.createDirectories(
                temporal.resolve("Distribución de almacén"));
        descomprimir(destino);

        Path aplicacion = destino.resolve("StockScan-SGA");
        Path salida = temporal.resolve("salida.txt");

        Process proceso = new ProcessBuilder(
                Path.of(System.getProperty("java.home"), "bin", "java").toString(),
                "-cp", "StockScanE.jar",
                "com.stockscan.service.plantillas.EjemploPlantillasEmpaquetadas")
                .directory(aplicacion.toFile())
                .redirectErrorStream(true)
                .redirectOutput(salida.toFile())
                .start();

        try {
            assertTrue(proceso.waitFor(90, TimeUnit.SECONDS),
                    "La exportación no ha terminado");
        } finally {
            proceso.destroyForcibly();
        }

        assertEquals(0, proceso.exitValue(), new String(
                Files.readAllBytes(salida), StandardCharsets.ISO_8859_1));
        comprobarPdf(aplicacion.resolve("comprobacion-informes"));
    }

    private static void descomprimir(Path destino) throws IOException {
        Path zip = Path.of(System.getProperty("stockscan.jar"))
                .resolveSibling("StockScanE-distribucion.zip");

        try (ZipInputStream entrada = new ZipInputStream(
                Files.newInputStream(zip))) {
            ZipEntry elemento;
            while ((elemento = entrada.getNextEntry()) != null) {
                Path archivo = destino.resolve(elemento.getName()).normalize();
                assertTrue(archivo.startsWith(destino), elemento.getName());

                if (elemento.isDirectory()) {
                    Files.createDirectories(archivo);
                } else {
                    Files.createDirectories(archivo.getParent());
                    Files.copy(entrada, archivo);
                }
            }
        }
    }

    private static void comprobarPdf(Path carpeta) throws IOException {
        List<Path> archivos;
        try (Stream<Path> contenido = Files.list(carpeta)) {
            archivos = contenido.toList();
        }

        assertEquals(2, archivos.size(), archivos.toString());

        for (Path pdf : archivos) {
            try (InputStream flujo = Files.newInputStream(pdf)) {
                assertEquals("%PDF", new String(
                        flujo.readNBytes(4), StandardCharsets.US_ASCII));
            }
        }
    }
}
