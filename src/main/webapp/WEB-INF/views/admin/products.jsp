<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="vxPageType" value="dashboard" scope="request"/>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width,initial-scale=1">
    <title>Products Moderation | VillageX Admin</title>
    <%@ include file="/WEB-INF/jspf/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/jspf/dashboard-header.jspf" %>
<div class="vx-dash-shell">
    <jsp:include page="/WEB-INF/views/admin/sidebar.jspf">
        <jsp:param name="active" value="products"/>
    </jsp:include>
    <main class="vx-dash-main">
        <div class="container-fluid px-0" style="max-width:1280px;">
            <h3 class="section-title mb-3">Platform Products</h3>
            <%@ include file="/WEB-INF/jspf/alerts.jspf" %>
            <div class="card overflow-hidden">
                <div class="table-responsive">
                    <table class="table table-hover align-middle mb-0">
                        <thead class="table-light">
                        <tr>
                            <th>Product</th>
                            <th>Vendor</th>
                            <th>Category</th>
                            <th>Price</th>
                            <th>Stock</th>
                            <th>Active</th>
                            <th class="text-end">Action</th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="p" items="${requestScope.products}">
                            <tr>
                                <td><strong><c:out value="${p.productName}"/></strong></td>
                                <td><c:out value="${p.business.businessName}"/></td>
                                <td><c:out value="${p.category}"/></td>
                                <td>&#8377;<c:out value="${p.effectivePrice}"/></td>
                                <td><c:out value="${p.stockQuantity}"/></td>
                                <td>
                                    <span class="badge ${p.active ? 'text-bg-success' : 'text-bg-secondary'}">
                                        <c:out value="${p.active ? 'ACTIVE' : 'DISABLED'}"/>
                                    </span>
                                </td>
                                <td class="text-end">
                                    <form method="post" action="${pageContext.request.contextPath}/admin/products" class="d-inline">
                                        <input type="hidden" name="csrfToken" value="${fn:escapeXml(sessionScope.csrfToken)}">
                                        <input type="hidden" name="productId" value="${p.productId}">
                                        <input type="hidden" name="action" value="toggle">
                                        <button type="submit" class="btn btn-sm btn-outline-secondary">
                                            <c:out value="${p.active ? 'Disable' : 'Enable'}"/>
                                        </button>
                                    </form>
                                    <form method="post" action="${pageContext.request.contextPath}/admin/products" class="d-inline">
                                        <input type="hidden" name="csrfToken" value="${fn:escapeXml(sessionScope.csrfToken)}">
                                        <input type="hidden" name="productId" value="${p.productId}">
                                        <input type="hidden" name="action" value="delete">
                                        <button type="submit" class="btn btn-sm btn-outline-danger" data-confirm="Delete this product?">Delete</button>
                                    </form>
                                </td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
    </main>
</div>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script src="${pageContext.request.contextPath}/assets/js/app.js"></script>
</body>
</html>
