<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="vxPageType" value="dashboard" scope="request"/>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width,initial-scale=1">
    <title>My Profile | VillageX</title>
    <%@ include file="/WEB-INF/jspf/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/jspf/dashboard-header.jspf" %>
<div class="vx-dash-shell">
    <c:choose>
        <c:when test="${sessionScope.role == 'ADMIN'}">
            <jsp:include page="/WEB-INF/views/admin/sidebar.jspf"><jsp:param name="active" value="profile"/></jsp:include>
        </c:when>
        <c:when test="${sessionScope.role == 'VENDOR'}">
            <jsp:include page="/WEB-INF/views/vendor/sidebar.jspf"><jsp:param name="active" value="profile"/></jsp:include>
        </c:when>
        <c:when test="${sessionScope.role == 'DELIVERY_PARTNER'}">
            <jsp:include page="/WEB-INF/views/delivery/sidebar.jspf"><jsp:param name="active" value="profile"/></jsp:include>
        </c:when>
        <c:otherwise>
            <jsp:include page="/WEB-INF/views/customer/sidebar.jspf"><jsp:param name="active" value="profile"/></jsp:include>
        </c:otherwise>
    </c:choose>

    <main class="vx-dash-main">
        <div class="container-fluid px-0" style="max-width:860px;">
            <div class="vx-dash-titlebar">
                <div class="d-flex flex-wrap justify-content-between align-items-center gap-2">
                    <div>
                        <h3 class="section-title mb-1">My Profile</h3>
                        <p class="muted small mb-0">Manage your personal and village contact details</p>
                    </div>
                    <a class="btn btn-outline-success btn-sm" href="${pageContext.request.contextPath}/change-password">
                        <i class="bi bi-shield-lock me-1"></i>Change Password
                    </a>
                </div>
            </div>

            <%@ include file="/WEB-INF/jspf/alerts.jspf" %>

            <div class="card p-4">
                <div class="d-flex flex-wrap gap-3 align-items-center pb-3 mb-4 border-bottom">
                    <div>
                        <div class="fw-bold fs-5"><c:out value="${requestScope.userAccount.fullName}"/></div>
                        <div class="muted small"><c:out value="${requestScope.userAccount.email}"/></div>
                    </div>
                    <div class="ms-auto d-flex gap-2">
                        <span class="badge badge-vx-green"><c:out value="${requestScope.userAccount.role}"/></span>
                        <span class="badge bg-light border text-dark"><c:out value="${requestScope.userAccount.status}"/></span>
                    </div>
                </div>

                <form method="post" action="${pageContext.request.contextPath}/profile" data-loading="true">
                    <input type="hidden" name="csrfToken" value="${fn:escapeXml(sessionScope.csrfToken)}">
                    <div class="row g-3 mb-3">
                        <div class="col-md-6">
                            <label class="form-label small fw-semibold" for="profileName">Full Name</label>
                            <input id="profileName" class="form-control" name="fullName"
                                   value="${fn:escapeXml(requestScope.userAccount.fullName)}" required maxlength="100">
                        </div>
                        <div class="col-md-6">
                            <label class="form-label small fw-semibold" for="profileMobile">Mobile Number</label>
                            <input id="profileMobile" class="form-control" type="tel" name="mobileNumber"
                                   value="${fn:escapeXml(requestScope.userAccount.mobileNumber)}" maxlength="15" placeholder="10-15 digits">
                        </div>
                    </div>
                    <div class="row g-3 mb-3">
                        <div class="col-md-6">
                            <label class="form-label small fw-semibold" for="profileVillage">Village</label>
                            <input id="profileVillage" class="form-control" name="villageName" list="villageList"
                                   value="${fn:escapeXml(requestScope.userAccount.village != null ? requestScope.userAccount.village.villageName : '')}" maxlength="100">
                            <datalist id="villageList">
                                <c:forEach var="v" items="${requestScope.villages}">
                                    <option value="${fn:escapeXml(v.villageName)}">
                                </c:forEach>
                            </datalist>
                        </div>
                        <div class="col-md-6">
                            <label class="form-label small fw-semibold" for="profileDistrict">District</label>
                            <input id="profileDistrict" class="form-control" name="district"
                                   value="${fn:escapeXml(requestScope.userAccount.village != null ? requestScope.userAccount.village.district : '')}" maxlength="100">
                        </div>
                    </div>
                    <div class="row g-3 mb-4">
                        <div class="col-md-6">
                            <label class="form-label small fw-semibold" for="profileState">State</label>
                            <input id="profileState" class="form-control" name="state"
                                   value="${fn:escapeXml(requestScope.userAccount.village != null ? requestScope.userAccount.village.state : '')}" maxlength="100">
                        </div>
                        <div class="col-md-6">
                            <label class="form-label small fw-semibold" for="profilePincode">Pincode</label>
                            <input id="profilePincode" class="form-control" name="pincode"
                                   value="${fn:escapeXml(requestScope.userAccount.village != null ? requestScope.userAccount.village.pincode : '')}" maxlength="10">
                        </div>
                    </div>
                    <button type="submit" class="btn btn-success">Save Profile</button>
                </form>
            </div>
        </div>
    </main>
</div>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script src="${pageContext.request.contextPath}/assets/js/app.js"></script>
</body>
</html>
