<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="vxPageType" value="dashboard" scope="request"/>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width,initial-scale=1">
    <title>Vendor Products | VillageX</title>
    <%@ include file="/WEB-INF/jspf/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/jspf/dashboard-header.jspf" %>
<div class="vx-dash-shell">
    <jsp:include page="/WEB-INF/views/vendor/sidebar.jspf">
        <jsp:param name="active" value="products"/>
    </jsp:include>
    <main class="vx-dash-main">
        <div class="container-fluid px-0" style="max-width:1280px;">
            <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-3">
                <div>
                    <h3 class="section-title mb-0">Products &amp; Inventory</h3>
                    <small class="muted">Manage listings, pricing, discounts, and available stock</small>
                </div>
                <c:if test="${requestScope.business != null and requestScope.business.verificationStatus == 'APPROVED'}">
                    <a class="btn btn-success" href="${pageContext.request.contextPath}/vendor/products?action=new">
                        <i class="bi bi-plus-lg me-1"></i>Add Product
                    </a>
                </c:if>
            </div>

            <%@ include file="/WEB-INF/jspf/alerts.jspf" %>

            <c:if test="${requestScope.business == null or requestScope.business.verificationStatus != 'APPROVED'}">
                <div class="alert alert-warning">
                    Only approved vendors can publish new products. Current verification status:
                    <strong><c:out value="${requestScope.business != null ? requestScope.business.verificationStatus : 'NONE'}"/></strong>.
                </div>
            </c:if>

            <c:choose>
                <c:when test="${empty requestScope.products}">
                    <div class="card p-5 text-center">
                        <div class="fs-1 text-success mb-2"><i class="bi bi-box2-heart"></i></div>
                        <h5>No products yet</h5>
                        <p class="muted mb-3">Start adding your local products to reach customers across villages.</p>
                        <c:if test="${requestScope.business != null and requestScope.business.verificationStatus == 'APPROVED'}">
                            <a class="btn btn-success align-self-center" href="${pageContext.request.contextPath}/vendor/products?action=new">Add Your First Product</a>
                        </c:if>
                    </div>
                </c:when>
                <c:otherwise>
                    <div class="card overflow-hidden" id="inventory">
                        <div class="table-responsive">
                            <table class="table table-hover align-middle mb-0">
                                <thead class="table-light">
                                <tr>
                                    <th>Product</th>
                                    <th>Category</th>
                                    <th>Price</th>
                                    <th>Stock</th>
                                    <th>Status</th>
                                    <th class="text-end">Actions</th>
                                </tr>
                                </thead>
                                <tbody>
                                <c:forEach var="p" items="${requestScope.products}">
                                    <tr>
                                        <td>
                                            <div class="d-flex align-items-center gap-2">
                                                <c:if test="${not empty p.primaryImagePath}">
                                                    <img src="${pageContext.request.contextPath}/files/${fn:escapeXml(p.primaryImagePath)}"
                                                         alt="" class="rounded" style="width:44px;height:44px;object-fit:cover;">
                                                </c:if>
                                                <div>
                                                    <div class="fw-semibold"><c:out value="${p.productName}"/></div>
                                                    <small class="muted"><c:out value="${p.unitLabel}"/></small>
                                                </div>
                                            </div>
                                        </td>
                                        <td><c:out value="${p.category}"/></td>
                                        <td>
                                            <strong>&#8377;<c:out value="${p.effectivePrice}"/></strong>
                                            <c:if test="${p.discountPercent > 0}">
                                                <small class="text-success d-block">-<c:out value="${p.discountPercent}"/>%</small>
                                            </c:if>
                                        </td>
                                        <td>
                                            <form method="post" action="${pageContext.request.contextPath}/vendor/products" class="d-flex align-items-center gap-1">
                                                <input type="hidden" name="csrfToken" value="${fn:escapeXml(sessionScope.csrfToken)}">
                                                <input type="hidden" name="action" value="stock">
                                                <input type="hidden" name="productId" value="${p.productId}">
                                                <input type="number" name="stockQuantity" min="0" value="${p.stockQuantity}"
                                                       class="form-control form-control-sm" style="width:76px">
                                                <button type="submit" class="btn btn-sm btn-outline-secondary" title="Update stock">Save</button>
                                            </form>
                                            <c:if test="${p.stockQuantity <= 5}">
                                                <small class="text-danger">Low stock</small>
                                            </c:if>
                                        </td>
                                        <td>
                                            <span class="badge ${p.active ? (p.stockQuantity > 0 ? 'text-bg-success' : 'text-bg-warning') : 'text-bg-secondary'}">
                                                <c:out value="${p.productStatus}"/>
                                            </span>
                                        </td>
                                        <td class="text-end">
                                            <a class="btn btn-sm btn-outline-success"
                                               href="${pageContext.request.contextPath}/vendor/products?action=edit&id=${p.productId}">Edit</a>
                                            <form method="post" action="${pageContext.request.contextPath}/vendor/products" class="d-inline">
                                                <input type="hidden" name="csrfToken" value="${fn:escapeXml(sessionScope.csrfToken)}">
                                                <input type="hidden" name="action" value="delete">
                                                <input type="hidden" name="productId" value="${p.productId}">
                                                <button type="submit" class="btn btn-sm btn-outline-danger"
                                                        data-confirm="Delete this product permanently?">Delete</button>
                                            </form>
                                        </td>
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
