package com.hangman;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class Main extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/hangman/view/hangman-view.fxml"));
        Parent root = loader.load();
        stage.setTitle("Hangman · El ahorcado");
        stage.setScene(new Scene(root, 640, 620));
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
