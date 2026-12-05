<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="vxPageType" value="dashboard" scope="request"/>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width,initial-scale=1">
    <title>Delivery Partner Dashboard | VillageX</title>
    <%@ include file="/WEB-INF/jspf/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/jspf/dashboard-header.jspf" %>
<div class="vx-dash-shell">
    <jsp:include page="/WEB-INF/views/delivery/sidebar.jspf">
        <jsp:param name="active" value="dashboard"/>
    </jsp:include>

    <main class="vx-dash-main">
        <div class="container-fluid px-0" style="max-width:1280px;">
            <div class="vx-dash-titlebar">
                <div class="d-flex flex-wrap justify-content-between align-items-center gap-2">
                    <div>
                        <span class="badge badge-vx-green mb-2">Village Logistics</span>
                        <h3 class="section-title mb-1">Assigned Orders &amp; Status</h3>
                        <p class="muted small mb-0">
                            <c:if test="${requestScope.partner != null}">
                                Vehicle: <strong><c:out value="${requestScope.partner.vehicleType}"/></strong>
                                <c:if test="${not empty requestScope.partner.vehicleNumber}"> (<c:out value="${requestScope.partner.vehicleNumber}"/>)</c:if>
                            </c:if>
                        </p>
                    </div>
                    <c:if test="${requestScope.partner != null}">
                        <span class="badge ${requestScope.partner.approvalStatus == 'APPROVED' ? 'badge-vx-green' : 'badge-vx-orange'} fs-6 px-3 py-2">
                            <c:out value="${requestScope.partner.approvalStatus}"/>
                        </span>
                    </c:if>
                </div>
            </div>

            <div class="row g-3 mb-4">
                <div class="col-6">
                    <div class="card p-3 vx-stat-card vx-stat-card-orange h-100">
                        <div class="muted small">Active Assignments</div>
                        <div class="fs-3 fw-bold tabular-nums" style="color:var(--vx-orange)"><c:out value="${fn:length(requestScope.activeDeliveries)}"/></div>
                    </div>
                </div>
                <div class="col-6">
                    <div class="card p-3 vx-stat-card h-100">
                        <div class="muted small">Past Deliveries</div>
                        <div class="fs-3 fw-bold text-success tabular-nums"><c:out value="${fn:length(requestScope.historyDeliveries)}"/></div>
                    </div>
                </div>
            </div>

            <%@ include file="/WEB-INF/jspf/alerts.jspf" %>

            <div id="status">
                <c:choose>
                    <c:when test="${empty requestScope.activeDeliveries}">
                        <div class="card p-5 text-center muted">
                            <i class="bi bi-truck fs-1 text-success d-block mb-2"></i>
                            No active deliveries assigned right now.
                        </div>
                    </c:when>
                    <c:otherwise>
                        <div class="d-flex flex-column gap-3">
                            <c:forEach var="d" items="${requestScope.activeDeliveries}">
                                <div class="card p-4">
                                    <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-2">
                                        <strong class="fs-5">Order <c:out value="${d.order.orderNumber}"/></strong>
                                        <span class="badge badge-vx-orange"><c:out value="${d.deliveryStatus}"/></span>
                                    </div>
                                    <div class="small muted mb-2">
                                        Customer: <strong><c:out value="${d.order.customer.fullName}"/></strong> &middot;
                                        Amount: <strong>&#8377;<c:out value="${d.order.totalAmount}"/></strong> (<c:out value="${d.order.paymentMethod}"/>)
                                    </div>
                                    <div class="small bg-light p-2 rounded-3 mb-3">
                                        <i class="bi bi-geo-alt-fill text-success me-1"></i><c:out value="${d.order.deliveryAddress}"/>
                                    </div>
                                    <form method="post" action="${pageContext.request.contextPath}/delivery/dashboard" class="row g-2" data-loading="true">
                                        <input type="hidden" name="csrfToken" value="${fn:escapeXml(sessionScope.csrfToken)}">
                                        <input type="hidden" name="deliveryId" value="${d.deliveryId}">
                                        <div class="col-md-5">
                                            <input class="form-control form-control-sm" name="notes" placeholder="Delivery notes (optional)">
                                        </div>
                                        <div class="col-md-4">
                                            <select class="form-select form-select-sm" name="deliveryStatus">
                                                <option value="ACCEPTED" ${d.deliveryStatus == 'ACCEPTED' ? 'selected' : ''}>ACCEPTED</option>
                                                <option value="PICKED_UP" ${d.deliveryStatus == 'PICKED_UP' ? 'selected' : ''}>PICKED_UP</option>
                                                <option value="OUT_FOR_DELIVERY" ${d.deliveryStatus == 'OUT_FOR_DELIVERY' ? 'selected' : ''}>OUT_FOR_DELIVERY</option>
                                                <option value="DELIVERED">DELIVERED</option>
                                                <option value="REJECTED">REJECT ASSIGNMENT</option>
                                                <option value="FAILED">DELIVERY FAILED</option>
                                            </select>
                                        </div>
                                        <div class="col-md-3 d-grid">
                                            <button type="submit" class="btn btn-success btn-sm">Update Status</button>
                                        </div>
                                    </form>
                                </div>
                            </c:forEach>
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
