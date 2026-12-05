package com.cybermonday.dao;

import com.cybermonday.model.Product;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for products catalog queries, category joins, and recommendations.
 */
public class ProductDAO {

    private static final String BASE_SELECT =
            "SELECT p.id, p.name, p.description, p.price, p.discount, p.stock, "
                    + "p.category_id, p.image, c.name AS category_name "
                    + "FROM products p "
                    + "LEFT JOIN categories c ON p.category_id = c.id ";

    public List<Product> getAllProducts() throws SQLException {
        List<Product> products = new ArrayList<>();
        String sqlWithCategories = BASE_SELECT + "ORDER BY p.id ASC";
        String fallbackSql = "SELECT id, name, description, price, discount, stock FROM products ORDER BY id ASC";

        try (Connection con = DBConnection.getConnection()) {
            try (PreparedStatement ps = con.prepareStatement(sqlWithCategories);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    products.add(mapProductFromResultSet(rs, true));
                }
                return products;
            } catch (SQLException ex) {
                try (PreparedStatement ps = con.prepareStatement(fallbackSql);
                     ResultSet rs = ps.executeQuery()) {

                    while (rs.next()) {
                        products.add(mapProductFromResultSet(rs, false));
                    }
                    return products;
                }
            }
        }
    }

    public Product getProductById(int id) throws SQLException {
        String sql = BASE_SELECT + "WHERE p.id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapProductFromResultSet(rs, true);
                }
            }
        }
        return null;
    }

    public List<Product> getRelatedProducts(int excludeProductId, Integer categoryId, int limit) throws SQLException {
        List<Product> related = new ArrayList<>();
        int safeLimit = Math.max(1, Math.min(limit, 12));

        String sql = BASE_SELECT
                + "WHERE p.id <> ? AND p.stock > 0 "
                + "ORDER BY (CASE WHEN p.category_id = ? THEN 0 ELSE 1 END), p.discount DESC, p.id ASC "
                + "LIMIT ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, excludeProductId);
            ps.setInt(2, categoryId != null ? categoryId : -1);
            ps.setInt(3, safeLimit);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    related.add(mapProductFromResultSet(rs, true));
                }
            }
        }
        return related;
    }

    public List<Product> getTopDealProducts(int limit) throws SQLException {
        List<Product> deals = new ArrayList<>();
        int safeLimit = Math.max(1, Math.min(limit, 12));

        String sql = BASE_SELECT
                + "WHERE p.stock > 0 "
                + "ORDER BY p.discount DESC, p.id ASC "
                + "LIMIT ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, safeLimit);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    deals.add(mapProductFromResultSet(rs, true));
                }
            }
        }
        return deals;
    }

    private Product mapProductFromResultSet(ResultSet rs, boolean hasCategoryAndImage) throws SQLException {
        Product p = new Product();
        p.setId(rs.getInt("id"));
        p.setName(rs.getString("name"));
        p.setDescription(rs.getString("description"));
        p.setPrice(rs.getDouble("price"));
        p.setDiscount(rs.getDouble("discount"));
        p.setStock(rs.getInt("stock"));

        if (hasCategoryAndImage) {
            try {
                int catId = rs.getInt("category_id");
                if (!rs.wasNull()) {
                    p.setCategoryId(catId);
                }
            } catch (SQLException ignored) { }

            try {
                p.setImage(rs.getString("image"));
            } catch (SQLException ignored) { }

            try {
                p.setCategoryName(rs.getString("category_name"));
            } catch (SQLException ignored) { }
        }
        return p;
    }
}
