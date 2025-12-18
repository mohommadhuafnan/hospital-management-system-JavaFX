package com.example.hospital.services;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

public class ReportService {

    private final PatientService patientService;
    private final DoctorService doctorService;
    private final AppointmentService appointmentService;
    private final BillingService billingService;
    private final LabService labService;
    private final PharmacyService pharmacyService;

    public ReportService() {
        this.patientService = new PatientService();
        this.doctorService = new DoctorService();
        this.appointmentService = new AppointmentService();
        this.billingService = new BillingService();
        this.labService = new LabService();
        this.pharmacyService = new PharmacyService();
    }

    public Map<String, Object> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();

        stats.put("totalPatients", patientService.getTotalPatients());
        stats.put("totalDoctors", doctorService.getTotalDoctors());
        stats.put("totalAppointments", appointmentService.getTotalAppointments());
        stats.put("todayAppointments", appointmentService.getTodayAppointments());
        stats.put("totalRevenue", billingService.getTotalRevenue());
        stats.put("pendingAmount", billingService.getPendingAmount());
        stats.put("totalBills", billingService.getTotalBills());
        stats.put("pendingTests", labService.getPendingTestsCount());
        stats.put("completedTests", labService.getCompletedTestsCount());
        stats.put("totalMedicines", pharmacyService.getTotalMedicines());
        stats.put("lowStockCount", pharmacyService.getLowStockCount());
        stats.put("inventoryValue", pharmacyService.getTotalInventoryValue());

