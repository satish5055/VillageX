<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width,initial-scale=1">
    <title><c:out value="${requestScope.product.productName}"/> | VillageX</title>
    <%@ include file="/WEB-INF/jspf/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/jspf/navbar.jspf" %>
<main class="container py-4">
    <nav aria-label="breadcrumb" class="mb-3">
        <ol class="breadcrumb small">
            <li class="breadcrumb-item"><a class="text-success text-decoration-none" href="${pageContext.request.contextPath}/home">Home</a></li>
            <li class="breadcrumb-item"><a class="text-success text-decoration-none" href="${pageContext.request.contextPath}/products">Marketplace</a></li>
            <li class="breadcrumb-item active"><c:out value="${requestScope.product.productName}"/></li>
        </ol>
    </nav>

    <c:if test="${param.reviewed == '1'}">
        <div class="alert alert-success">Thank you! Your review has been saved.</div>
    </c:if>
    <c:if test="${param.reviewError == '1'}">
        <div class="alert alert-danger">Please select a valid rating between 1 and 5 stars.</div>
    </c:if>

    <div class="row g-4">
        <div class="col-md-5">
            <div class="card overflow-hidden">
                <c:choose>
                    <c:when test="${not empty requestScope.product.primaryImagePath}">
                        <img src="${pageContext.request.contextPath}/files/${fn:escapeXml(requestScope.product.primaryImagePath)}"
                             alt="${fn:escapeXml(requestScope.product.productName)}"
                             style="width:100%;max-height:400px;object-fit:cover;">
                    </c:when>
                    <c:otherwise>
                        <div class="bg-light d-flex align-items-center justify-content-center text-success" style="height:360px;">
                            <i class="bi bi-box-seam display-1"></i>
                        </div>
                    </c:otherwise>
                </c:choose>
                <c:if test="${fn:length(requestScope.product.images) > 1}">
                    <div class="p-3 d-flex flex-wrap gap-2 border-top bg-light">
                        <c:forEach var="img" items="${requestScope.product.images}">
                            <img src="${pageContext.request.contextPath}/files/${fn:escapeXml(img.imagePath)}"
                                 alt="" class="rounded border" style="width:68px;height:68px;object-fit:cover;">
                        </c:forEach>
                    </div>
                </c:if>
            </div>
        </div>

        <div class="col-md-7">
            <div class="card p-4 h-100">
                <div class="d-flex flex-wrap gap-2 mb-2">
                    <span class="badge badge-vx-green"><c:out value="${requestScope.product.category}"/></span>
                    <span class="badge badge-vx-orange"><c:out value="${requestScope.product.ecosystemSection}"/></span>
                </div>
                <h2 class="section-title mb-2"><c:out value="${requestScope.product.productName}"/></h2>
                <div class="muted small mb-3 d-flex flex-wrap align-items-center gap-2">
                    <span><i class="bi bi-shop me-1 text-success"></i><strong><c:out value="${requestScope.product.business.businessName}"/></strong></span>
                    <c:if test="${requestScope.product.business.village != null}">
                        <span>&middot; <i class="bi bi-geo-alt me-1"></i><c:out value="${requestScope.product.business.village.villageName}"/></span>
                    </c:if>
                    <span>&middot; <i class="bi bi-star-fill text-warning me-1"></i><strong><fmt:formatNumber value="${requestScope.avgRating}" maxFractionDigits="1"/> / 5</strong> (<c:out value="${fn:length(requestScope.reviews)}"/> reviews)</span>
                </div>

                <div class="p-3 rounded-3 bg-light mb-3 d-flex flex-wrap align-items-baseline gap-3">
                    <span class="display-6 fw-bold text-success">&#8377;<c:out value="${requestScope.product.effectivePrice}"/></span>
                    <c:if test="${requestScope.product.discountPercent > 0}">
                        <span class="text-decoration-line-through muted fs-5">&#8377;<c:out value="${requestScope.product.price}"/></span>
                        <span class="badge badge-vx-orange"><c:out value="${requestScope.product.discountPercent}"/>% OFF</span>
                    </c:if>
                    <span class="muted ms-auto">Unit: <c:out value="${requestScope.product.unitLabel}"/></span>
                </div>

                <p class="mb-3"><c:out value="${empty requestScope.product.description ? 'Fresh local product from a verified VillageX vendor.' : requestScope.product.description}"/></p>

                <div class="mb-4">
                    <c:choose>
                        <c:when test="${requestScope.product.stockQuantity > 0}">
                            <span class="badge badge-vx-green px-3 py-2"><i class="bi bi-check2-circle me-1"></i>In Stock (<c:out value="${requestScope.product.stockQuantity}"/> available)</span>
                        </c:when>
                        <c:otherwise>
                            <span class="badge text-bg-danger px-3 py-2">Currently Out of Stock</span>
                        </c:otherwise>
                    </c:choose>
                </div>

                <div class="d-flex flex-wrap gap-2 mt-auto pt-3 border-top">
                    <c:choose>
                        <c:when test="${not empty sessionScope.userId and (sessionScope.role == 'CUSTOMER' or sessionScope.role == 'ADMIN')}">
                            <c:if test="${requestScope.product.stockQuantity > 0}">
                                <form method="post" action="${pageContext.request.contextPath}/customer/cart" class="d-flex gap-2">
                                    <input type="hidden" name="csrfToken" value="${fn:escapeXml(sessionScope.csrfToken)}">
                                    <input type="hidden" name="action" value="add">
                                    <input type="hidden" name="productId" value="${requestScope.product.productId}">
                                    <input type="number" name="quantity" value="1" min="1" max="${requestScope.product.stockQuantity}"
                                           class="form-control" style="width:85px">
                                    <button type="submit" class="btn btn-success px-4">
                                        <i class="bi bi-cart-plus me-1"></i>Add to Cart
                                    </button>
                                </form>
                            </c:if>
                            <form method="post" action="${pageContext.request.contextPath}/customer/wishlist">
                                <input type="hidden" name="csrfToken" value="${fn:escapeXml(sessionScope.csrfToken)}">
                                <input type="hidden" name="productId" value="${requestScope.product.productId}">
                                <input type="hidden" name="redirect" value="/product?id=${requestScope.product.productId}">
                                <button type="submit" class="btn ${requestScope.inWishlist ? 'btn-danger' : 'btn-outline-danger'}">
                                    <i class="bi ${requestScope.inWishlist ? 'bi-heart-fill' : 'bi-heart'} me-1"></i>
                                    <c:out value="${requestScope.inWishlist ? 'Wishlisted' : 'Wishlist'}"/>
                                </button>
                            </form>
                        </c:when>
                        <c:when test="${not empty sessionScope.userId}">
                            <span class="small muted">Ordering &amp; wishlist require a Customer account. <a class="text-success fw-semibold" href="${pageContext.request.contextPath}/products">Back to Marketplace</a></span>
                        </c:when>
                        <c:otherwise>
                            <a href="${pageContext.request.contextPath}/login?next=/product?id=${requestScope.product.productId}" class="btn btn-success px-4">
                                Login to Order or Wishlist
                            </a>
                        </c:otherwise>
                    </c:choose>
                </div>
            </div>
        </div>
    </div>

    <div class="row g-4 mt-3">
        <div class="col-lg-6">
            <div class="card p-4 h-100">
                <h4 class="mb-3">Customer Reviews</h4>
                <c:if test="${not empty sessionScope.userId}">
                    <form method="post" action="${pageContext.request.contextPath}/customer/reviews" class="mb-4 pb-3 border-bottom">
                        <input type="hidden" name="csrfToken" value="${fn:escapeXml(sessionScope.csrfToken)}">
                        <input type="hidden" name="productId" value="${requestScope.product.productId}">
                        <div class="row g-2 mb-2">
                            <div class="col-sm-5">
                                <label class="form-label small fw-semibold">Your Rating</label>
                                <select class="form-select form-select-sm" name="rating" required>
                                    <option value="5">5 - Excellent</option>
                                    <option value="4">4 - Good</option>
                                    <option value="3">3 - Average</option>
                                    <option value="2">2 - Fair</option>
                                    <option value="1">1 - Poor</option>
                                </select>
                            </div>
                        </div>
                        <div class="mb-2">
                            <textarea class="form-control form-control-sm" name="comment" rows="2" maxlength="1000"
                                      placeholder="Share your experience with this product (optional)"></textarea>
                        </div>
                        <button type="submit" class="btn btn-outline-success btn-sm">Submit Review</button>
                    </form>
                </c:if>

                <c:choose>
                    <c:when test="${empty requestScope.reviews}">
                        <p class="muted mb-0">No reviews yet. Be the first to review this local product.</p>
                    </c:when>
                    <c:otherwise>
                        <div class="d-flex flex-column gap-3">
                            <c:forEach var="r" items="${requestScope.reviews}">
                                <div class="border-bottom pb-2">
                                    <div class="d-flex justify-content-between align-items-center">
                                        <strong><c:out value="${r.customer.fullName}"/></strong>
                                        <span class="badge badge-vx-orange"><i class="bi bi-star-fill me-1"></i><c:out value="${r.rating}"/> / 5</span>
                                    </div>
                                    <c:if test="${not empty r.comment}">
                                        <p class="mb-0 small mt-1"><c:out value="${r.comment}"/></p>
                                    </c:if>
                                </div>
                            </c:forEach>
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>

        <div class="col-lg-6">
            <div class="card p-4 h-100">
                <h4 class="mb-3">Related Products</h4>
                <c:choose>
                    <c:when test="${empty requestScope.relatedProducts}">
                        <p class="muted mb-0">No related products available right now.</p>
                    </c:when>
                    <c:otherwise>
                        <div class="row g-3">
                            <c:forEach var="rp" items="${requestScope.relatedProducts}">
                                <div class="col-sm-6">
                                    <c:set var="cardProduct" value="${rp}" scope="request"/>
                                    <jsp:include page="/WEB-INF/jspf/product-card.jspf"/>
                                </div>
                            </c:forEach>
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </div>
</main>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
</body>
</html>
