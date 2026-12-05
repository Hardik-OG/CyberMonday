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

@WebServlet("/login")
public class LoginServlet extends BaseServlet {

    private static final Logger LOGGER = Logger.getLogger(LoginServlet.class.getName());
    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (getLoggedInUser(request) != null) {
            response.sendRedirect(safeRedirectTarget(request, request.getParameter("redirect"), "/products"));
            return;
        }
        populateNavState(request);
        request.setAttribute("redirectTarget", request.getParameter("redirect"));
        request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (!verifyCsrf(request, response)) {
            return;
        }

        String email = request.getParameter("email");
        String password = request.getParameter("password");
        String redirectTarget = request.getParameter("redirect");

        try {
            User user = authService.login(email, password);

            // Prevent session fixation by rotating session ID upon authentication
            HttpSession session = request.getSession(true);
            request.changeSessionId();
            session.setAttribute(SESSION_USER_KEY, user);

            cartService.mergeGuestCartOnLogin(session, user);

            response.sendRedirect(safeRedirectTarget(request, redirectTarget, "/products"));
        } catch (ValidationException e) {
            populateNavState(request);
            request.setAttribute("email", email);
            request.setAttribute("redirectTarget", redirectTarget);
            request.setAttribute("errorMessage", e.getMessage());
            request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Login failed due to server/database error", e);
            populateNavState(request);
            request.setAttribute("email", email);
            request.setAttribute("redirectTarget", redirectTarget);
            request.setAttribute("errorMessage", "Unable to sign in right now: " + e.getMessage());
            request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
        }
    }
}
