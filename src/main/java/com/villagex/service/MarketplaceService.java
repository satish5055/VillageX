package com.villagex.service;

import com.villagex.dao.ProductDAO;
import com.villagex.dao.ReviewDAO;
import com.villagex.dao.WishlistDAO;
import com.villagex.model.Product;
import com.villagex.model.Review;
import com.villagex.model.Wishlist;
import com.villagex.util.ValidationUtil;
import java.util.List;

/**
 * Coordinates marketplace browsing, product details, wishlist, and customer reviews.
 */
public class MarketplaceService {

    private final ProductDAO productDAO;
    private final WishlistDAO wishlistDAO;
    private final ReviewDAO reviewDAO;

    public MarketplaceService() {
        this(new ProductDAO(), new WishlistDAO(), new ReviewDAO());
    }

    public MarketplaceService(ProductDAO productDAO, WishlistDAO wishlistDAO, ReviewDAO reviewDAO) {
        this.productDAO = productDAO;
        this.wishlistDAO = wishlistDAO;
        this.reviewDAO = reviewDAO;
    }

    public List<Product> searchProducts(
            String keyword,
            String category,
            String ecosystemSection,
            String villageName,
            String sortBy,
            int page,
            int pageSize
    ) {
        return productDAO.searchMarketplace(keyword, category, ecosystemSection, villageName, sortBy, page, pageSize);
    }

    public long countProducts(String keyword, String category, String ecosystemSection, String villageName) {
        return productDAO.countMarketplace(keyword, category, ecosystemSection, villageName);
    }

    public Product getVisibleProduct(Long productId) {
        Product product = productDAO.findById(productId);
        if (product == null || !product.isActive() || !product.getBusiness().isApproved()) {
            return null;
        }
        return product;
    }

    public List<Product> getRelatedProducts(Product product, int limit) {
        return productDAO.findRelated(product.getProductId(), product.getCategory(), limit);
    }

    public boolean toggleWishlist(Long customerId, Long productId) {
        Product product = getVisibleProduct(productId);
        if (product == null) {
            throw new IllegalArgumentException("Product is unavailable.");
        }
        return wishlistDAO.toggle(customerId, productId);
    }

    public List<Wishlist> getWishlist(Long customerId) {
        return wishlistDAO.findByCustomerId(customerId);
    }

    public boolean isInWishlist(Long customerId, Long productId) {
        return wishlistDAO.exists(customerId, productId);
    }

    public Review submitReview(Long customerId, Long productId, int rating, String comment) {
        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException("Rating must be between 1 and 5 stars.");
        }
        Product product = getVisibleProduct(productId);
        if (product == null) {
            throw new IllegalArgumentException("Cannot review an unavailable product.");
        }
        String cleanComment = ValidationUtil.optionalText(comment, "Review comment", 1000);
        return reviewDAO.saveOrUpdate(customerId, productId, rating, cleanComment);
    }

    public List<Review> getReviews(Long productId) {
        return reviewDAO.findByProductId(productId);
    }

    public Double getAverageRating(Long productId) {
        return reviewDAO.getAverageRating(productId);
    }
}
