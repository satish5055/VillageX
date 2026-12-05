<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="vxPageType" value="dashboard" scope="request"/>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width,initial-scale=1">
    <title>My Wishlist | VillageX</title>
    <%@ include file="/WEB-INF/jspf/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/jspf/dashboard-header.jspf" %>
<div class="vx-dash-shell">
    <jsp:include page="/WEB-INF/views/customer/sidebar.jspf">
        <jsp:param name="active" value="wishlist"/>
    </jsp:include>
    <main class="vx-dash-main">
        <div class="container-fluid px-0" style="max-width:1280px;">
            <h3 class="section-title mb-3">My Wishlist</h3>
            <%@ include file="/WEB-INF/jspf/alerts.jspf" %>
            <c:choose>
                <c:when test="${empty requestScope.wishlistItems}">
                    <div class="card p-5 text-center">
                        <p class="muted mb-3">Your wishlist is empty.</p>
                        <a class="btn btn-success align-self-center" href="${pageContext.request.contextPath}/products">Browse Marketplace</a>
                    </div>
                </c:when>
                <c:otherwise>
                    <div class="row g-3">
                        <c:forEach var="w" items="${requestScope.wishlistItems}">
                            <div class="col-md-6">
                                <div class="card p-3 h-100">
                                    <div class="d-flex justify-content-between align-items-start">
                                        <div>
                                            <h6 class="fw-bold mb-1">
                                                <a class="text-decoration-none text-dark" href="${pageContext.request.contextPath}/product?id=${w.product.productId}">
                                                    <c:out value="${w.product.productName}"/>
                                                </a>
                                            </h6>
                                            <small class="muted"><c:out value="${w.product.business.businessName}"/></small>
                                        </div>
                                        <strong class="text-success">&#8377;<c:out value="${w.product.effectivePrice}"/></strong>
                                    </div>
                                    <div class="d-flex gap-2 mt-3">
                                        <a href="${pageContext.request.contextPath}/product?id=${w.product.productId}" class="btn btn-sm btn-outline-success">View</a>
                                        <form method="post" action="${pageContext.request.contextPath}/customer/wishlist">
                                            <input type="hidden" name="csrfToken" value="${fn:escapeXml(sessionScope.csrfToken)}">
                                            <input type="hidden" name="productId" value="${w.product.productId}">
                                            <button type="submit" class="btn btn-sm btn-outline-danger">Remove</button>
                                        </form>
                                    </div>
                                </div>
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
