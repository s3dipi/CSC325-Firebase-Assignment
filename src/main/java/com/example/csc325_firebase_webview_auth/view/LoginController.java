package com.example.csc325_firebase_webview_auth.view;

import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.UserRecord;
import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.io.IOException;

public class LoginController {

    @FXML
    private TextField emailField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private void loginButtonClicked() throws IOException {

        String email = emailField.getText();
        String password = passwordField.getText();

        if (email.isEmpty() || password.isEmpty()) {
            System.out.println("Enter an email and password.");
            return;
        }

        try {
            UserRecord user = App.fauth.getUserByEmail(email);
            System.out.println("Login user found: " + user.getEmail());

            App.setRoot("/files/Main.fxml");

        } catch (FirebaseAuthException e) {
            System.out.println("Login failed. User cannot be found.");
            e.printStackTrace();
        }
    }

    @FXML
    private void registerButtonClicked() throws IOException {
        App.setRoot("/files/Register.fxml");
    }
}