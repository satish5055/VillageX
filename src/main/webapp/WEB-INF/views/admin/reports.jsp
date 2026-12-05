<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="vxPageType" value="dashboard" scope="request"/>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width,initial-scale=1">
    <title>Reports &amp; Activity | VillageX Admin</title>
    <%@ include file="/WEB-INF/jspf/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/jspf/dashboard-header.jspf" %>
<div class="vx-dash-shell">
    <jsp:include page="/WEB-INF/views/admin/sidebar.jspf">
        <jsp:param name="active" value="reports"/>
    </jsp:include>
    <main class="vx-dash-main">
        <div class="container-fluid px-0" style="max-width:1280px;">
            <h3 class="section-title mb-3">Platform Reports &amp; Activity Log</h3>
            <div class="row g-3 mb-4">
                <div class="col-md-4"><div class="card p-3 vx-stat-card"><small class="muted">Customers</small><strong class="fs-4 text-success"><c:out value="${requestScope.totalCustomers}"/></strong></div></div>
                <div class="col-md-4"><div class="card p-3 vx-stat-card"><small class="muted">Approved Vendors</small><strong class="fs-4 text-success"><c:out value="${requestScope.approvedVendors}"/></strong></div></div>
                <div class="col-md-4"><div class="card p-3 vx-stat-card"><small class="muted">Gross Sales</small><strong class="fs-4 text-success">&#8377;<c:out value="${requestScope.totalSales}"/></strong></div></div>
            </div>

            <div class="row g-4">
                <div class="col-md-5">
                    <div class="card p-4 h-100">
                        <h5 class="mb-3">Orders by Status</h5>
                        <ul class="list-group list-group-flush small">
                            <c:forEach var="entry" items="${requestScope.statusBreakdown}">
                                <li class="list-group-item d-flex justify-content-between px-0">
                                    <span><c:out value="${entry.key}"/></span>
                                    <strong><c:out value="${entry.value}"/></strong>
                                </li>
                            </c:forEach>
                        </ul>
                    </div>
                </div>
                <div class="col-md-7">
                    <div class="card p-4 h-100">
                        <h5 class="mb-3">Platform Activity Stream</h5>
                        <c:choose>
                            <c:when test="${empty requestScope.recentActivity}">
                                <p class="muted mb-0">No activity recorded yet.</p>
                            </c:when>
                            <c:otherwise>
                                <div class="d-flex flex-column gap-2 small">
                                    <c:forEach var="n" items="${requestScope.recentActivity}">
                                        <div class="border-bottom pb-2">
                                            <div class="d-flex justify-content-between">
                                                <strong><c:out value="${n.title}"/></strong>
                                                <span class="badge text-bg-light border text-dark"><c:out value="${n.eventType}"/></span>
                                            </div>
                                            <div class="muted"><c:out value="${n.message}"/></div>
                                        </div>
                                    </c:forEach>
                                </div>
                            </c:otherwise>
                        </c:choose>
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
