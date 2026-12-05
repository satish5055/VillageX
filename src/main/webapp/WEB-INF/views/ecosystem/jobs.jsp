<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width,initial-scale=1">
    <title>Jobs &amp; Skills | VillageX</title>
    <%@ include file="/WEB-INF/jspf/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/jspf/navbar.jspf" %>
<main class="container py-4">
    <div class="vx-page-header mb-4">
        <div class="d-flex flex-wrap justify-content-between align-items-center gap-3">
            <div>
                <span class="badge badge-vx-green mb-2"><i class="bi bi-briefcase me-1"></i>Local Employment</span>
                <h1 class="section-title mb-1">Village Jobs, Skills &amp; Training</h1>
                <p class="muted mb-0">Find local jobs, apprenticeships, and skill development workshops</p>
            </div>
            <div class="d-flex flex-wrap gap-2">
                <a class="btn btn-sm ${requestScope.selectedType == 'ALL' or empty requestScope.selectedType ? 'btn-success' : 'btn-outline-success'}" href="${pageContext.request.contextPath}/ecosystem/jobs">All</a>
                <a class="btn btn-sm ${requestScope.selectedType == 'FULL_TIME' ? 'btn-success' : 'btn-outline-success'}" href="${pageContext.request.contextPath}/ecosystem/jobs?type=FULL_TIME">Full-Time</a>
                <a class="btn btn-sm ${requestScope.selectedType == 'PART_TIME' ? 'btn-success' : 'btn-outline-success'}" href="${pageContext.request.contextPath}/ecosystem/jobs?type=PART_TIME">Part-Time</a>
                <a class="btn btn-sm ${requestScope.selectedType == 'TRAINING' ? 'btn-success' : 'btn-outline-success'}" href="${pageContext.request.contextPath}/ecosystem/jobs?type=TRAINING">Training</a>
            </div>
        </div>
    </div>

    <%@ include file="/WEB-INF/jspf/alerts.jspf" %>

    <div class="row g-3">
        <c:choose>
            <c:when test="${empty requestScope.jobs}">
                <div class="col-12"><div class="card p-5 text-center muted">No jobs or training programs posted right now.</div></div>
            </c:when>
            <c:otherwise>
                <c:forEach var="j" items="${requestScope.jobs}">
                    <div class="col-md-6">
                        <div class="card vx-hover-card p-4 h-100 d-flex flex-column">
                            <div class="d-flex justify-content-between align-items-start mb-2">
                                <div>
                                    <span class="badge badge-vx-green mb-2"><c:out value="${j.jobType}"/></span>
                                    <h5 class="fw-bold mb-0"><c:out value="${j.title}"/></h5>
                                    <small class="muted">
                                        <c:out value="${j.business != null ? j.business.businessName : j.postedBy.fullName}"/>
                                        &middot; Openings: <c:out value="${j.openings}"/>
                                    </small>
                                </div>
                                <c:if test="${not empty j.compensation}">
                                    <strong class="text-success tabular-nums"><c:out value="${j.compensation}"/></strong>
                                </c:if>
                            </div>
                            <p class="small muted mb-3"><c:out value="${j.description}"/></p>

                            <c:choose>
                                <c:when test="${not empty sessionScope.userId}">
                                    <form method="post" action="${pageContext.request.contextPath}/ecosystem/jobs" class="border-top pt-3 mt-auto">
                                        <input type="hidden" name="csrfToken" value="${fn:escapeXml(sessionScope.csrfToken)}">
                                        <input type="hidden" name="jobId" value="${j.jobId}">
                                        <div class="row g-2 mb-2">
                                            <div class="col-md-5"><input class="form-control form-control-sm" name="applicantPhone" placeholder="Mobile *" required maxlength="15"></div>
                                            <div class="col-md-7"><input class="form-control form-control-sm" name="skillsSummary" placeholder="Your skills *" required maxlength="300"></div>
                                        </div>
                                        <div class="mb-2">
                                            <input class="form-control form-control-sm" name="coverNote" placeholder="Short note (optional)" maxlength="1000">
                                        </div>
                                        <button type="submit" class="btn btn-success btn-sm w-100">Apply Now</button>
                                    </form>
                                </c:when>
                                <c:otherwise>
                                    <a href="${pageContext.request.contextPath}/login?next=/ecosystem/jobs" class="btn btn-outline-success btn-sm mt-auto">Login to Apply</a>
                                </c:otherwise>
                            </c:choose>
                        </div>
                    </div>
                </c:forEach>
            </c:otherwise>
        </c:choose>
    </div>
</main>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
</body>
</html>
