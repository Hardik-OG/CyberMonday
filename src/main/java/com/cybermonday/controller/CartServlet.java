package com.cybermonday.controller;

import com.cybermonday.model.Cart;
import com.cybermonday.model.User;
import com.cybermonday.service.ValidationException;
import com.cybermonday.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet("/cart")
public class CartServlet extends BaseServlet {

    private static final Logger LOGGER = Logger.getLogger(CartServlet.class.getName());

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        populateNavState(request);
        HttpSession session = request.getSession(true);
        User user = getLoggedInUser(request);

        try {
            Cart cart = cartService.getCart(session, user);
            request.setAttribute("cart", cart);
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Failed to load shopping cart", e);
            request.setAttribute("cart", new Cart());
            request.setAttribute("errorMessage", "Unable to load cart: " + e.getMessage());
        }

        Object flash = session.getAttribute("CART_FLASH_MESSAGE");
        if (flash instanceof String msg) {
            request.setAttribute("flashMessage", msg);
            session.removeAttribute("CART_FLASH_MESSAGE");
        }

        Object flashErr = session.getAttribute("CART_FLASH_ERROR");
        if (flashErr instanceof String err) {
            request.setAttribute("errorMessage", err);
            session.removeAttribute("CART_FLASH_ERROR");
        }

        request.getRequestDispatcher("/WEB-INF/views/cart.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (!verifyCsrf(request, response)) {
            return;
        }

        HttpSession session = request.getSession(true);
        User user = getLoggedInUser(request);
        String action = request.getParameter("action");
        Integer productId = ValidationUtil.parsePositiveInt(request.getParameter("productId"));

        try {
            if (productId == null) {
                throw new ValidationException("Invalid product specified.");
            }

            if ("add".equalsIgnoreCase(action)) {
                Integer qty = ValidationUtil.parsePositiveInt(request.getParameter("quantity"));
                int quantity = qty != null ? qty : 1;
                cartService.addToCart(session, user, productId, quantity);
                session.setAttribute("CART_FLASH_MESSAGE", "Added item to your shopping cart.");
            } else if ("update".equalsIgnoreCase(action)) {
                Integer qty = ValidationUtil.parseNonNegativeInt(request.getParameter("quantity"));
                if (qty == null) {
                    throw new ValidationException("Please enter a valid quantity.");
                }
                cartService.updateQuantity(session, user, productId, qty);
                session.setAttribute("CART_FLASH_MESSAGE", "Shopping cart updated.");
            } else if ("remove".equalsIgnoreCase(action)) {
                cartService.removeFromCart(session, user, productId);
                session.setAttribute("CART_FLASH_MESSAGE", "Item removed from your cart.");
            } else {
                throw new ValidationException("Unsupported cart operation.");
            }
        } catch (ValidationException e) {
            session.setAttribute("CART_FLASH_ERROR", e.getMessage());
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Cart operation failed", e);
            session.setAttribute("CART_FLASH_ERROR", "Unable to update cart: " + e.getMessage());
        }

        String returnTo = request.getParameter("returnTo");
        if (returnTo != null && returnTo.startsWith("/") && !returnTo.startsWith("//")) {
            response.sendRedirect(request.getContextPath() + returnTo);
        } else {
            response.sendRedirect(request.getContextPath() + "/cart");
        }
    }
}
