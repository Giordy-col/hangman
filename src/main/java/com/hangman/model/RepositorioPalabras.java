package com.hangman.model;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Random;

/** Lee palabras.txt y elige una palabra al azar. */
public class RepositorioPalabras {

    private final Path archivo;
    private final Random random = new Random();

    public RepositorioPalabras(Path archivo) {
        this.archivo = archivo;
    }

    /** Lee el archivo en cada llamada (una vez por partida). */
    public String elegirPalabraAleatoria() throws IOException {
        List<String> palabras = Files.readAllLines(archivo).stream()
                .map(String::trim)
                .filter(linea -> !linea.isEmpty())
                .toList();

        if (palabras.isEmpty()) {
            throw new ArchivoVacioException("El archivo palabras.txt está vacío");
        }
        return palabras.get(random.nextInt(palabras.size()));
    }
}
