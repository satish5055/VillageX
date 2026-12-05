package com.villagex.service;

import com.villagex.dao.BusinessDAO;
import com.villagex.dao.ProductCategoryDAO;
import com.villagex.dao.ProductDAO;
import com.villagex.model.Business;
import com.villagex.model.Product;
import com.villagex.model.ProductCategory;
import com.villagex.model.ProductImage;
import com.villagex.util.ValidationUtil;
import java.math.BigDecimal;
import java.util.List;

/**
 * Manages product CRUD, inventory updates, and approved-vendor enforcement.
 */
public class ProductService {

    private final ProductDAO productDAO;
    private final BusinessDAO businessDAO;
    private final ProductCategoryDAO categoryDAO;

    public ProductService() {
        this(new ProductDAO(), new BusinessDAO(), new ProductCategoryDAO());
    }

    public ProductService(ProductDAO productDAO, BusinessDAO businessDAO, ProductCategoryDAO categoryDAO) {
        this.productDAO = productDAO;
        this.businessDAO = businessDAO;
        this.categoryDAO = categoryDAO;
    }

    public Product createProduct(
            Long vendorUserId,
            String productName,
            String description,
            String categoryName,
            String ecosystemSection,
            BigDecimal price,
            BigDecimal discountPercent,
            int stockQuantity,
            String unitLabel,
            boolean active,
            List<String> imagePaths
    ) {
        Business business = requireApprovedBusiness(vendorUserId);
        Product product = new Product();
        product.setBusiness(business);
        applyValidatedFields(product, productName, description, categoryName, ecosystemSection,
                price, discountPercent, stockQuantity, unitLabel, active);

        if (imagePaths != null) {
            int order = 0;
            for (String path : imagePaths) {
                if (path != null && !path.isBlank()) {
                    ProductImage img = new ProductImage();
                    img.setImagePath(path);
                    img.setPrimaryImage(order == 0);
                    img.setDisplayOrder(order++);
                    product.addImage(img);
                }
            }
        }

        productDAO.save(product);
        return product;
    }

    public Product updateProduct(
            Long vendorUserId,
            boolean isAdmin,
            Long productId,
            String productName,
            String description,
            String categoryName,
            String ecosystemSection,
            BigDecimal price,
            BigDecimal discountPercent,
            int stockQuantity,
            String unitLabel,
            boolean active,
            List<String> newImagePaths
    ) {
        Product product = requireOwnedProduct(vendorUserId, isAdmin, productId);
        if (!isAdmin && !product.getBusiness().isApproved()) {
            throw new IllegalStateException("Only approved vendors can publish or edit products.");
        }

        applyValidatedFields(product, productName, description, categoryName, ecosystemSection,
                price, discountPercent, stockQuantity, unitLabel, active);

        if (newImagePaths != null && !newImagePaths.isEmpty()) {
            int order = product.getImages().size();
            boolean hasPrimary = product.getPrimaryImagePath() != null && !product.getPrimaryImagePath().isBlank();
            for (String path : newImagePaths) {
                if (path != null && !path.isBlank()) {
                    ProductImage img = new ProductImage();
                    img.setImagePath(path);
                    img.setPrimaryImage(!hasPrimary && order == product.getImages().size());
                    img.setDisplayOrder(order++);
                    product.addImage(img);
                    hasPrimary = true;
                }
            }
        }

        return productDAO.update(product);
    }

    public Product updateStock(Long vendorUserId, boolean isAdmin, Long productId, int newStock) {
        if (newStock < 0) {
            throw new IllegalArgumentException("Stock quantity cannot be negative.");
        }
        Product product = requireOwnedProduct(vendorUserId, isAdmin, productId);
        product.setStockQuantity(newStock);
        product.setProductStatus(product.isActive() ? (newStock > 0 ? "ACTIVE" : "OUT_OF_STOCK") : "INACTIVE");
        return productDAO.update(product);
    }

