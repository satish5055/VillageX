<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="vxPageType" value="dashboard" scope="request"/>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width,initial-scale=1">
    <title>Checkout | VillageX</title>
    <%@ include file="/WEB-INF/jspf/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/jspf/dashboard-header.jspf" %>
<div class="vx-dash-shell">
    <jsp:include page="/WEB-INF/views/customer/sidebar.jspf"><jsp:param name="active" value="cart"/></jsp:include>
    <main class="vx-dash-main">
        <div class="container-fluid px-0" style="max-width:1280px;">
            <div class="vx-dash-titlebar">
                <h3 class="section-title mb-0">Checkout</h3>
            </div>
    <%@ include file="/WEB-INF/jspf/alerts.jspf" %>

    <div class="row g-4">
        <div class="col-lg-7">
            <div class="card p-4 mb-4">
                <div class="d-flex justify-content-between align-items-center mb-3">
                    <h5 class="mb-0">1. Select Delivery Address</h5>
                    <a class="btn btn-sm btn-outline-success" href="${pageContext.request.contextPath}/customer/addresses">Manage Addresses</a>
                </div>
                <c:choose>
                    <c:when test="${empty requestScope.addresses}">
                        <p class="muted mb-3">Add a delivery address below to place your order.</p>
                        <form method="post" action="${pageContext.request.contextPath}/customer/addresses">
                            <input type="hidden" name="csrfToken" value="${fn:escapeXml(sessionScope.csrfToken)}">
                            <input type="hidden" name="redirect" value="checkout">
                            <div class="row g-2 mb-2">
                                <div class="col-md-6"><input class="form-control form-control-sm" name="recipientName" placeholder="Recipient Name *" required></div>
                                <div class="col-md-6"><input class="form-control form-control-sm" name="phone" placeholder="Mobile Number *" required></div>
                            </div>
                            <div class="mb-2"><input class="form-control form-control-sm" name="addressLine1" placeholder="House / Ward / Street *" required></div>
                            <div class="row g-2 mb-2">
                                <div class="col-md-3"><input class="form-control form-control-sm" name="villageName" placeholder="Village *" required></div>
                                <div class="col-md-3"><input class="form-control form-control-sm" name="district" placeholder="District *" required></div>
                                <div class="col-md-3"><input class="form-control form-control-sm" name="state" placeholder="State *" required></div>
                                <div class="col-md-3"><input class="form-control form-control-sm" name="pincode" placeholder="Pincode *" required></div>
                            </div>
                            <input type="hidden" name="defaultAddress" value="true">
                            <button type="submit" class="btn btn-outline-success btn-sm">Save Address &amp; Continue</button>
                        </form>
                    </c:when>
                    <c:otherwise>
                        <form id="checkoutForm" method="post" action="${pageContext.request.contextPath}/customer/checkout">
                            <input type="hidden" name="csrfToken" value="${fn:escapeXml(sessionScope.csrfToken)}">
                            <div class="d-flex flex-column gap-2 mb-4">
                                <c:forEach var="a" items="${requestScope.addresses}" varStatus="st">
                                    <label class="border rounded p-3 d-flex gap-2 align-items-start">
                                        <input type="radio" name="addressId" value="${a.addressId}" class="form-check-input mt-1"
                                               ${a.defaultAddress or st.first ? 'checked' : ''} required>
                                        <div>
                                            <strong><c:out value="${a.recipientName}"/></strong> &middot; <c:out value="${a.phone}"/>
                                            <div class="small muted"><c:out value="${a.toFormattedSnapshot()}"/></div>
                                        </div>
                                    </label>
                                </c:forEach>
                            </div>

                            <h5 class="mb-3">2. Payment Method</h5>
                            <div class="d-flex flex-column gap-2 mb-4">
                                <label class="border rounded p-3 d-flex gap-2 align-items-center">
                                    <input type="radio" name="paymentMethod" value="COD" class="form-check-input" checked>
                                    <div>
                                        <strong>Cash on Delivery (COD)</strong>
                                        <div class="small muted">Pay in cash or UPI upon delivery at your doorstep</div>
                                    </div>
                                </label>
                                <label class="border rounded p-3 d-flex gap-2 align-items-center">
                                    <input type="radio" name="paymentMethod" value="ONLINE" class="form-check-input">
                                    <div>
                                        <strong>Online Payment (Razorpay Test Mode Integration)</strong>
                                        <div class="small muted">Redirects to payment checkout once orders are created</div>
                                    </div>
                                </label>
                            </div>

                            <button type="submit" class="btn btn-success btn-lg w-100">Place Order</button>
                        </form>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>

        <div class="col-lg-5">
            <div class="card p-4">
                <h5 class="mb-3">Order Summary (<c:out value="${requestScope.vendorCount}"/> vendor package(s))</h5>
                <div class="d-flex flex-column gap-2 mb-3">
                    <c:forEach var="ci" items="${requestScope.cart.items}">
                        <div class="d-flex justify-content-between small border-bottom pb-2">
                            <div>
                                <div class="fw-semibold"><c:out value="${ci.product.productName}"/> &times; <c:out value="${ci.quantity}"/></div>
                                <small class="muted"><c:out value="${ci.product.business.businessName}"/></small>
                            </div>
                            <strong>&#8377;<c:out value="${ci.lineTotal}"/></strong>
                        </div>
                    </c:forEach>
                </div>
                <div class="d-flex justify-content-between mb-1">
                    <span class="muted">Items Total</span>
                    <span>&#8377;<c:out value="${requestScope.itemsTotal}"/></span>
                </div>
                <div class="d-flex justify-content-between mb-2">
                    <span class="muted">Delivery Charges</span>
                    <span>&#8377;<c:out value="${requestScope.deliveryFee}"/></span>
                </div>
                <hr>
                <div class="d-flex justify-content-between fs-5 fw-bold text-success">
                    <span>Total Payable</span>
                    <span>&#8377;<c:out value="${requestScope.grandTotal}"/></span>
                </div>
            </div>
        </div>
    </div>
        </div>
    </main>
</div>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script src="${pageContext.request.contextPath}/assets/js/app.js"></script>
</body>
</html>
