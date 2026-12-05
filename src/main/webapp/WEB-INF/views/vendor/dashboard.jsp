<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="vxPageType" value="dashboard" scope="request"/>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width,initial-scale=1">
    <title>Vendor Dashboard | VillageX</title>
    <%@ include file="/WEB-INF/jspf/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/jspf/dashboard-header.jspf" %>
<div class="vx-dash-shell">
    <jsp:include page="/WEB-INF/views/vendor/sidebar.jspf">
        <jsp:param name="active" value="dashboard"/>
    </jsp:include>

    <main class="vx-dash-main">
        <div class="container-fluid px-0" style="max-width:1280px;">
            <div class="vx-dash-titlebar">
                <div class="d-flex flex-wrap justify-content-between align-items-center gap-2">
                    <div>
                        <h3 class="section-title mb-1">Vendor Overview &mdash; <c:out value="${requestScope.userAccount.fullName}"/></h3>
                        <c:if test="${requestScope.primaryBusiness != null}">
                            <p class="mb-0 muted">
                                <strong><c:out value="${requestScope.primaryBusiness.businessName}"/></strong>
                                &middot; <c:out value="${requestScope.primaryBusiness.businessType}"/>
                            </p>
                        </c:if>
                    </div>
                    <div class="d-flex align-items-center gap-2">
                        <c:if test="${requestScope.primaryBusiness != null}">
                            <c:choose>
                                <c:when test="${requestScope.primaryBusiness.verificationStatus == 'APPROVED'}">
                                    <span class="badge badge-vx-green px-3 py-2">APPROVED</span>
                                    <a href="${pageContext.request.contextPath}/vendor/products?action=new" class="btn btn-success btn-sm">
                                        <i class="bi bi-plus-lg me-1"></i>Add Product
                                    </a>
                                </c:when>
                                <c:when test="${requestScope.primaryBusiness.verificationStatus == 'REJECTED'}">
                                    <span class="badge text-bg-danger px-3 py-2">REJECTED</span>
                                </c:when>
                                <c:otherwise>
                                    <span class="badge badge-vx-orange px-3 py-2">PENDING REVIEW</span>
                                </c:otherwise>
                            </c:choose>
                        </c:if>
                    </div>
                </div>

                <c:if test="${requestScope.primaryBusiness != null and requestScope.primaryBusiness.verificationStatus == 'PENDING'}">
                    <div class="alert alert-warning mt-3 mb-0">
                        Your business application is pending administrator verification. Once approved, you can publish products on the marketplace.
                    </div>
                </c:if>
                <c:if test="${requestScope.primaryBusiness != null and requestScope.primaryBusiness.verificationStatus == 'REJECTED'}">
                    <div class="alert alert-danger mt-3 mb-0">
                        <strong>Application Rejected:</strong>
                        <c:out value="${empty requestScope.primaryBusiness.rejectionReason ? 'Please review and update your business profile.' : requestScope.primaryBusiness.rejectionReason}"/>
                        <div class="mt-2">
                            <a class="btn btn-sm btn-outline-danger" href="${pageContext.request.contextPath}/vendor/profile">Update &amp; Resubmit Profile</a>
                        </div>
                    </div>
                </c:if>
            </div>

            <!-- Vendor Analytics KPI Cards -->
            <div class="row g-3 mb-4">
                <div class="col-6 col-md-3">
                    <div class="card p-3 vx-stat-card h-100">
                        <div class="muted small">Total Earnings</div>
                        <div class="fs-3 fw-bold text-success tabular-nums">&#8377;<c:out value="${requestScope.totalEarnings}"/></div>
                        <a class="small text-success text-decoration-none fw-medium" href="${pageContext.request.contextPath}/vendor/sales">Earnings &rarr;</a>
                    </div>
                </div>
                <div class="col-6 col-md-3">
                    <div class="card p-3 vx-stat-card h-100">
                        <div class="muted small">Total Orders</div>
                        <div class="fs-3 fw-bold text-success tabular-nums"><c:out value="${requestScope.totalVendorOrders}"/></div>
                        <a class="small text-success text-decoration-none fw-medium" href="${pageContext.request.contextPath}/vendor/orders">Manage orders &rarr;</a>
                    </div>
                </div>
                <div class="col-6 col-md-3">
                    <div class="card p-3 vx-stat-card h-100">
                        <div class="muted small">My Products</div>
                        <div class="fs-3 fw-bold text-success tabular-nums"><c:out value="${requestScope.totalProducts}"/></div>
                        <a class="small text-success text-decoration-none fw-medium" href="${pageContext.request.contextPath}/vendor/products">Catalog &rarr;</a>
                    </div>
                </div>
                <div class="col-6 col-md-3">
                    <div class="card p-3 vx-stat-card vx-stat-card-orange h-100">
                        <div class="muted small">Low Stock (&le; 5)</div>
                        <div class="fs-3 fw-bold tabular-nums" style="color:var(--vx-orange)"><c:out value="${requestScope.lowStockCount}"/></div>
                        <a class="small text-success text-decoration-none fw-medium" href="${pageContext.request.contextPath}/vendor/products#inventory">Check stock &rarr;</a>
                    </div>
                </div>
            </div>

            <div class="row g-4 mb-4">
                <div class="col-lg-6">
                    <div class="card p-4 h-100">
                        <h5 class="fw-bold mb-3">Order Fulfillment Breakdown</h5>
                        <canvas id="vxVendorChart" height="180"></canvas>
                    </div>
                </div>
                <div class="col-lg-6">
                    <div class="card p-4 h-100">
                        <h5 class="fw-bold mb-3">Recent Product Reviews</h5>
                        <c:choose>
                            <c:when test="${empty requestScope.recentReviews}">
                                <p class="muted mb-0">No customer reviews received for your products yet.</p>
                            </c:when>
                            <c:otherwise>
                                <div class="d-flex flex-column gap-2 small">
                                    <c:forEach var="rv" items="${requestScope.recentReviews}">
                                        <div class="border-bottom pb-2">
                                            <div class="d-flex justify-content-between">
                                                <strong><c:out value="${rv.product.productName}"/></strong>
                                                <span class="badge badge-vx-orange"><c:out value="${rv.rating}"/> / 5</span>
                                            </div>
                                            <div class="muted">by <c:out value="${rv.customer.fullName}"/>
                                                <c:if test="${not empty rv.comment}"> &mdash; <c:out value="${rv.comment}"/></c:if>
                                            </div>
                                        </div>
                                    </c:forEach>
                                </div>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </div>
            </div>

            <div class="card p-4">
                <div class="d-flex justify-content-between align-items-center mb-3">
                    <h5 class="fw-bold mb-0">Recent Orders</h5>
                    <a class="small text-success text-decoration-none fw-semibold" href="${pageContext.request.contextPath}/vendor/orders">Manage Orders &rarr;</a>
                </div>
                <c:choose>
                    <c:when test="${empty requestScope.recentOrders}">
                        <p class="muted mb-0">No orders placed for your products yet.</p>
                    </c:when>
                    <c:otherwise>
                        <div class="table-responsive">
                            <table class="table table-sm align-middle mb-0">
                                <thead class="table-light">
                                <tr><th>Order #</th><th>Customer</th><th>Total</th><th>Status</th></tr>
                                </thead>
                                <tbody>
                                <c:forEach var="ro" items="${requestScope.recentOrders}">
                                    <tr>
                                        <td><strong><c:out value="${ro.orderNumber}"/></strong></td>
                                        <td><c:out value="${ro.customer.fullName}"/></td>
                                        <td class="tabular-nums">&#8377;<c:out value="${ro.totalAmount}"/></td>
                                        <td><span class="badge badge-vx-green"><c:out value="${ro.orderStatus}"/></span></td>
                                    </tr>
                                </c:forEach>
                                </tbody>
                            </table>
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </main>
</div>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script src="${pageContext.request.contextPath}/assets/js/app.js"></script>
<script src="https://cdn.jsdelivr.net/npm/chart.js@4.4.3/dist/chart.umd.min.js"></script>
<script>
    const vCtx = document.getElementById('vxVendorChart');
    if (vCtx) {
        new Chart(vCtx, {
            type: 'doughnut',
            data: {
                labels: ['Pending', 'In Progress', 'Delivered'],
                datasets: [{
                    data: [
                        ${requestScope.pendingVendorOrders},
                        ${requestScope.activeVendorOrders},
                        ${requestScope.deliveredVendorOrders}
                    ],
                    backgroundColor: ['#ea580c', '#15803d', '#0c3b23']
                }]
            },
            options: { plugins: { legend: { position: 'bottom' } } }
        });
    }
</script>
</body>
</html>
