package com.stockscan.service.totales;

import com.stockscan.service.filtros.RegistroInventario;
import java.util.Collection;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 *
 * @author Álvaro López De San Román
 */
public class CalculadoraInventario {

    public TotalesInventario calcular(
            Collection<RegistroInventario> registros) {

        Objects.requireNonNull(
                registros, "La colección no puede ser null.");

        Set<String> codigos = new HashSet<>();
        long unidades = 0;
        int filas = 0;

        for (RegistroInventario registro : registros) {
            Objects.requireNonNull(
                    registro, "La colección contiene un registro null.");

            codigos.add(registro.codigo());
            unidades += registro.existencias();
            filas++;
        }

        return new TotalesInventario(
                codigos.size(), unidades, filas);
    }
}