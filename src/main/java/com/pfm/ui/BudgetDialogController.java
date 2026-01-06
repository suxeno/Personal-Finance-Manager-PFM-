package com.pfm.ui;

import com.pfm.service.BudgetManager;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class BudgetDialogController {
    @FXML
    private ComboBox<String> periodCombo;
    @FXML
    private TextField amountField;

    private final BudgetManager budgetManager;

    public BudgetDialogController(BudgetManager budgetManager) {
        this.budgetManager = budgetManager;
    }

    @FXML
    public void initialize() {
        periodCombo.getItems().addAll("DAILY", "WEEKLY", "MONTHLY");
        periodCombo.setValue("MONTHLY");
    }

    @FXML
    public void handleSave() {
        try {
            String period = periodCombo.getValue();
            String amountText = amountField.getText();

            if (period == null || amountText.isEmpty())
                return;

            double amount = Double.parseDouble(amountText);

            budgetManager.addBudget(period, amount);

            ((Stage) amountField.getScene().getWindow()).close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
