<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width,initial-scale=1">
    <title>Village Community | VillageX</title>
    <%@ include file="/WEB-INF/jspf/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/jspf/navbar.jspf" %>
<main class="container py-4">
    <div class="vx-page-header mb-4">
        <div class="d-flex flex-wrap justify-content-between align-items-center gap-3">
            <div>
                <span class="badge badge-vx-green mb-2"><i class="bi bi-megaphone me-1"></i>Village Notice Board</span>
                <h1 class="section-title mb-1">Village Community &amp; Events</h1>
                <p class="muted mb-0">Village announcements, upcoming local fairs, haats, and community updates</p>
            </div>
            <div class="d-flex flex-wrap gap-2">
                <a class="btn btn-sm ${requestScope.selectedType == 'ALL' or empty requestScope.selectedType ? 'btn-success' : 'btn-outline-success'}" href="${pageContext.request.contextPath}/ecosystem/community">All</a>
                <a class="btn btn-sm ${requestScope.selectedType == 'ANNOUNCEMENT' ? 'btn-success' : 'btn-outline-success'}" href="${pageContext.request.contextPath}/ecosystem/community?type=ANNOUNCEMENT">Announcements</a>
                <a class="btn btn-sm ${requestScope.selectedType == 'EVENT' ? 'btn-success' : 'btn-outline-success'}" href="${pageContext.request.contextPath}/ecosystem/community?type=EVENT">Events</a>
                <a class="btn btn-sm btn-outline-success" href="${pageContext.request.contextPath}/ecosystem/directory">Business Directory</a>
            </div>
        </div>
    </div>

    <%@ include file="/WEB-INF/jspf/alerts.jspf" %>

    <c:if test="${sessionScope.role == 'ADMIN' or sessionScope.role == 'VENDOR'}">
        <div class="card p-4 mb-4">
            <h5 class="fw-bold mb-3">Publish Announcement or Local Event</h5>
            <form method="post" action="${pageContext.request.contextPath}/ecosystem/community" class="row g-2">
                <input type="hidden" name="csrfToken" value="${fn:escapeXml(sessionScope.csrfToken)}">
                <div class="col-md-3">
                    <select class="form-select" name="postType">
                        <option value="ANNOUNCEMENT">Announcement</option>
                        <option value="EVENT">Local Event</option>
                    </select>
                </div>
                <div class="col-md-5"><input class="form-control" name="title" placeholder="Title *" required maxlength="150"></div>
                <div class="col-md-4"><input type="date" class="form-control" name="eventDate"></div>
                <div class="col-md-4"><input class="form-control" name="villageName" placeholder="Village" maxlength="100"></div>
                <div class="col-md-4"><input class="form-control" name="location" placeholder="Venue / Landmark" maxlength="200"></div>
                <div class="col-md-4"><input class="form-control" name="district" placeholder="District" maxlength="100"></div>
                <div class="col-12"><textarea class="form-control" name="content" rows="2" placeholder="Details *" required maxlength="2000"></textarea></div>
                <div class="col-12"><button type="submit" class="btn btn-success btn-sm">Publish Post</button></div>
            </form>
        </div>
    </c:if>

    <div class="row g-3">
        <c:choose>
            <c:when test="${empty requestScope.posts}">
                <div class="col-12"><div class="card p-5 text-center muted">No announcements or events published yet.</div></div>
            </c:when>
            <c:otherwise>
                <c:forEach var="cp" items="${requestScope.posts}">
                    <div class="col-md-6">
                        <div class="card vx-hover-card p-4 h-100 d-flex flex-column">
                            <div class="d-flex justify-content-between align-items-center mb-2">
                                <span class="badge ${cp.postType == 'EVENT' ? 'badge-vx-orange' : 'badge-vx-green'}">
                                    <c:out value="${cp.postType}"/>
                                </span>
                                <c:if test="${cp.eventDate != null}">
                                    <small class="text-success fw-semibold tabular-nums"><c:out value="${cp.eventDate}"/></small>
                                </c:if>
                            </div>
                            <h5 class="fw-bold"><c:out value="${cp.title}"/></h5>
                            <p class="small muted mb-3"><c:out value="${cp.content}"/></p>
                            <div class="small muted mt-auto pt-2 border-top">
                                Posted by <c:out value="${cp.author.fullName}"/>
                                <c:if test="${not empty cp.location}"> &middot; <c:out value="${cp.location}"/></c:if>
                            </div>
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
