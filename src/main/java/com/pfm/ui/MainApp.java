package com.pfm.ui;

import com.google.gson.Gson;
import com.pfm.model.*;
import com.pfm.repository.JsonFileRepository;
import com.pfm.repository.Repository;
import com.pfm.service.AuthService;
import com.pfm.service.BudgetManager;
import com.pfm.service.CategoryManager;
import com.pfm.service.TransactionService;
import com.pfm.util.GsonFactory;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.File;

public class MainApp extends Application {

    // Services
    private AuthService authService;
    private TransactionService transactionService;
    private CategoryManager categoryManager;
    private BudgetManager budgetManager;

    @Override
    public void start(Stage primaryStage) throws Exception {
        try {
            initializeServices();

            // Load Login View
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/login.fxml"));
            // We'll need a ControllerFactory to inject services if we want dependency
            // injection.
            // For simplicity now, we can set the controller manually or rely on static
            // access/singleton context.
            // Let's use a simple dependency injection map or manual setting.

            loader.setControllerFactory(param -> {
                if (param == LoginController.class) {
                    return new LoginController(authService, (user) -> showDashboard(primaryStage, user));
                }
                return null;
            });

            if (loader.getLocation() == null) {
                // FXML not found
                System.err.println("Could not find /view/login.fxml");
                // Create default
            }

            Parent root = loader.load();
            primaryStage.setTitle("PFM - Login");
            primaryStage.setScene(new Scene(root, 400, 300));
            primaryStage.show();
        } catch (Exception e) {
            e.printStackTrace();
            throw e; // Rethrow to let JavaFX handle exit
        }
    }

    private void initializeServices() {
        // Setup Data Folder
        String dataDir = "data";
        new File(dataDir).mkdirs();

        // Setup Gson
        Gson gson = GsonFactory.createGson();

        // Repositories
        Repository<User> userRepo = new JsonFileRepository<>(dataDir + "/users.json", User::getId, gson,
                new com.google.gson.reflect.TypeToken<java.util.List<User>>() {
                }.getType());
        Repository<Category> categoryRepo = new JsonFileRepository<>(dataDir + "/categories.json", Category::getId,
                gson, new com.google.gson.reflect.TypeToken<java.util.List<Category>>() {
                }.getType());
        Repository<Transaction> transactionRepo = new JsonFileRepository<>(dataDir + "/transactions.json",
                Transaction::getId, gson, new com.google.gson.reflect.TypeToken<java.util.List<Transaction>>() {
                }.getType());
        Repository<Budget> budgetRepo = new JsonFileRepository<>(dataDir + "/budgets.json",
                Budget::getPeriod, gson, new com.google.gson.reflect.TypeToken<java.util.List<Budget>>() {
                }.getType());
        // Note: Budget ID is tricky in my repo if Budget doesn't have ID. I defined
        // Budget class without ID.
        // I should fix Budget model to have ID or use category ID as key. The
        // implementation above assumes it has ID.
        // I will fix Budget model.

        // Services
        authService = new AuthService(userRepo);
        transactionService = new TransactionService(transactionRepo);
        categoryManager = new CategoryManager(categoryRepo);
        budgetManager = new BudgetManager(budgetRepo, transactionService);

        // Seed initial data if empty
        if (userRepo.findAll().isEmpty()) {
            try {
                authService.register("admin", "admin123");
                System.out.println("Created default admin/admin123");
            } catch (Exception e) {
            }
        }
        // Seed data if empty
        if (categoryManager.getAllCategories().isEmpty()) {
            categoryManager.addCategory("Food", "Groceries and Dining", "EXPENSE");
            categoryManager.addCategory("Transport", "Fuel and Public Transit", "EXPENSE");
            categoryManager.addCategory("Salary", "Monthly Income", "INCOME");
            categoryManager.addCategory("Entertainment", "Movies, Games, etc.", "EXPENSE");
            categoryManager.addCategory("Ride Hailing", "Side Job Income", "INCOME");
        }
    }

    private void showDashboard(Stage stage, User user) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/dashboard.fxml"));
            loader.setControllerFactory(param -> {
                if (param == DashboardController.class) {
                    return new DashboardController(user, transactionService, categoryManager, budgetManager,
                            authService);
                }
                return null;
            });
            Parent root = loader.load();
            stage.setTitle("PFM - Dashboard (" + user.getUsername() + ")");
            stage.setScene(new Scene(root, 1000, 700)); // Larger window
            stage.centerOnScreen();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
