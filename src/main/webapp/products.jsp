<%@ page import="java.util.List" %>
<%@ page import="java.util.Locale" %>
<%@ page import="com.cybermonday.model.Product" %>
<%@ page import="com.cybermonday.model.Category" %>
<%@ page import="com.cybermonday.util.HtmlUtil" %>
<%@ page import="com.cybermonday.util.PriceUtil" %>
<%@ page import="com.cybermonday.util.ProductVisualUtil" %>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isELIgnored="true" %>

<%
    List<Product> products = (List<Product>) request.getAttribute("products");
    List<Product> featuredDeals = (List<Product>) request.getAttribute("featuredDeals");
    List<Product> recentlyViewed = (List<Product>) request.getAttribute("recentlyViewed");
    List<Category> categories = (List<Category>) request.getAttribute("categories");
    String errorMessage = (String) request.getAttribute("errorMessage");
    String activeSort = (String) request.getAttribute("activeSort");
    if (activeSort == null) activeSort = "featured";
%>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>CyberMonday — Unmissable Deals</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/assets/css/cybermonday.css">
</head>
<body>

<%@ include file="/WEB-INF/views/partials/navbar.jspf" %>

<main>

    <% if (errorMessage != null && !errorMessage.isBlank()) { %>
        <div class="alert alert-error" role="alert">
            <span style="font-size: 20px;">⚠️</span>
            <div>
                <strong>Database Notice:</strong> <%= HtmlUtil.escapeHtml(errorMessage) %>
            </div>
        </div>
    <% } %>

    <section class="hero">
        <div class="hero-content">
            <div class="eyebrow">✦ THE BIGGEST SALE EVENT</div>

            <h1>
                Deals worth<br>
                <span>the excitement.</span>
            </h1>

            <p>
                Discover everyday essentials, smart technology and
                handpicked favourites at prices you'll love.
            </p>

            <div class="hero-actions">
                <a href="#deals" class="hero-btn primary">
                    Explore the deals &nbsp; →
                </a>

                <a href="#benefits" class="hero-btn secondary">
                    Why CyberMonday?
                </a>
            </div>
        </div>

        <div class="hero-art">
            <span class="big-icon">🛍️</span>
            <span class="floating">EXTRA VALUE ✦</span>
        </div>
    </section>

    <section class="benefits" id="benefits">
        <div class="benefit">
            <div class="benefit-icon">⚡</div>
            <div>
                <strong>Deals worth discovering</strong>
                <small>Explore our selected product range</small>
            </div>
        </div>

        <div class="benefit">
            <div class="benefit-icon">✦</div>
            <div>
                <strong>Clear, honest pricing</strong>
                <small>Exact discounts and savings shown upfront</small>
            </div>
        </div>

        <div class="benefit">
            <div class="benefit-icon">✓</div>
            <div>
                <strong>Shop with confidence</strong>
                <small>Real-time stock check and instant checkout</small>
            </div>
        </div>
    </section>

    <% if (featuredDeals != null && !featuredDeals.isEmpty()) { %>
    <section class="featured-section" id="featured">
        <div class="section-heading">
            <div>
                <h2>Top CyberMonday Picks</h2>
                <p>Highest-discount in-stock items curated for you.</p>
            </div>
        </div>

        <div class="featured-grid">
            <% for (Product deal : featuredDeals) {
                String dealName = deal.getName() == null ? "Product" : deal.getName();
            %>
            <a class="featured-card" href="<%= ctx %>/product?id=<%= deal.getId() %>">
                <div class="featured-emoji"><%= ProductVisualUtil.getEmoji(dealName) %></div>
                <div class="featured-meta">
                    <span class="featured-tag">
                        <%= String.format(Locale.US, "%.0f", deal.getDiscount()) %>% OFF
                    </span>
                    <h3><%= HtmlUtil.escapeHtml(dealName) %></h3>
                    <div class="featured-price">
                        <%= HtmlUtil.escapeHtml(PriceUtil.formatInr(deal.getDiscountedPriceDecimal())) %>
                    </div>
                </div>
            </a>
            <% } %>
        </div>
    </section>
    <% } %>

    <section id="deals">
        <div class="section-heading">
            <div>
                <h2>Explore the collection.</h2>
                <p>Find your next favourite at a great price.</p>
            </div>

            <div class="count-pill">
                <span id="productCount"><%= products == null ? 0 : products.size() %></span> products
            </div>
        </div>

        <div class="toolbar">
            <div class="filters" role="group" aria-label="Filter by category">
                <button class="filter-btn active" data-filter="All">All deals</button>
                <% if (categories != null && !categories.isEmpty()) {
                    for (Category cat : categories) { %>
                        <button class="filter-btn" data-filter="<%= HtmlUtil.escapeHtml(cat.getName()) %>">
                            <%= HtmlUtil.escapeHtml(cat.getName()) %>
                        </button>
                <%  }
                } else { %>
                    <button class="filter-btn" data-filter="Technology">Technology</button>
                    <button class="filter-btn" data-filter="Fashion">Fashion</button>
                    <button class="filter-btn" data-filter="Home">Home</button>
                    <button class="filter-btn" data-filter="Beauty">Beauty</button>
                    <button class="filter-btn" data-filter="Books">Books</button>
                <% } %>
            </div>

            <div class="toolbar-controls">
                <form method="get" action="<%= ctx %>/products" style="margin:0;">
                    <select class="sort-select" name="sort" aria-label="Sort products" onchange="this.form.submit()">
                        <option value="featured" <%= "featured".equals(activeSort) ? "selected" : "" %>>Sort: Featured</option>
                        <option value="discount-desc" <%= "discount-desc".equals(activeSort) ? "selected" : "" %>>Biggest Discount</option>
                        <option value="price-asc" <%= "price-asc".equals(activeSort) ? "selected" : "" %>>Price: Low to High</option>
                        <option value="price-desc" <%= "price-desc".equals(activeSort) ? "selected" : "" %>>Price: High to Low</option>
                        <option value="name-asc" <%= "name-asc".equals(activeSort) ? "selected" : "" %>>Name: A to Z</option>
                    </select>
                </form>

                <label class="search-box">
                    <span>⌕</span>
                    <input type="search" id="productSearch"
                           placeholder="Search products..."
                           aria-label="Search products">
                </label>
            </div>
        </div>

        <div class="product-grid" id="productGrid">

            <% if (products != null && !products.isEmpty()) { %>

                <% for (Product product : products) {
                    String name = product.getName() == null ? "Product" : product.getName();
                    String category = ProductVisualUtil.resolveCategory(product);
                    String emoji = ProductVisualUtil.getEmoji(name);
                    int stockCount = product.getStock();
                %>

                <article class="product-card"
                         data-id="<%= product.getId() %>"
                         data-name="<%= HtmlUtil.escapeHtml(name).toLowerCase(Locale.ROOT) %>"
                         data-category="<%= HtmlUtil.escapeHtml(category) %>"
                         data-description="<%= HtmlUtil.escapeHtml(product.getDescription()) %>"
                         data-price="<%= product.getPrice() %>"
                         data-discount="<%= product.getDiscount() %>"
                         data-stock="<%= stockCount %>"
                         data-title="<%= HtmlUtil.escapeHtml(name) %>"
                         data-emoji="<%= emoji %>">

                    <a class="product-visual" href="<%= ctx %>/product?id=<%= product.getId() %>">
                        <% if (product.getDiscount() > 0) { %>
                            <span class="sale-badge">
                                <%= String.format(Locale.US, "%.0f", product.getDiscount()) %>% OFF
                            </span>
                        <% } %>

                        <span class="product-emoji"><%= emoji %></span>
                        <span class="visual-label">CYBER PICK</span>
                    </a>

                    <div class="product-info">
                        <div class="product-category"><%= HtmlUtil.escapeHtml(category) %></div>

                        <h3 class="product-title">
                            <a href="<%= ctx %>/product?id=<%= product.getId() %>">
                                <%= HtmlUtil.escapeHtml(name) %>
                            </a>
                        </h3>

                        <p class="product-description">
                            <%= HtmlUtil.escapeHtml(product.getDescription()) %>
                        </p>

                        <div class="price-row">
                            <span class="current-price">
                                <%= HtmlUtil.escapeHtml(PriceUtil.formatInr(product.getDiscountedPriceDecimal())) %>
                            </span>
                            <% if (product.getDiscount() > 0) { %>
                                <span class="old-price">
                                    <%= HtmlUtil.escapeHtml(PriceUtil.formatInr(product.getPriceDecimal())) %>
                                </span>
                            <% } %>
                        </div>

                        <div class="saving">
                            <% if (product.getDiscount() > 0) { %>
                                You save <%= HtmlUtil.escapeHtml(PriceUtil.formatInr(product.getSavingsDecimal())) %>
                            <% } else { %>
                                Great everyday value
                            <% } %>
                        </div>

                        <div class="stock-row">
                            <span class="stock-dot <%= stockCount <= 0 ? "out" : (stockCount <= 5 ? "low" : "") %>"></span>
                            <span class="stock-text">
                                <% if (stockCount <= 0) { %>
                                    Currently unavailable
                                <% } else if (stockCount <= 5) { %>
                                    Only <%= stockCount %> left
                                <% } else { %>
                                    In stock · <%= stockCount %> available
                                <% } %>
                            </span>
                        </div>
                    </div>

                    <div class="product-actions">
                        <form method="post" action="<%= ctx %>/cart" style="margin:0;">
                            <input type="hidden" name="csrfToken" value="<%= HtmlUtil.escapeHtml(navCsrf) %>">
                            <input type="hidden" name="action" value="add">
                            <input type="hidden" name="productId" value="<%= product.getId() %>">
                            <input type="hidden" name="quantity" value="1">
                            <input type="hidden" name="returnTo" value="/cart">
                            <button type="submit" class="add-cart-btn" <%= stockCount <= 0 ? "disabled" : "" %>>
                                <%= stockCount <= 0 ? "Out of stock" : "Add to cart" %>
                            </button>
                        </form>
                        <button class="details-btn" type="button" title="Quick Preview">Quick view</button>
                    </div>
                </article>

                <% } %>

            <% } else { %>

                <div class="empty-state" style="display:block">
                    <strong>No products available yet</strong>
                    Please check the product database and try again.
                </div>

            <% } %>

            <div class="empty-state" id="noResults">
                <strong>No matching products</strong>
                Try another search or select a different category.
            </div>
        </div>
    </section>

    <% if (recentlyViewed != null && !recentlyViewed.isEmpty()) { %>
    <section class="featured-section" style="margin-top: 42px;">
        <div class="section-heading">
            <div>
                <h2>Recently Viewed</h2>
                <p>Pick up right where you left off.</p>
            </div>
        </div>
        <div class="featured-grid">
            <% for (Product recent : recentlyViewed) {
                String rName = recent.getName() == null ? "Product" : recent.getName();
            %>
            <a class="featured-card" href="<%= ctx %>/product?id=<%= recent.getId() %>">
                <div class="featured-emoji"><%= ProductVisualUtil.getEmoji(rName) %></div>
                <div class="featured-meta">
                    <span class="featured-tag"><%= HtmlUtil.escapeHtml(ProductVisualUtil.resolveCategory(recent)) %></span>
                    <h3><%= HtmlUtil.escapeHtml(rName) %></h3>
                    <div class="featured-price">
                        <%= HtmlUtil.escapeHtml(PriceUtil.formatInr(recent.getDiscountedPriceDecimal())) %>
                    </div>
                </div>
            </a>
            <% } %>
        </div>
    </section>
    <% } %>

    <%@ include file="/WEB-INF/views/partials/footer.jspf" %>

