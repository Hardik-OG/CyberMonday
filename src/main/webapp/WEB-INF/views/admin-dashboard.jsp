<%@ page import="java.math.BigDecimal" %>
<%@ page import="java.math.RoundingMode" %>
<%@ page import="com.cybermonday.model.AnalyticsSummary" %>
<%@ page import="com.cybermonday.model.Order" %>
<%@ page import="com.cybermonday.model.Product" %>
<%@ page import="com.cybermonday.util.HtmlUtil" %>
<%@ page import="com.cybermonday.util.PriceUtil" %>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isELIgnored="true" %>

<%
    AnalyticsSummary summary = (AnalyticsSummary) request.getAttribute("analytics");
    if (summary == null) summary = new AnalyticsSummary();
    String errorMessage = (String) request.getAttribute("errorMessage");

    BigDecimal maxCatRevenue = BigDecimal.ONE;
    for (AnalyticsSummary.CategoryMetric cm : summary.getCategoryMetrics()) {
        if (cm.getRevenue().compareTo(maxCatRevenue) > 0) {
            maxCatRevenue = cm.getRevenue();
        }
    }
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Admin Analytics Dashboard — CyberMonday</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/assets/css/cybermonday.css">
</head>
<body>

<%@ include file="/WEB-INF/views/partials/navbar.jspf" %>

