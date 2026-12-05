<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width,initial-scale=1">
    <title>Dairy &amp; Livestock Hub | VillageX</title>
    <%@ include file="/WEB-INF/jspf/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/jspf/navbar.jspf" %>

<main class="container py-4">
    <div class="vx-page-header mb-4">
        <div class="d-flex flex-wrap justify-content-between align-items-center gap-3">
            <div>
                <span class="badge badge-vx-green mb-2"><i class="bi bi-droplet-half me-1"></i>Pure Rural Dairy</span>
                <h1 class="section-title mb-1"><c:out value="${requestScope.hubTitle}"/></h1>
                <p class="muted mb-0"><c:out value="${requestScope.hubSubtitle}"/></p>
            </div>
            <a class="btn btn-success" href="${pageContext.request.contextPath}/vendor-register">Register Dairy Farm</a>
        </div>
    </div>

    <!-- Verified Dairy Profiles -->
    <section class="mb-5">
        <h4 class="fw-bold mb-3">Verified Dairy &amp; Livestock Profiles</h4>
        <div class="row g-3">
            <c:choose>
                <c:when test="${empty requestScope.businesses}">
                    <div class="col-12">
                        <div class="card p-4 muted text-center">No approved dairy businesses registered yet.</div>
                    </div>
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

    <!-- Dairy Products -->
    <section>
        <div class="d-flex justify-content-between align-items-center mb-3">
            <h4 class="fw-bold mb-0">Milk, Ghee, Paneer &amp; Dairy Products</h4>
            <a class="btn btn-sm btn-outline-success" href="${pageContext.request.contextPath}/products?ecosystem=DAIRY">
                View All in Marketplace
            </a>
        </div>
        <c:choose>
            <c:when test="${empty requestScope.products}">
                <div class="card p-5 text-center muted">No dairy products published yet.</div>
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
