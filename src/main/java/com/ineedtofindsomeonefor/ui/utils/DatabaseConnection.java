package com.ineedtofindsomeonefor.ui.utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Optional JDBC connection helper for MySQL-backed tooling. */
public final class DatabaseConnection {

    private DatabaseConnection() {
    }

    /**
     * Opens a connection using DB_URL, DB_USERNAME, and DB_PASSWORD from the
     * current process environment.
     *
     * @throws IllegalStateException if any required environment variable is missing or blank
     * @throws SQLException if the configured MySQL connection cannot be opened
     */
    public static Connection openConnection() throws SQLException {
        String url = requiredEnvironmentVariable("DB_URL");
        String username = requiredEnvironmentVariable("DB_USERNAME");
        String password = requiredEnvironmentVariable("DB_PASSWORD");
        return DriverManager.getConnection(url, username, password);
    }

    private static String requiredEnvironmentVariable(String name) {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Required environment variable is missing or blank: " + name);
        }
        return value;
    }
}
