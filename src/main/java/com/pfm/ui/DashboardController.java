package com.pfm.ui;

import com.pfm.model.Transaction;
import com.pfm.model.User;
import com.pfm.service.AuthService;
import com.pfm.service.BudgetManager;
import com.pfm.service.CategoryManager;
import com.pfm.service.TransactionService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class DashboardController {

    @FXML
    private Label welcomeLabel;
    @FXML
    private Label totalIncomeLabel;
    @FXML
    private Label totalExpenseLabel;
    @FXML
    private Label balanceLabel;
    @FXML
    private TableView<Transaction> transactionTable;
    @FXML
    private TableColumn<Transaction, String> dateColumn;
    @FXML
    private TableColumn<Transaction, String> descColumn;
    @FXML
    private TableColumn<Transaction, String> categoryColumn;
    @FXML
    private TableColumn<Transaction, Double> amountColumn;
    @FXML
    private TableColumn<Transaction, String> typeColumn;

    @FXML
    private Label dailyIncomeLabel;
    @FXML
    private Label dailyExpenseLabel;
    @FXML
    private Label dailyBalanceLabel;
    @FXML
    private Label weeklyIncomeLabel;
    @FXML
    private Label weeklyExpenseLabel;
    @FXML
    private Label weeklyBalanceLabel;
    @FXML
    private Label monthlyIncomeLabel;
    @FXML
    private Label monthlyExpenseLabel;
    @FXML
    private Label monthlyBalanceLabel;
    @FXML
    private Label dailyBudgetLabel;
    @FXML
    private Label dailyRemainingLabel;
    @FXML
    private Label weeklyBudgetLabel;
    @FXML
    private Label weeklyRemainingLabel;
    @FXML
    private Label monthlyBudgetLabel;
    @FXML
    private Label monthlyRemainingLabel;

    private final User currentUser;
    private final TransactionService transactionService;
    private final CategoryManager categoryManager;
    private final BudgetManager budgetManager;
    private final AuthService authService;
    private final com.pfm.util.Notifier notifier = new com.pfm.util.LocalNotifier();

    public DashboardController(User user, TransactionService txService, CategoryManager catManager,
            BudgetManager budgetManager, AuthService authService) {
        this.currentUser = user;
        this.transactionService = txService;
        this.categoryManager = catManager;
        this.budgetManager = budgetManager;
        this.authService = authService;
    }

    @FXML
    public void initialize() {
        welcomeLabel.setText("Welcome, " + currentUser.getUsername());

        setupTable();
        setupContextMenu();
        refreshData();
        checkBudgets();
    }

    private void checkBudgets() {
        for (com.pfm.model.Budget b : budgetManager.getAllBudgets()) {
            double spent = budgetManager.getSpentAmount(b.getPeriod());
            if (spent > b.getAmount()) {
                notifier.showWarning("Budget Alert", "You have exceeded your " + b.getPeriod() + " budget!");
            }
        }
    }

    private void setupTable() {
        dateColumn.setCellValueFactory(new PropertyValueFactory<>("date"));
        descColumn.setCellValueFactory(new PropertyValueFactory<>("description"));
        // Use CurrencyFormatter for amount
        amountColumn.setCellValueFactory(new PropertyValueFactory<>("amount"));
        amountColumn.setCellFactory(tc -> new javafx.scene.control.TableCell<Transaction, Double>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(com.pfm.util.CurrencyFormatter.format(item));
                }
            }
        });

        categoryColumn
                .setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getCategory().getName()));
        typeColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getType()));
    }

    private void refreshData() {
        java.time.LocalDate today = java.time.LocalDate.now();
        java.time.LocalDate startOfWeek = today.with(java.time.DayOfWeek.MONDAY);
        java.time.LocalDate startOfMonth = today.with(java.time.temporal.TemporalAdjusters.firstDayOfMonth());
        java.time.LocalDate endOfMonth = today.with(java.time.temporal.TemporalAdjusters.lastDayOfMonth());

        // Daily
        double dIncome = transactionService.calculateIncome(today, today);
        double dExpense = transactionService.calculateExpense(today, today);
        updateSummary(dailyIncomeLabel, dailyExpenseLabel, dailyBalanceLabel, dIncome, dExpense);
        updateBudgetSummary(dailyBudgetLabel, dailyRemainingLabel, "DAILY", dExpense);

        // Weekly
        double wIncome = transactionService.calculateIncome(startOfWeek, today); // Up to today
        double wExpense = transactionService.calculateExpense(startOfWeek, today);
        updateSummary(weeklyIncomeLabel, weeklyExpenseLabel, weeklyBalanceLabel, wIncome, wExpense);
        updateBudgetSummary(weeklyBudgetLabel, weeklyRemainingLabel, "WEEKLY", wExpense);

        // Monthly
        double mIncome = transactionService.calculateIncome(startOfMonth, endOfMonth);
        double mExpense = transactionService.calculateExpense(startOfMonth, endOfMonth);
        updateSummary(monthlyIncomeLabel, monthlyExpenseLabel, monthlyBalanceLabel, mIncome, mExpense);
        updateBudgetSummary(monthlyBudgetLabel, monthlyRemainingLabel, "MONTHLY", mExpense);

        // Total
        double tIncome = transactionService.calculateTotalIncome();
        double tExpense = transactionService.calculateTotalExpense();
        updateSummary(totalIncomeLabel, totalExpenseLabel, balanceLabel, tIncome, tExpense);

        transactionTable.setItems(FXCollections.observableArrayList(transactionService.getAllTransactions()));
        transactionTable.refresh();
    }

    private void updateBudgetSummary(Label budgetLabel, Label remainingLabel, String period, double expense) {
        java.util.Optional<com.pfm.model.Budget> budgetOpt = budgetManager.getAllBudgets().stream()
                .filter(b -> b.getPeriod().equalsIgnoreCase(period))
                .findFirst();

        if (budgetOpt.isPresent()) {
            double budget = budgetOpt.get().getAmount();
            double remaining = budget - expense;
            budgetLabel.setText(com.pfm.util.CurrencyFormatter.format(budget));
            remainingLabel.setText(com.pfm.util.CurrencyFormatter.format(remaining));

            if (remaining < 0) {
                remainingLabel.setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
            } else {
                remainingLabel.setStyle("-fx-text-fill: green; -fx-font-weight: bold;");
            }
        } else {
            budgetLabel.setText("-");
            remainingLabel.setText("-");
            remainingLabel.setStyle("");
        }
    }

    private void updateSummary(Label incLabel, Label expLabel, Label balLabel, double inc, double exp) {
        incLabel.setText(com.pfm.util.CurrencyFormatter.format(inc));
        expLabel.setText(com.pfm.util.CurrencyFormatter.format(exp));
        balLabel.setText(com.pfm.util.CurrencyFormatter.format(inc - exp));
    }

    private void setupContextMenu() {
        transactionTable.setRowFactory(tv -> {
            javafx.scene.control.TableRow<Transaction> row = new javafx.scene.control.TableRow<>();
            javafx.scene.control.ContextMenu contextMenu = new javafx.scene.control.ContextMenu();

            javafx.scene.control.MenuItem editItem = new javafx.scene.control.MenuItem("Edit");
            editItem.setOnAction(event -> {
                Transaction item = row.getItem();
                showTransactionForm(item);
            });

            javafx.scene.control.MenuItem deleteItem = new javafx.scene.control.MenuItem("Delete");
            deleteItem.setOnAction(event -> {
                Transaction item = row.getItem();
                transactionService.deleteTransaction(item.getId());
                refreshData();
                notifier.showInfo("Deleted", "Transaction deleted successfully.");
            });

            contextMenu.getItems().addAll(editItem, deleteItem);

            // Only show context menu for non-empty rows
            row.contextMenuProperty().bind(
                    javafx.beans.binding.Bindings.when(row.emptyProperty())
                            .then((javafx.scene.control.ContextMenu) null)
                            .otherwise(contextMenu));
            return row;
        });
    }

    @FXML
    public void handleAddTransaction() {
        showTransactionForm(null);
    }

    private void showTransactionForm(Transaction transaction) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/transaction_form.fxml"));
            loader.setControllerFactory(param -> {
                TransactionFormController controller = new TransactionFormController(transactionService,
                        categoryManager);
                if (transaction != null) {
                    controller.setTransaction(transaction);
                }
                return controller;
            });

            Parent root = loader.load();

            // Access controller to set transaction if factory didn't work (factory runs
            // before setTransaction can be called on instance if we created it there)
            // Actually factory creates it. So I added logic inside factory.
            // But wait, setTransaction is an instance method.
            // Inside factory: return new Controller(); -> verify setTransaction matches.
            // Correct logic above: created controller, called setTransaction, returned it.

            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setTitle(transaction == null ? "Add Transaction" : "Edit Transaction");
            stage.setScene(new Scene(root));
            stage.showAndWait();

            refreshData();
            checkBudgets();
        } catch (Exception e) {
            e.printStackTrace();
            notifier.showError("Error Opening Form", e.toString());
        }
    }

    @FXML
    public void handleSetBudget() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/budget_dialog.fxml"));
            loader.setControllerFactory(param -> new BudgetDialogController(budgetManager));
            Parent root = loader.load();
            Stage stage = new Stage();
            stage.setTitle("Set Budget");
            stage.setScene(new Scene(root));
            stage.showAndWait();
            checkBudgets();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void handleExport() {
        try {
            javafx.stage.FileChooser fileChooser = new javafx.stage.FileChooser();
            fileChooser.setTitle("Save Report");
            fileChooser.getExtensionFilters().add(new javafx.stage.FileChooser.ExtensionFilter("CSV Files", "*.csv"));
            java.io.File file = fileChooser.showSaveDialog(welcomeLabel.getScene().getWindow());

            if (file != null) {
                com.pfm.util.ReportGenerator reportGen = new com.pfm.util.CsvReportGenerator();
                reportGen.generate(transactionService.getAllTransactions(), file.getAbsolutePath());
                notifier.showInfo("Export Success", "Report saved to " + file.getName());
            }
        } catch (Exception e) {
            notifier.showError("Export Failed", e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    public void handleLogout() {
        Stage stage = (Stage) welcomeLabel.getScene().getWindow();
        stage.close();
    }
}
