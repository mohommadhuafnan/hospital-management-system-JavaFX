package com.example.hospital.controllers;

import com.example.hospital.models.Billing;
import com.example.hospital.models.Patient;
import com.example.hospital.enums.PaymentStatus;
import com.example.hospital.services.BillingService;
import com.example.hospital.services.PatientService;
import com.example.hospital.utils.AlertUtils;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class BillingController {

    @FXML private TableView<Billing> billsTable;
    @FXML private TableColumn<Billing, Integer> idColumn;
    @FXML private TableColumn<Billing, String> patientColumn;
    @FXML private TableColumn<Billing, BigDecimal> totalColumn;
    @FXML private TableColumn<Billing, BigDecimal> paidColumn;
    @FXML private TableColumn<Billing, BigDecimal> balanceColumn;
    @FXML private TableColumn<Billing, String> dateColumn;
    @FXML private TableColumn<Billing, String> statusColumn;

    @FXML private ComboBox<String> statusFilterCombo;
    @FXML private DatePicker fromDatePicker;
    @FXML private DatePicker toDatePicker;
    @FXML private Button filterButton;
    @FXML private Button clearFilterButton;

    @FXML private ComboBox<String> patientCombo;
    @FXML private TextField totalAmountField;
    @FXML private TextField paidAmountField;
    @FXML private ComboBox<PaymentStatus> statusCombo;
    @FXML private ComboBox<String> paymentMethodCombo;
    @FXML private DatePicker billDatePicker;
    @FXML private DatePicker dueDatePicker;

    @FXML private Button createButton;
    @FXML private Button updatePaymentButton;
    @FXML private Button deleteButton;
    @FXML private Button clearFormButton;
    @FXML private Button printInvoiceButton;

    private final BillingService billingService = new BillingService();
    private final PatientService patientService = new PatientService();

    private final ObservableList<Billing> billsList = FXCollections.observableArrayList();
    private Billing selectedBill = null;

    // Store patient ID mapping for combo box
    private ObservableList<String> patientNames = FXCollections.observableArrayList();
    private ObservableList<Integer> patientIds = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        setupTable();
        setupForm();
        loadBills();
        loadFilters();

        // Set up table selection listener
        billsTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSelection, newSelection) -> {
                    if (newSelection != null) {
                        selectedBill = newSelection;
                        loadBillToForm(newSelection);
                    }
                }
        );
    }

    private void setupTable() {
        // Set up cell value factories - FIXED VERSION
        idColumn.setCellValueFactory(cellData ->
                new SimpleObjectProperty<>(cellData.getValue().getBillId()));

        patientColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getPatientName()));

        totalColumn.setCellValueFactory(cellData ->
                new SimpleObjectProperty<>(cellData.getValue().getTotalAmount()));

        paidColumn.setCellValueFactory(cellData ->
                new SimpleObjectProperty<>(cellData.getValue().getPaidAmount()));

        balanceColumn.setCellValueFactory(cellData ->
                new SimpleObjectProperty<>(cellData.getValue().getBalanceAmount()));

        dateColumn.setCellValueFactory(cellData -> {
            LocalDate billDate = cellData.getValue().getBillDate();
            String formattedDate = (billDate != null) ?
                    billDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")) : "";
            return new SimpleStringProperty(formattedDate);
        });

        statusColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getPaymentStatus().toString()));

        billsTable.setItems(billsList);
    }

    private void setupForm() {
        // Load patients with names only
        loadPatients();

        // Setup payment status combo
        statusCombo.setItems(FXCollections.observableArrayList(PaymentStatus.values()));
        statusCombo.getSelectionModel().select(0);

        // Setup payment method combo
        paymentMethodCombo.setItems(FXCollections.observableArrayList(
                "Cash", "Credit Card", "Debit Card", "Insurance", "Bank Transfer", "Online Payment"
        ));
        paymentMethodCombo.getSelectionModel().select(0);

        // Set default dates
        billDatePicker.setValue(LocalDate.now());
        dueDatePicker.setValue(LocalDate.now().plusDays(30));

        // Set default paid amount
        paidAmountField.setText("0.00");

        // Disable buttons initially
        updatePaymentButton.setDisable(true);
        deleteButton.setDisable(true);
        printInvoiceButton.setDisable(true);
    }

    private void loadFilters() {
        statusFilterCombo.setItems(FXCollections.observableArrayList(
                "ALL", "PENDING", "PARTIAL", "PAID", "OVERDUE"
        ));
        statusFilterCombo.getSelectionModel().select(0);

        fromDatePicker.setValue(LocalDate.now().minusMonths(1));
        toDatePicker.setValue(LocalDate.now());
    }

    private void loadBills() {
        billsList.clear();
        List<Billing> bills = billingService.getAllBills();
        billsList.addAll(bills);
        System.out.println("Loaded " + bills.size() + " bills");
    }

    private void loadPatients() {
        patientNames.clear();
        patientIds.clear();

        List<Patient> patients = patientService.getAllPatients();

        for (Patient patient : patients) {
            String patientName = patient.getFirstName() + " " + patient.getLastName() +
                    " (ID: " + patient.getPatientId() + ")";
            patientNames.add(patientName);
            patientIds.add(patient.getPatientId());
        }

        patientCombo.setItems(patientNames);
        if (!patientNames.isEmpty()) {
            patientCombo.getSelectionModel().select(0);
        }
    }

    private void loadBillToForm(Billing bill) {
        // Find and select the patient in combo
        for (int i = 0; i < patientIds.size(); i++) {
            if (patientIds.get(i) == bill.getPatientId()) {
                patientCombo.getSelectionModel().select(i);
                break;
            }
        }

        totalAmountField.setText(bill.getTotalAmount().toString());
        paidAmountField.setText(bill.getPaidAmount().toString());
        statusCombo.setValue(bill.getPaymentStatus());
        paymentMethodCombo.setValue(bill.getPaymentMethod());
        billDatePicker.setValue(bill.getBillDate());
        dueDatePicker.setValue(bill.getDueDate());

        // Enable appropriate buttons
        updatePaymentButton.setDisable(false);
        deleteButton.setDisable(false);
        printInvoiceButton.setDisable(false);
        createButton.setDisable(true);
    }

    @FXML
    private void handleFilter() {
        LocalDate fromDate = fromDatePicker.getValue();
        LocalDate toDate = toDatePicker.getValue();
        String status = statusFilterCombo.getValue();

        billsList.clear();

        if (fromDate == null || toDate == null) {
            AlertUtils.showError("Filter Error", "Please select both from and to dates");
            return;
        }

        if ("ALL".equals(status)) {
            List<Billing> bills = billingService.getBillsByDateRange(fromDate, toDate);
            billsList.addAll(bills);
        } else {
            List<Billing> bills = billingService.getBillsByStatus(status);
            // Filter by date range
            bills.stream()
                    .filter(bill -> !bill.getBillDate().isBefore(fromDate) &&
                            !bill.getBillDate().isAfter(toDate))
                    .forEach(billsList::add);
        }

        System.out.println("Filtered bills: " + billsList.size());
    }

    @FXML
    private void handleClearFilter() {
        fromDatePicker.setValue(LocalDate.now().minusMonths(1));
        toDatePicker.setValue(LocalDate.now());
        statusFilterCombo.getSelectionModel().select(0);
        loadBills();
    }

    @FXML
    private void handleCreateBill() {
        if (!validateForm()) {
            return;
        }

        Billing bill = createBillFromForm();

        if (billingService.createBill(bill)) {
            loadBills();
            clearForm();
            billsTable.getSelectionModel().clearSelection();
        }
    }

    @FXML
    private void handleUpdatePayment() {
        if (selectedBill == null) {
            AlertUtils.showError("Selection Error", "Please select a bill to update payment");
            return;
        }

        try {
            BigDecimal amountPaid = new BigDecimal(paidAmountField.getText().trim());
            String paymentMethod = paymentMethodCombo.getValue();

            if (amountPaid.compareTo(BigDecimal.ZERO) < 0) {
                AlertUtils.showError("Validation Error", "Payment amount cannot be negative");
                return;
            }

            if (amountPaid.compareTo(selectedBill.getTotalAmount()) > 0) {
                AlertUtils.showError("Validation Error", "Payment amount cannot exceed total amount");
                return;
            }

            if (billingService.updatePayment(selectedBill.getBillId(), amountPaid, paymentMethod)) {
                loadBills();
                clearForm();
                selectedBill = null;
                updatePaymentButton.setDisable(true);
                deleteButton.setDisable(true);
                printInvoiceButton.setDisable(true);
                createButton.setDisable(false);
            }
        } catch (NumberFormatException e) {
            AlertUtils.showError("Validation Error", "Please enter a valid payment amount");
        }
    }

    @FXML
    private void handleDeleteBill() {
        if (selectedBill == null) {
            AlertUtils.showError("Selection Error", "Please select a bill to delete");
            return;
        }

        if (AlertUtils.showConfirmation("Delete Bill",
                "Are you sure you want to delete bill #" + selectedBill.getBillId() + "?")) {

            if (billingService.deleteBill(selectedBill.getBillId())) {
                loadBills();
                clearForm();
                selectedBill = null;
                updatePaymentButton.setDisable(true);
                deleteButton.setDisable(true);
                printInvoiceButton.setDisable(true);
                createButton.setDisable(false);
            }
        }
    }

    @FXML
    private void handleClearForm() {
        clearForm();
        billsTable.getSelectionModel().clearSelection();
        selectedBill = null;
        updatePaymentButton.setDisable(true);
        deleteButton.setDisable(true);
        printInvoiceButton.setDisable(true);
        createButton.setDisable(false);
    }

    @FXML
    private void handlePrintInvoice() {
        if (selectedBill != null) {
            // Implement invoice printing logic
            AlertUtils.showInfo("Print Invoice",
                    "Printing invoice for Bill #" + selectedBill.getBillId() + "\n" +
                            "Patient: " + selectedBill.getPatientName() + "\n" +
                            "Total Amount: $" + selectedBill.getTotalAmount() + "\n" +
                            "Paid Amount: $" + selectedBill.getPaidAmount() + "\n" +
                            "Balance: $" + selectedBill.getBalanceAmount());
        } else {
            AlertUtils.showError("Selection Error", "Please select a bill to print invoice");
        }
    }

    private Billing createBillFromForm() {
        Billing bill = new Billing();

        int selectedIndex = patientCombo.getSelectionModel().getSelectedIndex();
        if (selectedIndex >= 0 && selectedIndex < patientIds.size()) {
            bill.setPatientId(patientIds.get(selectedIndex));
        }

        try {
            bill.setTotalAmount(new BigDecimal(totalAmountField.getText().trim()));
        } catch (NumberFormatException e) {
            bill.setTotalAmount(BigDecimal.ZERO);
        }

        try {
            bill.setPaidAmount(new BigDecimal(paidAmountField.getText().trim()));
        } catch (NumberFormatException e) {
            bill.setPaidAmount(BigDecimal.ZERO);
        }

        bill.setPaymentStatus(statusCombo.getValue());
        bill.setPaymentMethod(paymentMethodCombo.getValue());
        bill.setBillDate(billDatePicker.getValue());
        bill.setDueDate(dueDatePicker.getValue());

        return bill;
    }

    private boolean validateForm() {
        if (patientCombo.getSelectionModel().isEmpty()) {
            AlertUtils.showError("Validation Error", "Please select a patient");
            return false;
        }

        try {
            BigDecimal totalAmount = new BigDecimal(totalAmountField.getText().trim());
            if (totalAmount.compareTo(BigDecimal.ZERO) <= 0) {
                AlertUtils.showError("Validation Error", "Total amount must be greater than 0");
                totalAmountField.requestFocus();
                return false;
            }
        } catch (NumberFormatException e) {
            AlertUtils.showError("Validation Error", "Please enter a valid total amount");
            totalAmountField.requestFocus();
            return false;
        }

        if (billDatePicker.getValue() == null) {
            AlertUtils.showError("Validation Error", "Please select bill date");
            return false;
        }

        if (dueDatePicker.getValue() == null) {
            AlertUtils.showError("Validation Error", "Please select due date");
            return false;
        }

        return true;
    }

    private void clearForm() {
        if (!patientCombo.getItems().isEmpty()) {
            patientCombo.getSelectionModel().select(0);
        }

        totalAmountField.clear();
        paidAmountField.setText("0.00");
        statusCombo.getSelectionModel().select(0);
        paymentMethodCombo.getSelectionModel().select(0);
        billDatePicker.setValue(LocalDate.now());
        dueDatePicker.setValue(LocalDate.now().plusDays(30));
    }

    @FXML
    private void calculateBalance() {
        try {
            BigDecimal total = new BigDecimal(totalAmountField.getText().trim());
            BigDecimal paid = new BigDecimal(paidAmountField.getText().trim());
            BigDecimal balance = total.subtract(paid);

            // Update the balance in real-time (optional)
            AlertUtils.showInfo("Balance Calculation",
                    "Total: $" + total + "\n" +
                            "Paid: $" + paid + "\n" +
                            "Balance: $" + balance);
        } catch (NumberFormatException e) {
            AlertUtils.showError("Calculation Error", "Please enter valid amounts");
        }
    }

    @FXML
    private void refreshData() {
        loadBills();
        loadPatients();
        AlertUtils.showInfo("Refresh", "Billing data refreshed successfully!");
    }
}