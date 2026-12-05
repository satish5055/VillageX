<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="vxPageType" value="dashboard" scope="request"/>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width,initial-scale=1">
    <title>Manage Local Services | VillageX</title>
    <%@ include file="/WEB-INF/jspf/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/jspf/dashboard-header.jspf" %>
<div class="vx-dash-shell">
    <jsp:include page="/WEB-INF/views/vendor/sidebar.jspf">
        <jsp:param name="active" value="services"/>
    </jsp:include>
    <main class="vx-dash-main">
        <div class="container-fluid px-0" style="max-width:1280px;">
            <h3 class="section-title mb-3">Local Services &amp; Bookings</h3>
            <%@ include file="/WEB-INF/jspf/alerts.jspf" %>

            <div class="card p-4 mb-4">
                <h5 class="mb-3">Offer a Local Service</h5>
                <form method="post" action="${pageContext.request.contextPath}/vendor/services" class="row g-2">
                    <input type="hidden" name="csrfToken" value="${fn:escapeXml(sessionScope.csrfToken)}">
                    <input type="hidden" name="action" value="create_service">
                    <div class="col-md-5"><input class="form-control" name="serviceTitle" placeholder="Service Title *" required maxlength="150"></div>
                    <div class="col-md-3">
                        <select class="form-select" name="serviceCategory">
                            <option value="ELECTRICIAN">Electrician</option>
                            <option value="PLUMBER">Plumber</option>
                            <option value="MECHANIC">Mechanic</option>
                            <option value="CARPENTER">Carpenter</option>
                            <option value="TAILOR">Tailor</option>
                            <option value="REPAIR">Repair Service</option>
                        </select>
                    </div>
                    <div class="col-md-2"><input class="form-control" type="number" step="0.01" min="0" name="rateAmount" placeholder="Rate &#8377; *" required></div>
                    <div class="col-md-2"><input class="form-control" name="rateUnit" value="PER_VISIT" placeholder="Unit"></div>
                    <div class="col-md-4"><input class="form-control" name="contactPhone" placeholder="Phone *" required></div>
                    <div class="col-md-4"><input class="form-control" name="villageName" placeholder="Village" maxlength="100"></div>
                    <div class="col-md-4"><input class="form-control" name="district" placeholder="District" maxlength="100"></div>
                    <div class="col-12"><textarea class="form-control" name="description" rows="2" placeholder="Service details" maxlength="1000"></textarea></div>
                    <div class="col-12"><button type="submit" class="btn btn-success btn-sm">Publish Service</button></div>
                </form>
            </div>

            <div class="card p-4 mb-4">
                <h5 class="fw-bold mb-3">Published Services</h5>
                <c:choose>
                    <c:when test="${empty requestScope.services}">
                        <p class="muted mb-0">No local services published yet. Use the form above to add an Electrician, Plumber, Mechanic, Carpenter, Tailor, or Repair specialist.</p>
                    </c:when>
                    <c:otherwise>
                        <div class="table-responsive">
                            <table class="table table-sm align-middle mb-0">
                                <thead class="table-light">
                                <tr><th>Title</th><th>Category</th><th>Rate</th><th>Phone</th><th>Status</th></tr>
                                </thead>
                                <tbody>
                                <c:forEach var="sv" items="${requestScope.services}">
                                    <tr>
                                        <td><strong><c:out value="${sv.serviceTitle}"/></strong></td>
                                        <td><span class="badge badge-vx-orange"><c:out value="${sv.serviceCategory}"/></span></td>
                                        <td class="tabular-nums">&#8377;<c:out value="${sv.rateAmount}"/> <small class="muted">(<c:out value="${sv.rateUnit}"/>)</small></td>
                                        <td><c:out value="${sv.contactPhone}"/></td>
                                        <td><span class="badge badge-vx-green">${sv.active ? 'ACTIVE' : 'INACTIVE'}</span></td>
                                    </tr>
                                </c:forEach>
                                </tbody>
                            </table>
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>

            <div class="card p-4">
                <h5 class="fw-bold mb-3">Incoming Service Bookings</h5>
                <c:choose>
                    <c:when test="${empty requestScope.bookings}">
                        <p class="muted mb-0">No service bookings received yet.</p>
                    </c:when>
                    <c:otherwise>
                        <div class="d-flex flex-column gap-2">
                            <c:forEach var="b" items="${requestScope.bookings}">
                                <div class="border rounded p-3 d-flex flex-wrap justify-content-between align-items-center gap-2">
                                    <div>
                                        <strong><c:out value="${b.service.serviceTitle}"/></strong> &mdash; <c:out value="${b.customer.fullName}"/>
                                        <div class="small muted">Date: <c:out value="${b.preferredDate}"/> &middot; Phone: <c:out value="${b.contactPhone}"/></div>
                                        <div class="small"><c:out value="${b.serviceAddress}"/></div>
                                    </div>
                                    <form method="post" action="${pageContext.request.contextPath}/vendor/services" class="d-flex gap-1">
                                        <input type="hidden" name="csrfToken" value="${fn:escapeXml(sessionScope.csrfToken)}">
                                        <input type="hidden" name="action" value="booking_status">
                                        <input type="hidden" name="bookingId" value="${b.bookingId}">
                                        <select name="bookingStatus" class="form-select form-select-sm">
                                            <option value="CONFIRMED" ${b.bookingStatus == 'CONFIRMED' ? 'selected' : ''}>CONFIRMED</option>
                                            <option value="IN_PROGRESS" ${b.bookingStatus == 'IN_PROGRESS' ? 'selected' : ''}>IN_PROGRESS</option>
                                            <option value="COMPLETED" ${b.bookingStatus == 'COMPLETED' ? 'selected' : ''}>COMPLETED</option>
                                            <option value="CANCELLED" ${b.bookingStatus == 'CANCELLED' ? 'selected' : ''}>CANCELLED</option>
                                        </select>
                                        <button type="submit" class="btn btn-sm btn-success">Save</button>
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
