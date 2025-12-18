package com.example.hospital.services;

import com.example.hospital.config.DatabaseConfig;
import com.example.hospital.models.Doctor;
import com.example.hospital.utils.AlertUtils;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DoctorService {

    public boolean addDoctor(Doctor doctor) {
        String query = "INSERT INTO doctors (first_name, last_name, specialization, " +
                "qualification, license_number, phone, email, department, " +
                "consultation_fee, available_days, available_time) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, doctor.getFirstName());
            pstmt.setString(2, doctor.getLastName());
            pstmt.setString(3, doctor.getSpecialization());
            pstmt.setString(4, doctor.getQualification());
            pstmt.setString(5, doctor.getLicenseNumber());
            pstmt.setString(6, doctor.getPhone());
            pstmt.setString(7, doctor.getEmail());
            pstmt.setString(8, doctor.getDepartment());
            pstmt.setBigDecimal(9, doctor.getConsultationFee());
            pstmt.setString(10, doctor.getAvailableDays());
            pstmt.setString(11, doctor.getAvailableTime());

            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    doctor.setDoctorId(rs.getInt(1));
                }
                AlertUtils.showInfo("Success", "Doctor added successfully!");
                return true;
            }

        } catch (SQLException e) {
            e.printStackTrace();
            AlertUtils.showError("Database Error", "Error adding doctor: " + e.getMessage());
        }

        return false;
    }

    public boolean updateDoctor(Doctor doctor) {
        String query = "UPDATE doctors SET first_name = ?, last_name = ?, specialization = ?, " +
                "qualification = ?, license_number = ?, phone = ?, email = ?, " +
                "department = ?, consultation_fee = ?, available_days = ?, " +
                "available_time = ? WHERE doctor_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, doctor.getFirstName());
            pstmt.setString(2, doctor.getLastName());
            pstmt.setString(3, doctor.getSpecialization());
            pstmt.setString(4, doctor.getQualification());
            pstmt.setString(5, doctor.getLicenseNumber());
            pstmt.setString(6, doctor.getPhone());
            pstmt.setString(7, doctor.getEmail());
            pstmt.setString(8, doctor.getDepartment());
            pstmt.setBigDecimal(9, doctor.getConsultationFee());
            pstmt.setString(10, doctor.getAvailableDays());
            pstmt.setString(11, doctor.getAvailableTime());
            pstmt.setInt(12, doctor.getDoctorId());

            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                AlertUtils.showInfo("Success", "Doctor updated successfully!");
                return true;
            }

        } catch (SQLException e) {
            e.printStackTrace();
            AlertUtils.showError("Database Error", "Error updating doctor: " + e.getMessage());
        }

        return false;
    }

    public boolean deleteDoctor(int doctorId) {
        String query = "DELETE FROM doctors WHERE doctor_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, doctorId);

            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                AlertUtils.showInfo("Success", "Doctor deleted successfully!");
                return true;
            }

        } catch (SQLException e) {
            e.printStackTrace();
            AlertUtils.showError("Database Error", "Error deleting doctor: " + e.getMessage());
        }

        return false;
    }

    public List<Doctor> getAllDoctors() {
        List<Doctor> doctors = new ArrayList<>();
        String query = "SELECT * FROM doctors ORDER BY specialization, first_name, last_name";

        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                Doctor doctor = extractDoctorFromResultSet(rs);
                doctors.add(doctor);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return doctors;
    }

    public Doctor getDoctorById(int doctorId) {
        String query = "SELECT * FROM doctors WHERE doctor_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, doctorId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return extractDoctorFromResultSet(rs);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public List<Doctor> searchDoctors(String searchTerm) {
        List<Doctor> doctors = new ArrayList<>();
        String query = "SELECT * FROM doctors WHERE " +
                "first_name LIKE ? OR " +
                "last_name LIKE ? OR " +
                "specialization LIKE ? OR " +
                "department LIKE ? OR " +
                "license_number LIKE ? " +
                "ORDER BY first_name, last_name";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            String likeTerm = "%" + searchTerm + "%";
            pstmt.setString(1, likeTerm);
            pstmt.setString(2, likeTerm);
            pstmt.setString(3, likeTerm);
            pstmt.setString(4, likeTerm);
            pstmt.setString(5, likeTerm);

            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Doctor doctor = extractDoctorFromResultSet(rs);
                doctors.add(doctor);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return doctors;
    }

    private Doctor extractDoctorFromResultSet(ResultSet rs) throws SQLException {
        Doctor doctor = new Doctor();
        doctor.setDoctorId(rs.getInt("doctor_id"));
        doctor.setFirstName(rs.getString("first_name"));
        doctor.setLastName(rs.getString("last_name"));
        doctor.setSpecialization(rs.getString("specialization"));
        doctor.setQualification(rs.getString("qualification"));
        doctor.setLicenseNumber(rs.getString("license_number"));
        doctor.setPhone(rs.getString("phone"));
        doctor.setEmail(rs.getString("email"));
        doctor.setDepartment(rs.getString("department"));
        doctor.setConsultationFee(rs.getBigDecimal("consultation_fee"));
        doctor.setAvailableDays(rs.getString("available_days"));
        doctor.setAvailableTime(rs.getString("available_time"));

        // Handle potential null values
        if (rs.getTimestamp("created_at") != null) {
            doctor.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        }

        return doctor;
    }

    public List<String> getAllSpecializations() {
        List<String> specializations = new ArrayList<>();
        String query = "SELECT DISTINCT specialization FROM doctors ORDER BY specialization";

        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                specializations.add(rs.getString("specialization"));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return specializations;
    }

    public List<String> getAllDepartments() {
        List<String> departments = new ArrayList<>();
        String query = "SELECT DISTINCT department FROM doctors WHERE department IS NOT NULL ORDER BY department";

        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                departments.add(rs.getString("department"));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return departments;
    }

    public int getTotalDoctors() {
        String query = "SELECT COUNT(*) FROM doctors";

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
}