package com.cybermonday.dao;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests verifying database error propagation and diagnostic behavior
 * when credentials or MySQL server are unavailable.
 */
public class ProductDAOTest {

    @Test
    @DisplayName("DBConnection and DAOs propagate descriptive SQLException instead of silently failing")
    public void testDatabaseErrorHandlingWithoutCredentials() {
        String prevUser = System.getProperty("cybermonday.db.user");
        String prevPass = System.getProperty("cybermonday.db.password");
        String prevUrl = System.getProperty("cybermonday.db.url");

        try {
            if (System.getenv("CYBERMONDAY_DB_USER") == null) {
                System.clearProperty("cybermonday.db.user");
                System.clearProperty("cybermonday.db.password");

                SQLException ex = assertThrows(SQLException.class, DBConnection::getConnection);
                assertTrue(ex.getMessage().contains("CYBERMONDAY_DB_USER"),
                        "Exception message should guide operator to set CYBERMONDAY_DB_USER");
                assertFalse(DBConnection.checkConnection());

                ProductDAO productDAO = new ProductDAO();
                CategoryDAO categoryDAO = new CategoryDAO();
                assertThrows(SQLException.class, productDAO::getAllProducts);
                assertThrows(SQLException.class, categoryDAO::getAllCategories);
            } else {
                // If environment variables are configured, verify URL configuration is non-blank
                assertNotNull(DBConnection.getUrl());
                assertFalse(DBConnection.getUrl().isBlank());
            }
        } finally {
            restoreProperty("cybermonday.db.user", prevUser);
            restoreProperty("cybermonday.db.password", prevPass);
            restoreProperty("cybermonday.db.url", prevUrl);
        }
    }

    private void restoreProperty(String key, String value) {
        if (value == null) {
            System.clearProperty(key);
        } else {
            System.setProperty(key, value);
        }
    }
}
