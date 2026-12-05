<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width,initial-scale=1">
    <title>About Us | VillageX</title>
    <%@ include file="/WEB-INF/jspf/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/jspf/navbar.jspf" %>

<main>
    <section class="vx-section vx-section-surface">
        <div class="container">
            <div class="vx-page-header mb-4">
                <span class="badge badge-vx-green mb-2">Our Mission</span>
                <h1 class="section-title mb-2">Empowering India's Rural Economy</h1>
                <p class="muted mb-0" style="max-width:700px;">
                    VillageX connects rural farmers, women entrepreneurs, artisans, local service technicians, and delivery partners with verified digital tools and direct customer access.
                </p>
            </div>

            <!-- Live Platform Metrics -->
            <div class="row g-3 mb-5">
                <div class="col-6 col-md-3">
                    <div class="card p-4 text-center h-100">
                        <div class="fs-2 fw-bold text-success tabular-nums"><c:out value="${requestScope.statVillages}"/></div>
                        <small class="muted fw-medium">Connected Villages</small>
                    </div>
                </div>
                <div class="col-6 col-md-3">
                    <div class="card p-4 text-center h-100">
                        <div class="fs-2 fw-bold text-success tabular-nums"><c:out value="${requestScope.statBusinesses}"/></div>
                        <small class="muted fw-medium">Verified Businesses</small>
                    </div>
                </div>
                <div class="col-6 col-md-3">
                    <div class="card p-4 text-center h-100">
                        <div class="fs-2 fw-bold tabular-nums" style="color:var(--vx-orange)"><c:out value="${requestScope.statProducts}"/></div>
                        <small class="muted fw-medium">Active Products</small>
                    </div>
                </div>
                <div class="col-6 col-md-3">
                    <div class="card p-4 text-center h-100">
                        <div class="fs-2 fw-bold text-success tabular-nums"><c:out value="${requestScope.statServices}"/></div>
                        <small class="muted fw-medium">Skilled Services</small>
                    </div>
                </div>
            </div>

            <!-- How the Ecosystem Works -->
            <h3 class="section-title mb-3">How VillageX Works</h3>
            <div class="row g-3 mb-5">
                <div class="col-md-3 col-sm-6">
                    <div class="card p-4 h-100">
                        <span class="badge badge-vx-green align-self-start mb-3">Step 1</span>
                        <h6 class="fw-bold">Verified Onboarding</h6>
                        <p class="small muted mb-0">Rural sellers and delivery partners submit verification documents reviewed by platform admins.</p>
                    </div>
                </div>
                <div class="col-md-3 col-sm-6">
                    <div class="card p-4 h-100">
                        <span class="badge badge-vx-green align-self-start mb-3">Step 2</span>
                        <h6 class="fw-bold">Direct Marketplace</h6>
                        <p class="small muted mb-0">Approved vendors list crops, dairy, groceries, and handicrafts with transparent pricing and stock.</p>
                    </div>
                </div>
                <div class="col-md-3 col-sm-6">
                    <div class="card p-4 h-100">
                        <span class="badge badge-vx-orange align-self-start mb-3">Step 3</span>
                        <h6 class="fw-bold">Services &amp; Skills</h6>
                        <p class="small muted mb-0">Residents book electricians, plumbers, mechanics, and discover local jobs or skill programs.</p>
                    </div>
                </div>
                <div class="col-md-3 col-sm-6">
                    <div class="card p-4 h-100">
                        <span class="badge badge-vx-green align-self-start mb-3">Step 4</span>
                        <h6 class="fw-bold">Last-Mile Delivery</h6>
                        <p class="small muted mb-0">Multi-vendor checkout splits orders cleanly by shop with local rider tracking and COD/online options.</p>
                    </div>
                </div>
            </div>

            <!-- Explore Hubs CTA -->
            <div class="card p-4 p-md-5 vx-section-dark border-0">
                <div class="row align-items-center g-3">
                    <div class="col-lg-8">
                        <h3 class="text-white fw-bold mb-2">Have questions or want to onboard your village?</h3>
                        <p class="opacity-75 mb-0">Reach out to the VillageX team or apply directly as a vendor or delivery partner.</p>
                    </div>
                    <div class="col-lg-4 d-flex flex-wrap justify-content-lg-end gap-2">
                        <a href="${pageContext.request.contextPath}/contact" class="btn btn-vx-orange">Contact Us</a>
                        <a href="${pageContext.request.contextPath}/vendor-register" class="btn btn-outline-light">Become a Vendor</a>
                    </div>
                </div>
            </div>
        </div>
    </section>
</main>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
</body>
</html>
