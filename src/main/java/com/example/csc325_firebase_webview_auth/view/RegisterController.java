package com.example.csc325_firebase_webview_auth.view;

import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.UserRecord;
import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.io.IOException;

public class RegisterController {

    @FXML
    private TextField firstNameField;

    @FXML
    private TextField lastNameField;

    @FXML
    private TextField emailField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private PasswordField confirmPasswordField;

    @FXML
    private void registerButtonClicked() throws IOException {

        String firstName = firstNameField.getText();
        String lastName = lastNameField.getText();
        String email = emailField.getText();
        String password = passwordField.getText();
        String confirmPassword = confirmPasswordField.getText();

        if (email.isEmpty() || password.isEmpty()) {
            System.out.println("Email and password are required.");
            return;
        }

        if (!password.equals(confirmPassword)) {
            System.out.println("Passwords must match.");
            return;
        }

        if (password.length() < 6) {
            System.out.println("Password must have 6 or more characters.");
            return;
        }

        UserRecord.CreateRequest request = new UserRecord.CreateRequest()
                .setEmail(email)
                .setPassword(password)
                .setDisplayName(firstName + " " + lastName)
                .setDisabled(false);

        try {
            UserRecord userRecord = App.fauth.createUser(request);
            System.out.println("User created: " + userRecord.getUid());

            App.setRoot("/files/Main.fxml");

        } catch (FirebaseAuthException e) {
            System.out.println("Exception: Could not create user.");
            e.printStackTrace();
        }
    }

    @FXML
    private void backButtonClicked() throws IOException {
        App.setRoot("/files/Login.fxml");
    }
}