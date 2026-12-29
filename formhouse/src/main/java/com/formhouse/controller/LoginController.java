package com.formhouse.controller;

import com.formhouse.config.Session;
import com.formhouse.config.Settings;
import com.formhouse.dao.UserDao;
import com.formhouse.model.User;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

public class LoginController {

    @FXML private Label schoolNameLabel;
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;

    @FXML
    private void initialize() {
        schoolNameLabel.setText(Settings.schoolName());
        errorLabel.setText("");
    }

    @FXML
    private void handleLogin() {
        String username = usernameField.getText() == null ? "" : usernameField.getText().trim();
        String password = passwordField.getText() == null ? "" : passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Enter username and password.");
            return;
        }

        User user = UserDao.findByCredentials(username, password);
        if (user == null) {
            errorLabel.setText("Invalid username or password.");
            return;
        }

        Session.setUser(user);
        openShell(user);
    }

    private void openShell(User user) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/shell.fxml"));
            Parent root = loader.load();
            ShellController controller = loader.getController();
            controller.setCurrentUser(user);

            Stage stage = (Stage) usernameField.getScene().getWindow();
            Scene scene = new Scene(root, 1200, 800);
            scene.getStylesheets().add(getClass().getResource("/css/app.css").toExternalForm());
            stage.setScene(scene);
            stage.setTitle("Formhouse — " + Settings.schoolName());
            stage.centerOnScreen();
        } catch (IOException e) {
            errorLabel.setText("Could not open the desk.");
            e.printStackTrace();
        }
    }
}
