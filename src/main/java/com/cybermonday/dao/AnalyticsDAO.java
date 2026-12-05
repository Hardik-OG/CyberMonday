package com.cybermonday.dao;

import com.cybermonday.model.AnalyticsSummary;
import com.cybermonday.model.Order;
import com.cybermonday.model.Product;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Aggregation queries powering the CyberMonday Admin Analytics Dashboard.
 */
public class AnalyticsDAO {

    public AnalyticsSummary getAnalyticsSummary(int lowStockThreshold) throws SQLException {
        AnalyticsSummary summary = new AnalyticsSummary();

        try (Connection con = DBConnection.getConnection()) {
            loadOrderKpis(con, summary);
            loadCatalogKpis(con, summary);
            loadCustomerCount(con, summary);
            summary.setLowStockProducts(loadLowStockProducts(con, lowStockThreshold));
            summary.setTopSellingProducts(loadTopSellingProducts(con, 5));
            summary.setCategoryMetrics(loadCategoryMetrics(con));
            summary.setRecentOrders(loadRecentOrders(con, 8));
        }

        return summary;
    }

    private void loadOrderKpis(Connection con, AnalyticsSummary summary) throws SQLException {
        String orderSql = "SELECT COUNT(*) AS order_count, COALESCE(SUM(total_amount), 0) AS revenue FROM orders";
        try (PreparedStatement ps = con.prepareStatement(orderSql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                int count = rs.getInt("order_count");
                BigDecimal revenue = rs.getBigDecimal("revenue");
                summary.setTotalOrders(count);
                summary.setTotalRevenue(revenue);
                if (count > 0 && revenue != null) {
                    summary.setAverageOrderValue(revenue.divide(BigDecimal.valueOf(count), 2, RoundingMode.HALF_UP));
                }
            }
        }

        String unitsSql = "SELECT COALESCE(SUM(quantity), 0) AS total_units FROM order_items";
        try (PreparedStatement ps = con.prepareStatement(unitsSql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                summary.setTotalUnitsSold(rs.getInt("total_units"));
            }
        }
    }

    private void loadCatalogKpis(Connection con, AnalyticsSummary summary) throws SQLException {
        String sql = "SELECT COUNT(*) AS product_count, COALESCE(AVG(discount), 0) AS avg_discount FROM products";
        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                summary.setTotalProducts(rs.getInt("product_count"));
                BigDecimal avgDiscount = rs.getBigDecimal("avg_discount");
                if (avgDiscount != null) {
                    summary.setAverageDiscountPercent(avgDiscount.setScale(1, RoundingMode.HALF_UP));
                }
            }
        }
    }

    private void loadCustomerCount(Connection con, AnalyticsSummary summary) throws SQLException {
        String sql = "SELECT COUNT(*) AS user_count FROM users";
        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                summary.setTotalCustomers(rs.getInt("user_count"));
            }
        }
    }

    private List<Product> loadLowStockProducts(Connection con, int threshold) throws SQLException {
        List<Product> list = new ArrayList<>();
        String sql = "SELECT p.id, p.name, p.description, p.price, p.discount, p.stock, p.category_id, p.image, c.name AS category_name "
                + "FROM products p LEFT JOIN categories c ON p.category_id = c.id "
                + "WHERE p.stock <= ? ORDER BY p.stock ASC, p.name ASC";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, threshold);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Product p = new Product();
                    p.setId(rs.getInt("id"));
                    p.setName(rs.getString("name"));
                    p.setDescription(rs.getString("description"));
                    p.setPrice(rs.getDouble("price"));
                    p.setDiscount(rs.getDouble("discount"));
                    p.setStock(rs.getInt("stock"));
                    int catId = rs.getInt("category_id");
                    if (!rs.wasNull()) {
                        p.setCategoryId(catId);
                    }
                    p.setImage(rs.getString("image"));
                    p.setCategoryName(rs.getString("category_name"));
                    list.add(p);
                }
            }
        }
        return list;
    }

    private List<AnalyticsSummary.ProductSalesMetric> loadTopSellingProducts(Connection con, int limit) throws SQLException {
        List<AnalyticsSummary.ProductSalesMetric> list = new ArrayList<>();
        String sql = "SELECT p.id, p.name, COALESCE(c.name, 'Uncategorized') AS category_name, "
                + "p.stock, COALESCE(SUM(oi.quantity), 0) AS units_sold, "
                + "COALESCE(SUM(oi.quantity * oi.unit_price), 0) AS revenue "
                + "FROM products p "
                + "LEFT JOIN categories c ON p.category_id = c.id "
                + "LEFT JOIN order_items oi ON p.id = oi.product_id "
                + "GROUP BY p.id, p.name, c.name, p.stock "
                + "ORDER BY units_sold DESC, revenue DESC, p.id ASC "
                + "LIMIT ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    AnalyticsSummary.ProductSalesMetric m = new AnalyticsSummary.ProductSalesMetric();
                    m.setProductId(rs.getInt("id"));
                    m.setProductName(rs.getString("name"));
                    m.setCategoryName(rs.getString("category_name"));
                    m.setRemainingStock(rs.getInt("stock"));
                    m.setUnitsSold(rs.getInt("units_sold"));
                    m.setRevenue(rs.getBigDecimal("revenue"));
                    list.add(m);
                }
            }
        }
        return list;
    }

    private List<AnalyticsSummary.CategoryMetric> loadCategoryMetrics(Connection con) throws SQLException {
        List<AnalyticsSummary.CategoryMetric> list = new ArrayList<>();
        String sql = "SELECT COALESCE(c.name, 'Uncategorized') AS category_name, "
                + "COUNT(DISTINCT p.id) AS product_count, "
                + "COALESCE(SUM(oi.quantity), 0) AS units_sold, "
                + "COALESCE(SUM(oi.quantity * oi.unit_price), 0) AS revenue "
                + "FROM categories c "
                + "LEFT JOIN products p ON c.id = p.category_id "
                + "LEFT JOIN order_items oi ON p.id = oi.product_id "
                + "GROUP BY c.id, c.name "
                + "ORDER BY revenue DESC, product_count DESC, c.name ASC";

        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                AnalyticsSummary.CategoryMetric m = new AnalyticsSummary.CategoryMetric();
                m.setCategoryName(rs.getString("category_name"));
                m.setProductCount(rs.getInt("product_count"));
                m.setUnitsSold(rs.getInt("units_sold"));
                m.setRevenue(rs.getBigDecimal("revenue"));
                list.add(m);
            }
        }
        return list;
    }

    private List<Order> loadRecentOrders(Connection con, int limit) throws SQLException {
        List<Order> list = new ArrayList<>();
        String sql = "SELECT o.id, o.user_id, u.name AS customer_name, o.total_amount, o.status, o.created_at "
                + "FROM orders o "
                + "LEFT JOIN users u ON o.user_id = u.id "
                + "ORDER BY o.created_at DESC, o.id DESC LIMIT ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Order order = new Order();
                    order.setId(rs.getInt("id"));
                    order.setUserId(rs.getInt("user_id"));
                    order.setCustomerName(rs.getString("customer_name"));
                    order.setTotalAmount(rs.getBigDecimal("total_amount"));
                    order.setStatus(rs.getString("status"));
                    order.setCreatedAt(rs.getTimestamp("created_at"));
                    list.add(order);
                }
            }
        }
        return list;
    }
}
