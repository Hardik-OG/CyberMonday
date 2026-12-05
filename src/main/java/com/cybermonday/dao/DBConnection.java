package com.cybermonday.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static final String DEFAULT_URL = "jdbc:mysql://localhost:3306/cyber_monday?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";

    private static String getEnvOrProperty(String envKey, String propKey, String defaultValue) {
        String val = System.getenv(envKey);
        if (val != null && !val.isBlank()) {
            return val.trim();
        }
        val = System.getProperty(propKey);
        if (val != null && !val.isBlank()) {
            return val.trim();
        }
        return defaultValue;
    }

    public static String getUrl() {
        return getEnvOrProperty("CYBERMONDAY_DB_URL", "cybermonday.db.url", DEFAULT_URL);
    }

    public static String getUser() {
        return getEnvOrProperty("CYBERMONDAY_DB_USER", "cybermonday.db.user", null);
    }

    public static String getPassword() {
        return getEnvOrProperty("CYBERMONDAY_DB_PASSWORD", "cybermonday.db.password", null);
    }

    public static Connection getConnection() throws SQLException {
        String user = getUser();
        String password = getPassword();

        if (user == null || user.isBlank() || password == null) {
            throw new SQLException(
                    "Database credentials are not configured. Please set the environment variables "
                            + "CYBERMONDAY_DB_USER and CYBERMONDAY_DB_PASSWORD (or JVM properties "
                            + "-Dcybermonday.db.user and -Dcybermonday.db.password)."
            );
        }

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL JDBC Driver not found on classpath. Check mysql-connector-j in pom.xml.", e);
        }

        try {
            return DriverManager.getConnection(getUrl(), user, password);
        } catch (SQLException e) {
            throw new SQLException("Failed to connect to MySQL database at '" + getUrl() + "' for user '" + user + "': " + e.getMessage(), e);
        }
    }

    /**
     * Diagnostic helper to verify whether database connectivity is active.
     */
    public static boolean checkConnection() {
        try (Connection con = getConnection()) {
            return con != null && !con.isClosed();
        } catch (Exception e) {
            return false;
        }
    }
}
