package com.cybermonday.service;

import com.cybermonday.dao.CartDAO;
import com.cybermonday.dao.ProductDAO;
import com.cybermonday.model.Cart;
import com.cybermonday.model.CartItem;
import com.cybermonday.model.Product;
import com.cybermonday.model.User;
import jakarta.servlet.http.HttpSession;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Manages shopping cart operations for both guest sessions and persistent DB-backed logged-in users.
 */
public class CartService {

    public static final String SESSION_CART_KEY = "CYBERMONDAY_GUEST_CART";

    private final CartDAO cartDAO;
    private final ProductDAO productDAO;

    public CartService() {
        this(new CartDAO(), new ProductDAO());
    }

    public CartService(CartDAO cartDAO, ProductDAO productDAO) {
        this.cartDAO = cartDAO;
        this.productDAO = productDAO;
    }

    public Cart getCart(HttpSession session, User user) throws SQLException {
        if (user != null && user.getId() > 0) {
            return cartDAO.getCartByUserId(user.getId());
        }
        return getOrCreateSessionCart(session);
    }

    public void addToCart(HttpSession session, User user, int productId, int quantity)
            throws ValidationException, SQLException {

        if (productId <= 0 || quantity <= 0) {
            throw new ValidationException("Invalid product or quantity.");
        }

        Product product = productDAO.getProductById(productId);
        if (product == null) {
            throw new ValidationException("Selected product was not found.");
        }
        if (product.getStock() <= 0) {
            throw new ValidationException("\"" + product.getName() + "\" is currently out of stock.");
        }

        if (user != null && user.getId() > 0) {
            cartDAO.addOrIncrementItem(user.getId(), productId, quantity, product.getStock());
            return;
        }

        Cart guestCart = getOrCreateSessionCart(session);
        addItemToMemoryCart(guestCart, product, quantity);
    }

    public void updateQuantity(HttpSession session, User user, int productId, int quantity)
            throws ValidationException, SQLException {

        if (productId <= 0) {
            throw new ValidationException("Invalid product ID.");
        }

        if (quantity <= 0) {
            removeFromCart(session, user, productId);
            return;
        }

        Product product = productDAO.getProductById(productId);
        if (product == null) {
            throw new ValidationException("Selected product was not found.");
        }
        int cappedQty = Math.min(quantity, Math.max(0, product.getStock()));
        if (cappedQty <= 0) {
            removeFromCart(session, user, productId);
            return;
        }

        if (user != null && user.getId() > 0) {
            cartDAO.updateItemQuantity(user.getId(), productId, cappedQty);
            return;
        }

        Cart guestCart = getOrCreateSessionCart(session);
        for (CartItem item : guestCart.getItems()) {
            if (item.getProductId() == productId) {
                item.setProduct(product);
                item.setQuantity(cappedQty);
                return;
            }
        }
    }

    public void removeFromCart(HttpSession session, User user, int productId)
            throws ValidationException, SQLException {

        if (productId <= 0) {
            throw new ValidationException("Invalid product ID.");
        }

        if (user != null && user.getId() > 0) {
            cartDAO.removeItem(user.getId(), productId);
            return;
        }

        Cart guestCart = getOrCreateSessionCart(session);
        Iterator<CartItem> it = guestCart.getItems().iterator();
        while (it.hasNext()) {
            if (it.next().getProductId() == productId) {
                it.remove();
                break;
            }
        }
    }

    /**
     * Merges any guest session cart items into the user's persistent MySQL cart after login/registration.
     */
    public void mergeGuestCartOnLogin(HttpSession session, User user) throws SQLException {
        if (session == null || user == null || user.getId() <= 0) {
            return;
        }
        Object raw = session.getAttribute(SESSION_CART_KEY);
        if (!(raw instanceof Cart guestCart) || guestCart.isEmpty()) {
            return;
        }

        for (CartItem item : guestCart.getItems()) {
            if (item.getQuantity() > 0 && item.getProductId() > 0) {
                Product latest = productDAO.getProductById(item.getProductId());
                if (latest != null && latest.getStock() > 0) {
                    cartDAO.addOrIncrementItem(user.getId(), latest.getId(), item.getQuantity(), latest.getStock());
                }
            }
        }
        session.removeAttribute(SESSION_CART_KEY);
    }

    public int getCartItemCount(HttpSession session, User user) {
        try {
            return getCart(session, user).getTotalItemCount();
        } catch (Exception e) {
            return 0;
        }
    }

    /**
     * Pure in-memory cart helper useful for guest sessions and unit tests.
     */
    public void addItemToMemoryCart(Cart cart, Product product, int quantity) throws ValidationException {
        if (cart == null || product == null || quantity <= 0) {
            throw new ValidationException("Invalid cart item.");
        }
        if (product.getStock() <= 0) {
            throw new ValidationException("Product is out of stock.");
        }

        List<CartItem> items = new ArrayList<>(cart.getItems());
        for (CartItem existing : items) {
            if (existing.getProductId() == product.getId()) {
                int newQty = Math.min(product.getStock(), existing.getQuantity() + quantity);
                existing.setProduct(product);
                existing.setQuantity(newQty);
                cart.setItems(items);
                return;
            }
        }

        int capped = Math.min(product.getStock(), quantity);
        items.add(new CartItem(product, capped));
        cart.setItems(items);
    }

    private Cart getOrCreateSessionCart(HttpSession session) {
        if (session == null) {
            return new Cart();
        }
        Object existing = session.getAttribute(SESSION_CART_KEY);
        if (existing instanceof Cart cart) {
            return cart;
        }
        Cart cart = new Cart();
        session.setAttribute(SESSION_CART_KEY, cart);
        return cart;
    }
}
