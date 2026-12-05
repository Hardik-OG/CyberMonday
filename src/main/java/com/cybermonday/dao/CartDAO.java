package com.cybermonday.dao;

import com.cybermonday.model.Cart;
import com.cybermonday.model.CartItem;
import com.cybermonday.model.Product;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Persists authenticated user shopping carts in MySQL (`cart` and `cart_items` tables).
 */
public class CartDAO {

    public int getOrCreateCartId(Connection con, int userId) throws SQLException {
        String findSql = "SELECT id FROM cart WHERE user_id = ?";
        try (PreparedStatement ps = con.prepareStatement(findSql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id");
                }
            }
        }

        String insertSql = "INSERT INTO cart (user_id) VALUES (?)";
        try (PreparedStatement ps = con.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, userId);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new DAOException("Unable to initialize cart for user ID " + userId);
    }

    public Cart getCartByUserId(int userId) throws SQLException {
        Cart cart = new Cart();
        cart.setUserId(userId);

        String sql = "SELECT c.id AS cart_id, c.created_at, ci.id AS item_id, ci.quantity, "
                + "p.id AS product_id, p.name, p.description, p.price, p.discount, p.stock, "
                + "p.category_id, p.image, cat.name AS category_name "
                + "FROM cart c "
                + "LEFT JOIN cart_items ci ON c.id = ci.cart_id "
                + "LEFT JOIN products p ON ci.product_id = p.id "
                + "LEFT JOIN categories cat ON p.category_id = cat.id "
                + "WHERE c.user_id = ? "
                + "ORDER BY ci.id ASC";

        List<CartItem> items = new ArrayList<>();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    if (cart.getId() == 0) {
                        cart.setId(rs.getInt("cart_id"));
                        cart.setCreatedAt(rs.getTimestamp("created_at"));
                    }
                    int itemId = rs.getInt("item_id");
                    if (!rs.wasNull() && itemId > 0) {
                        Product product = new Product();
                        product.setId(rs.getInt("product_id"));
                        product.setName(rs.getString("name"));
                        product.setDescription(rs.getString("description"));
                        product.setPrice(rs.getDouble("price"));
                        product.setDiscount(rs.getDouble("discount"));
                        product.setStock(rs.getInt("stock"));
                        int catId = rs.getInt("category_id");
                        if (!rs.wasNull()) {
                            product.setCategoryId(catId);
                        }
                        product.setImage(rs.getString("image"));
                        product.setCategoryName(rs.getString("category_name"));

                        CartItem item = new CartItem();
                        item.setId(itemId);
                        item.setCartId(cart.getId());
                        item.setProductId(product.getId());
                        item.setQuantity(rs.getInt("quantity"));
                        item.setProduct(product);
                        items.add(item);
                    }
                }
            }
        }
        cart.setItems(items);
        return cart;
    }

    public void addOrIncrementItem(int userId, int productId, int quantityToAdd, int maxStock) throws SQLException {
        if (quantityToAdd <= 0) {
            return;
        }

        try (Connection con = DBConnection.getConnection()) {
            boolean previousAutoCommit = con.getAutoCommit();
            con.setAutoCommit(false);
            try {
                int cartId = getOrCreateCartId(con, userId);

                String selectSql = "SELECT id, quantity FROM cart_items WHERE cart_id = ? AND product_id = ?";
                Integer existingItemId = null;
                int existingQty = 0;

                try (PreparedStatement ps = con.prepareStatement(selectSql)) {
                    ps.setInt(1, cartId);
                    ps.setInt(2, productId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            existingItemId = rs.getInt("id");
                            existingQty = rs.getInt("quantity");
                        }
                    }
                }

                int targetQty = Math.min(maxStock, existingQty + quantityToAdd);
                if (targetQty <= 0) {
                    con.commit();
                    return;
                }

                if (existingItemId != null) {
                    String updateSql = "UPDATE cart_items SET quantity = ? WHERE id = ?";
                    try (PreparedStatement ps = con.prepareStatement(updateSql)) {
                        ps.setInt(1, targetQty);
                        ps.setInt(2, existingItemId);
                        ps.executeUpdate();
                    }
                } else {
                    String insertSql = "INSERT INTO cart_items (cart_id, product_id, quantity) VALUES (?, ?, ?)";
                    try (PreparedStatement ps = con.prepareStatement(insertSql)) {
                        ps.setInt(1, cartId);
                        ps.setInt(2, productId);
                        ps.setInt(3, targetQty);
                        ps.executeUpdate();
                    }
                }
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            } finally {
                con.setAutoCommit(previousAutoCommit);
            }
        }
    }

    public void updateItemQuantity(int userId, int productId, int quantity) throws SQLException {
        if (quantity <= 0) {
            removeItem(userId, productId);
            return;
        }

        String sql = "UPDATE cart_items ci "
                + "INNER JOIN cart c ON ci.cart_id = c.id "
                + "SET ci.quantity = ? "
                + "WHERE c.user_id = ? AND ci.product_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, quantity);
            ps.setInt(2, userId);
            ps.setInt(3, productId);
            ps.executeUpdate();
        }
    }

    public void removeItem(int userId, int productId) throws SQLException {
        String sql = "DELETE ci FROM cart_items ci "
                + "INNER JOIN cart c ON ci.cart_id = c.id "
                + "WHERE c.user_id = ? AND ci.product_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setInt(2, productId);
            ps.executeUpdate();
        }
    }

    public void clearCart(Connection con, int userId) throws SQLException {
        String sql = "DELETE ci FROM cart_items ci "
                + "INNER JOIN cart c ON ci.cart_id = c.id "
                + "WHERE c.user_id = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.executeUpdate();
        }
    }

    public void clearCart(int userId) throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            clearCart(con, userId);
        }
    }
}
