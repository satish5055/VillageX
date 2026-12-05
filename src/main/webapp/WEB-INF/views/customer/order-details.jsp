<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="vxPageType" value="dashboard" scope="request"/>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width,initial-scale=1">
    <title>Order <c:out value="${requestScope.order.orderNumber}"/> | VillageX</title>
    <%@ include file="/WEB-INF/jspf/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/jspf/dashboard-header.jspf" %>
<div class="vx-dash-shell">
    <jsp:include page="/WEB-INF/views/customer/sidebar.jspf"><jsp:param name="active" value="orders"/></jsp:include>
    <main class="vx-dash-main">
        <div class="container-fluid px-0" style="max-width:1280px;">
    <div class="d-flex justify-content-between align-items-center mb-3">
        <div>
            <h3 class="section-title mb-0">Order <c:out value="${requestScope.order.orderNumber}"/></h3>
            <small class="muted">
                <c:if test="${requestScope.order.business != null}">
                    Seller: <strong><c:out value="${requestScope.order.business.businessName}"/></strong>
                </c:if>
            </small>
        </div>
        <div class="d-flex gap-2">
            <a class="btn btn-outline-secondary btn-sm" href="${pageContext.request.contextPath}/customer/order/invoice?id=${requestScope.order.orderId}">
                <i class="bi bi-printer me-1"></i>View Invoice
            </a>
            <a class="btn btn-outline-success btn-sm" href="${pageContext.request.contextPath}/customer/orders">All Orders</a>
        </div>
    </div>

    <%@ include file="/WEB-INF/jspf/alerts.jspf" %>
    <c:if test="${param.updated == '1'}">
        <div class="alert alert-success">Order updated successfully.</div>
    </c:if>

    <div class="card p-4 mb-4">
        <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-3">
            <h5 class="mb-0">Status: <span class="badge text-bg-success"><c:out value="${requestScope.order.orderStatus}"/></span></h5>
            <span class="small muted">Payment: <c:out value="${requestScope.order.paymentMethod}"/> &middot; <c:out value="${requestScope.order.paymentStatus}"/></span>
        </div>
        <div class="d-flex flex-wrap gap-2 small">
            <c:set var="st" value="${requestScope.order.orderStatus}"/>
            <span class="badge ${st == 'PLACED' ? 'text-bg-success' : 'text-bg-light border text-dark'}">1. PLACED</span>
            <span class="badge ${st == 'CONFIRMED' ? 'text-bg-success' : 'text-bg-light border text-dark'}">2. CONFIRMED</span>
            <span class="badge ${st == 'PROCESSING' ? 'text-bg-success' : 'text-bg-light border text-dark'}">3. PROCESSING</span>
            <span class="badge ${st == 'PACKED' ? 'text-bg-success' : 'text-bg-light border text-dark'}">4. PACKED</span>
            <span class="badge ${st == 'READY_FOR_PICKUP' ? 'text-bg-success' : 'text-bg-light border text-dark'}">5. READY FOR PICKUP</span>
            <span class="badge ${st == 'OUT_FOR_DELIVERY' ? 'text-bg-success' : 'text-bg-light border text-dark'}">6. OUT FOR DELIVERY</span>
            <span class="badge ${st == 'DELIVERED' ? 'text-bg-success' : 'text-bg-light border text-dark'}">7. DELIVERED</span>
        </div>
        <div class="mt-3 small">
            <strong>Delivery Address:</strong> <c:out value="${requestScope.order.deliveryAddress}"/>
        </div>
        <div class="mt-2">
            <a class="small text-success" href="${pageContext.request.contextPath}/customer/delivery?orderId=${requestScope.order.orderId}">
                <i class="bi bi-truck me-1"></i>View Live Delivery Tracking &rarr;
            </a>
        </div>
    </div>

    <div class="card overflow-hidden mb-4">
        <div class="table-responsive">
            <table class="table align-middle mb-0">
                <thead class="table-light">
                <tr>
                    <th>Item</th>
                    <th>Unit Price</th>
                    <th>Qty</th>
                    <th>Discount</th>
                    <th class="text-end">Line Total</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="oi" items="${requestScope.order.items}">
                    <tr>
                        <td><c:out value="${oi.productNameSnapshot}"/></td>
                        <td>&#8377;<c:out value="${oi.unitPrice}"/></td>
                        <td><c:out value="${oi.quantity}"/></td>
                        <td>&#8377;<c:out value="${oi.discountAmount}"/></td>
                        <td class="text-end"><strong>&#8377;<c:out value="${oi.lineTotal}"/></strong></td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </div>
        <div class="p-3 bg-light border-top text-end small">
            <div>Gross Subtotal: &#8377;<c:out value="${requestScope.order.subtotalAmount}"/></div>
            <div>Discount: -&#8377;<c:out value="${requestScope.order.discountAmount}"/></div>
            <div>Delivery Fee: &#8377;<c:out value="${requestScope.order.deliveryFee}"/></div>
            <div class="fs-5 fw-bold text-success mt-1">Total: &#8377;<c:out value="${requestScope.order.totalAmount}"/></div>
        </div>
    </div>

    <c:if test="${requestScope.order.cancellableByCustomer}">
        <div class="card p-4 mb-3">
            <h5>Cancel Order</h5>
            <form method="post" action="${pageContext.request.contextPath}/customer/order" class="row g-2">
                <input type="hidden" name="csrfToken" value="${fn:escapeXml(sessionScope.csrfToken)}">
                <input type="hidden" name="orderId" value="${requestScope.order.orderId}">
                <input type="hidden" name="action" value="cancel">
                <div class="col-md-9">
                    <input class="form-control" name="reason" maxlength="500" placeholder="Reason for cancellation (optional)">
                </div>
                <div class="col-md-3">
                    <button type="submit" class="btn btn-outline-danger w-100" data-confirm="Cancel this order?">Cancel Order</button>
                </div>
            </form>
        </div>
    </c:if>

    <c:if test="${requestScope.order.returnEligible}">
        <div class="card p-4">
            <h5>Request Return</h5>
            <form method="post" action="${pageContext.request.contextPath}/customer/order" class="row g-2">
                <input type="hidden" name="csrfToken" value="${fn:escapeXml(sessionScope.csrfToken)}">
                <input type="hidden" name="orderId" value="${requestScope.order.orderId}">
                <input type="hidden" name="action" value="return">
                <div class="col-md-9">
                    <input class="form-control" name="reason" maxlength="500" placeholder="Reason for return" required>
                </div>
                <div class="col-md-3">
                    <button type="submit" class="btn btn-outline-warning w-100">Request Return</button>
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
