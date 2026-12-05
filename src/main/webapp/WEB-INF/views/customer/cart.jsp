<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="vxPageType" value="dashboard" scope="request"/>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width,initial-scale=1">
    <title>Shopping Cart | VillageX</title>
    <%@ include file="/WEB-INF/jspf/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/jspf/dashboard-header.jspf" %>
<div class="vx-dash-shell">
    <jsp:include page="/WEB-INF/views/customer/sidebar.jspf">
        <jsp:param name="active" value="cart"/>
    </jsp:include>
    <main class="vx-dash-main">
        <div class="container-fluid px-0" style="max-width:1280px;">
            <h3 class="section-title mb-3">Shopping Cart</h3>
            <%@ include file="/WEB-INF/jspf/alerts.jspf" %>
            <c:if test="${param.added == '1'}">
                <div class="alert alert-success">Product added to your cart.</div>
            </c:if>

            <c:choose>
                <c:when test="${requestScope.cart == null or empty requestScope.cart.items}">
                    <div class="card p-5 text-center">
                        <div class="fs-1 text-success mb-2"><i class="bi bi-cart3"></i></div>
                        <h5>Your cart is empty</h5>
                        <p class="muted mb-3">Browse verified village products and add items to your cart.</p>
                        <a class="btn btn-success align-self-center" href="${pageContext.request.contextPath}/products">Explore Marketplace</a>
                    </div>
                </c:when>
                <c:otherwise>
                    <div class="card overflow-hidden mb-3">
                        <div class="table-responsive">
                            <table class="table align-middle mb-0">
                                <thead class="table-light">
                                <tr>
                                    <th>Product</th>
                                    <th>Vendor</th>
                                    <th>Price</th>
                                    <th>Quantity</th>
                                    <th>Total</th>
                                    <th></th>
                                </tr>
                                </thead>
                                <tbody>
                                <c:forEach var="ci" items="${requestScope.cart.items}">
                                    <tr>
                                        <td>
                                            <a class="fw-semibold text-decoration-none text-dark"
                                               href="${pageContext.request.contextPath}/product?id=${ci.product.productId}">
                                                <c:out value="${ci.product.productName}"/>
                                            </a>
                                            <small class="d-block muted"><c:out value="${ci.product.unitLabel}"/></small>
                                        </td>
                                        <td><c:out value="${ci.product.business.businessName}"/></td>
                                        <td>&#8377;<c:out value="${ci.product.effectivePrice}"/></td>
                                        <td>
                                            <form method="post" action="${pageContext.request.contextPath}/customer/cart" class="d-flex gap-1">
                                                <input type="hidden" name="csrfToken" value="${fn:escapeXml(sessionScope.csrfToken)}">
                                                <input type="hidden" name="action" value="update">
                                                <input type="hidden" name="productId" value="${ci.product.productId}">
                                                <input type="number" name="quantity" min="1" max="${ci.product.stockQuantity}"
                                                       value="${ci.quantity}" class="form-control form-control-sm" style="width:74px">
                                                <button type="submit" class="btn btn-sm btn-outline-secondary">Update</button>
                                            </form>
                                        </td>
                                        <td><strong>&#8377;<c:out value="${ci.lineTotal}"/></strong></td>
                                        <td class="text-end">
                                            <form method="post" action="${pageContext.request.contextPath}/customer/cart">
                                                <input type="hidden" name="csrfToken" value="${fn:escapeXml(sessionScope.csrfToken)}">
                                                <input type="hidden" name="action" value="remove">
                                                <input type="hidden" name="productId" value="${ci.product.productId}">
                                                <button type="submit" class="btn btn-sm btn-outline-danger">Remove</button>
                                            </form>
                                        </td>
                                    </tr>
                                </c:forEach>
                                </tbody>
                            </table>
                        </div>
                    </div>

                    <div class="card p-4 d-flex flex-md-row justify-content-between align-items-center gap-3">
                        <div>
                            <div class="muted small">Items Subtotal (before delivery fee)</div>
                            <div class="fs-3 fw-bold text-success">&#8377;<c:out value="${requestScope.cartSubtotal}"/></div>
                            <small class="muted">Free delivery per vendor on orders of &#8377;500 or more (otherwise &#8377;30).</small>
                        </div>
                        <div class="d-flex gap-2">
                            <a href="${pageContext.request.contextPath}/products" class="btn btn-outline-success">Continue Shopping</a>
                            <a href="${pageContext.request.contextPath}/customer/checkout" class="btn btn-success btn-lg">Proceed to Checkout</a>
                        </div>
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
