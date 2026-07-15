package com.skillaudit.banking;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Top-level facade the console UI talks to. Holds every customer and,
 * through them, every account. Operates on the abstract Account type
 * wherever possible so the same code path serves Savings, Current and
 * Fixed Deposit accounts interchangeably (polymorphism).
 */
public class Bank {

    private final String name;
    private final List<Customer> customers = new ArrayList<>();

    public Bank(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public void addCustomer(Customer customer) {
        customers.add(customer);
    }

    public List<Customer> getCustomers() {
        return List.copyOf(customers);
    }

    public Optional<Account> findAccount(int accountNumber) {
        return customers.stream()
                .flatMap(c -> c.getAccounts().stream())
                .filter(a -> a.getAccountNumber() == accountNumber)
                .findFirst();
    }

    public List<Account> getAllAccounts() {
        List<Account> all = new ArrayList<>();
        for (Customer c : customers) {
            all.addAll(c.getAccounts());
        }
        return all;
    }

    public void transfer(Account from, Account to, double amount) throws InsufficientFundsException {
        from.withdraw(amount);
        to.deposit(amount);
    }

    /** Applies interest to every account that opts into InterestBearing, regardless of concrete type. */
    public void applyMonthlyInterestToAll() {
        for (Account account : getAllAccounts()) {
            if (account instanceof InterestBearing bearer) {
                bearer.applyInterest();
            }
        }
    }
}
