<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="com.villagex.util.CsrfUtil" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<% CsrfUtil.ensureToken(request); %>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width,initial-scale=1">
    <title>Forgot Password | VillageX</title>
    <%@ include file="/WEB-INF/jspf/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/jspf/navbar.jspf" %>
<main class="container py-5" style="max-width:500px">
    <div class="card vx-auth-card p-4 p-md-5 bg-white">
        <span class="badge badge-vx-green align-self-start mb-2">Account Recovery</span>
        <h3 class="fw-bold mb-1">Forgot password</h3>
        <p class="muted small mb-4">Enter your registered email to receive a one-time password reset link.</p>
        <%@ include file="/WEB-INF/jspf/alerts.jspf" %>
        <form method="post" action="${pageContext.request.contextPath}/forgot-password" data-loading="true">
            <input type="hidden" name="csrfToken" value="${fn:escapeXml(sessionScope.csrfToken)}">
            <div class="mb-3">
                <label class="form-label small fw-semibold" for="resetEmail">Registered Email</label>
                <input id="resetEmail" class="form-control" type="email" name="email"
                       value="${fn:escapeXml(requestScope.email)}" required maxlength="150">
            </div>
            <button class="btn btn-success w-100" type="submit">Send Reset Link</button>
        </form>
        <p class="mt-3 mb-0 small"><a class="text-success text-decoration-none fw-semibold" href="${pageContext.request.contextPath}/login">&larr; Back to Login</a></p>
    </div>
</main>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
</body>
</html>
