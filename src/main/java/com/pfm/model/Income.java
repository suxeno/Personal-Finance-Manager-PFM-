package com.pfm.model;

import java.time.LocalDate;

public class Income extends Transaction {
    public Income(double amount, LocalDate date, String description, Category category) {
        super(amount, date, description, category);
        this.type = "INCOME";
    }
}
