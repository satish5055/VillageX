<%@ page contentType="text/html;charset=UTF-8" isErrorPage="true" %>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width,initial-scale=1">
    <title>Server Error | VillageX</title>
    <%@ include file="/WEB-INF/jspf/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/jspf/navbar.jspf" %>
<main class="container py-5 text-center" style="max-width:560px">
    <div class="card p-5">
        <div class="display-4 text-warning mb-2">500</div>
        <h3>Something went wrong</h3>
        <p class="muted">An unexpected error occurred while processing your request. Please try again shortly.</p>
        <a class="btn btn-success" href="${pageContext.request.contextPath}/index.jsp">Return Home</a>
    </div>
</main>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
</body>
</html>
