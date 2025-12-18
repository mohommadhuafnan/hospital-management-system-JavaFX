package com.example.hospital.controllers;

import com.example.hospital.Main;
import com.example.hospital.models.User;
import com.example.hospital.services.ReportService;
import com.example.hospital.utils.SessionManager;
import com.example.hospital.utils.AlertUtils;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

public class DashboardController {

    @FXML private BorderPane mainPane;
    @FXML private Label welcomeLabel;
    @FXML private Label roleLabel;
    @FXML private Label timeLabel;
    @FXML private Label totalPatientsLabel;
    @FXML private Label totalDoctorsLabel;
    @FXML private Label todayAppointmentsLabel;
    @FXML private Label totalRevenueLabel;

    @FXML private Button patientButton;
    @FXML private Button appointmentButton;
    @FXML private Button doctorButton;
    @FXML private Button billingButton;
    @FXML private Button labButton;
    @FXML private Button pharmacyButton;
    @FXML private Button reportButton;
    @FXML private Button logoutButton;

    private final ReportService reportService = new ReportService();

    @FXML
    private void initialize() {
        User currentUser = SessionManager.getInstance().getCurrentUser();

        if (currentUser != null) {
            welcomeLabel.setText("Welcome, " + currentUser.getFullName());
            roleLabel.setText("Role: " + currentUser.getRole().toString());

            // Update time
            updateTime();

            // Load dashboard stats
            loadDashboardStats();

            // Set up button visibility based on role
            setupRoleBasedAccess(currentUser.getRole());
        } else {
            AlertUtils.showError("Session Error", "No user logged in");
            navigateToLogin();
        }
    }

    private void updateTime() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        timeLabel.setText(LocalDateTime.now().format(formatter));

        // Update time every second
        javafx.animation.Timeline timeline = new javafx.animation.Timeline(
                new javafx.animation.KeyFrame(javafx.util.Duration.seconds(1), e -> {
                    timeLabel.setText(LocalDateTime.now().format(formatter));
                })
        );
        timeline.setCycleCount(javafx.animation.Animation.INDEFINITE);
        timeline.play();
    }

    private void loadDashboardStats() {
        try {
            Map<String, Object> stats = reportService.getDashboardStats();

            totalPatientsLabel.setText(String.valueOf(stats.get("totalPatients")));
            totalDoctorsLabel.setText(String.valueOf(stats.get("totalDoctors")));
            todayAppointmentsLabel.setText(String.valueOf(stats.get("todayAppointments")));

            double revenue = ((java.math.BigDecimal) stats.get("totalRevenue")).doubleValue();
            totalRevenueLabel.setText(String.format("$%.2f", revenue));

        } catch (Exception e) {
            e.printStackTrace();
            AlertUtils.showError("Error", "Failed to load dashboard statistics");
        }
    }

    private void setupRoleBasedAccess(com.example.hospital.enums.UserRole role) {
        // Show/hide buttons based on role
        switch (role) {
            case ADMIN:
                // Admin can access everything
                break;
            case DOCTOR:
                // Doctors can access appointments, lab, pharmacy (for prescriptions)
                patientButton.setVisible(true);
                appointmentButton.setVisible(true);
                labButton.setVisible(true);
                pharmacyButton.setVisible(true);
                billingButton.setVisible(false);
                reportButton.setVisible(false);
                doctorButton.setVisible(false);
                break;
            case RECEPTIONIST:
                // Receptionists can manage patients, appointments, billing
                patientButton.setVisible(true);
                appointmentButton.setVisible(true);
                billingButton.setVisible(true);
                doctorButton.setVisible(false);
                labButton.setVisible(false);
                pharmacyButton.setVisible(false);
                reportButton.setVisible(true);
                break;
            case PATIENT:
                // Patients can only view their own information
                // This would require a different interface
                patientButton.setVisible(false);
                appointmentButton.setVisible(true);
                doctorButton.setVisible(false);
                billingButton.setVisible(true);
                labButton.setVisible(true);
                pharmacyButton.setVisible(false);
                reportButton.setVisible(false);
                break;
        }
    }

    @FXML
    private void loadPatientManagement() {
        loadView("patient_management.fxml");
    }

    @FXML
    private void loadAppointmentManagement() {
        loadView("appointment_management.fxml");
    }

    @FXML
    private void loadDoctorManagement() {
        loadView("doctor_management.fxml");
    }

    @FXML
    private void loadBillingManagement() {
        loadView("billing_management.fxml");
    }

    @FXML
    private void loadLabManagement() {
        loadView("lab_management.fxml");
    }

    @FXML
    private void loadPharmacyManagement() {
        loadView("pharmacy_management.fxml");
    }

    @FXML
    private void loadReportManagement() {
        loadView("report_management.fxml");
    }

    private void loadView(String fxmlFile) {
        try {
            FXMLLoader loader = new FXMLLoader(Main.class.getResource("views/" + fxmlFile));
            Parent view = loader.load();
            mainPane.setCenter(view);
        } catch (IOException e) {
            e.printStackTrace();
            AlertUtils.showError("Navigation Error", "Failed to load " + fxmlFile);
        }
    }

    @FXML
    private void handleLogout() {
        if (AlertUtils.showConfirmation("Logout", "Are you sure you want to logout?")) {
            SessionManager.getInstance().logout();
            navigateToLogin();
        }
    }

    private void navigateToLogin() {
        try {
            FXMLLoader loader = new FXMLLoader(Main.class.getResource("views/login.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) mainPane.getScene().getWindow();
            Scene scene = new Scene(root, 800, 600);
            stage.setScene(scene);
            stage.setTitle("Hospital Management System - Login");
            stage.setMaximized(false);
            stage.centerOnScreen();
        } catch (IOException e) {
            e.printStackTrace();
            AlertUtils.showError("Navigation Error", "Failed to load login screen");
        }
    }

    @FXML
    private void refreshDashboard() {
        loadDashboardStats();
        AlertUtils.showInfo("Refresh", "Dashboard data refreshed successfully!");
    }
}