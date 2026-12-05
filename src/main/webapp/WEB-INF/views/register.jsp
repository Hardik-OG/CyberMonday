<%@ page import="com.cybermonday.util.HtmlUtil" %>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isELIgnored="true" %>

<%
    String errorMessage = (String) request.getAttribute("errorMessage");
    String nameValue = (String) request.getAttribute("name");
    String emailValue = (String) request.getAttribute("email");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Create Account — CyberMonday</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/assets/css/cybermonday.css">
</head>
<body>

<%@ include file="/WEB-INF/views/partials/navbar.jspf" %>

<main>
    <div class="auth-wrapper">
        <h1>Create your account</h1>
        <p class="subtitle">Save your cart across sessions and track CyberMonday orders.</p>

        <% if (errorMessage != null && !errorMessage.isBlank()) { %>
            <div class="alert alert-error" role="alert">
                <span>⚠️</span>
                <div><%= HtmlUtil.escapeHtml(errorMessage) %></div>
            </div>
        <% } %>

        <form method="post" action="<%= ctx %>/register">
            <input type="hidden" name="csrfToken" value="<%= HtmlUtil.escapeHtml(navCsrf) %>">

            <div class="form-group">
                <label for="name">Full Name</label>
                <input id="name" class="form-control" type="text" name="name" required
                       minlength="2" maxlength="100" autocomplete="name"
                       placeholder="Alex Sharma" value="<%= HtmlUtil.escapeHtml(nameValue) %>">
            </div>

            <div class="form-group">
                <label for="email">Email Address</label>
                <input id="email" class="form-control" type="email" name="email" required
                       autocomplete="email" placeholder="alex@example.com"
                       value="<%= HtmlUtil.escapeHtml(emailValue) %>">
            </div>

            <div class="form-group">
                <label for="password">Password (minimum 8 characters)</label>
                <input id="password" class="form-control" type="password" name="password" required
                       minlength="8" maxlength="128" autocomplete="new-password"
                       placeholder="At least 8 characters">
            </div>

            <div class="form-group">
                <label for="confirmPassword">Confirm Password</label>
                <input id="confirmPassword" class="form-control" type="password" name="confirmPassword" required
                       minlength="8" maxlength="128" autocomplete="new-password"
                       placeholder="Re-enter your password">
            </div>

            <button type="submit" class="btn btn-primary btn-full" style="margin-top: 8px;">
                Create Account →
            </button>
        </form>

        <p style="margin: 20px 0 0; font-size: 13px; color: var(--muted); text-align: center;">
            Already have an account?
            <a href="<%= ctx %>/login" style="color: var(--purple); font-weight: 700; text-decoration: none;">
                Sign in
            </a>
        </p>
    </div>

    <%@ include file="/WEB-INF/views/partials/footer.jspf" %>
</main>

</body>
</html>