    public void deleteProduct(Long vendorUserId, boolean isAdmin, Long productId) {
        Product product = requireOwnedProduct(vendorUserId, isAdmin, productId);
        productDAO.deleteById(product.getProductId());
    }

    public Product getOwnedProduct(Long vendorUserId, boolean isAdmin, Long productId) {
        return requireOwnedProduct(vendorUserId, isAdmin, productId);
    }

    public List<Product> listVendorProducts(Long vendorUserId) {
        List<Business> businesses = businessDAO.findByOwnerId(vendorUserId);
        if (businesses.isEmpty()) {
            return List.of();
        }
        return productDAO.findByBusinessId(businesses.get(0).getBusinessId());
    }

    public List<ProductCategory> listActiveCategories() {
        categoryDAO.seedDefaultCategoriesIfEmpty();
        return categoryDAO.findActive();
    }

    private Business requireApprovedBusiness(Long vendorUserId) {
        List<Business> businesses = businessDAO.findByOwnerId(vendorUserId);
        if (businesses.isEmpty()) {
            throw new IllegalStateException("No business profile found for this vendor.");
        }
        Business business = businesses.get(0);
        if (!business.isApproved()) {
            throw new IllegalStateException("Only approved vendors can publish products. Current status: " + business.getVerificationStatus());
        }
        return business;
    }

    private Product requireOwnedProduct(Long vendorUserId, boolean isAdmin, Long productId) {
        if (productId == null) {
            throw new IllegalArgumentException("Product ID is required.");
        }
        Product product = productDAO.findById(productId);
        if (product == null) {
            throw new IllegalArgumentException("Product not found.");
        }
        if (!isAdmin && !product.getBusiness().getOwner().getUserId().equals(vendorUserId)) {
            throw new SecurityException("You are not authorized to manage this product.");
        }
        return product;
    }

    private void applyValidatedFields(
            Product product,
            String productName,
            String description,
            String categoryName,
            String ecosystemSection,
            BigDecimal price,
            BigDecimal discountPercent,
            int stockQuantity,
            String unitLabel,
            boolean active
    ) {
        String cleanName = ValidationUtil.requireText(productName, "Product name", 150);
        String cleanDesc = ValidationUtil.optionalText(description, "Product description", 2000);
        String cleanCat = ValidationUtil.requireText(categoryName, "Category", 100);
        String cleanUnit = ValidationUtil.optionalText(unitLabel, "Unit label", 50);
        String cleanEco = (ecosystemSection == null || ecosystemSection.isBlank())
                ? product.getBusiness().getEcosystemCategory()
                : ecosystemSection.trim().toUpperCase();

        if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Price must be greater than zero.");
        }
        BigDecimal safeDiscount = discountPercent == null ? BigDecimal.ZERO : discountPercent;
        if (safeDiscount.compareTo(BigDecimal.ZERO) < 0 || safeDiscount.compareTo(BigDecimal.valueOf(90)) > 0) {
            throw new IllegalArgumentException("Discount must be between 0% and 90%.");
        }
        if (stockQuantity < 0) {
            throw new IllegalArgumentException("Stock quantity cannot be negative.");
        }

        categoryDAO.seedDefaultCategoriesIfEmpty();
        ProductCategory catEntity = categoryDAO.findOrCreate(cleanCat, cleanEco);

        product.setProductName(cleanName);
        product.setDescription(cleanDesc);
        product.setCategory(cleanCat);
        product.setProductCategory(catEntity);
        product.setEcosystemSection(cleanEco);
        product.setPrice(price);
        product.setDiscountPercent(safeDiscount);
        product.setStockQuantity(stockQuantity);
        product.setUnitLabel(cleanUnit != null ? cleanUnit : "1 unit");
        product.setActive(active);
        product.setProductStatus(active ? (stockQuantity > 0 ? "ACTIVE" : "OUT_OF_STOCK") : "INACTIVE");
    }
}
