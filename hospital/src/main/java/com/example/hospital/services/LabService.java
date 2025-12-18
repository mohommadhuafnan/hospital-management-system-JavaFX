package com.example.hospital.services;

import com.example.hospital.config.DatabaseConfig;
import com.example.hospital.models.LabTest;
import com.example.hospital.utils.AlertUtils;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class LabService {

    public boolean orderLabTest(LabTest labTest) {
        String query = "INSERT INTO lab_tests (patient_id, doctor_id, test_name, " +
                "test_type, test_date, status) VALUES (?, ?, ?, ?, ?, ?)";

        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DatabaseConfig.getConnection();
            if (conn == null) {
                AlertUtils.showError("Database Error", "Cannot connect to database");
                return false;
            }

            pstmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS);

            pstmt.setInt(1, labTest.getPatientId());

            if (labTest.getDoctorId() != null && labTest.getDoctorId() > 0) {
                pstmt.setInt(2, labTest.getDoctorId());
            } else {
                pstmt.setNull(2, Types.INTEGER);
            }

            pstmt.setString(3, labTest.getTestName());
            pstmt.setString(4, labTest.getTestType());
            pstmt.setDate(5, Date.valueOf(labTest.getTestDate()));
            pstmt.setString(6, labTest.getStatus());

            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    labTest.setTestId(rs.getInt(1));
                }
                AlertUtils.showInfo("Success", "Lab test ordered successfully!");
                return true;
            }

        } catch (SQLException e) {
            e.printStackTrace();
            AlertUtils.showError("Database Error", "Error ordering lab test: " + e.getMessage());
        } finally {
            DatabaseConfig.closeResources(pstmt, conn);
        }

        return false;
    }

    public boolean updateLabResult(int testId, String result, LocalDate resultDate) {
        String query = "UPDATE lab_tests SET result = ?, result_date = ?, status = 'COMPLETED' " +
                "WHERE test_id = ?";

        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DatabaseConfig.getConnection();
            if (conn == null) {
                AlertUtils.showError("Database Error", "Cannot connect to database");
                return false;
            }

            pstmt = conn.prepareStatement(query);

            pstmt.setString(1, result);
            pstmt.setDate(2, Date.valueOf(resultDate));
            pstmt.setInt(3, testId);

            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                AlertUtils.showInfo("Success", "Lab result updated successfully!");
                return true;
            }

        } catch (SQLException e) {
            e.printStackTrace();
            AlertUtils.showError("Database Error", "Error updating lab result: " + e.getMessage());
        } finally {
            DatabaseConfig.closeResources(pstmt, conn);
        }

        return false;
    }

    public boolean deleteLabTest(int testId) {
        String query = "DELETE FROM lab_tests WHERE test_id = ?";

        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DatabaseConfig.getConnection();
            if (conn == null) {
                AlertUtils.showError("Database Error", "Cannot connect to database");
                return false;
            }

            pstmt = conn.prepareStatement(query);

            pstmt.setInt(1, testId);

            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                AlertUtils.showInfo("Success", "Lab test deleted successfully!");
                return true;
            }

        } catch (SQLException e) {
            e.printStackTrace();
            AlertUtils.showError("Database Error", "Error deleting lab test: " + e.getMessage());
        } finally {
            DatabaseConfig.closeResources(pstmt, conn);
        }

        return false;
    }

    public List<LabTest> getAllLabTests() {
        List<LabTest> labTests = new ArrayList<>();
        String query = "SELECT lt.*, " +
                "CONCAT(p.first_name, ' ', p.last_name) as patient_name, " +
                "CONCAT(d.first_name, ' ', d.last_name) as doctor_name " +
                "FROM lab_tests lt " +
                "LEFT JOIN patients p ON lt.patient_id = p.patient_id " +
                "LEFT JOIN doctors d ON lt.doctor_id = d.doctor_id " +
                "ORDER BY lt.test_date DESC, lt.test_id DESC";

        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConfig.getConnection();
            if (conn == null) {
                System.err.println("Cannot connect to database");
                return labTests;
            }

            stmt = conn.createStatement();
            rs = stmt.executeQuery(query);

            while (rs.next()) {
                LabTest labTest = extractLabTestFromResultSet(rs);
                labTests.add(labTest);
            }

            System.out.println("DEBUG: Retrieved " + labTests.size() + " lab tests from database");

        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("Error loading lab tests: " + e.getMessage());
        } finally {
            DatabaseConfig.closeResources(rs, stmt, conn);
        }

        return labTests;
    }

    public LabTest getLabTestById(int testId) {
        String query = "SELECT lt.*, " +
                "CONCAT(p.first_name, ' ', p.last_name) as patient_name, " +
                "CONCAT(d.first_name, ' ', d.last_name) as doctor_name " +
                "FROM lab_tests lt " +
                "LEFT JOIN patients p ON lt.patient_id = p.patient_id " +
                "LEFT JOIN doctors d ON lt.doctor_id = d.doctor_id " +
                "WHERE lt.test_id = ?";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConfig.getConnection();
            if (conn == null) {
                return null;
            }

            pstmt = conn.prepareStatement(query);
            pstmt.setInt(1, testId);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                return extractLabTestFromResultSet(rs);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DatabaseConfig.closeResources(rs, pstmt, conn);
        }

        return null;
    }

    public List<LabTest> getLabTestsByPatient(int patientId) {
        List<LabTest> labTests = new ArrayList<>();
        String query = "SELECT lt.*, " +
                "CONCAT(p.first_name, ' ', p.last_name) as patient_name, " +
                "CONCAT(d.first_name, ' ', d.last_name) as doctor_name " +
                "FROM lab_tests lt " +
                "LEFT JOIN patients p ON lt.patient_id = p.patient_id " +
                "LEFT JOIN doctors d ON lt.doctor_id = d.doctor_id " +
                "WHERE lt.patient_id = ? " +
                "ORDER BY lt.test_date DESC";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConfig.getConnection();
            if (conn == null) {
                return labTests;
            }

            pstmt = conn.prepareStatement(query);
            pstmt.setInt(1, patientId);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                LabTest labTest = extractLabTestFromResultSet(rs);
                labTests.add(labTest);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DatabaseConfig.closeResources(rs, pstmt, conn);
        }

        return labTests;
    }

    public List<LabTest> getLabTestsByStatus(String status) {
        List<LabTest> labTests = new ArrayList<>();
        String query = "SELECT lt.*, " +
                "CONCAT(p.first_name, ' ', p.last_name) as patient_name, " +
                "CONCAT(d.first_name, ' ', d.last_name) as doctor_name " +
                "FROM lab_tests lt " +
                "LEFT JOIN patients p ON lt.patient_id = p.patient_id " +
                "LEFT JOIN doctors d ON lt.doctor_id = d.doctor_id " +
                "WHERE lt.status = ? " +
                "ORDER BY lt.test_date DESC";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConfig.getConnection();
            if (conn == null) {
                return labTests;
            }

            pstmt = conn.prepareStatement(query);
            pstmt.setString(1, status);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                LabTest labTest = extractLabTestFromResultSet(rs);
                labTests.add(labTest);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DatabaseConfig.closeResources(rs, pstmt, conn);
        }

        return labTests;
    }

    private LabTest extractLabTestFromResultSet(ResultSet rs) throws SQLException {
        LabTest labTest = new LabTest();

        // Set basic fields
        labTest.setTestId(rs.getInt("test_id"));
        labTest.setPatientId(rs.getInt("patient_id"));

        int doctorId = rs.getInt("doctor_id");
        if (!rs.wasNull()) {
            labTest.setDoctorId(doctorId);
        }

        labTest.setTestName(rs.getString("test_name"));
        labTest.setTestType(rs.getString("test_type"));

        Date testDate = rs.getDate("test_date");
        if (testDate != null) {
            labTest.setTestDate(testDate.toLocalDate());
        }

        labTest.setResult(rs.getString("result"));

        Date resultDate = rs.getDate("result_date");
        if (resultDate != null) {
            labTest.setResultDate(resultDate.toLocalDate());
        }

        labTest.setStatus(rs.getString("status"));

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            labTest.setCreatedAt(createdAt.toLocalDateTime());
        }

        // Set patient name
        String patientName = rs.getString("patient_name");
        if (patientName != null) {
            labTest.setPatientName(patientName);
        } else {
            labTest.setPatientName("Unknown Patient");
        }

        // Set doctor name
        String doctorName = rs.getString("doctor_name");
        if (doctorName != null && !doctorName.trim().isEmpty()) {
            labTest.setDoctorName("Dr. " + doctorName);
        } else {
            labTest.setDoctorName("Not Assigned");
        }

        return labTest;
    }

    public List<String> getAllTestTypes() {
        List<String> testTypes = new ArrayList<>();
        String query = "SELECT DISTINCT test_type FROM lab_tests WHERE test_type IS NOT NULL " +
                "ORDER BY test_type";

        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConfig.getConnection();
            if (conn == null) {
                return testTypes;
            }

            stmt = conn.createStatement();
            rs = stmt.executeQuery(query);

            while (rs.next()) {
                testTypes.add(rs.getString("test_type"));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DatabaseConfig.closeResources(rs, stmt, conn);
        }

        return testTypes;
    }

    public int getPendingTestsCount() {
        String query = "SELECT COUNT(*) FROM lab_tests WHERE status = 'PENDING'";
        return getCount(query);
    }

    public int getCompletedTestsCount() {
        String query = "SELECT COUNT(*) FROM lab_tests WHERE status = 'COMPLETED'";
        return getCount(query);
    }

    private int getCount(String query) {
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConfig.getConnection();
            if (conn == null) {
                return 0;
            }

            stmt = conn.createStatement();
            rs = stmt.executeQuery(query);

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DatabaseConfig.closeResources(rs, stmt, conn);
        }

        return 0;
    }
}