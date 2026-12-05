<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="vxPageType" value="dashboard" scope="request"/>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width,initial-scale=1">
    <title>Complete Payment | VillageX</title>
    <%@ include file="/WEB-INF/jspf/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/jspf/dashboard-header.jspf" %>
<div class="vx-dash-shell">
    <jsp:include page="/WEB-INF/views/customer/sidebar.jspf"><jsp:param name="active" value="payments"/></jsp:include>
    <main class="vx-dash-main">
        <div class="container-fluid px-0" style="max-width:740px;">
    <div class="card p-4 p-md-5">
        <h3 class="section-title mb-1">Online Payment Checkout</h3>
        <p class="muted mb-4">Checkout Reference: <strong><c:out value="${requestScope.checkoutRef}"/></strong></p>

        <%@ include file="/WEB-INF/jspf/alerts.jspf" %>

        <div class="border rounded p-3 mb-4 bg-light">
            <div class="small muted">Amount Payable</div>
            <div class="fs-2 fw-bold text-success">&#8377;<c:out value="${requestScope.totalAmount}"/></div>
            <div class="small muted"><c:out value="${fn:length(requestScope.orders)}"/> order(s) included</div>
        </div>

        <c:choose>
            <c:when test="${requestScope.gatewayConfigured and not empty requestScope.razorpayOrderId}">
                <p class="small muted">Razorpay Test Mode is active. No card numbers or secrets are stored by VillageX.</p>
                <button id="rzpPayBtn" class="btn btn-success btn-lg w-100 mb-3" type="button">
                    Pay Securely with Razorpay (Test Mode)
                </button>
                <form id="rzpCallbackForm" method="post" action="${pageContext.request.contextPath}/customer/payment">
                    <input type="hidden" name="csrfToken" value="${fn:escapeXml(sessionScope.csrfToken)}">
                    <input type="hidden" name="checkoutRef" value="${fn:escapeXml(requestScope.checkoutRef)}">
                    <input type="hidden" name="razorpay_order_id" id="rzp_order_id">
                    <input type="hidden" name="razorpay_payment_id" id="rzp_payment_id">
                    <input type="hidden" name="razorpay_signature" id="rzp_signature">
                </form>
                <script src="https://checkout.razorpay.com/v1/checkout.js"></script>
                <script>
                    document.getElementById('rzpPayBtn').addEventListener('click', function () {
                        const rzp = new Razorpay({
                            key: '${fn:escapeXml(requestScope.razorpayKeyId)}',
                            amount: '${requestScope.amountPaise}',
                            currency: 'INR',
                            name: 'VillageX',
                            description: 'VillageX Order Payment',
                            order_id: '${fn:escapeXml(requestScope.razorpayOrderId)}',
                            handler: function (response) {
                                document.getElementById('rzp_order_id').value = response.razorpay_order_id;
                                document.getElementById('rzp_payment_id').value = response.razorpay_payment_id;
                                document.getElementById('rzp_signature').value = response.razorpay_signature;
                                document.getElementById('rzpCallbackForm').submit();
                            }
                        });
                        rzp.open();
                    });
                </script>
            </c:when>
            <c:otherwise>
                <div class="alert alert-warning">
                    <strong>Online Payment Gateway Not Configured:</strong>
                    To enable Razorpay Test Mode checkout, set environment variables
                    <code>VILLAGEX_RAZORPAY_KEY_ID</code> and <code>VILLAGEX_RAZORPAY_KEY_SECRET</code> in your <code>.env</code> file.
                </div>
            </c:otherwise>
        </c:choose>

        <form method="post" action="${pageContext.request.contextPath}/customer/payment">
            <input type="hidden" name="csrfToken" value="${fn:escapeXml(sessionScope.csrfToken)}">
            <input type="hidden" name="checkoutRef" value="${fn:escapeXml(requestScope.checkoutRef)}">
            <input type="hidden" name="action" value="switch_cod">
            <button type="submit" class="btn btn-outline-success w-100">Switch to Cash on Delivery (COD)</button>
        </form>
    </div>
        </div>
    </main>
</div>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script src="${pageContext.request.contextPath}/assets/js/app.js"></script>
</body>
</html>