<main>
    <div class="section-heading">
        <div>
            <h2>Admin Analytics Dashboard</h2>
            <p>Real-time sales revenue, category performance, best-sellers, and low-stock monitoring.</p>
        </div>
        <span class="count-pill">ADMIN VIEW · LIVE MYSQL METRICS</span>
    </div>

    <% if (errorMessage != null && !errorMessage.isBlank()) { %>
        <div class="alert alert-error" role="alert">
            <span>⚠️</span>
            <div><%= HtmlUtil.escapeHtml(errorMessage) %></div>
        </div>
    <% } %>

    <section class="kpi-grid">
        <div class="kpi-card">
            <div class="kpi-label">Total Revenue</div>
            <div class="kpi-value"><%= HtmlUtil.escapeHtml(PriceUtil.formatInr(summary.getTotalRevenue())) %></div>
            <div class="kpi-sub"><%= summary.getTotalOrders() %> orders completed</div>
        </div>

        <div class="kpi-card">
            <div class="kpi-label">Units Sold</div>
            <div class="kpi-value"><%= summary.getTotalUnitsSold() %></div>
            <div class="kpi-sub">Avg Order: <%= HtmlUtil.escapeHtml(PriceUtil.formatInr(summary.getAverageOrderValue())) %></div>
        </div>

        <div class="kpi-card">
            <div class="kpi-label">Catalog &amp; Discounts</div>
            <div class="kpi-value"><%= summary.getTotalProducts() %> items</div>
            <div class="kpi-sub">Avg Discount: <%= summary.getAverageDiscountPercent() %>%</div>
        </div>

        <div class="kpi-card">
            <div class="kpi-label">Registered Users</div>
            <div class="kpi-value"><%= summary.getTotalCustomers() %></div>
            <div class="kpi-sub" style="color: <%= summary.getLowStockProducts().isEmpty() ? "var(--green)" : "#b45309" %>;">
                <%= summary.getLowStockProducts().size() %> low-stock alerts (&le; 5 units)
            </div>
        </div>
    </section>

    <div class="two-col-layout">
        <section class="panel">
            <h3 style="margin-top:0;">Top-Selling Products</h3>
            <% if (summary.getTopSellingProducts().isEmpty()) { %>
                <p style="color:var(--muted); font-size:13px;">No product analytics data available yet.</p>
            <% } else { %>
                <table class="data-table">
                    <thead>
                        <tr>
                            <th>Product</th>
                            <th>Category</th>
                            <th>Units Sold</th>
                            <th>Revenue</th>
                            <th>Stock</th>
                        </tr>
                    </thead>
                    <tbody>
                        <% for (AnalyticsSummary.ProductSalesMetric pm : summary.getTopSellingProducts()) { %>
                        <tr>
                            <td><strong><%= HtmlUtil.escapeHtml(pm.getProductName()) %></strong></td>
                            <td><%= HtmlUtil.escapeHtml(pm.getCategoryName()) %></td>
                            <td><%= pm.getUnitsSold() %></td>
                            <td><%= HtmlUtil.escapeHtml(PriceUtil.formatInr(pm.getRevenue())) %></td>
                            <td>
                                <span class="status-badge <%= pm.getRemainingStock() <= 0 ? "out" : (pm.getRemainingStock() <= 5 ? "low" : "confirmed") %>">
                                    <%= pm.getRemainingStock() %> left
                                </span>
                            </td>
                        </tr>
                        <% } %>
                    </tbody>
                </table>
            <% } %>
        </section>

        <section class="panel">
            <h3 style="margin-top:0;">Category Performance</h3>
            <% if (summary.getCategoryMetrics().isEmpty()) { %>
                <p style="color:var(--muted); font-size:13px;">No categories found.</p>
            <% } else { %>
                <% for (AnalyticsSummary.CategoryMetric cm : summary.getCategoryMetrics()) {
                    int pct = maxCatRevenue.compareTo(BigDecimal.ZERO) > 0
                            ? cm.getRevenue().multiply(BigDecimal.valueOf(100))
                                .divide(maxCatRevenue, 0, RoundingMode.HALF_UP).intValue()
                            : 0;
                    int barWidth = cm.getRevenue().compareTo(BigDecimal.ZERO) > 0 ? Math.max(8, pct) : 4;
                %>
                <div class="bar-row">
                    <div class="bar-label-row">
                        <span><%= HtmlUtil.escapeHtml(cm.getCategoryName()) %> (<%= cm.getProductCount() %> items)</span>
                        <span><%= HtmlUtil.escapeHtml(PriceUtil.formatInr(cm.getRevenue())) %></span>
                    </div>
                    <div class="bar-track">
                        <div class="bar-fill" style="width: <%= barWidth %>%;"></div>
                    </div>
                </div>
                <% } %>
            <% } %>
        </section>
    </div>

    <div class="two-col-layout">
        <section class="panel">
            <h3 style="margin-top:0;">Low-Stock Watchlist (&le; 5 units)</h3>
            <% if (summary.getLowStockProducts().isEmpty()) { %>
                <p style="color:var(--green); font-size:13px;">✓ All catalog items are adequately stocked.</p>
            <% } else { %>
                <table class="data-table">
                    <thead>
                        <tr>
                            <th>Product</th>
                            <th>Category</th>
                            <th>Price</th>
                            <th>Remaining</th>
                        </tr>
                    </thead>
                    <tbody>
                        <% for (Product low : summary.getLowStockProducts()) { %>
                        <tr>
                            <td><%= HtmlUtil.escapeHtml(low.getName()) %></td>
                            <td><%= HtmlUtil.escapeHtml(low.getCategoryName() != null ? low.getCategoryName() : "Other") %></td>
                            <td><%= HtmlUtil.escapeHtml(PriceUtil.formatInr(low.getDiscountedPriceDecimal())) %></td>
                            <td>
                                <span class="status-badge <%= low.getStock() <= 0 ? "out" : "low" %>">
                                    <%= low.getStock() %> units
                                </span>
                            </td>
                        </tr>
                        <% } %>
                    </tbody>
                </table>
            <% } %>
        </section>

        <section class="panel">
            <h3 style="margin-top:0;">Recent Orders</h3>
            <% if (summary.getRecentOrders().isEmpty()) { %>
                <p style="color:var(--muted); font-size:13px;">No orders placed yet.</p>
            <% } else { %>
                <table class="data-table">
                    <thead>
                        <tr>
                            <th>Order</th>
                            <th>Customer</th>
                            <th>Total</th>
                            <th>Status</th>
                        </tr>
                    </thead>
                    <tbody>
                        <% for (Order ord : summary.getRecentOrders()) { %>
                        <tr>
                            <td>#CM-<%= ord.getId() %></td>
                            <td><%= HtmlUtil.escapeHtml(ord.getCustomerName() != null ? ord.getCustomerName() : "User #" + ord.getUserId()) %></td>
                            <td><strong><%= HtmlUtil.escapeHtml(PriceUtil.formatInr(ord.getTotalAmount())) %></strong></td>
                            <td><span class="status-badge confirmed"><%= HtmlUtil.escapeHtml(ord.getStatus()) %></span></td>
                        </tr>
                        <% } %>
                    </tbody>
                </table>
            <% } %>
        </section>
    </div>

    <%@ include file="/WEB-INF/views/partials/footer.jspf" %>
</main>

</body>
</html>
