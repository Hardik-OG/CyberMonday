package com.cybermonday.controller;

import com.cybermonday.model.Cart;
import com.cybermonday.model.Order;
import com.cybermonday.model.User;
import com.cybermonday.service.OrderService;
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

@WebServlet("/checkout")
public class CheckoutServlet extends BaseServlet {

    private static final Logger LOGGER = Logger.getLogger(CheckoutServlet.class.getName());
    private final OrderService orderService = new OrderService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        populateNavState(request);
        User user = getLoggedInUser(request);
        HttpSession session = request.getSession(true);

        Integer orderId = ValidationUtil.parsePositiveInt(request.getParameter("orderId"));
        if (orderId != null) {
            try {
                Order confirmedOrder = orderService.getOrderDetails(orderId, user.getId());
                if (confirmedOrder != null) {
                    request.setAttribute("confirmedOrder", confirmedOrder);
                    request.setAttribute("shippingSummary", session.getAttribute("LAST_SHIPPING_SUMMARY"));
                    request.getRequestDispatcher("/WEB-INF/views/order-confirmation.jsp").forward(request, response);
                    return;
                }
            } catch (Exception e) {
                LOGGER.log(Level.WARNING, "Failed to load confirmed order #" + orderId, e);
            }
        }

        try {
            Cart cart = cartService.getCart(session, user);
            request.setAttribute("cart", cart);
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Failed to load cart for checkout", e);
            request.setAttribute("cart", new Cart());
            request.setAttribute("errorMessage", "Unable to load checkout details: " + e.getMessage());
        }

        request.getRequestDispatcher("/WEB-INF/views/checkout.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (!verifyCsrf(request, response)) {
            return;
        }

        HttpSession session = request.getSession(true);
        User user = getLoggedInUser(request);
        String address = request.getParameter("address");
        String city = request.getParameter("city");
        String postalCode = request.getParameter("postalCode");

        try {
            Order order = orderService.checkout(user, address, city, postalCode);
            session.setAttribute("LAST_SHIPPING_SUMMARY",
                    address.trim() + ", " + city.trim() + " - " + postalCode.trim());
            response.sendRedirect(request.getContextPath() + "/checkout?orderId=" + order.getId());
        } catch (ValidationException | IllegalStateException | IllegalArgumentException e) {
            populateNavState(request);
            try {
                request.setAttribute("cart", cartService.getCart(session, user));
            } catch (Exception ignored) {
                request.setAttribute("cart", new Cart());
            }
            request.setAttribute("address", address);
            request.setAttribute("city", city);
            request.setAttribute("postalCode", postalCode);
            request.setAttribute("errorMessage", e.getMessage());
            request.getRequestDispatcher("/WEB-INF/views/checkout.jsp").forward(request, response);
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Checkout failed", e);
            populateNavState(request);
            request.setAttribute("cart", new Cart());
            request.setAttribute("errorMessage", "Checkout failed due to a server error: " + e.getMessage());
            request.getRequestDispatcher("/WEB-INF/views/checkout.jsp").forward(request, response);
        }
    }
}
