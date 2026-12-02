package com.hangman.model;

import java.io.IOException;

/**
 * Se lanza cuando palabras.txt existe y se pudo leer, pero no contiene ninguna palabra.
 * Permite que el controlador distinga "archivo vacío" de "archivo que no se puede leer".
 */
public class ArchivoVacioException extends IOException {

    private static final long serialVersionUID = 1L;

    public ArchivoVacioException(String mensaje) {
        super(mensaje);
    }
}
