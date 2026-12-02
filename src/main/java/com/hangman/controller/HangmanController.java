package com.hangman.controller;

import com.hangman.model.ArchivoVacioException;
import com.hangman.model.Partida;
import com.hangman.model.RepositorioHistorial;
import com.hangman.model.RepositorioPalabras;
import com.hangman.model.ResultadoJugada;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.nio.file.AccessDeniedException;
import java.nio.file.FileSystemException;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Controlador (MVC): recibe los eventos de la vista (hangman-view.fxml),
 * se los pasa al modelo (Partida y repositorios) y actualiza la vista con el resultado.
 */
public class HangmanController {

    // ---------- Vista (inyectada desde el FXML) ----------
    @FXML private VBox raiz;
    @FXML private TextField txtNombre;
    @FXML private HBox hboxCasillas;
    @FXML private Label lblIntentos;
    @FXML private Label lblLetrasProbadas;
    @FXML private Label lblMensaje;
    @FXML private Label lblResultado;
    @FXML private ListView<String> lvHistorial;

    // ---------- Modelo ----------
    private final RepositorioPalabras repositorioPalabras = new RepositorioPalabras(Path.of("palabras.txt"));
    private final RepositorioHistorial repositorioHistorial = new RepositorioHistorial(Path.of("historial.txt"));
    private Partida partida;            // null mientras no haya partida
    private String nombreJugador;
    private boolean resultadoGuardado;  // garantiza que cada partida se guarde UNA sola vez

    /** JavaFX lo llama automáticamente después de inyectar los @FXML. */
    @FXML
    private void initialize() {
        // El teclado se escucha en toda la escena (no en un campo de texto):
        // cuando la ventana tiene escena, se registra un filtro de KEY_TYPED.
        raiz.sceneProperty().addListener((obs, escenaAnterior, escenaNueva) -> {
            if (escenaNueva != null) {
                escenaNueva.addEventFilter(KeyEvent.KEY_TYPED, this::onTeclaTecleada);
            }
        });
        limpiarTablero();
        mostrarMensaje("Escribe tu nombre y pulsa «Nueva partida».");
    }

    // =====================================================================
    // Eventos de la vista
    // =====================================================================

    @FXML
    private void onNuevaPartida() {
        String nombre = txtNombre.getText() == null ? "" : txtNombre.getText().trim();

        // 1. Validar el nombre
        if (nombre.isEmpty()) {
            mostrarMensaje("Escribe el nombre del jugador antes de iniciar.");
            return;
        }
        if (nombre.contains(",")) {
            mostrarMensaje("El nombre no puede contener comas.");
            return;
        }

        // 2. Leer palabras.txt (se lee en cada partida) y elegir una palabra al azar
        String palabra;
        try {
            palabra = repositorioPalabras.elegirPalabraAleatoria();
        } catch (ArchivoVacioException e) {
            terminarSinPartida("El archivo palabras.txt está vacío. Agrega al menos una palabra (una por línea) "
                    + "y pulsa «Nueva partida».");
            return;
        } catch (NoSuchFileException e) {
            terminarSinPartida("No se encontró el archivo palabras.txt. Agrégalo y pulsa «Nueva partida» otra vez.");
            return;
        } catch (AccessDeniedException e) {
            terminarSinPartida("No hay permiso para leer palabras.txt. Revisa el archivo y vuelve a intentar.");
            return;
        } catch (IOException e) {
            terminarSinPartida("No se pudo leer palabras.txt: " + describirError(e));
            return;
        }

        // 3. Reiniciar: nueva Partida = casillas, letras probadas e intentos desde cero
        nombreJugador = nombre;
        partida = new Partida(palabra);
        resultadoGuardado = false;
        txtNombre.setDisable(true); // durante la partida el teclado es solo para jugar
        lblResultado.setText("");
        lblResultado.getStyleClass().removeAll("victoria", "derrota");
        crearCasillas();
        actualizarVista();
        mostrarMensaje("¡Partida iniciada, " + nombreJugador + "! Teclea una letra.");
        raiz.requestFocus();
    }

    @FXML
    private void onVerHistorial() {
        if (!repositorioHistorial.existe()) {
            lvHistorial.getItems().setAll("No hay partidas guardadas.");
            return;
        }
        try {
            List<String> registros = repositorioHistorial.leerRegistros();
            if (registros.isEmpty()) {
                lvHistorial.getItems().setAll("No hay partidas guardadas.");
            } else {
                lvHistorial.getItems().setAll(
                        registros.stream().map(this::formatearRegistro).collect(Collectors.toList()));
            }
        } catch (IOException e) {
            lvHistorial.getItems().setAll("No se pudo leer historial.txt: " + describirError(e));
        }
    }

    /** Filtro de teclado de la escena: cada letra tecleada se procesa directamente. */
    private void onTeclaTecleada(KeyEvent evento) {
        if (partida == null) {
            return; // sin partida, dejar que el teclado escriba normalmente (ej. el nombre)
        }
        String texto = evento.getCharacter();
        if (texto == null || texto.isEmpty() || Character.isISOControl(texto.charAt(0))) {
            return; // Enter, Tab, Backspace, etc.: no son jugadas
        }
        if (partida.isTerminada() && txtNombre.isFocused()) {
            return; // partida terminada: se puede volver a escribir el nombre
        }
        evento.consume(); // la letra no llega a ningún otro control
        procesarJugada(texto);
    }

    // =====================================================================
    // Lógica del controlador
    // =====================================================================

