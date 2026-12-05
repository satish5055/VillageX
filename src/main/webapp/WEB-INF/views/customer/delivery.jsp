<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="vxPageType" value="dashboard" scope="request"/>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width,initial-scale=1">
    <title>Delivery Tracking | VillageX</title>
    <%@ include file="/WEB-INF/jspf/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/jspf/dashboard-header.jspf" %>
<div class="vx-dash-shell">
    <jsp:include page="/WEB-INF/views/customer/sidebar.jspf"><jsp:param name="active" value="orders"/></jsp:include>
    <main class="vx-dash-main">
        <div class="container-fluid px-0" style="max-width:860px;">
    <div class="d-flex justify-content-between align-items-center mb-3">
        <h3 class="section-title mb-0">Delivery Tracking &mdash; <c:out value="${requestScope.order.orderNumber}"/></h3>
        <a class="btn btn-outline-success btn-sm" href="${pageContext.request.contextPath}/customer/order?id=${requestScope.order.orderId}">Back to Order</a>
    </div>

    <div class="card p-4">
        <div class="mb-3">
            <span class="muted small">Order Status:</span>
            <strong class="ms-1 text-success"><c:out value="${requestScope.order.orderStatus}"/></strong>
        </div>
        <c:choose>
            <c:when test="${requestScope.delivery == null}">
                <div class="alert alert-info mb-0">
                    A delivery partner has not been assigned to this order yet. Once packed and assigned, live delivery progress will appear here.
                </div>
            </c:when>
            <c:otherwise>
                <div class="row g-3 mb-3">
                    <div class="col-md-6">
                        <div class="border rounded p-3">
                            <div class="small muted">Delivery Partner</div>
                            <div class="fw-bold"><c:out value="${requestScope.delivery.partner.user.fullName}"/></div>
                            <div class="small muted">Phone: <c:out value="${requestScope.delivery.partner.mobileNumber}"/></div>
                            <div class="small muted">Vehicle: <c:out value="${requestScope.delivery.partner.vehicleType}"/></div>
                        </div>
                    </div>
                    <div class="col-md-6">
                        <div class="border rounded p-3">
                            <div class="small muted">Delivery Status</div>
                            <div class="fs-5 fw-bold text-success"><c:out value="${requestScope.delivery.deliveryStatus}"/></div>
                            <c:if test="${not empty requestScope.delivery.deliveryNotes}">
                                <div class="small muted mt-1"><c:out value="${requestScope.delivery.deliveryNotes}"/></div>
                            </c:if>
                        </div>
                    </div>
                </div>
            </c:otherwise>
        </c:choose>
    </div>
        </div>
    </main>
</div>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script src="${pageContext.request.contextPath}/assets/js/app.js"></script>
</body>
</html>
