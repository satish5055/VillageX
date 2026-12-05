<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="vxPageType" value="dashboard" scope="request"/>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width,initial-scale=1">
    <title>My Orders | VillageX</title>
    <%@ include file="/WEB-INF/jspf/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/jspf/dashboard-header.jspf" %>
<div class="vx-dash-shell">
    <jsp:include page="/WEB-INF/views/customer/sidebar.jspf">
        <jsp:param name="active" value="orders"/>
    </jsp:include>
    <main class="vx-dash-main">
        <div class="container-fluid px-0" style="max-width:1280px;">
            <h3 class="section-title mb-3">Order History</h3>
            <c:if test="${not empty param.placed}">
                <div class="alert alert-success">Order(s) placed successfully! You can track each vendor package below.</div>
            </c:if>
            <c:choose>
                <c:when test="${empty requestScope.orders}">
                    <div class="card p-5 text-center">
                        <p class="muted mb-3">You have not placed any orders yet.</p>
                        <a class="btn btn-success align-self-center" href="${pageContext.request.contextPath}/products">Shop Local Products</a>
                    </div>
                </c:when>
                <c:otherwise>
                    <div class="d-flex flex-column gap-3">
                        <c:forEach var="o" items="${requestScope.orders}">
                            <div class="card p-4">
                                <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-2">
                                    <div>
                                        <strong class="fs-5"><c:out value="${o.orderNumber}"/></strong>
                                        <span class="muted small ms-2">
                                            <c:if test="${o.business != null}">Seller: <c:out value="${o.business.businessName}"/></c:if>
                                        </span>
                                    </div>
                                    <div class="d-flex gap-2 align-items-center">
                                        <span class="badge text-bg-success"><c:out value="${o.orderStatus}"/></span>
                                        <span class="badge text-bg-light border text-dark"><c:out value="${o.paymentMethod}"/> (<c:out value="${o.paymentStatus}"/>)</span>
                                    </div>
                                </div>
                                <div class="small muted mb-3">
                                    Deliver to: <c:out value="${o.deliveryAddress}"/>
                                </div>
                                <div class="d-flex flex-wrap justify-content-between align-items-center pt-2 border-top">
                                    <div>
                                        Total: <strong class="text-success fs-5">&#8377;<c:out value="${o.totalAmount}"/></strong>
                                    </div>
                                    <div class="d-flex gap-2">
                                        <a class="btn btn-sm btn-outline-success"
                                           href="${pageContext.request.contextPath}/customer/order?id=${o.orderId}">Track / Manage</a>
                                        <a class="btn btn-sm btn-outline-secondary"
                                           href="${pageContext.request.contextPath}/customer/order/invoice?id=${o.orderId}">Invoice</a>
                                    </div>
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
