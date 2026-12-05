<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="vxPageType" value="dashboard" scope="request"/>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width,initial-scale=1">
    <title>Vendor Orders | VillageX</title>
    <%@ include file="/WEB-INF/jspf/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/jspf/dashboard-header.jspf" %>
<div class="vx-dash-shell">
    <jsp:include page="/WEB-INF/views/vendor/sidebar.jspf">
        <jsp:param name="active" value="orders"/>
    </jsp:include>
    <main class="vx-dash-main">
        <div class="container-fluid px-0" style="max-width:1280px;">
            <h3 class="section-title mb-3">Vendor Order Management</h3>
            <%@ include file="/WEB-INF/jspf/alerts.jspf" %>
            <c:choose>
                <c:when test="${empty requestScope.orders}">
                    <div class="card p-5 text-center muted">No customer orders received for your business yet.</div>
                </c:when>
                <c:otherwise>
                    <div class="d-flex flex-column gap-3">
                        <c:forEach var="o" items="${requestScope.orders}">
                            <div class="card p-4">
                                <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-2">
                                    <div>
                                        <strong class="fs-5"><c:out value="${o.orderNumber}"/></strong>
                                        <span class="muted small ms-2">Customer: <c:out value="${o.customer.fullName}"/></span>
                                    </div>
                                    <span class="badge text-bg-success"><c:out value="${o.orderStatus}"/></span>
                                </div>
                                <div class="small muted mb-2">Deliver to: <c:out value="${o.deliveryAddress}"/></div>
                                <ul class="small mb-3">
                                    <c:forEach var="oi" items="${o.items}">
                                        <li><c:out value="${oi.productNameSnapshot}"/> &times; <c:out value="${oi.quantity}"/> = &#8377;<c:out value="${oi.lineTotal}"/></li>
                                    </c:forEach>
                                </ul>
                                <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 pt-2 border-top">
                                    <strong>Order Total: &#8377;<c:out value="${o.totalAmount}"/> (<c:out value="${o.paymentMethod}"/>)</strong>
                                    <form method="post" action="${pageContext.request.contextPath}/vendor/orders" class="d-flex gap-2">
                                        <input type="hidden" name="csrfToken" value="${fn:escapeXml(sessionScope.csrfToken)}">
                                        <input type="hidden" name="orderId" value="${o.orderId}">
                                        <select name="orderStatus" class="form-select form-select-sm">
                                            <option value="CONFIRMED" ${o.orderStatus == 'CONFIRMED' ? 'selected' : ''}>CONFIRMED</option>
                                            <option value="PROCESSING" ${o.orderStatus == 'PROCESSING' ? 'selected' : ''}>PROCESSING</option>
                                            <option value="PACKED" ${o.orderStatus == 'PACKED' ? 'selected' : ''}>PACKED</option>
                                            <option value="READY_FOR_PICKUP" ${o.orderStatus == 'READY_FOR_PICKUP' ? 'selected' : ''}>READY_FOR_PICKUP</option>
                                            <option value="OUT_FOR_DELIVERY" ${o.orderStatus == 'OUT_FOR_DELIVERY' ? 'selected' : ''}>OUT_FOR_DELIVERY</option>
                                            <option value="DELIVERED" ${o.orderStatus == 'DELIVERED' ? 'selected' : ''}>DELIVERED</option>
                                            <option value="CANCELLED" ${o.orderStatus == 'CANCELLED' ? 'selected' : ''}>CANCELLED</option>
                                            <option value="RETURNED" ${o.orderStatus == 'RETURNED' ? 'selected' : ''}>RETURNED</option>
                                        </select>
                                        <button type="submit" class="btn btn-sm btn-success">Update Status</button>
                                    </form>
                                </div>
                            </div>
                        </c:forEach>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>
    </main>
</div>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script src="${pageContext.request.contextPath}/assets/js/app.js"></script>
</body>
</html>
