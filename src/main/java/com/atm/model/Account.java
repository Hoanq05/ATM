package com.atm.model;

import com.atm.exception.InsufficientBalanceException;
import com.atm.exception.InvalidAmountException;

public class Account {
    private String accountNumber;
    private String pin;
    private String fullName;
    private double balance;
    private String status;

    public Account(String accountNumber, String pin, String fullName, double balance, String status) {
        this.accountNumber = accountNumber;
        this.pin = pin;
        this.fullName = fullName;
        this.balance = balance;
        this.status = status;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    public String getPin() {
        return pin;
    }

    public void setPin(String pin) {
        this.pin = pin;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public double getBalance() {
        return balance;
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public boolean verifyPin(String enteredPin) {
        return this.pin != null && this.pin.equals(enteredPin);
    }

    public void withdraw(double amount) throws InsufficientBalanceException, InvalidAmountException {
        if (amount <= 0) {
            throw new InvalidAmountException("Số tiền giao dịch phải lớn hơn 0.");
        }
        if (this.balance < amount) {
            throw new InsufficientBalanceException("Số dư tài khoản không đủ để thực hiện giao dịch.");
        }
        this.balance -= amount;
    }

    public void deposit(double amount) throws InvalidAmountException {
        if (amount <= 0) {
            throw new InvalidAmountException("Số tiền giao dịch phải lớn hơn 0.");
        }
        this.balance += amount;
    }
}
