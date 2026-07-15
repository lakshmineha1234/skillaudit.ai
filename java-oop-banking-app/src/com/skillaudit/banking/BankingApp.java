package com.skillaudit.banking;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

/** Console entry point: a text menu wired up to the Bank facade. */
public class BankingApp {

    private final Bank bank = new Bank("SkillAudit National Bank");
    private final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        // Force UTF-8 output so the ₹ symbol renders correctly regardless of
        // the Windows console's default codepage (cp1252/cp437 lack the glyph).
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        new BankingApp().run();
    }

    private void run() {
        System.out.println("=== Welcome to " + bank.getName() + " ===");
        seedDemoData();
        boolean running = true;
        while (running) {
            printMenu();
            switch (readInt("Choose an option: ")) {
                case 1 -> createCustomer();
                case 2 -> openAccount();
                case 3 -> deposit();
                case 4 -> withdraw();
                case 5 -> transfer();
                case 6 -> viewStatement();
                case 7 -> applyInterest();
                case 8 -> listCustomersAndAccounts();
                case 0 -> running = false;
                default -> System.out.println("Invalid option, try again.");
            }
        }
        System.out.println("Goodbye!");
    }

    private void printMenu() {
        System.out.println("""

                --- Menu ---
                1. Create customer
                2. Open account
                3. Deposit
                4. Withdraw
                5. Transfer between accounts
                6. View account statement
                7. Apply monthly interest to all accounts
                8. List customers and accounts
                0. Exit""");
    }

    private void createCustomer() {
        String name = readLine("Customer name: ");
        Customer customer = new Customer(name);
        bank.addCustomer(customer);
        System.out.println("Created " + customer);
    }

    private void openAccount() {
        Customer customer = pickCustomer();
        if (customer == null) return;

        System.out.println("Account types: 1) Savings  2) Current  3) Fixed Deposit");
        int choice = readInt("Choose account type: ");
        double opening = readDouble("Opening balance: ");

        try {
            Account account = switch (choice) {
                case 1 -> new SavingsAccount(customer.getName(), opening, readDouble("Annual interest rate (e.g. 0.03): "));
                case 2 -> new CurrentAccount(customer.getName(), opening, readDouble("Overdraft limit: "));
                case 3 -> new FixedDepositAccount(customer.getName(), opening, readDouble("Annual interest rate (e.g. 0.05): "), readInt("Term in months: "));
                default -> null;
            };
            if (account == null) {
                System.out.println("Invalid account type.");
                return;
            }
            customer.addAccount(account);
            System.out.println("Opened " + account);
        } catch (IllegalArgumentException e) {
            System.out.println("Could not open account: " + e.getMessage());
        }
    }

    private void deposit() {
        Account account = pickAccount();
        if (account == null) return;
        double amount = readDouble("Deposit amount: ");
        try {
            account.deposit(amount);
            System.out.printf("New balance: ₹%.2f%n", account.getBalance());
        } catch (IllegalArgumentException e) {
            System.out.println("Deposit failed: " + e.getMessage());
        }
    }

    private void withdraw() {
        Account account = pickAccount();
        if (account == null) return;
        double amount = readDouble("Withdrawal amount: ");
        try {
            account.withdraw(amount);
            System.out.printf("New balance: ₹%.2f%n", account.getBalance());
        } catch (InsufficientFundsException | IllegalArgumentException e) {
            System.out.println("Withdrawal failed: " + e.getMessage());
        }
    }

    private void transfer() {
        System.out.println("From:");
        Account from = pickAccount();
        if (from == null) return;
        System.out.println("To:");
        Account to = pickAccount();
        if (to == null) return;
        if (from.getAccountNumber() == to.getAccountNumber()) {
            System.out.println("Cannot transfer to the same account.");
            return;
        }
        double amount = readDouble("Transfer amount: ");
        try {
            bank.transfer(from, to, amount);
            System.out.println("Transfer complete.");
        } catch (InsufficientFundsException | IllegalArgumentException e) {
            System.out.println("Transfer failed: " + e.getMessage());
        }
    }

    private void viewStatement() {
        Account account = pickAccount();
        if (account == null) return;
        System.out.println(account);
        List<Transaction> history = account.getHistory();
        if (history.isEmpty()) {
            System.out.println("No transactions yet.");
        } else {
            history.forEach(System.out::println);
        }
    }

    private void applyInterest() {
        bank.applyMonthlyInterestToAll();
        System.out.println("Interest applied to all eligible accounts.");
    }

    private void listCustomersAndAccounts() {
        if (bank.getCustomers().isEmpty()) {
            System.out.println("No customers yet.");
            return;
        }
        for (Customer customer : bank.getCustomers()) {
            System.out.println(customer);
            for (Account account : customer.getAccounts()) {
                System.out.println("   " + account);
            }
        }
    }

    // ---- helpers ----

    private Customer pickCustomer() {
        if (bank.getCustomers().isEmpty()) {
            System.out.println("No customers yet - create one first.");
            return null;
        }
        listCustomersAndAccounts();
        int id = readInt("Enter customer ID: ");
        return bank.getCustomers().stream()
                .filter(c -> c.getCustomerId() == id)
                .findFirst()
                .orElseGet(() -> {
                    System.out.println("Customer not found.");
                    return null;
                });
    }

    private Account pickAccount() {
        if (bank.getAllAccounts().isEmpty()) {
            System.out.println("No accounts yet - open one first.");
            return null;
        }
        int number = readInt("Enter account number: ");
        Optional<Account> account = bank.findAccount(number);
        if (account.isEmpty()) {
            System.out.println("Account not found.");
            return null;
        }
        return account.get();
    }

    private void seedDemoData() {
        Customer alice = new Customer("Alice Johnson");
        alice.addAccount(new SavingsAccount("Alice Johnson", 500, 0.03));
        bank.addCustomer(alice);

        Customer bob = new Customer("Bob Smith");
        bob.addAccount(new CurrentAccount("Bob Smith", 200, 300));
        bank.addCustomer(bob);
    }

    private String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a whole number.");
            }
        }
    }

    private double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Double.parseDouble(input);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a number.");
            }
        }
    }
}
