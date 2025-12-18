package com.example.hospital.services;

import com.example.hospital.config.DatabaseConfig;
import com.example.hospital.models.Appointment;
import com.example.hospital.enums.AppointmentStatus;
import com.example.hospital.utils.AlertUtils;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class AppointmentService {

    public boolean scheduleAppointment(Appointment appointment) {
        System.out.println("Starting to schedule appointment...");
        System.out.println("Appointment details: Patient ID=" + appointment.getPatientId()
                + ", Doctor ID=" + appointment.getDoctorId()
                + ", Date=" + appointment.getAppointmentDate()
                + ", Time=" + appointment.getAppointmentTime());

        // First check for conflicts
        if (hasAppointmentConflict(appointment.getDoctorId(),
                appointment.getAppointmentDate(),
                appointment.getAppointmentTime())) {
            AlertUtils.showError("Conflict", "Doctor already has an appointment at this time!");
            return false;
        }

        String query = "INSERT INTO appointments (patient_id, doctor_id, " +
                "appointment_date, appointment_time, reason, status) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setInt(1, appointment.getPatientId());
            pstmt.setInt(2, appointment.getDoctorId());
            pstmt.setDate(3, Date.valueOf(appointment.getAppointmentDate()));
            pstmt.setTime(4, Time.valueOf(appointment.getAppointmentTime()));
            pstmt.setString(5, appointment.getReason());
            pstmt.setString(6, appointment.getStatus().name());

            System.out.println("Executing SQL: " + pstmt.toString());

            int rowsAffected = pstmt.executeUpdate();
            System.out.println("Rows affected: " + rowsAffected);

            if (rowsAffected > 0) {
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    int generatedId = rs.getInt(1);
                    appointment.setAppointmentId(generatedId);
                    System.out.println("Generated appointment ID: " + generatedId);
                }
                AlertUtils.showInfo("Success", "Appointment scheduled successfully!");
                return true;
            }

        } catch (SQLException e) {
            System.err.println("SQL Error in scheduleAppointment: " + e.getMessage());
            e.printStackTrace();
            AlertUtils.showError("Database Error", "Error scheduling appointment: " + e.getMessage());
        }

        return false;
    }

    public boolean updateAppointment(Appointment appointment) {
        System.out.println("Updating appointment ID: " + appointment.getAppointmentId());

        // Check for conflicts excluding current appointment
        if (hasAppointmentConflict(appointment.getDoctorId(),
                appointment.getAppointmentDate(),
                appointment.getAppointmentTime(),
                appointment.getAppointmentId())) {
            AlertUtils.showError("Conflict", "Doctor already has an appointment at this time!");
            return false;
        }

        String query = "UPDATE appointments SET patient_id = ?, doctor_id = ?, " +
                "appointment_date = ?, appointment_time = ?, reason = ?, " +
                "status = ? WHERE appointment_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, appointment.getPatientId());
            pstmt.setInt(2, appointment.getDoctorId());
            pstmt.setDate(3, Date.valueOf(appointment.getAppointmentDate()));
            pstmt.setTime(4, Time.valueOf(appointment.getAppointmentTime()));
            pstmt.setString(5, appointment.getReason());
            pstmt.setString(6, appointment.getStatus().name());
            pstmt.setInt(7, appointment.getAppointmentId());

            System.out.println("Executing update SQL: " + pstmt.toString());

            int rowsAffected = pstmt.executeUpdate();
            System.out.println("Update rows affected: " + rowsAffected);

            if (rowsAffected > 0) {
                AlertUtils.showInfo("Success", "Appointment updated successfully!");
                return true;
            } else {
                System.out.println("No appointment found with ID: " + appointment.getAppointmentId());
            }

        } catch (SQLException e) {
            System.err.println("SQL Error in updateAppointment: " + e.getMessage());
            e.printStackTrace();
            AlertUtils.showError("Database Error", "Error updating appointment: " + e.getMessage());
        }

        return false;
    }

    public boolean cancelAppointment(int appointmentId) {
        System.out.println("Cancelling appointment ID: " + appointmentId);

        String query = "UPDATE appointments SET status = 'CANCELLED' WHERE appointment_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, appointmentId);

            int rowsAffected = pstmt.executeUpdate();
            System.out.println("Cancel rows affected: " + rowsAffected);

            if (rowsAffected > 0) {
                AlertUtils.showInfo("Success", "Appointment cancelled successfully!");
                return true;
            }

        } catch (SQLException e) {
            System.err.println("SQL Error in cancelAppointment: " + e.getMessage());
            e.printStackTrace();
            AlertUtils.showError("Database Error", "Error cancelling appointment: " + e.getMessage());
        }

        return false;
    }

    public boolean deleteAppointment(int appointmentId) {
        System.out.println("Deleting appointment ID: " + appointmentId);

        String query = "DELETE FROM appointments WHERE appointment_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, appointmentId);

            int rowsAffected = pstmt.executeUpdate();
            System.out.println("Delete rows affected: " + rowsAffected);

            if (rowsAffected > 0) {
                AlertUtils.showInfo("Success", "Appointment deleted successfully!");
                return true;
            }

        } catch (SQLException e) {
            System.err.println("SQL Error in deleteAppointment: " + e.getMessage());
            e.printStackTrace();
            AlertUtils.showError("Database Error", "Error deleting appointment: " + e.getMessage());
        }

        return false;
    }

    public List<Appointment> getAllAppointments() {
        System.out.println("Getting all appointments from database...");

        List<Appointment> appointments = new ArrayList<>();
        String query = "SELECT a.*, p.first_name AS patient_first, p.last_name AS patient_last, " +
                "d.first_name AS doctor_first, d.last_name AS doctor_last " +
                "FROM appointments a " +
                "LEFT JOIN patients p ON a.patient_id = p.patient_id " +
                "LEFT JOIN doctors d ON a.doctor_id = d.doctor_id " +
                "ORDER BY a.appointment_date DESC, a.appointment_time DESC";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query);
             ResultSet rs = pstmt.executeQuery()) {

            System.out.println("SQL Query executed successfully");

            int count = 0;
            while (rs.next()) {
                Appointment appointment = extractAppointmentFromResultSet(rs);
                appointments.add(appointment);
                count++;

                // Debug: print each appointment
                System.out.println("Appointment " + count + ": ID=" + appointment.getAppointmentId()
                        + ", Patient=" + appointment.getPatientName()
                        + ", Doctor=" + appointment.getDoctorName()
                        + ", Date=" + appointment.getAppointmentDate()
                        + ", Time=" + appointment.getAppointmentTime());
            }

            System.out.println("Total appointments fetched: " + count);

        } catch (SQLException e) {
            System.err.println("SQL Error in getAllAppointments: " + e.getMessage());
            System.err.println("SQL State: " + e.getSQLState());
            System.err.println("Error Code: " + e.getErrorCode());
            e.printStackTrace();

            // Try alternative query if the first one fails
            try {
                System.out.println("Trying alternative query...");
                return getAllAppointmentsAlternative();
            } catch (Exception ex) {
                System.err.println("Alternative query also failed: " + ex.getMessage());
            }
        } catch (Exception e) {
            System.err.println("General Error in getAllAppointments: " + e.getMessage());
            e.printStackTrace();
        }

        return appointments;
    }

    // Alternative method to get appointments (simpler query)
    private List<Appointment> getAllAppointmentsAlternative() throws SQLException {
        List<Appointment> appointments = new ArrayList<>();
        String query = "SELECT * FROM appointments ORDER BY appointment_date DESC, appointment_time DESC";

        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            System.out.println("Alternative query executed");

            while (rs.next()) {
                Appointment appointment = new Appointment();
                appointment.setAppointmentId(rs.getInt("appointment_id"));
                appointment.setPatientId(rs.getInt("patient_id"));
                appointment.setDoctorId(rs.getInt("doctor_id"));

                Date appDate = rs.getDate("appointment_date");
                if (appDate != null) {
                    appointment.setAppointmentDate(appDate.toLocalDate());
                }

                Time appTime = rs.getTime("appointment_time");
                if (appTime != null) {
                    appointment.setAppointmentTime(appTime.toLocalTime());
                }

                appointment.setReason(rs.getString("reason"));

                String statusStr = rs.getString("status");
                if (statusStr != null) {
                    appointment.setStatus(AppointmentStatus.valueOf(statusStr));
                }

                // Get patient and doctor names separately
                String patientName = getPatientName(appointment.getPatientId());
                appointment.setPatientName(patientName != null ? patientName : "Unknown Patient");

                String doctorName = getDoctorName(appointment.getDoctorId());
                appointment.setDoctorName(doctorName != null ? doctorName : "Unknown Doctor");

                appointments.add(appointment);
            }
        }

        return appointments;
    }

    private String getPatientName(int patientId) {
        String query = "SELECT first_name, last_name FROM patients WHERE patient_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, patientId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getString("first_name") + " " + rs.getString("last_name");
            }
        } catch (SQLException e) {
            System.err.println("Error getting patient name: " + e.getMessage());
        }

        return null;
    }

    private String getDoctorName(int doctorId) {
        String query = "SELECT first_name, last_name FROM doctors WHERE doctor_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, doctorId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return "Dr. " + rs.getString("first_name") + " " + rs.getString("last_name");
            }
        } catch (SQLException e) {
            System.err.println("Error getting doctor name: " + e.getMessage());
        }

        return null;
    }

    public Appointment getAppointmentById(int appointmentId) {
        System.out.println("Getting appointment by ID: " + appointmentId);

        String query = "SELECT a.*, p.first_name AS patient_first, p.last_name AS patient_last, " +
                "d.first_name AS doctor_first, d.last_name AS doctor_last " +
                "FROM appointments a " +
                "JOIN patients p ON a.patient_id = p.patient_id " +
                "JOIN doctors d ON a.doctor_id = d.doctor_id " +
                "WHERE a.appointment_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, appointmentId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return extractAppointmentFromResultSet(rs);
            }

        } catch (SQLException e) {
            System.err.println("SQL Error in getAppointmentById: " + e.getMessage());
            e.printStackTrace();
        }

        return null;
    }

    public List<Appointment> getAppointmentsByDoctor(int doctorId, LocalDate date) {
        List<Appointment> appointments = new ArrayList<>();
        String query = "SELECT a.*, p.first_name AS patient_first, p.last_name AS patient_last, " +
                "d.first_name AS doctor_first, d.last_name AS doctor_last " +
                "FROM appointments a " +
                "JOIN patients p ON a.patient_id = p.patient_id " +
                "JOIN doctors d ON a.doctor_id = d.doctor_id " +
                "WHERE a.doctor_id = ? AND a.appointment_date = ? " +
                "AND a.status != 'CANCELLED' " +
                "ORDER BY a.appointment_time";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, doctorId);
            pstmt.setDate(2, Date.valueOf(date));

            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Appointment appointment = extractAppointmentFromResultSet(rs);
                appointments.add(appointment);
            }

        } catch (SQLException e) {
            System.err.println("SQL Error in getAppointmentsByDoctor: " + e.getMessage());
            e.printStackTrace();
        }

        return appointments;
    }

    public List<Appointment> getAppointmentsByPatient(int patientId) {
        List<Appointment> appointments = new ArrayList<>();
        String query = "SELECT a.*, p.first_name AS patient_first, p.last_name AS patient_last, " +
                "d.first_name AS doctor_first, d.last_name AS doctor_last " +
                "FROM appointments a " +
                "JOIN patients p ON a.patient_id = p.patient_id " +
                "JOIN doctors d ON a.doctor_id = d.doctor_id " +
                "WHERE a.patient_id = ? " +
                "ORDER BY a.appointment_date DESC, a.appointment_time DESC";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, patientId);

            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Appointment appointment = extractAppointmentFromResultSet(rs);
                appointments.add(appointment);
            }

        } catch (SQLException e) {
            System.err.println("SQL Error in getAppointmentsByPatient: " + e.getMessage());
            e.printStackTrace();
        }

        return appointments;
    }

    public List<Appointment> getAppointmentsByDate(LocalDate date) {
        System.out.println("Getting appointments by date: " + date);

        List<Appointment> appointments = new ArrayList<>();
        String query = "SELECT a.*, p.first_name AS patient_first, p.last_name AS patient_last, " +
                "d.first_name AS doctor_first, d.last_name AS doctor_last " +
                "FROM appointments a " +
                "LEFT JOIN patients p ON a.patient_id = p.patient_id " +
                "LEFT JOIN doctors d ON a.doctor_id = d.doctor_id " +
                "WHERE a.appointment_date = ? " +
                "ORDER BY a.appointment_time";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setDate(1, Date.valueOf(date));

            ResultSet rs = pstmt.executeQuery();

            int count = 0;
            while (rs.next()) {
                Appointment appointment = extractAppointmentFromResultSet(rs);
                appointments.add(appointment);
                count++;
            }

            System.out.println("Found " + count + " appointments for date " + date);

        } catch (SQLException e) {
            System.err.println("SQL Error in getAppointmentsByDate: " + e.getMessage());
            e.printStackTrace();
        }

        return appointments;
    }

    public List<Appointment> getAppointmentsByStatus(String status) {
        System.out.println("Getting appointments by status: " + status);

        List<Appointment> appointments = new ArrayList<>();
        String query = "SELECT a.*, p.first_name AS patient_first, p.last_name AS patient_last, " +
                "d.first_name AS doctor_first, d.last_name AS doctor_last " +
                "FROM appointments a " +
                "LEFT JOIN patients p ON a.patient_id = p.patient_id " +
                "LEFT JOIN doctors d ON a.doctor_id = d.doctor_id " +
                "WHERE a.status = ? " +
                "ORDER BY a.appointment_date, a.appointment_time";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, status);

            ResultSet rs = pstmt.executeQuery();

            int count = 0;
            while (rs.next()) {
                Appointment appointment = extractAppointmentFromResultSet(rs);
                appointments.add(appointment);
                count++;
            }

            System.out.println("Found " + count + " appointments with status " + status);

        } catch (SQLException e) {
            System.err.println("SQL Error in getAppointmentsByStatus: " + e.getMessage());
            e.printStackTrace();
        }

        return appointments;
    }

    private Appointment extractAppointmentFromResultSet(ResultSet rs) throws SQLException {
        Appointment appointment = new Appointment();

        try {
            appointment.setAppointmentId(rs.getInt("appointment_id"));
            appointment.setPatientId(rs.getInt("patient_id"));
            appointment.setDoctorId(rs.getInt("doctor_id"));

            Date appDate = rs.getDate("appointment_date");
            if (appDate != null) {
                appointment.setAppointmentDate(appDate.toLocalDate());
            }

            Time appTime = rs.getTime("appointment_time");
            if (appTime != null) {
                appointment.setAppointmentTime(appTime.toLocalTime());
            }

            appointment.setReason(rs.getString("reason"));

            String statusStr = rs.getString("status");
            if (statusStr != null) {
                try {
                    appointment.setStatus(AppointmentStatus.valueOf(statusStr));
                } catch (IllegalArgumentException e) {
                    System.err.println("Invalid status value: " + statusStr);
                    appointment.setStatus(AppointmentStatus.SCHEDULED);
                }
            }

            Timestamp createdAt = rs.getTimestamp("created_at");
            if (createdAt != null) {
                appointment.setCreatedAt(createdAt.toLocalDateTime());
            }

            // Set display names - handle null values
            String patientFirstName = rs.getString("patient_first");
            String patientLastName = rs.getString("patient_last");

            if (patientFirstName != null && patientLastName != null) {
                appointment.setPatientName(patientFirstName + " " + patientLastName);
            } else if (patientFirstName != null) {
                appointment.setPatientName(patientFirstName);
            } else if (patientLastName != null) {
                appointment.setPatientName(patientLastName);
            } else {
                appointment.setPatientName("Unknown Patient");
            }

            String doctorFirstName = rs.getString("doctor_first");
            String doctorLastName = rs.getString("doctor_last");

            if (doctorFirstName != null && doctorLastName != null) {
                appointment.setDoctorName("Dr. " + doctorFirstName + " " + doctorLastName);
            } else if (doctorFirstName != null) {
                appointment.setDoctorName("Dr. " + doctorFirstName);
            } else if (doctorLastName != null) {
                appointment.setDoctorName("Dr. " + doctorLastName);
            } else {
                appointment.setDoctorName("Unknown Doctor");
            }

        } catch (SQLException e) {
            System.err.println("Error extracting appointment from result set: " + e.getMessage());
            throw e;
        }

        return appointment;
    }

    public boolean hasAppointmentConflict(int doctorId, LocalDate date, LocalTime time) {
        return hasAppointmentConflict(doctorId, date, time, -1);
    }

    public boolean hasAppointmentConflict(int doctorId, LocalDate date, LocalTime time, int excludeAppointmentId) {
        System.out.println("Checking appointment conflict for Doctor ID: " + doctorId
                + ", Date: " + date + ", Time: " + time
                + ", Exclude ID: " + excludeAppointmentId);

        String query = "SELECT COUNT(*) FROM appointments WHERE doctor_id = ? " +
                "AND appointment_date = ? AND appointment_time = ? " +
                "AND status != 'CANCELLED'";

        if (excludeAppointmentId > 0) {
            query += " AND appointment_id != ?";
        }

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, doctorId);
            pstmt.setDate(2, Date.valueOf(date));
            pstmt.setTime(3, Time.valueOf(time));

            if (excludeAppointmentId > 0) {
                pstmt.setInt(4, excludeAppointmentId);
            }

            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                int count = rs.getInt(1);
                System.out.println("Conflict check count: " + count);
                return count > 0;
            }

        } catch (SQLException e) {
            System.err.println("SQL Error in hasAppointmentConflict: " + e.getMessage());
            e.printStackTrace();
        }

        return false;
    }

    public int getTotalAppointments() {
        String query = "SELECT COUNT(*) FROM appointments";

        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (SQLException e) {
            System.err.println("SQL Error in getTotalAppointments: " + e.getMessage());
            e.printStackTrace();
        }

        return 0;
    }

    public int getTodayAppointments() {
        String query = "SELECT COUNT(*) FROM appointments WHERE appointment_date = CURDATE()";

        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (SQLException e) {
            System.err.println("SQL Error in getTodayAppointments: " + e.getMessage());
            e.printStackTrace();
        }

        return 0;
    }

    // Helper method to test database connection
    public void testDatabaseConnection() {
        System.out.println("Testing database connection...");

        try (Connection conn = DatabaseConfig.getConnection()) {
            if (conn != null && !conn.isClosed()) {
                System.out.println("Database connection successful!");

                // Check appointments table
                String query = "SELECT COUNT(*) as count FROM appointments";
                try (Statement stmt = conn.createStatement();
                     ResultSet rs = stmt.executeQuery(query)) {


                    if (rs.next()) {
                        int count = rs.getInt("count");
                        System.out.println("Total appointments in database: " + count);
                    }
                }

            } else {
                System.err.println("Database connection failed!");
            }
        } catch (SQLException e) {
            System.err.println("Database connection test failed: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Add this method to your existing AppointmentService class
    public List<Appointment> getAppointmentsByDoctorAndDateRange(int doctorId, LocalDate startDate, LocalDate endDate) {
        System.out.println("Getting appointments for Doctor ID: " + doctorId + " from " + startDate + " to " + endDate);

        List<Appointment> appointments = new ArrayList<>();
        String query = "SELECT a.*, p.first_name AS patient_first, p.last_name AS patient_last, " +
                "d.first_name AS doctor_first, d.last_name AS doctor_last " +
                "FROM appointments a " +
                "LEFT JOIN patients p ON a.patient_id = p.patient_id " +
                "LEFT JOIN doctors d ON a.doctor_id = d.doctor_id " +
                "WHERE a.doctor_id = ? AND a.appointment_date BETWEEN ? AND ? " +
                "ORDER BY a.appointment_date, a.appointment_time";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, doctorId);
            pstmt.setDate(2, Date.valueOf(startDate));
            pstmt.setDate(3, Date.valueOf(endDate));

            ResultSet rs = pstmt.executeQuery();

            int count = 0;
            while (rs.next()) {
                Appointment appointment = extractAppointmentFromResultSet(rs);
                appointments.add(appointment);
                count++;
            }

            System.out.println("Found " + count + " appointments for doctor " + doctorId);

        } catch (SQLException e) {
            System.err.println("SQL Error in getAppointmentsByDoctorAndDateRange: " + e.getMessage());
            e.printStackTrace();
        }

        return appointments;
    }

    // Also add this method for the Monthly Report to work properly
    public List<Appointment> getAppointmentsByDateRange(LocalDate startDate, LocalDate endDate) {
        System.out.println("Getting appointments from " + startDate + " to " + endDate);

        List<Appointment> appointments = new ArrayList<>();
        String query = "SELECT a.*, p.first_name AS patient_first, p.last_name AS patient_last, " +
                "d.first_name AS doctor_first, d.last_name AS doctor_last " +
                "FROM appointments a " +
                "LEFT JOIN patients p ON a.patient_id = p.patient_id " +
                "LEFT JOIN doctors d ON a.doctor_id = d.doctor_id " +
                "WHERE a.appointment_date BETWEEN ? AND ? " +
                "ORDER BY a.appointment_date, a.appointment_time";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setDate(1, Date.valueOf(startDate));
            pstmt.setDate(2, Date.valueOf(endDate));

            ResultSet rs = pstmt.executeQuery();

            int count = 0;
            while (rs.next()) {
                Appointment appointment = extractAppointmentFromResultSet(rs);
                appointments.add(appointment);
                count++;
            }

            System.out.println("Found " + count + " appointments in date range");

        } catch (SQLException e) {
            System.err.println("SQL Error in getAppointmentsByDateRange: " + e.getMessage());
            e.printStackTrace();
        }

        return appointments;
    }
}