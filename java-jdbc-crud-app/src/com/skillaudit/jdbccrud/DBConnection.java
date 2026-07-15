package com.skillaudit.jdbccrud;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/** Opens a fresh JDBC connection to MySQL using credentials from db.properties. */
public final class DBConnection {

    private static final String CONFIG_FILE = "db.properties";

    private DBConnection() {
    }

    public static Connection get() throws SQLException {
        Properties props = loadProperties();
        String url = props.getProperty("db.url");
        String user = props.getProperty("db.user");
        String password = props.getProperty("db.password");
        return DriverManager.getConnection(url, user, password);
    }

    private static Properties loadProperties() {
        Properties props = new Properties();
        try (FileInputStream in = new FileInputStream(CONFIG_FILE)) {
            props.load(in);
        } catch (IOException e) {
            throw new IllegalStateException(
                    "Could not read " + CONFIG_FILE + ". Copy db.properties.example to db.properties "
                            + "and fill in your MySQL credentials.", e);
        }
        return props;
    }
}
