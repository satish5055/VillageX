<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width,initial-scale=1">
    <title><c:out value="${requestScope.hubTitle}"/> | VillageX</title>
    <%@ include file="/WEB-INF/jspf/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/jspf/navbar.jspf" %>
<main class="container py-4">
    <div class="vx-sub-banner mb-4">
        <span class="badge badge-vx-green mb-2">VillageX Hub</span>
        <h1 class="section-title mb-1"><c:out value="${requestScope.hubTitle}"/></h1>
        <p class="muted mb-0"><c:out value="${requestScope.hubSubtitle}"/></p>
    </div>

    <h4 class="fw-bold mb-3">Verified Local Profiles</h4>
    <div class="row g-3 mb-5">
        <c:choose>
            <c:when test="${empty requestScope.businesses}">
                <div class="col-12"><div class="card p-4 muted text-center">No approved businesses listed in this hub yet.</div></div>
            </c:when>
            <c:otherwise>
                <c:forEach var="b" items="${requestScope.businesses}">
                    <div class="col-md-4">
                        <div class="card vx-hover-card p-3 h-100">
                            <div class="d-flex justify-content-between align-items-start mb-1">
                                <h6 class="fw-bold mb-0"><c:out value="${b.businessName}"/></h6>
                                <span class="badge badge-vx-green">Verified</span>
                            </div>
                            <small class="text-success fw-semibold mb-2"><c:out value="${b.businessType}"/></small>
                            <p class="small muted mb-2"><c:out value="${empty b.description ? 'Local rural enterprise' : b.description}"/></p>
                            <div class="small muted mt-auto">
                                <c:if test="${b.village != null}"><i class="bi bi-geo-alt me-1"></i><c:out value="${b.village.villageName}"/></c:if>
                                <c:if test="${not empty b.contactPhone}"> &middot; <c:out value="${b.contactPhone}"/></c:if>
                            </div>
                        </div>
                    </div>
                </c:forEach>
            </c:otherwise>
        </c:choose>
    </div>

    <div class="d-flex justify-content-between align-items-center mb-3">
        <h4 class="fw-bold mb-0">Featured Products</h4>
        <a class="btn btn-sm btn-outline-success"
           href="${pageContext.request.contextPath}/products?ecosystem=${requestScope.section == 'ALL' ? '' : requestScope.section}">
            Browse All in Marketplace
        </a>
    </div>
    <div class="row g-3">
        <c:choose>
            <c:when test="${empty requestScope.products}">
                <div class="col-12"><div class="card p-4 muted text-center">No products listed in this hub yet.</div></div>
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
</main>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
</body>
</html>