        return stats;
    }

    public Map<String, Object> getDailyReport(LocalDate date) {
        Map<String, Object> report = new HashMap<>();

        report.put("date", date);
        report.put("appointments", appointmentService.getAppointmentsByDate(date));

        // Get new patients for the specific date
        var newPatients = patientService.getPatientsByDateRange(date, date);
        report.put("newPatients", newPatients);

        // Calculate daily revenue
        var bills = billingService.getBillsByDateRange(date, date);
        double dailyRevenue = 0.0;
        if (bills != null) {
            dailyRevenue = bills.stream()
                    .mapToDouble(bill -> bill.getPaidAmount() != null ? bill.getPaidAmount().doubleValue() : 0.0)
                    .sum();
        }
        report.put("dailyRevenue", dailyRevenue);

        return report;
    }

    public Map<String, Object> getMonthlyReport(int year, int month) {
        Map<String, Object> report = new HashMap<>();

        LocalDate startDate = LocalDate.of(year, month, 1);
        LocalDate endDate = startDate.withDayOfMonth(startDate.lengthOfMonth());

        report.put("month", month);
        report.put("year", year);
        report.put("startDate", startDate);
        report.put("endDate", endDate);

        // Get appointments for the date range
        var appointments = getAppointmentsByDateRange(startDate, endDate);
        report.put("appointments", appointments);

        // Get new patients for the date range
        var newPatients = patientService.getPatientsByDateRange(startDate, endDate);
        report.put("newPatients", newPatients);

        // Get bills and calculate revenue
        var bills = billingService.getBillsByDateRange(startDate, endDate);
        double monthlyRevenue = 0.0;
        Map<String, Integer> paymentStats = new HashMap<>();

        if (bills != null) {
            monthlyRevenue = bills.stream()
                    .mapToDouble(bill -> bill.getPaidAmount() != null ? bill.getPaidAmount().doubleValue() : 0.0)
                    .sum();

            // Get payment status distribution
            for (var bill : bills) {
                if (bill.getPaymentStatus() != null) {
                    String status = bill.getPaymentStatus().name();
                    paymentStats.put(status, paymentStats.getOrDefault(status, 0) + 1);
                }
            }
        }

        report.put("monthlyRevenue", monthlyRevenue);
        report.put("paymentStats", paymentStats);

        return report;
    }

    public Map<String, Object> getFinancialReport(LocalDate startDate, LocalDate endDate) {
        Map<String, Object> report = new HashMap<>();

        report.put("startDate", startDate);
        report.put("endDate", endDate);

        var bills = billingService.getBillsByDateRange(startDate, endDate);

        double totalBilled = 0.0;
        double totalPaid = 0.0;
        double totalPending = 0.0;
        Map<String, Double> paymentMethodStats = new HashMap<>();

        if (bills != null) {
            totalBilled = bills.stream()
                    .mapToDouble(bill -> bill.getTotalAmount() != null ? bill.getTotalAmount().doubleValue() : 0.0)
                    .sum();

            totalPaid = bills.stream()
                    .mapToDouble(bill -> bill.getPaidAmount() != null ? bill.getPaidAmount().doubleValue() : 0.0)
                    .sum();

            totalPending = bills.stream()
                    .mapToDouble(bill -> bill.getBalanceAmount() != null ? bill.getBalanceAmount().doubleValue() : 0.0)
                    .sum();

            // Group by payment method
            for (var bill : bills) {
                if (bill.getPaymentMethod() != null) {
                    String method = bill.getPaymentMethod();
                    double amount = bill.getPaidAmount() != null ? bill.getPaidAmount().doubleValue() : 0.0;
                    paymentMethodStats.put(method, paymentMethodStats.getOrDefault(method, 0.0) + amount);
                }
            }
        }

        report.put("totalBilled", totalBilled);
        report.put("totalPaid", totalPaid);
        report.put("totalPending", totalPending);
        report.put("totalTransactions", bills != null ? bills.size() : 0);
        report.put("paymentMethodStats", paymentMethodStats);

        return report;
    }

    public Map<String, Object> getInventoryReport() {
        Map<String, Object> report = new HashMap<>();

        var allMedicines = pharmacyService.getAllMedicines();
        var lowStockMedicines = pharmacyService.getLowStockMedicines();
        var expiredMedicines = pharmacyService.getExpiredMedicines();

        report.put("allMedicines", allMedicines);
        report.put("lowStockMedicines", lowStockMedicines);
        report.put("expiredMedicines", expiredMedicines);
        report.put("totalValue", pharmacyService.getTotalInventoryValue());

        // Group by category
        Map<String, Integer> categoryCount = new HashMap<>();
        Map<String, Double> categoryValue = new HashMap<>();

        if (allMedicines != null) {
            for (var medicine : allMedicines) {
                String category = medicine.getCategory() != null ? medicine.getCategory() : "Uncategorized";
                categoryCount.put(category, categoryCount.getOrDefault(category, 0) + 1);

                double value = medicine.getTotalValue() != null ? medicine.getTotalValue().doubleValue() : 0.0;
                categoryValue.put(category, categoryValue.getOrDefault(category, 0.0) + value);
            }
        }

        report.put("categoryCount", categoryCount);
        report.put("categoryValue", categoryValue);

        return report;
    }

    public Map<String, Object> getDoctorPerformanceReport(int doctorId, LocalDate startDate, LocalDate endDate) {
        Map<String, Object> report = new HashMap<>();

        var doctor = doctorService.getDoctorById(doctorId);
        report.put("doctor", doctor);

        // FIXED LINE 137: Using the new method name
        var appointments = appointmentService.getAppointmentsByDoctorAndDateRange(doctorId, startDate, endDate);
        report.put("appointments", appointments);

        // Calculate statistics
        long totalAppointments = appointments.size();
        long completedAppointments = appointments.stream()
                .filter(a -> a.getStatus() != null && "COMPLETED".equals(a.getStatus().name()))
                .count();
        long cancelledAppointments = appointments.stream()
                .filter(a -> a.getStatus() != null && "CANCELLED".equals(a.getStatus().name()))
                .count();

        report.put("totalAppointments", totalAppointments);
        report.put("completedAppointments", completedAppointments);
        report.put("cancelledAppointments", cancelledAppointments);

        if (totalAppointments > 0) {
            double completionRate = (double) completedAppointments / totalAppointments * 100;
            double cancellationRate = (double) cancelledAppointments / totalAppointments * 100;
            report.put("completionRate", completionRate);
            report.put("cancellationRate", cancellationRate);
        } else {
            report.put("completionRate", 0.0);
            report.put("cancellationRate", 0.0);
        }

        return report;
    }

    public Map<String, Object> getPatientVisitReport(int patientId) {
        Map<String, Object> report = new HashMap<>();

        var patient = patientService.getPatientById(patientId);
        report.put("patient", patient);

        var appointments = appointmentService.getAppointmentsByPatient(patientId);
        var labTests = labService.getLabTestsByPatient(patientId);
        var bills = billingService.getBillsByPatient(patientId);

        report.put("appointments", appointments);
        report.put("labTests", labTests);
        report.put("bills", bills);

        // Calculate totals
        double totalBilled = 0.0;
        double totalPaid = 0.0;

        if (bills != null) {
            totalBilled = bills.stream()
                    .mapToDouble(bill -> bill.getTotalAmount() != null ? bill.getTotalAmount().doubleValue() : 0.0)
                    .sum();

            totalPaid = bills.stream()
                    .mapToDouble(bill -> bill.getPaidAmount() != null ? bill.getPaidAmount().doubleValue() : 0.0)
                    .sum();
        }

        report.put("totalVisits", appointments != null ? appointments.size() : 0);
        report.put("totalBilled", totalBilled);
        report.put("totalPaid", totalPaid);
        report.put("balance", totalBilled - totalPaid);

        return report;
    }

    // Helper method to get appointments by date range
    private Object getAppointmentsByDateRange(LocalDate startDate, LocalDate endDate) {
        // Try to use the AppointmentService method if it exists
        try {
            // Method 1: If the method exists and returns List<Appointment>
            var result = appointmentService.getAppointmentsByDateRange(startDate, endDate);
            if (result instanceof java.util.List) {
                return result;
            }
        } catch (Exception e) {
            // Method not found or error occurred
        }

        // Method 2: Fallback - manually filter appointments
        var allAppointments = appointmentService.getAllAppointments();
        if (allAppointments != null) {
            return allAppointments.stream()
                    .filter(appointment ->
                            (appointment.getAppointmentDate() != null) &&
                                    !appointment.getAppointmentDate().isBefore(startDate) &&
                                    !appointment.getAppointmentDate().isAfter(endDate))
                    .toList();
        }

        return java.util.Collections.emptyList();
    }
}