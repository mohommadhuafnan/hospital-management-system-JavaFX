package com.example.hospital.controllers;

import com.example.hospital.models.Patient;
import com.example.hospital.enums.Gender;
import com.example.hospital.services.PatientService;
import com.example.hospital.utils.AlertUtils;
import com.example.hospital.utils.ValidationUtils;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.time.LocalDate;
import java.time.Period;
import java.util.List;

public class PatientController {

    @FXML private TableView<Patient> patientsTable;
    @FXML private TableColumn<Patient, Integer> idColumn;
    @FXML private TableColumn<Patient, String> nameColumn;
    @FXML private TableColumn<Patient, String> genderColumn;
    @FXML private TableColumn<Patient, Integer> ageColumn;
    @FXML private TableColumn<Patient, String> phoneColumn;
    @FXML private TableColumn<Patient, String> bloodGroupColumn;

    @FXML private TextField searchField;
    @FXML private Button searchButton;
    @FXML private Button clearButton;

    @FXML private TextField firstNameField;
    @FXML private TextField lastNameField;
    @FXML private ComboBox<Gender> genderCombo;
    @FXML private DatePicker dobPicker;
    @FXML private TextField bloodGroupField;
    @FXML private TextField phoneField;
    @FXML private TextField emailField;
    @FXML private TextArea addressArea;
    @FXML private TextField emergencyContactField;
    @FXML private TextArea medicalHistoryArea;
    @FXML private TextArea allergiesArea;

    @FXML private Button addButton;
    @FXML private Button updateButton;
    @FXML private Button deleteButton;
    @FXML private Button clearFormButton;

    private final PatientService patientService = new PatientService();
    private final ObservableList<Patient> patientsList = FXCollections.observableArrayList();
    private Patient selectedPatient = null;

