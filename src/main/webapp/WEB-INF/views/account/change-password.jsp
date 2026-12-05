<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="vxPageType" value="dashboard" scope="request"/>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width,initial-scale=1">
    <title>Change Password | VillageX</title>
    <%@ include file="/WEB-INF/jspf/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/jspf/dashboard-header.jspf" %>
<div class="vx-dash-shell">
    <c:choose>
        <c:when test="${sessionScope.role == 'ADMIN'}">
            <jsp:include page="/WEB-INF/views/admin/sidebar.jspf"><jsp:param name="active" value="password"/></jsp:include>
        </c:when>
        <c:when test="${sessionScope.role == 'VENDOR'}">
            <jsp:include page="/WEB-INF/views/vendor/sidebar.jspf"><jsp:param name="active" value="password"/></jsp:include>
        </c:when>
        <c:when test="${sessionScope.role == 'DELIVERY_PARTNER'}">
            <jsp:include page="/WEB-INF/views/delivery/sidebar.jspf"><jsp:param name="active" value="password"/></jsp:include>
        </c:when>
        <c:otherwise>
            <jsp:include page="/WEB-INF/views/customer/sidebar.jspf"><jsp:param name="active" value="password"/></jsp:include>
        </c:otherwise>
    </c:choose>

    <main class="vx-dash-main">
        <div class="container-fluid px-0" style="max-width:620px;">
            <div class="vx-dash-titlebar">
                <h3 class="section-title mb-1">Change Password</h3>
                <p class="muted small mb-0">Keep your VillageX account credentials secure</p>
            </div>
            <div class="card p-4">
                <%@ include file="/WEB-INF/jspf/alerts.jspf" %>
                <form method="post" action="${pageContext.request.contextPath}/change-password" data-loading="true">
                    <input type="hidden" name="csrfToken" value="${fn:escapeXml(sessionScope.csrfToken)}">
                    <div class="mb-3">
                        <label class="form-label small fw-semibold" for="currentPassword">Current Password</label>
                        <input id="currentPassword" class="form-control" type="password" name="currentPassword" required>
                    </div>
                    <div class="mb-3">
                        <label class="form-label small fw-semibold" for="newPassword">New Password (minimum 8 characters)</label>
                        <input id="newPassword" class="form-control" type="password" name="newPassword" minlength="8" required>
                    </div>
                    <div class="mb-4">
                        <label class="form-label small fw-semibold" for="confirmPassword">Confirm New Password</label>
                        <input id="confirmPassword" class="form-control" type="password" name="confirmPassword" minlength="8" required>
                    </div>
                    <div class="d-flex gap-2">
                        <button type="submit" class="btn btn-success">Update Password</button>
                        <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/profile">Back to Profile</a>
                    </div>
                </form>
            </div>
        </div>
    </main>
</div>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script src="${pageContext.request.contextPath}/assets/js/app.js"></script>
</body>
</html>
