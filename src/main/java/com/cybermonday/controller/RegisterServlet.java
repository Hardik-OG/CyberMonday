package com.cybermonday.controller;

import com.cybermonday.model.User;
import com.cybermonday.service.AuthService;
import com.cybermonday.service.ValidationException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet("/register")
public class RegisterServlet extends BaseServlet {

    private static final Logger LOGGER = Logger.getLogger(RegisterServlet.class.getName());
    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (getLoggedInUser(request) != null) {
            response.sendRedirect(request.getContextPath() + "/products");
            return;
        }
        populateNavState(request);
        request.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (!verifyCsrf(request, response)) {
            return;
        }

        String name = request.getParameter("name");
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword");

        try {
            User user = authService.register(name, email, password, confirmPassword);

            HttpSession session = request.getSession(true);
            request.changeSessionId();
            session.setAttribute(SESSION_USER_KEY, user);

            cartService.mergeGuestCartOnLogin(session, user);

            response.sendRedirect(request.getContextPath() + "/products");
        } catch (ValidationException e) {
            populateNavState(request);
            request.setAttribute("name", name);
            request.setAttribute("email", email);
            request.setAttribute("errorMessage", e.getMessage());
            request.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(request, response);
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Registration failed due to server/database error", e);
            populateNavState(request);
            request.setAttribute("name", name);
            request.setAttribute("email", email);
            request.setAttribute("errorMessage", "Unable to complete registration: " + e.getMessage());
            request.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(request, response);
        }
    }
}
