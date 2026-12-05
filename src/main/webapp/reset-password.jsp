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
    <title>Reset Password | VillageX</title>
    <%@ include file="/WEB-INF/jspf/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/jspf/navbar.jspf" %>
<main class="container py-5" style="max-width:500px">
    <div class="card vx-auth-card p-4 p-md-5 bg-white">
        <span class="badge badge-vx-green align-self-start mb-2">Security</span>
        <h3 class="fw-bold mb-1">Reset password</h3>
        <p class="muted small mb-4">Choose a new password for your VillageX account.</p>
        <%@ include file="/WEB-INF/jspf/alerts.jspf" %>
        <c:choose>
            <c:when test="${requestScope.tokenValid}">
                <form method="post" action="${pageContext.request.contextPath}/reset-password" data-loading="true">
                    <input type="hidden" name="csrfToken" value="${fn:escapeXml(sessionScope.csrfToken)}">
                    <input type="hidden" name="token" value="${fn:escapeXml(requestScope.token)}">
                    <div class="mb-3">
                        <label class="form-label small fw-semibold" for="newPass">New Password (min 8 chars)</label>
                        <div class="input-group">
                            <input id="newPass" class="form-control" type="password" name="password" minlength="8" required>
                            <button type="button" class="btn btn-outline-secondary" data-toggle-password="newPass" aria-label="Show password">
                                <i class="bi bi-eye"></i>
                            </button>
                        </div>
                    </div>
                    <div class="mb-3">
                        <label class="form-label small fw-semibold" for="confirmNewPass">Confirm New Password</label>
                        <input id="confirmNewPass" class="form-control" type="password" name="confirmPassword" minlength="8" required>
                    </div>
                    <button class="btn btn-success w-100" type="submit">Update Password</button>
                </form>
            </c:when>
            <c:otherwise>
                <div class="alert alert-warning mb-3">This password reset link is invalid or has expired.</div>
                <a class="btn btn-outline-success w-100" href="${pageContext.request.contextPath}/forgot-password">Request a new reset link</a>
            </c:otherwise>
        </c:choose>
    </div>
</main>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
</body>
</html>
