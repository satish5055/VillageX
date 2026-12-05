<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="vxPageType" value="dashboard" scope="request"/>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width,initial-scale=1">
    <title>Payment History | VillageX</title>
    <%@ include file="/WEB-INF/jspf/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/jspf/dashboard-header.jspf" %>
<div class="vx-dash-shell">
    <jsp:include page="/WEB-INF/views/customer/sidebar.jspf">
        <jsp:param name="active" value="payments"/>
    </jsp:include>
    <main class="vx-dash-main">
        <div class="container-fluid px-0" style="max-width:1280px;">
            <h3 class="section-title mb-3">Payment History</h3>
            <c:if test="${param.paid == '1'}">
                <div class="alert alert-success">Payment verified and recorded successfully!</div>
            </c:if>
            <c:choose>
                <c:when test="${empty requestScope.payments}">
                    <div class="card p-5 text-center muted">No online or recorded payment transactions yet.</div>
                </c:when>
                <c:otherwise>
                    <div class="card overflow-hidden">
                        <div class="table-responsive">
                            <table class="table align-middle mb-0">
                                <thead class="table-light">
                                <tr>
                                    <th>Transaction ID</th>
                                    <th>Order #</th>
                                    <th>Method</th>
                                    <th>Amount</th>
                                    <th>Status</th>
                                    <th>Refund</th>
                                </tr>
                                </thead>
                                <tbody>
                                <c:forEach var="pm" items="${requestScope.payments}">
                                    <tr>
                                        <td><code><c:out value="${pm.transactionId}"/></code></td>
                                        <td><c:out value="${pm.order.orderNumber}"/></td>
                                        <td><c:out value="${pm.paymentMethod}"/></td>
                                        <td>&#8377;<c:out value="${pm.amount}"/></td>
                                        <td><span class="badge text-bg-success"><c:out value="${pm.paymentStatus}"/></span></td>
                                        <td>
                                            <c:if test="${pm.refundAmount > 0}">
                                                &#8377;<c:out value="${pm.refundAmount}"/> (<c:out value="${pm.refundReference}"/>)
                                            </c:if>
                                        </td>
                                    </tr>
                                </c:forEach>
                                </tbody>
                            </table>
                        </div>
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
