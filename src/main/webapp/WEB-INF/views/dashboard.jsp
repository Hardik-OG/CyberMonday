<%@ page import="java.util.List" %>
<%@ page import="com.cybermonday.model.Order" %>
<%@ page import="com.cybermonday.model.OrderItem" %>
<%@ page import="com.cybermonday.util.HtmlUtil" %>
<%@ page import="com.cybermonday.util.PriceUtil" %>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isELIgnored="true" %>

<%
    List<Order> orders = (List<Order>) request.getAttribute("orders");
    String successMessage = (String) request.getAttribute("successMessage");
    String errorMessage = (String) request.getAttribute("errorMessage");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>My Account — CyberMonday</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/assets/css/cybermonday.css">
</head>
<body>

<%@ include file="/WEB-INF/views/partials/navbar.jspf" %>

<main>
    <div class="section-heading">
        <div>
            <h2>Account Dashboard</h2>
            <p>Manage your profile details, security credentials, and CyberMonday order history.</p>
        </div>
    </div>

    <% if (successMessage != null && !successMessage.isBlank()) { %>
        <div class="alert alert-success" role="status">
            <span>✓</span>
            <div><%= HtmlUtil.escapeHtml(successMessage) %></div>
        </div>
    <% } %>

    <% if (errorMessage != null && !errorMessage.isBlank()) { %>
        <div class="alert alert-error" role="alert">
            <span>⚠️</span>
            <div><%= HtmlUtil.escapeHtml(errorMessage) %></div>
        </div>
    <% } %>

    <div class="two-col-layout">
        <section class="panel">
            <h3 style="margin-top:0;">Order History (<%= orders != null ? orders.size() : 0 %>)</h3>

            <% if (orders == null || orders.isEmpty()) { %>
                <p style="color:var(--muted); font-size:13px;">
                    You haven't placed any orders yet. Explore our deals to place your first order!
                </p>
                <a href="<%= ctx %>/products" class="btn btn-primary">Shop CyberMonday Deals →</a>
            <% } else { %>
                <% for (Order order : orders) { %>
                <div style="border:1px solid var(--border); border-radius:14px; padding:16px; margin-bottom:14px;">
                    <div style="display:flex; justify-content:space-between; flex-wrap:wrap; gap:10px; margin-bottom:10px;">
                        <div>
                            <strong>Order #CM-<%= order.getId() %></strong>
                            <span style="color:var(--muted); font-size:12px; margin-left:8px;">
                                <%= order.getCreatedAt() != null ? HtmlUtil.escapeHtml(order.getCreatedAt().toString()) : "" %>
                            </span>
                        </div>
                        <div style="display:flex; align-items:center; gap:10px;">
                            <span class="status-badge confirmed"><%= HtmlUtil.escapeHtml(order.getStatus()) %></span>
                            <strong><%= HtmlUtil.escapeHtml(PriceUtil.formatInr(order.getTotalAmount())) %></strong>
                        </div>
                    </div>

                    <% if (order.getItems() != null && !order.getItems().isEmpty()) { %>
                        <div style="font-size:12px; color:var(--muted);">
                            <% for (OrderItem oi : order.getItems()) { %>
                                <div>
                                    • <%= HtmlUtil.escapeHtml(oi.getProductName() != null ? oi.getProductName() : "Product #" + oi.getProductId()) %>
                                    (× <%= oi.getQuantity() %> @ <%= HtmlUtil.escapeHtml(PriceUtil.formatInr(oi.getUnitPrice())) %>)
                                </div>
                            <% } %>
                        </div>
                    <% } %>
                </div>
                <% } %>
            <% } %>
        </section>

        <aside>
            <div class="panel">
                <h3 style="margin-top:0;">Profile Settings</h3>
                <p style="font-size:12px; color:var(--muted); margin-bottom:16px;">
                    Email: <strong><%= HtmlUtil.escapeHtml(navUser != null ? navUser.getEmail() : "") %></strong><br>
                    Role: <strong><%= HtmlUtil.escapeHtml(navUser != null ? navUser.getRole() : "") %></strong>
                </p>

                <form method="post" action="<%= ctx %>/dashboard">
                    <input type="hidden" name="csrfToken" value="<%= HtmlUtil.escapeHtml(navCsrf) %>">
                    <input type="hidden" name="action" value="updateProfile">

                    <div class="form-group">
                        <label for="profileName">Display Name</label>
                        <input id="profileName" class="form-control" type="text" name="name" required
                               minlength="2" maxlength="100"
                               value="<%= HtmlUtil.escapeHtml(navUser != null ? navUser.getName() : "") %>">
                    </div>

                    <button type="submit" class="btn btn-primary btn-full">Save Profile</button>
                </form>
            </div>

            <div class="panel">
                <h3 style="margin-top:0;">Change Password</h3>
                <form method="post" action="<%= ctx %>/dashboard">
                    <input type="hidden" name="csrfToken" value="<%= HtmlUtil.escapeHtml(navCsrf) %>">
                    <input type="hidden" name="action" value="changePassword">

                    <div class="form-group">
                        <label for="currentPassword">Current Password</label>
                        <input id="currentPassword" class="form-control" type="password" name="currentPassword" required>
                    </div>
                    <div class="form-group">
                        <label for="newPassword">New Password (min 8 chars)</label>
                        <input id="newPassword" class="form-control" type="password" name="newPassword" required minlength="8">
                    </div>
                    <div class="form-group">
                        <label for="confirmPassword">Confirm New Password</label>
                        <input id="confirmPassword" class="form-control" type="password" name="confirmPassword" required minlength="8">
                    </div>

                    <button type="submit" class="btn btn-secondary btn-full">Update Password</button>
                </form>
            </div>
        </aside>
    </div>

    <%@ include file="/WEB-INF/views/partials/footer.jspf" %>
</main>

</body>
</html>
