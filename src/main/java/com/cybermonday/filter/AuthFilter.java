package com.cybermonday.filter;

import com.cybermonday.controller.BaseServlet;
import com.cybermonday.model.User;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Enforces authentication for protected customer routes and ADMIN role authorization for /admin/*.
 */
@WebFilter({"/checkout", "/dashboard", "/admin/*"})
public class AuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        HttpSession session = request.getSession(false);
        User user = session != null
                ? (User) session.getAttribute(BaseServlet.SESSION_USER_KEY)
                : null;

        if (user == null) {
            String contextPath = request.getContextPath();
            String relativeUri = request.getRequestURI().substring(contextPath.length());
            String query = request.getQueryString();
            String target = query != null ? relativeUri + "?" + query : relativeUri;
            String encodedTarget = URLEncoder.encode(target, StandardCharsets.UTF_8);

            response.sendRedirect(contextPath + "/login?redirect=" + encodedTarget);
            return;
        }

        String path = request.getRequestURI().substring(request.getContextPath().length());
        if (path.startsWith("/admin") && !user.isAdmin()) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            request.setAttribute("loggedInUser", user);
            request.getRequestDispatcher("/WEB-INF/views/access-denied.jsp").forward(request, response);
            return;
        }

        chain.doFilter(req, res);
    }
}
