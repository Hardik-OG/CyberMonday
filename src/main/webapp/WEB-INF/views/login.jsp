<%@ page import="com.cybermonday.util.HtmlUtil" %>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isELIgnored="true" %>

<%
    String errorMessage = (String) request.getAttribute("errorMessage");
    String emailValue = (String) request.getAttribute("email");
    String redirectTarget = (String) request.getAttribute("redirectTarget");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Sign In — CyberMonday</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/assets/css/cybermonday.css">
</head>
<body>

<%@ include file="/WEB-INF/views/partials/navbar.jspf" %>

<main>
    <div class="auth-wrapper">
        <h1>Welcome back</h1>
        <p class="subtitle">Sign in to manage your cart, track orders, and check out faster.</p>

        <% if (errorMessage != null && !errorMessage.isBlank()) { %>
            <div class="alert alert-error" role="alert">
                <span>⚠️</span>
                <div><%= HtmlUtil.escapeHtml(errorMessage) %></div>
            </div>
        <% } %>

        <form method="post" action="<%= ctx %>/login">
            <input type="hidden" name="csrfToken" value="<%= HtmlUtil.escapeHtml(navCsrf) %>">
            <% if (redirectTarget != null && !redirectTarget.isBlank()) { %>
                <input type="hidden" name="redirect" value="<%= HtmlUtil.escapeHtml(redirectTarget) %>">
            <% } %>

            <div class="form-group">
                <label for="email">Email Address</label>
                <input id="email" class="form-control" type="email" name="email" required
                       autocomplete="email" placeholder="you@example.com"
                       value="<%= HtmlUtil.escapeHtml(emailValue) %>">
            </div>

            <div class="form-group">
                <label for="password">Password</label>
                <input id="password" class="form-control" type="password" name="password" required
                       autocomplete="current-password" placeholder="Enter your password">
            </div>

            <button type="submit" class="btn btn-primary btn-full" style="margin-top: 8px;">
                Sign In →
            </button>
        </form>

        <p style="margin: 20px 0 0; font-size: 13px; color: var(--muted); text-align: center;">
            New to CyberMonday?
            <a href="<%= ctx %>/register" style="color: var(--purple); font-weight: 700; text-decoration: none;">
                Create an account
            </a>
        </p>
    </div>

    <%@ include file="/WEB-INF/views/partials/footer.jspf" %>
</main>

</body>
</html>
