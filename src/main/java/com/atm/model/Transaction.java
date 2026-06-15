package com.atm.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

public class Transaction {
    private String id;
    private String type; // WITHDRAW, TRANSFER, DEPOSIT
    private double amount;
    private String fromAccount;
    private String toAccount; // Can be null for WITHDRAW
    private String timestamp;
    private String description;

    public Transaction(String type, double amount, String fromAccount, String toAccount, String description) {
        this.id = UUID.randomUUID().toString().substring(0, 8).toUpperCase(); // Short unique ID
        this.type = type;
        this.amount = amount;
        this.fromAccount = fromAccount;
        this.toAccount = toAccount;
        this.description = description;
        this.timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    public String getId() {
        return id;
    }

    public String getType() {
        return type;
    }

    public double getAmount() {
        return amount;
    }

    public String getFromAccount() {
        return fromAccount;
    }

    public String getToAccount() {
        return toAccount;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public String getDescription() {
        return description;
    }
}
