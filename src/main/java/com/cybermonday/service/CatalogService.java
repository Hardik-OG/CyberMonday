package com.cybermonday.service;

import com.cybermonday.dao.CategoryDAO;
import com.cybermonday.dao.ProductDAO;
import com.cybermonday.model.Category;
import com.cybermonday.model.Product;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Business logic for storefront catalog browsing, sorting, recommendations, and recently viewed items.
 */
public class CatalogService {

    private final ProductDAO productDAO;
    private final CategoryDAO categoryDAO;

    public CatalogService() {
        this(new ProductDAO(), new CategoryDAO());
    }

    public CatalogService(ProductDAO productDAO, CategoryDAO categoryDAO) {
        this.productDAO = productDAO;
        this.categoryDAO = categoryDAO;
    }

    public List<Product> getAllProducts(String sortBy) throws SQLException {
        List<Product> products = new ArrayList<>(productDAO.getAllProducts());
        sortProducts(products, sortBy);
        return products;
    }

    public List<Category> getAllCategories() throws SQLException {
        return categoryDAO.getAllCategories();
    }

    public Product getProductById(int id) throws SQLException, ValidationException {
        if (id <= 0) {
            throw new ValidationException("Invalid product ID.");
        }
        return productDAO.getProductById(id);
    }

    public List<Product> getFeaturedDeals(List<Product> products, int limit) {
        if (products == null || products.isEmpty() || limit <= 0) {
            return List.of();
        }
        return products.stream()
                .filter(Product::isInStock)
                .sorted(Comparator.comparingDouble(Product::getDiscount).reversed()
                        .thenComparingInt(Product::getId))
                .limit(limit)
                .toList();
    }

    public List<Product> getRelatedProducts(Product currentProduct, int limit) throws SQLException {
        if (currentProduct == null) {
            return List.of();
        }
        return productDAO.getRelatedProducts(currentProduct.getId(), currentProduct.getCategoryId(), limit);
    }

    public List<Product> resolveRecentlyViewed(List<Integer> recentIds, List<Product> allProducts, int limit) {
        if (recentIds == null || recentIds.isEmpty() || allProducts == null || allProducts.isEmpty()) {
            return List.of();
        }
        Map<Integer, Product> byId = new LinkedHashMap<>();
        for (Product p : allProducts) {
            byId.put(p.getId(), p);
        }
        List<Product> result = new ArrayList<>();
        for (Integer id : recentIds) {
            Product match = byId.get(id);
            if (match != null) {
                result.add(match);
                if (result.size() >= limit) {
                    break;
                }
            }
        }
        return result;
    }

    public void sortProducts(List<Product> products, String sortBy) {
        if (products == null || sortBy == null || sortBy.isBlank()) {
            return;
        }
        String key = sortBy.trim().toLowerCase(Locale.ROOT);
        switch (key) {
            case "price-asc" -> products.sort(
                    Comparator.comparing(Product::getDiscountedPriceDecimal)
                            .thenComparingInt(Product::getId)
            );
            case "price-desc" -> products.sort(
                    Comparator.comparing(Product::getDiscountedPriceDecimal).reversed()
                            .thenComparingInt(Product::getId)
            );
            case "discount-desc" -> products.sort(
                    Comparator.comparingDouble(Product::getDiscount).reversed()
                            .thenComparingInt(Product::getId)
            );
            case "name-asc" -> products.sort(
                    Comparator.comparing(p -> p.getName() == null ? "" : p.getName().toLowerCase(Locale.ROOT))
            );
            default -> {
                // Keep default catalog order
            }
        }
    }
}
