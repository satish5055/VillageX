<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width,initial-scale=1">
    <title>Women Entrepreneurs | VillageX</title>
    <%@ include file="/WEB-INF/jspf/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/jspf/navbar.jspf" %>
<main class="container py-4">
    <div class="vx-page-header vx-page-header-orange mb-4">
        <div class="d-flex flex-wrap justify-content-between align-items-center gap-3">
            <div>
                <span class="badge badge-vx-orange mb-2"><i class="bi bi-award me-1"></i>Women-Led Rural Enterprises</span>
                <h1 class="section-title mb-1"><c:out value="${requestScope.hubTitle}"/></h1>
                <p class="muted mb-0"><c:out value="${requestScope.hubSubtitle}"/></p>
            </div>
            <a class="btn btn-vx-orange" href="${pageContext.request.contextPath}/vendor-register">Join Women Seller Hub</a>
        </div>
        <div class="d-flex flex-wrap gap-2 mt-3">
            <a class="btn btn-sm ${empty requestScope.selectedCategory ? 'btn-success' : 'btn-outline-success'}" href="${pageContext.request.contextPath}/ecosystem/women">All Makers</a>
            <a class="btn btn-sm ${requestScope.selectedCategory == 'Homemade Food & Pickles' ? 'btn-success' : 'btn-outline-success'}" href="${pageContext.request.contextPath}/ecosystem/women?category=Homemade+Food+%26+Pickles">Homemade Food &amp; Pickles</a>
            <a class="btn btn-sm ${requestScope.selectedCategory == 'Handicrafts & Textiles' ? 'btn-success' : 'btn-outline-success'}" href="${pageContext.request.contextPath}/ecosystem/women?category=Handicrafts+%26+Textiles">Handicrafts &amp; Textiles</a>
        </div>
    </div>

    <section class="mb-5">
        <h4 class="fw-bold mb-3">Dedicated Women Seller Profiles</h4>
        <div class="row g-3">
            <c:choose>
                <c:when test="${empty requestScope.businesses}">
                    <div class="col-12"><div class="card p-4 muted text-center">No approved women-led enterprises listed yet.</div></div>
                </c:when>
                <c:otherwise>
                    <c:forEach var="b" items="${requestScope.businesses}">
                        <div class="col-md-4">
                            <c:set var="cardBusiness" value="${b}" scope="request"/>
                            <jsp:include page="/WEB-INF/jspf/business-card.jspf"/>
                        </div>
                    </c:forEach>
                </c:otherwise>
            </c:choose>
        </div>
    </section>

    <section>
        <div class="d-flex justify-content-between align-items-center mb-3">
            <h4 class="fw-bold mb-0">Handmade, Food &amp; Craft Products</h4>
            <a class="btn btn-sm btn-outline-success" href="${pageContext.request.contextPath}/products?ecosystem=WOMEN_ENTREPRENEUR">View All in Marketplace</a>
        </div>
        <c:choose>
            <c:when test="${empty requestScope.products}">
                <div class="card p-5 text-center muted">No women-entrepreneur products listed yet.</div>
            </c:when>
            <c:otherwise>
                <div class="row g-3">
                    <c:forEach var="p" items="${requestScope.products}">
                        <div class="col-sm-6 col-lg-3">
                            <c:set var="cardProduct" value="${p}" scope="request"/>
                            <jsp:include page="/WEB-INF/jspf/product-card.jspf"/>
                        </div>
                    </c:forEach>
                </div>
            </c:otherwise>
        </c:choose>
    </section>
</main>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
</body>
</html>
