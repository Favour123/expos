package com.finance.mobile.model;

public class Transaction {
    private final String id;
    private final String userId;
    private final String type;
    private final double amount;
    private final String category;
    private final String description;
    private final String dateIso;

    public Transaction(String id, String userId, String type, double amount, String category, String description, String dateIso) {
        this.id = id;
        this.userId = userId;
        this.type = type;
        this.amount = amount;
        this.category = category;
        this.description = description;
        this.dateIso = dateIso;
    }

    public String getId() {
        return id;
    }

    public String getUserId() {
        return userId;
    }

    public String getType() {
        return type;
    }

    public double getAmount() {
        return amount;
    }

    public String getCategory() {
        return category;
    }

    public String getDescription() {
        return description;
    }

    public String getDateIso() {
        return dateIso;
    }
}
