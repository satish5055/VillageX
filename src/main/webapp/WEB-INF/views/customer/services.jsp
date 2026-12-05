<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="vxPageType" value="dashboard" scope="request"/>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width,initial-scale=1">
    <title>My Service Bookings | VillageX</title>
    <%@ include file="/WEB-INF/jspf/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/jspf/dashboard-header.jspf" %>
<div class="vx-dash-shell">
    <jsp:include page="/WEB-INF/views/customer/sidebar.jspf">
        <jsp:param name="active" value="services"/>
    </jsp:include>
    <main class="vx-dash-main">
        <div class="container-fluid px-0" style="max-width:1280px;">
            <div class="d-flex justify-content-between align-items-center mb-3">
                <h3 class="section-title mb-0">My Service Bookings</h3>
                <a class="btn btn-sm btn-success" href="${pageContext.request.contextPath}/ecosystem/services">Book New Service</a>
            </div>
            <c:if test="${param.booked == '1'}"><div class="alert alert-success">Service booking requested!</div></c:if>
            <%@ include file="/WEB-INF/jspf/alerts.jspf" %>
            <c:choose>
                <c:when test="${empty requestScope.bookings}">
                    <div class="card p-5 text-center muted">No service bookings yet.</div>
                </c:when>
                <c:otherwise>
                    <div class="d-flex flex-column gap-3">
                        <c:forEach var="b" items="${requestScope.bookings}">
                            <div class="card p-3">
                                <div class="d-flex justify-content-between align-items-center">
                                    <div>
                                        <strong><c:out value="${b.service.serviceTitle}"/></strong>
                                        <small class="muted d-block">Date: <c:out value="${b.preferredDate}"/> &middot; Provider: <c:out value="${b.service.provider.fullName}"/></small>
                                    </div>
                                    <span class="badge text-bg-success"><c:out value="${b.bookingStatus}"/></span>
                                </div>
                                <c:if test="${b.bookingStatus == 'REQUESTED'}">
                                    <form method="post" action="${pageContext.request.contextPath}/customer/services" class="mt-2">
                                        <input type="hidden" name="csrfToken" value="${fn:escapeXml(sessionScope.csrfToken)}">
                                        <input type="hidden" name="action" value="booking_status">
                                        <input type="hidden" name="bookingId" value="${b.bookingId}">
                                        <input type="hidden" name="bookingStatus" value="CANCELLED">
                                        <button type="submit" class="btn btn-sm btn-outline-danger">Cancel Booking</button>
                                    </form>
                                </c:if>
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
