<%@ page import="com.cybermonday.model.Cart" %>
<%@ page import="com.cybermonday.model.CartItem" %>
<%@ page import="com.cybermonday.model.Product" %>
<%@ page import="com.cybermonday.util.HtmlUtil" %>
<%@ page import="com.cybermonday.util.PriceUtil" %>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isELIgnored="true" %>

<%
    Cart cart = (Cart) request.getAttribute("cart");
    if (cart == null) cart = new Cart();
    String errorMessage = (String) request.getAttribute("errorMessage");
    String address = (String) request.getAttribute("address");
    String city = (String) request.getAttribute("city");
    String postalCode = (String) request.getAttribute("postalCode");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Checkout — CyberMonday</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/assets/css/cybermonday.css">
</head>
<body>

<%@ include file="/WEB-INF/views/partials/navbar.jspf" %>

<main>
    <div class="section-heading">
        <div>
            <h2>Secure Checkout</h2>
            <p>Confirm your shipping details and complete your CyberMonday order.</p>
        </div>
        <a href="<%= ctx %>/cart" class="btn btn-secondary">← Back to Cart</a>
    </div>

    <% if (errorMessage != null && !errorMessage.isBlank()) { %>
        <div class="alert alert-error" role="alert">
            <span>⚠️</span>
            <div><%= HtmlUtil.escapeHtml(errorMessage) %></div>
        </div>
    <% } %>

    <% if (cart.isEmpty()) { %>
        <div class="panel" style="text-align: center; padding: 48px 24px;">
            <h3>Nothing to check out</h3>
            <p style="color: var(--muted); font-size: 13px;">Your cart is empty. Add products before checking out.</p>
            <a href="<%= ctx %>/products" class="btn btn-primary">Explore Deals →</a>
        </div>
    <% } else { %>
        <div class="two-col-layout">
            <section class="panel">
                <h3 style="margin-top: 0;">Customer &amp; Delivery Information</h3>
                <p style="font-size: 13px; color: var(--muted); margin-bottom: 20px;">
                    Ordering as <strong><%= HtmlUtil.escapeHtml(navUser != null ? navUser.getName() : "") %></strong>
                    (<%= HtmlUtil.escapeHtml(navUser != null ? navUser.getEmail() : "") %>)
                </p>

                <form method="post" action="<%= ctx %>/checkout">
                    <input type="hidden" name="csrfToken" value="<%= HtmlUtil.escapeHtml(navCsrf) %>">

                    <div class="form-group">
                        <label for="address">Street Address</label>
                        <input id="address" class="form-control" type="text" name="address" required
                               minlength="5" maxlength="250" placeholder="42 MG Road, Indiranagar"
                               value="<%= HtmlUtil.escapeHtml(address) %>">
                    </div>

                    <div style="display:grid; grid-template-columns:1fr 1fr; gap:14px;">
                        <div class="form-group">
                            <label for="city">City</label>
                            <input id="city" class="form-control" type="text" name="city" required
                                   minlength="2" maxlength="100" placeholder="Bengaluru"
                                   value="<%= HtmlUtil.escapeHtml(city) %>">
                        </div>

                        <div class="form-group">
                            <label for="postalCode">PIN / Postal Code</label>
                            <input id="postalCode" class="form-control" type="text" name="postalCode" required
                                   minlength="4" maxlength="10" placeholder="560038"
                                   value="<%= HtmlUtil.escapeHtml(postalCode) %>">
                        </div>
                    </div>

                    <button type="submit" class="btn btn-primary btn-full" style="margin-top: 10px;">
                        Place Order (<%= HtmlUtil.escapeHtml(PriceUtil.formatInr(cart.getTotalAmount())) %>) →
                    </button>
                </form>
            </section>

            <aside class="panel">
                <h3 style="margin-top: 0;">Order Summary</h3>
                <% for (CartItem item : cart.getItems()) {
                    Product p = item.getProduct();
                    if (p == null) continue;
                %>
                <div style="display:flex; justify-content:space-between; font-size:13px; padding: 8px 0; border-bottom:1px solid var(--border);">
                    <span><%= HtmlUtil.escapeHtml(p.getName()) %> × <%= item.getQuantity() %></span>
                    <strong><%= HtmlUtil.escapeHtml(PriceUtil.formatInr(item.getLineTotal())) %></strong>
                </div>
                <% } %>

                <div style="display:flex; justify-content:space-between; font-size:13px; margin-top:14px; color:var(--green); font-weight:700;">
                    <span>CyberMonday Discount</span>
                    <span>− <%= HtmlUtil.escapeHtml(PriceUtil.formatInr(cart.getTotalSavings())) %></span>
                </div>
                <div style="display:flex; justify-content:space-between; font-size:20px; font-weight:850; margin-top:12px;">
                    <span>Grand Total</span>
                    <span><%= HtmlUtil.escapeHtml(PriceUtil.formatInr(cart.getTotalAmount())) %></span>
                </div>
            </aside>
        </div>
    <% } %>

    <%@ include file="/WEB-INF/views/partials/footer.jspf" %>
</main>

</body>
</html>
