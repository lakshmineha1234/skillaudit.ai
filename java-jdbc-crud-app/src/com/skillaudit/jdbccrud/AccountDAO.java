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
 * All CRUD access to the bank_account table. Every query uses a
 * PreparedStatement, so user input is always bound as a parameter and
 * never concatenated into SQL text. Every Connection/Statement/ResultSet
 * is opened in a try-with-resources block so it is always closed, even
 * if the query throws.
 */
public class AccountDAO {

    public Account create(String accountHolderName, String accountType, BigDecimal balance) throws SQLException {
        String sql = "INSERT INTO bank_account (account_holder_name, account_type, balance) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.get();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, accountHolderName);
            stmt.setString(2, accountType);
            stmt.setBigDecimal(3, balance);
            stmt.executeUpdate();
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                keys.next();
                int id = keys.getInt(1);
                return new Account(id, accountHolderName, accountType, balance);
            }
        }
    }

    public Optional<Account> findById(int id) throws SQLException {
        String sql = "SELECT id, account_holder_name, account_type, balance FROM bank_account WHERE id = ?";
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

    public List<Account> findAll() throws SQLException {
        String sql = "SELECT id, account_holder_name, account_type, balance FROM bank_account ORDER BY id";
        List<Account> accounts = new ArrayList<>();
        try (Connection conn = DBConnection.get();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                accounts.add(mapRow(rs));
            }
        }
        return accounts;
    }

    public boolean update(int id, String accountHolderName, String accountType, BigDecimal balance) throws SQLException {
        String sql = "UPDATE bank_account SET account_holder_name = ?, account_type = ?, balance = ? WHERE id = ?";
        try (Connection conn = DBConnection.get();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, accountHolderName);
            stmt.setString(2, accountType);
            stmt.setBigDecimal(3, balance);
            stmt.setInt(4, id);
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM bank_account WHERE id = ?";
        try (Connection conn = DBConnection.get();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        }
    }

    private Account mapRow(ResultSet rs) throws SQLException {
        return new Account(
                rs.getInt("id"),
                rs.getString("account_holder_name"),
                rs.getString("account_type"),
                rs.getBigDecimal("balance"));
    }
}
