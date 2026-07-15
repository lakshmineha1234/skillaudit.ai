package com.skillaudit.jdbccrud;

import java.io.PrintStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

/** Console entry point: a text menu doing CRUD on the employee table over JDBC. */
public class EmployeeCliApp {

    private final EmployeeDAO dao = new EmployeeDAO();
    private final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        new EmployeeCliApp().run();
    }

    private void run() {
        System.out.println("=== Employee CRUD (JDBC + MySQL) ===");
        boolean running = true;
        while (running) {
            printMenu();
            switch (readInt("Choose an option: ")) {
                case 1 -> createEmployee();
                case 2 -> listEmployees();
                case 3 -> findEmployee();
                case 4 -> updateEmployee();
                case 5 -> deleteEmployee();
                case 0 -> running = false;
                default -> System.out.println("Invalid option, try again.");
            }
        }
        System.out.println("Goodbye!");
    }

    private void printMenu() {
        System.out.println("""

                --- Menu ---
                1. Create employee
                2. List all employees
                3. Find employee by ID
                4. Update employee
                5. Delete employee
                0. Exit""");
    }

    private void createEmployee() {
        String name = readLine("Name: ");
        String email = readLine("Email: ");
        String department = readLine("Department: ");
        BigDecimal salary = readBigDecimal("Salary: ");
        try {
            Employee created = dao.create(name, email, department, salary);
            System.out.println("Created " + created);
        } catch (SQLException e) {
            System.out.println("Create failed: " + e.getMessage());
        }
    }

    private void listEmployees() {
        try {
            List<Employee> employees = dao.findAll();
            if (employees.isEmpty()) {
                System.out.println("No employees yet.");
            } else {
                employees.forEach(System.out::println);
            }
        } catch (SQLException e) {
            System.out.println("List failed: " + e.getMessage());
        }
    }

    private void findEmployee() {
        int id = readInt("Employee ID: ");
        try {
            Optional<Employee> employee = dao.findById(id);
            System.out.println(employee.isPresent() ? employee.get() : "No employee with ID " + id);
        } catch (SQLException e) {
            System.out.println("Lookup failed: " + e.getMessage());
        }
    }

    private void updateEmployee() {
        int id = readInt("Employee ID to update: ");
        String name = readLine("New name: ");
        String email = readLine("New email: ");
        String department = readLine("New department: ");
        BigDecimal salary = readBigDecimal("New salary: ");
        try {
            boolean updated = dao.update(id, name, email, department, salary);
            System.out.println(updated ? "Updated." : "No employee with ID " + id);
        } catch (SQLException e) {
            System.out.println("Update failed: " + e.getMessage());
        }
    }

    private void deleteEmployee() {
        int id = readInt("Employee ID to delete: ");
        try {
            boolean deleted = dao.delete(id);
            System.out.println(deleted ? "Deleted." : "No employee with ID " + id);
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
