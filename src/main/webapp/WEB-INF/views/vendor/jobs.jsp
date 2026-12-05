<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="vxPageType" value="dashboard" scope="request"/>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width,initial-scale=1">
    <title>Jobs &amp; Applicants | VillageX</title>
    <%@ include file="/WEB-INF/jspf/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/jspf/dashboard-header.jspf" %>
<div class="vx-dash-shell">
    <jsp:include page="/WEB-INF/views/vendor/sidebar.jspf">
        <jsp:param name="active" value="jobs"/>
    </jsp:include>
    <main class="vx-dash-main">
        <div class="container-fluid px-0" style="max-width:1280px;">
            <h3 class="section-title mb-3">Local Jobs &amp; Training</h3>
            <%@ include file="/WEB-INF/jspf/alerts.jspf" %>

            <div class="card p-4 mb-4">
                <h5 class="mb-3">Post a Job or Skill Training</h5>
                <form method="post" action="${pageContext.request.contextPath}/vendor/jobs" class="row g-2">
                    <input type="hidden" name="csrfToken" value="${fn:escapeXml(sessionScope.csrfToken)}">
                    <input type="hidden" name="action" value="create_job">
                    <div class="col-md-5"><input class="form-control" name="title" placeholder="Role / Training Title *" required maxlength="150"></div>
                    <div class="col-md-3">
                        <select class="form-select" name="jobType">
                            <option value="FULL_TIME">Full-Time Job</option>
                            <option value="PART_TIME">Part-Time Job</option>
                            <option value="TRAINING">Skill Training</option>
                        </select>
                    </div>
                    <div class="col-md-2"><input class="form-control" name="compensation" placeholder="Salary / Stipend"></div>
                    <div class="col-md-2"><input class="form-control" type="number" min="1" name="openings" value="1" required></div>
                    <div class="col-md-4"><input class="form-control" name="skillCategory" placeholder="Skill Category"></div>
                    <div class="col-md-4"><input class="form-control" name="villageName" placeholder="Village"></div>
                    <div class="col-md-4"><input class="form-control" name="district" placeholder="District"></div>
                    <div class="col-12"><textarea class="form-control" name="description" rows="2" placeholder="Requirements &amp; details *" required maxlength="1500"></textarea></div>
                    <div class="col-12"><button type="submit" class="btn btn-success btn-sm">Publish Listing</button></div>
                </form>
            </div>

            <div class="card p-4">
                <h5 class="mb-3">Applicants</h5>
                <c:choose>
                    <c:when test="${empty requestScope.applications}">
                        <p class="muted mb-0">No applications received yet.</p>
                    </c:when>
                    <c:otherwise>
                        <div class="d-flex flex-column gap-2">
                            <c:forEach var="ja" items="${requestScope.applications}">
                                <div class="border rounded p-3 d-flex flex-wrap justify-content-between align-items-center gap-2">
                                    <div>
                                        <strong><c:out value="${ja.applicant.fullName}"/></strong> applied for <em><c:out value="${ja.job.title}"/></em>
                                        <div class="small muted">Phone: <c:out value="${ja.applicantPhone}"/> &middot; Skills: <c:out value="${ja.skillsSummary}"/></div>
                                    </div>
                                    <form method="post" action="${pageContext.request.contextPath}/vendor/jobs" class="d-flex gap-1">
                                        <input type="hidden" name="csrfToken" value="${fn:escapeXml(sessionScope.csrfToken)}">
                                        <input type="hidden" name="action" value="app_status">
                                        <input type="hidden" name="applicationId" value="${ja.applicationId}">
                                        <select name="status" class="form-select form-select-sm">
                                            <option value="APPLIED" ${ja.status == 'APPLIED' ? 'selected' : ''}>APPLIED</option>
                                            <option value="SHORTLISTED" ${ja.status == 'SHORTLISTED' ? 'selected' : ''}>SHORTLISTED</option>
                                            <option value="ACCEPTED" ${ja.status == 'ACCEPTED' ? 'selected' : ''}>ACCEPTED</option>
                                            <option value="REJECTED" ${ja.status == 'REJECTED' ? 'selected' : ''}>REJECTED</option>
                                        </select>
                                        <button type="submit" class="btn btn-sm btn-success">Update</button>
                                    </form>
                                </div>
                            </c:forEach>
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </main>
</div>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script src="${pageContext.request.contextPath}/assets/js/app.js"></script>
</body>
</html>
