package com.atm.service;

import com.atm.exception.*;
import com.atm.model.Account;
import com.atm.model.Transaction;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class ATMService {
    private final FileDatabase db;
    private Account currentAccount;

    public ATMService() {
        this.db = new FileDatabase();
    }

    public Account login(String accountNumber, String pin) throws AuthenticationException {
        Map<String, Account> accounts = db.loadAccounts();
        Account account = accounts.get(accountNumber);

        if (account == null) {
            throw new AuthenticationException("Số tài khoản không tồn tại trên hệ thống.");
        }

        if ("locked".equalsIgnoreCase(account.getStatus())) {
            throw new AuthenticationException("Tài khoản này hiện đang bị khóa.");
        }

        if (!account.verifyPin(pin)) {
            throw new AuthenticationException("Mã PIN không chính xác.");
        }

        this.currentAccount = account;
        return account;
    }

    public Account getCurrentAccount() {
        return currentAccount;
    }

    public boolean isLoggedIn() {
        return currentAccount != null;
    }

    public double getBalance() throws ATMException {
        checkSession();
        return currentAccount.getBalance();
    }

    public Transaction withdraw(double amount) throws ATMException {
        checkSession();

        if (amount <= 0) {
            throw new InvalidAmountException("Số tiền rút phải lớn hơn 0 VNĐ.");
        }

        // ATM rules in VN: withdrawal must be a multiple of 50,000 VND
        if (amount % 50000 != 0) {
            throw new InvalidAmountException("Số tiền rút phải là bội số của 50.000 VNĐ.");
        }

        // Perform balance deduction
        currentAccount.withdraw(amount);

        // Record transaction
        Transaction transaction = new Transaction(
                "WITHDRAW",
                amount,
                currentAccount.getAccountNumber(),
                null,
                "Rút tiền tại ATM"
        );

        // Save states
        updateAccountState(currentAccount);
        db.saveTransaction(transaction);

        return transaction;
    }

    public Transaction transfer(String toAccountNumber, double amount, String description) throws ATMException {
        checkSession();

        if (toAccountNumber == null || toAccountNumber.trim().isEmpty()) {
            throw new AccountNotFoundException("Số tài khoản nhận không được để trống.");
        }

        if (toAccountNumber.equals(currentAccount.getAccountNumber())) {
            throw new InvalidAmountException("Không thể chuyển khoản tới chính tài khoản của bạn.");
        }

        if (amount <= 0) {
            throw new InvalidAmountException("Số tiền chuyển phải lớn hơn 0 VNĐ.");
        }

        Map<String, Account> accounts = db.loadAccounts();
        Account recipient = accounts.get(toAccountNumber);

        if (recipient == null) {
            throw new AccountNotFoundException("Số tài khoản nhận không tồn tại trên hệ thống.");
        }

        // Deduct from sender
        currentAccount.withdraw(amount);
        // Deposit to recipient
        recipient.deposit(amount);

        // Record transaction
        String desc = (description == null || description.trim().isEmpty()) 
                ? "Chuyển khoản liên ngân hàng" 
                : description;
        
        Transaction transaction = new Transaction(
                "TRANSFER",
                amount,
                currentAccount.getAccountNumber(),
                toAccountNumber,
                desc
        );

        // Save states
        updateTwoAccountsState(currentAccount, recipient);
        db.saveTransaction(transaction);

        return transaction;
    }

    public List<Transaction> getTransactionHistory() throws ATMException {
        checkSession();
        String accNum = currentAccount.getAccountNumber();

        return db.loadTransactions().stream()
                .filter(t -> accNum.equals(t.getFromAccount()) || accNum.equals(t.getToAccount()))
                .sorted(Comparator.comparing(Transaction::getTimestamp).reversed())
                .collect(Collectors.toList());
    }

    public void logout() {
        this.currentAccount = null;
    }

    private void checkSession() throws ATMException {
        if (currentAccount == null) {
            throw new ATMException("Vui lòng đăng nhập trước khi thực hiện giao dịch.");
        }
    }

    private void updateAccountState(Account account) {
        Map<String, Account> accounts = db.loadAccounts();
        accounts.put(account.getAccountNumber(), account);
        db.saveAccounts(accounts);
    }

    private void updateTwoAccountsState(Account acc1, Account acc2) {
        Map<String, Account> accounts = db.loadAccounts();
        accounts.put(acc1.getAccountNumber(), acc1);
        accounts.put(acc2.getAccountNumber(), acc2);
        db.saveAccounts(accounts);
    }
}
