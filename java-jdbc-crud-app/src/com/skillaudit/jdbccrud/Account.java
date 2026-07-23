package com.skillaudit.jdbccrud;

import java.math.BigDecimal;

/** Plain data holder mirroring a row in the bank_account table. */
public class Account {

    private final int id;
    private final String accountHolderName;
    private final String accountType;
    private final BigDecimal balance;

    public Account(int id, String accountHolderName, String accountType, BigDecimal balance) {
        this.id = id;
        this.accountHolderName = accountHolderName;
        this.accountType = accountType;
        this.balance = balance;
    }

    public int getId() {
        return id;
    }

    public String getAccountHolderName() {
        return accountHolderName;
    }

    public String getAccountType() {
        return accountType;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    @Override
    public String toString() {
        return String.format("[%d] %-20s %-10s Balance: ₹%.2f", id, accountHolderName, accountType, balance);
    }
}
