<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="vxPageType" value="dashboard" scope="request"/>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width,initial-scale=1">
    <title>Villages | VillageX Admin</title>
    <%@ include file="/WEB-INF/jspf/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/jspf/dashboard-header.jspf" %>
<div class="vx-dash-shell">
    <jsp:include page="/WEB-INF/views/admin/sidebar.jspf">
        <jsp:param name="active" value="villages"/>
    </jsp:include>
    <main class="vx-dash-main">
        <div class="container-fluid px-0" style="max-width:1280px;">
            <h3 class="section-title mb-3">Registered Villages</h3>
            <%@ include file="/WEB-INF/jspf/alerts.jspf" %>

            <div class="card p-4 mb-4">
                <h5 class="mb-3">Add Village to Ecosystem</h5>
                <form method="post" action="${pageContext.request.contextPath}/admin/villages" class="row g-2 align-items-end">
                    <input type="hidden" name="csrfToken" value="${fn:escapeXml(sessionScope.csrfToken)}">
                    <div class="col-md-3"><label class="form-label small">Village *</label><input class="form-control" name="villageName" required maxlength="100"></div>
                    <div class="col-md-3"><label class="form-label small">District *</label><input class="form-control" name="district" required maxlength="100"></div>
                    <div class="col-md-3"><label class="form-label small">State *</label><input class="form-control" name="state" required maxlength="100"></div>
                    <div class="col-md-2"><label class="form-label small">Pincode</label><input class="form-control" name="pincode" maxlength="10"></div>
                    <div class="col-md-1"><button type="submit" class="btn btn-success w-100">Add</button></div>
                </form>
            </div>

            <div class="card overflow-hidden">
                <div class="table-responsive">
                    <table class="table align-middle mb-0">
                        <thead class="table-light">
                        <tr>
                            <th>Village</th>
                            <th>District</th>
                            <th>State</th>
                            <th>Pincode</th>
                            <th>Status</th>
                            <th class="text-end">Action</th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="v" items="${requestScope.villages}">
                            <tr>
                                <td><strong><c:out value="${v.villageName}"/></strong></td>
                                <td><c:out value="${v.district}"/></td>
                                <td><c:out value="${v.state}"/></td>
                                <td><c:out value="${v.pincode}"/></td>
                                <td><span class="badge ${v.active ? 'text-bg-success' : 'text-bg-secondary'}"><c:out value="${v.active ? 'ACTIVE' : 'INACTIVE'}"/></span></td>
                                <td class="text-end">
                                    <form method="post" action="${pageContext.request.contextPath}/admin/villages">
                                        <input type="hidden" name="csrfToken" value="${fn:escapeXml(sessionScope.csrfToken)}">
                                        <input type="hidden" name="action" value="toggle">
                                        <input type="hidden" name="villageId" value="${v.villageId}">
                                        <button type="submit" class="btn btn-sm btn-outline-secondary">Toggle</button>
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
