package com.example.csc325_firebase_webview_auth.view;

import com.example.csc325_firebase_webview_auth.model.Person;
import com.example.csc325_firebase_webview_auth.viewmodel.AccessDataViewModel;
import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.DocumentReference;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.google.cloud.firestore.QuerySnapshot;
import com.google.cloud.firestore.WriteResult;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.UserRecord;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ExecutionException;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;

public class AccessFBView {

    @FXML
    private TextField nameField;

    @FXML
    private TextField majorField;

    @FXML
    private TextField ageField;

    @FXML
    private Button writeButton;

    @FXML
    private Button readButton;

    @FXML
    private TableView<Person> tableView;

    @FXML
    private TableColumn<Person, String> nameColumn;

    @FXML
    private TableColumn<Person, String> majorColumn;

    @FXML
    private TableColumn<Person, Integer> ageColumn;

    @FXML
    private ImageView profileImageView;

    private boolean key;

    private ObservableList<Person> listOfUsers = FXCollections.observableArrayList();

    private Person person;

    public ObservableList<Person> getListOfUsers() {
        return listOfUsers;
    }

    @FXML
    private void initialize() {

        AccessDataViewModel accessDataViewModel = new AccessDataViewModel();

        nameField.textProperty().bindBidirectional(accessDataViewModel.userNameProperty());
        majorField.textProperty().bindBidirectional(accessDataViewModel.userMajorProperty());

        writeButton.disableProperty().bind(
                accessDataViewModel.isWritePossibleProperty().not());

        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        majorColumn.setCellValueFactory(new PropertyValueFactory<>("major"));
        ageColumn.setCellValueFactory(new PropertyValueFactory<>("age"));

        tableView.setItems(listOfUsers);

        Image defaultImage = new Image(
                getClass().getResource("/files/default_profile_pic.jpg").toExternalForm()
        );

        profileImageView.setImage(defaultImage);
    }

    @FXML
    private void addRecord(ActionEvent event) {
        addData();
    }

    @FXML
    private void readRecord(ActionEvent event) {
        readFirebase();
    }

    @FXML
    private void regRecord(ActionEvent event) {
        registerUser();
    }

    @FXML
    private void switchToSecondary() {

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Choose Profile Picture");

        File file = fileChooser.showOpenDialog(null);

        if (file != null) {

            Image image = new Image(file.toURI().toString());

            profileImageView.setImage(image);

            System.out.println("Profile picture selected.");
        }
    }

    @FXML
    private void goToLogin() throws IOException {
        App.setRoot("/files/Login.fxml");
    }

    @FXML
    private void goToRegister() throws IOException {
        App.setRoot("/files/Register.fxml");
    }

    @FXML
    private void goToMain() throws IOException {
        App.setRoot("/files/Main.fxml");
    }

    @FXML
    private void closeProgram() {
        System.exit(0);
    }

    public void addData() {

        DocumentReference docRef = App.fstore.collection("References").document(UUID.randomUUID().toString());

        Map<String, Object> data = new HashMap<>();
        data.put("Name", nameField.getText());
        data.put("Major", majorField.getText());
        data.put("Age", Integer.parseInt(ageField.getText()));

        //asynchronously write data
        ApiFuture<WriteResult> result = docRef.set(data);

        System.out.println("Record added to Firebase.");
    }

    public boolean readFirebase() {

        key = false;

        //asynchronously retrieve all documents
        ApiFuture<QuerySnapshot> future = App.fstore.collection("References").get();
        // future.get() blocks on response
        List<QueryDocumentSnapshot> documents;

        try {
            documents = future.get().getDocuments();

            if (documents.size() > 0) {

                listOfUsers.clear();

                System.out.println("Reading records from Firebase...");

                for (QueryDocumentSnapshot document : documents) {

                    System.out.println(document.getId() + " => " + document.getData().get("Name"));

                    person = new Person(
                            String.valueOf(document.getData().get("Name")),
                            document.getData().get("Major").toString(),
                            Integer.parseInt(document.getData().get("Age").toString())
                    );

                    listOfUsers.add(person);
                }

            } else {
                System.out.println("No data found.");
            }

            key = true;

        } catch (InterruptedException | ExecutionException ex) {
            ex.printStackTrace();
        }

        return key;
    }

    public void sendVerificationEmail() {
        try {
            UserRecord user = App.fauth.getUser("name");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public boolean registerUser() {

        UserRecord.CreateRequest request = new UserRecord.CreateRequest()
                .setEmail("user@example.com")
                .setEmailVerified(false)
                .setPassword("secretPassword")
                .setPhoneNumber("+11234567890")
                .setDisplayName("John Doe")
                .setDisabled(false);

        UserRecord userRecord;

        try {
            userRecord = App.fauth.createUser(request);
            System.out.println("Successfully created new user: " + userRecord.getUid());
            return true;

        } catch (FirebaseAuthException ex) {
            ex.printStackTrace();
            return false;
        }
    }

    @FXML
    private void showAbout() {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);

        alert.setTitle("About");
        alert.setHeaderText("Module 06 Assignment");
        alert.setContentText("CSC325 - Module 06 Assignment");

        alert.showAndWait();
    }
}