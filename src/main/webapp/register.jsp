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
    <title>Join VillageX | Customer Registration</title>
    <%@ include file="/WEB-INF/jspf/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/jspf/navbar.jspf" %>
<main class="container py-5">
    <div class="row justify-content-center">
        <div class="col-lg-10">
            <div class="card vx-auth-card">
                <div class="row g-0">
                    <div class="col-md-4 vx-auth-aside p-4 p-lg-5 d-flex flex-column justify-content-between">
                        <div>
                            <span class="badge badge-vx-orange rounded-pill mb-3">Customer Account</span>
                            <h3 class="fw-bold text-white mb-3">Shop Directly from Local Villages</h3>
                            <p class="small opacity-90">
                                Order fresh produce, dairy, groceries, and crafts, book local services, and track every delivery.
                            </p>
                        </div>
                        <div class="small">
                            <div class="opacity-75 mb-1">Registering as a business or rider?</div>
                            <a class="text-white fw-semibold d-block" href="${pageContext.request.contextPath}/vendor-register">Vendor Onboarding &rarr;</a>
                            <a class="text-white fw-semibold d-block mt-1" href="${pageContext.request.contextPath}/delivery-register">Delivery Partner Sign Up &rarr;</a>
                        </div>
                    </div>
                    <div class="col-md-8 p-4 p-lg-5 bg-white">
                        <h4 class="fw-bold mb-1">Create Customer Account</h4>
                        <p class="muted small mb-4">Join your village's digital marketplace for free</p>
                        <%@ include file="/WEB-INF/jspf/alerts.jspf" %>
                        <form method="post" action="${pageContext.request.contextPath}/register" data-loading="true">
                            <input type="hidden" name="csrfToken" value="${fn:escapeXml(sessionScope.csrfToken)}">
                            <div class="mb-3">
                                <label class="form-label small fw-semibold" for="fullName">Full Name *</label>
                                <input id="fullName" class="form-control" name="fullName"
                                       value="${fn:escapeXml(requestScope.fullName)}" required maxlength="100">
                            </div>
                            <div class="row g-3 mb-3">
                                <div class="col-md-6">
                                    <label class="form-label small fw-semibold" for="registerEmail">Email *</label>
                                    <input id="registerEmail" class="form-control" type="email" name="email"
                                           value="${fn:escapeXml(requestScope.email)}" required maxlength="150">
                                </div>
                                <div class="col-md-6">
                                    <label class="form-label small fw-semibold" for="mobileNumber">Mobile Number</label>
                                    <input id="mobileNumber" class="form-control" type="tel" name="mobileNumber"
                                           value="${fn:escapeXml(requestScope.mobileNumber)}" placeholder="10-15 digits" maxlength="15">
                                </div>
                            </div>
                            <div class="row g-3 mb-3">
                                <div class="col-md-6">
                                    <label class="form-label small fw-semibold" for="villageName">Village</label>
                                    <input id="villageName" class="form-control" name="villageName" list="existingVillages"
                                           value="${fn:escapeXml(requestScope.villageName)}" maxlength="100" placeholder="e.g. Rampur">
                                    <datalist id="existingVillages">
                                        <c:forEach var="v" items="${requestScope.villages}">
                                            <option value="${fn:escapeXml(v.villageName)}">
                                        </c:forEach>
                                    </datalist>
                                </div>
                                <div class="col-md-6">
                                    <label class="form-label small fw-semibold" for="district">District</label>
                                    <input id="district" class="form-control" name="district"
                                           value="${fn:escapeXml(requestScope.district)}" maxlength="100">
                                </div>
                            </div>
                            <div class="row g-3 mb-3">
                                <div class="col-md-6">
                                    <label class="form-label small fw-semibold" for="state">State</label>
                                    <input id="state" class="form-control" name="state"
                                           value="${fn:escapeXml(requestScope.state)}" maxlength="100">
                                </div>
                                <div class="col-md-6">
                                    <label class="form-label small fw-semibold" for="pincode">Pincode</label>
                                    <input id="pincode" class="form-control" name="pincode"
                                           value="${fn:escapeXml(requestScope.pincode)}" maxlength="10">
                                </div>
                            </div>
                            <div class="row g-3 mb-4">
                                <div class="col-md-6">
                                    <label class="form-label small fw-semibold" for="registerPassword">Password (min 8 chars) *</label>
                                    <div class="input-group">
                                        <input id="registerPassword" class="form-control" type="password" name="password" minlength="8" required>
                                        <button type="button" class="btn btn-outline-secondary" data-toggle-password="registerPassword" aria-label="Show password">
                                            <i class="bi bi-eye"></i>
                                        </button>
                                    </div>
                                </div>
                                <div class="col-md-6">
                                    <label class="form-label small fw-semibold" for="confirmPassword">Confirm Password *</label>
                                    <input id="confirmPassword" class="form-control" type="password" name="confirmPassword" minlength="8" required>
                                </div>
                            </div>
                            <button class="btn btn-success btn-lg w-100" type="submit">Create Customer Account</button>
                        </form>
                        <p class="mt-3 mb-0 small">Already have an account? <a class="fw-semibold text-success text-decoration-none" href="${pageContext.request.contextPath}/login">Sign In</a></p>
                    </div>
                </div>
            </div>
        </div>
    </div>
</main>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
</body>
</html>
