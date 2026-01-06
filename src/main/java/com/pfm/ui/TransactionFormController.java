package com.pfm.ui;

import com.pfm.model.Category;
import com.pfm.model.Expense;
import com.pfm.model.Income;
import com.pfm.model.Transaction;
import com.pfm.service.CategoryManager;
import com.pfm.service.TransactionService;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.time.LocalDate;

public class TransactionFormController {

    @FXML
    private ComboBox<String> typeCombo;
    @FXML
    private DatePicker datePicker;
    @FXML
    private TextField amountField;
    @FXML
    private ComboBox<Category> categoryCombo;
    @FXML
    private TextField descField;
    // Removed recurringCheck

    private final TransactionService transactionService;
    private final CategoryManager categoryManager;
    private Transaction editingTransaction; // If null, creating new

    public TransactionFormController(TransactionService transactionService, CategoryManager categoryManager) {
        this.transactionService = transactionService;
        this.categoryManager = categoryManager;
    }

    public void setTransaction(Transaction t) {
        this.editingTransaction = t;
        // UI updates moved to initialize() to avoid NPE before FXML injection
    }

    @FXML
    public void initialize() {
        typeCombo.getItems().addAll("Income", "Expense");

        // Add listener to update categories when type changes
        typeCombo.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                updateCategoryList(newVal);
            }
        });

        if (editingTransaction != null) {
            String typeLabel = editingTransaction.getType().equalsIgnoreCase("INCOME") ? "Income" : "Expense";
            typeCombo.setValue(typeLabel);
            // Listener will fire and populate categories

            datePicker.setValue(editingTransaction.getDate());
            amountField.setText(String.valueOf(editingTransaction.getAmount()));
            descField.setText(editingTransaction.getDescription());

            // Select category by ID match
            for (Category c : categoryCombo.getItems()) {
                if (c.getId().equals(editingTransaction.getCategory().getId())) {
                    categoryCombo.setValue(c);
                    break;
                }
            }
        } else {
            typeCombo.setValue("Expense"); // Default, triggers listener
            datePicker.setValue(LocalDate.now());
        }
    }

    private void updateCategoryList(String typeLabel) {
        categoryCombo.getItems().clear();
        String typeCode = "Income".equalsIgnoreCase(typeLabel) ? "INCOME" : "EXPENSE";

        java.util.List<Category> filtered = categoryManager.getAllCategories().stream()
                .filter(c -> c.getType().equalsIgnoreCase(typeCode))
                .collect(java.util.stream.Collectors.toList());

        categoryCombo.getItems().addAll(filtered);
    }

    @FXML
    public void handleSave() {
        try {
            String type = typeCombo.getValue();
            LocalDate date = datePicker.getValue();
            String amountText = amountField.getText();
            Category category = categoryCombo.getValue();
            String desc = descField.getText();

            if (category == null) {
                showAlert("Error", "Please select a category");
                return;
            }
            if (amountText == null || amountText.isEmpty()) {
                showAlert("Error", "Please enter an amount");
                return;
            }

            double amount = Double.parseDouble(amountText);
            Transaction tx;

            if ("Income".equalsIgnoreCase(type)) {
                tx = new Income(amount, date, desc, category);
            } else {
                tx = new Expense(amount, date, desc, category);
            }

            if (editingTransaction != null) {
                tx.setId(editingTransaction.getId());
            }

            transactionService.addTransaction(tx);

            // Close window
            ((Stage) amountField.getScene().getWindow()).close();

        } catch (NumberFormatException e) {
            showAlert("Error", "Invalid amount format");
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "An error occurred: " + e.getMessage());
        }
    }

    @FXML
    public void handleAddCategory() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("New Category");
        dialog.setHeaderText("Add New Category");
        dialog.setContentText("Name:");

        dialog.showAndWait().ifPresent(name -> {
            if (!name.trim().isEmpty()) {
                String type = typeCombo.getValue();
                String typeCode = "Income".equalsIgnoreCase(type) ? "INCOME" : "EXPENSE";
                categoryManager.addCategory(name.trim(), "User added", typeCode);

                // Refresh list based on current type
                updateCategoryList(type);

                // Select new
                for (Category c : categoryCombo.getItems()) {
                    if (c.getName().equalsIgnoreCase(name.trim())) {
                        categoryCombo.setValue(c);
                        break;
                    }
                }
            }
        });
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setContentText(content);
        alert.show();
    }
}
