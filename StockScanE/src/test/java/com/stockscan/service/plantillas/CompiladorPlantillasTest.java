package com.stockscan.service.plantillas;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperReport;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas del compilador que usa Maven para generar los .jasper.
 *
 * @author Ángel Luis Sánchez
 */
class CompiladorPlantillasTest {

    @TempDir
    Path carpeta;

    private void copiarDiseno(String nombre) throws Exception {
        try (InputStream flujo = PlantillasInforme.abrir("/reports/" + nombre)) {
            Files.copy(flujo, carpeta.resolve(nombre));
        }
    }

    @Test
    void compilaTodasLasPlantillasDeLaCarpeta() throws Exception {
        copiarDiseno("InventarioPrueba.jrxml");
        copiarDiseno("InformeStockReposicion.jrxml");
        Files.writeString(carpeta.resolve("leeme.txt"), "no es una plantilla");

        List<Path> compiladas = CompiladorPlantillas.compilarCarpeta(carpeta);

        assertEquals(List.of(
                carpeta.resolve("InformeStockReposicion.jasper"),
                carpeta.resolve("InventarioPrueba.jasper")), compiladas);
        for (Path compilada : compiladas) {
            assertTrue(Files.size(compilada) > 0);
            try (InputStream flujo = Files.newInputStream(compilada)) {
                JasperReport informe = PlantillasInforme.cargar(flujo);
                assertNotNull(informe.getName());
            }
        }
    }

    @Test
    void unaPlantillaConErroresParaLaConstruccionYDiceCual() throws Exception {
        Files.writeString(carpeta.resolve("Rota.jrxml"), "<jasperReport>");

        JRException error = assertThrows(JRException.class,
                () -> CompiladorPlantillas.compilarCarpeta(carpeta));
        assertTrue(error.getMessage().contains("Rota.jrxml"));
        assertFalse(Files.exists(carpeta.resolve("Rota.jasper")));
    }

    @Test
    void unaCarpetaQueNoExisteParaLaConstruccion() {
        assertThrows(java.io.IOException.class,
                () -> CompiladorPlantillas.compilarCarpeta(carpeta.resolve("no-existe")));
    }

    @Test
    void sinPlantillasElMainFalla() {
        assertThrows(java.io.IOException.class,
                () -> CompiladorPlantillas.main(new String[] {carpeta.toString()}));
        assertThrows(IllegalArgumentException.class,
                () -> CompiladorPlantillas.main(new String[0]));
    }
}
