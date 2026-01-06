package com.pfm.model;

public class Budget {
    // Period: "DAILY", "WEEKLY", "MONTHLY"
    private String period;
    private double amount;

    public Budget(String period, double amount) {
        this.period = period;
        this.amount = amount;
    }

    public String getPeriod() {
        return period;
    }

    public void setPeriod(String period) {
        this.period = period;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }
}
