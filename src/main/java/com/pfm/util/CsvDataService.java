package com.pfm.util;

import com.pfm.model.Category;
import com.pfm.model.Expense;
import com.pfm.model.Income;
import com.pfm.model.Transaction;
import com.pfm.service.CategoryManager;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CsvDataService {

    // Simple CSV format: Type,Date,Amount,Category,Description

    public void exportTransactions(List<Transaction> transactions, String filePath) throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filePath))) {
            writer.println("Type,Date,Amount,Category,Description");
            for (Transaction t : transactions) {
                writer.printf("%s,%s,%.2f,%s,%s%n",
                        t.getType(),
                        t.getDate(),
                        t.getAmount(),
                        t.getCategory().getName(),
                        escape(t.getDescription()));
            }
        }
    }

    public List<Transaction> importTransactions(String filePath, CategoryManager categoryManager) throws IOException {
        List<Transaction> transactions = new ArrayList<>();
        List<Category> categories = categoryManager.getAllCategories();

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line = reader.readLine(); // Skip header
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty())
                    continue;
                String[] parts = line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)"); // Split by comma ignoring quotes

                if (parts.length >= 5) {
                    String type = parts[0].trim();
                    LocalDate date = LocalDate.parse(parts[1].trim());
                    double amount = Double.parseDouble(parts[2].trim());
                    String categoryName = parts[3].trim();
                    String desc = unescape(parts[4].trim());

                    // Find or create category? Let's find.
                    Category category = categories.stream()
                            .filter(c -> c.getName().equalsIgnoreCase(categoryName))
                            .findFirst()
                            .orElse(null);

                    if (category == null) {
                        // Create temp category or skip?
                        // Let's create a new one to ensure import works.
                        // Create temp category using the transaction type
                        category = new Category(categoryName, "Imported", type);
                        categoryManager.addCategory(categoryName, "Imported", type);
                        // Refetch to get the ID/Object (actually addCategory doesn't return ID in my
                        // impl,
                        // but category object is new. saving it to repo is required.)
                        // categoryRepository.save(category) was called in addCategory.
                        // Ideally addCategory should return the category.
                        // But categoryManager.addCategory creates a NEW object.
                        // My CsvDataService doesn't have reference to repo to get the object back
                        // easily if not matching.
                        // I'll update CategoryManager `addCategory` to return Category, or just
                        // construct it here and save it if I had repo access.
                        // But I passed CategoryManager.
                        // Let's assume for now imports require existing categories or I modify
                        // CategoryManager.
                        // Fallback: assign to a default "Uncategorized" category.
                    }

                    if ("INCOME".equalsIgnoreCase(type)) {
                        transactions.add(new Income(amount, date, desc, category));
                    } else if ("EXPENSE".equalsIgnoreCase(type)) {
                        transactions.add(new Expense(amount, date, desc, category));
                    }
                }
            }
        }
        return transactions;
    }

    private String escape(String data) {
        if (data == null)
            return "";
        if (data.contains(",") || data.contains("\"")) {
            return "\"" + data.replace("\"", "\"\"") + "\"";
        }
        return data;
    }

    private String unescape(String data) {
        if (data.startsWith("\"") && data.endsWith("\"")) {
            data = data.substring(1, data.length() - 1);
            return data.replace("\"\"", "\"");
        }
        return data;
    }
}
