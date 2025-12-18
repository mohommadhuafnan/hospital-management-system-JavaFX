package com.example.hospital.controllers;

import com.example.hospital.models.Medicine;
import com.example.hospital.services.PharmacyService;
import com.example.hospital.utils.AlertUtils;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.util.Callback;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class PharmacyController {

    @FXML private TableView<Medicine> medicinesTable;

    // Table columns
    @FXML private TableColumn<Medicine, Integer> idColumn;
    @FXML private TableColumn<Medicine, String> nameColumn;
    @FXML private TableColumn<Medicine, String> genericNameColumn;
    @FXML private TableColumn<Medicine, String> categoryColumn;
    @FXML private TableColumn<Medicine, Integer> quantityColumn;
    @FXML private TableColumn<Medicine, BigDecimal> priceColumn;
    @FXML private TableColumn<Medicine, String> expiryColumn;

    // Search components
    @FXML private TextField searchField;
    @FXML private ComboBox<String> categoryFilterCombo;
    @FXML private Button searchButton;
    @FXML private Button clearButton;
    @FXML private Button lowStockButton;
    @FXML private Button expiredButton;

    // Form components
    @FXML private TextField medicineNameField;
    @FXML private TextField genericNameField;
    @FXML private TextField categoryField;
    @FXML private TextField manufacturerField;
    @FXML private TextField quantityField;
    @FXML private TextField unitPriceField;
    @FXML private DatePicker expiryDatePicker;
    @FXML private TextField reorderLevelField;

    // Action buttons
    @FXML private Button addButton;
    @FXML private Button updateButton;
    @FXML private Button deleteButton;
    @FXML private Button clearFormButton;
    @FXML private Button restockButton;

    private final PharmacyService pharmacyService = new PharmacyService();
    private final ObservableList<Medicine> medicinesList = FXCollections.observableArrayList();
    private Medicine selectedMedicine = null;

    // For date formatting
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    @FXML
    public void initialize() {
        try {
            System.out.println("Initializing PharmacyController...");
            setupTable();
            setupForm();
            loadMedicines();
            loadFilters();
            setupListeners();
            System.out.println("PharmacyController initialized successfully");
        } catch (Exception e) {
            System.err.println("Error initializing PharmacyController: " + e.getMessage());
            e.printStackTrace();
            AlertUtils.showError("Initialization Error", "Failed to initialize pharmacy system: " + e.getMessage());
        }
    }

    private void setupTable() {
        try {
            System.out.println("Setting up table...");

            // Clear any existing cell value factories
            idColumn.setCellValueFactory(null);
            nameColumn.setCellValueFactory(null);
            genericNameColumn.setCellValueFactory(null);
            categoryColumn.setCellValueFactory(null);
            quantityColumn.setCellValueFactory(null);
            priceColumn.setCellValueFactory(null);
            expiryColumn.setCellValueFactory(null);

            // Set up cell value factories using lambda expressions
            idColumn.setCellValueFactory(cellData -> {
                Medicine medicine = cellData.getValue();
                return new SimpleObjectProperty<>(medicine != null ? medicine.getMedicineId() : 0);
            });

            nameColumn.setCellValueFactory(cellData -> {
                Medicine medicine = cellData.getValue();
                return new SimpleStringProperty(medicine != null ?
                        (medicine.getMedicineName() != null ? medicine.getMedicineName() : "") : "");
            });

            genericNameColumn.setCellValueFactory(cellData -> {
                Medicine medicine = cellData.getValue();
                return new SimpleStringProperty(medicine != null ?
                        (medicine.getGenericName() != null ? medicine.getGenericName() : "") : "");
            });

            categoryColumn.setCellValueFactory(cellData -> {
                Medicine medicine = cellData.getValue();
                return new SimpleStringProperty(medicine != null ?
                        (medicine.getCategory() != null ? medicine.getCategory() : "") : "");
            });

            quantityColumn.setCellValueFactory(cellData -> {
                Medicine medicine = cellData.getValue();
                return new SimpleObjectProperty<>(medicine != null ? medicine.getQuantity() : 0);
            });

            priceColumn.setCellValueFactory(cellData -> {
                Medicine medicine = cellData.getValue();
                return new SimpleObjectProperty<>(medicine != null ? medicine.getUnitPrice() : BigDecimal.ZERO);
            });

            expiryColumn.setCellValueFactory(cellData -> {
                Medicine medicine = cellData.getValue();
                if (medicine != null && medicine.getExpiryDate() != null) {
                    return new SimpleStringProperty(medicine.getExpiryDate().format(DATE_FORMATTER));
                }
                return new SimpleStringProperty("");
            });

            // Custom cell factory for price column to format as currency
            priceColumn.setCellFactory(column -> new TableCell<Medicine, BigDecimal>() {
                @Override
                protected void updateItem(BigDecimal price, boolean empty) {
                    super.updateItem(price, empty);
                    if (empty || price == null) {
                        setText(null);
                    } else {
                        setText(String.format("$%.2f", price));
                    }
                }
            });

            // Custom cell factory for quantity column to highlight low stock
            quantityColumn.setCellFactory(column -> new TableCell<Medicine, Integer>() {
                @Override
                protected void updateItem(Integer quantity, boolean empty) {
                    super.updateItem(quantity, empty);
                    if (empty || quantity == null) {
                        setText(null);
                        setStyle("");
                    } else {
                        setText(quantity.toString());
                        Medicine medicine = getTableRow().getItem();
                        if (medicine != null && medicine.needsReorder()) {
                            setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
                        } else {
                            setStyle("");
                        }
                    }
                }
            });

            medicinesTable.setItems(medicinesList);
            System.out.println("Table setup complete with " + medicinesList.size() + " items");
        } catch (Exception e) {
            System.err.println("Error in setupTable: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void setupForm() {
        // Set default values
        quantityField.setText("0");
        unitPriceField.setText("0.00");
        reorderLevelField.setText("10");

        // Disable update and delete buttons initially
        updateButton.setDisable(true);
        deleteButton.setDisable(true);
        restockButton.setDisable(true);
    }

    private void setupListeners() {
        // Set up table selection listener
        medicinesTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSelection, newSelection) -> {
                    selectedMedicine = newSelection;
                    if (newSelection != null) {
                        loadMedicineToForm(newSelection);
                        updateButton.setDisable(false);
                        deleteButton.setDisable(false);
                        restockButton.setDisable(false);
                        addButton.setDisable(true);
                    } else {
                        clearForm();
                        updateButton.setDisable(true);
                        deleteButton.setDisable(true);
                        restockButton.setDisable(true);
                        addButton.setDisable(false);
                    }
                }
        );

        // Add double-click listener for row selection
        medicinesTable.setRowFactory(tv -> {
            TableRow<Medicine> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty()) {
                    selectedMedicine = row.getItem();
                    loadMedicineToForm(selectedMedicine);
                }
            });
            return row;
        });
    }

    private void loadFilters() {
        try {
            List<String> categories = pharmacyService.getAllCategories();
            ObservableList<String> categoryList = FXCollections.observableArrayList(categories);
            categoryList.add(0, "ALL");
            categoryFilterCombo.setItems(categoryList);
            categoryFilterCombo.getSelectionModel().select(0);
        } catch (Exception e) {
            System.err.println("Error loading filters: " + e.getMessage());
        }
    }

    private void loadMedicines() {
        try {
            System.out.println("Loading medicines from database...");
            medicinesList.clear();
            List<Medicine> medicines = pharmacyService.getAllMedicines();
            if (medicines != null) {
                medicinesList.addAll(medicines);
                System.out.println("Successfully loaded " + medicines.size() + " medicines");

                // Refresh the table to ensure data is displayed
                medicinesTable.refresh();

                // Select the first row if available
                if (!medicinesList.isEmpty()) {
                    medicinesTable.getSelectionModel().selectFirst();
                }
            } else {
                System.out.println("No medicines found in database");
                AlertUtils.showInfo("Info", "No medicines found in the database.");
            }
        } catch (Exception e) {
            System.err.println("Error loading medicines: " + e.getMessage());
            e.printStackTrace();
            AlertUtils.showError("Error", "Failed to load medicines: " + e.getMessage());
        }
    }

    private void loadMedicineToForm(Medicine medicine) {
        try {
            if (medicine != null) {
                medicineNameField.setText(medicine.getMedicineName() != null ? medicine.getMedicineName() : "");
                genericNameField.setText(medicine.getGenericName() != null ? medicine.getGenericName() : "");
                categoryField.setText(medicine.getCategory() != null ? medicine.getCategory() : "");
                manufacturerField.setText(medicine.getManufacturer() != null ? medicine.getManufacturer() : "");
                quantityField.setText(String.valueOf(medicine.getQuantity()));
                unitPriceField.setText(medicine.getUnitPrice() != null ?
                        String.format("%.2f", medicine.getUnitPrice()) : "0.00");
                expiryDatePicker.setValue(medicine.getExpiryDate());
                reorderLevelField.setText(String.valueOf(medicine.getReorderLevel()));

                System.out.println("Loaded medicine: " + medicine.getMedicineName() + " (ID: " + medicine.getMedicineId() + ")");
            }
        } catch (Exception e) {
            System.err.println("Error loading medicine to form: " + e.getMessage());
        }
    }

    @FXML
    private void handleSearch() {
        try {
            String searchTerm = searchField.getText().trim();
            String category = categoryFilterCombo.getValue();

            medicinesList.clear();

            if ((searchTerm == null || searchTerm.isEmpty()) &&
                    (category == null || "ALL".equals(category))) {
                loadMedicines();
                return;
            }

            List<Medicine> medicines;
            if (searchTerm != null && !searchTerm.isEmpty()) {
                medicines = pharmacyService.searchMedicines(searchTerm);
                if (category != null && !"ALL".equals(category) && medicines != null) {
                    medicines.removeIf(med -> med.getCategory() == null || !category.equals(med.getCategory()));
                }
            } else if (category != null && !"ALL".equals(category)) {
                // Filter by category only
                List<Medicine> allMedicines = pharmacyService.getAllMedicines();
                medicines = allMedicines != null ?
                        allMedicines.stream()
                                .filter(med -> med.getCategory() != null && category.equals(med.getCategory()))
                                .toList() : null;
            } else {
                medicines = pharmacyService.getAllMedicines();
            }

            if (medicines != null) {
                medicinesList.addAll(medicines);
                medicinesTable.refresh();
            }

            if (medicinesList.isEmpty()) {
                AlertUtils.showInfo("Search Result", "No medicines found matching your criteria.");
            }
        } catch (Exception e) {
            System.err.println("Error searching medicines: " + e.getMessage());
            AlertUtils.showError("Search Error", "Failed to search medicines.");
        }
    }

    @FXML
    private void handleClearSearch() {
        searchField.clear();
        categoryFilterCombo.getSelectionModel().select(0);
        loadMedicines();
    }

    @FXML
    private void showLowStock() {
        try {
            medicinesList.clear();
            List<Medicine> lowStockMedicines = pharmacyService.getLowStockMedicines();
            if (lowStockMedicines != null) {
                medicinesList.addAll(lowStockMedicines);
                medicinesTable.refresh();
            }

            if (medicinesList.isEmpty()) {
                AlertUtils.showInfo("Low Stock", "No medicines are low in stock");
            }
        } catch (Exception e) {
            System.err.println("Error showing low stock: " + e.getMessage());
        }
    }

    @FXML
    private void showExpired() {
        try {
            medicinesList.clear();
            List<Medicine> expiredMedicines = pharmacyService.getExpiredMedicines();
            if (expiredMedicines != null) {
                medicinesList.addAll(expiredMedicines);
                medicinesTable.refresh();
            }

            if (medicinesList.isEmpty()) {
                AlertUtils.showInfo("Expired", "No expired medicines found");
            }
        } catch (Exception e) {
            System.err.println("Error showing expired medicines: " + e.getMessage());
        }
    }

    @FXML
    private void handleAddMedicine() {
        try {
            if (!validateForm()) {
                return;
            }

            Medicine medicine = createMedicineFromForm();

            if (pharmacyService.addMedicine(medicine)) {
                loadMedicines();
                clearForm();
                medicinesTable.getSelectionModel().clearSelection();
                AlertUtils.showInfo("Success", "Medicine added successfully!");
            }
        } catch (Exception e) {
            System.err.println("Error adding medicine: " + e.getMessage());
            AlertUtils.showError("Error", "Failed to add medicine.");
        }
    }

    @FXML
    private void handleUpdateMedicine() {
        try {
            if (selectedMedicine == null) {
                AlertUtils.showError("Selection Error", "Please select a medicine to update");
                return;
            }

            if (!validateForm()) {
                return;
            }

            Medicine medicine = createMedicineFromForm();
            medicine.setMedicineId(selectedMedicine.getMedicineId());

            if (pharmacyService.updateMedicine(medicine)) {
                loadMedicines();
                clearForm();
                medicinesTable.getSelectionModel().clearSelection();
                AlertUtils.showInfo("Success", "Medicine updated successfully!");
            }
        } catch (Exception e) {
            System.err.println("Error updating medicine: " + e.getMessage());
            AlertUtils.showError("Error", "Failed to update medicine.");
        }
    }

    @FXML
    private void handleDeleteMedicine() {
        try {
            if (selectedMedicine == null) {
                AlertUtils.showError("Selection Error", "Please select a medicine to delete");
                return;
            }

            if (AlertUtils.showConfirmation("Delete Medicine",
                    "Are you sure you want to delete medicine: " +
                            selectedMedicine.getMedicineName() + "?")) {

                if (pharmacyService.deleteMedicine(selectedMedicine.getMedicineId())) {
                    loadMedicines();
                    clearForm();
                    medicinesTable.getSelectionModel().clearSelection();
                    AlertUtils.showInfo("Success", "Medicine deleted successfully!");
                }
            }
        } catch (Exception e) {
            System.err.println("Error deleting medicine: " + e.getMessage());
            AlertUtils.showError("Error", "Failed to delete medicine.");
        }
    }

    @FXML
    private void handleClearForm() {
        clearForm();
        medicinesTable.getSelectionModel().clearSelection();
    }

    @FXML
    private void handleRestock() {
        try {
            if (selectedMedicine == null) {
                AlertUtils.showError("Selection Error", "Please select a medicine to restock");
                return;
            }

            TextInputDialog dialog = new TextInputDialog("0");
            dialog.setTitle("Restock Medicine");
            dialog.setHeaderText("Restock: " + selectedMedicine.getMedicineName());
            dialog.setContentText("Enter quantity to add:");

            dialog.showAndWait().ifPresent(quantity -> {
                try {
                    int quantityToAdd = Integer.parseInt(quantity);
                    if (quantityToAdd <= 0) {
                        AlertUtils.showError("Validation Error", "Quantity must be greater than 0");
                        return;
                    }

                    if (pharmacyService.updateStock(selectedMedicine.getMedicineId(), quantityToAdd)) {
                        loadMedicines();
                        AlertUtils.showInfo("Success", "Stock updated successfully!");
                    }
                } catch (NumberFormatException e) {
                    AlertUtils.showError("Validation Error", "Please enter a valid quantity");
                } catch (Exception e) {
                    AlertUtils.showError("Error", "Failed to restock medicine.");
                }
            });
        } catch (Exception e) {
            System.err.println("Error in restock: " + e.getMessage());
            AlertUtils.showError("Error", "Failed to restock medicine.");
        }
    }

    private Medicine createMedicineFromForm() {
        Medicine medicine = new Medicine();
        medicine.setMedicineName(medicineNameField.getText().trim());
        medicine.setGenericName(genericNameField.getText().trim());
        medicine.setCategory(categoryField.getText().trim());
        medicine.setManufacturer(manufacturerField.getText().trim());

        try {
            medicine.setQuantity(Integer.parseInt(quantityField.getText().trim()));
        } catch (NumberFormatException e) {
            medicine.setQuantity(0);
        }

        try {
            medicine.setUnitPrice(new BigDecimal(unitPriceField.getText().trim()));
        } catch (NumberFormatException e) {
            medicine.setUnitPrice(BigDecimal.ZERO);
        }

        medicine.setExpiryDate(expiryDatePicker.getValue());

        try {
            medicine.setReorderLevel(Integer.parseInt(reorderLevelField.getText().trim()));
        } catch (NumberFormatException e) {
            medicine.setReorderLevel(10);
        }

        return medicine;
    }

    private boolean validateForm() {
        // Validate required fields
        if (medicineNameField.getText().trim().isEmpty()) {
            AlertUtils.showError("Validation Error", "Medicine name is required");
            medicineNameField.requestFocus();
            return false;
        }

        // Validate quantity
        try {
            int quantity = Integer.parseInt(quantityField.getText().trim());
            if (quantity < 0) {
                AlertUtils.showError("Validation Error", "Quantity cannot be negative");
                quantityField.requestFocus();
                return false;
            }
        } catch (NumberFormatException e) {
            AlertUtils.showError("Validation Error", "Please enter a valid quantity");
            quantityField.requestFocus();
            return false;
        }

        // Validate price
        try {
            BigDecimal price = new BigDecimal(unitPriceField.getText().trim());
            if (price.compareTo(BigDecimal.ZERO) < 0) {
                AlertUtils.showError("Validation Error", "Price cannot be negative");
                unitPriceField.requestFocus();
                return false;
            }
        } catch (NumberFormatException e) {
            AlertUtils.showError("Validation Error", "Please enter a valid price");
            unitPriceField.requestFocus();
            return false;
        }

        // Validate reorder level
        try {
            int reorderLevel = Integer.parseInt(reorderLevelField.getText().trim());
            if (reorderLevel < 0) {
                AlertUtils.showError("Validation Error", "Reorder level cannot be negative");
                reorderLevelField.requestFocus();
                return false;
            }
        } catch (NumberFormatException e) {
            AlertUtils.showError("Validation Error", "Please enter a valid reorder level");
            reorderLevelField.requestFocus();
            return false;
        }

        return true;
    }

    private void clearForm() {
        medicineNameField.clear();
        genericNameField.clear();
        categoryField.clear();
        manufacturerField.clear();
        quantityField.setText("0");
        unitPriceField.setText("0.00");
        expiryDatePicker.setValue(null);
        reorderLevelField.setText("10");

        updateButton.setDisable(true);
        deleteButton.setDisable(true);
        restockButton.setDisable(true);
        addButton.setDisable(false);
    }

    @FXML
    private void calculateTotalValue() {
        try {
            int quantity = Integer.parseInt(quantityField.getText().trim());
            BigDecimal price = new BigDecimal(unitPriceField.getText().trim());
            BigDecimal totalValue = price.multiply(BigDecimal.valueOf(quantity));

            AlertUtils.showInfo("Total Value",
                    "Quantity: " + quantity + "\n" +
                            "Unit Price: $" + price + "\n" +
                            "Total Value: $" + totalValue);
        } catch (NumberFormatException e) {
            AlertUtils.showError("Calculation Error", "Please enter valid quantity and price");
        }
    }

    @FXML
    private void refreshData() {
        try {
            loadMedicines();
            loadFilters();
            clearForm();
            medicinesTable.getSelectionModel().clearSelection();
            AlertUtils.showInfo("Refresh", "Pharmacy data refreshed successfully!");
        } catch (Exception e) {
            System.err.println("Error refreshing data: " + e.getMessage());
            AlertUtils.showError("Refresh Error", "Failed to refresh data.");
        }
    }
}