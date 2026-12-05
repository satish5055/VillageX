<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width,initial-scale=1">
    <title>VillageX | Rural Business &amp; Marketplace Platform</title>
    <%@ include file="/WEB-INF/jspf/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/jspf/navbar.jspf" %>

<!-- 1. Concise Hero & Search Introduction -->
<section class="vx-hero">
    <div class="container">
        <div class="row align-items-center g-4">
            <div class="col-lg-7">
                <span class="badge badge-vx-green rounded-pill px-3 py-2 mb-3">
                    <i class="bi bi-geo-alt-fill me-1 text-success"></i>Verified Village Marketplace &amp; Ecosystem
                </span>
                <h1 class="vx-hero-title mb-3">
                    Shop direct from <span class="text-success">local village</span> farms, artisans, and shops.
                </h1>
                <p class="muted mb-4" style="max-width:560px;font-size:1.03rem;">
                    Discover fresh produce, dairy, handicrafts, verified rural businesses, and skilled local services in one trusted network.
                </p>

                <div class="mb-4">
                    <%@ include file="/WEB-INF/jspf/search-bar.jspf" %>
                </div>

                <div class="d-flex flex-wrap gap-2">
                    <a href="${pageContext.request.contextPath}/products" class="btn btn-success px-4 py-2">
                        Explore Marketplace
                    </a>
                    <c:choose>
                        <c:when test="${empty sessionScope.userId}">
                            <a href="${pageContext.request.contextPath}/vendor-register" class="btn btn-outline-success px-4 py-2">
                                Become a Seller
                            </a>
                        </c:when>
                        <c:otherwise>
                            <a href="${pageContext.request.contextPath}/ecosystem/directory" class="btn btn-outline-success px-4 py-2">
                                Browse Businesses
                            </a>
                        </c:otherwise>
                    </c:choose>
                </div>
            </div>

            <!-- Live Platform Summary -->
            <div class="col-lg-5">
                <div class="row g-3">
                    <div class="col-6">
                        <div class="card p-4 h-100 border-0 text-white" style="background:var(--vx-green-950);">
                            <div class="small opacity-75 mb-2">Connected Villages</div>
                            <div class="display-6 fw-bold tabular-nums"><c:out value="${requestScope.statVillages}"/></div>
                        </div>
                    </div>
                    <div class="col-6">
                        <div class="card p-4 h-100">
                            <div class="small muted mb-2">Verified Businesses</div>
                            <div class="display-6 fw-bold text-success tabular-nums"><c:out value="${requestScope.statBusinesses}"/></div>
                        </div>
                    </div>
                    <div class="col-6">
                        <div class="card p-4 h-100" style="background:var(--vx-orange-soft);border-color:var(--vx-orange-border);">
                            <div class="small muted mb-2">Marketplace Products</div>
                            <div class="display-6 fw-bold tabular-nums" style="color:var(--vx-orange)"><c:out value="${requestScope.statProducts}"/></div>
                        </div>
                    </div>
                    <div class="col-6">
                        <div class="card p-4 h-100">
                            <div class="small muted mb-2">Skilled Services</div>
                            <div class="display-6 fw-bold text-success tabular-nums"><c:out value="${requestScope.statServices}"/></div>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>
</section>

