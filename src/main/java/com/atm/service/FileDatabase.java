package com.atm.service;

import com.atm.model.Account;
import com.atm.model.Transaction;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FileDatabase {
    private final String accountsPath = "data/accounts.json";
    private final String transactionsPath = "data/transactions.json";
    private final Gson gson;

    public FileDatabase() {
        this.gson = new GsonBuilder().setPrettyPrinting().create();
        ensureFilesExist();
    }

    private void ensureFilesExist() {
        try {
            Files.createDirectories(Path.of("data"));
            Path accountsFile = Path.of(accountsPath);
            if (!Files.exists(accountsFile)) {
                Files.writeString(accountsFile, "[]");
            }
            Path transactionsFile = Path.of(transactionsPath);
            if (!Files.exists(transactionsFile)) {
                Files.writeString(transactionsFile, "[]");
            }
        } catch (IOException e) {
            System.err.println("Lỗi khi khởi tạo các tệp cơ sở dữ liệu: " + e.getMessage());
        }
    }

    public Map<String, Account> loadAccounts() {
        Map<String, Account> accountsMap = new HashMap<>();
        try {
            String jsonContent = Files.readString(Path.of(accountsPath));
            Type type = new TypeToken<List<Account>>() {}.getType();
            List<Account> accountsList = gson.fromJson(jsonContent, type);
            if (accountsList != null) {
                for (Account acc : accountsList) {
                    accountsMap.put(acc.getAccountNumber(), acc);
                }
            }
        } catch (IOException e) {
            System.err.println("Lỗi khi đọc tệp accounts.json: " + e.getMessage());
        }
        return accountsMap;
    }

    public void saveAccounts(Map<String, Account> accountsMap) {
        try {
            List<Account> accountsList = new ArrayList<>(accountsMap.values());
            String jsonContent = gson.toJson(accountsList);
            Files.writeString(Path.of(accountsPath), jsonContent);
        } catch (IOException e) {
            System.err.println("Lỗi khi ghi tệp accounts.json: " + e.getMessage());
        }
    }

    public List<Transaction> loadTransactions() {
        List<Transaction> transactionsList = new ArrayList<>();
        try {
            String jsonContent = Files.readString(Path.of(transactionsPath));
            Type type = new TypeToken<List<Transaction>>() {}.getType();
            List<Transaction> loaded = gson.fromJson(jsonContent, type);
            if (loaded != null) {
                transactionsList.addAll(loaded);
            }
        } catch (IOException e) {
            System.err.println("Lỗi khi đọc tệp transactions.json: " + e.getMessage());
        }
        return transactionsList;
    }

    public void saveTransaction(Transaction transaction) {
        try {
            List<Transaction> transactions = loadTransactions();
            transactions.add(transaction);
            String jsonContent = gson.toJson(transactions);
            Files.writeString(Path.of(transactionsPath), jsonContent);
        } catch (IOException e) {
            System.err.println("Lỗi khi ghi tệp transactions.json: " + e.getMessage());
        }
    }
}
