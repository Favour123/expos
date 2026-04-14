package com.finance.mobile.model;

public class Summary {
    private double income;
    private double expense;

    public void addIncome(double amount) {
        income += amount;
    }

    public void addExpense(double amount) {
        expense += amount;
    }

    public double getIncome() {
        return income;
    }

    public double getExpense() {
        return expense;
    }

    public double getBalance() {
        return income - expense;
    }
}
