<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width,initial-scale=1">
    <title>Contact Us | VillageX</title>
    <%@ include file="/WEB-INF/jspf/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/jspf/navbar.jspf" %>

<main class="container py-4">
    <div class="vx-page-header mb-4">
        <span class="badge badge-vx-green mb-2">Support &amp; Partnerships</span>
        <h1 class="section-title mb-1">Contact VillageX</h1>
        <p class="muted mb-0">Send a question about orders, vendor verification, village onboarding, or technical support.</p>
    </div>

    <div class="row g-4">
        <div class="col-lg-7">
            <div class="card p-4 h-100">
                <h5 class="fw-bold mb-3">Send a Message</h5>
                <%@ include file="/WEB-INF/jspf/alerts.jspf" %>
                <form method="post" action="${pageContext.request.contextPath}/contact" data-loading="true">
                    <input type="hidden" name="csrfToken" value="${fn:escapeXml(sessionScope.csrfToken)}">
                    <div class="row g-3 mb-3">
                        <div class="col-md-6">
                            <label class="form-label small fw-semibold" for="contactName">Your Name *</label>
                            <input id="contactName" class="form-control" name="name" required maxlength="100"
                                   value="${fn:escapeXml(requestScope.formName)}">
                        </div>
                        <div class="col-md-6">
                            <label class="form-label small fw-semibold" for="contactEmail">Email Address *</label>
                            <input id="contactEmail" class="form-control" type="email" name="email" required maxlength="150"
                                   value="${fn:escapeXml(requestScope.formEmail)}">
                        </div>
                    </div>
                    <div class="mb-3">
                        <label class="form-label small fw-semibold" for="contactSubject">Subject *</label>
                        <input id="contactSubject" class="form-control" name="subject" required maxlength="150"
                               placeholder="Vendor approval, village listing, order help..."
                               value="${fn:escapeXml(requestScope.formSubject)}">
                    </div>
                    <div class="mb-4">
                        <label class="form-label small fw-semibold" for="contactMessage">Message *</label>
                        <textarea id="contactMessage" class="form-control" name="message" rows="5" required maxlength="1500"
                                  placeholder="Describe how our team can help..."><c:out value="${requestScope.formMessage}"/></textarea>
                    </div>
                    <button type="submit" class="btn btn-success px-4">
                        <i class="bi bi-send me-1"></i>Send Inquiry
                    </button>
                </form>
            </div>
        </div>

        <div class="col-lg-5">
            <div class="card p-4 mb-4">
                <h5 class="fw-bold mb-3">Quick Links &amp; Onboarding</h5>
                <div class="d-flex flex-column gap-3 small">
                    <div class="d-flex align-items-start gap-3">
                        <span class="vx-icon-badge"><i class="bi bi-shop"></i></span>
                        <div>
                            <div class="fw-bold">Vendor Verification Support</div>
                            <p class="muted mb-1">Apply to sell farm produce, dairy, groceries, or handicrafts on VillageX.</p>
                            <a class="text-success fw-semibold text-decoration-none" href="${pageContext.request.contextPath}/vendor-register">Vendor Registration &rarr;</a>
                        </div>
                    </div>
                    <div class="d-flex align-items-start gap-3">
                        <span class="vx-icon-badge vx-icon-badge-orange"><i class="bi bi-truck"></i></span>
                        <div>
                            <div class="fw-bold">Delivery Partner Program</div>
                            <p class="muted mb-1">Join as a local last-mile delivery partner across nearby villages.</p>
                            <a class="text-success fw-semibold text-decoration-none" href="${pageContext.request.contextPath}/delivery-register">Delivery Sign Up &rarr;</a>
                        </div>
                    </div>
                    <div class="d-flex align-items-start gap-3">
                        <span class="vx-icon-badge"><i class="bi bi-megaphone"></i></span>
                        <div>
                            <div class="fw-bold">Community Notices &amp; Events</div>
                            <p class="muted mb-1">Check upcoming haats, village fairs, and community announcements.</p>
                            <a class="text-success fw-semibold text-decoration-none" href="${pageContext.request.contextPath}/ecosystem/community">View Community Board &rarr;</a>
                        </div>
                    </div>
                </div>
            </div>

            <div class="card p-4">
                <h6 class="fw-bold mb-2">Email Relay Status</h6>
                <p class="small muted mb-0">
                    All submitted inquiries are saved directly to the VillageX Admin Platform Activity queue.
                    <c:if test="${not requestScope.smtpConfigured}">
                        External SMTP email forwarding is currently inactive until `VILLAGEX_SMTP_*` environment variables are configured.
                    </c:if>
                </p>
            </div>
        </div>
    </div>
</main>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
</body>
</html>