<!-- 2. Important Categories -->
<section class="vx-section vx-section-white">
    <div class="container">
        <div class="d-flex flex-wrap justify-content-between align-items-end gap-2 mb-4">
            <div>
                <h2 class="section-title mb-1">Important Categories</h2>
                <p class="muted small mb-0">Jump directly into the marketplace by category</p>
            </div>
            <a class="btn btn-outline-success btn-sm" href="${pageContext.request.contextPath}/products">All Categories &rarr;</a>
        </div>
        <div class="row g-3">
            <c:forEach var="cat" items="${requestScope.categories}" varStatus="st">
                <c:if test="${st.index < 8}">
                    <div class="col-6 col-md-4 col-lg-3">
                        <a href="${pageContext.request.contextPath}/products?category=${fn:escapeXml(cat.name)}"
                           class="vx-cat-tile ${cat.ecosystemSection == 'WOMEN_ENTREPRENEUR' ? 'vx-cat-tile-orange' : ''} d-flex align-items-center gap-3 h-100 text-decoration-none text-dark">
                            <div class="vx-icon-badge ${cat.ecosystemSection == 'WOMEN_ENTREPRENEUR' ? 'vx-icon-badge-orange' : ''}">
                                <i class="bi ${cat.ecosystemSection == 'AGRICULTURE' ? 'bi-flower1' : (cat.ecosystemSection == 'DAIRY' ? 'bi-droplet-half' : (cat.ecosystemSection == 'WOMEN_ENTREPRENEUR' ? 'bi-award' : 'bi-basket2'))}"></i>
                            </div>
                            <div class="min-w-0">
                                <div class="fw-bold small text-truncate"><c:out value="${cat.name}"/></div>
                                <small class="muted"><c:out value="${cat.ecosystemSection}"/></small>
                            </div>
                        </a>
                    </div>
                </c:if>
            </c:forEach>
        </div>
    </div>
</section>

<!-- 3. Featured Products -->
<section class="vx-section vx-section-surface">
    <div class="container">
        <div class="d-flex flex-wrap justify-content-between align-items-end gap-2 mb-4">
            <div>
                <h2 class="section-title mb-1">
                    Featured Products
                    <c:if test="${not empty sessionScope.selectedVillage}">
                        <span class="badge badge-vx-orange fs-6 ms-2"><c:out value="${sessionScope.selectedVillage}"/></span>
                    </c:if>
                </h2>
                <p class="muted small mb-0">Fresh listings from verified village vendors</p>
            </div>
            <a class="btn btn-success btn-sm" href="${pageContext.request.contextPath}/products">Open Marketplace &rarr;</a>
        </div>

        <c:choose>
            <c:when test="${empty requestScope.featuredProducts}">
                <div class="card p-5 text-center">
                    <div class="vx-icon-badge mx-auto mb-3"><i class="bi bi-basket2"></i></div>
                    <h5 class="fw-bold">No verified products published yet</h5>
                    <p class="muted mb-3">Approved vendors can publish products from the Vendor Dashboard to appear here.</p>
                    <a class="btn btn-success align-self-center" href="${pageContext.request.contextPath}/products">Visit Marketplace</a>
                </div>
            </c:when>
            <c:otherwise>
                <div class="row g-3">
                    <c:forEach var="fp" items="${requestScope.featuredProducts}" varStatus="pst">
                        <c:if test="${pst.index < 4}">
                            <div class="col-sm-6 col-lg-3">
                                <c:set var="cardProduct" value="${fp}" scope="request"/>
                                <jsp:include page="/WEB-INF/jspf/product-card.jspf"/>
                            </div>
                        </c:if>
                    </c:forEach>
                </div>
            </c:otherwise>
        </c:choose>
    </div>
</section>

<!-- 4. Selected Verified Businesses -->
<section class="vx-section vx-section-white">
    <div class="container">
        <div class="d-flex flex-wrap justify-content-between align-items-end gap-2 mb-4">
            <div>
                <h2 class="section-title mb-1">Selected Local Businesses</h2>
                <p class="muted small mb-0">Approved farms, shops, dairies, and home enterprises across our villages</p>
            </div>
            <a class="btn btn-outline-success btn-sm" href="${pageContext.request.contextPath}/ecosystem/directory">Browse Business Directory &rarr;</a>
        </div>

        <c:choose>
            <c:when test="${empty requestScope.localBusinesses}">
                <div class="card p-4 text-center muted">No approved businesses listed yet.</div>
            </c:when>
            <c:otherwise>
                <div class="row g-3">
                    <c:forEach var="b" items="${requestScope.localBusinesses}" varStatus="bst">
                        <c:if test="${bst.index < 3}">
                            <div class="col-md-4">
                                <c:set var="cardBusiness" value="${b}" scope="request"/>
                                <jsp:include page="/WEB-INF/jspf/business-card.jspf"/>
                            </div>
                        </c:if>
                    </c:forEach>
                </div>
            </c:otherwise>
        </c:choose>
    </div>
