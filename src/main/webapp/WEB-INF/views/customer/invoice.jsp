<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width,initial-scale=1">
    <title>Invoice <c:out value="${requestScope.order.orderNumber}"/> | VillageX</title>
    <%@ include file="/WEB-INF/jspf/head.jspf" %>
</head>
<body class="bg-white">
<main class="container py-4" style="max-width:820px">
    <div class="d-flex justify-content-between align-items-center pb-3 mb-4 border-bottom">
        <div>
            <h2 class="text-success fw-bold mb-0">VillageX Invoice</h2>
            <small class="muted">Order #<c:out value="${requestScope.order.orderNumber}"/></small>
        </div>
        <button class="btn btn-outline-success btn-sm d-print-none" onclick="window.print()">
            <i class="bi bi-printer me-1"></i>Print Invoice
        </button>
    </div>

    <div class="row mb-4">
        <div class="col-sm-6">
            <h6 class="text-uppercase muted small">Sold By</h6>
            <p class="mb-0 fw-bold"><c:out value="${requestScope.order.business != null ? requestScope.order.business.businessName : 'VillageX Vendor'}"/></p>
            <c:if test="${requestScope.order.business != null and not empty requestScope.order.business.businessAddress}">
                <p class="small muted mb-0"><c:out value="${requestScope.order.business.businessAddress}"/></p>
            </c:if>
        </div>
        <div class="col-sm-6 text-sm-end">
            <h6 class="text-uppercase muted small">Billed &amp; Shipped To</h6>
            <p class="mb-0 fw-bold"><c:out value="${requestScope.order.customer.fullName}"/></p>
            <p class="small muted mb-0"><c:out value="${requestScope.order.deliveryAddress}"/></p>
            <p class="small muted mb-0">Payment: <c:out value="${requestScope.order.paymentMethod}"/> (<c:out value="${requestScope.order.paymentStatus}"/>)</p>
        </div>
    </div>

    <table class="table table-bordered">
        <thead class="table-light">
        <tr>
            <th>Product</th>
            <th>Unit Price</th>
            <th>Qty</th>
            <th>Discount</th>
            <th class="text-end">Amount</th>
        </tr>
        </thead>
        <tbody>
        <c:forEach var="oi" items="${requestScope.order.items}">
            <tr>
                <td><c:out value="${oi.productNameSnapshot}"/></td>
                <td>&#8377;<c:out value="${oi.unitPrice}"/></td>
                <td><c:out value="${oi.quantity}"/></td>
                <td>&#8377;<c:out value="${oi.discountAmount}"/></td>
                <td class="text-end">&#8377;<c:out value="${oi.lineTotal}"/></td>
            </tr>
        </c:forEach>
        </tbody>
    </table>

    <div class="text-end">
        <div>Gross Subtotal: &#8377;<c:out value="${requestScope.order.subtotalAmount}"/></div>
        <div>Discounts: -&#8377;<c:out value="${requestScope.order.discountAmount}"/></div>
        <div>Delivery Charge: &#8377;<c:out value="${requestScope.order.deliveryFee}"/></div>
        <h4 class="text-success fw-bold mt-2">Final Total: &#8377;<c:out value="${requestScope.order.totalAmount}"/></h4>
    </div>
</main>
</body>
</html>