    @FXML
    private void initialize() {
        setupTable();
        setupForm();
        loadPatients();

        // Set up table selection listener
        patientsTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSelection, newSelection) -> {
                    if (newSelection != null) {
                        selectedPatient = newSelection;
                        loadPatientToForm(newSelection);
                    }
                }
        );
    }

    private void setupTable() {
        // ID Column
        idColumn.setCellValueFactory(new PropertyValueFactory<>("patientId"));

        // Name Column
        nameColumn.setCellValueFactory(cellData -> {
            String fullName = cellData.getValue().getFirstName() + " " + cellData.getValue().getLastName();
            return new javafx.beans.property.SimpleStringProperty(fullName);
        });

        // Gender Column
        genderColumn.setCellValueFactory(cellData -> {
            Gender gender = cellData.getValue().getGender();
            String genderText = gender != null ? gender.toString() : "";
            return new javafx.beans.property.SimpleStringProperty(genderText);
        });

        // Age Column
        ageColumn.setCellValueFactory(cellData -> {
            Integer age = calculateAge(cellData.getValue().getDateOfBirth());
            return new javafx.beans.property.SimpleIntegerProperty(age).asObject();
        });

        // Phone Column
        phoneColumn.setCellValueFactory(cellData -> {
            String phone = cellData.getValue().getPhone();
            return new javafx.beans.property.SimpleStringProperty(phone != null ? phone : "");
        });

        // Blood Group Column
        bloodGroupColumn.setCellValueFactory(cellData -> {
            String bloodGroup = cellData.getValue().getBloodGroup();
            return new javafx.beans.property.SimpleStringProperty(bloodGroup != null ? bloodGroup : "");
        });

        // Set table items
        patientsTable.setItems(patientsList);

        // Debug: Print column binding info
        System.out.println("Table columns setup:");
        System.out.println("- ID column bound to: patientId");
        System.out.println("- Name column bound to: firstName + lastName");
        System.out.println("- Gender column bound to: gender");
        System.out.println("- Age column bound to: calculated age");
        System.out.println("- Phone column bound to: phone");
        System.out.println("- Blood Group column bound to: bloodGroup");
    }

    private void setupForm() {
        genderCombo.setItems(FXCollections.observableArrayList(Gender.values()));
        genderCombo.getSelectionModel().selectFirst();

        dobPicker.setValue(LocalDate.now().minusYears(30));

        // Disable update and delete buttons initially
        updateButton.setDisable(true);
        deleteButton.setDisable(true);

        // Add form validation listeners
        addFormValidationListeners();
    }

    private void addFormValidationListeners() {
        // Real-time phone validation
        phoneField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue.isEmpty() && !ValidationUtils.isValidPhone(newValue)) {
                phoneField.setStyle("-fx-border-color: red;");
            } else {
                phoneField.setStyle("-fx-border-color: grey;");
            }
        });

        // Real-time email validation
        emailField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue.isEmpty() && !ValidationUtils.isValidEmail(newValue)) {
                emailField.setStyle("-fx-border-color: red;");
            } else {
                emailField.setStyle("-fx-border-color: grey;");
            }
        });
    }

    private void loadPatients() {
        patientsList.clear();
        List<Patient> patients = patientService.getAllPatients();
        patientsList.addAll(patients);

        // Refresh table to ensure all data is displayed
        patientsTable.refresh();

        // Debug output
        System.out.println("\n=== Loaded " + patients.size() + " patients ===");
        for (Patient patient : patients) {
            System.out.println("ID: " + patient.getPatientId() +
                    " | Name: " + patient.getFirstName() + " " + patient.getLastName() +
                    " | Gender: " + patient.getGender() +
                    " | Age: " + calculateAge(patient.getDateOfBirth()) +
                    " | Phone: " + patient.getPhone() +
                    " | Blood Group: " + patient.getBloodGroup());
        }
    }

    private void loadPatientToForm(Patient patient) {
        firstNameField.setText(patient.getFirstName());
        lastNameField.setText(patient.getLastName());
        genderCombo.setValue(patient.getGender());
        dobPicker.setValue(patient.getDateOfBirth());
        bloodGroupField.setText(patient.getBloodGroup());
        phoneField.setText(patient.getPhone());
        emailField.setText(patient.getEmail());
        addressArea.setText(patient.getAddress());
        emergencyContactField.setText(patient.getEmergencyContact());
        medicalHistoryArea.setText(patient.getMedicalHistory());
        allergiesArea.setText(patient.getAllergies());

        // Enable update and delete buttons
        updateButton.setDisable(false);
        deleteButton.setDisable(false);
        addButton.setDisable(true);
    }

    @FXML
    private void handleSearch() {
        String searchTerm = searchField.getText().trim();

        if (searchTerm.isEmpty()) {
            loadPatients();
            return;
        }

        patientsList.clear();
        List<Patient> patients = patientService.searchPatients(searchTerm);
        patientsList.addAll(patients);

        // Refresh table
        patientsTable.refresh();

        if (patients.isEmpty()) {
            AlertUtils.showInfo("Search Result", "No patients found matching: " + searchTerm);
        } else {
            System.out.println("Found " + patients.size() + " patients for search: " + searchTerm);
        }
    }

    @FXML
    private void handleClearSearch() {
        searchField.clear();
        loadPatients();
    }

    @FXML
    private void handleAddPatient() {
        if (!validateForm()) {
            return;
        }

        Patient patient = createPatientFromForm();

        if (patientService.addPatient(patient)) {
            loadPatients();
            clearForm();
            patientsTable.getSelectionModel().clearSelection();
        }
    }

    @FXML
    private void handleUpdatePatient() {
        if (selectedPatient == null) {
            AlertUtils.showError("Selection Error", "Please select a patient to update");
            return;
        }

        if (!validateForm()) {
            return;
        }

        Patient patient = createPatientFromForm();
        patient.setPatientId(selectedPatient.getPatientId());

        if (patientService.updatePatient(patient)) {
            loadPatients();
            clearForm();
            selectedPatient = null;
            updateButton.setDisable(true);
            deleteButton.setDisable(true);
            addButton.setDisable(false);
        }
    }

    @FXML
    private void handleDeletePatient() {
        if (selectedPatient == null) {
            AlertUtils.showError("Selection Error", "Please select a patient to delete");
            return;
        }

        if (AlertUtils.showConfirmation("Delete Patient",
                "Are you sure you want to delete patient: " +
                        selectedPatient.getFirstName() + " " + selectedPatient.getLastName() + "?")) {

            if (patientService.deletePatient(selectedPatient.getPatientId())) {
                loadPatients();
                clearForm();
                selectedPatient = null;
                updateButton.setDisable(true);
                deleteButton.setDisable(true);
                addButton.setDisable(false);
            }
        }
    }

    @FXML
    private void handleClearForm() {
        clearForm();
        patientsTable.getSelectionModel().clearSelection();
        selectedPatient = null;
        updateButton.setDisable(true);
        deleteButton.setDisable(true);
        addButton.setDisable(false);
    }

    private Patient createPatientFromForm() {
        Patient patient = new Patient();
        patient.setFirstName(firstNameField.getText().trim());
        patient.setLastName(lastNameField.getText().trim());
        patient.setGender(genderCombo.getValue());
        patient.setDateOfBirth(dobPicker.getValue());
        patient.setBloodGroup(bloodGroupField.getText().trim().toUpperCase());
        patient.setPhone(phoneField.getText().trim());
        patient.setEmail(emailField.getText().trim());
        patient.setAddress(addressArea.getText().trim());
        patient.setEmergencyContact(emergencyContactField.getText().trim());
        patient.setMedicalHistory(medicalHistoryArea.getText().trim());
        patient.setAllergies(allergiesArea.getText().trim());

        return patient;
    }

    private boolean validateForm() {
        // Reset all field styles
        resetFieldStyles();

        // Validate required fields
        if (firstNameField.getText().trim().isEmpty()) {
            AlertUtils.showError("Validation Error", "First name is required");
            firstNameField.setStyle("-fx-border-color: red;");
            firstNameField.requestFocus();
            return false;
        }

        if (lastNameField.getText().trim().isEmpty()) {
            AlertUtils.showError("Validation Error", "Last name is required");
            lastNameField.setStyle("-fx-border-color: red;");
            lastNameField.requestFocus();
            return false;
        }

        if (dobPicker.getValue() == null) {
            AlertUtils.showError("Validation Error", "Date of birth is required");
            dobPicker.setStyle("-fx-border-color: red;");
            return false;
        }

        if (phoneField.getText().trim().isEmpty()) {
            AlertUtils.showError("Validation Error", "Phone number is required");
            phoneField.setStyle("-fx-border-color: red;");
            phoneField.requestFocus();
            return false;
        }

        // Validate email format if provided
        String email = emailField.getText().trim();
        if (!email.isEmpty() && !ValidationUtils.isValidEmail(email)) {
            AlertUtils.showError("Validation Error", "Invalid email format");
            emailField.setStyle("-fx-border-color: red;");
            emailField.requestFocus();
            return false;
        }

        // Validate phone format
        String phone = phoneField.getText().trim();
        if (!ValidationUtils.isValidPhone(phone)) {
            AlertUtils.showError("Validation Error", "Phone number should be 10-15 digits");
            phoneField.setStyle("-fx-border-color: red;");
            phoneField.requestFocus();
            return false;
        }

        // Validate blood group format if provided
        String bloodGroup = bloodGroupField.getText().trim().toUpperCase();
        if (!bloodGroup.isEmpty() && !bloodGroup.matches("^(A|B|AB|O)[+-]$")) {
            AlertUtils.showError("Validation Error", "Blood group should be in format: A+, B-, AB+, O-, etc.");
            bloodGroupField.setStyle("-fx-border-color: red;");
            bloodGroupField.requestFocus();
            return false;
        }

        return true;
    }

    private void resetFieldStyles() {
        firstNameField.setStyle("");
        lastNameField.setStyle("");
        dobPicker.setStyle("");
        phoneField.setStyle("");
        emailField.setStyle("");
        bloodGroupField.setStyle("");
    }

    private void clearForm() {
        firstNameField.clear();
        lastNameField.clear();
        genderCombo.getSelectionModel().selectFirst();
        dobPicker.setValue(LocalDate.now().minusYears(30));
        bloodGroupField.clear();
        phoneField.clear();
        emailField.clear();
        addressArea.clear();
        emergencyContactField.clear();
        medicalHistoryArea.clear();
        allergiesArea.clear();

        resetFieldStyles();
    }

    // Helper method to calculate age accurately
    private int calculateAge(LocalDate dateOfBirth) {
        if (dateOfBirth == null) return 0;

        LocalDate currentDate = LocalDate.now();
        return Period.between(dateOfBirth, currentDate).getYears();
    }

    @FXML
    private void exportToCSV() {
        AlertUtils.showInfo("Export", "CSV export feature coming soon!");
    }

    @FXML
    private void printReport() {
        AlertUtils.showInfo("Print", "Print feature coming soon!");
    }
}