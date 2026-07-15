package com.skillaudit.jdbccrud;

import java.math.BigDecimal;

/** Plain data holder mirroring a row in the employee table. */
public class Employee {

    private final int id;
    private final String name;
    private final String email;
    private final String department;
    private final BigDecimal salary;

    public Employee(int id, String name, String email, String department, BigDecimal salary) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.department = department;
        this.salary = salary;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getDepartment() {
        return department;
    }

    public BigDecimal getSalary() {
        return salary;
    }

    @Override
    public String toString() {
        return String.format("[%d] %-20s %-25s %-15s $%.2f", id, name, email, department, salary);
    }
}
