<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="vxPageType" value="dashboard" scope="request"/>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width,initial-scale=1">
    <title>Delivery Management | VillageX Admin</title>
    <%@ include file="/WEB-INF/jspf/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/jspf/dashboard-header.jspf" %>
<div class="vx-dash-shell">
    <jsp:include page="/WEB-INF/views/admin/sidebar.jspf">
        <jsp:param name="active" value="delivery"/>
    </jsp:include>
    <main class="vx-dash-main">
        <div class="container-fluid px-0" style="max-width:1280px;">
            <h3 class="section-title mb-3">Delivery Partners &amp; Assignments</h3>
            <%@ include file="/WEB-INF/jspf/alerts.jspf" %>

            <div class="card p-4 mb-4">
                <h5 class="mb-3">Assign Order to Delivery Partner</h5>
                <form method="post" action="${pageContext.request.contextPath}/admin/delivery" class="row g-2 align-items-end">
                    <input type="hidden" name="csrfToken" value="${fn:escapeXml(sessionScope.csrfToken)}">
                    <input type="hidden" name="action" value="assign">
                    <div class="col-md-4">
                        <label class="form-label small">Order</label>
                        <select class="form-select" name="orderId" required>
                            <c:forEach var="o" items="${requestScope.orders}">
                                <c:if test="${o.orderStatus != 'CANCELLED' and o.orderStatus != 'DELIVERED'}">
                                    <option value="${o.orderId}">
                                        <c:out value="${o.orderNumber}"/> (<c:out value="${o.orderStatus}"/>)
                                    </option>
                                </c:if>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="col-md-4">
                        <label class="form-label small">Approved Partner</label>
                        <select class="form-select" name="partnerId" required>
                            <c:forEach var="ap" items="${requestScope.approvedPartners}">
                                <option value="${ap.partnerId}">
                                    <c:out value="${ap.user.fullName}"/> (<c:out value="${ap.vehicleType}"/>)
                                </option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="col-md-2">
                        <label class="form-label small">Notes</label>
                        <input class="form-control" name="notes" maxlength="500">
                    </div>
                    <div class="col-md-2">
                        <button type="submit" class="btn btn-success w-100">Assign</button>
                    </div>
                </form>
            </div>

            <div class="card p-4 mb-4">
                <h5 class="mb-3">Delivery Partner Applications</h5>
                <div class="table-responsive">
                    <table class="table table-sm align-middle mb-0">
                        <thead>
                        <tr>
                            <th>Partner</th>
                            <th>Vehicle</th>
                            <th>Village</th>
                            <th>Status</th>
                            <th>Review</th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="dp" items="${requestScope.partners}">
                            <tr>
                                <td>
                                    <strong><c:out value="${dp.user.fullName}"/></strong>
                                    <div class="small muted"><c:out value="${dp.mobileNumber}"/></div>
                                </td>
                                <td><c:out value="${dp.vehicleType}"/> <c:out value="${dp.vehicleNumber}"/></td>
                                <td><c:out value="${dp.village != null ? dp.village.villageName : dp.district}"/></td>
                                <td><span class="badge ${dp.approvalStatus == 'APPROVED' ? 'text-bg-success' : 'text-bg-warning'}"><c:out value="${dp.approvalStatus}"/></span></td>
                                <td>
                                    <form method="post" action="${pageContext.request.contextPath}/admin/delivery" class="d-flex gap-1">
                                        <input type="hidden" name="csrfToken" value="${fn:escapeXml(sessionScope.csrfToken)}">
                                        <input type="hidden" name="partnerId" value="${dp.partnerId}">
                                        <input class="form-control form-control-sm" name="reason" placeholder="Reason if rejecting">
                                        <button type="submit" name="action" value="approve" class="btn btn-sm btn-success">Approve</button>
                                        <button type="submit" name="action" value="reject" class="btn btn-sm btn-outline-danger">Reject</button>
                                    </form>
                                </td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </div>
            </div>

            <div class="card p-4">
                <h5 class="mb-3">Recent Deliveries</h5>
                <div class="table-responsive">
                    <table class="table table-sm align-middle mb-0">
                        <thead><tr><th>Order</th><th>Partner</th><th>Delivery Status</th></tr></thead>
                        <tbody>
                        <c:forEach var="d" items="${requestScope.deliveries}">
                            <tr>
                                <td><c:out value="${d.order.orderNumber}"/></td>
                                <td><c:out value="${d.partner.user.fullName}"/></td>
                                <td><span class="badge text-bg-success"><c:out value="${d.deliveryStatus}"/></span></td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
    </main>
</div>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script src="${pageContext.request.contextPath}/assets/js/app.js"></script>
</body>
</html>
