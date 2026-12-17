package com.stockscan.service.pdf;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.Locale;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperPrint;

/**
 *
 * @author Álvaro López De San Román
 */
public class ServicioExportacionPdf {

    public Path exportar(JasperPrint informe, Path destino)
            throws JRException, IOException {

        if (informe == null) {
            throw new IllegalArgumentException(
                    "No hay un informe para exportar.");
        }

        if (informe.getPages().isEmpty()) {
            throw new IllegalArgumentException(
                    "El informe no contiene páginas para exportar.");
        }

        if (destino == null
                || destino.getFileName() == null
                || !destino.getFileName().toString()
                        .toLowerCase(Locale.ROOT).endsWith(".pdf")) {

            throw new IllegalArgumentException(
                    "Selecciona un archivo con extensión .pdf.");
        }

        Path archivo = destino.toAbsolutePath().normalize();
        Path carpeta = archivo.getParent();

        if (!Files.isDirectory(carpeta)) {
            throw new IOException(
                    "La carpeta de destino no existe.");
        }

        if (Files.exists(archivo, LinkOption.NOFOLLOW_LINKS)) {
            throw new IOException(
                    "El archivo ya existe. Selecciona otro nombre.");
        }

        Path temporal = Files.createTempFile(
                carpeta, "stockscan-", ".tmp");

        try {
            try (OutputStream salida =
                    Files.newOutputStream(temporal)) {

                JasperExportManager.exportReportToPdfStream(
                        informe, salida);
            }

            Files.move(temporal, archivo);

            return archivo;

        } catch (JRException | IOException | RuntimeException error) {
            try {
                Files.deleteIfExists(temporal);
            } catch (IOException limpieza) {
                error.addSuppressed(limpieza);
            }

            throw error;
        }
    }
}