package com.example.hospital.controllers;

import com.example.hospital.Main;
import com.example.hospital.models.User;
import com.example.hospital.enums.UserRole;
import com.example.hospital.services.AuthService;
import com.example.hospital.services.UserService;
import com.example.hospital.utils.AlertUtils;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDate;

public class SignupController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private TextField emailField;
    @FXML private TextField fullNameField;
    @FXML private TextField phoneField;
    @FXML private TextField addressField;
    @FXML private ComboBox<String> genderComboBox;
    @FXML private DatePicker dateOfBirthPicker;
    @FXML private ComboBox<String> roleComboBox;
    @FXML private Button signupButton;
    @FXML private Button backToLoginButton;
    @FXML private ScrollPane scrollPane;

    private final AuthService authService = new AuthService();
    private final UserService userService = new UserService();

    @FXML
    private void initialize() {
        // Initialize comboboxes
        genderComboBox.getItems().addAll("Male", "Female", "Other");
        genderComboBox.getSelectionModel().selectFirst();

        roleComboBox.getItems().addAll("PATIENT", "DOCTOR", "STAFF");
        roleComboBox.setValue("PATIENT");

        // Set date picker to allow past dates only
        dateOfBirthPicker.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                setDisable(empty || date.isAfter(LocalDate.now()));
            }
        });

        // Set default date (18 years ago)
        dateOfBirthPicker.setValue(LocalDate.now().minusYears(18));

        // Configure scroll pane
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setStyle("-fx-background-color: transparent; -fx-border-color: transparent;");
    }

    @FXML
    private void handleSignup() {
        // Validate all fields
        if (!validateInputs()) {
            return;
        }

        // Create user object
        User user = new User();
        user.setUsername(usernameField.getText().trim());
        user.setPassword(passwordField.getText().trim());
        user.setEmail(emailField.getText().trim());
        user.setFullName(fullNameField.getText().trim());
        user.setPhone(phoneField.getText().trim());
        user.setAddress(addressField.getText().trim());
        user.setGender(genderComboBox.getValue());

        if (dateOfBirthPicker.getValue() != null) {
            user.setDateOfBirth(java.sql.Date.valueOf(dateOfBirthPicker.getValue()));
        }

        user.setRole(UserRole.valueOf(roleComboBox.getValue()));

        // Register the user
        boolean success = authService.register(user);

        if (success) {
            AlertUtils.showSuccess("Success", "Account created successfully! You can now login.");
            handleBackToLogin();
        }
    }

    private boolean validateInputs() {
        // Check required fields
        if (usernameField.getText().trim().isEmpty()) {
            AlertUtils.showError("Validation Error", "Username is required");
            usernameField.requestFocus();
            return false;
        }

        if (passwordField.getText().trim().isEmpty()) {
            AlertUtils.showError("Validation Error", "Password is required");
            passwordField.requestFocus();
            return false;
        }

        if (!passwordField.getText().equals(confirmPasswordField.getText())) {
            AlertUtils.showError("Validation Error", "Passwords do not match");
            confirmPasswordField.requestFocus();
            return false;
        }

        if (passwordField.getText().length() < 6) {
            AlertUtils.showError("Validation Error", "Password must be at least 6 characters");
            passwordField.requestFocus();
            return false;
        }

        if (emailField.getText().trim().isEmpty()) {
            AlertUtils.showError("Validation Error", "Email is required");
            emailField.requestFocus();
            return false;
        }

        if (!emailField.getText().matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            AlertUtils.showError("Validation Error", "Invalid email format");
            emailField.requestFocus();
            return false;
        }

        if (fullNameField.getText().trim().isEmpty()) {
            AlertUtils.showError("Validation Error", "Full name is required");
            fullNameField.requestFocus();
            return false;
        }

        // Check if username already exists
        if (authService.checkUsernameExists(usernameField.getText().trim())) {
            AlertUtils.showError("Validation Error", "Username already exists");
            usernameField.requestFocus();
            return false;
        }

        // Check if email already exists
        if (userService.checkEmailExists(emailField.getText().trim())) {
            AlertUtils.showError("Validation Error", "Email already registered");
            emailField.requestFocus();
            return false;
        }

        return true;
    }

    @FXML
    private void handleBackToLogin() {
        try {
            FXMLLoader loader = new FXMLLoader(Main.class.getResource("views/login.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) backToLoginButton.getScene().getWindow();
            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.setTitle("Hospital Management System - Login");
            stage.setWidth(900);
            stage.setHeight(1000);
            stage.centerOnScreen();
            stage.show();
        } catch (IOException e) {
            AlertUtils.showError("Navigation Error", "Failed to load login page");
        }
    }
}