</main>

<div class="modal-backdrop" id="productModal" role="dialog"
     aria-modal="true" aria-labelledby="modalTitle">

    <div class="modal">
        <div class="modal-top">
            <h2 id="modalTitle">Product details</h2>
            <button type="button" class="close-modal"
                    id="closeModal" aria-label="Close">✕</button>
        </div>

        <div class="modal-visual" id="modalEmoji">🛍️</div>
        <p class="modal-description" id="modalDescription"></p>
        <div class="modal-price" id="modalPrice"></div>
        <div class="old-price" id="modalOldPrice"></div>
        <div class="saving" id="modalSaving"></div>
        <div class="modal-stock" id="modalStock"></div>

        <div class="modal-actions">
            <a id="modalDetailLink" class="btn btn-primary btn-full" href="#">Open full product page →</a>
        </div>
    </div>
</div>

<script>
"use strict";

document.addEventListener("DOMContentLoaded", function () {
    const cards = Array.from(document.querySelectorAll(".product-card"));
    const searchInput = document.getElementById("productSearch");
    const filterButtons = document.querySelectorAll(".filter-btn");
    const countLabel = document.getElementById("productCount");
    const noResults = document.getElementById("noResults");
    const modal = document.getElementById("productModal");
    const closeModalButton = document.getElementById("closeModal");
    const contextPath = "<%= HtmlUtil.escapeHtml(ctx) %>";

    let activeCategory = "all";

    function formatCurrency(amount) {
        return new Intl.NumberFormat("en-IN", {
            style: "currency",
            currency: "INR",
            minimumFractionDigits: 2,
            maximumFractionDigits: 2
        }).format(amount);
    }

    function applyFilters() {
        const query = searchInput ? searchInput.value.trim().toLowerCase() : "";
        let visibleCount = 0;

        cards.forEach(function (card) {
            const searchableText = [
                card.dataset.name || "",
                card.dataset.title || "",
                card.dataset.category || "",
                card.dataset.description || ""
            ].join(" ").toLowerCase();

            const matchesSearch = searchableText.includes(query);
            const category = (card.dataset.category || "").toLowerCase();
            const matchesCategory =
                activeCategory === "all" ||
                category === activeCategory ||
                (activeCategory === "technology" && category === "tech") ||
                (activeCategory === "tech" && category === "technology");

            const visible = matchesSearch && matchesCategory;
            card.style.display = visible ? "" : "none";
            if (visible) visibleCount++;
        });

        if (countLabel) countLabel.textContent = visibleCount;
        if (noResults) noResults.style.display = visibleCount === 0 ? "block" : "none";
    }

    if (searchInput) {
        searchInput.addEventListener("input", applyFilters);
    }

    filterButtons.forEach(function (button) {
        button.addEventListener("click", function () {
            filterButtons.forEach(function (item) { item.classList.remove("active"); });
            button.classList.add("active");
            activeCategory = (button.dataset.filter || "all").toLowerCase();
            applyFilters();
        });
    });

    function openProductDetails(card) {
        const id = card.dataset.id || "";
        const title = card.dataset.title || "Product";
        const description = card.dataset.description || "";
        const emoji = card.dataset.emoji || "🛍️";
        const originalPrice = Number(card.dataset.price) || 0;
        const discount = Math.max(0, Math.min(100, Number(card.dataset.discount) || 0));
        const stock = Number(card.dataset.stock) || 0;
        const finalPrice = originalPrice * (1 - discount / 100);

        document.getElementById("modalTitle").textContent = title;
        document.getElementById("modalDescription").textContent = description;
        document.getElementById("modalEmoji").textContent = emoji;
        document.getElementById("modalPrice").textContent = formatCurrency(finalPrice);
        document.getElementById("modalOldPrice").textContent = discount > 0 ? formatCurrency(originalPrice) : "";
        document.getElementById("modalSaving").textContent = discount > 0
            ? "You save " + formatCurrency(originalPrice - finalPrice) + " (" + discount + "% off)"
            : "Great everyday value";
        document.getElementById("modalStock").textContent = stock > 0
            ? stock + " units in stock"
            : "Currently unavailable";
        document.getElementById("modalDetailLink").href = contextPath + "/product?id=" + encodeURIComponent(id);

        modal.classList.add("open");
    }

    cards.forEach(function (card) {
        const detailsButton = card.querySelector(".details-btn");
        if (detailsButton) {
            detailsButton.addEventListener("click", function () {
                openProductDetails(card);
            });
        }
    });

    function closeProductDetails() {
        if (modal) modal.classList.remove("open");
    }

    if (closeModalButton) closeModalButton.addEventListener("click", closeProductDetails);
    if (modal) {
        modal.addEventListener("click", function (event) {
            if (event.target === modal) closeProductDetails();
        });
    }
    document.addEventListener("keydown", function (event) {
        if (event.key === "Escape") closeProductDetails();
    });

    applyFilters();
});
</script>
</body>
</html>
