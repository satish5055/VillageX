<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="vxPageType" value="dashboard" scope="request"/>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width,initial-scale=1">
    <title>Business Profile | VillageX</title>
    <%@ include file="/WEB-INF/jspf/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/jspf/dashboard-header.jspf" %>
<div class="vx-dash-shell">
    <jsp:include page="/WEB-INF/views/vendor/sidebar.jspf">
        <jsp:param name="active" value="bizProfile"/>
    </jsp:include>
    <main class="vx-dash-main">
        <div class="container-fluid px-0" style="max-width:1040px;">
            <h3 class="section-title mb-3">Business Profile</h3>
            <%@ include file="/WEB-INF/jspf/alerts.jspf" %>

            <c:if test="${requestScope.business != null}">
                <div class="card p-4">
                    <div class="d-flex justify-content-between align-items-center mb-3 pb-3 border-bottom">
                        <div>
                            <h5 class="mb-0"><c:out value="${requestScope.business.businessName}"/></h5>
                            <small class="muted">Verification Status:
                                <strong><c:out value="${requestScope.business.verificationStatus}"/></strong>
                            </small>
                        </div>
                        <c:if test="${not empty requestScope.business.documentPath}">
                            <a class="btn btn-sm btn-outline-success" target="_blank"
                               href="${pageContext.request.contextPath}/files/${fn:escapeXml(requestScope.business.documentPath)}">
                                <i class="bi bi-file-earmark-text me-1"></i>View Uploaded Document
                            </a>
                        </c:if>
                    </div>

                    <c:if test="${requestScope.business.verificationStatus == 'REJECTED' and not empty requestScope.business.rejectionReason}">
                        <div class="alert alert-danger">
                            <strong>Rejection Reason:</strong> <c:out value="${requestScope.business.rejectionReason}"/>
                        </div>
                    </c:if>

                    <form method="post" action="${pageContext.request.contextPath}/vendor/profile" enctype="multipart/form-data">
                        <input type="hidden" name="csrfToken" value="${fn:escapeXml(sessionScope.csrfToken)}">
                        <input type="hidden" name="businessId" value="${requestScope.business.businessId}">

                        <div class="row g-3 mb-3">
                            <div class="col-md-6">
                                <label class="form-label">Business Name *</label>
                                <input class="form-control" name="businessName" required maxlength="150"
                                       value="${fn:escapeXml(requestScope.business.businessName)}">
                            </div>
                            <div class="col-md-6">
                                <label class="form-label">Business Category *</label>
                                <input class="form-control" name="businessType" required maxlength="100"
                                       value="${fn:escapeXml(requestScope.business.businessType)}">
                            </div>
                        </div>

                        <div class="row g-3 mb-3">
                            <div class="col-md-6">
                                <label class="form-label">Contact Phone *</label>
                                <input class="form-control" name="contactPhone" required maxlength="15"
                                       value="${fn:escapeXml(requestScope.business.contactPhone)}">
                            </div>
                            <div class="col-md-6">
                                <label class="form-label">Ecosystem Section</label>
                                <select class="form-select" name="ecosystemCategory">
                                    <option value="GENERAL" ${requestScope.business.ecosystemCategory == 'GENERAL' ? 'selected' : ''}>General Marketplace</option>
                                    <option value="AGRICULTURE" ${requestScope.business.ecosystemCategory == 'AGRICULTURE' ? 'selected' : ''}>Agriculture Hub</option>
                                    <option value="DAIRY" ${requestScope.business.ecosystemCategory == 'DAIRY' ? 'selected' : ''}>Dairy &amp; Livestock</option>
                                    <option value="WOMEN_ENTREPRENEUR" ${requestScope.business.ecosystemCategory == 'WOMEN_ENTREPRENEUR' ? 'selected' : ''}>Women Entrepreneurs</option>
                                    <option value="SERVICES" ${requestScope.business.ecosystemCategory == 'SERVICES' ? 'selected' : ''}>Local Services</option>
                                </select>
                            </div>
                        </div>

                        <div class="row g-3 mb-3">
                            <div class="col-md-3">
                                <label class="form-label">Village *</label>
                                <input class="form-control" name="villageName" required maxlength="100"
                                       value="${fn:escapeXml(requestScope.business.village != null ? requestScope.business.village.villageName : '')}">
                            </div>
                            <div class="col-md-3">
                                <label class="form-label">District *</label>
                                <input class="form-control" name="district" required maxlength="100"
                                       value="${fn:escapeXml(requestScope.business.district)}">
                            </div>
                            <div class="col-md-3">
                                <label class="form-label">State *</label>
                                <input class="form-control" name="state" required maxlength="100"
                                       value="${fn:escapeXml(requestScope.business.state)}">
                            </div>
                            <div class="col-md-3">
                                <label class="form-label">Pincode</label>
                                <input class="form-control" name="pincode" maxlength="10"
                                       value="${fn:escapeXml(requestScope.business.village != null ? requestScope.business.village.pincode : '')}">
                            </div>
                        </div>

                        <div class="mb-3">
                            <label class="form-label">Business Address *</label>
                            <input class="form-control" name="businessAddress" required maxlength="500"
                                   value="${fn:escapeXml(requestScope.business.businessAddress)}">
                        </div>

                        <div class="mb-3">
                            <label class="form-label">Description</label>
                            <textarea class="form-control" name="description" rows="3" maxlength="1000"><c:out value="${requestScope.business.description}"/></textarea>
                        </div>

                        <div class="mb-4">
                            <label class="form-label">Replace Verification Document (optional, PDF/JPG/PNG)</label>
                            <input class="form-control" type="file" name="businessDocument" accept=".pdf,.jpg,.jpeg,.png">
                        </div>

                        <div class="d-flex gap-2">
                            <button type="submit" class="btn btn-success">Save Business Profile</button>
                            <c:if test="${requestScope.business.verificationStatus == 'REJECTED'}">
                                <button type="submit" name="resubmit" value="true" class="btn btn-outline-success">
                                    Save &amp; Resubmit for Approval
                                </button>
                            </c:if>
                        </div>
                    </form>
                </div>
            </c:if>
        </div>
    </main>
</div>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script src="${pageContext.request.contextPath}/assets/js/app.js"></script>
</body>
</html>
