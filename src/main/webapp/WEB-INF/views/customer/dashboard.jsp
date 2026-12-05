<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="vxPageType" value="dashboard" scope="request"/>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width,initial-scale=1">
    <title>Customer Dashboard | VillageX</title>
    <%@ include file="/WEB-INF/jspf/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/jspf/dashboard-header.jspf" %>
<div class="vx-dash-shell">
    <jsp:include page="/WEB-INF/views/customer/sidebar.jspf">
        <jsp:param name="active" value="dashboard"/>
    </jsp:include>

    <main class="vx-dash-main">
        <div class="container-fluid px-0" style="max-width:1280px;">
            <div class="vx-dash-titlebar">
                <div class="d-flex flex-wrap justify-content-between align-items-center gap-2">
                    <div>
                        <span class="badge badge-vx-green mb-2">Customer Account</span>
                        <h3 class="section-title mb-1">Welcome, <c:out value="${requestScope.userAccount.fullName}"/></h3>
                        <p class="muted small mb-0">
                            <c:out value="${requestScope.userAccount.email}"/>
                            <c:if test="${requestScope.userAccount.village != null}">
                                &middot; Village: <strong><c:out value="${requestScope.userAccount.village.villageName}"/></strong>
                            </c:if>
                        </p>
                    </div>
                    <div class="d-flex flex-wrap gap-2">
                        <a href="${pageContext.request.contextPath}/products" class="btn btn-success btn-sm px-3">
                            <i class="bi bi-shop me-1"></i>Shop Marketplace
                        </a>
                        <a href="${pageContext.request.contextPath}/profile" class="btn btn-outline-success btn-sm px-3">
                            Edit Profile
                        </a>
                    </div>
                </div>
            </div>

            <!-- Live KPI Cards -->
            <div class="row g-3 mb-4">
                <div class="col-6 col-md-3">
                    <div class="card p-3 vx-stat-card h-100">
                        <div class="muted small">My Orders</div>
                        <div class="fs-3 fw-bold text-success tabular-nums"><c:out value="${requestScope.ordersCount}"/></div>
                        <a class="small text-success text-decoration-none fw-medium" href="${pageContext.request.contextPath}/customer/orders">Track orders &rarr;</a>
                    </div>
                </div>
                <div class="col-6 col-md-3">
                    <div class="card p-3 vx-stat-card vx-stat-card-orange h-100">
                        <div class="muted small">Cart Items</div>
                        <div class="fs-3 fw-bold tabular-nums" style="color:var(--vx-orange)"><c:out value="${requestScope.cartCount}"/></div>
                        <a class="small text-success text-decoration-none fw-medium" href="${pageContext.request.contextPath}/customer/cart">View cart &rarr;</a>
                    </div>
                </div>
                <div class="col-6 col-md-3">
                    <div class="card p-3 vx-stat-card h-100">
                        <div class="muted small">Wishlist</div>
                        <div class="fs-3 fw-bold text-success tabular-nums"><c:out value="${requestScope.wishlistCount}"/></div>
                        <a class="small text-success text-decoration-none fw-medium" href="${pageContext.request.contextPath}/customer/wishlist">Saved items &rarr;</a>
                    </div>
                </div>
                <div class="col-6 col-md-3">
                    <div class="card p-3 vx-stat-card h-100">
                        <div class="muted small">Addresses</div>
                        <div class="fs-3 fw-bold text-success tabular-nums"><c:out value="${requestScope.addressesCount}"/></div>
                        <a class="small text-success text-decoration-none fw-medium" href="${pageContext.request.contextPath}/customer/addresses">Manage &rarr;</a>
                    </div>
                </div>
            </div>

            <div class="row g-4">
                <div class="col-lg-7">
                    <div class="card p-4 h-100">
                        <div class="d-flex justify-content-between align-items-center mb-3">
                            <h5 class="fw-bold mb-0">Recent Orders &amp; Tracking</h5>
                            <a class="small text-success text-decoration-none fw-semibold" href="${pageContext.request.contextPath}/customer/orders">View All</a>
                        </div>
                        <c:choose>
                            <c:when test="${empty requestScope.recentOrders}">
                                <div class="text-center py-4 muted">
                                    <i class="bi bi-bag-check fs-2 text-success d-block mb-2"></i>
                                    You haven't placed any orders yet.
                                </div>
                            </c:when>
                            <c:otherwise>
                                <div class="d-flex flex-column gap-2">
                                    <c:forEach var="o" items="${requestScope.recentOrders}">
                                        <div class="border rounded-3 p-3 d-flex justify-content-between align-items-center gap-2">
                                            <div>
                                                <strong><c:out value="${o.orderNumber}"/></strong>
                                                <small class="d-block muted">
                                                    <c:if test="${o.business != null}"><c:out value="${o.business.businessName}"/> &middot; </c:if>
                                                    &#8377;<c:out value="${o.totalAmount}"/>
                                                </small>
                                            </div>
                                            <div class="d-flex align-items-center gap-2">
                                                <span class="badge badge-vx-green"><c:out value="${o.orderStatus}"/></span>
                                                <a class="btn btn-sm btn-outline-success" href="${pageContext.request.contextPath}/customer/order?id=${o.orderId}">Track</a>
                                            </div>
                                        </div>
                                    </c:forEach>
                                </div>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </div>

                <div class="col-lg-5">
                    <c:set var="notifItems" value="${requestScope.notifications}" scope="request"/>
                    <c:set var="notifTitle" value="Notifications" scope="request"/>
                    <c:set var="notifEmptyText" value="No notifications yet." scope="request"/>
                    <jsp:include page="/WEB-INF/jspf/notifications-panel.jspf"/>
                </div>
            </div>
        </div>
    </main>
</div>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script src="${pageContext.request.contextPath}/assets/js/app.js"></script>
</body>
</html>
