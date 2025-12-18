package com.example.hospital.controllers;

import com.example.hospital.models.Appointment;
import com.example.hospital.models.Doctor;
import com.example.hospital.models.Patient;
import com.example.hospital.enums.AppointmentStatus;
import com.example.hospital.services.AppointmentService;
import com.example.hospital.services.DoctorService;
import com.example.hospital.services.PatientService;
import com.example.hospital.utils.AlertUtils;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.util.Callback;
import javafx.util.StringConverter;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class AppointmentController {

    @FXML private TableView<Appointment> appointmentsTable;
    @FXML private TableColumn<Appointment, Integer> idColumn;
    @FXML private TableColumn<Appointment, String> patientColumn;
    @FXML private TableColumn<Appointment, String> doctorColumn;
    @FXML private TableColumn<Appointment, String> dateColumn;
    @FXML private TableColumn<Appointment, String> timeColumn;
    @FXML private TableColumn<Appointment, String> statusColumn;

    @FXML private DatePicker filterDatePicker;
    @FXML private ComboBox<String> statusFilterCombo;
    @FXML private Button filterButton;
    @FXML private Button clearFilterButton;

    @FXML private ComboBox<Patient> patientCombo;
    @FXML private ComboBox<Doctor> doctorCombo;
    @FXML private DatePicker appointmentDatePicker;
    @FXML private ComboBox<String> timeCombo;
    @FXML private TextArea reasonArea;
    @FXML private ComboBox<AppointmentStatus> statusCombo;

    @FXML private Button scheduleButton;
    @FXML private Button updateButton;
    @FXML private Button cancelButton;
    @FXML private Button deleteButton;
    @FXML private Button clearFormButton;

    private final AppointmentService appointmentService = new AppointmentService();
    private final PatientService patientService = new PatientService();
    private final DoctorService doctorService = new DoctorService();

    private final ObservableList<Appointment> appointmentsList = FXCollections.observableArrayList();
    private Appointment selectedAppointment = null;

    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private final DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");

    @FXML
    public void initialize() {
        System.out.println("=== Appointment Controller Initializing ===");

        // First setup table, then load data
        setupTable();
        setupForm();
        loadFilters();
        loadAppointments(); // Load after table is setup

        // Set up table selection listener
        appointmentsTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSelection, newSelection) -> {
                    if (newSelection != null) {
                        selectedAppointment = newSelection;
                        loadAppointmentToForm(newSelection);
                        System.out.println("Selected appointment ID: " + newSelection.getAppointmentId());
                    }
                }
        );

        System.out.println("=== Controller Initialization Complete ===");
    }

    private void setupTable() {
        System.out.println("Setting up table columns...");

        // Clear any existing settings
        appointmentsTable.getColumns().clear();

        // Setup ID column
        idColumn.setCellValueFactory(new PropertyValueFactory<>("appointmentId"));
        idColumn.setCellFactory(tc -> new TableCell<Appointment, Integer>() {
            @Override
            protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.toString());
                    setStyle("-fx-alignment: CENTER;");
                }
            }
        });

        // Setup Patient column
        patientColumn.setCellValueFactory(cellData -> {
            String name = cellData.getValue().getPatientName();
            return new javafx.beans.property.SimpleStringProperty(name != null ? name : "Unknown");
        });
        patientColumn.setCellFactory(tc -> new TableCell<Appointment, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item);
                    setStyle("-fx-alignment: CENTER-LEFT;");
                }
            }
        });

        // Setup Doctor column
        doctorColumn.setCellValueFactory(cellData -> {
            String name = cellData.getValue().getDoctorName();
            return new javafx.beans.property.SimpleStringProperty(name != null ? name : "Unknown");
        });
        doctorColumn.setCellFactory(tc -> new TableCell<Appointment, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item);
                    setStyle("-fx-alignment: CENTER-LEFT;");
                }
            }
        });

        // Setup Date column
        dateColumn.setCellValueFactory(cellData -> {
            LocalDate date = cellData.getValue().getAppointmentDate();
            return new javafx.beans.property.SimpleStringProperty(
                    date != null ? date.format(dateFormatter) : "N/A"
            );
        });
        dateColumn.setCellFactory(tc -> new TableCell<Appointment, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item);
                    setStyle("-fx-alignment: CENTER;");
                }
            }
        });

        // Setup Time column
        timeColumn.setCellValueFactory(cellData -> {
            LocalTime time = cellData.getValue().getAppointmentTime();
            return new javafx.beans.property.SimpleStringProperty(
                    time != null ? time.format(timeFormatter) : "N/A"
            );
        });
        timeColumn.setCellFactory(tc -> new TableCell<Appointment, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item);
                    setStyle("-fx-alignment: CENTER;");
                }
            }
        });

        // Setup Status column
        statusColumn.setCellValueFactory(cellData -> {
            AppointmentStatus status = cellData.getValue().getStatus();
            return new javafx.beans.property.SimpleStringProperty(
                    status != null ? status.toString() : "N/A"
            );
        });
        statusColumn.setCellFactory(tc -> new TableCell<Appointment, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item);
                    setStyle("-fx-alignment: CENTER;");
                }
            }
        });

        // Set the table items
        appointmentsTable.setItems(appointmentsList);

        // Add columns back to table
        appointmentsTable.getColumns().addAll(idColumn, patientColumn, doctorColumn, dateColumn, timeColumn, statusColumn);

        System.out.println("Table setup complete. Columns: " + appointmentsTable.getColumns().size());
    }

    private void setupForm() {
        System.out.println("Setting up form...");

        // Load patients and doctors
        loadPatients();
        loadDoctors();

        // Setup time slots (every 30 minutes from 9 AM to 5 PM)
        ObservableList<String> timeSlots = FXCollections.observableArrayList();
        for (int hour = 9; hour <= 17; hour++) {
            for (int minute = 0; minute < 60; minute += 30) {
                String time = String.format("%02d:%02d", hour, minute);
                timeSlots.add(time);
            }
        }
        timeCombo.setItems(timeSlots);
        if (!timeSlots.isEmpty()) {
            timeCombo.getSelectionModel().select(0);
        }

        // Setup status combo
        ObservableList<AppointmentStatus> statuses = FXCollections.observableArrayList(AppointmentStatus.values());
        statusCombo.setItems(statuses);
        if (!statuses.isEmpty()) {
            statusCombo.getSelectionModel().selectFirst();
        }

        // Set default date to today
        appointmentDatePicker.setValue(LocalDate.now());

        // Disable update and delete buttons initially
        updateButton.setDisable(true);
        cancelButton.setDisable(true);
        deleteButton.setDisable(true);

        System.out.println("Form setup complete");
    }

    private void loadFilters() {
        ObservableList<String> statusOptions = FXCollections.observableArrayList(
                "ALL", "SCHEDULED", "CONFIRMED", "IN_PROGRESS", "COMPLETED", "CANCELLED"
        );
        statusFilterCombo.setItems(statusOptions);
        if (!statusOptions.isEmpty()) {
            statusFilterCombo.getSelectionModel().select(0);
        }

        filterDatePicker.setValue(LocalDate.now());
    }

    private void loadAppointments() {
        System.out.println("=== Loading Appointments ===");

        // Clear the list first
        appointmentsList.clear();

        // Get appointments from service
        List<Appointment> appointments = appointmentService.getAllAppointments();

        if (appointments != null) {
            System.out.println("Found " + appointments.size() + " appointments in database");

            // Add all appointments to the observable list
            appointmentsList.addAll(appointments);

            // Debug: Print each appointment
            for (Appointment app : appointments) {
                System.out.println("Appointment: ID=" + app.getAppointmentId() +
                        ", Patient=" + app.getPatientName() +
                        ", Doctor=" + app.getDoctorName() +
                        ", Date=" + app.getAppointmentDate() +
                        ", Time=" + app.getAppointmentTime() +
                        ", Status=" + app.getStatus());
            }
        } else {
            System.out.println("No appointments returned from service");
        }

        // Refresh the table view
        appointmentsTable.refresh();

        // Print table status
        System.out.println("Table items count: " + appointmentsTable.getItems().size());
        System.out.println("Observable list count: " + appointmentsList.size());
        System.out.println("=== Appointments Loading Complete ===");
    }

    private void loadPatients() {
        System.out.println("Loading patients...");
        List<Patient> patients = patientService.getAllPatients();

        if (patients != null && !patients.isEmpty()) {
            ObservableList<Patient> patientList = FXCollections.observableArrayList(patients);
            patientCombo.setItems(patientList);

            // Set up cell factory to display patient names
            patientCombo.setCellFactory(new Callback<ListView<Patient>, ListCell<Patient>>() {
                @Override
                public ListCell<Patient> call(ListView<Patient> param) {
                    return new ListCell<Patient>() {
                        @Override
                        protected void updateItem(Patient patient, boolean empty) {
                            super.updateItem(patient, empty);
                            if (patient == null || empty) {
                                setText(null);
                            } else {
                                setText(patient.getFirstName() + " " + patient.getLastName());
                            }
                        }
                    };
                }
            });

            // Set up converter to display patient names in the ComboBox button
            patientCombo.setConverter(new StringConverter<Patient>() {
                @Override
                public String toString(Patient patient) {
                    if (patient == null) {
                        return "";
                    }
                    return patient.getFirstName() + " " + patient.getLastName();
                }

                @Override
                public Patient fromString(String string) {
                    for (Patient p : patientCombo.getItems()) {
                        if ((p.getFirstName() + " " + p.getLastName()).equals(string)) {
                            return p;
                        }
                    }
                    return null;
                }
            });

            // Select first patient if available
            patientCombo.getSelectionModel().select(0);
            System.out.println("Loaded " + patients.size() + " patients");
        } else {
            System.out.println("No patients found");
        }
    }

    private void loadDoctors() {
        System.out.println("Loading doctors...");
        List<Doctor> doctors = doctorService.getAllDoctors();

        if (doctors != null && !doctors.isEmpty()) {
            ObservableList<Doctor> doctorList = FXCollections.observableArrayList(doctors);
            doctorCombo.setItems(doctorList);

            // Set up cell factory to display doctor names
            doctorCombo.setCellFactory(new Callback<ListView<Doctor>, ListCell<Doctor>>() {
                @Override
                public ListCell<Doctor> call(ListView<Doctor> param) {
                    return new ListCell<Doctor>() {
                        @Override
                        protected void updateItem(Doctor doctor, boolean empty) {
                            super.updateItem(doctor, empty);
                            if (doctor == null || empty) {
                                setText(null);
                            } else {
                                setText("Dr. " + doctor.getFirstName() + " " + doctor.getLastName());
                            }
                        }
                    };
                }
            });

            // Set up converter to display doctor names in the ComboBox button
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
                    for (Doctor d : doctorCombo.getItems()) {
                        if (("Dr. " + d.getFirstName() + " " + d.getLastName()).equals(string)) {
                            return d;
                        }
                    }
                    return null;
                }
            });

            // Select first doctor if available
            doctorCombo.getSelectionModel().select(0);
            System.out.println("Loaded " + doctors.size() + " doctors");
        } else {
            System.out.println("No doctors found");
        }
    }

    private void loadAppointmentToForm(Appointment appointment) {
        if (appointment == null) {
            System.out.println("Cannot load null appointment to form");
            return;
        }

        System.out.println("Loading appointment to form: ID=" + appointment.getAppointmentId());

        // Find and select the patient
        if (patientCombo.getItems() != null) {
            boolean patientFound = false;
            for (Patient patient : patientCombo.getItems()) {
                if (patient.getPatientId() == appointment.getPatientId()) {
                    patientCombo.getSelectionModel().select(patient);
                    patientFound = true;
                    System.out.println("Selected patient: " + patient.getFirstName() + " " + patient.getLastName());
                    break;
                }
            }
            if (!patientFound) {
                System.out.println("Patient not found in combo box for ID: " + appointment.getPatientId());
            }
        }

        // Find and select the doctor
        if (doctorCombo.getItems() != null) {
            boolean doctorFound = false;
            for (Doctor doctor : doctorCombo.getItems()) {
                if (doctor.getDoctorId() == appointment.getDoctorId()) {
                    doctorCombo.getSelectionModel().select(doctor);
                    doctorFound = true;
                    System.out.println("Selected doctor: Dr. " + doctor.getFirstName() + " " + doctor.getLastName());
                    break;
                }
            }
            if (!doctorFound) {
                System.out.println("Doctor not found in combo box for ID: " + appointment.getDoctorId());
            }
        }

        // Set date
        if (appointment.getAppointmentDate() != null) {
            appointmentDatePicker.setValue(appointment.getAppointmentDate());
            System.out.println("Set date: " + appointment.getAppointmentDate());
        }

        // Set time
        if (appointment.getAppointmentTime() != null) {
            LocalTime time = appointment.getAppointmentTime();
            String timeStr = String.format("%02d:%02d", time.getHour(), time.getMinute());
            timeCombo.setValue(timeStr);
            System.out.println("Set time: " + timeStr);
        }

        // Set reason and status
        reasonArea.setText(appointment.getReason() != null ? appointment.getReason() : "");
        statusCombo.setValue(appointment.getStatus() != null ? appointment.getStatus() : AppointmentStatus.SCHEDULED);

        // Enable appropriate buttons
        updateButton.setDisable(false);
        cancelButton.setDisable(false);
        deleteButton.setDisable(false);
        scheduleButton.setDisable(true);

        System.out.println("Appointment loaded to form successfully");
    }

    @FXML
    private void handleFilter() {
        System.out.println("Applying filter...");

        LocalDate date = filterDatePicker.getValue();
        String status = statusFilterCombo.getValue();

        if (date == null) {
            AlertUtils.showError("Filter Error", "Please select a date for filtering");
            return;
        }

        appointmentsList.clear();

        if ("ALL".equals(status)) {
            List<Appointment> appointments = appointmentService.getAppointmentsByDate(date);
            if (appointments != null) {
                appointmentsList.addAll(appointments);
                System.out.println("Filtered by date. Found " + appointments.size() + " appointments");
            }
        } else {
            List<Appointment> appointments = appointmentService.getAppointmentsByStatus(status);
            // Filter by date
            if (appointments != null) {
                appointments.stream()
                        .filter(app -> app.getAppointmentDate().equals(date))
                        .forEach(appointmentsList::add);
                System.out.println("Filtered by status and date. Found " + appointmentsList.size() + " appointments");
            }
        }

        // Refresh the table
        appointmentsTable.refresh();
    }

    @FXML
    private void handleClearFilter() {
        System.out.println("Clearing filters...");
        filterDatePicker.setValue(LocalDate.now());
        statusFilterCombo.getSelectionModel().select(0);
        loadAppointments();
    }

    @FXML
    private void handleSchedule() {
        System.out.println("Scheduling appointment...");

        if (!validateForm()) {
            return;
        }

        Appointment appointment = createAppointmentFromForm();

        System.out.println("Creating appointment for patient ID: " + appointment.getPatientId() +
                ", doctor ID: " + appointment.getDoctorId() +
                ", date: " + appointment.getAppointmentDate() +
                ", time: " + appointment.getAppointmentTime());

        if (appointmentService.scheduleAppointment(appointment)) {
            loadAppointments();
            clearForm();
            appointmentsTable.getSelectionModel().clearSelection();
        }
    }

    @FXML
    private void handleUpdate() {
        System.out.println("Updating appointment...");

        if (selectedAppointment == null) {
            AlertUtils.showError("Selection Error", "Please select an appointment to update");
            return;
        }

        if (!validateForm()) {
            return;
        }

        Appointment appointment = createAppointmentFromForm();
        appointment.setAppointmentId(selectedAppointment.getAppointmentId());

        System.out.println("Updating appointment ID: " + appointment.getAppointmentId());

        if (appointmentService.updateAppointment(appointment)) {
            loadAppointments();
            clearForm();
            selectedAppointment = null;
            updateButton.setDisable(true);
            cancelButton.setDisable(true);
            deleteButton.setDisable(true);
            scheduleButton.setDisable(false);
        }
    }

    @FXML
    private void handleCancel() {
        System.out.println("Cancelling appointment...");

        if (selectedAppointment == null) {
            AlertUtils.showError("Selection Error", "Please select an appointment to cancel");
            return;
        }

        if (AlertUtils.showConfirmation("Cancel Appointment",
                "Are you sure you want to cancel this appointment?")) {

            System.out.println("Cancelling appointment ID: " + selectedAppointment.getAppointmentId());

            if (appointmentService.cancelAppointment(selectedAppointment.getAppointmentId())) {
                loadAppointments();
                clearForm();
                selectedAppointment = null;
                updateButton.setDisable(true);
                cancelButton.setDisable(true);
                deleteButton.setDisable(true);
                scheduleButton.setDisable(false);
            }
        }
    }

    @FXML
    private void handleDelete() {
        System.out.println("Deleting appointment...");

        if (selectedAppointment == null) {
            AlertUtils.showError("Selection Error", "Please select an appointment to delete");
            return;
        }

        if (AlertUtils.showConfirmation("Delete Appointment",
                "Are you sure you want to delete this appointment?")) {

            System.out.println("Deleting appointment ID: " + selectedAppointment.getAppointmentId());

            if (appointmentService.deleteAppointment(selectedAppointment.getAppointmentId())) {
                loadAppointments();
                clearForm();
                selectedAppointment = null;
                updateButton.setDisable(true);
                cancelButton.setDisable(true);
                deleteButton.setDisable(true);
                scheduleButton.setDisable(false);
            }
        }
    }

    @FXML
    private void handleClearForm() {
        System.out.println("Clearing form...");
        clearForm();
        appointmentsTable.getSelectionModel().clearSelection();
        selectedAppointment = null;
        updateButton.setDisable(true);
        cancelButton.setDisable(true);
        deleteButton.setDisable(true);
        scheduleButton.setDisable(false);
    }

    private Appointment createAppointmentFromForm() {
        Appointment appointment = new Appointment();

        Patient selectedPatient = patientCombo.getSelectionModel().getSelectedItem();
        if (selectedPatient != null) {
            appointment.setPatientId(selectedPatient.getPatientId());
            appointment.setPatientName(selectedPatient.getFirstName() + " " + selectedPatient.getLastName());
        }

        Doctor selectedDoctor = doctorCombo.getSelectionModel().getSelectedItem();
        if (selectedDoctor != null) {
            appointment.setDoctorId(selectedDoctor.getDoctorId());
            appointment.setDoctorName("Dr. " + selectedDoctor.getFirstName() + " " + selectedDoctor.getLastName());
        }

        appointment.setAppointmentDate(appointmentDatePicker.getValue());

        String timeValue = timeCombo.getValue();
        if (timeValue != null && !timeValue.isEmpty()) {
            String[] timeParts = timeValue.split(":");
            LocalTime time = LocalTime.of(Integer.parseInt(timeParts[0]), Integer.parseInt(timeParts[1]));
            appointment.setAppointmentTime(time);
        }

        appointment.setReason(reasonArea.getText().trim());

        AppointmentStatus selectedStatus = statusCombo.getValue();
        if (selectedStatus != null) {
            appointment.setStatus(selectedStatus);
        } else {
            appointment.setStatus(AppointmentStatus.SCHEDULED);
        }

        return appointment;
    }

    private boolean validateForm() {
        if (patientCombo.getSelectionModel().isEmpty()) {
            AlertUtils.showError("Validation Error", "Please select a patient");
            return false;
        }

        if (doctorCombo.getSelectionModel().isEmpty()) {
            AlertUtils.showError("Validation Error", "Please select a doctor");
            return false;
        }

        if (appointmentDatePicker.getValue() == null) {
            AlertUtils.showError("Validation Error", "Please select appointment date");
            return false;
        }

        if (timeCombo.getValue() == null || timeCombo.getValue().isEmpty()) {
            AlertUtils.showError("Validation Error", "Please select appointment time");
            return false;
        }

        // Check if date is not in the past
        if (appointmentDatePicker.getValue().isBefore(LocalDate.now())) {
            AlertUtils.showError("Validation Error", "Appointment date cannot be in the past");
            return false;
        }

        return true;
    }

    private void clearForm() {
        if (patientCombo.getItems() != null && !patientCombo.getItems().isEmpty()) {
            patientCombo.getSelectionModel().select(0);
        } else {
            patientCombo.getSelectionModel().clearSelection();
        }

        if (doctorCombo.getItems() != null && !doctorCombo.getItems().isEmpty()) {
            doctorCombo.getSelectionModel().select(0);
        } else {
            doctorCombo.getSelectionModel().clearSelection();
        }

        appointmentDatePicker.setValue(LocalDate.now());

        if (timeCombo.getItems() != null && !timeCombo.getItems().isEmpty()) {
            timeCombo.getSelectionModel().select(0);
        } else {
            timeCombo.getSelectionModel().clearSelection();
        }

        reasonArea.clear();

        if (statusCombo.getItems() != null && !statusCombo.getItems().isEmpty()) {
            statusCombo.getSelectionModel().select(0);
        } else {
            statusCombo.getSelectionModel().clearSelection();
        }
    }

    @FXML
    private void refreshData() {
        System.out.println("Refreshing data...");
        loadAppointments();
        loadPatients();
        loadDoctors();
        AlertUtils.showInfo("Refresh", "Data refreshed successfully!");
    }

    @FXML
    private void viewCalendar() {
        AlertUtils.showInfo("Calendar", "Calendar view feature coming soon!");
    }

    // Add this method for debugging
    public void debugTable() {
        System.out.println("=== Table Debug Info ===");
        System.out.println("Table items: " + appointmentsTable.getItems().size());
        System.out.println("Table columns: " + appointmentsTable.getColumns().size());

        for (int i = 0; i < appointmentsTable.getItems().size(); i++) {
            Appointment app = appointmentsTable.getItems().get(i);
            System.out.println("Row " + i + ": " + app);
        }
    }
}