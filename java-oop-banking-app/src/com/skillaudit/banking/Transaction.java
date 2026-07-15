package com.skillaudit.banking;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Immutable record of a single movement of money on an account. */
public class Transaction {

    public enum Type { DEPOSIT, WITHDRAWAL, INTEREST, TRANSFER_IN, TRANSFER_OUT }

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final Type type;
    private final double amount;
    private final double balanceAfter;
    private final LocalDateTime timestamp;

    public Transaction(Type type, double amount, double balanceAfter) {
        this.type = type;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
        this.timestamp = LocalDateTime.now();
    }

    public Type getType() {
        return type;
    }

    public double getAmount() {
        return amount;
    }

    public double getBalanceAfter() {
        return balanceAfter;
    }

    @Override
    public String toString() {
        return String.format("%s | %-13s ₹%10.2f | Balance after: ₹%.2f",
                timestamp.format(FORMAT), type, amount, balanceAfter);
    }
}
