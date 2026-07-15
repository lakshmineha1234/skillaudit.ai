package com.skillaudit.jdbccrud;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * All CRUD access to the employee table. Every query uses a
 * PreparedStatement, so user input is always bound as a parameter and
 * never concatenated into SQL text. Every Connection/Statement/ResultSet
 * is opened in a try-with-resources block so it is always closed, even
 * if the query throws.
 */
public class EmployeeDAO {

    public Employee create(String name, String email, String department, BigDecimal salary) throws SQLException {
        String sql = "INSERT INTO employee (name, email, department, salary) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.get();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, name);
            stmt.setString(2, email);
            stmt.setString(3, department);
            stmt.setBigDecimal(4, salary);
            stmt.executeUpdate();
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                keys.next();
                int id = keys.getInt(1);
                return new Employee(id, name, email, department, salary);
            }
        }
    }

    public Optional<Employee> findById(int id) throws SQLException {
        String sql = "SELECT id, name, email, department, salary FROM employee WHERE id = ?";
        try (Connection conn = DBConnection.get();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        }
    }

    public List<Employee> findAll() throws SQLException {
        String sql = "SELECT id, name, email, department, salary FROM employee ORDER BY id";
        List<Employee> employees = new ArrayList<>();
        try (Connection conn = DBConnection.get();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                employees.add(mapRow(rs));
            }
        }
        return employees;
    }

    public boolean update(int id, String name, String email, String department, BigDecimal salary) throws SQLException {
        String sql = "UPDATE employee SET name = ?, email = ?, department = ?, salary = ? WHERE id = ?";
        try (Connection conn = DBConnection.get();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, name);
            stmt.setString(2, email);
            stmt.setString(3, department);
            stmt.setBigDecimal(4, salary);
            stmt.setInt(5, id);
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM employee WHERE id = ?";
        try (Connection conn = DBConnection.get();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        }
    }

    private Employee mapRow(ResultSet rs) throws SQLException {
        return new Employee(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("email"),
                rs.getString("department"),
                rs.getBigDecimal("salary"));
    }
}
