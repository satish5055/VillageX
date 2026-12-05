<%@ page contentType="text/html;charset=UTF-8" isErrorPage="true" %>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width,initial-scale=1">
    <title>Page Not Found | VillageX</title>
    <%@ include file="/WEB-INF/jspf/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/jspf/navbar.jspf" %>
<main class="container py-5 text-center" style="max-width:560px">
    <div class="card p-5">
        <div class="display-4 text-success mb-2">404</div>
        <h3>Page Not Found</h3>
        <p class="muted">The page you requested could not be found on VillageX.</p>
        <a class="btn btn-success" href="${pageContext.request.contextPath}/index.jsp">Return Home</a>
    </div>
</main>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
</body>
</html>
