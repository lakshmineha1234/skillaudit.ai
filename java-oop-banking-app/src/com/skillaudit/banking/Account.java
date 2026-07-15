package com.skillaudit.banking;

import java.util.ArrayList;
import java.util.List;

/**
 * Abstract base type for every account the bank offers.
 * Fields are private (encapsulation); subclasses and callers only ever
 * touch state through the public methods below. withdraw() is left
 * abstract so each account type can enforce its own rules (abstraction),
 * and every concrete subclass will override it differently (polymorphism).
 */
public abstract class Account {

    private static int nextAccountNumber = 1000;

    private final int accountNumber;
    private final String ownerName;
    private double balance;
    private final List<Transaction> history = new ArrayList<>();

    protected Account(String ownerName, double openingBalance) {
        if (ownerName == null || ownerName.isBlank()) {
            throw new IllegalArgumentException("Owner name cannot be blank");
        }
        if (openingBalance < 0) {
            throw new IllegalArgumentException("Opening balance cannot be negative");
        }
        this.accountNumber = nextAccountNumber++;
        this.ownerName = ownerName;
        this.balance = openingBalance;
        if (openingBalance > 0) {
            history.add(new Transaction(Transaction.Type.DEPOSIT, openingBalance, openingBalance));
        }
    }

    public final void deposit(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Deposit amount must be positive");
        }
        balance += amount;
        history.add(new Transaction(Transaction.Type.DEPOSIT, amount, balance));
    }

    /**
     * Every account type must decide for itself whether a withdrawal is
     * allowed (minimum balance, overdraft limit, maturity lock, etc.).
     */
    public abstract void withdraw(double amount) throws InsufficientFundsException;

    protected void recordWithdrawal(double amount) {
        balance -= amount;
        history.add(new Transaction(Transaction.Type.WITHDRAWAL, amount, balance));
    }

    protected void recordInterest(double amount) {
        balance += amount;
        history.add(new Transaction(Transaction.Type.INTEREST, amount, balance));
    }

    public abstract String getAccountType();

    public int getAccountNumber() {
        return accountNumber;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public double getBalance() {
        return balance;
    }

    public List<Transaction> getHistory() {
        return List.copyOf(history);
    }

    @Override
    public String toString() {
        return String.format("[%d] %-20s %-10s Balance: ₹%.2f", accountNumber, ownerName, getAccountType(), balance);
    }
}
