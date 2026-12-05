<%@ page import="java.util.List" %>
<%@ page import="java.util.Locale" %>
<%@ page import="com.cybermonday.model.Product" %>
<%@ page import="com.cybermonday.util.HtmlUtil" %>
<%@ page import="com.cybermonday.util.PriceUtil" %>
<%@ page import="com.cybermonday.util.ProductVisualUtil" %>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isELIgnored="true" %>

<%
    Product product = (Product) request.getAttribute("product");
    List<Product> relatedProducts = (List<Product>) request.getAttribute("relatedProducts");
    String name = product != null && product.getName() != null ? product.getName() : "Product";
    String category = ProductVisualUtil.resolveCategory(product);
    String emoji = ProductVisualUtil.getEmoji(name);
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><%= HtmlUtil.escapeHtml(name) %> — CyberMonday</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/assets/css/cybermonday.css">
</head>
<body>

<%@ include file="/WEB-INF/views/partials/navbar.jspf" %>

<main>
    <div style="margin-bottom: 18px; font-size: 12px; color: var(--muted);">
        <a href="<%= ctx %>/products" style="text-decoration:none;">Storefront</a> &rsaquo;
        <span><%= HtmlUtil.escapeHtml(category) %></span> &rsaquo;
        <strong><%= HtmlUtil.escapeHtml(name) %></strong>
    </div>

    <% if (product != null) { %>
    <section class="panel">
        <div class="detail-grid">
            <div class="detail-visual" aria-hidden="true">
                <span><%= emoji %></span>
            </div>

            <div>
                <div class="product-category"><%= HtmlUtil.escapeHtml(category) %></div>
                <h1 style="margin: 10px 0 12px; font-size: 30px; letter-spacing: -.8px;">
                    <%= HtmlUtil.escapeHtml(name) %>
                </h1>
                <p style="color: var(--muted); font-size: 14px; line-height: 1.75; margin-bottom: 22px;">
                    <%= HtmlUtil.escapeHtml(product.getDescription()) %>
                </p>

                <div class="price-row" style="margin-bottom: 8px;">
                    <span class="current-price" style="font-size: 32px;">
                        <%= HtmlUtil.escapeHtml(PriceUtil.formatInr(product.getDiscountedPriceDecimal())) %>
                    </span>
                    <% if (product.getDiscount() > 0) { %>
                        <span class="old-price" style="font-size: 15px;">
                            <%= HtmlUtil.escapeHtml(PriceUtil.formatInr(product.getPriceDecimal())) %>
                        </span>
                        <span class="sale-badge" style="position: static;">
                            <%= String.format(Locale.US, "%.0f", product.getDiscount()) %>% OFF
                        </span>
                    <% } %>
                </div>

                <div class="saving" style="font-size: 13px; margin-bottom: 16px;">
                    <% if (product.getDiscount() > 0) { %>
                        You save <%= HtmlUtil.escapeHtml(PriceUtil.formatInr(product.getSavingsDecimal())) %> on this deal
                    <% } else { %>
                        Great everyday CyberMonday value
                    <% } %>
                </div>

                <div class="stock-row" style="font-size: 13px; margin-bottom: 24px;">
                    <span class="stock-dot <%= product.getStock() <= 0 ? "out" : (product.getStock() <= 5 ? "low" : "") %>"></span>
                    <span>
                        <% if (product.getStock() <= 0) { %>
                            Currently out of stock
                        <% } else if (product.getStock() <= 5) { %>
                            Hurry — only <%= product.getStock() %> units left in stock
                        <% } else { %>
                            In stock (<%= product.getStock() %> available)
                        <% } %>
                    </span>
                </div>

                <form method="post" action="<%= ctx %>/cart" style="display:flex; gap:12px; flex-wrap:wrap; align-items:center;">
                    <input type="hidden" name="csrfToken" value="<%= HtmlUtil.escapeHtml(navCsrf) %>">
                    <input type="hidden" name="action" value="add">
                    <input type="hidden" name="productId" value="<%= product.getId() %>">
                    <input type="hidden" name="returnTo" value="/cart">

                    <label for="qtyInput" style="font-size: 12px; font-weight: 700;">Qty:</label>
                    <input id="qtyInput" class="form-control" type="number" name="quantity" value="1"
                           min="1" max="<%= Math.max(1, product.getStock()) %>"
                           style="width: 86px;" <%= product.getStock() <= 0 ? "disabled" : "" %>>

                    <button type="submit" class="btn btn-primary" <%= product.getStock() <= 0 ? "disabled" : "" %>>
                        <%= product.getStock() <= 0 ? "Out of stock" : "Add to Cart →" %>
                    </button>

                    <a href="<%= ctx %>/products" class="btn btn-secondary">Back to Catalog</a>
                </form>
            </div>
        </div>
    </section>
    <% } %>

    <% if (relatedProducts != null && !relatedProducts.isEmpty()) { %>
    <section style="margin-top: 36px;">
        <div class="section-heading">
            <div>
                <h2>Related Recommendations</h2>
                <p>Similar picks and top CyberMonday offers you may like.</p>
            </div>
        </div>

        <div class="product-grid">
            <% for (Product rel : relatedProducts) {
                String relName = rel.getName() == null ? "Product" : rel.getName();
            %>
            <article class="product-card">
                <a class="product-visual" href="<%= ctx %>/product?id=<%= rel.getId() %>">
                    <% if (rel.getDiscount() > 0) { %>
                        <span class="sale-badge"><%= String.format(Locale.US, "%.0f", rel.getDiscount()) %>% OFF</span>
                    <% } %>
                    <span class="product-emoji"><%= ProductVisualUtil.getEmoji(relName) %></span>
                </a>
                <div class="product-info">
                    <div class="product-category"><%= HtmlUtil.escapeHtml(ProductVisualUtil.resolveCategory(rel)) %></div>
                    <h3 class="product-title">
                        <a href="<%= ctx %>/product?id=<%= rel.getId() %>"><%= HtmlUtil.escapeHtml(relName) %></a>
                    </h3>
                    <div class="price-row">
                        <span class="current-price"><%= HtmlUtil.escapeHtml(PriceUtil.formatInr(rel.getDiscountedPriceDecimal())) %></span>
                    </div>
                </div>
            </article>
            <% } %>
        </div>
    </section>
    <% } %>

    <%@ include file="/WEB-INF/views/partials/footer.jspf" %>
</main>

</body>
</html>
