<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="vxPageType" value="dashboard" scope="request"/>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width,initial-scale=1">
    <title>Vendor Sales Report | VillageX</title>
    <%@ include file="/WEB-INF/jspf/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/jspf/dashboard-header.jspf" %>
<div class="vx-dash-shell">
    <jsp:include page="/WEB-INF/views/vendor/sidebar.jspf">
        <jsp:param name="active" value="sales"/>
    </jsp:include>
    <main class="vx-dash-main">
        <div class="container-fluid px-0" style="max-width:1280px;">
            <h3 class="section-title mb-3">Sales &amp; Revenue Report</h3>
            <div class="row g-3 mb-4">
                <div class="col-md-4">
                    <div class="card p-4 vx-stat-card">
                        <div class="muted small">Net Revenue</div>
                        <div class="fs-2 fw-bold text-success">&#8377;<c:out value="${requestScope.totalRevenue}"/></div>
                    </div>
                </div>
                <div class="col-md-4">
                    <div class="card p-4 vx-stat-card">
                        <div class="muted small">Units Sold</div>
                        <div class="fs-2 fw-bold text-success"><c:out value="${requestScope.totalUnits}"/></div>
                    </div>
                </div>
                <div class="col-md-4">
                    <div class="card p-4 vx-stat-card">
                        <div class="muted small">Delivered Orders</div>
                        <div class="fs-2 fw-bold text-success"><c:out value="${requestScope.completedOrders}"/></div>
                    </div>
                </div>
            </div>
            <div class="card p-4">
                <h5>Order Breakdown</h5>
                <c:choose>
                    <c:when test="${empty requestScope.orders}">
                        <p class="muted mb-0">No orders recorded yet.</p>
                    </c:when>
                    <c:otherwise>
                        <div class="table-responsive">
                            <table class="table table-sm align-middle mb-0">
                                <thead>
                                <tr>
                                    <th>Order #</th>
                                    <th>Customer</th>
                                    <th>Total</th>
                                    <th>Payment</th>
                                    <th>Status</th>
                                </tr>
                                </thead>
                                <tbody>
                                <c:forEach var="o" items="${requestScope.orders}">
                                    <tr>
                                        <td><c:out value="${o.orderNumber}"/></td>
                                        <td><c:out value="${o.customer.fullName}"/></td>
                                        <td>&#8377;<c:out value="${o.totalAmount}"/></td>
                                        <td><c:out value="${o.paymentMethod}"/> (<c:out value="${o.paymentStatus}"/>)</td>
                                        <td><c:out value="${o.orderStatus}"/></td>
                                    </tr>
                                </c:forEach>
                                </tbody>
                            </table>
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
