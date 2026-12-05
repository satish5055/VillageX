<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="vxPageType" value="dashboard" scope="request"/>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width,initial-scale=1">
    <title>Users Management | VillageX Admin</title>
    <%@ include file="/WEB-INF/jspf/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/jspf/dashboard-header.jspf" %>
<div class="vx-dash-shell">
    <jsp:include page="/WEB-INF/views/admin/sidebar.jspf">
        <jsp:param name="active" value="users"/>
    </jsp:include>
    <main class="vx-dash-main">
        <div class="container-fluid px-0" style="max-width:1280px;">
            <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-3">
                <h3 class="section-title mb-0">Users &amp; Customers</h3>
                <div class="btn-group btn-group-sm">
                    <a class="btn ${requestScope.roleFilter == 'ALL' ? 'btn-success' : 'btn-outline-success'}" href="${pageContext.request.contextPath}/admin/users?role=ALL">All</a>
                    <a class="btn ${requestScope.roleFilter == 'CUSTOMER' ? 'btn-success' : 'btn-outline-success'}" href="${pageContext.request.contextPath}/admin/users?role=CUSTOMER">Customers</a>
                    <a class="btn ${requestScope.roleFilter == 'VENDOR' ? 'btn-success' : 'btn-outline-success'}" href="${pageContext.request.contextPath}/admin/users?role=VENDOR">Vendors</a>
                    <a class="btn ${requestScope.roleFilter == 'DELIVERY_PARTNER' ? 'btn-success' : 'btn-outline-success'}" href="${pageContext.request.contextPath}/admin/users?role=DELIVERY_PARTNER">Delivery</a>
                    <a class="btn ${requestScope.roleFilter == 'ADMIN' ? 'btn-success' : 'btn-outline-success'}" href="${pageContext.request.contextPath}/admin/users?role=ADMIN">Admins</a>
                </div>
            </div>

            <%@ include file="/WEB-INF/jspf/alerts.jspf" %>

            <div class="card overflow-hidden">
                <div class="table-responsive">
                    <table class="table table-hover align-middle mb-0">
                        <thead class="table-light">
                        <tr>
                            <th>Name</th>
                            <th>Email / Mobile</th>
                            <th>Role</th>
                            <th>Status</th>
                            <th class="text-end">Action</th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="u" items="${requestScope.users}">
                            <tr>
                                <td>
                                    <div class="fw-semibold"><c:out value="${u.fullName}"/></div>
                                    <c:if test="${u.village != null}">
                                        <small class="muted"><c:out value="${u.village.villageName}"/></small>
                                    </c:if>
                                </td>
                                <td>
                                    <div><c:out value="${u.email}"/></div>
                                    <small class="muted"><c:out value="${empty u.mobileNumber ? '-' : u.mobileNumber}"/></small>
                                </td>
                                <td><span class="badge text-bg-light border text-dark"><c:out value="${u.role}"/></span></td>
                                <td>
                                    <span class="badge ${u.status == 'ACTIVE' ? 'text-bg-success' : 'text-bg-danger'}">
                                        <c:out value="${u.status}"/>
                                    </span>
                                </td>
                                <td class="text-end">
                                    <c:if test="${u.userId != sessionScope.userId}">
                                        <form method="post" action="${pageContext.request.contextPath}/admin/users" class="d-inline">
                                            <input type="hidden" name="csrfToken" value="${fn:escapeXml(sessionScope.csrfToken)}">
                                            <input type="hidden" name="userId" value="${u.userId}">
                                            <c:choose>
                                                <c:when test="${u.status == 'ACTIVE'}">
                                                    <input type="hidden" name="status" value="SUSPENDED">
                                                    <button type="submit" class="btn btn-sm btn-outline-danger" data-confirm="Suspend this account?">Suspend</button>
                                                </c:when>
                                                <c:otherwise>
                                                    <input type="hidden" name="status" value="ACTIVE">
                                                    <button type="submit" class="btn btn-sm btn-outline-success">Activate</button>
                                                </c:otherwise>
                                            </c:choose>
                                        </form>
                                    </c:if>
                                </td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
    </main>
</div>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script src="${pageContext.request.contextPath}/assets/js/app.js"></script>
</body>
</html>
