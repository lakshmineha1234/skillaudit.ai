package com.skillaudit.jdbccrud;

import java.io.PrintStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

/** Console entry point: a text menu doing CRUD on the bank_account table over JDBC. */
public class AccountCliApp {

    private final AccountDAO dao = new AccountDAO();
    private final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        new AccountCliApp().run();
    }

    private void run() {
        System.out.println("=== Bank Account CRUD (JDBC + MySQL) ===");
        boolean running = true;
        while (running) {
            printMenu();
            switch (readInt("Choose an option: ")) {
                case 1 -> createAccount();
                case 2 -> listAccounts();
                case 3 -> findAccount();
                case 4 -> updateAccount();
                case 5 -> deleteAccount();
                case 0 -> running = false;
                default -> System.out.println("Invalid option, try again.");
            }
        }
        System.out.println("Goodbye!");
    }

    private void printMenu() {
        System.out.println("""

                --- Menu ---
                1. Create account
                2. List all accounts
                3. Find account by ID
                4. Update account
                5. Delete account
                0. Exit""");
    }

    private void createAccount() {
        String name = readLine("Account holder name: ");
        String type = readLine("Account type (SAVINGS/CURRENT): ");
        BigDecimal balance = readBigDecimal("Opening balance: ");
        try {
            Account created = dao.create(name, type, balance);
            System.out.println("Created " + created);
        } catch (SQLException e) {
            System.out.println("Create failed: " + e.getMessage());
        }
    }

    private void listAccounts() {
        try {
            List<Account> accounts = dao.findAll();
            if (accounts.isEmpty()) {
                System.out.println("No accounts yet.");
            } else {
                accounts.forEach(System.out::println);
            }
        } catch (SQLException e) {
            System.out.println("List failed: " + e.getMessage());
        }
    }

    private void findAccount() {
        int id = readInt("Account ID: ");
        try {
            Optional<Account> account = dao.findById(id);
            System.out.println(account.isPresent() ? account.get() : "No account with ID " + id);
        } catch (SQLException e) {
            System.out.println("Lookup failed: " + e.getMessage());
        }
    }

    private void updateAccount() {
        int id = readInt("Account ID to update: ");
        String name = readLine("New account holder name: ");
        String type = readLine("New account type (SAVINGS/CURRENT): ");
        BigDecimal balance = readBigDecimal("New balance: ");
        try {
            boolean updated = dao.update(id, name, type, balance);
            System.out.println(updated ? "Updated." : "No account with ID " + id);
        } catch (SQLException e) {
            System.out.println("Update failed: " + e.getMessage());
        }
    }

    private void deleteAccount() {
        int id = readInt("Account ID to delete: ");
        try {
            boolean deleted = dao.delete(id);
            System.out.println(deleted ? "Deleted." : "No account with ID " + id);
        } catch (SQLException e) {
            System.out.println("Delete failed: " + e.getMessage());
        }
    }

    // ---- input helpers ----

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

    private BigDecimal readBigDecimal(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return new BigDecimal(input);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a number.");
            }
        }
    }
}
