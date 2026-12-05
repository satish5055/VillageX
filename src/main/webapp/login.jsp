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
    <title>Login | VillageX</title>
    <%@ include file="/WEB-INF/jspf/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/jspf/navbar.jspf" %>
<main class="container py-5">
    <div class="row justify-content-center">
        <div class="col-lg-9">
            <div class="card vx-auth-card">
                <div class="row g-0">
                    <div class="col-md-5 vx-auth-aside p-4 p-lg-5 d-flex flex-column justify-content-between">
                        <div>
                            <span class="badge badge-vx-orange rounded-pill mb-3">Welcome Back</span>
                            <h3 class="fw-bold text-white mb-3">Sign in to VillageX</h3>
                            <p class="small opacity-90">
                                Access your Customer, Vendor, Delivery Partner, or Admin dashboard from one unified rural marketplace account.
                            </p>
                        </div>
                        <ul class="list-unstyled small opacity-90 d-flex flex-column gap-2 mb-0">
                            <li><i class="bi bi-check-circle-fill me-2 text-warning"></i>BCrypt encrypted credentials</li>
                            <li><i class="bi bi-check-circle-fill me-2 text-warning"></i>Role-based secure dashboards</li>
                            <li><i class="bi bi-check-circle-fill me-2 text-warning"></i>Live order &amp; delivery tracking</li>
                        </ul>
                    </div>
                    <div class="col-md-7 p-4 p-lg-5 bg-white">
                        <c:if test="${param.next == '/admin/dashboard'}">
                            <span class="badge badge-vx-orange mb-2"><i class="bi bi-shield-lock me-1"></i>Administrator Portal</span>
                        </c:if>
                        <h4 class="fw-bold mb-1">${param.next == '/admin/dashboard' ? 'Admin Sign In' : 'Account Sign In'}</h4>
                        <p class="muted small mb-4">Enter your registered email and password</p>
                        <%@ include file="/WEB-INF/jspf/alerts.jspf" %>
                        <c:if test="${param.registered == '1'}">
                            <div class="alert alert-success">Registration successful. Please login.</div>
                        </c:if>
                        <c:if test="${param.registered == 'vendor'}">
                            <div class="alert alert-success">Vendor application submitted. Admin verification is pending. Please login.</div>
                        </c:if>
                        <c:if test="${param.registered == 'delivery'}">
                            <div class="alert alert-success">Delivery partner application submitted. Admin approval is pending. Please login.</div>
                        </c:if>
                        <c:if test="${param.reset == '1'}">
                            <div class="alert alert-success">Password updated successfully. Please login with your new password.</div>
                        </c:if>
                        <c:if test="${param.loggedOut == '1'}">
                            <div class="alert alert-info">You have been logged out securely.</div>
                        </c:if>
                        <c:if test="${param.suspended == '1'}">
                            <div class="alert alert-danger">Your session ended because your account is suspended or inactive.</div>
                        </c:if>

                        <form method="post" action="${pageContext.request.contextPath}/login" data-loading="true">
                            <input type="hidden" name="csrfToken" value="${fn:escapeXml(sessionScope.csrfToken)}">
                            <c:if test="${not empty requestScope.next or not empty param.next}">
                                <input type="hidden" name="next" value="${fn:escapeXml(not empty requestScope.next ? requestScope.next : param.next)}">
                            </c:if>
                            <div class="mb-3">
                                <label class="form-label small fw-semibold" for="loginEmail">Email Address</label>
                                <input id="loginEmail" class="form-control" type="email" name="email"
                                       value="${fn:escapeXml(requestScope.email)}" required maxlength="150" placeholder="you@example.com">
                            </div>
                            <div class="mb-3">
                                <div class="d-flex justify-content-between align-items-center mb-1">
                                    <label class="form-label small fw-semibold mb-0" for="loginPassword">Password</label>
                                    <a class="small text-success text-decoration-none fw-semibold" href="${pageContext.request.contextPath}/forgot-password">Forgot password?</a>
                                </div>
                                <div class="input-group">
                                    <input id="loginPassword" class="form-control" type="password" name="password" required>
                                    <button type="button" class="btn btn-outline-secondary" data-toggle-password="loginPassword" aria-label="Show password">
                                        <i class="bi bi-eye"></i>
                                    </button>
                                </div>
                            </div>
                            <button class="btn btn-success btn-lg w-100 mt-2" type="submit">Sign In</button>
                        </form>

                        <div class="border-top mt-4 pt-3 small d-flex flex-column gap-1">
                            <span>New to VillageX? <a class="fw-semibold text-success text-decoration-none" href="${pageContext.request.contextPath}/register">Create Customer Account</a></span>
                            <span class="muted">Want to sell or deliver? <a class="text-success text-decoration-none" href="${pageContext.request.contextPath}/vendor-register">Become a Vendor</a> &middot; <a class="text-success text-decoration-none" href="${pageContext.request.contextPath}/delivery-register">Delivery Partner</a></span>
                            <span class="muted">Platform administrator? <a class="text-success fw-semibold text-decoration-none" href="${pageContext.request.contextPath}/admin/dashboard">Admin Console Sign In</a></span>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>
</main>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
</body>
</html>
