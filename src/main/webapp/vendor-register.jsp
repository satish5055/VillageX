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
    <title>Become a Vendor | VillageX</title>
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
                            <span class="badge badge-vx-orange rounded-pill mb-3">Vendor Onboarding</span>
                            <h3 class="fw-bold text-white mb-3">Grow Your Village Business Online</h3>
                            <p class="small opacity-90">
                                Submit your business profile for verification. Approved vendors publish products, manage orders, and track revenue.
                            </p>
                        </div>
                        <ul class="list-unstyled small opacity-90 d-flex flex-column gap-2 mb-0">
                            <li><i class="bi bi-check-circle-fill me-2 text-warning"></i>Step 1: Register &amp; submit details</li>
                            <li><i class="bi bi-check-circle-fill me-2 text-warning"></i>Step 2: Admin verifies application</li>
                            <li><i class="bi bi-check-circle-fill me-2 text-warning"></i>Step 3: Publish products &amp; earn</li>
                        </ul>
                    </div>
                    <div class="col-md-8 p-4 p-lg-5 bg-white">
                        <h4 class="fw-bold mb-1">Become a VillageX Vendor</h4>
                        <p class="muted small mb-4">Complete owner and business verification details</p>
                        <%@ include file="/WEB-INF/jspf/alerts.jspf" %>

                        <form method="post" action="${pageContext.request.contextPath}/vendor-register" enctype="multipart/form-data" data-loading="true">
                            <input type="hidden" name="csrfToken" value="${fn:escapeXml(sessionScope.csrfToken)}">

                            <div class="row g-3 mb-3">
                                <div class="col-md-6">
                                    <label class="form-label small fw-semibold" for="ownerName">Full Name *</label>
                                    <input id="ownerName" class="form-control" name="ownerName"
                                           value="${fn:escapeXml(requestScope.ownerName)}" required maxlength="100">
                                </div>
                                <div class="col-md-6">
                                    <label class="form-label small fw-semibold" for="mobileNumber">Mobile Number *</label>
                                    <input id="mobileNumber" class="form-control" type="tel" name="mobileNumber"
                                           value="${fn:escapeXml(requestScope.mobileNumber)}" required maxlength="15">
                                </div>
                            </div>

                            <div class="row g-3 mb-3">
                                <div class="col-md-6">
                                    <label class="form-label small fw-semibold" for="vendorEmail">Email *</label>
                                    <input id="vendorEmail" class="form-control" type="email" name="email"
                                           value="${fn:escapeXml(requestScope.email)}" required maxlength="150">
                                </div>
                                <div class="col-md-6">
                                    <label class="form-label small fw-semibold" for="vendorPassword">Password (min 8 chars) *</label>
                                    <div class="input-group">
                                        <input id="vendorPassword" class="form-control" type="password" name="password" minlength="8" required>
                                        <button type="button" class="btn btn-outline-secondary" data-toggle-password="vendorPassword" aria-label="Show password">
                                            <i class="bi bi-eye"></i>
                                        </button>
                                    </div>
                                </div>
                            </div>

                            <hr class="my-3">

                            <div class="row g-3 mb-3">
                                <div class="col-md-4">
                                    <label class="form-label small fw-semibold" for="villageName">Village *</label>
                                    <input id="villageName" class="form-control" name="villageName"
                                           value="${fn:escapeXml(requestScope.villageName)}" required maxlength="100">
                                </div>
                                <div class="col-md-4">
                                    <label class="form-label small fw-semibold" for="district">District *</label>
                                    <input id="district" class="form-control" name="district"
                                           value="${fn:escapeXml(requestScope.district)}" required maxlength="100">
                                </div>
                                <div class="col-md-4">
                                    <label class="form-label small fw-semibold" for="state">State *</label>
                                    <input id="state" class="form-control" name="state"
                                           value="${fn:escapeXml(requestScope.state)}" required maxlength="100">
                                </div>
                            </div>

                            <div class="row g-3 mb-3">
                                <div class="col-md-5">
                                    <label class="form-label small fw-semibold" for="businessName">Business Name *</label>
                                    <input id="businessName" class="form-control" name="businessName"
                                           value="${fn:escapeXml(requestScope.businessName)}" required maxlength="150">
                                </div>
                                <div class="col-md-4">
                                    <label class="form-label small fw-semibold" for="businessType">Business Category *</label>
                                    <input id="businessType" class="form-control" name="businessType" list="businessTypes"
                                           value="${fn:escapeXml(requestScope.businessType)}" required maxlength="100">
                                    <datalist id="businessTypes">
                                        <option value="Agriculture &amp; Produce">
                                        <option value="Dairy &amp; Livestock">
                                        <option value="Grocery &amp; Kirana">
                                        <option value="Handicrafts &amp; Artisan">
                                        <option value="Women-Led Home Business">
                                        <option value="Tailoring &amp; Apparel">
                                        <option value="Hardware &amp; Farm Tools">
                                        <option value="Local Services">
                                    </datalist>
                                </div>
                                <div class="col-md-3">
                                    <label class="form-label small fw-semibold" for="pincode">Pincode</label>
                                    <input id="pincode" class="form-control" name="pincode"
                                           value="${fn:escapeXml(requestScope.pincode)}" maxlength="10">
                                </div>
                            </div>

                            <div class="row g-3 mb-3">
                                <div class="col-md-6">
                                    <label class="form-label small fw-semibold" for="ecosystemCategory">Ecosystem Hub</label>
                                    <select id="ecosystemCategory" class="form-select" name="ecosystemCategory">
                                        <option value="GENERAL" ${requestScope.ecosystemCategory == 'GENERAL' ? 'selected' : ''}>General Marketplace</option>
                                        <option value="AGRICULTURE" ${requestScope.ecosystemCategory == 'AGRICULTURE' ? 'selected' : ''}>Agriculture Hub</option>
                                        <option value="DAIRY" ${requestScope.ecosystemCategory == 'DAIRY' ? 'selected' : ''}>Dairy &amp; Livestock</option>
                                        <option value="WOMEN_ENTREPRENEUR" ${requestScope.ecosystemCategory == 'WOMEN_ENTREPRENEUR' ? 'selected' : ''}>Women Entrepreneurs</option>
                                        <option value="SERVICES" ${requestScope.ecosystemCategory == 'SERVICES' ? 'selected' : ''}>Local Services</option>
                                    </select>
                                </div>
                                <div class="col-md-6">
                                    <label class="form-label small fw-semibold" for="businessDocument">Business Document (PDF/JPG/PNG, max 5MB)</label>
                                    <input id="businessDocument" class="form-control" type="file" name="businessDocument" accept=".pdf,.jpg,.jpeg,.png">
                                </div>
                            </div>

                            <div class="mb-3">
                                <label class="form-label small fw-semibold" for="businessAddress">Business Address *</label>
                                <input id="businessAddress" class="form-control" name="businessAddress"
                                       value="${fn:escapeXml(requestScope.businessAddress)}" required maxlength="500">
                            </div>

                            <div class="mb-4">
                                <label class="form-label small fw-semibold" for="businessDescription">Business Description</label>
                                <textarea id="businessDescription" class="form-control" name="businessDescription" rows="2" maxlength="1000"><c:out value="${requestScope.businessDescription}"/></textarea>
                            </div>

                            <button class="btn btn-success btn-lg w-100" type="submit">Submit Vendor Application</button>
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
