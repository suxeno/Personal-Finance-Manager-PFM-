package com.pfm.service;

import com.pfm.model.Budget;
import com.pfm.repository.Repository;
import java.util.List;

public class BudgetManager {
    private final Repository<Budget> budgetRepository;
    private final TransactionService transactionService;

    public BudgetManager(Repository<Budget> budgetRepository, TransactionService transactionService) {
        this.budgetRepository = budgetRepository;
        this.transactionService = transactionService;
    }

    // Budgets are usually unique per category, ideally.
    public void addBudget(String period, double amount) {
        // Remove existing budget for same period if any to enforce single budget per
        // period type
        budgetRepository.findAll().stream()
                .filter(b -> b.getPeriod().equalsIgnoreCase(period))
                .findFirst()
                .ifPresent(b -> budgetRepository.delete(b.getPeriod())); // Using period as ID effectively?
        // Wait, Repository needs ID. I need to make Budget ID = Period.
        // Or I can just overwrite.
        // Let's create a new Budget object.

        Budget budget = new Budget(period, amount);
        // We'll use the Period string as the ID for the repository if possible, or
        // assume repo generates ID.
        // My JsonFileRepository uses a function to extract ID.
        // MainApp sets up Budget repo using `b -> b.getCategory().getId()`. This WILL
        // BREAK.
        // I need to update MainApp repo setup too.
        budgetRepository.save(budget);
    }

    public List<Budget> getAllBudgets() {
        return budgetRepository.findAll();
    }

    // Check Spending for a given period type
    // This is used by UI to show alerts.
    // periodType: "DAILY", "WEEKLY", "MONTHLY"
    public double getSpentAmount(String periodType) {
        // This is tricky because "DAILY" implies today? "MONTHLY" implies this month?
        // Let's assume standard "Current Period" check.

        java.time.LocalDate today = java.time.LocalDate.now();
        double spent = 0;

        if ("DAILY".equalsIgnoreCase(periodType)) {
            spent = transactionService.calculateExpense(today, today);
        } else if ("WEEKLY".equalsIgnoreCase(periodType)) {
            java.time.LocalDate startOfWeek = today.with(java.time.DayOfWeek.MONDAY);
            spent = transactionService.calculateExpense(startOfWeek, today);
        } else if ("MONTHLY".equalsIgnoreCase(periodType)) {
            java.time.LocalDate startOfMonth = today.with(java.time.temporal.TemporalAdjusters.firstDayOfMonth());
            java.time.LocalDate endOfMonth = today.with(java.time.temporal.TemporalAdjusters.lastDayOfMonth());
            spent = transactionService.calculateExpense(startOfMonth, endOfMonth);
        }
        return spent;
    }

    public double getRemainingBudget(String periodType) {
        java.util.Optional<Budget> budgetOpt = budgetRepository.findAll().stream()
                .filter(b -> b.getPeriod().equalsIgnoreCase(periodType))
                .findFirst();

        if (budgetOpt.isPresent()) {
            double budgetAmount = budgetOpt.get().getAmount();
            double spent = getSpentAmount(periodType);
            return budgetAmount - spent;
        }
        // If no budget, return effectively infinite or 0?
        return Double.MAX_VALUE;
    }
}
