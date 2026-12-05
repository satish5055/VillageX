package com.villagex.dao;

import com.villagex.model.Product;
import com.villagex.model.User;
import com.villagex.model.Wishlist;
import com.villagex.util.HibernateUtil;
import org.hibernate.Session;
import java.util.List;

/**
 * Data access object for customer Wishlist items.
 */
public class WishlistDAO {

    public List<Wishlist> findByCustomerId(Long customerId) {
        if (customerId == null) {
            return List.of();
        }
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "select w from Wishlist w "
                            + "join fetch w.product p "
                            + "join fetch p.business b "
                            + "where w.customer.userId = :cid "
                            + "order by w.wishlistId desc",
                    Wishlist.class
            ).setParameter("cid", customerId).list();
        }
    }

    public boolean exists(Long customerId, Long productId) {
        if (customerId == null || productId == null) {
            return false;
        }
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Long c = session.createQuery(
                    "select count(w) from Wishlist w where w.customer.userId = :cid and w.product.productId = :pid",
                    Long.class
            ).setParameter("cid", customerId).setParameter("pid", productId).uniqueResult();
            return c != null && c > 0;
        }
    }

    public long countByCustomerId(Long customerId) {
        if (customerId == null) {
            return 0L;
        }
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Long c = session.createQuery(
                    "select count(w) from Wishlist w where w.customer.userId = :cid",
                    Long.class
            ).setParameter("cid", customerId).uniqueResult();
            return c == null ? 0L : c;
        }
    }

    public boolean toggle(Long customerId, Long productId) {
        if (customerId == null || productId == null) {
            throw new IllegalArgumentException("Customer and product IDs are required.");
        }
        return HibernateUtil.inTransaction(session -> {
            List<Wishlist> existing = session.createQuery(
                    "from Wishlist w where w.customer.userId = :cid and w.product.productId = :pid",
                    Wishlist.class
            ).setParameter("cid", customerId).setParameter("pid", productId).list();
            if (!existing.isEmpty()) {
                for (Wishlist w : existing) {
                    session.remove(w);
                }
                return false;
            }
            User customer = session.get(User.class, customerId);
            Product product = session.get(Product.class, productId);
            if (customer == null || product == null) {
                throw new IllegalArgumentException("Customer or product not found.");
            }
            Wishlist item = new Wishlist();
            item.setCustomer(customer);
            item.setProduct(product);
            session.persist(item);
            return true;
        });
    }
}
