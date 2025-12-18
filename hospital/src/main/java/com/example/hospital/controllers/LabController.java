package com.example.hospital.controllers;

import com.example.hospital.models.LabTest;
import com.example.hospital.models.Patient;
import com.example.hospital.models.Doctor;
import com.example.hospital.services.LabService;
import com.example.hospital.services.PatientService;
import com.example.hospital.services.DoctorService;
import com.example.hospital.utils.AlertUtils;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.util.StringConverter;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class LabController {

    @FXML private TableView<LabTest> labTestsTable;
    @FXML private TableColumn<LabTest, Integer> idColumn;
    @FXML private TableColumn<LabTest, String> patientColumn;
    @FXML private TableColumn<LabTest, String> testNameColumn;
    @FXML private TableColumn<LabTest, String> testTypeColumn;
    @FXML private TableColumn<LabTest, String> testDateColumn;
    @FXML private TableColumn<LabTest, String> statusColumn;

    @FXML private ComboBox<String> statusFilterCombo;
    @FXML private DatePicker fromDatePicker;
    @FXML private DatePicker toDatePicker;
    @FXML private Button filterButton;
    @FXML private Button clearFilterButton;

    @FXML private ComboBox<Patient> patientCombo;
    @FXML private ComboBox<Doctor> doctorCombo;
    @FXML private TextField testNameField;
    @FXML private TextField testTypeField;
    @FXML private DatePicker testDatePicker;
    @FXML private TextArea resultArea;
    @FXML private DatePicker resultDatePicker;
    @FXML private ComboBox<String> statusCombo;

    @FXML private Button orderButton;
    @FXML private Button updateResultButton;
    @FXML private Button deleteButton;
    @FXML private Button clearFormButton;
    @FXML private Button viewResultButton;

    private final LabService labService = new LabService();
    private final PatientService patientService = new PatientService();
    private final DoctorService doctorService = new DoctorService();

    private final ObservableList<LabTest> labTestsList = FXCollections.observableArrayList();
    private LabTest selectedTest = null;
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    @FXML
    private void initialize() {
        try {
            setupTable();
            setupForm();
            loadLabTests();
            loadFilters();

            System.out.println("LabController initialized.");

            // Set up table selection listener
            labTestsTable.getSelectionModel().selectedItemProperty().addListener(
                    (obs, oldSelection, newSelection) -> {
                        if (newSelection != null) {
                            selectedTest = newSelection;
                            loadTestToForm(newSelection);
                        }
                    }
            );
        } catch (Exception e) {
            e.printStackTrace();
            AlertUtils.showError("Initialization Error", "Failed to initialize Lab Controller: " + e.getMessage());
        }
    }

    private void setupTable() {
        try {
            // Set cell value factories - Fixed: using lambda for proper binding
            idColumn.setCellValueFactory(cellData ->
                    cellData.getValue().testIdProperty().asObject());

            patientColumn.setCellValueFactory(cellData ->
                    cellData.getValue().patientNameProperty());

            testNameColumn.setCellValueFactory(cellData ->
                    cellData.getValue().testNameProperty());

            testTypeColumn.setCellValueFactory(cellData ->
                    cellData.getValue().testTypeProperty());

            testDateColumn.setCellValueFactory(cellData -> {
                LocalDate date = cellData.getValue().getTestDate();
                return new javafx.beans.property.SimpleStringProperty(
                        date != null ? date.format(dateFormatter) : ""
                );
            });

            statusColumn.setCellValueFactory(cellData ->
                    cellData.getValue().statusProperty());

            labTestsTable.setItems(labTestsList);
            System.out.println("Table setup completed");
        } catch (Exception e) {
            e.printStackTrace();
            AlertUtils.showError("Table Setup Error", "Failed to setup table: " + e.getMessage());
        }
    }

    private void setupForm() {
        try {
            // Load patients and doctors
            loadPatients();
            loadDoctors();

            // Setup patient combo to show only name
            patientCombo.setConverter(new StringConverter<Patient>() {
                @Override
                public String toString(Patient patient) {
                    if (patient == null) {
                        return "";
                    }
                    return patient.getFirstName() + " " + patient.getLastName() + " (ID: " + patient.getPatientId() + ")";
                }

                @Override
                public Patient fromString(String string) {
                    return null;
                }
            });

            // Setup doctor combo to show only name
            doctorCombo.setConverter(new StringConverter<Doctor>() {
                @Override
                public String toString(Doctor doctor) {
                    if (doctor == null) {
                        return "";
                    }
                    return "Dr. " + doctor.getFirstName() + " " + doctor.getLastName();
                }

                @Override
                public Doctor fromString(String string) {
                    return null;
                }
            });

            // Setup status combo
            ObservableList<String> statusOptions = FXCollections.observableArrayList(
                    "PENDING", "IN_PROGRESS", "COMPLETED", "CANCELLED"
            );
            statusCombo.setItems(statusOptions);
            statusCombo.getSelectionModel().select(0);

            // Set default date to today
            testDatePicker.setValue(LocalDate.now());
            resultDatePicker.setValue(LocalDate.now());

            // Disable buttons initially
            updateResultButton.setDisable(true);
            deleteButton.setDisable(true);
            viewResultButton.setDisable(true);

            System.out.println("Form setup completed");
        } catch (Exception e) {
            e.printStackTrace();
            AlertUtils.showError("Form Setup Error", "Failed to setup form: " + e.getMessage());
        }
    }

    private void loadFilters() {
        try {
            ObservableList<String> filterOptions = FXCollections.observableArrayList(
                    "ALL", "PENDING", "IN_PROGRESS", "COMPLETED", "CANCELLED"
            );
            statusFilterCombo.setItems(filterOptions);
            statusFilterCombo.getSelectionModel().select(0);

            fromDatePicker.setValue(LocalDate.now().minusMonths(1));
            toDatePicker.setValue(LocalDate.now());
            System.out.println("Filters loaded");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadLabTests() {
        try {
            labTestsList.clear();
            List<LabTest> tests = labService.getAllLabTests();
            if (tests != null && !tests.isEmpty()) {
                labTestsList.addAll(tests);
                System.out.println("Loaded " + tests.size() + " lab tests");

                // Debug: Print first test if available
                if (!tests.isEmpty()) {
                    LabTest firstTest = tests.get(0);
                    System.out.println("DEBUG - First test details:");
                    System.out.println("  ID: " + firstTest.getTestId());
                    System.out.println("  Patient Name: " + firstTest.getPatientName());
                    System.out.println("  Test Name: " + firstTest.getTestName());
                    System.out.println("  Test Type: " + firstTest.getTestType());
                    System.out.println("  Test Date: " + firstTest.getTestDate());
                    System.out.println("  Status: " + firstTest.getStatus());
                }
            } else {
                System.out.println("No lab tests found in database");
                AlertUtils.showInfo("Information", "No lab tests found in the database.");
            }

            // Refresh table
            labTestsTable.refresh();
        } catch (Exception e) {
            e.printStackTrace();
            AlertUtils.showError("Load Error", "Failed to load lab tests: " + e.getMessage());
        }
    }

    private void loadPatients() {
        try {
            List<Patient> patients = patientService.getAllPatients();
            if (patients != null && !patients.isEmpty()) {
                ObservableList<Patient> patientList = FXCollections.observableArrayList(patients);
                patientCombo.setItems(patientList);
                System.out.println("Loaded " + patients.size() + " patients");
            } else {
                System.out.println("No patients found in database");
                patientCombo.setItems(FXCollections.observableArrayList());
                AlertUtils.showWarning("Warning", "No patients found. Please add patients first.");
            }
        } catch (Exception e) {
            e.printStackTrace();
            patientCombo.setItems(FXCollections.observableArrayList());
        }
    }

    private void loadDoctors() {
        try {
            List<Doctor> doctors = doctorService.getAllDoctors();
            if (doctors != null && !doctors.isEmpty()) {
                ObservableList<Doctor> doctorList = FXCollections.observableArrayList(doctors);
                doctorCombo.setItems(doctorList);
                System.out.println("Loaded " + doctors.size() + " doctors");
            } else {
                System.out.println("No doctors found in database");
                doctorCombo.setItems(FXCollections.observableArrayList());
            }
        } catch (Exception e) {
            e.printStackTrace();
            doctorCombo.setItems(FXCollections.observableArrayList());
        }
    }

    private void loadTestToForm(LabTest test) {
        try {
            if (test == null) return;

            // Find and select the patient
            if (test.getPatientId() > 0) {
                for (Patient patient : patientCombo.getItems()) {
                    if (patient.getPatientId() == test.getPatientId()) {
                        patientCombo.getSelectionModel().select(patient);
                        break;
                    }
                }
            }

            // Find and select the doctor if available
            if (test.getDoctorId() != null && test.getDoctorId() > 0) {
                for (Doctor doctor : doctorCombo.getItems()) {
                    if (doctor.getDoctorId() == test.getDoctorId()) {
                        doctorCombo.getSelectionModel().select(doctor);
                        break;
                    }
                }
            }

            testNameField.setText(test.getTestName() != null ? test.getTestName() : "");
            testTypeField.setText(test.getTestType() != null ? test.getTestType() : "");
            testDatePicker.setValue(test.getTestDate() != null ? test.getTestDate() : LocalDate.now());
            resultArea.setText(test.getResult() != null ? test.getResult() : "");

            if (test.getResultDate() != null) {
                resultDatePicker.setValue(test.getResultDate());
            } else {
                resultDatePicker.setValue(LocalDate.now());
            }

            statusCombo.setValue(test.getStatus() != null ? test.getStatus() : "PENDING");

            // Enable appropriate buttons
            updateResultButton.setDisable(false);
            deleteButton.setDisable(false);
            viewResultButton.setDisable(false);
            orderButton.setDisable(true);

            System.out.println("Loaded test ID: " + test.getTestId() + " to form");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleFilter() {
        try {
            LocalDate fromDate = fromDatePicker.getValue();
            LocalDate toDate = toDatePicker.getValue();
            String status = statusFilterCombo.getValue();

            if (fromDate == null || toDate == null) {
                AlertUtils.showError("Filter Error", "Please select both from and to dates");
                return;
            }

            labTestsList.clear();

            if ("ALL".equals(status)) {
                List<LabTest> tests = labService.getAllLabTests();
                if (tests != null) {
                    tests.stream()
                            .filter(test -> test != null && test.getTestDate() != null)
                            .filter(test -> !test.getTestDate().isBefore(fromDate) &&
                                    !test.getTestDate().isAfter(toDate))
                            .forEach(labTestsList::add);
                }
            } else {
                List<LabTest> tests = labService.getLabTestsByStatus(status);
                if (tests != null) {
                    tests.stream()
                            .filter(test -> test != null && test.getTestDate() != null)
                            .filter(test -> !test.getTestDate().isBefore(fromDate) &&
                                    !test.getTestDate().isAfter(toDate))
                            .forEach(labTestsList::add);
                }
            }

            System.out.println("Filter applied. Showing " + labTestsList.size() + " tests");
        } catch (Exception e) {
            e.printStackTrace();
            AlertUtils.showError("Filter Error", "Failed to apply filter: " + e.getMessage());
        }
    }

    @FXML
    private void handleClearFilter() {
        fromDatePicker.setValue(LocalDate.now().minusMonths(1));
        toDatePicker.setValue(LocalDate.now());
        statusFilterCombo.getSelectionModel().select(0);
        loadLabTests();
    }

    @FXML
    private void handleOrderTest() {
        if (!validateForm()) {
            return;
        }

        LabTest labTest = createTestFromForm();

        if (labService.orderLabTest(labTest)) {
            loadLabTests();
            clearForm();
            labTestsTable.getSelectionModel().clearSelection();
        }
    }

    @FXML
    private void handleUpdateResult() {
        if (selectedTest == null) {
            AlertUtils.showError("Selection Error", "Please select a test to update result");
            return;
        }

        if (resultArea.getText().trim().isEmpty()) {
            AlertUtils.showError("Validation Error", "Please enter test result");
            resultArea.requestFocus();
            return;
        }

        if (labService.updateLabResult(selectedTest.getTestId(),
                resultArea.getText().trim(),
                resultDatePicker.getValue())) {
            loadLabTests();
            clearForm();
            selectedTest = null;
            updateResultButton.setDisable(true);
            deleteButton.setDisable(true);
            viewResultButton.setDisable(true);
            orderButton.setDisable(false);
        }
    }

    @FXML
    private void handleDeleteTest() {
        if (selectedTest == null) {
            AlertUtils.showError("Selection Error", "Please select a test to delete");
            return;
        }

        if (AlertUtils.showConfirmation("Delete Test",
                "Are you sure you want to delete this test?")) {

            if (labService.deleteLabTest(selectedTest.getTestId())) {
                loadLabTests();
                clearForm();
                selectedTest = null;
                updateResultButton.setDisable(true);
                deleteButton.setDisable(true);
                viewResultButton.setDisable(true);
                orderButton.setDisable(false);
            }
        }
    }

    @FXML
    private void handleClearForm() {
        clearForm();
        labTestsTable.getSelectionModel().clearSelection();
        selectedTest = null;
        updateResultButton.setDisable(true);
        deleteButton.setDisable(true);
        viewResultButton.setDisable(true);
        orderButton.setDisable(false);
    }

    @FXML
    private void handleViewResult() {
        if (selectedTest != null && selectedTest.getResult() != null && !selectedTest.getResult().isEmpty()) {
            AlertUtils.showInfo("Test Result",
                    "Test: " + selectedTest.getTestName() + "\n" +
                            "Type: " + selectedTest.getTestType() + "\n" +
                            "Date: " + selectedTest.getTestDate() + "\n" +
                            "Result Date: " + selectedTest.getResultDate() + "\n" +
                            "Status: " + selectedTest.getStatus() + "\n\n" +
                            "Result:\n" + selectedTest.getResult());
        } else {
            AlertUtils.showError("View Error", "No result available for this test");
        }
    }

    private LabTest createTestFromForm() {
        LabTest labTest = new LabTest();

        Patient selectedPatient = patientCombo.getSelectionModel().getSelectedItem();
        if (selectedPatient != null) {
            labTest.setPatientId(selectedPatient.getPatientId());
        }

        Doctor selectedDoctor = doctorCombo.getSelectionModel().getSelectedItem();
        if (selectedDoctor != null) {
            labTest.setDoctorId(selectedDoctor.getDoctorId());
        }

        labTest.setTestName(testNameField.getText().trim());
        labTest.setTestType(testTypeField.getText().trim());
        labTest.setTestDate(testDatePicker.getValue());
        labTest.setStatus(statusCombo.getValue());

        return labTest;
    }

    private boolean validateForm() {
        if (patientCombo.getSelectionModel().isEmpty()) {
            AlertUtils.showError("Validation Error", "Please select a patient");
            patientCombo.requestFocus();
            return false;
        }

        if (testNameField.getText().trim().isEmpty()) {
            AlertUtils.showError("Validation Error", "Test name is required");
            testNameField.requestFocus();
            return false;
        }

        if (testDatePicker.getValue() == null) {
            AlertUtils.showError("Validation Error", "Test date is required");
            testDatePicker.requestFocus();
            return false;
        }

        return true;
    }

    private void clearForm() {
        patientCombo.getSelectionModel().clearSelection();
        doctorCombo.getSelectionModel().clearSelection();
        testNameField.clear();
        testTypeField.clear();
        testDatePicker.setValue(LocalDate.now());
        resultArea.clear();
        resultDatePicker.setValue(LocalDate.now());
        statusCombo.getSelectionModel().select(0);
    }

    @FXML
    private void markAsCompleted() {
        if (selectedTest != null) {
            statusCombo.setValue("COMPLETED");
            resultDatePicker.setValue(LocalDate.now());
        }
    }

    @FXML
    private void refreshData() {
        loadLabTests();
        loadPatients();
        loadDoctors();
        AlertUtils.showInfo("Refresh", "Lab data refreshed successfully!");
    }
}