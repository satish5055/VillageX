package com.villagex.dao;

import com.villagex.model.Product;
import com.villagex.model.Review;
import com.villagex.model.User;
import com.villagex.util.HibernateUtil;
import org.hibernate.Session;
import java.util.List;

/**
 * Data access object for Product Reviews & Ratings.
 */
public class ReviewDAO {

    public List<Review> findByProductId(Long productId) {
        if (productId == null) {
            return List.of();
        }
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "select r from Review r join fetch r.customer "
                            + "where r.product.productId = :pid order by r.reviewId desc",
                    Review.class
            ).setParameter("pid", productId).list();
        }
    }

    public List<Review> findByBusinessId(Long businessId, int limit) {
        if (businessId == null) {
            return List.of();
        }
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "select r from Review r join fetch r.customer join fetch r.product p "
                            + "where p.business.businessId = :bid order by r.reviewId desc",
                    Review.class
            ).setParameter("bid", businessId).setMaxResults(Math.max(1, limit)).list();
        }
    }

    public Double getAverageRating(Long productId) {
        if (productId == null) {
            return 0.0;
        }
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Double avg = session.createQuery(
                    "select avg(r.rating) from Review r where r.product.productId = :pid",
                    Double.class
            ).setParameter("pid", productId).uniqueResult();
            return avg == null ? 0.0 : avg;
        }
    }

    public Review saveOrUpdate(Long customerId, Long productId, int rating, String comment) {
        return HibernateUtil.inTransaction(session -> {
            List<Review> existing = session.createQuery(
                    "from Review r where r.customer.userId = :cid and r.product.productId = :pid",
                    Review.class
            ).setParameter("cid", customerId).setParameter("pid", productId).list();

            Review review;
            if (!existing.isEmpty()) {
                review = existing.get(0);
            } else {
                User customer = session.get(User.class, customerId);
                Product product = session.get(Product.class, productId);
                if (customer == null || product == null) {
                    throw new IllegalArgumentException("Customer or product not found.");
                }
                review = new Review();
                review.setCustomer(customer);
                review.setProduct(product);
            }
            review.setRating(rating);
            review.setComment(comment);

            if (review.getReviewId() == null) {
                session.persist(review);
                return review;
            }
            return session.merge(review);
        });
    }
}
