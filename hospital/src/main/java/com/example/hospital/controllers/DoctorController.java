package com.example.hospital.controllers;

import com.example.hospital.models.Doctor;
import com.example.hospital.services.DoctorService;
import com.example.hospital.utils.AlertUtils;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.math.BigDecimal;
import java.util.List;

public class DoctorController {

    @FXML private TableView<Doctor> doctorsTable;
    @FXML private TableColumn<Doctor, Integer> idColumn;
    @FXML private TableColumn<Doctor, String> nameColumn;
    @FXML private TableColumn<Doctor, String> specializationColumn;
    @FXML private TableColumn<Doctor, String> qualificationColumn;
    @FXML private TableColumn<Doctor, String> departmentColumn;
    @FXML private TableColumn<Doctor, BigDecimal> feeColumn;

    @FXML private TextField searchField;
    @FXML private Button searchButton;
    @FXML private Button clearButton;

    @FXML private TextField firstNameField;
    @FXML private TextField lastNameField;
    @FXML private TextField specializationField;
    @FXML private TextField qualificationField;
    @FXML private TextField licenseField;
    @FXML private TextField phoneField;
    @FXML private TextField emailField;
    @FXML private TextField departmentField;
    @FXML private TextField feeField;
    @FXML private TextField availableDaysField;
    @FXML private TextField availableTimeField;

    @FXML private Button addButton;
    @FXML private Button updateButton;
    @FXML private Button deleteButton;
    @FXML private Button clearFormButton;

    private final DoctorService doctorService = new DoctorService();
    private final ObservableList<Doctor> doctorsList = FXCollections.observableArrayList();
    private Doctor selectedDoctor = null;

