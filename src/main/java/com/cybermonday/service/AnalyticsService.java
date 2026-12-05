package com.cybermonday.service;

import com.cybermonday.dao.AnalyticsDAO;
import com.cybermonday.model.AnalyticsSummary;

import java.sql.SQLException;

/**
 * Provides business intelligence metrics for the CyberMonday Admin Analytics Dashboard.
 */
public class AnalyticsService {

    public static final int DEFAULT_LOW_STOCK_THRESHOLD = 5;

    private final AnalyticsDAO analyticsDAO;

    public AnalyticsService() {
        this(new AnalyticsDAO());
    }

    public AnalyticsService(AnalyticsDAO analyticsDAO) {
        this.analyticsDAO = analyticsDAO;
    }

    public AnalyticsSummary getDashboardMetrics() throws SQLException {
        return analyticsDAO.getAnalyticsSummary(DEFAULT_LOW_STOCK_THRESHOLD);
    }
}
