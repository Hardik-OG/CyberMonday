package com.cybermonday.controller;

import com.cybermonday.model.AnalyticsSummary;
import com.cybermonday.service.AnalyticsService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet("/admin/analytics")
public class AdminAnalyticsServlet extends BaseServlet {

    private static final Logger LOGGER = Logger.getLogger(AdminAnalyticsServlet.class.getName());
    private final AnalyticsService analyticsService = new AnalyticsService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        populateNavState(request);

        try {
            AnalyticsSummary summary = analyticsService.getDashboardMetrics();
            request.setAttribute("analytics", summary);
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Failed to compute admin analytics", e);
            request.setAttribute("analytics", new AnalyticsSummary());
            request.setAttribute("errorMessage", "Unable to load analytics metrics: " + e.getMessage());
        }

        request.getRequestDispatcher("/WEB-INF/views/admin-dashboard.jsp").forward(request, response);
    }
}
