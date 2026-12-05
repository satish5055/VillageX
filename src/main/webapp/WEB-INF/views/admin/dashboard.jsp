<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="vxPageType" value="dashboard" scope="request"/>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width,initial-scale=1">
    <title>Admin Dashboard | VillageX</title>
    <%@ include file="/WEB-INF/jspf/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/jspf/dashboard-header.jspf" %>
<div class="vx-dash-shell">
    <jsp:include page="/WEB-INF/views/admin/sidebar.jspf">
        <jsp:param name="active" value="dashboard"/>
    </jsp:include>

    <main class="vx-dash-main">
        <div class="container-fluid px-0" style="max-width:1280px;">
            <div class="vx-dash-titlebar">
                <div class="d-flex flex-wrap justify-content-between align-items-center gap-2">
                    <div>
                        <span class="badge badge-vx-green mb-2">Platform Administration</span>
                        <h3 class="section-title mb-0">Admin Overview</h3>
                    </div>
                    <div class="d-flex flex-wrap gap-2">
                        <a href="${pageContext.request.contextPath}/admin/vendors?status=PENDING" class="btn btn-vx-orange btn-sm">
                            Review Vendor Approvals (<c:out value="${requestScope.pendingVendors}"/>)
                        </a>
                        <a href="${pageContext.request.contextPath}/admin/reports" class="btn btn-outline-success btn-sm">
                            View Reports
                        </a>
                    </div>
                </div>
            </div>

            <div class="row g-3 mb-4">
                <div class="col-6 col-md-3">
                    <div class="card p-3 vx-stat-card h-100">
                        <div class="muted small">Total Customers</div>
                        <div class="fs-3 fw-bold text-success tabular-nums"><c:out value="${requestScope.totalCustomers}"/></div>
                    </div>
                </div>
                <div class="col-6 col-md-3">
                    <div class="card p-3 vx-stat-card h-100">
                        <div class="muted small">Total Vendors</div>
                        <div class="fs-3 fw-bold text-success tabular-nums"><c:out value="${requestScope.totalVendors}"/></div>
                    </div>
                </div>
                <div class="col-6 col-md-3">
                    <div class="card p-3 vx-stat-card vx-stat-card-orange h-100">
                        <div class="muted small">Pending Approvals</div>
                        <div class="fs-3 fw-bold tabular-nums" style="color:var(--vx-orange)"><c:out value="${requestScope.pendingVendors}"/></div>
                        <a class="small text-success text-decoration-none fw-medium" href="${pageContext.request.contextPath}/admin/vendors?status=PENDING">Review &rarr;</a>
                    </div>
                </div>
                <div class="col-6 col-md-3">
                    <div class="card p-3 vx-stat-card h-100">
                        <div class="muted small">Approved Vendors</div>
                        <div class="fs-3 fw-bold text-success tabular-nums"><c:out value="${requestScope.approvedVendors}"/></div>
                    </div>
                </div>
                <div class="col-6 col-md-3">
                    <div class="card p-3 vx-stat-card h-100">
                        <div class="muted small">Total Products</div>
                        <div class="fs-3 fw-bold text-success tabular-nums"><c:out value="${requestScope.totalProducts}"/></div>
                    </div>
                </div>
                <div class="col-6 col-md-3">
                    <div class="card p-3 vx-stat-card h-100">
                        <div class="muted small">Total Orders</div>
                        <div class="fs-3 fw-bold text-success tabular-nums"><c:out value="${requestScope.totalOrders}"/></div>
                    </div>
                </div>
                <div class="col-6 col-md-3">
                    <div class="card p-3 vx-stat-card h-100">
                        <div class="muted small">Total Sales</div>
                        <div class="fs-3 fw-bold text-success tabular-nums">&#8377;<c:out value="${requestScope.totalSales}"/></div>
                    </div>
                </div>
                <div class="col-6 col-md-3">
                    <div class="card p-3 vx-stat-card vx-stat-card-orange h-100">
                        <div class="muted small">Pending Orders</div>
                        <div class="fs-3 fw-bold tabular-nums" style="color:var(--vx-orange)"><c:out value="${requestScope.pendingOrders}"/></div>
                        <a class="small text-success text-decoration-none fw-medium" href="${pageContext.request.contextPath}/admin/orders">Manage &rarr;</a>
                    </div>
                </div>
            </div>

            <div class="row g-4">
                <div class="col-md-6">
                    <div class="card p-4 h-100">
                        <h5 class="fw-bold mb-3">Ecosystem Summary</h5>
                        <canvas id="vxAdminChart" height="200"></canvas>
                    </div>
                </div>
                <div class="col-md-6">
                    <c:set var="notifItems" value="${requestScope.recentActivity}" scope="request"/>
                    <c:set var="notifTitle" value="Recent Platform Activity" scope="request"/>
                    <c:set var="notifAllLink" value="${pageContext.request.contextPath}/admin/reports" scope="request"/>
                    <c:set var="notifEmptyText" value="No platform events logged yet." scope="request"/>
                    <jsp:include page="/WEB-INF/jspf/notifications-panel.jspf"/>
                </div>
            </div>
        </div>
    </main>
</div>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script src="${pageContext.request.contextPath}/assets/js/app.js"></script>
<script src="https://cdn.jsdelivr.net/npm/chart.js@4.4.3/dist/chart.umd.min.js"></script>
<script>
    const ctx = document.getElementById('vxAdminChart');
    if (ctx) {
        new Chart(ctx, {
            type: 'bar',
            data: {
                labels: ['Customers', 'Vendors', 'Approved', 'Products', 'Orders', 'Riders'],
                datasets: [{
                    label: 'Count',
                    data: [
                        ${requestScope.totalCustomers},
                        ${requestScope.totalVendors},
                        ${requestScope.approvedVendors},
                        ${requestScope.totalProducts},
                        ${requestScope.totalOrders},
                        ${requestScope.totalDeliveryPartners}
                    ],
                    backgroundColor: ['#0c3b23', '#15803d', '#22c55e', '#ea580c', '#15803d', '#0c3b23']
                }]
            },
            options: { plugins: { legend: { display: false } }, scales: { y: { beginAtZero: true } } }
        });
    }
</script>
</body>
</html>