    private void procesarJugada(String texto) {
        char letra = texto.charAt(0);
        String letraMostrada = texto.toUpperCase();

        // Más de un carácter (ej. un emoji) también es un dato inválido
        ResultadoJugada resultado = texto.length() == 1
                ? partida.procesarLetra(letra)
                : ResultadoJugada.INVALIDA;

        switch (resultado) {
            case ACIERTO -> {
                int veces = partida.contarApariciones(letra);
                mostrarMensaje("¡Bien! La letra " + letraMostrada + " aparece "
                        + veces + (veces == 1 ? " vez." : " veces."));
            }
            case FALLO -> mostrarMensaje("La letra " + letraMostrada
                    + " no está en la palabra. Pierdes un intento.");
            case REPETIDA -> mostrarMensaje("Ya probaste la letra " + letraMostrada
                    + ". No se descuentan intentos.");
            case INVALIDA -> mostrarMensaje("«" + texto + "» no es una letra válida. Usa letras de la A a la Z o la Ñ.");
            case PARTIDA_TERMINADA -> mostrarMensaje("La partida terminó. Pulsa «Nueva partida» para jugar otra vez.");
        }

        actualizarVista();

        if (partida.isTerminada() && resultado != ResultadoJugada.PARTIDA_TERMINADA) {
            finalizarPartida();
        }
    }

    /** Se ejecuta una sola vez: justo en la jugada que gana o pierde. */
    private void finalizarPartida() {
        String resultado = partida.getResultado(); // "Victoria" o "Derrota"
        lblResultado.setText(resultado + " · La palabra era: " + partida.getPalabraSecreta().toUpperCase());
        lblResultado.getStyleClass().add(partida.isVictoria() ? "victoria" : "derrota");
        revelarPalabra();
        txtNombre.setDisable(false);

        if (!resultadoGuardado) {
            resultadoGuardado = true; // se marca antes de escribir: aunque falle, no se repite
            try {
                repositorioHistorial.agregarRegistro(nombreJugador, partida.getPalabraSecreta(),
                        resultado, partida.getErrores());
            } catch (IOException e) {
                // El resultado (lblResultado) sigue visible; solo se informa el error
                mostrarMensaje("No se pudo guardar el resultado en historial.txt: " + describirError(e)
                        + " Esta partida no quedó registrada.");
            }
        }
    }

    private void terminarSinPartida(String mensaje) {
        partida = null;
        limpiarTablero();
        mostrarMensaje(mensaje); // «Nueva partida» sigue habilitado para reintentar
    }

    // =====================================================================
    // Actualización de la vista
    // =====================================================================

    /** Una casilla (Label) por cada letra de la palabra secreta. */
    private void crearCasillas() {
        hboxCasillas.getChildren().clear();
        for (int i = 0; i < partida.getPalabraSecreta().length(); i++) {
            Label casilla = new Label("");
            casilla.getStyleClass().add("casilla");
            hboxCasillas.getChildren().add(casilla);
        }
    }

    private void actualizarVista() {
        String palabra = partida.getPalabraSecreta();
        for (int i = 0; i < palabra.length(); i++) {
            char c = palabra.charAt(i);
            Label casilla = (Label) hboxCasillas.getChildren().get(i);
            casilla.setText(partida.getLetrasProbadas().contains(c)
                    ? String.valueOf(Character.toUpperCase(c)) : "");
        }
        lblIntentos.setText("Intentos restantes: " + partida.getIntentosRestantes()
                + " de " + Partida.MAX_ERRORES + "   ·   Errores: " + partida.getErrores());
        lblLetrasProbadas.setText("Letras probadas: " + (partida.getLetrasProbadas().isEmpty()
                ? "-"
                : partida.getLetrasProbadas().stream()
                    .map(l -> String.valueOf(Character.toUpperCase(l)))
                    .collect(Collectors.joining(" "))));
    }

    /** Al terminar, muestra en las casillas las letras que faltaban (en otro color). */
    private void revelarPalabra() {
        String palabra = partida.getPalabraSecreta();
        for (int i = 0; i < palabra.length(); i++) {
            Label casilla = (Label) hboxCasillas.getChildren().get(i);
            if (casilla.getText().isEmpty()) {
                casilla.setText(String.valueOf(Character.toUpperCase(palabra.charAt(i))));
                casilla.getStyleClass().add("casilla-revelada");
            }
        }
    }

    private void limpiarTablero() {
        hboxCasillas.getChildren().clear();
        lblIntentos.setText("Intentos restantes: " + Partida.MAX_ERRORES + " de " + Partida.MAX_ERRORES);
        lblLetrasProbadas.setText("Letras probadas: -");
        lblResultado.setText("");
        lblResultado.getStyleClass().removeAll("victoria", "derrota");
        txtNombre.setDisable(false);
    }

    private void mostrarMensaje(String mensaje) {
        lblMensaje.setText(mensaje);
    }

    /**
     * Traduce una IOException a una causa entendible para el usuario.
     * (En algunas excepciones, getMessage() solo devuelve la ruta del archivo).
     */
    private String describirError(IOException e) {
        if (e instanceof NoSuchFileException) {
            return "el archivo no existe.";
        }
        if (e instanceof AccessDeniedException) {
            return "no hay permiso para usar el archivo (puede estar bloqueado, ser de solo lectura o ser una carpeta).";
        }
        if (e instanceof FileSystemException fse && fse.getReason() != null) {
            return fse.getReason() + ".";
        }
        return e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName();
    }

    /** "Sara,palabra,Victoria,2" -> "Sara · palabra · Victoria · 2 errores" */
    private String formatearRegistro(String linea) {
        String[] partes = linea.split(",");
        if (partes.length != 4) {
            return linea;
        }
        return partes[0] + " · " + partes[1] + " · " + partes[2] + " · " + partes[3] + " errores";
    }
}
