<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="vxPageType" value="dashboard" scope="request"/>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width,initial-scale=1">
    <title>Categories | VillageX Admin</title>
    <%@ include file="/WEB-INF/jspf/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/jspf/dashboard-header.jspf" %>
<div class="vx-dash-shell">
    <jsp:include page="/WEB-INF/views/admin/sidebar.jspf">
        <jsp:param name="active" value="categories"/>
    </jsp:include>
    <main class="vx-dash-main">
        <div class="container-fluid px-0" style="max-width:1280px;">
            <h3 class="section-title mb-3">Product Categories</h3>
            <%@ include file="/WEB-INF/jspf/alerts.jspf" %>

            <div class="card p-4 mb-4">
                <h5 class="mb-3">Add Category</h5>
                <form method="post" action="${pageContext.request.contextPath}/admin/categories" class="row g-2 align-items-end">
                    <input type="hidden" name="csrfToken" value="${fn:escapeXml(sessionScope.csrfToken)}">
                    <div class="col-md-4">
                        <label class="form-label small">Name *</label>
                        <input class="form-control" name="name" required maxlength="100">
                    </div>
                    <div class="col-md-3">
                        <label class="form-label small">Ecosystem Section</label>
                        <select class="form-select" name="ecosystemSection">
                            <option value="GENERAL">General</option>
                            <option value="AGRICULTURE">Agriculture</option>
                            <option value="DAIRY">Dairy &amp; Livestock</option>
                            <option value="WOMEN_ENTREPRENEUR">Women Entrepreneurs</option>
                        </select>
                    </div>
                    <div class="col-md-3">
                        <label class="form-label small">Description</label>
                        <input class="form-control" name="description" maxlength="500">
                    </div>
                    <div class="col-md-2">
                        <button type="submit" class="btn btn-success w-100">Add</button>
                    </div>
                </form>
            </div>

            <div class="card overflow-hidden">
                <div class="table-responsive">
                    <table class="table align-middle mb-0">
                        <thead class="table-light">
                        <tr>
                            <th>Category</th>
                            <th>Hub</th>
                            <th>Status</th>
                            <th class="text-end">Action</th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="cat" items="${requestScope.categories}">
                            <tr>
                                <td>
                                    <strong><c:out value="${cat.name}"/></strong>
                                    <div class="small muted"><c:out value="${cat.description}"/></div>
                                </td>
                                <td><span class="badge text-bg-light border text-dark"><c:out value="${cat.ecosystemSection}"/></span></td>
                                <td><span class="badge ${cat.active ? 'text-bg-success' : 'text-bg-secondary'}"><c:out value="${cat.active ? 'ACTIVE' : 'INACTIVE'}"/></span></td>
                                <td class="text-end">
                                    <form method="post" action="${pageContext.request.contextPath}/admin/categories">
                                        <input type="hidden" name="csrfToken" value="${fn:escapeXml(sessionScope.csrfToken)}">
                                        <input type="hidden" name="action" value="toggle">
                                        <input type="hidden" name="categoryId" value="${cat.categoryId}">
                                        <button type="submit" class="btn btn-sm btn-outline-secondary">
                                            <c:out value="${cat.active ? 'Deactivate' : 'Activate'}"/>
                                        </button>
                                    </form>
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
