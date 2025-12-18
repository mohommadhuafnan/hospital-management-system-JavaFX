package com.example.hospital.services;

import com.example.hospital.config.DatabaseConfig;
import com.example.hospital.models.Medicine;
import com.example.hospital.utils.AlertUtils;

import java.sql.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PharmacyService {

    public boolean addMedicine(Medicine medicine) {
        String query = "INSERT INTO medicines (medicine_name, generic_name, category, " +
                "manufacturer, quantity, unit_price, expiry_date, reorder_level) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, medicine.getMedicineName());
            pstmt.setString(2, medicine.getGenericName());
            pstmt.setString(3, medicine.getCategory());
            pstmt.setString(4, medicine.getManufacturer());
            pstmt.setInt(5, medicine.getQuantity());
            pstmt.setBigDecimal(6, medicine.getUnitPrice());

            if (medicine.getExpiryDate() != null) {
                pstmt.setDate(7, Date.valueOf(medicine.getExpiryDate()));
            } else {
                pstmt.setNull(7, Types.DATE);
            }

            pstmt.setInt(8, medicine.getReorderLevel());

            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    medicine.setMedicineId(rs.getInt(1));
                }
                AlertUtils.showInfo("Success", "Medicine added successfully!");
                return true;
            }

        } catch (SQLException e) {
            e.printStackTrace();
            AlertUtils.showError("Database Error", "Error adding medicine: " + e.getMessage());
        }

        return false;
    }

    public boolean updateMedicine(Medicine medicine) {
        String query = "UPDATE medicines SET medicine_name = ?, generic_name = ?, " +
                "category = ?, manufacturer = ?, quantity = ?, unit_price = ?, " +
                "expiry_date = ?, reorder_level = ? WHERE medicine_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, medicine.getMedicineName());
            pstmt.setString(2, medicine.getGenericName());
            pstmt.setString(3, medicine.getCategory());
            pstmt.setString(4, medicine.getManufacturer());
            pstmt.setInt(5, medicine.getQuantity());
            pstmt.setBigDecimal(6, medicine.getUnitPrice());

            if (medicine.getExpiryDate() != null) {
                pstmt.setDate(7, Date.valueOf(medicine.getExpiryDate()));
            } else {
                pstmt.setNull(7, Types.DATE);
            }

            pstmt.setInt(8, medicine.getReorderLevel());
            pstmt.setInt(9, medicine.getMedicineId());

            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                AlertUtils.showInfo("Success", "Medicine updated successfully!");
                return true;
            }

        } catch (SQLException e) {
            e.printStackTrace();
            AlertUtils.showError("Database Error", "Error updating medicine: " + e.getMessage());
        }

        return false;
    }

    public boolean deleteMedicine(int medicineId) {
        String query = "DELETE FROM medicines WHERE medicine_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, medicineId);

            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                AlertUtils.showInfo("Success", "Medicine deleted successfully!");
                return true;
            }

        } catch (SQLException e) {
            e.printStackTrace();
            AlertUtils.showError("Database Error", "Error deleting medicine: " + e.getMessage());
        }

        return false;
    }

    public boolean updateStock(int medicineId, int quantityChange) {
        String query = "UPDATE medicines SET quantity = quantity + ? WHERE medicine_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, quantityChange);
            pstmt.setInt(2, medicineId);

            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                AlertUtils.showInfo("Success", "Stock updated successfully!");
                return true;
            }

        } catch (SQLException e) {
            e.printStackTrace();
            AlertUtils.showError("Database Error", "Error updating stock: " + e.getMessage());
        }

        return false;
    }

    public List<Medicine> getAllMedicines() {
        List<Medicine> medicines = new ArrayList<>();
        String query = "SELECT * FROM medicines ORDER BY medicine_name";

        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                Medicine medicine = extractMedicineFromResultSet(rs);
                medicines.add(medicine);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return medicines;
    }

    public Medicine getMedicineById(int medicineId) {
        String query = "SELECT * FROM medicines WHERE medicine_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, medicineId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return extractMedicineFromResultSet(rs);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public List<Medicine> searchMedicines(String searchTerm) {
        List<Medicine> medicines = new ArrayList<>();
        String query = "SELECT * FROM medicines WHERE " +
                "medicine_name LIKE ? OR " +
                "generic_name LIKE ? OR " +
                "category LIKE ? OR " +
                "manufacturer LIKE ? " +
                "ORDER BY medicine_name";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            String likeTerm = "%" + searchTerm + "%";
            pstmt.setString(1, likeTerm);
            pstmt.setString(2, likeTerm);
            pstmt.setString(3, likeTerm);
            pstmt.setString(4, likeTerm);

            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Medicine medicine = extractMedicineFromResultSet(rs);
                medicines.add(medicine);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return medicines;
    }

    private Medicine extractMedicineFromResultSet(ResultSet rs) throws SQLException {
        Medicine medicine = new Medicine();
        medicine.setMedicineId(rs.getInt("medicine_id"));
        medicine.setMedicineName(rs.getString("medicine_name"));
        medicine.setGenericName(rs.getString("generic_name"));
        medicine.setCategory(rs.getString("category"));
        medicine.setManufacturer(rs.getString("manufacturer"));
        medicine.setQuantity(rs.getInt("quantity"));
        medicine.setUnitPrice(rs.getBigDecimal("unit_price"));

        Date expiryDate = rs.getDate("expiry_date");
        if (expiryDate != null) {
            medicine.setExpiryDate(expiryDate.toLocalDate());
        }

        medicine.setReorderLevel(rs.getInt("reorder_level"));

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            medicine.setCreatedAt(createdAt.toLocalDateTime());
        }

        return medicine;
    }

    public List<Medicine> getLowStockMedicines() {
        List<Medicine> medicines = new ArrayList<>();
        String query = "SELECT * FROM medicines WHERE quantity <= reorder_level ORDER BY quantity";

        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                Medicine medicine = extractMedicineFromResultSet(rs);
                medicines.add(medicine);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return medicines;
    }

    public List<Medicine> getExpiredMedicines() {
        List<Medicine> medicines = new ArrayList<>();
        String query = "SELECT * FROM medicines WHERE expiry_date < CURDATE() ORDER BY expiry_date";

        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                Medicine medicine = extractMedicineFromResultSet(rs);
                medicines.add(medicine);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return medicines;
    }

    public List<String> getAllCategories() {
        List<String> categories = new ArrayList<>();
        String query = "SELECT DISTINCT category FROM medicines WHERE category IS NOT NULL " +
                "ORDER BY category";

        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                categories.add(rs.getString("category"));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return categories;
    }

    public BigDecimal getTotalInventoryValue() {
        String query = "SELECT SUM(quantity * unit_price) FROM medicines";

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

    public int getTotalMedicines() {
        String query = "SELECT COUNT(*) FROM medicines";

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

    public int getLowStockCount() {
        String query = "SELECT COUNT(*) FROM medicines WHERE quantity <= reorder_level";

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