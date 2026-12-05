<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isELIgnored="true" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Access Denied — CyberMonday</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/assets/css/cybermonday.css">
</head>
<body>

<%@ include file="/WEB-INF/views/partials/navbar.jspf" %>

<main>
    <div class="auth-wrapper" style="text-align:center;">
        <div style="font-size:52px; margin-bottom:10px;">🔒</div>
        <h1>Access Denied</h1>
        <p class="subtitle">
            Administrator privileges (<code>ADMIN</code> role) are required to access the Admin Analytics Dashboard.
        </p>
        <a href="<%= ctx %>/products" class="btn btn-primary">Return to Storefront</a>
    </div>

    <%@ include file="/WEB-INF/views/partials/footer.jspf" %>
</main>

</body>
</html>
