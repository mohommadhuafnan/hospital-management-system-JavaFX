package com.example.hospital.controllers;

import com.example.hospital.Main;
import com.example.hospital.models.User;
import com.example.hospital.services.AuthService;
import com.example.hospital.utils.SessionManager;
import com.example.hospital.utils.AlertUtils;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Button loginButton;

    private final AuthService authService = new AuthService();

    @FXML
    private void initialize() {

        usernameField.setText("");
        passwordField.setText("");

        usernameField.setOnAction(e -> passwordField.requestFocus());
        passwordField.setOnAction(e -> handleLogin());
    }

    @FXML
    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText().trim();

        if (username.isEmpty() || password.isEmpty()) {
            AlertUtils.showError("Validation Error", "Please enter both username and password");
            return;
        }

        User user = authService.login(username, password);

        if (user != null) {
            SessionManager.getInstance().setCurrentUser(user);
            loadDashboard();
        } else {
            AlertUtils.showError("Login Failed", "Invalid username or password");
        }
    }

    @FXML
    private void handleSignup() {
        try {
            FXMLLoader loader = new FXMLLoader(Main.class.getResource("views/signup.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) usernameField.getScene().getWindow();
            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.setTitle("Hospital Management System - Sign Up");
            stage.setMaximized(false);
            stage.setWidth(600);
            stage.setHeight(800);
            stage.centerOnScreen();
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            AlertUtils.showError("Navigation Error", "Failed to load signup page");
        }
    }

    private void loadDashboard() {
        try {
            FXMLLoader loader = new FXMLLoader(Main.class.getResource("views/dashboard.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) usernameField.getScene().getWindow();
            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.setTitle("Hospital Management System - Dashboard");
            stage.setMaximized(true);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            AlertUtils.showError("Navigation Error", "Failed to load dashboard");
        }
    }

    @FXML
    private void handleExit() {
        System.exit(0);
    }
}