package com.pfm.ui;

import com.pfm.model.User;
import com.pfm.service.AuthService;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.util.function.Consumer;

public class LoginController {
    @FXML
    private TextField usernameField;
    @FXML
    private PasswordField passwordField;

    private final AuthService authService;
    private final Consumer<User> onLoginSuccess;

    public LoginController(AuthService authService, Consumer<User> onLoginSuccess) {
        this.authService = authService;
        this.onLoginSuccess = onLoginSuccess;
    }

    @FXML
    public void handleLogin() {
        try {
            User user = authService.login(usernameField.getText(), passwordField.getText());
            if (user != null) {
                onLoginSuccess.accept(user);
            }
        } catch (Exception e) {
            showAlert("Login Failed", e.getMessage());
        }
    }

    @FXML
    public void handleRegister() {
        try {
            User user = authService.register(usernameField.getText(), passwordField.getText());
            showAlert("Success", "User registered! You can now login.");
        } catch (Exception e) {
            showAlert("Registration Failed", e.getMessage());
        }
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
