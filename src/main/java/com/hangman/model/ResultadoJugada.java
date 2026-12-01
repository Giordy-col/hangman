package com.hangman.model;

/** Resultado de procesar una letra en una {@link Partida}. */
public enum ResultadoJugada {
    ACIERTO,
    FALLO,
    REPETIDA,
    INVALIDA,
    PARTIDA_TERMINADA
}
