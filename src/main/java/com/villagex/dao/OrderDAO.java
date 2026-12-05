package com.villagex.dao;

import com.villagex.model.CustomerOrder;
import com.villagex.util.HibernateUtil;
import org.hibernate.Hibernate;
import org.hibernate.Session;
import java.math.BigDecimal;
import java.util.List;

/**
 * Data access object for CustomerOrder queries.
 */
public class OrderDAO {

    public CustomerOrder findById(Long orderId) {
        if (orderId == null) {
            return null;
        }
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            CustomerOrder order = session.createQuery(
                    "select o from CustomerOrder o "
                            + "join fetch o.customer "
                            + "left join fetch o.business b "
                            + "left join fetch b.owner "
                            + "where o.orderId = :id",
                    CustomerOrder.class
            ).setParameter("id", orderId).uniqueResult();
            if (order != null) {
                Hibernate.initialize(order.getItems());
                order.getItems().forEach(i -> Hibernate.initialize(i.getProduct()));
            }
            return order;
        }
    }

    public List<CustomerOrder> findByCustomerId(Long customerId) {
        if (customerId == null) {
            return List.of();
        }
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            List<CustomerOrder> orders = session.createQuery(
                    "select distinct o from CustomerOrder o "
                            + "left join fetch o.business "
                            + "where o.customer.userId = :cid order by o.orderId desc",
                    CustomerOrder.class
            ).setParameter("cid", customerId).list();
            for (CustomerOrder o : orders) {
                Hibernate.initialize(o.getItems());
            }
            return orders;
        }
    }

    public List<CustomerOrder> findByBusinessId(Long businessId) {
        if (businessId == null) {
            return List.of();
        }
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            List<CustomerOrder> orders = session.createQuery(
                    "select distinct o from CustomerOrder o "
                            + "join fetch o.customer "
                            + "left join fetch o.business "
                            + "where o.business.businessId = :bid order by o.orderId desc",
                    CustomerOrder.class
            ).setParameter("bid", businessId).list();
            for (CustomerOrder o : orders) {
                Hibernate.initialize(o.getItems());
            }
            return orders;
        }
    }

    public List<CustomerOrder> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            List<CustomerOrder> orders = session.createQuery(
                    "select distinct o from CustomerOrder o "
                            + "join fetch o.customer "
                            + "left join fetch o.business "
                            + "order by o.orderId desc",
                    CustomerOrder.class
            ).list();
            for (CustomerOrder o : orders) {
                Hibernate.initialize(o.getItems());
            }
            return orders;
        }
    }

    public long countAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Long c = session.createQuery("select count(o) from CustomerOrder o", Long.class).uniqueResult();
            return c == null ? 0L : c;
        }
    }

    public long countPending() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Long c = session.createQuery(
                    "select count(o) from CustomerOrder o where o.orderStatus not in ('DELIVERED', 'CANCELLED', 'RETURNED')",
                    Long.class
            ).uniqueResult();
            return c == null ? 0L : c;
        }
    }

    public BigDecimal sumNonCancelledSales() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            BigDecimal sum = session.createQuery(
                    "select coalesce(sum(o.totalAmount), 0) from CustomerOrder o where o.orderStatus <> 'CANCELLED'",
                    BigDecimal.class
            ).uniqueResult();
            return sum == null ? BigDecimal.ZERO : sum;
        }
    }
}
