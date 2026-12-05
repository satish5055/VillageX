<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width,initial-scale=1">
    <title>Local Services | VillageX</title>
    <%@ include file="/WEB-INF/jspf/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/jspf/navbar.jspf" %>
<main class="container py-4">
    <div class="vx-page-header vx-page-header-orange mb-4">
        <div class="d-flex flex-wrap justify-content-between align-items-start gap-3">
            <div>
                <span class="badge badge-vx-orange mb-2"><i class="bi bi-tools me-1"></i>Skilled Technicians &amp; Repairs</span>
                <h1 class="section-title mb-1">Local Village Services</h1>
                <p class="muted mb-3">Book verified electricians, plumbers, mechanics, carpenters, tailors, and repair specialists</p>
            </div>
            <div>
                <c:choose>
                    <c:when test="${sessionScope.role == 'VENDOR' or sessionScope.role == 'ADMIN'}">
                        <a class="btn btn-vx-orange" href="${pageContext.request.contextPath}/vendor/services">
                            <i class="bi bi-plus-circle me-1"></i>Add Local Service
                        </a>
                    </c:when>
                    <c:otherwise>
                        <a class="btn btn-outline-success" href="${pageContext.request.contextPath}/vendor-register">
                            <i class="bi bi-tools me-1"></i>Register as Service Provider
                        </a>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
        <div class="d-flex flex-wrap gap-2">
            <a class="btn btn-sm ${requestScope.selectedCategory == 'ALL' ? 'btn-success' : 'btn-outline-success'}" href="${pageContext.request.contextPath}/ecosystem/services">All</a>
            <a class="btn btn-sm ${requestScope.selectedCategory == 'ELECTRICIAN' ? 'btn-success' : 'btn-outline-success'}" href="${pageContext.request.contextPath}/ecosystem/services?category=ELECTRICIAN">Electricians</a>
            <a class="btn btn-sm ${requestScope.selectedCategory == 'PLUMBER' ? 'btn-success' : 'btn-outline-success'}" href="${pageContext.request.contextPath}/ecosystem/services?category=PLUMBER">Plumbers</a>
            <a class="btn btn-sm ${requestScope.selectedCategory == 'MECHANIC' ? 'btn-success' : 'btn-outline-success'}" href="${pageContext.request.contextPath}/ecosystem/services?category=MECHANIC">Mechanics</a>
            <a class="btn btn-sm ${requestScope.selectedCategory == 'CARPENTER' ? 'btn-success' : 'btn-outline-success'}" href="${pageContext.request.contextPath}/ecosystem/services?category=CARPENTER">Carpenters</a>
            <a class="btn btn-sm ${requestScope.selectedCategory == 'TAILOR' ? 'btn-success' : 'btn-outline-success'}" href="${pageContext.request.contextPath}/ecosystem/services?category=TAILOR">Tailors</a>
            <a class="btn btn-sm ${requestScope.selectedCategory == 'REPAIR' ? 'btn-success' : 'btn-outline-success'}" href="${pageContext.request.contextPath}/ecosystem/services?category=REPAIR">Repair</a>
        </div>
    </div>

    <form method="get" action="${pageContext.request.contextPath}/ecosystem/services" class="card p-3 mb-4">
        <div class="row g-2 align-items-end">
            <div class="col-md-5">
                <label class="form-label small fw-semibold mb-1">Search Service</label>
                <input class="form-control" type="search" name="q" value="${fn:escapeXml(requestScope.q)}"
                       placeholder="Pump repair, wiring, stitching, tractor mechanic...">
            </div>
            <div class="col-md-3">
                <label class="form-label small fw-semibold mb-1">Category</label>
                <select class="form-select" name="category">
                    <option value="ALL">All Categories</option>
                    <option value="ELECTRICIAN" ${requestScope.selectedCategory == 'ELECTRICIAN' ? 'selected' : ''}>Electrician</option>
                    <option value="PLUMBER" ${requestScope.selectedCategory == 'PLUMBER' ? 'selected' : ''}>Plumber</option>
                    <option value="MECHANIC" ${requestScope.selectedCategory == 'MECHANIC' ? 'selected' : ''}>Mechanic</option>
                    <option value="CARPENTER" ${requestScope.selectedCategory == 'CARPENTER' ? 'selected' : ''}>Carpenter</option>
                    <option value="TAILOR" ${requestScope.selectedCategory == 'TAILOR' ? 'selected' : ''}>Tailor</option>
                    <option value="REPAIR" ${requestScope.selectedCategory == 'REPAIR' ? 'selected' : ''}>Repair</option>
                </select>
            </div>
            <div class="col-md-2">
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
                <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/ecosystem/services">Reset</a>
            </div>
        </div>
    </form>

    <%@ include file="/WEB-INF/jspf/alerts.jspf" %>

    <c:set var="serviceShowBooking" value="${true}" scope="request"/>
    <div class="row g-3">
        <c:choose>
            <c:when test="${empty requestScope.services}">
                <div class="col-12">
                    <div class="card p-5 text-center">
                        <div class="fs-1 text-success mb-2"><i class="bi bi-tools"></i></div>
                        <h5>No local services found</h5>
                        <p class="muted mb-0">Vendors can publish skilled services from the Vendor Portal &rarr; Local Services.</p>
                    </div>
                </div>
            </c:when>
            <c:otherwise>
                <c:forEach var="s" items="${requestScope.services}">
                    <div class="col-md-6">
                        <c:set var="cardService" value="${s}" scope="request"/>
                        <jsp:include page="/WEB-INF/jspf/service-card.jspf"/>
                    </div>
                </c:forEach>
            </c:otherwise>
        </c:choose>
    </div>
</main>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
</body>
</html>
