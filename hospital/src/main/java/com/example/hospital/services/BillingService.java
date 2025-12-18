package com.example.hospital.services;

import com.example.hospital.config.DatabaseConfig;
import com.example.hospital.models.Billing;
import com.example.hospital.enums.PaymentStatus;
import com.example.hospital.utils.AlertUtils;

import java.sql.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class BillingService {

    public boolean createBill(Billing bill) {
        String query = "INSERT INTO billing (patient_id, appointment_id, total_amount, " +
                "paid_amount, payment_status, payment_method, bill_date, due_date) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setInt(1, bill.getPatientId());

            if (bill.getAppointmentId() != null) {
                pstmt.setInt(2, bill.getAppointmentId());
            } else {
                pstmt.setNull(2, Types.INTEGER);
            }

            pstmt.setBigDecimal(3, bill.getTotalAmount());
            pstmt.setBigDecimal(4, bill.getPaidAmount());
            pstmt.setString(5, bill.getPaymentStatus().name());
            pstmt.setString(6, bill.getPaymentMethod());
            pstmt.setDate(7, Date.valueOf(bill.getBillDate()));
            pstmt.setDate(8, Date.valueOf(bill.getDueDate()));

            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    bill.setBillId(rs.getInt(1));
                }
                AlertUtils.showInfo("Success", "Bill created successfully!");
                return true;
            }

        } catch (SQLException e) {
            e.printStackTrace();
            AlertUtils.showError("Database Error", "Error creating bill: " + e.getMessage());
        }

        return false;
    }

    public boolean updatePayment(int billId, BigDecimal amountPaid, String paymentMethod) {
        String query = "UPDATE billing SET paid_amount = paid_amount + ?, " +
                "payment_status = ?, payment_method = ? WHERE bill_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setBigDecimal(1, amountPaid);

            // Get current bill to determine new status
            Billing bill = getBillById(billId);
            if (bill != null) {
                BigDecimal newPaidAmount = bill.getPaidAmount().add(amountPaid);
                BigDecimal totalAmount = bill.getTotalAmount();

                PaymentStatus newStatus;
                if (newPaidAmount.compareTo(BigDecimal.ZERO) == 0) {
                    newStatus = PaymentStatus.PENDING;
                } else if (newPaidAmount.compareTo(totalAmount) < 0) {
                    newStatus = PaymentStatus.PARTIAL;
                } else {
                    newStatus = PaymentStatus.PAID;
                }

                pstmt.setString(2, newStatus.name());
            } else {
                pstmt.setString(2, PaymentStatus.PARTIAL.name());
            }

            pstmt.setString(3, paymentMethod);
            pstmt.setInt(4, billId);

            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                AlertUtils.showInfo("Success", "Payment updated successfully!");
                return true;
            }

        } catch (SQLException e) {
            e.printStackTrace();
            AlertUtils.showError("Database Error", "Error updating payment: " + e.getMessage());
        }

        return false;
    }

    public boolean deleteBill(int billId) {
        String query = "DELETE FROM billing WHERE bill_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, billId);

            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                AlertUtils.showInfo("Success", "Bill deleted successfully!");
                return true;
            }

        } catch (SQLException e) {
            e.printStackTrace();
            AlertUtils.showError("Database Error", "Error deleting bill: " + e.getMessage());
        }

        return false;
    }

    public List<Billing> getAllBills() {
        List<Billing> bills = new ArrayList<>();
        String query = "SELECT b.*, p.first_name, p.last_name " +
                "FROM billing b " +
                "JOIN patients p ON b.patient_id = p.patient_id " +
                "ORDER BY b.bill_date DESC";

        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                Billing bill = extractBillFromResultSet(rs);
                bills.add(bill);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return bills;
    }

    public Billing getBillById(int billId) {
        String query = "SELECT b.*, p.first_name, p.last_name " +
                "FROM billing b " +
                "JOIN patients p ON b.patient_id = p.patient_id " +
                "WHERE b.bill_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, billId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return extractBillFromResultSet(rs);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public List<Billing> getBillsByPatient(int patientId) {
        List<Billing> bills = new ArrayList<>();
        String query = "SELECT b.*, p.first_name, p.last_name " +
                "FROM billing b " +
                "JOIN patients p ON b.patient_id = p.patient_id " +
                "WHERE b.patient_id = ? " +
                "ORDER BY b.bill_date DESC";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, patientId);

            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Billing bill = extractBillFromResultSet(rs);
                bills.add(bill);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return bills;
    }

    public List<Billing> getBillsByStatus(String status) {
        List<Billing> bills = new ArrayList<>();
        String query = "SELECT b.*, p.first_name, p.last_name " +
                "FROM billing b " +
                "JOIN patients p ON b.patient_id = p.patient_id " +
                "WHERE b.payment_status = ? " +
                "ORDER BY b.due_date";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, status);

            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Billing bill = extractBillFromResultSet(rs);
                bills.add(bill);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return bills;
    }

    public List<Billing> getBillsByDateRange(LocalDate startDate, LocalDate endDate) {
        List<Billing> bills = new ArrayList<>();
        String query = "SELECT b.*, p.first_name, p.last_name " +
                "FROM billing b " +
                "JOIN patients p ON b.patient_id = p.patient_id " +
                "WHERE b.bill_date BETWEEN ? AND ? " +
                "ORDER BY b.bill_date";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setDate(1, Date.valueOf(startDate));
            pstmt.setDate(2, Date.valueOf(endDate));

            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Billing bill = extractBillFromResultSet(rs);
                bills.add(bill);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return bills;
    }

    private Billing extractBillFromResultSet(ResultSet rs) throws SQLException {
        Billing bill = new Billing();
        bill.setBillId(rs.getInt("bill_id"));
        bill.setPatientId(rs.getInt("patient_id"));

        int appointmentId = rs.getInt("appointment_id");
        if (!rs.wasNull()) {
            bill.setAppointmentId(appointmentId);
        }

        bill.setTotalAmount(rs.getBigDecimal("total_amount"));
        bill.setPaidAmount(rs.getBigDecimal("paid_amount"));

        String statusStr = rs.getString("payment_status");
        if (statusStr != null) {
            bill.setPaymentStatus(PaymentStatus.valueOf(statusStr));
        }

        bill.setPaymentMethod(rs.getString("payment_method"));

        Date billDate = rs.getDate("bill_date");
        if (billDate != null) {
            bill.setBillDate(billDate.toLocalDate());
        }

        Date dueDate = rs.getDate("due_date");
        if (dueDate != null) {
            bill.setDueDate(dueDate.toLocalDate());
        }

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            bill.setCreatedAt(createdAt.toLocalDateTime());
        }

        // Set patient name
        String firstName = rs.getString("first_name");
        String lastName = rs.getString("last_name");
        bill.setPatientName(firstName + " " + lastName);

        return bill;
    }

    public BigDecimal getTotalRevenue() {
        String query = "SELECT SUM(paid_amount) FROM billing";

        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            if (rs.next()) {
                BigDecimal result = rs.getBigDecimal(1);
                return result != null ? result : BigDecimal.ZERO;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return BigDecimal.ZERO;
    }

    public BigDecimal getPendingAmount() {
        String query = "SELECT SUM(total_amount - paid_amount) FROM billing " +
                "WHERE payment_status != 'PAID'";

        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            if (rs.next()) {
                BigDecimal result = rs.getBigDecimal(1);
                return result != null ? result : BigDecimal.ZERO;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return BigDecimal.ZERO;
    }

    public int getTotalBills() {
        String query = "SELECT COUNT(*) FROM billing";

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