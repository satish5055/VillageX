<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="vxPageType" value="dashboard" scope="request"/>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width,initial-scale=1">
    <title>Payments &amp; Refunds | VillageX Admin</title>
    <%@ include file="/WEB-INF/jspf/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/jspf/dashboard-header.jspf" %>
<div class="vx-dash-shell">
    <jsp:include page="/WEB-INF/views/admin/sidebar.jspf">
        <jsp:param name="active" value="payments"/>
    </jsp:include>
    <main class="vx-dash-main">
        <div class="container-fluid px-0" style="max-width:1280px;">
            <div class="d-flex justify-content-between align-items-center mb-3">
                <h3 class="section-title mb-0">Payments &amp; Refund Tracking</h3>
                <span class="badge ${requestScope.gatewayConfigured ? 'text-bg-success' : 'text-bg-warning'}">
                    <c:out value="${requestScope.gatewayConfigured ? 'Razorpay Test Mode Configured' : 'Razorpay Keys Not Configured'}"/>
                </span>
            </div>
            <%@ include file="/WEB-INF/jspf/alerts.jspf" %>

            <div class="card overflow-hidden">
                <div class="table-responsive">
                    <table class="table align-middle mb-0">
                        <thead class="table-light">
                        <tr>
                            <th>Txn ID</th>
                            <th>Order #</th>
                            <th>Customer</th>
                            <th>Amount</th>
                            <th>Status</th>
                            <th>Refund Action</th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="pm" items="${requestScope.payments}">
                            <tr>
                                <td><code><c:out value="${pm.transactionId}"/></code></td>
                                <td><c:out value="${pm.order.orderNumber}"/></td>
                                <td><c:out value="${pm.customer.fullName}"/></td>
                                <td>&#8377;<c:out value="${pm.amount}"/></td>
                                <td>
                                    <span class="badge ${pm.paymentStatus == 'PAID' ? 'text-bg-success' : 'text-bg-secondary'}">
                                        <c:out value="${pm.paymentStatus}"/>
                                    </span>
                                    <c:if test="${pm.refundAmount > 0}">
                                        <small class="d-block muted">Refunded &#8377;<c:out value="${pm.refundAmount}"/></small>
                                    </c:if>
                                </td>
                                <td>
                                    <c:if test="${pm.paymentStatus == 'PAID'}">
                                        <form method="post" action="${pageContext.request.contextPath}/admin/payments" class="d-flex gap-1">
                                            <input type="hidden" name="csrfToken" value="${fn:escapeXml(sessionScope.csrfToken)}">
                                            <input type="hidden" name="paymentId" value="${pm.paymentId}">
                                            <input type="number" step="0.01" min="0.01" max="${pm.amount}" name="refundAmount"
                                                   value="${pm.amount}" class="form-control form-control-sm" style="width:90px">
                                            <input class="form-control form-control-sm" name="refundReason" placeholder="Reason" required>
                                            <button type="submit" class="btn btn-sm btn-outline-danger">Refund</button>
                                        </form>
                                    </c:if>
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
