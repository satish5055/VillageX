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
    <title>Become a Delivery Partner | VillageX</title>
    <%@ include file="/WEB-INF/jspf/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/jspf/navbar.jspf" %>
<main class="container py-5">
    <div class="row justify-content-center">
        <div class="col-lg-9">
            <div class="card vx-auth-card">
                <div class="row g-0">
                    <div class="col-md-4 vx-auth-aside p-4 p-lg-5 d-flex flex-column justify-content-between">
                        <div>
                            <span class="badge badge-vx-orange rounded-pill mb-3">Village Logistics</span>
                            <h3 class="fw-bold text-white mb-3">Deliver Across Local Villages</h3>
                            <p class="small opacity-90">
                                Earn on local village deliveries. Register your vehicle and submit your profile for admin approval.
                            </p>
                        </div>
                        <a class="text-white small fw-semibold" href="${pageContext.request.contextPath}/login">Already approved? Sign In &rarr;</a>
                    </div>
                    <div class="col-md-8 p-4 p-lg-5 bg-white">
                        <h4 class="fw-bold mb-1">Delivery Partner Registration</h4>
                        <p class="muted small mb-4">Fill in your details and vehicle information</p>
                        <%@ include file="/WEB-INF/jspf/alerts.jspf" %>

                        <form method="post" action="${pageContext.request.contextPath}/delivery-register" data-loading="true">
                            <input type="hidden" name="csrfToken" value="${fn:escapeXml(sessionScope.csrfToken)}">
                            <div class="row g-3 mb-3">
                                <div class="col-md-6"><label class="form-label small fw-semibold">Full Name *</label><input class="form-control" name="fullName" required maxlength="100"></div>
                                <div class="col-md-6"><label class="form-label small fw-semibold">Mobile Number *</label><input class="form-control" type="tel" name="mobileNumber" required maxlength="15"></div>
                            </div>
                            <div class="row g-3 mb-3">
                                <div class="col-md-6"><label class="form-label small fw-semibold">Email *</label><input class="form-control" type="email" name="email" required maxlength="150"></div>
                                <div class="col-md-6">
                                    <label class="form-label small fw-semibold" for="dpPass">Password (min 8 chars) *</label>
                                    <div class="input-group">
                                        <input id="dpPass" class="form-control" type="password" name="password" minlength="8" required>
                                        <button type="button" class="btn btn-outline-secondary" data-toggle-password="dpPass" aria-label="Show password">
                                            <i class="bi bi-eye"></i>
                                        </button>
                                    </div>
                                </div>
                            </div>
                            <div class="row g-3 mb-3">
                                <div class="col-md-3"><label class="form-label small fw-semibold">Village *</label><input class="form-control" name="villageName" required maxlength="100"></div>
                                <div class="col-md-3"><label class="form-label small fw-semibold">District *</label><input class="form-control" name="district" required maxlength="100"></div>
                                <div class="col-md-3"><label class="form-label small fw-semibold">State *</label><input class="form-control" name="state" required maxlength="100"></div>
                                <div class="col-md-3"><label class="form-label small fw-semibold">Pincode</label><input class="form-control" name="pincode" maxlength="10"></div>
                            </div>
                            <div class="row g-3 mb-4">
                                <div class="col-md-4">
                                    <label class="form-label small fw-semibold">Vehicle Type *</label>
                                    <select class="form-select" name="vehicleType" required>
                                        <option value="MOTORCYCLE">Motorcycle / Scooter</option>
                                        <option value="BICYCLE">Bicycle</option>
                                        <option value="VAN">Pickup Van / Auto</option>
                                        <option value="ON_FOOT">On Foot (Same Village)</option>
                                    </select>
                                </div>
                                <div class="col-md-4"><label class="form-label small fw-semibold">Vehicle Number</label><input class="form-control" name="vehicleNumber" maxlength="40"></div>
                                <div class="col-md-4"><label class="form-label small fw-semibold">Driving License #</label><input class="form-control" name="licenseNumber" maxlength="60"></div>
                            </div>
                            <button type="submit" class="btn btn-success btn-lg w-100">Submit Delivery Application</button>
                        </form>
                    </div>
                </div>
            </div>
        </div>
    </div>
</main>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
</body>
</html>
