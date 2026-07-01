package com.example.csc325_firebase_webview_auth.view;

import javafx.animation.PauseTransition;
import javafx.fxml.Initializable;
import javafx.util.Duration;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

public class SplashController implements Initializable {

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

        PauseTransition pause = new PauseTransition(Duration.seconds(3));

        pause.setOnFinished(event -> {

            try {
                App.setRoot("/files/Login.fxml");
            } catch (IOException e) {
                e.printStackTrace();
            }

        });

        pause.play();

    }

}