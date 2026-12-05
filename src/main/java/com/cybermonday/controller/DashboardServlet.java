package com.cybermonday.controller;

import com.cybermonday.model.Order;
import com.cybermonday.model.User;
import com.cybermonday.service.AuthService;
import com.cybermonday.service.OrderService;
import com.cybermonday.service.ValidationException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet("/dashboard")
public class DashboardServlet extends BaseServlet {

    private static final Logger LOGGER = Logger.getLogger(DashboardServlet.class.getName());
    private final OrderService orderService = new OrderService();
    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        populateNavState(request);
        User user = getLoggedInUser(request);
        loadDashboardOrders(request, user);
        request.getRequestDispatcher("/WEB-INF/views/dashboard.jsp").forward(request, response);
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

        try {
            if ("updateProfile".equalsIgnoreCase(action)) {
                String newName = request.getParameter("name");
                User updated = authService.updateProfile(user.getId(), newName);
                if (updated != null) {
                    session.setAttribute(SESSION_USER_KEY, updated);
                }
                request.setAttribute("successMessage", "Profile name updated successfully.");
            } else if ("changePassword".equalsIgnoreCase(action)) {
                authService.changePassword(
                        user.getId(),
                        request.getParameter("currentPassword"),
                        request.getParameter("newPassword"),
                        request.getParameter("confirmPassword")
                );
                request.setAttribute("successMessage", "Password updated securely.");
            } else {
                throw new ValidationException("Unsupported account action.");
            }
        } catch (ValidationException e) {
            request.setAttribute("errorMessage", e.getMessage());
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Dashboard account update failed", e);
            request.setAttribute("errorMessage", "Unable to update account: " + e.getMessage());
        }

        populateNavState(request);
        loadDashboardOrders(request, getLoggedInUser(request));
        request.getRequestDispatcher("/WEB-INF/views/dashboard.jsp").forward(request, response);
    }

    private void loadDashboardOrders(HttpServletRequest request, User user) {
        try {
            List<Order> orders = orderService.getOrderHistory(user.getId());
            request.setAttribute("orders", orders);
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Failed to load user order history", e);
            request.setAttribute("orders", Collections.emptyList());
            request.setAttribute("errorMessage", "Unable to load order history: " + e.getMessage());
        }
    }
}
