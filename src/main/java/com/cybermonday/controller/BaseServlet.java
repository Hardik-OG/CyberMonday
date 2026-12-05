package com.cybermonday.controller;

import com.cybermonday.model.User;
import com.cybermonday.service.CartService;
import com.cybermonday.util.CsrfUtil;
import com.cybermonday.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Shared controller helpers for session state, CSRF verification, and safe redirects.
 */
public abstract class BaseServlet extends HttpServlet {

    public static final String SESSION_USER_KEY = "CYBERMONDAY_USER";

    protected final CartService cartService = new CartService();

    protected User getLoggedInUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return null;
        }
        Object obj = session.getAttribute(SESSION_USER_KEY);
        return obj instanceof User user ? user : null;
    }

    protected void populateNavState(HttpServletRequest request) {
        HttpSession session = request.getSession(true);
        User user = getLoggedInUser(request);
        request.setAttribute("loggedInUser", user);
        request.setAttribute("cartCount", cartService.getCartItemCount(session, user));
        request.setAttribute("csrfToken", CsrfUtil.getOrCreateToken(session));
    }

    protected boolean verifyCsrf(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {
        if (!CsrfUtil.isValidToken(request)) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            request.setAttribute("errorMessage", "Security verification failed (invalid or expired CSRF token). Please refresh and try again.");
            populateNavState(request);
            request.getRequestDispatcher("/WEB-INF/views/error.jsp").forward(request, response);
            return false;
        }
        return true;
    }

    protected String safeRedirectTarget(HttpServletRequest request, String requestedRedirect, String defaultPath) {
        String clean = ValidationUtil.trimToNull(requestedRedirect);
        if (clean == null || !clean.startsWith("/") || clean.startsWith("//") || clean.contains("://")) {
            return request.getContextPath() + defaultPath;
        }
        return request.getContextPath() + clean;
    }
}
