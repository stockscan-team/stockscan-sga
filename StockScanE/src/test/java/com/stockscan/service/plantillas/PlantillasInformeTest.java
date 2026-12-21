package com.stockscan.service.plantillas;

import com.stockscan.service.graficos.InformeStockReposicion;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperReport;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.DisabledOnOs;
import org.junit.jupiter.api.condition.OS;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas de la carga de plantillas desde el classpath.
 *
 * @author Ángel Luis Sánchez
 */
class PlantillasInformeTest {

    @Test
    void cadaDisenoTieneSuPlantillaCompiladaEnReports() {
        for (String compilada : PlantillasInforme.COMPILADAS) {
            assertTrue(compilada.startsWith("/reports/"), compilada);
            assertNotNull(PlantillasInforme.ubicacion(compilada),
                    "Falta " + compilada + ": ¿se ha ejecutado process-classes?");

            String diseno = compilada.replace(".jasper", ".jrxml");
            assertNotNull(PlantillasInforme.ubicacion(diseno),
                    "Falta el diseño " + diseno);
        }
    }

    @Test
    void elJasperSeCargaSinCompilarYCoincideConSuDiseno() throws Exception {
        for (String compilada : PlantillasInforme.COMPILADAS) {
            JasperReport desdeJasper = PlantillasInforme.cargar(compilada);
            JasperReport desdeJrxml = PlantillasInforme.cargar(
                    compilada.replace(".jasper", ".jrxml"));

            assertEquals(desdeJrxml.getName(), desdeJasper.getName());
            assertEquals(desdeJrxml.getPageWidth(), desdeJasper.getPageWidth());
            assertEquals(desdeJrxml.getFields().length,
                    desdeJasper.getFields().length);
        }
    }

    @Test
    void elJasperEsUnObjetoSerializadoYNoUnXml() throws Exception {
        try (InputStream flujo = PlantillasInforme.abrir(
                PlantillasInforme.STOCK_REPOSICION)) {
            byte[] cabecera = flujo.readNBytes(2);
            assertEquals((byte) 0xAC, cabecera[0]);
            assertEquals((byte) 0xED, cabecera[1]);
        }
    }

    @Test
    void elInformeDeStockUsaLaPlantillaCompilada() throws Exception {
        assertTrue(InformeStockReposicion.PLANTILLA.endsWith(".jasper"));
        try (InputStream flujo = InformeStockReposicion.abrirPlantilla()) {
            assertEquals("InformeStockReposicion",
                    PlantillasInforme.cargar(flujo).getName());
        }
    }

    @Test
    void laRutaSinBarraInicialTambienFunciona() throws Exception {
        try (InputStream flujo = PlantillasInforme.abrir(
                "reports/InventarioPrueba.jasper")) {
            assertNotNull(flujo);
        }
    }

    @Test
    void unaPlantillaQueNoExisteDaUnMensajeClaro() {
        IllegalStateException error = assertThrows(IllegalStateException.class,
                () -> PlantillasInforme.abrir("/reports/NoExiste.jasper"));
        assertTrue(error.getMessage().contains("/reports/NoExiste.jasper"));
        assertNull(PlantillasInforme.ubicacion("/reports/NoExiste.jasper"));
    }

    @Test
    @DisabledOnOs({OS.WINDOWS, OS.MAC})
    void lasRutasConMayusculasDistintasNoSeEncuentran() {
        // Dentro del JAR las rutas distinguen mayúsculas aunque Windows no lo haga.
        assertThrows(IllegalStateException.class,
                () -> PlantillasInforme.abrir("/Reports/informestockreposicion.jasper"));
    }

    @Test
    void rechazaRutasVaciasYFlujosNull() {
        assertThrows(IllegalArgumentException.class,
                () -> PlantillasInforme.abrir(" "));
        assertThrows(IllegalArgumentException.class,
                () -> PlantillasInforme.cargar((InputStream) null));
    }

    @Test
    void unArchivoQueNoEsPlantillaSeRechaza() {
        InputStream basura = new ByteArrayInputStream(
                "esto no es una plantilla".getBytes(StandardCharsets.UTF_8));
        assertThrows(JRException.class, () -> PlantillasInforme.cargar(basura));
    }

    @Test
    void calculaLaRutaCompiladaDeUnDiseno() {
        assertEquals("/reports/A.jasper",
                PlantillasInforme.rutaCompilada("/reports/A.jrxml"));
        assertThrows(IllegalArgumentException.class,
                () -> PlantillasInforme.rutaCompilada("/reports/A.jasper"));
    }

    @Test
    void enLasPruebasLasPlantillasSalenDeTargetClasses() {
        URL ubicacion = PlantillasInforme.ubicacion(PlantillasInforme.INVENTARIO);
        assertFalse(EjemploPlantillasEmpaquetadas.esJar(ubicacion),
                "Con mvn test se leen de target/classes; el JAR se prueba en PlantillasEmpaquetadasIT");
    }
}
