<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="vxPageType" value="dashboard" scope="request"/>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width,initial-scale=1">
    <title>Vendor Approvals | VillageX Admin</title>
    <%@ include file="/WEB-INF/jspf/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/jspf/dashboard-header.jspf" %>
<div class="vx-dash-shell">
    <jsp:include page="/WEB-INF/views/admin/sidebar.jspf">
        <jsp:param name="active" value="vendors"/>
        <jsp:param name="statusFilter" value="${requestScope.statusFilter}"/>
    </jsp:include>
    <main class="vx-dash-main">
        <div class="container-fluid px-0" style="max-width:1280px;">
            <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-3">
                <h3 class="section-title mb-0">Vendor Verification Queue</h3>
                <div class="btn-group btn-group-sm">
                    <a class="btn ${requestScope.statusFilter == 'ALL' ? 'btn-success' : 'btn-outline-success'}" href="${pageContext.request.contextPath}/admin/vendors?status=ALL">All</a>
                    <a class="btn ${requestScope.statusFilter == 'PENDING' ? 'btn-success' : 'btn-outline-success'}" href="${pageContext.request.contextPath}/admin/vendors?status=PENDING">Pending</a>
                    <a class="btn ${requestScope.statusFilter == 'APPROVED' ? 'btn-success' : 'btn-outline-success'}" href="${pageContext.request.contextPath}/admin/vendors?status=APPROVED">Approved</a>
                    <a class="btn ${requestScope.statusFilter == 'REJECTED' ? 'btn-success' : 'btn-outline-success'}" href="${pageContext.request.contextPath}/admin/vendors?status=REJECTED">Rejected</a>
                </div>
            </div>

            <%@ include file="/WEB-INF/jspf/alerts.jspf" %>

            <c:choose>
                <c:when test="${empty requestScope.businesses}">
                    <div class="card p-4 text-center muted">No vendor businesses found for this filter.</div>
                </c:when>
                <c:otherwise>
                    <div class="d-flex flex-column gap-3">
                        <c:forEach var="b" items="${requestScope.businesses}">
                            <div class="card p-4">
                                <div class="d-flex flex-wrap justify-content-between align-items-start gap-2">
                                    <div>
                                        <h5 class="mb-1"><c:out value="${b.businessName}"/></h5>
                                        <div class="small muted">
                                            Owner: <strong><c:out value="${b.owner.fullName}"/></strong> (<c:out value="${b.owner.email}"/>)
                                            <c:if test="${not empty b.contactPhone}"> &middot; Phone: <c:out value="${b.contactPhone}"/></c:if>
                                        </div>
                                        <div class="small muted">
                                            Category: <c:out value="${b.businessType}"/> &middot; Section: <c:out value="${b.ecosystemCategory}"/>
                                            <c:if test="${b.village != null}"> &middot; Village: <c:out value="${b.village.villageName}"/></c:if>
                                            <c:if test="${not empty b.district}">, <c:out value="${b.district}"/></c:if>
                                            <c:if test="${not empty b.state}">, <c:out value="${b.state}"/></c:if>
                                        </div>
                                        <c:if test="${not empty b.businessAddress}">
                                            <div class="small mt-1">Address: <c:out value="${b.businessAddress}"/></div>
                                        </c:if>
                                        <c:if test="${not empty b.description}">
                                            <p class="small text-secondary mt-2 mb-0"><c:out value="${b.description}"/></p>
                                        </c:if>
                                    </div>
                                    <div class="text-end">
                                        <c:choose>
                                            <c:when test="${b.verificationStatus == 'APPROVED'}">
                                                <span class="badge text-bg-success">APPROVED</span>
                                            </c:when>
                                            <c:when test="${b.verificationStatus == 'REJECTED'}">
                                                <span class="badge text-bg-danger">REJECTED</span>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="badge text-bg-warning">PENDING</span>
                                            </c:otherwise>
                                        </c:choose>
                                        <c:if test="${not empty b.documentPath}">
                                            <div class="mt-2">
                                                <a class="btn btn-sm btn-outline-secondary" target="_blank"
                                                   href="${pageContext.request.contextPath}/files/${fn:escapeXml(b.documentPath)}">
                                                    <i class="bi bi-file-earmark-check me-1"></i>Document
                                                </a>
                                            </div>
                                        </c:if>
                                    </div>
                                </div>

                                <c:if test="${not empty b.rejectionReason}">
                                    <div class="alert alert-light border mt-3 mb-0 py-2 small">
                                        <strong>Remarks:</strong> <c:out value="${b.rejectionReason}"/>
                                    </div>
                                </c:if>

                                <form method="post" action="${pageContext.request.contextPath}/admin/vendors" class="mt-3 pt-3 border-top">
                                    <input type="hidden" name="csrfToken" value="${fn:escapeXml(sessionScope.csrfToken)}">
                                    <input type="hidden" name="businessId" value="${b.businessId}">
                                    <div class="row g-2 align-items-center">
                                        <div class="col-md-7">
                                            <input class="form-control form-control-sm" name="remarks" maxlength="500"
                                                   placeholder="Approval note or rejection reason (required for rejection)">
                                        </div>
                                        <div class="col-md-5 d-flex gap-2 justify-content-md-end">
                                            <button type="submit" name="action" value="approve" class="btn btn-success btn-sm">
                                                <i class="bi bi-check-lg me-1"></i>Approve
                                            </button>
                                            <button type="submit" name="action" value="reject" class="btn btn-outline-danger btn-sm">
                                                <i class="bi bi-x-lg me-1"></i>Reject
                                            </button>
                                        </div>
                                    </div>
                                </form>
                            </div>
                        </c:forEach>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>
    </main>
</div>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script src="${pageContext.request.contextPath}/assets/js/app.js"></script>
</body>
</html>
