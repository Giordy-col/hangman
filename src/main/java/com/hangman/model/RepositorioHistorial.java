package com.hangman.model;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;

/** Guarda y lee los resultados en historial.txt. */
public class RepositorioHistorial {

    private final Path archivo;

    public RepositorioHistorial(Path archivo) {
        this.archivo = archivo;
    }

    /** Agrega una línea al final, sin borrar las anteriores: Sara,palabra,Victoria,2 */
    public void agregarRegistro(String nombre, String palabra, String resultado, int errores) throws IOException {
        String linea = nombre + "," + palabra + "," + resultado + "," + errores;
        Files.writeString(archivo, linea + System.lineSeparator(),
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }

    /** Si el archivo no existe devuelve una lista vacía. */
    public List<String> leerRegistros() throws IOException {
        if (!existe()) {
            return List.of();
        }
        return Files.readAllLines(archivo);
    }

    public boolean existe() {
        return Files.exists(archivo);
    }
}