</section>

<!-- 5. Dedicated Section Directory Navigation -->
<section class="vx-section vx-section-surface">
    <div class="container">
        <div class="mb-4">
            <h2 class="section-title mb-1">Explore Dedicated Ecosystem Sections</h2>
            <p class="muted small mb-0">Each VillageX pillar has its own focused workspace</p>
        </div>
        <div class="row g-3">
            <div class="col-sm-6 col-lg-4">
                <a href="${pageContext.request.contextPath}/ecosystem/agriculture" class="card vx-hover-card p-3 h-100 text-decoration-none text-dark d-flex flex-row align-items-center gap-3">
                    <span class="vx-icon-badge"><i class="bi bi-flower1"></i></span>
                    <div>
                        <div class="fw-bold">Agriculture Hub</div>
                        <small class="muted">Seeds, fertilizers, tools &amp; farmer profiles</small>
                    </div>
                </a>
            </div>
            <div class="col-sm-6 col-lg-4">
                <a href="${pageContext.request.contextPath}/ecosystem/dairy" class="card vx-hover-card p-3 h-100 text-decoration-none text-dark d-flex flex-row align-items-center gap-3">
                    <span class="vx-icon-badge"><i class="bi bi-droplet-half"></i></span>
                    <div>
                        <div class="fw-bold">Dairy &amp; Livestock</div>
                        <small class="muted">Pure milk, bilona ghee &amp; dairy farms</small>
                    </div>
                </a>
            </div>
            <div class="col-sm-6 col-lg-4">
                <a href="${pageContext.request.contextPath}/ecosystem/services" class="card vx-hover-card p-3 h-100 text-decoration-none text-dark d-flex flex-row align-items-center gap-3">
                    <span class="vx-icon-badge vx-icon-badge-orange"><i class="bi bi-tools"></i></span>
                    <div>
                        <div class="fw-bold">Local Services</div>
                        <small class="muted">Electricians, plumbers, mechanics &amp; repairs</small>
                    </div>
                </a>
            </div>
            <div class="col-sm-6 col-lg-4">
                <a href="${pageContext.request.contextPath}/ecosystem/women" class="card vx-hover-card p-3 h-100 text-decoration-none text-dark d-flex flex-row align-items-center gap-3">
                    <span class="vx-icon-badge vx-icon-badge-orange"><i class="bi bi-award"></i></span>
                    <div>
                        <div class="fw-bold">Women Entrepreneurs</div>
                        <small class="muted">Handmade foods, crafts &amp; home businesses</small>
                    </div>
                </a>
            </div>
            <div class="col-sm-6 col-lg-4">
                <a href="${pageContext.request.contextPath}/ecosystem/jobs" class="card vx-hover-card p-3 h-100 text-decoration-none text-dark d-flex flex-row align-items-center gap-3">
                    <span class="vx-icon-badge"><i class="bi bi-briefcase"></i></span>
                    <div>
                        <div class="fw-bold">Jobs &amp; Skills</div>
                        <small class="muted">Local employment &amp; training programs</small>
                    </div>
                </a>
            </div>
            <div class="col-sm-6 col-lg-4">
                <a href="${pageContext.request.contextPath}/about" class="card vx-hover-card p-3 h-100 text-decoration-none text-dark d-flex flex-row align-items-center gap-3">
                    <span class="vx-icon-badge"><i class="bi bi-info-circle"></i></span>
                    <div>
                        <div class="fw-bold">About &amp; Onboarding</div>
                        <small class="muted">Our rural mission, partner portal &amp; support</small>
                    </div>
                </a>
            </div>
        </div>
    </div>
</section>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
</body>
</html>
