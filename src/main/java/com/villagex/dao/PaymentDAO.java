package com.villagex.dao;

import com.villagex.model.Payment;
import com.villagex.util.HibernateUtil;
import org.hibernate.Session;
import java.util.List;

/**
 * Data access object for Payment and refund records.
 */
public class PaymentDAO {

    public Payment findById(Long paymentId) {
        if (paymentId == null) {
            return null;
        }
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "select p from Payment p join fetch p.order join fetch p.customer where p.paymentId = :id",
                    Payment.class
            ).setParameter("id", paymentId).uniqueResult();
        }
    }

    public List<Payment> findByCustomerId(Long customerId) {
        if (customerId == null) {
            return List.of();
        }
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "select p from Payment p join fetch p.order where p.customer.userId = :cid order by p.paymentId desc",
                    Payment.class
            ).setParameter("cid", customerId).list();
        }
    }

    public List<Payment> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "select p from Payment p join fetch p.order join fetch p.customer order by p.paymentId desc",
                    Payment.class
            ).list();
        }
    }
}
