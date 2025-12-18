package com.example.hospital.services;

import com.example.hospital.config.DatabaseConfig;
import com.example.hospital.models.Patient;
import com.example.hospital.enums.Gender;
import com.example.hospital.utils.AlertUtils;
import com.example.hospital.utils.ValidationUtils;

import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class PatientService {

    public boolean addPatient(Patient patient) {
        String query = "INSERT INTO patients (first_name, last_name, gender, date_of_birth, " +
                "blood_group, phone, email, address, emergency_contact, " +
                "medical_history, allergies) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, patient.getFirstName());
            pstmt.setString(2, patient.getLastName());
            pstmt.setString(3, patient.getGender().name());
            pstmt.setDate(4, Date.valueOf(patient.getDateOfBirth()));
            pstmt.setString(5, patient.getBloodGroup());
            pstmt.setString(6, patient.getPhone());
            pstmt.setString(7, patient.getEmail());
            pstmt.setString(8, patient.getAddress());
            pstmt.setString(9, patient.getEmergencyContact());
            pstmt.setString(10, patient.getMedicalHistory());
            pstmt.setString(11, patient.getAllergies());

            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    patient.setPatientId(rs.getInt(1));
                }
                AlertUtils.showInfo("Success", "Patient added successfully!");
                return true;
            }

        } catch (SQLException e) {
            e.printStackTrace();
            AlertUtils.showError("Database Error", "Error adding patient: " + e.getMessage());
        }

        return false;
    }

    public boolean updatePatient(Patient patient) {
        String query = "UPDATE patients SET first_name = ?, last_name = ?, gender = ?, " +
                "date_of_birth = ?, blood_group = ?, phone = ?, email = ?, " +
                "address = ?, emergency_contact = ?, medical_history = ?, " +
                "allergies = ? WHERE patient_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, patient.getFirstName());
            pstmt.setString(2, patient.getLastName());
            pstmt.setString(3, patient.getGender().name());
            pstmt.setDate(4, Date.valueOf(patient.getDateOfBirth()));
            pstmt.setString(5, patient.getBloodGroup());
            pstmt.setString(6, patient.getPhone());
            pstmt.setString(7, patient.getEmail());
            pstmt.setString(8, patient.getAddress());
            pstmt.setString(9, patient.getEmergencyContact());
            pstmt.setString(10, patient.getMedicalHistory());
            pstmt.setString(11, patient.getAllergies());
            pstmt.setInt(12, patient.getPatientId());

            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                AlertUtils.showInfo("Success", "Patient updated successfully!");
                return true;
            }

        } catch (SQLException e) {
            e.printStackTrace();
            AlertUtils.showError("Database Error", "Error updating patient: " + e.getMessage());
        }

        return false;
    }

    public boolean deletePatient(int patientId) {
        String query = "DELETE FROM patients WHERE patient_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, patientId);

            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                AlertUtils.showInfo("Success", "Patient deleted successfully!");
                return true;
            }

        } catch (SQLException e) {
            e.printStackTrace();
            AlertUtils.showError("Database Error", "Error deleting patient: " + e.getMessage());
        }

        return false;
    }

    public List<Patient> getAllPatients() {
        List<Patient> patients = new ArrayList<>();
        String query = "SELECT * FROM patients ORDER BY created_at DESC";

        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                Patient patient = extractPatientFromResultSet(rs);
                patients.add(patient);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return patients;
    }

    public Patient getPatientById(int patientId) {
        String query = "SELECT * FROM patients WHERE patient_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, patientId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return extractPatientFromResultSet(rs);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public List<Patient> searchPatients(String searchTerm) {
        List<Patient> patients = new ArrayList<>();
        String query = "SELECT * FROM patients WHERE " +
                "first_name LIKE ? OR " +
                "last_name LIKE ? OR " +
                "phone LIKE ? OR " +
                "email LIKE ? OR " +
                "patient_id = ? OR " +
                "blood_group LIKE ? " +
                "ORDER BY first_name, last_name";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            String likeTerm = "%" + searchTerm + "%";
            pstmt.setString(1, likeTerm);
            pstmt.setString(2, likeTerm);
            pstmt.setString(3, likeTerm);
            pstmt.setString(4, likeTerm);

            // Try to parse as integer for patient_id search
            try {
                int id = Integer.parseInt(searchTerm);
                pstmt.setInt(5, id);
            } catch (NumberFormatException e) {
                pstmt.setInt(5, -1);
            }

            pstmt.setString(6, likeTerm);

            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Patient patient = extractPatientFromResultSet(rs);
                patients.add(patient);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return patients;
    }

    private Patient extractPatientFromResultSet(ResultSet rs) throws SQLException {
        Patient patient = new Patient();
        patient.setPatientId(rs.getInt("patient_id"));
        patient.setFirstName(rs.getString("first_name"));
        patient.setLastName(rs.getString("last_name"));

        String genderStr = rs.getString("gender");
        if (genderStr != null) {
            patient.setGender(Gender.valueOf(genderStr.toUpperCase()));
        }

        Date dob = rs.getDate("date_of_birth");
        if (dob != null) {
            patient.setDateOfBirth(dob.toLocalDate());
        }

        patient.setBloodGroup(rs.getString("blood_group"));
        patient.setPhone(rs.getString("phone"));
        patient.setEmail(rs.getString("email"));
        patient.setAddress(rs.getString("address"));
        patient.setEmergencyContact(rs.getString("emergency_contact"));
        patient.setMedicalHistory(rs.getString("medical_history"));
        patient.setAllergies(rs.getString("allergies"));

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            patient.setCreatedAt(createdAt.toLocalDateTime());
        }

        return patient;
    }

    public int getTotalPatients() {
        String query = "SELECT COUNT(*) FROM patients";

        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0;
    }

    public List<Patient> getPatientsByDateRange(LocalDate startDate, LocalDate endDate) {
        List<Patient> patients = new ArrayList<>();
        String query = "SELECT * FROM patients WHERE DATE(created_at) BETWEEN ? AND ? " +
                "ORDER BY created_at DESC";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setDate(1, Date.valueOf(startDate));
            pstmt.setDate(2, Date.valueOf(endDate));

            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Patient patient = extractPatientFromResultSet(rs);
                patients.add(patient);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return patients;
    }

    // Add CSV Export method
    public boolean exportToCSV() {
        List<Patient> patients = getAllPatients();

        if (patients.isEmpty()) {
            AlertUtils.showError("Export Error", "No patients to export");
            return false;
        }

        try (PrintWriter writer = new PrintWriter(new FileWriter("patients_export.csv"))) {
            // Write header
            writer.println("ID,First Name,Last Name,Gender,Date of Birth,Age,Blood Group,Phone,Email,Address,Emergency Contact");

            // Write data
            for (Patient patient : patients) {
                writer.printf("%d,%s,%s,%s,%s,%d,%s,%s,%s,%s,%s%n",
                        patient.getPatientId(),
                        patient.getFirstName(),
                        patient.getLastName(),
                        patient.getGender().toString(),
                        patient.getDateOfBirth().toString(),
                        patient.calculateAge(),
                        patient.getBloodGroup(),
                        patient.getPhone(),
                        patient.getEmail(),
                        patient.getAddress() != null ? patient.getAddress().replace(",", ";") : "",
                        patient.getEmergencyContact());
            }

            AlertUtils.showInfo("Export Successful", "Patient data exported to 'patients_export.csv'");
            return true;

        } catch (Exception e) {
            e.printStackTrace();
            AlertUtils.showError("Export Error", "Error exporting to CSV: " + e.getMessage());
            return false;
        }
    }
}