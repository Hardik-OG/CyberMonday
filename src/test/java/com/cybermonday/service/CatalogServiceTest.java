package com.cybermonday.service;

import com.cybermonday.dao.CategoryDAO;
import com.cybermonday.dao.ProductDAO;
import com.cybermonday.model.Category;
import com.cybermonday.model.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CatalogServiceTest {

    private CatalogService catalogService;

    @BeforeEach
    void setUp() {
        ProductDAO stubProductDAO = new ProductDAO() {
            @Override
            public List<Product> getAllProducts() {
                return List.of(
                        new Product(1, "Wireless Headphones", "Audio", 10000.0, 20.0, 10, 1, null),
                        new Product(2, "Budget Lamp", "Light", 1000.0, 50.0, 0, 3, null),
                        new Product(3, "Running Shoes", "Sport", 3000.0, 10.0, 5, 2, null)
                );
            }

            @Override
            public Product getProductById(int id) {
                return getAllProducts().stream().filter(p -> p.getId() == id).findFirst().orElse(null);
            }
        };

        CategoryDAO stubCategoryDAO = new CategoryDAO() {
            @Override
            public List<Category> getAllCategories() {
                return List.of(new Category(1, "Technology"), new Category(2, "Fashion"));
            }
        };

        catalogService = new CatalogService(stubProductDAO, stubCategoryDAO);
    }

    @Test
    @DisplayName("CatalogService sorts products by discounted price ascending and descending")
    void sortingOrdersProductsCorrectly() throws Exception {
        List<Product> asc = catalogService.getAllProducts("price-asc");
        assertEquals(2, asc.get(0).getId()); // 1000 * 0.5 = 500
        assertEquals(3, asc.get(1).getId()); // 3000 * 0.9 = 2700
        assertEquals(1, asc.get(2).getId()); // 10000 * 0.8 = 8000

        List<Product> desc = catalogService.getAllProducts("price-desc");
        assertEquals(1, desc.get(0).getId());
        assertEquals(2, desc.get(2).getId());
    }

    @Test
    @DisplayName("Featured deals exclude out-of-stock products and prioritize highest discount")
    void featuredDealsFilterOutOfStock() throws Exception {
        List<Product> all = catalogService.getAllProducts(null);
        List<Product> featured = catalogService.getFeaturedDeals(all, 2);

        assertEquals(2, featured.size());
        assertEquals(1, featured.get(0).getId()); // 20% in stock (id=2 has 50% but 0 stock)
        assertEquals(3, featured.get(1).getId());
    }

    @Test
    @DisplayName("Invalid product IDs (<= 0) throw ValidationException")
    void invalidProductIdThrowsValidationException() {
        assertThrows(ValidationException.class, () -> catalogService.getProductById(0));
        assertThrows(ValidationException.class, () -> catalogService.getProductById(-10));
    }

    @Test
    @DisplayName("Recently viewed resolver preserves order and ignores missing IDs")
    void recentlyViewedPreservesOrder() throws Exception {
        List<Product> all = catalogService.getAllProducts(null);
        List<Product> resolved = catalogService.resolveRecentlyViewed(List.of(3, 999, 1), all, 4);

        assertEquals(2, resolved.size());
        assertEquals(3, resolved.get(0).getId());
        assertEquals(1, resolved.get(1).getId());
    }
}
