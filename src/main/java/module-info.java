module com.hangman {
    requires javafx.controls;
    requires javafx.fxml;

    // FXMLLoader necesita acceso por reflexión al controlador (@FXML privados)
    opens com.hangman.controller to javafx.fxml;

    // JavaFX necesita poder crear la clase Main (Application)
    exports com.hangman;
}
