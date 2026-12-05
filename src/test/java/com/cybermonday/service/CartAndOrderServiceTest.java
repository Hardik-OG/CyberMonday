package com.cybermonday.service;

import com.cybermonday.dao.CartDAO;
import com.cybermonday.dao.OrderDAO;
import com.cybermonday.dao.ProductDAO;
import com.cybermonday.model.Cart;
import com.cybermonday.model.CartItem;
import com.cybermonday.model.Order;
import com.cybermonday.model.Product;
import com.cybermonday.model.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CartAndOrderServiceTest {

    @Test
    @DisplayName("Cart calculates subtotal, discount savings, total payable, and caps quantity to stock")
    void cartCalculationsAndStockCap() throws Exception {
        CartService cartService = new CartService(new CartDAO(), new ProductDAO());
        Cart cart = new Cart();

        Product headphones = new Product(1, "Headphones", "Audio", 2000.00, 25.00, 3, 1, null);
        Product lamp = new Product(2, "Lamp", "Desk", 1000.00, 10.00, 5, 3, null);

        cartService.addItemToMemoryCart(cart, headphones, 2);
        cartService.addItemToMemoryCart(cart, headphones, 5); // capped at stock=3
        cartService.addItemToMemoryCart(cart, lamp, 1);

        assertEquals(4, cart.getTotalItemCount());
        // Original: (2000 * 3) + (1000 * 1) = 7000.00
        assertEquals(new BigDecimal("7000.00"), cart.getOriginalSubtotal());
        // Discounted: (1500 * 3) + (900 * 1) = 5400.00
        assertEquals(new BigDecimal("5400.00"), cart.getTotalAmount());
        // Savings: 1600.00
        assertEquals(new BigDecimal("1600.00"), cart.getTotalSavings());
    }

    @Test
    @DisplayName("Adding out-of-stock product or invalid quantity throws ValidationException")
    void cartRejectsOutOfStock() {
        CartService cartService = new CartService(new CartDAO(), new ProductDAO());
        Cart cart = new Cart();
        Product outOfStock = new Product(9, "Sold Out Item", "Desc", 500.0, 0.0, 0, 1, null);

        assertThrows(ValidationException.class, () -> cartService.addItemToMemoryCart(cart, outOfStock, 1));
        assertThrows(ValidationException.class, () -> cartService.addItemToMemoryCart(cart, outOfStock, 0));
    }

    @Test
    @DisplayName("OrderService validates shipping inputs, empty cart, insufficient stock, and places order")
    void orderCreationAndValidation() throws Exception {
        Product laptop = new Product(3, "Gaming Laptop", "Fast", 50000.00, 10.00, 2, 1, null);
        Cart activeCart = new Cart();
        activeCart.setUserId(7);
        activeCart.setItems(List.of(new CartItem(laptop, 2)));

        CartDAO stubCartDAO = new CartDAO() {
            @Override
            public Cart getCartByUserId(int userId) {
                return activeCart;
            }
        };

        OrderDAO stubOrderDAO = new OrderDAO() {
            @Override
            public Order placeOrder(int userId, List<CartItem> items, BigDecimal totalAmount) {
                Order order = new Order();
                order.setId(101);
                order.setUserId(userId);
                order.setTotalAmount(totalAmount);
                order.setStatus("CONFIRMED");
                return order;
            }
        };

        OrderService orderService = new OrderService(stubOrderDAO, stubCartDAO);
        User buyer = new User(7, "Buyer", "buyer@example.com", null, "CUSTOMER");

        // Invalid shipping details
        assertThrows(ValidationException.class, () -> orderService.checkout(null, "123 Street", "City", "560001"));
        assertThrows(ValidationException.class, () -> orderService.checkout(buyer, "12", "City", "560001"));
        assertThrows(ValidationException.class, () -> orderService.checkout(buyer, "42 MG Road", "A", "560001"));
        assertThrows(ValidationException.class, () -> orderService.checkout(buyer, "42 MG Road", "Bengaluru", "12"));

        // Valid order placement
        Order created = orderService.checkout(buyer, "42 MG Road", "Bengaluru", "560038");
        assertNotNull(created);
        assertEquals(101, created.getId());
        assertEquals("CONFIRMED", created.getStatus());
        assertEquals(new BigDecimal("90000.00"), created.getTotalAmount());

        // Insufficient stock validation
        activeCart.setItems(List.of(new CartItem(laptop, 5)));
        assertThrows(ValidationException.class,
                () -> orderService.checkout(buyer, "42 MG Road", "Bengaluru", "560038"));

        // Empty cart validation
        activeCart.setItems(List.of());
        assertThrows(ValidationException.class,
                () -> orderService.checkout(buyer, "42 MG Road", "Bengaluru", "560038"));
    }
}