    @FXML
    private void initialize() {
        setupTable();
        setupForm();
        loadDoctors();

        // Set up table selection listener
        doctorsTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSelection, newSelection) -> {
                    if (newSelection != null) {
                        selectedDoctor = newSelection;
                        loadDoctorToForm(newSelection);
                    }
                }
        );
    }

    private void setupTable() {
        // Set up ID column
        idColumn.setCellValueFactory(cellData ->
                new SimpleObjectProperty<>(cellData.getValue().getDoctorId())
        );

        // Set up Name column - Fixed with proper concatenation
        nameColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(
                        "Dr. " + cellData.getValue().getFirstName() + " " + cellData.getValue().getLastName()
                )
        );

        // Set up Specialization column
        specializationColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getSpecialization())
        );

        // Set up Qualification column
        qualificationColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getQualification())
        );

        // Set up Department column
        departmentColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getDepartment())
        );

        // Set up Fee column with proper formatting
        feeColumn.setCellValueFactory(cellData ->
                new SimpleObjectProperty<>(cellData.getValue().getConsultationFee())
        );

        // Format the fee column to show currency
        feeColumn.setCellFactory(column -> new TableCell<Doctor, BigDecimal>() {
            @Override
            protected void updateItem(BigDecimal fee, boolean empty) {
                super.updateItem(fee, empty);
                if (empty || fee == null) {
                    setText(null);
                } else {
                    setText(String.format("LKR %.2f", fee));
                }
            }
        });

        doctorsTable.setItems(doctorsList);
    }

    private void setupForm() {
        // Load specializations and departments for auto-complete
        loadSpecializations();
        loadDepartments();

        // Set default values
        availableDaysField.setText("Monday-Friday");
        availableTimeField.setText("9:00 AM - 5:00 PM");
        feeField.setText("500.00");

        // Disable update and delete buttons initially
        updateButton.setDisable(true);
        deleteButton.setDisable(true);
    }

    private void loadDoctors() {
        doctorsList.clear();
        List<Doctor> doctors = doctorService.getAllDoctors();
        if (doctors != null && !doctors.isEmpty()) {
            doctorsList.addAll(doctors);
            System.out.println("Loaded " + doctors.size() + " doctors");

            // Debug: Print loaded doctors
            for (Doctor d : doctors) {
                System.out.println("Doctor: " + d.getFullName() +
                        ", Specialization: " + d.getSpecialization() +
                        ", Department: " + d.getDepartment() +
                        ", Fee: " + d.getConsultationFee());
            }
        } else {
            System.out.println("No doctors found in database");
            AlertUtils.showInfo("Info", "No doctors found in database. Please add doctors first.");
        }
    }

    private void loadSpecializations() {
        // This could be enhanced with ComboBox for auto-complete
        // For now, we'll use a TextField
    }

    private void loadDepartments() {
        // This could be enhanced with ComboBox for auto-complete
        // For now, we'll use a TextField
    }

    private void loadDoctorToForm(Doctor doctor) {
        if (doctor == null) return;

        firstNameField.setText(doctor.getFirstName());
        lastNameField.setText(doctor.getLastName());
        specializationField.setText(doctor.getSpecialization());
        qualificationField.setText(doctor.getQualification());
        licenseField.setText(doctor.getLicenseNumber());
        phoneField.setText(doctor.getPhone());
        emailField.setText(doctor.getEmail());
        departmentField.setText(doctor.getDepartment());
        feeField.setText(doctor.getConsultationFee() != null ?
                doctor.getConsultationFee().toString() : "0.00");
        availableDaysField.setText(doctor.getAvailableDays());
        availableTimeField.setText(doctor.getAvailableTime());

        // Enable update and delete buttons
        updateButton.setDisable(false);
        deleteButton.setDisable(false);
        addButton.setDisable(true);
    }

    @FXML
    private void handleSearch() {
        String searchTerm = searchField.getText().trim();

        if (searchTerm.isEmpty()) {
            loadDoctors();
            return;
        }

        doctorsList.clear();
        List<Doctor> doctors = doctorService.searchDoctors(searchTerm);
        if (doctors != null && !doctors.isEmpty()) {
            doctorsList.addAll(doctors);
        } else {
            AlertUtils.showInfo("Search Result", "No doctors found matching: " + searchTerm);
        }
    }

    @FXML
    private void handleClearSearch() {
        searchField.clear();
        loadDoctors();
    }

    @FXML
    private void handleAddDoctor() {
        if (!validateForm()) {
            return;
        }

        Doctor doctor = createDoctorFromForm();

        if (doctorService.addDoctor(doctor)) {
            loadDoctors();
            clearForm();
            doctorsTable.getSelectionModel().clearSelection();
        }
    }

    @FXML
    private void handleUpdateDoctor() {
        if (selectedDoctor == null) {
            AlertUtils.showError("Selection Error", "Please select a doctor to update");
            return;
        }

        if (!validateForm()) {
            return;
        }

        Doctor doctor = createDoctorFromForm();
        doctor.setDoctorId(selectedDoctor.getDoctorId());

        if (doctorService.updateDoctor(doctor)) {
            loadDoctors();
            clearForm();
            selectedDoctor = null;
            updateButton.setDisable(true);
            deleteButton.setDisable(true);
            addButton.setDisable(false);
        }
    }

    @FXML
    private void handleDeleteDoctor() {
        if (selectedDoctor == null) {
            AlertUtils.showError("Selection Error", "Please select a doctor to delete");
            return;
        }

        if (AlertUtils.showConfirmation("Delete Doctor",
                "Are you sure you want to delete doctor: " +
                        selectedDoctor.getFullName() + "?")) {

            if (doctorService.deleteDoctor(selectedDoctor.getDoctorId())) {
                loadDoctors();
                clearForm();
                selectedDoctor = null;
                updateButton.setDisable(true);
                deleteButton.setDisable(true);
                addButton.setDisable(false);
            }
        }
    }

    @FXML
    private void handleClearForm() {
        clearForm();
        doctorsTable.getSelectionModel().clearSelection();
        selectedDoctor = null;
        updateButton.setDisable(true);
        deleteButton.setDisable(true);
        addButton.setDisable(false);
    }

    private Doctor createDoctorFromForm() {
        Doctor doctor = new Doctor();
        doctor.setFirstName(firstNameField.getText().trim());
        doctor.setLastName(lastNameField.getText().trim());
        doctor.setSpecialization(specializationField.getText().trim());
        doctor.setQualification(qualificationField.getText().trim());
        doctor.setLicenseNumber(licenseField.getText().trim());
        doctor.setPhone(phoneField.getText().trim());
        doctor.setEmail(emailField.getText().trim());
        doctor.setDepartment(departmentField.getText().trim());

        try {
            doctor.setConsultationFee(new BigDecimal(feeField.getText().trim()));
        } catch (NumberFormatException e) {
            doctor.setConsultationFee(new BigDecimal("0.00"));
        }

        doctor.setAvailableDays(availableDaysField.getText().trim());
        doctor.setAvailableTime(availableTimeField.getText().trim());

        return doctor;
    }

    private boolean validateForm() {
        // Validate required fields
        if (firstNameField.getText().trim().isEmpty()) {
            AlertUtils.showError("Validation Error", "First name is required");
            firstNameField.requestFocus();
            return false;
        }

        if (lastNameField.getText().trim().isEmpty()) {
            AlertUtils.showError("Validation Error", "Last name is required");
            lastNameField.requestFocus();
            return false;
        }

        if (specializationField.getText().trim().isEmpty()) {
            AlertUtils.showError("Validation Error", "Specialization is required");
            specializationField.requestFocus();
            return false;
        }

        if (licenseField.getText().trim().isEmpty()) {
            AlertUtils.showError("Validation Error", "License number is required");
            licenseField.requestFocus();
            return false;
        }

        // Validate fee
        try {
            new BigDecimal(feeField.getText().trim());
        } catch (NumberFormatException e) {
            AlertUtils.showError("Validation Error", "Consultation fee must be a valid number");
            feeField.requestFocus();
            return false;
        }

        return true;
    }

    private void clearForm() {
        firstNameField.clear();
        lastNameField.clear();
        specializationField.clear();
        qualificationField.clear();
        licenseField.clear();
        phoneField.clear();
        emailField.clear();
        departmentField.clear();
        feeField.setText("500.00");
        availableDaysField.setText("Monday-Friday");
        availableTimeField.setText("9:00 AM - 5:00 PM");
    }

    @FXML
    private void viewSchedule() {
        if (selectedDoctor != null) {
            AlertUtils.showInfo("Schedule",
                    "Viewing schedule for Dr. " + selectedDoctor.getFirstName() + " " +
                            selectedDoctor.getLastName() + "\n" +
                            "Available Days: " + selectedDoctor.getAvailableDays() + "\n" +
                            "Available Time: " + selectedDoctor.getAvailableTime());
        } else {
            AlertUtils.showError("Selection Error", "Please select a doctor to view schedule");
        }
    }

    @FXML
    private void refreshData() {
        loadDoctors();
        AlertUtils.showInfo("Refresh", "Doctor data refreshed successfully!");
    }

    @FXML
    private void addSampleData() {
        if (AlertUtils.showConfirmation("Add Sample Data",
                "This will add 3 sample doctors to the database. Continue?")) {
            String[] sampleData = {
                    "INSERT INTO doctors (first_name, last_name, specialization, qualification, " +
                            "license_number, phone, email, department, consultation_fee, " +
                            "available_days, available_time) VALUES " +
                            "('Ayesha', 'Rahman', 'Cardiologist', 'MD Cardiology', " +
                            "'LIC001', '0112345678', 'ayesha@hospital.com', 'Cardiology', " +
                            "2500.00, 'Mon-Wed-Fri', '9:00 AM - 4:00 PM')",

                    "INSERT INTO doctors (first_name, last_name, specialization, qualification, " +
                            "license_number, phone, email, department, consultation_fee, " +
                            "available_days, available_time) VALUES " +
                            "('Nimal', 'Perera', 'Neurologist', 'MD Neurology', " +
                            "'LIC002', '0112345679', 'nimal@hospital.com', 'Neurology', " +
                            "3000.00, 'Tue-Thu-Sat', '10:00 AM - 5:00 PM')",

                    "INSERT INTO doctors (first_name, last_name, specialization, qualification, " +
                            "license_number, phone, email, department, consultation_fee, " +
                            "available_days, available_time) VALUES " +
                            "('Tharindu', 'Silva', 'Orthopedic Surgeon', 'MS Orthopedics', " +
                            "'LIC003', '0112345680', 'tharindu@hospital.com', 'Orthopedics', " +
                            "3500.00, 'Mon-Fri', '8:00 AM - 6:00 PM')"
            };

        }
    }
}