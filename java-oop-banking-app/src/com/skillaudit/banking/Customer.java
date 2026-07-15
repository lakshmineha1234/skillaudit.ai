package com.skillaudit.banking;

import java.util.ArrayList;
import java.util.List;

/** A bank customer who can hold several accounts of different types. */
public class Customer {

    private static int nextCustomerId = 1;

    private final int customerId;
    private final String name;
    private final List<Account> accounts = new ArrayList<>();

    public Customer(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Customer name cannot be blank");
        }
        this.customerId = nextCustomerId++;
        this.name = name;
    }

    public void addAccount(Account account) {
        accounts.add(account);
    }

    public int getCustomerId() {
        return customerId;
    }

    public String getName() {
        return name;
    }

    public List<Account> getAccounts() {
        return List.copyOf(accounts);
    }

    @Override
    public String toString() {
        return String.format("Customer #%d: %s (%d account(s))", customerId, name, accounts.size());
    }
}
