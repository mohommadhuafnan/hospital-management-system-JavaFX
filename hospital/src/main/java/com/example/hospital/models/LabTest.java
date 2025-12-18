package com.example.hospital.models;

import javafx.beans.property.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class LabTest {
    private final IntegerProperty testId = new SimpleIntegerProperty();
    private final IntegerProperty patientId = new SimpleIntegerProperty();
    private final IntegerProperty doctorId = new SimpleIntegerProperty();
    private final StringProperty testName = new SimpleStringProperty();
    private final StringProperty testType = new SimpleStringProperty();
    private final ObjectProperty<LocalDate> testDate = new SimpleObjectProperty<>();
    private final StringProperty result = new SimpleStringProperty();
    private final ObjectProperty<LocalDate> resultDate = new SimpleObjectProperty<>();
    private final StringProperty status = new SimpleStringProperty();
    private final ObjectProperty<LocalDateTime> createdAt = new SimpleObjectProperty<>();

    // Display fields
    private final StringProperty patientName = new SimpleStringProperty();
    private final StringProperty doctorName = new SimpleStringProperty();

    public LabTest() {}

    public LabTest(int patientId, String testName, String testType) {
        setPatientId(patientId);
        setTestName(testName);
        setTestType(testType);
        setTestDate(LocalDate.now());
        setStatus("PENDING");
    }

    // Property getters
    public IntegerProperty testIdProperty() { return testId; }
    public IntegerProperty patientIdProperty() { return patientId; }
    public IntegerProperty doctorIdProperty() { return doctorId; }
    public StringProperty testNameProperty() { return testName; }
    public StringProperty testTypeProperty() { return testType; }
    public ObjectProperty<LocalDate> testDateProperty() { return testDate; }
    public StringProperty resultProperty() { return result; }
    public ObjectProperty<LocalDate> resultDateProperty() { return resultDate; }
    public StringProperty statusProperty() { return status; }
    public ObjectProperty<LocalDateTime> createdAtProperty() { return createdAt; }
    public StringProperty patientNameProperty() { return patientName; }
    public StringProperty doctorNameProperty() { return doctorName; }

    // Getters and Setters
    public int getTestId() { return testId.get(); }
    public void setTestId(int testId) { this.testId.set(testId); }

    public int getPatientId() { return patientId.get(); }
    public void setPatientId(int patientId) { this.patientId.set(patientId); }

    public Integer getDoctorId() { return doctorId.get(); }
    public void setDoctorId(Integer doctorId) {
        if (doctorId != null) {
            this.doctorId.set(doctorId);
        } else {
            this.doctorId.set(0);
        }
    }

    public String getTestName() { return testName.get(); }
    public void setTestName(String testName) { this.testName.set(testName); }

    public String getTestType() { return testType.get(); }
    public void setTestType(String testType) { this.testType.set(testType); }

    public LocalDate getTestDate() { return testDate.get(); }
    public void setTestDate(LocalDate testDate) { this.testDate.set(testDate); }

    public String getResult() { return result.get(); }
    public void setResult(String result) { this.result.set(result); }

    public LocalDate getResultDate() { return resultDate.get(); }
    public void setResultDate(LocalDate resultDate) { this.resultDate.set(resultDate); }

    public String getStatus() { return status.get(); }
    public void setStatus(String status) { this.status.set(status); }

    public LocalDateTime getCreatedAt() { return createdAt.get(); }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt.set(createdAt); }

    public String getPatientName() { return patientName.get(); }
    public void setPatientName(String patientName) { this.patientName.set(patientName); }

    public String getDoctorName() { return doctorName.get(); }
    public void setDoctorName(String doctorName) { this.doctorName.set(doctorName); }
}