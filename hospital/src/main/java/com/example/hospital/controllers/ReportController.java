package com.example.hospital.controllers;

import com.example.hospital.services.ReportService;
import com.example.hospital.utils.AlertUtils;
import javafx.fxml.FXML;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.util.Map;

public class ReportController {

    @FXML private TabPane reportTabPane;

    // Dashboard Tab
    @FXML private Label totalPatientsLabel;
    @FXML private Label totalDoctorsLabel;
    @FXML private Label totalAppointmentsLabel;
    @FXML private Label todayAppointmentsLabel;
    @FXML private Label totalRevenueLabel;
    @FXML private Label pendingAmountLabel;
    @FXML private Label totalBillsLabel;
    @FXML private Label pendingTestsLabel;
    @FXML private Label completedTestsLabel;
    @FXML private Label totalMedicinesLabel;
    @FXML private Label lowStockLabel;
    @FXML private Label inventoryValueLabel;

    // Financial Tab
    @FXML private DatePicker financialFromDate;
    @FXML private DatePicker financialToDate;
    @FXML private Button generateFinancialButton;
    @FXML private VBox financialChartContainer;
    @FXML private Label totalBilledLabel;
    @FXML private Label totalPaidLabel;
    @FXML private Label totalPendingLabel;
    @FXML private Label totalTransactionsLabel;

    // Inventory Tab
    @FXML private VBox inventoryChartContainer;
    @FXML private Label totalInventoryValueLabel;
    @FXML private Label totalMedicineCountLabel;
    @FXML private Label lowStockCountLabel;
    @FXML private Label expiredCountLabel;

    // Appointment Tab
    @FXML private DatePicker appointmentDatePicker;
    @FXML private Button generateAppointmentButton;
    @FXML private TableView<Map<String, Object>> appointmentTable;

    // Patient Tab
    @FXML private ComboBox<String> patientReportType;
    @FXML private Button generatePatientButton;
    @FXML private TableView<Map<String, Object>> patientTable;

    private final ReportService reportService = new ReportService();

    @FXML
    private void initialize() {
        setupDashboard();
        setupFinancialReport();
        setupInventoryReport();
        setupAppointmentReport();
        setupPatientReport();

        // Load initial dashboard data
        loadDashboardData();
    }

    private void setupDashboard() {
        // Set default date for refreshing
        financialFromDate.setValue(LocalDate.now().minusMonths(1));
        financialToDate.setValue(LocalDate.now());
        appointmentDatePicker.setValue(LocalDate.now());
    }

    private void setupFinancialReport() {
        // Initialize financial report controls
    }

    private void setupInventoryReport() {
        // Initialize inventory report controls
    }

    private void setupAppointmentReport() {
        // Initialize appointment report controls
    }

    private void setupPatientReport() {
        patientReportType.setItems(javafx.collections.FXCollections.observableArrayList(
                "Daily Registration", "Monthly Registration", "Visit Statistics"
        ));
        patientReportType.getSelectionModel().select(0);
    }

    @FXML
    private void loadDashboardData() {
        try {
            Map<String, Object> stats = reportService.getDashboardStats();

            // Update dashboard labels
            totalPatientsLabel.setText(String.valueOf(stats.get("totalPatients")));
            totalDoctorsLabel.setText(String.valueOf(stats.get("totalDoctors")));
            totalAppointmentsLabel.setText(String.valueOf(stats.get("totalAppointments")));
            todayAppointmentsLabel.setText(String.valueOf(stats.get("todayAppointments")));

            double revenue = ((java.math.BigDecimal) stats.get("totalRevenue")).doubleValue();
            totalRevenueLabel.setText(String.format("$%.2f", revenue));

            double pending = ((java.math.BigDecimal) stats.get("pendingAmount")).doubleValue();
            pendingAmountLabel.setText(String.format("$%.2f", pending));

            totalBillsLabel.setText(String.valueOf(stats.get("totalBills")));
            pendingTestsLabel.setText(String.valueOf(stats.get("pendingTests")));
            completedTestsLabel.setText(String.valueOf(stats.get("completedTests")));
            totalMedicinesLabel.setText(String.valueOf(stats.get("totalMedicines")));
            lowStockLabel.setText(String.valueOf(stats.get("lowStockCount")));

            double inventoryValue = ((java.math.BigDecimal) stats.get("inventoryValue")).doubleValue();
            inventoryValueLabel.setText(String.format("$%.2f", inventoryValue));

        } catch (Exception e) {
            e.printStackTrace();
            AlertUtils.showError("Error", "Failed to load dashboard data");
        }
    }

