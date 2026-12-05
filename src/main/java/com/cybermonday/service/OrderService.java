package com.cybermonday.service;

import com.cybermonday.dao.CartDAO;
import com.cybermonday.dao.OrderDAO;
import com.cybermonday.model.Cart;
import com.cybermonday.model.CartItem;
import com.cybermonday.model.Order;
import com.cybermonday.model.User;
import com.cybermonday.util.ValidationUtil;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

/**
 * Coordinates checkout validation, atomic order creation, and order history retrieval.
 */
public class OrderService {

    private final OrderDAO orderDAO;
    private final CartDAO cartDAO;

    public OrderService() {
        this(new OrderDAO(), new CartDAO());
    }

    public OrderService(OrderDAO orderDAO, CartDAO cartDAO) {
        this.orderDAO = orderDAO;
        this.cartDAO = cartDAO;
    }

    public Order checkout(User user, String shippingAddress, String city, String postalCode)
            throws ValidationException, SQLException {

        if (user == null || user.getId() <= 0) {
            throw new ValidationException("Please sign in to place an order.");
        }
        if (ValidationUtil.isBlank(shippingAddress) || shippingAddress.trim().length() < 5) {
            throw new ValidationException("Please provide a valid delivery address.");
        }
        if (ValidationUtil.isBlank(city) || city.trim().length() < 2) {
            throw new ValidationException("Please provide a valid city.");
        }
        if (ValidationUtil.isBlank(postalCode) || !postalCode.trim().matches("^[0-9A-Za-z\\- ]{4,10}$")) {
            throw new ValidationException("Please provide a valid postal/PIN code.");
        }

        Cart cart = cartDAO.getCartByUserId(user.getId());
        validateCartForOrder(cart);

        BigDecimal totalAmount = cart.getTotalAmount();
        return orderDAO.placeOrder(user.getId(), cart.getItems(), totalAmount);
    }

    public void validateCartForOrder(Cart cart) throws ValidationException {
        if (cart == null || cart.isEmpty()) {
            throw new ValidationException("Your shopping cart is empty.");
        }
        for (CartItem item : cart.getItems()) {
            if (item.getProduct() == null) {
                throw new ValidationException("One or more products in your cart are unavailable.");
            }
            if (item.getQuantity() <= 0) {
                throw new ValidationException("Invalid item quantity for " + item.getProduct().getName() + ".");
            }
            if (item.getProduct().getStock() < item.getQuantity()) {
                throw new ValidationException(
                        "Only " + item.getProduct().getStock() + " units left for " + item.getProduct().getName() + "."
                );
            }
        }
    }

    public List<Order> getOrderHistory(int userId) throws SQLException {
        if (userId <= 0) {
            return List.of();
        }
        return orderDAO.getOrdersByUserId(userId);
    }

    public Order getOrderDetails(int orderId, int userId) throws SQLException {
        if (orderId <= 0 || userId <= 0) {
            return null;
        }
        return orderDAO.getOrderByIdForUser(orderId, userId);
    }
}
