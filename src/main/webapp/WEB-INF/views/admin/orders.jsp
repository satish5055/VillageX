<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="vxPageType" value="dashboard" scope="request"/>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width,initial-scale=1">
    <title>Orders Management | VillageX Admin</title>
    <%@ include file="/WEB-INF/jspf/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/jspf/dashboard-header.jspf" %>
<div class="vx-dash-shell">
    <jsp:include page="/WEB-INF/views/admin/sidebar.jspf">
        <jsp:param name="active" value="orders"/>
    </jsp:include>
    <main class="vx-dash-main">
        <div class="container-fluid px-0" style="max-width:1280px;">
            <h3 class="section-title mb-3">All Platform Orders</h3>
            <%@ include file="/WEB-INF/jspf/alerts.jspf" %>
            <div class="card overflow-hidden">
                <div class="table-responsive">
                    <table class="table table-hover align-middle mb-0">
                        <thead class="table-light">
                        <tr>
                            <th>Order #</th>
                            <th>Customer</th>
                            <th>Vendor</th>
                            <th>Total</th>
                            <th>Payment</th>
                            <th>Status</th>
                            <th>Update</th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="o" items="${requestScope.orders}">
                            <tr>
                                <td><strong><c:out value="${o.orderNumber}"/></strong></td>
                                <td><c:out value="${o.customer.fullName}"/></td>
                                <td><c:out value="${o.business != null ? o.business.businessName : '-'}"/></td>
                                <td>&#8377;<c:out value="${o.totalAmount}"/></td>
                                <td><c:out value="${o.paymentMethod}"/> (<c:out value="${o.paymentStatus}"/>)</td>
                                <td><span class="badge text-bg-success"><c:out value="${o.orderStatus}"/></span></td>
                                <td>
                                    <form method="post" action="${pageContext.request.contextPath}/admin/orders" class="d-flex gap-1">
                                        <input type="hidden" name="csrfToken" value="${fn:escapeXml(sessionScope.csrfToken)}">
                                        <input type="hidden" name="orderId" value="${o.orderId}">
                                        <select name="orderStatus" class="form-select form-select-sm">
                                            <option value="PLACED" ${o.orderStatus == 'PLACED' ? 'selected' : ''}>PLACED</option>
                                            <option value="CONFIRMED" ${o.orderStatus == 'CONFIRMED' ? 'selected' : ''}>CONFIRMED</option>
                                            <option value="PROCESSING" ${o.orderStatus == 'PROCESSING' ? 'selected' : ''}>PROCESSING</option>
                                            <option value="PACKED" ${o.orderStatus == 'PACKED' ? 'selected' : ''}>PACKED</option>
                                            <option value="READY_FOR_PICKUP" ${o.orderStatus == 'READY_FOR_PICKUP' ? 'selected' : ''}>READY_FOR_PICKUP</option>
                                            <option value="OUT_FOR_DELIVERY" ${o.orderStatus == 'OUT_FOR_DELIVERY' ? 'selected' : ''}>OUT_FOR_DELIVERY</option>
                                            <option value="DELIVERED" ${o.orderStatus == 'DELIVERED' ? 'selected' : ''}>DELIVERED</option>
                                            <option value="CANCELLED" ${o.orderStatus == 'CANCELLED' ? 'selected' : ''}>CANCELLED</option>
                                            <option value="RETURNED" ${o.orderStatus == 'RETURNED' ? 'selected' : ''}>RETURNED</option>
                                        </select>
                                        <button type="submit" class="btn btn-sm btn-outline-success">Save</button>
                                    </form>
                                </td>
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
