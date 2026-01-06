package com.pfm.service;

import com.pfm.model.Transaction;
import com.pfm.repository.Repository;
import java.util.List;
import java.util.stream.Collectors;

public class TransactionService {
    private final Repository<Transaction> transactionRepository;

    public TransactionService(Repository<Transaction> transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    public void addTransaction(Transaction transaction) {
        transactionRepository.save(transaction);
    }

    public List<Transaction> getAllTransactions() {
        return transactionRepository.findAll();
    }

    public void deleteTransaction(String id) {
        transactionRepository.delete(id);
    }

    public double calculateTotalIncome() {
        return transactionRepository.findAll().stream()
                .filter(t -> "INCOME".equals(t.getType()))
                .mapToDouble(Transaction::getAmount)
                .sum();
    }

    public double calculateTotalExpense() {
        return transactionRepository.findAll().stream()
                .filter(t -> "EXPENSE".equals(t.getType()))
                .mapToDouble(Transaction::getAmount)
                .sum();
    }

    public double calculateBalance() {
        return calculateTotalIncome() - calculateTotalExpense();
    }

    public List<Transaction> getTransactionsByCategory(String categoryName) {
        return transactionRepository.findAll().stream()
                .filter(t -> t.getCategory().getName().equalsIgnoreCase(categoryName))
                .collect(Collectors.toList());
    }

    // Periodic Logic
    public double calculateIncome(java.time.LocalDate start, java.time.LocalDate end) {
        return transactionRepository.findAll().stream()
                .filter(t -> "INCOME".equals(t.getType()))
                .filter(t -> !t.getDate().isBefore(start) && !t.getDate().isAfter(end))
                .mapToDouble(Transaction::getAmount)
                .sum();
    }

    public double calculateExpense(java.time.LocalDate start, java.time.LocalDate end) {
        return transactionRepository.findAll().stream()
                .filter(t -> "EXPENSE".equals(t.getType()))
                .filter(t -> !t.getDate().isBefore(start) && !t.getDate().isAfter(end))
                .mapToDouble(Transaction::getAmount)
                .sum();
    }
}
