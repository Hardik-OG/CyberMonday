package com.cybermonday.dao;

import com.cybermonday.model.CartItem;
import com.cybermonday.model.Order;
import com.cybermonday.model.OrderItem;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles atomic order placement, stock deduction, and order history queries.
 */
public class OrderDAO {

    private final CartDAO cartDAO = new CartDAO();

    /**
     * Places an order atomically inside a JDBC transaction:
     * 1. Validates and deducts product stock using conditional update (prevents overselling).
     * 2. Inserts order header into `orders`.
     * 3. Batch-inserts line items into `order_items`.
     * 4. Clears persisted cart items for the user (if any).
     */
    public Order placeOrder(int userId, List<CartItem> items, BigDecimal totalAmount) throws SQLException {
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Cannot place an order with an empty cart.");
        }

        try (Connection con = DBConnection.getConnection()) {
            boolean previousAutoCommit = con.getAutoCommit();
            con.setAutoCommit(false);

            try {
                String stockSql = "UPDATE products SET stock = stock - ? WHERE id = ? AND stock >= ?";
                try (PreparedStatement stockPs = con.prepareStatement(stockSql)) {
                    for (CartItem item : items) {
                        if (item.getQuantity() <= 0 || item.getProduct() == null) {
                            throw new IllegalArgumentException("Invalid cart item quantity.");
                        }
                        stockPs.setInt(1, item.getQuantity());
                        stockPs.setInt(2, item.getProductId());
                        stockPs.setInt(3, item.getQuantity());
                        int updated = stockPs.executeUpdate();
                        if (updated == 0) {
                            throw new IllegalStateException(
                                    "Insufficient stock for \"" + item.getProduct().getName() + "\"."
                            );
                        }
                    }
                }

                Order order = new Order();
                order.setUserId(userId);
                order.setTotalAmount(totalAmount);
                order.setStatus("CONFIRMED");

                String orderSql = "INSERT INTO orders (user_id, total_amount, status) VALUES (?, ?, ?)";
                try (PreparedStatement orderPs = con.prepareStatement(orderSql, Statement.RETURN_GENERATED_KEYS)) {
                    orderPs.setInt(1, userId);
                    orderPs.setBigDecimal(2, totalAmount);
                    orderPs.setString(3, "CONFIRMED");
                    orderPs.executeUpdate();

                    try (ResultSet keys = orderPs.getGeneratedKeys()) {
                        if (keys.next()) {
                            order.setId(keys.getInt(1));
                        } else {
                            throw new DAOException("Failed to obtain generated order ID.");
                        }
                    }
                }

                String itemSql = "INSERT INTO order_items (order_id, product_id, quantity, unit_price) VALUES (?, ?, ?, ?)";
                List<OrderItem> savedItems = new ArrayList<>();
                try (PreparedStatement itemPs = con.prepareStatement(itemSql)) {
                    for (CartItem cartItem : items) {
                        BigDecimal unitPrice = cartItem.getUnitPrice();
                        itemPs.setInt(1, order.getId());
                        itemPs.setInt(2, cartItem.getProductId());
                        itemPs.setInt(3, cartItem.getQuantity());
                        itemPs.setBigDecimal(4, unitPrice);
                        itemPs.addBatch();

                        OrderItem oi = new OrderItem();
                        oi.setOrderId(order.getId());
                        oi.setProductId(cartItem.getProductId());
                        oi.setProductName(cartItem.getProduct().getName());
                        oi.setQuantity(cartItem.getQuantity());
                        oi.setUnitPrice(unitPrice);
                        savedItems.add(oi);
                    }
                    itemPs.executeBatch();
                }

                cartDAO.clearCart(con, userId);
                order.setItems(savedItems);

                con.commit();
                return order;
            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            } finally {
                con.setAutoCommit(previousAutoCommit);
            }
        }
    }

    public List<Order> getOrdersByUserId(int userId) throws SQLException {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT id, user_id, total_amount, status, created_at "
                + "FROM orders WHERE user_id = ? ORDER BY created_at DESC, id DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Order order = new Order();
                    order.setId(rs.getInt("id"));
                    order.setUserId(rs.getInt("user_id"));
                    order.setTotalAmount(rs.getBigDecimal("total_amount"));
                    order.setStatus(rs.getString("status"));
                    order.setCreatedAt(rs.getTimestamp("created_at"));
                    order.setItems(getOrderItems(con, order.getId()));
                    orders.add(order);
                }
            }
        }
        return orders;
    }

    public Order getOrderByIdForUser(int orderId, int userId) throws SQLException {
        String sql = "SELECT id, user_id, total_amount, status, created_at "
                + "FROM orders WHERE id = ? AND user_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, orderId);
            ps.setInt(2, userId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Order order = new Order();
                    order.setId(rs.getInt("id"));
                    order.setUserId(rs.getInt("user_id"));
                    order.setTotalAmount(rs.getBigDecimal("total_amount"));
                    order.setStatus(rs.getString("status"));
                    order.setCreatedAt(rs.getTimestamp("created_at"));
                    order.setItems(getOrderItems(con, order.getId()));
                    return order;
                }
            }
        }
        return null;
    }

    private List<OrderItem> getOrderItems(Connection con, int orderId) throws SQLException {
        List<OrderItem> items = new ArrayList<>();
        String sql = "SELECT oi.id, oi.order_id, oi.product_id, oi.quantity, oi.unit_price, p.name AS product_name "
                + "FROM order_items oi "
                + "LEFT JOIN products p ON oi.product_id = p.id "
                + "WHERE oi.order_id = ? ORDER BY oi.id ASC";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    OrderItem item = new OrderItem();
                    item.setId(rs.getInt("id"));
                    item.setOrderId(rs.getInt("order_id"));
                    item.setProductId(rs.getInt("product_id"));
                    item.setProductName(rs.getString("product_name"));
                    item.setQuantity(rs.getInt("quantity"));
                    item.setUnitPrice(rs.getBigDecimal("unit_price"));
                    items.add(item);
                }
            }
        }
        return items;
    }
}
