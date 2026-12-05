package com.villagex.dao;

import com.villagex.model.Cart;
import com.villagex.model.CartItem;
import com.villagex.model.Product;
import com.villagex.model.User;
import com.villagex.util.HibernateUtil;
import org.hibernate.Hibernate;
import org.hibernate.Session;
import java.util.List;

/**
 * Data access object for Cart and CartItem persistence.
 */
public class CartDAO {

    public Cart findByCustomerId(Long customerId) {
        if (customerId == null) {
            return null;
        }
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Cart cart = session.createQuery(
                    "select distinct c from Cart c "
                            + "left join fetch c.items ci "
                            + "left join fetch ci.product p "
                            + "left join fetch p.business b "
                            + "where c.customer.userId = :cid",
                    Cart.class
            ).setParameter("cid", customerId).uniqueResult();
            if (cart != null) {
                Hibernate.initialize(cart.getItems());
            }
            return cart;
        }
    }

    public int countItems(Long customerId) {
        if (customerId == null) {
            return 0;
        }
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Long total = session.createQuery(
                    "select coalesce(sum(ci.quantity), 0) from CartItem ci where ci.cart.customer.userId = :cid",
                    Long.class
            ).setParameter("cid", customerId).uniqueResult();
            return total == null ? 0 : total.intValue();
        }
    }

    public void addOrUpdateItem(Long customerId, Long productId, int quantity, boolean setExact) {
        HibernateUtil.inTransactionVoid(session -> {
            User customer = session.get(User.class, customerId);
            Product product = session.get(Product.class, productId);
            if (customer == null || product == null) {
                throw new IllegalArgumentException("Customer or product not found.");
            }
            if (!product.isActive() || !product.getBusiness().isApproved()) {
                throw new IllegalArgumentException("This product is currently unavailable.");
            }

            Cart cart = session.createQuery(
                    "from Cart c where c.customer.userId = :cid",
                    Cart.class
            ).setParameter("cid", customerId).uniqueResult();
            if (cart == null) {
                cart = new Cart();
                cart.setCustomer(customer);
                session.persist(cart);
            }

            List<CartItem> existingList = session.createQuery(
                    "from CartItem ci where ci.cart.cartId = :cartId and ci.product.productId = :pid",
                    CartItem.class
            ).setParameter("cartId", cart.getCartId()).setParameter("pid", productId).list();

            if (setExact && quantity <= 0) {
                for (CartItem ci : existingList) {
                    cart.getItems().remove(ci);
                    session.remove(ci);
                }
                return;
            }

            CartItem item = existingList.isEmpty() ? null : existingList.get(0);
            int targetQty = setExact ? quantity : ((item != null ? item.getQuantity() : 0) + quantity);
            if (targetQty <= 0) {
                throw new IllegalArgumentException("Quantity must be at least 1.");
            }
            if (targetQty > product.getStockQuantity()) {
                throw new IllegalArgumentException("Only " + product.getStockQuantity() + " unit(s) available in stock.");
            }

            if (item == null) {
                item = new CartItem();
                item.setCart(cart);
                item.setProduct(product);
                item.setQuantity(targetQty);
                session.persist(item);
            } else {
                item.setQuantity(targetQty);
                session.merge(item);
            }
        });
    }

    public void removeItem(Long customerId, Long productId) {
        addOrUpdateItem(customerId, productId, 0, true);
    }
}
