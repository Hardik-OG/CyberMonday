<%@ page import="com.cybermonday.model.Order" %>
<%@ page import="com.cybermonday.model.OrderItem" %>
<%@ page import="com.cybermonday.util.HtmlUtil" %>
<%@ page import="com.cybermonday.util.PriceUtil" %>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isELIgnored="true" %>

<%
    Order order = (Order) request.getAttribute("confirmedOrder");
    String shippingSummary = (String) request.getAttribute("shippingSummary");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Order Confirmed — CyberMonday</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/assets/css/cybermonday.css">
</head>
<body>

<%@ include file="/WEB-INF/views/partials/navbar.jspf" %>

<main>
    <div class="container-narrow">
        <div class="panel" style="padding: 36px;">
            <div style="display:flex; align-items:center; gap:14px; margin-bottom:20px;">
                <div style="width:52px; height:52px; border-radius:14px; background:#ecfdf5; color:#065f46; display:grid; place-items:center; font-size:26px;">
                    ✓
                </div>
                <div>
                    <h1 style="margin:0; font-size:26px;">Order Confirmed!</h1>
                    <p style="margin:4px 0 0; color:var(--muted); font-size:13px;">
                        Thank you for shopping with CyberMonday. Your inventory has been reserved.
                    </p>
                </div>
            </div>

            <% if (order != null) { %>
                <div style="display:flex; gap:24px; flex-wrap:wrap; background:var(--background); border:1px solid var(--border); border-radius:14px; padding:16px 20px; margin-bottom:22px; font-size:13px;">
                    <div><strong>Order ID:</strong> #CM-<%= order.getId() %></div>
                    <div><strong>Status:</strong> <span class="status-badge confirmed"><%= HtmlUtil.escapeHtml(order.getStatus()) %></span></div>
                    <div><strong>Total Paid:</strong> <%= HtmlUtil.escapeHtml(PriceUtil.formatInr(order.getTotalAmount())) %></div>
                    <% if (shippingSummary != null && !shippingSummary.isBlank()) { %>
                        <div><strong>Delivering to:</strong> <%= HtmlUtil.escapeHtml(shippingSummary) %></div>
                    <% } %>
                </div>

                <table class="data-table">
                    <thead>
                        <tr>
                            <th>Product</th>
                            <th>Quantity</th>
                            <th>Unit Price</th>
                            <th>Line Total</th>
                        </tr>
                    </thead>
                    <tbody>
                        <% for (OrderItem item : order.getItems()) { %>
                        <tr>
                            <td><%= HtmlUtil.escapeHtml(item.getProductName() != null ? item.getProductName() : "Product #" + item.getProductId()) %></td>
                            <td><%= item.getQuantity() %></td>
                            <td><%= HtmlUtil.escapeHtml(PriceUtil.formatInr(item.getUnitPrice())) %></td>
                            <td><strong><%= HtmlUtil.escapeHtml(PriceUtil.formatInr(item.getLineTotal())) %></strong></td>
                        </tr>
                        <% } %>
                    </tbody>
                </table>
            <% } %>

            <div style="display:flex; gap:12px; flex-wrap:wrap; margin-top:26px;">
                <a href="<%= ctx %>/dashboard" class="btn btn-primary">View Order History →</a>
                <a href="<%= ctx %>/products" class="btn btn-secondary">Continue Shopping</a>
            </div>
        </div>
    </div>

    <%@ include file="/WEB-INF/views/partials/footer.jspf" %>
</main>

</body>
</html>
