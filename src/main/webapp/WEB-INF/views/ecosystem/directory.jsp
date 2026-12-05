<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width,initial-scale=1">
    <title>Village Business Directory | VillageX</title>
    <%@ include file="/WEB-INF/jspf/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/jspf/navbar.jspf" %>
<main class="container py-4">
    <div class="vx-page-header mb-4">
        <div class="d-flex flex-wrap justify-content-between align-items-center gap-3">
            <div>
                <span class="badge badge-vx-green mb-2">Verified Rural Enterprises</span>
                <h1 class="section-title mb-1"><c:out value="${requestScope.hubTitle}"/></h1>
                <p class="muted mb-0"><c:out value="${requestScope.hubSubtitle}"/></p>
            </div>
            <a class="btn btn-success" href="${pageContext.request.contextPath}/vendor-register">Register a Business</a>
        </div>
    </div>

    <form method="get" action="${pageContext.request.contextPath}/ecosystem/directory" class="card p-3 mb-4">
        <div class="row g-2 align-items-end">
            <div class="col-md-4">
                <label class="form-label small fw-semibold mb-1">Search Business</label>
                <input class="form-control" type="search" name="q" value="${fn:escapeXml(requestScope.q)}"
                       placeholder="Shop name, craft, dairy, farm...">
            </div>
            <div class="col-md-3">
                <label class="form-label small fw-semibold mb-1">Business Category</label>
                <select class="form-select" name="type">
                    <option value="">All Categories</option>
                    <c:forEach var="bt" items="${requestScope.businessTypes}">
                        <option value="${fn:escapeXml(bt)}" ${requestScope.selectedType == bt ? 'selected' : ''}>
                            <c:out value="${bt}"/>
                        </option>
                    </c:forEach>
                </select>
            </div>
            <div class="col-md-3">
                <label class="form-label small fw-semibold mb-1">Village</label>
                <select class="form-select" name="village">
                    <option value="">All Villages</option>
                    <c:forEach var="v" items="${requestScope.villages}">
                        <option value="${fn:escapeXml(v.villageName)}" ${requestScope.selectedVillage == v.villageName ? 'selected' : ''}>
                            <c:out value="${v.villageName}"/>
                        </option>
                    </c:forEach>
                </select>
            </div>
            <div class="col-md-2 d-flex gap-2">
                <button type="submit" class="btn btn-success w-100">Filter</button>
                <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/ecosystem/directory">Reset</a>
            </div>
        </div>
    </form>

    <c:choose>
        <c:when test="${empty requestScope.businesses}">
            <div class="card p-5 text-center">
                <div class="fs-1 text-success mb-2"><i class="bi bi-buildings"></i></div>
                <h5>No approved businesses match your search</h5>
                <p class="muted mb-3">Try clearing filters or register your local village business.</p>
                <a class="btn btn-success align-self-center" href="${pageContext.request.contextPath}/vendor-register">Register a Business</a>
            </div>
        </c:when>
        <c:otherwise>
            <div class="row g-3">
                <c:forEach var="b" items="${requestScope.businesses}">
                    <div class="col-md-6 col-lg-4">
                        <c:set var="cardBusiness" value="${b}" scope="request"/>
                        <jsp:include page="/WEB-INF/jspf/business-card.jspf"/>
                    </div>
                </c:forEach>
            </div>
        </c:otherwise>
    </c:choose>
</main>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
</body>
</html>
