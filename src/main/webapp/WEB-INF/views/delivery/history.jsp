<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="vxPageType" value="dashboard" scope="request"/>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width,initial-scale=1">
    <title>Delivery History | VillageX</title>
    <%@ include file="/WEB-INF/jspf/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/jspf/dashboard-header.jspf" %>
<div class="vx-dash-shell">
    <jsp:include page="/WEB-INF/views/delivery/sidebar.jspf">
        <jsp:param name="active" value="history"/>
    </jsp:include>

    <main class="vx-dash-main">
        <div class="container-fluid px-0" style="max-width:1280px;">
            <div class="vx-dash-titlebar">
                <h3 class="section-title mb-1">Delivery History</h3>
                <p class="muted small mb-0">Completed, rejected, and archived delivery records</p>
            </div>
            <c:choose>
                <c:when test="${empty requestScope.historyDeliveries}">
                    <div class="card p-5 text-center muted">No past delivery records yet.</div>
                </c:when>
                <c:otherwise>
                    <div class="card overflow-hidden">
                        <div class="table-responsive">
                            <table class="table align-middle mb-0">
                                <thead class="table-light">
                                <tr><th>Order #</th><th>Customer</th><th>Address</th><th>Status</th></tr>
                                </thead>
                                <tbody>
                                <c:forEach var="d" items="${requestScope.historyDeliveries}">
                                    <tr>
                                        <td><strong><c:out value="${d.order.orderNumber}"/></strong></td>
                                        <td><c:out value="${d.order.customer.fullName}"/></td>
                                        <td class="small"><c:out value="${d.order.deliveryAddress}"/></td>
                                        <td><span class="badge badge-vx-green"><c:out value="${d.deliveryStatus}"/></span></td>
                                    </tr>
                                </c:forEach>
                                </tbody>
                            </table>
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
