<%@ page import="com.cybermonday.model.Cart" %>
<%@ page import="com.cybermonday.model.CartItem" %>
<%@ page import="com.cybermonday.model.Product" %>
<%@ page import="com.cybermonday.util.HtmlUtil" %>
<%@ page import="com.cybermonday.util.PriceUtil" %>
<%@ page import="com.cybermonday.util.ProductVisualUtil" %>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isELIgnored="true" %>

<%
    Cart cart = (Cart) request.getAttribute("cart");
    if (cart == null) cart = new Cart();
    String flashMessage = (String) request.getAttribute("flashMessage");
    String errorMessage = (String) request.getAttribute("errorMessage");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Shopping Cart — CyberMonday</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/assets/css/cybermonday.css">
</head>
<body>

<%@ include file="/WEB-INF/views/partials/navbar.jspf" %>

<main>
    <div class="section-heading">
        <div>
            <h2>Your Shopping Cart</h2>
            <p>Review quantities, CyberMonday savings, and proceed to checkout.</p>
        </div>
        <a href="<%= ctx %>/products" class="btn btn-secondary">← Continue Shopping</a>
    </div>

    <% if (flashMessage != null && !flashMessage.isBlank()) { %>
        <div class="alert alert-success" role="status">
            <span>✓</span>
            <div><%= HtmlUtil.escapeHtml(flashMessage) %></div>
        </div>
    <% } %>

    <% if (errorMessage != null && !errorMessage.isBlank()) { %>
        <div class="alert alert-error" role="alert">
            <span>⚠️</span>
            <div><%= HtmlUtil.escapeHtml(errorMessage) %></div>
        </div>
    <% } %>

    <% if (cart.isEmpty()) { %>
        <div class="panel" style="text-align: center; padding: 55px 24px;">
            <div style="font-size: 56px; margin-bottom: 12px;">🛒</div>
            <h3 style="margin: 0 0 8px;">Your cart is empty</h3>
            <p style="color: var(--muted); font-size: 13px; margin-bottom: 22px;">
                Explore our CyberMonday collection and add your favourite deals to get started.
            </p>
            <a href="<%= ctx %>/products" class="btn btn-primary">Browse CyberMonday Deals →</a>
        </div>
    <% } else { %>
        <div class="two-col-layout">
            <div class="panel">
                <table class="data-table">
                    <thead>
                        <tr>
                            <th>Product</th>
                            <th>Unit Price</th>
                            <th>Quantity</th>
                            <th>Line Total</th>
                            <th></th>
                        </tr>
                    </thead>
                    <tbody>
                        <% for (CartItem item : cart.getItems()) {
                            Product p = item.getProduct();
                            if (p == null) continue;
                        %>
                        <tr>
                            <td>
                                <div style="display:flex; align-items:center; gap:12px;">
                                    <span style="font-size: 28px;"><%= ProductVisualUtil.getEmoji(p.getName()) %></span>
                                    <div>
                                        <a href="<%= ctx %>/product?id=<%= p.getId() %>" style="font-weight:700; text-decoration:none;">
                                            <%= HtmlUtil.escapeHtml(p.getName()) %>
                                        </a>
                                        <div style="font-size: 11px; color: var(--muted);">
                                            Stock: <%= p.getStock() %> available
                                        </div>
                                    </div>
                                </div>
                            </td>
                            <td>
                                <strong><%= HtmlUtil.escapeHtml(PriceUtil.formatInr(item.getUnitPrice())) %></strong>
                                <% if (p.getDiscount() > 0) { %>
                                    <div style="font-size: 11px; color: var(--green);">
                                        <%= String.format(java.util.Locale.US, "%.0f", p.getDiscount()) %>% off
                                    </div>
                                <% } %>
                            </td>
                            <td>
                                <form method="post" action="<%= ctx %>/cart" style="display:flex; gap:6px; align-items:center;">
                                    <input type="hidden" name="csrfToken" value="<%= HtmlUtil.escapeHtml(navCsrf) %>">
                                    <input type="hidden" name="action" value="update">
                                    <input type="hidden" name="productId" value="<%= p.getId() %>">
                                    <input class="form-control" type="number" name="quantity"
                                           value="<%= item.getQuantity() %>" min="1" max="<%= Math.max(1, p.getStock()) %>"
                                           style="width: 72px; padding: 7px 10px;">
                                    <button type="submit" class="btn btn-secondary" style="padding: 7px 12px; font-size: 12px;">
                                        Update
                                    </button>
                                </form>
                            </td>
                            <td>
                                <strong><%= HtmlUtil.escapeHtml(PriceUtil.formatInr(item.getLineTotal())) %></strong>
                            </td>
                            <td>
                                <form method="post" action="<%= ctx %>/cart">
                                    <input type="hidden" name="csrfToken" value="<%= HtmlUtil.escapeHtml(navCsrf) %>">
                                    <input type="hidden" name="action" value="remove">
                                    <input type="hidden" name="productId" value="<%= p.getId() %>">
                                    <button type="submit" class="btn btn-danger" style="padding: 7px 11px; font-size: 12px;">
                                        Remove
                                    </button>
                                </form>
                            </td>
                        </tr>
                        <% } %>
                    </tbody>
                </table>
            </div>

            <aside class="panel">
                <h3 style="margin: 0 0 18px;">Order Summary</h3>
                <div style="display:flex; justify-content:space-between; font-size:13px; margin-bottom:10px; color:var(--muted);">
                    <span>Original Subtotal (<%= cart.getTotalItemCount() %> items)</span>
                    <span><%= HtmlUtil.escapeHtml(PriceUtil.formatInr(cart.getOriginalSubtotal())) %></span>
                </div>
                <div style="display:flex; justify-content:space-between; font-size:13px; margin-bottom:14px; color:var(--green); font-weight:700;">
                    <span>CyberMonday Savings</span>
                    <span>− <%= HtmlUtil.escapeHtml(PriceUtil.formatInr(cart.getTotalSavings())) %></span>
                </div>
                <hr style="border:none; border-top:1px solid var(--border); margin: 14px 0;">
                <div style="display:flex; justify-content:space-between; font-size:20px; font-weight:850; margin-bottom:20px;">
                    <span>Total Payable</span>
                    <span><%= HtmlUtil.escapeHtml(PriceUtil.formatInr(cart.getTotalAmount())) %></span>
                </div>

                <% if (navUser == null) { %>
                    <p style="font-size:12px; color:var(--muted); margin-bottom:14px;">
                        Sign in to complete checkout and save your order history. Your cart items will be preserved automatically.
                    </p>
                <% } %>

                <a href="<%= ctx %>/checkout" class="btn btn-primary btn-full">
                    Proceed to Checkout →
                </a>
            </aside>
        </div>
    <% } %>

    <%@ include file="/WEB-INF/views/partials/footer.jspf" %>
</main>

</body>
</html>