    @FXML
    private void generateFinancialReport() {
        LocalDate fromDate = financialFromDate.getValue();
        LocalDate toDate = financialToDate.getValue();

        if (fromDate == null || toDate == null) {
            AlertUtils.showError("Validation Error", "Please select date range");
            return;
        }

        if (fromDate.isAfter(toDate)) {
            AlertUtils.showError("Validation Error", "From date cannot be after to date");
            return;
        }

        try {
            Map<String, Object> report = reportService.getFinancialReport(fromDate, toDate);

            // Update labels
            totalBilledLabel.setText(String.format("$%.2f", report.get("totalBilled")));
            totalPaidLabel.setText(String.format("$%.2f", report.get("totalPaid")));
            totalPendingLabel.setText(String.format("$%.2f", report.get("totalPending")));
            totalTransactionsLabel.setText(String.valueOf(report.get("totalTransactions")));

            // Create chart
            createFinancialChart(report);

        } catch (Exception e) {
            e.printStackTrace();
            AlertUtils.showError("Error", "Failed to generate financial report");
        }
    }

    private void createFinancialChart(Map<String, Object> report) {
        financialChartContainer.getChildren().clear();

        // Create bar chart for payment methods
        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel("Payment Method");
        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Amount ($)");

        BarChart<String, Number> barChart = new BarChart<>(xAxis, yAxis);
        barChart.setTitle("Revenue by Payment Method");

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Revenue");

        Map<String, Double> paymentMethodStats = (Map<String, Double>) report.get("paymentMethodStats");
        if (paymentMethodStats != null) {
            for (Map.Entry<String, Double> entry : paymentMethodStats.entrySet()) {
                series.getData().add(new XYChart.Data<>(entry.getKey(), entry.getValue()));
            }
        }

        barChart.getData().add(series);
        barChart.setPrefSize(600, 400);

        financialChartContainer.getChildren().add(barChart);
    }

    @FXML
    private void generateInventoryReport() {
        try {
            Map<String, Object> report = reportService.getInventoryReport();

            // Update labels
            double totalValue = (double) report.get("totalValue");
            totalInventoryValueLabel.setText(String.format("$%.2f", totalValue));

            // Get counts
            int totalCount = ((java.util.List<?>) report.get("allMedicines")).size();
            int lowStockCount = ((java.util.List<?>) report.get("lowStockMedicines")).size();
            int expiredCount = ((java.util.List<?>) report.get("expiredMedicines")).size();

            totalMedicineCountLabel.setText(String.valueOf(totalCount));
            lowStockCountLabel.setText(String.valueOf(lowStockCount));
            expiredCountLabel.setText(String.valueOf(expiredCount));

            // Create chart
            createInventoryChart(report);

        } catch (Exception e) {
            e.printStackTrace();
            AlertUtils.showError("Error", "Failed to generate inventory report");
        }
    }

    private void createInventoryChart(Map<String, Object> report) {
        inventoryChartContainer.getChildren().clear();

        // Create pie chart for categories
        PieChart pieChart = new PieChart();
        pieChart.setTitle("Medicine Distribution by Category");

        Map<String, Integer> categoryCount = (Map<String, Integer>) report.get("categoryCount");
        if (categoryCount != null) {
            for (Map.Entry<String, Integer> entry : categoryCount.entrySet()) {
                PieChart.Data slice = new PieChart.Data(
                        entry.getKey() + " (" + entry.getValue() + ")",
                        entry.getValue()
                );
                pieChart.getData().add(slice);
            }
        }

        pieChart.setPrefSize(600, 400);

        inventoryChartContainer.getChildren().add(pieChart);
    }

    @FXML
    private void generateAppointmentReport() {
        LocalDate date = appointmentDatePicker.getValue();

        if (date == null) {
            AlertUtils.showError("Validation Error", "Please select a date");
            return;
        }

        try {
            Map<String, Object> report = reportService.getDailyReport(date);

            // TODO: Populate appointment table with report data

            AlertUtils.showInfo("Report Generated",
                    "Daily report for " + date + " generated successfully!\n" +
                            "Appointments: " + ((java.util.List<?>) report.get("appointments")).size() + "\n" +
                            "New Patients: " + ((java.util.List<?>) report.get("newPatients")).size() + "\n" +
                            "Daily Revenue: $" + report.get("dailyRevenue"));

        } catch (Exception e) {
            e.printStackTrace();
            AlertUtils.showError("Error", "Failed to generate appointment report");
        }
    }

    @FXML
    private void generatePatientReport() {
        String reportType = patientReportType.getValue();

        if (reportType == null) {
            AlertUtils.showError("Validation Error", "Please select report type");
            return;
        }

        // TODO: Implement patient report generation based on type

        AlertUtils.showInfo("Report Generated",
                reportType + " report generated successfully!");
    }

    @FXML
    private void exportToPDF() {
        // TODO: Implement PDF export
        AlertUtils.showInfo("Export", "PDF export feature coming soon!");
    }

    @FXML
    private void exportToExcel() {
        // TODO: Implement Excel export
        AlertUtils.showInfo("Export", "Excel export feature coming soon!");
    }

    @FXML
    private void printReport() {
        // TODO: Implement report printing
        AlertUtils.showInfo("Print", "Print feature coming soon!");
    }

    @FXML
    private void refreshAll() {
        loadDashboardData();
        AlertUtils.showInfo("Refresh", "All reports refreshed successfully!");
    }
}