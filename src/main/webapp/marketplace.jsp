<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width,initial-scale=1">
    <title>Marketplace | VillageX</title>
    <%@ include file="/WEB-INF/jspf/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/jspf/navbar.jspf" %>
<main class="container py-4">
    <div class="vx-page-header mb-4">
        <div class="d-flex flex-wrap justify-content-between align-items-center gap-2">
            <div>
                <span class="badge badge-vx-green mb-2">Verified Rural Marketplace</span>
                <h1 class="section-title mb-1">Village Marketplace</h1>
                <p class="muted mb-0">
                    Showing <strong><c:out value="${requestScope.totalCount}"/></strong> verified local product(s)
                    <c:if test="${not empty requestScope.selectedVillage}">
                        in <strong><c:out value="${requestScope.selectedVillage}"/></strong>
                    </c:if>
                </p>
            </div>
            <a class="btn btn-outline-success btn-sm" href="${pageContext.request.contextPath}/ecosystem/directory">
                <i class="bi bi-buildings me-1"></i>Browse Local Shops
            </a>
        </div>
    </div>

    <!-- Search, Category, Hub, Village, and Price Sort Filter Bar -->
    <form method="get" action="${pageContext.request.contextPath}/products" class="card p-3 mb-4">
        <div class="row g-2 align-items-end">
            <div class="col-md-3">
                <label class="form-label small fw-semibold mb-1">Search</label>
                <input class="form-control" type="search" name="q" value="${fn:escapeXml(requestScope.q)}"
                       placeholder="Product or shop name...">
            </div>
            <div class="col-md-2">
                <label class="form-label small fw-semibold mb-1">Category</label>
                <select class="form-select" name="category">
                    <option value="">All Categories</option>
                    <c:forEach var="cat" items="${requestScope.categories}">
                        <option value="${fn:escapeXml(cat)}" ${requestScope.selectedCategory == cat ? 'selected' : ''}>
                            <c:out value="${cat}"/>
                        </option>
                    </c:forEach>
                </select>
            </div>
            <div class="col-md-2">
                <label class="form-label small fw-semibold mb-1">Village</label>
                <select class="form-select" name="village">
                    <option value="ALL">All Villages</option>
                    <c:forEach var="v" items="${requestScope.villages}">
                        <option value="${fn:escapeXml(v.villageName)}" ${requestScope.selectedVillage == v.villageName ? 'selected' : ''}>
                            <c:out value="${v.villageName}"/>
                        </option>
                    </c:forEach>
                </select>
            </div>
            <div class="col-md-2">
                <label class="form-label small fw-semibold mb-1">Ecosystem Hub</label>
                <select class="form-select" name="ecosystem">
                    <option value="">All Hubs</option>
                    <option value="AGRICULTURE" ${requestScope.selectedEcosystem == 'AGRICULTURE' ? 'selected' : ''}>Agriculture</option>
                    <option value="DAIRY" ${requestScope.selectedEcosystem == 'DAIRY' ? 'selected' : ''}>Dairy &amp; Livestock</option>
                    <option value="WOMEN_ENTREPRENEUR" ${requestScope.selectedEcosystem == 'WOMEN_ENTREPRENEUR' ? 'selected' : ''}>Women Entrepreneurs</option>
                    <option value="GENERAL" ${requestScope.selectedEcosystem == 'GENERAL' ? 'selected' : ''}>General</option>
                </select>
            </div>
            <div class="col-md-2">
                <label class="form-label small fw-semibold mb-1">Sort By</label>
                <select class="form-select" name="sort">
                    <option value="newest" ${requestScope.selectedSort == 'newest' ? 'selected' : ''}>Newest First</option>
                    <option value="price_asc" ${requestScope.selectedSort == 'price_asc' ? 'selected' : ''}>Price: Low to High</option>
                    <option value="price_desc" ${requestScope.selectedSort == 'price_desc' ? 'selected' : ''}>Price: High to Low</option>
                    <option value="name_asc" ${requestScope.selectedSort == 'name_asc' ? 'selected' : ''}>Name: A to Z</option>
                </select>
            </div>
            <div class="col-md-1 d-grid gap-1">
                <button type="submit" class="btn btn-success">Filter</button>
            </div>
        </div>
        <c:if test="${not empty requestScope.q or not empty requestScope.selectedCategory or not empty requestScope.selectedVillage or not empty requestScope.selectedEcosystem}">
            <div class="d-flex flex-wrap align-items-center gap-2 mt-3 pt-2 border-top small">
                <span class="muted">Active filters:</span>
                <c:if test="${not empty requestScope.q}"><span class="badge badge-vx-green">Search: <c:out value="${requestScope.q}"/></span></c:if>
                <c:if test="${not empty requestScope.selectedCategory}"><span class="badge badge-vx-green">Category: <c:out value="${requestScope.selectedCategory}"/></span></c:if>
                <c:if test="${not empty requestScope.selectedVillage}"><span class="badge badge-vx-orange">Village: <c:out value="${requestScope.selectedVillage}"/></span></c:if>
                <c:if test="${not empty requestScope.selectedEcosystem}"><span class="badge badge-vx-green">Hub: <c:out value="${requestScope.selectedEcosystem}"/></span></c:if>
                <a class="ms-auto text-danger text-decoration-none fw-semibold" href="${pageContext.request.contextPath}/products?reset=1">Clear All</a>
            </div>
        </c:if>
    </form>

    <!-- Product Grid -->
    <div class="row g-3">
        <c:choose>
            <c:when test="${empty requestScope.products}">
                <div class="col-12">
                    <div class="card p-5 text-center">
                        <div class="fs-1 text-success mb-2"><i class="bi bi-basket"></i></div>
                        <h5>No matching products found</h5>
                        <p class="muted mb-3">Try clearing your filters or check back as approved village vendors publish more items.</p>
                        <a class="btn btn-outline-success align-self-center" href="${pageContext.request.contextPath}/products?reset=1">Reset Filters</a>
                    </div>
                </div>
            </c:when>
            <c:otherwise>
                <c:forEach var="p" items="${requestScope.products}">
                    <div class="col-sm-6 col-lg-3">
                        <c:set var="cardProduct" value="${p}" scope="request"/>
                        <jsp:include page="/WEB-INF/jspf/product-card.jspf"/>
                    </div>
                </c:forEach>
            </c:otherwise>
        </c:choose>
    </div>

    <!-- Reusable Pagination -->
    <c:url var="mpBaseUrl" value="/products">
        <c:param name="q" value="${requestScope.q}"/>
        <c:param name="category" value="${requestScope.selectedCategory}"/>
        <c:param name="village" value="${requestScope.selectedVillage}"/>
        <c:param name="ecosystem" value="${requestScope.selectedEcosystem}"/>
        <c:param name="sort" value="${requestScope.selectedSort}"/>
    </c:url>
    <c:set var="pgBaseUrl" value="${mpBaseUrl}&" scope="request"/>
    <jsp:include page="/WEB-INF/jspf/pagination.jspf"/>
</main>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
</body>
</html>
