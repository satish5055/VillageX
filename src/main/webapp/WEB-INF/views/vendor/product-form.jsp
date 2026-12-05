<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="vxPageType" value="dashboard" scope="request"/>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width,initial-scale=1">
    <title>${requestScope.product != null ? 'Edit Product' : 'Add Product'} | VillageX</title>
    <%@ include file="/WEB-INF/jspf/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/jspf/dashboard-header.jspf" %>
<div class="vx-dash-shell">
    <jsp:include page="/WEB-INF/views/vendor/sidebar.jspf">
        <jsp:param name="active" value="${empty requestScope.editProduct ? 'addProduct' : 'products'}"/>
    </jsp:include>
    <main class="vx-dash-main">
        <div class="container-fluid px-0" style="max-width:960px;">
            <div class="d-flex justify-content-between align-items-center mb-3">
                <h3 class="section-title mb-0"><c:out value="${requestScope.product != null ? 'Edit Product' : 'Add New Product'}"/></h3>
                <a class="btn btn-outline-secondary btn-sm" href="${pageContext.request.contextPath}/vendor/products">Back to Products</a>
            </div>

            <%@ include file="/WEB-INF/jspf/alerts.jspf" %>

            <div class="card p-4">
                <form method="post" action="${pageContext.request.contextPath}/vendor/products" enctype="multipart/form-data">
                    <input type="hidden" name="csrfToken" value="${fn:escapeXml(sessionScope.csrfToken)}">
                    <input type="hidden" name="action" value="save">
                    <c:if test="${requestScope.product != null}">
                        <input type="hidden" name="productId" value="${requestScope.product.productId}">
                    </c:if>

                    <div class="row g-3 mb-3">
                        <div class="col-md-7">
                            <label class="form-label">Product Name *</label>
                            <input class="form-control" name="productName" required maxlength="150"
                                   value="${fn:escapeXml(requestScope.product != null ? requestScope.product.productName : param.productName)}">
                        </div>
                        <div class="col-md-5">
                            <label class="form-label">Category *</label>
                            <input class="form-control" name="category" list="catSuggestions" required maxlength="100"
                                   value="${fn:escapeXml(requestScope.product != null ? requestScope.product.category : param.category)}">
                            <datalist id="catSuggestions">
                                <c:forEach var="cat" items="${requestScope.categories}">
                                    <option value="${fn:escapeXml(cat.name)}">
                                </c:forEach>
                            </datalist>
                        </div>
                    </div>

                    <div class="row g-3 mb-3">
                        <div class="col-md-3">
                            <label class="form-label">Price (&#8377;) *</label>
                            <input class="form-control" type="number" step="0.01" min="0.01" name="price" required
                                   value="${fn:escapeXml(requestScope.product != null ? requestScope.product.price : param.price)}">
                        </div>
                        <div class="col-md-3">
                            <label class="form-label">Discount (%)</label>
                            <input class="form-control" type="number" step="0.01" min="0" max="90" name="discountPercent"
                                   value="${fn:escapeXml(requestScope.product != null ? requestScope.product.discountPercent : (empty param.discountPercent ? '0' : param.discountPercent))}">
                        </div>
                        <div class="col-md-3">
                            <label class="form-label">Available Stock *</label>
                            <input class="form-control" type="number" min="0" name="stockQuantity" required
                                   value="${fn:escapeXml(requestScope.product != null ? requestScope.product.stockQuantity : (empty param.stockQuantity ? '10' : param.stockQuantity))}">
                        </div>
                        <div class="col-md-3">
                            <label class="form-label">Unit Label</label>
                            <input class="form-control" name="unitLabel" maxlength="50" placeholder="e.g. 1 kg, 500 ml"
                                   value="${fn:escapeXml(requestScope.product != null ? requestScope.product.unitLabel : param.unitLabel)}">
                        </div>
                    </div>

                    <div class="row g-3 mb-3">
                        <div class="col-md-6">
                            <label class="form-label">Ecosystem Hub</label>
                            <c:set var="selEco" value="${requestScope.product != null ? requestScope.product.ecosystemSection : requestScope.business.ecosystemCategory}"/>
                            <select class="form-select" name="ecosystemSection">
                                <option value="GENERAL" ${selEco == 'GENERAL' ? 'selected' : ''}>General Marketplace</option>
                                <option value="AGRICULTURE" ${selEco == 'AGRICULTURE' ? 'selected' : ''}>Agriculture Hub</option>
                                <option value="DAIRY" ${selEco == 'DAIRY' ? 'selected' : ''}>Dairy &amp; Livestock</option>
                                <option value="WOMEN_ENTREPRENEUR" ${selEco == 'WOMEN_ENTREPRENEUR' ? 'selected' : ''}>Women Entrepreneurs</option>
                            </select>
                        </div>
                        <div class="col-md-6">
                            <label class="form-label">Product Images (JPG/PNG/WEBP, max 3MB each)</label>
                            <input class="form-control" type="file" name="images" accept=".jpg,.jpeg,.png,.webp" multiple>
                        </div>
                    </div>

                    <div class="mb-3">
                        <label class="form-label">Description</label>
                        <textarea class="form-control" name="description" rows="4" maxlength="2000"><c:out value="${requestScope.product != null ? requestScope.product.description : param.description}"/></textarea>
                    </div>

                    <c:if test="${requestScope.product != null and not empty requestScope.product.images}">
                        <div class="mb-3">
                            <label class="form-label d-block">Current Images</label>
                            <div class="d-flex flex-wrap gap-2">
                                <c:forEach var="img" items="${requestScope.product.images}">
                                    <img src="${pageContext.request.contextPath}/files/${fn:escapeXml(img.imagePath)}"
                                         alt="" class="rounded border" style="width:72px;height:72px;object-fit:cover;">
                                </c:forEach>
                            </div>
                        </div>
                    </c:if>

                    <div class="form-check form-switch mb-4">
                        <input class="form-check-input" type="checkbox" id="prodActive" name="active" value="true"
                               ${requestScope.product == null or requestScope.product.active ? 'checked' : ''}>
                        <label class="form-check-label" for="prodActive">Active and visible in marketplace</label>
                    </div>

                    <button type="submit" class="btn btn-success">
                        <c:out value="${requestScope.product != null ? 'Update Product' : 'Publish Product'}"/>
                    </button>
                </form>
            </div>
        </div>
    </main>
</div>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script src="${pageContext.request.contextPath}/assets/js/app.js"></script>
</body>
</html>
