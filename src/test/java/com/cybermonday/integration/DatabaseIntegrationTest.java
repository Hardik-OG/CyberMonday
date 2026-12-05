package com.cybermonday.integration;

import com.cybermonday.dao.AnalyticsDAO;
import com.cybermonday.dao.CategoryDAO;
import com.cybermonday.dao.DBConnection;
import com.cybermonday.dao.ProductDAO;
import com.cybermonday.model.AnalyticsSummary;
import com.cybermonday.model.Category;
import com.cybermonday.model.Product;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Live MySQL integration tests against the `cyber_monday` database.
 * Prerequisites:
 * 1. MySQL 8+ running on localhost:3306 with `cyber_monday` schema loaded.
 * 2. Environment variables `CYBERMONDAY_DB_USER` and `CYBERMONDAY_DB_PASSWORD` configured.
 */
@Tag("integration")
class DatabaseIntegrationTest {

    @Test
    @DisplayName("Live MySQL: ProductDAO, CategoryDAO, and AnalyticsDAO query cyber_monday successfully")
    void liveDatabaseIntegrationCheck() throws Exception {
        Assumptions.assumeTrue(
                DBConnection.checkConnection(),
                "Skipping live MySQL integration test because CYBERMONDAY_DB_USER/PASSWORD are not configured or MySQL is unreachable."
        );

        ProductDAO productDAO = new ProductDAO();
        CategoryDAO categoryDAO = new CategoryDAO();
        AnalyticsDAO analyticsDAO = new AnalyticsDAO();

        List<Category> categories = categoryDAO.getAllCategories();
        assertNotNull(categories);

        List<Product> products = productDAO.getAllProducts();
        assertNotNull(products);

        if (!products.isEmpty()) {
            Product first = productDAO.getProductById(products.get(0).getId());
            assertNotNull(first);
            assertEquals(products.get(0).getId(), first.getId());
        }

        assertNull(productDAO.getProductById(-1), "Non-existent product ID should return null");

        AnalyticsSummary summary = analyticsDAO.getAnalyticsSummary(5);
        assertNotNull(summary);
        assertTrue(summary.getTotalProducts() >= 0);
    }
}
