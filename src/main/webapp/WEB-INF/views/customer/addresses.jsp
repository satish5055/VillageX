<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="vxPageType" value="dashboard" scope="request"/>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width,initial-scale=1">
    <title>Delivery Addresses | VillageX</title>
    <%@ include file="/WEB-INF/jspf/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/jspf/dashboard-header.jspf" %>
<div class="vx-dash-shell">
    <jsp:include page="/WEB-INF/views/customer/sidebar.jspf">
        <jsp:param name="active" value="addresses"/>
    </jsp:include>
    <main class="vx-dash-main">
        <div class="container-fluid px-0" style="max-width:1280px;">
            <h3 class="section-title mb-3">Delivery Addresses</h3>
            <%@ include file="/WEB-INF/jspf/alerts.jspf" %>

            <div class="card p-4 mb-4">
                <h5 class="mb-3">Add New Address</h5>
                <form method="post" action="${pageContext.request.contextPath}/customer/addresses">
                    <input type="hidden" name="csrfToken" value="${fn:escapeXml(sessionScope.csrfToken)}">
                    <div class="row g-3 mb-3">
                        <div class="col-md-6">
                            <label class="form-label">Recipient Name *</label>
                            <input class="form-control" name="recipientName" required maxlength="100">
                        </div>
                        <div class="col-md-6">
                            <label class="form-label">Mobile Number *</label>
                            <input class="form-control" type="tel" name="phone" required maxlength="15">
                        </div>
                    </div>
                    <div class="row g-3 mb-3">
                        <div class="col-md-6">
                            <label class="form-label">Address Line 1 *</label>
                            <input class="form-control" name="addressLine1" required maxlength="250" placeholder="House / Ward / Landmark">
                        </div>
                        <div class="col-md-6">
                            <label class="form-label">Address Line 2</label>
                            <input class="form-control" name="addressLine2" maxlength="250">
                        </div>
                    </div>
                    <div class="row g-3 mb-3">
                        <div class="col-md-3">
                            <label class="form-label">Village *</label>
                            <input class="form-control" name="villageName" required maxlength="100">
                        </div>
                        <div class="col-md-3">
                            <label class="form-label">District *</label>
                            <input class="form-control" name="district" required maxlength="100">
                        </div>
                        <div class="col-md-3">
                            <label class="form-label">State *</label>
                            <input class="form-control" name="state" required maxlength="100">
                        </div>
                        <div class="col-md-3">
                            <label class="form-label">Pincode *</label>
                            <input class="form-control" name="pincode" required maxlength="10">
                        </div>
                    </div>
                    <div class="form-check mb-3">
                        <input class="form-check-input" type="checkbox" id="defAddr" name="defaultAddress" value="true">
                        <label class="form-check-label" for="defAddr">Set as default delivery address</label>
                    </div>
                    <button type="submit" class="btn btn-success">Save Address</button>
                </form>
            </div>

            <div class="row g-3">
                <c:forEach var="a" items="${requestScope.addresses}">
                    <div class="col-md-6">
                        <div class="card p-3 h-100">
                            <div class="d-flex justify-content-between align-items-start mb-1">
                                <strong><c:out value="${a.recipientName}"/></strong>
                                <c:if test="${a.defaultAddress}">
                                    <span class="badge text-bg-success">Default</span>
                                </c:if>
                            </div>
                            <div class="small muted mb-1">Phone: <c:out value="${a.phone}"/></div>
                            <p class="small mb-3"><c:out value="${a.toFormattedSnapshot()}"/></p>
                            <form method="post" action="${pageContext.request.contextPath}/customer/addresses" class="mt-auto">
                                <input type="hidden" name="csrfToken" value="${fn:escapeXml(sessionScope.csrfToken)}">
                                <input type="hidden" name="action" value="delete">
                                <input type="hidden" name="addressId" value="${a.addressId}">
                                <button type="submit" class="btn btn-sm btn-outline-danger" data-confirm="Delete this address?">Delete</button>
                            </form>
                        </div>
                    </div>
                </c:forEach>
            </div>
        </div>
    </main>
</div>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script src="${pageContext.request.contextPath}/assets/js/app.js"></script>
</body>
</html>
