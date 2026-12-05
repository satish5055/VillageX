package com.villagex.dao;

import com.villagex.model.Delivery;
import com.villagex.model.DeliveryPartner;
import com.villagex.util.HibernateUtil;
import org.hibernate.Session;
import java.util.List;

/**
 * Data access object for DeliveryPartner and Delivery records.
 */
public class DeliveryDAO {

    public DeliveryPartner findPartnerByUserId(Long userId) {
        if (userId == null) {
            return null;
        }
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "select dp from DeliveryPartner dp join fetch dp.user left join fetch dp.village where dp.user.userId = :uid",
                    DeliveryPartner.class
            ).setParameter("uid", userId).uniqueResult();
        }
    }

    public DeliveryPartner findPartnerById(Long partnerId) {
        if (partnerId == null) {
            return null;
        }
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "select dp from DeliveryPartner dp join fetch dp.user left join fetch dp.village where dp.partnerId = :pid",
                    DeliveryPartner.class
            ).setParameter("pid", partnerId).uniqueResult();
        }
    }

    public List<DeliveryPartner> findAllPartners(String statusFilter) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String base = "select dp from DeliveryPartner dp join fetch dp.user left join fetch dp.village ";
            if (statusFilter != null && !statusFilter.isBlank() && !"ALL".equalsIgnoreCase(statusFilter)) {
                return session.createQuery(
                        base + "where dp.approvalStatus = :st order by dp.partnerId desc",
                        DeliveryPartner.class
                ).setParameter("st", statusFilter.trim().toUpperCase()).list();
            }
            return session.createQuery(base + "order by dp.partnerId desc", DeliveryPartner.class).list();
        }
    }

    public List<DeliveryPartner> findApprovedPartners() {
        return findAllPartners("APPROVED");
    }

    public Delivery findByOrderId(Long orderId) {
        if (orderId == null) {
            return null;
        }
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "select d from Delivery d join fetch d.order o "
                            + "join fetch d.partner dp join fetch dp.user "
                            + "where o.orderId = :oid order by d.deliveryId desc",
                    Delivery.class
            ).setParameter("oid", orderId).setMaxResults(1).uniqueResult();
        }
    }

    public List<Delivery> findByPartnerId(Long partnerId) {
        if (partnerId == null) {
            return List.of();
        }
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "select d from Delivery d "
                            + "join fetch d.order o "
                            + "join fetch o.customer "
                            + "left join fetch o.business "
                            + "join fetch d.partner dp "
                            + "where dp.partnerId = :pid order by d.deliveryId desc",
                    Delivery.class
            ).setParameter("pid", partnerId).list();
        }
    }

    public List<Delivery> findAllDeliveries() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "select d from Delivery d "
                            + "join fetch d.order o "
                            + "join fetch o.customer "
                            + "join fetch d.partner dp "
                            + "join fetch dp.user "
                            + "order by d.deliveryId desc",
                    Delivery.class
            ).list();
        }
    }
}
