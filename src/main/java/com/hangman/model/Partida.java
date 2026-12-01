package com.hangman.model;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

/** Estado y reglas de una partida de Hangman. No depende de JavaFX. */
public class Partida {

    public static final int MAX_ERRORES = 6;

    private final String palabraSecreta;
    private final Set<Character> letrasProbadas = new LinkedHashSet<>();
    private int errores;

    public Partida(String palabraSecreta) {
        if (palabraSecreta == null || palabraSecreta.isBlank()) {
            throw new IllegalArgumentException("La palabra secreta no puede estar vacía");
        }
        this.palabraSecreta = palabraSecreta.trim().toLowerCase();
    }

    public ResultadoJugada procesarLetra(char letra) {
        if (isTerminada()) {
            return ResultadoJugada.PARTIDA_TERMINADA;
        }

        char c = Character.toLowerCase(letra);
        if (!esLetraValida(c)) {
            return ResultadoJugada.INVALIDA;
        }
        if (letrasProbadas.contains(c)) {
            return ResultadoJugada.REPETIDA;
        }

        letrasProbadas.add(c);
        if (palabraSecreta.indexOf(c) >= 0) {
            return ResultadoJugada.ACIERTO;
        }
        errores++;
        return ResultadoJugada.FALLO;
    }

    private boolean esLetraValida(char c) {
        return (c >= 'a' && c <= 'z') || c == 'ñ';
    }

    /** Ej.: "palabra" con la 'a' probada -> "_ a _ a _ _ a". */
    public String getPalabraVisible() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < palabraSecreta.length(); i++) {
            if (i > 0) {
                sb.append(' ');
            }
            char c = palabraSecreta.charAt(i);
            sb.append(letrasProbadas.contains(c) ? c : '_');
        }
        return sb.toString();
    }

    /** Extra (útil para el mensaje "La letra A aparece 3 veces"). */
    public int contarApariciones(char letra) {
        char c = Character.toLowerCase(letra);
        int n = 0;
        for (int i = 0; i < palabraSecreta.length(); i++) {
            if (palabraSecreta.charAt(i) == c) {
                n++;
            }
        }
        return n;
    }

    public int getErrores() {
        return errores;
    }

    public int getIntentosRestantes() {
        return MAX_ERRORES - errores;
    }

    public Set<Character> getLetrasProbadas() {
        return Collections.unmodifiableSet(letrasProbadas);
    }

    public boolean isVictoria() {
        for (int i = 0; i < palabraSecreta.length(); i++) {
            if (!letrasProbadas.contains(palabraSecreta.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    public boolean isDerrota() {
        return errores >= MAX_ERRORES;
    }

    public boolean isTerminada() {
        return isVictoria() || isDerrota();
    }

    public String getPalabraSecreta() {
        return palabraSecreta;
    }

    public String getResultado() {
        if (isVictoria()) {
            return "Victoria";
        }
        if (isDerrota()) {
            return "Derrota";
        }
        return "En curso";
    }
}
