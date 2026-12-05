package com.villagex.dao;

import com.villagex.model.Business;
import com.villagex.model.User;
import com.villagex.model.VendorApplication;
import com.villagex.util.HibernateUtil;
import org.hibernate.Session;
import java.util.List;

/**
 * Data access object for VendorApplication records and transactional vendor onboarding.
 */
public class VendorApplicationDAO {

    public VendorApplication findById(Long applicationId) {
        if (applicationId == null) {
            return null;
        }
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "select a from VendorApplication a "
                            + "join fetch a.business b "
                            + "left join fetch b.village "
                            + "join fetch a.applicant "
                            + "where a.applicationId = :id",
                    VendorApplication.class
            ).setParameter("id", applicationId).uniqueResult();
        }
    }

    public List<VendorApplication> findByStatus(String statusFilter) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String base = "select a from VendorApplication a "
                    + "join fetch a.business b "
                    + "left join fetch b.village "
                    + "join fetch a.applicant ";
            if (statusFilter != null && !statusFilter.isBlank() && !"ALL".equalsIgnoreCase(statusFilter)) {
                return session.createQuery(
                        base + "where a.status = :status order by a.applicationId desc",
                        VendorApplication.class
                ).setParameter("status", statusFilter.trim().toUpperCase()).list();
            }
            return session.createQuery(base + "order by a.applicationId desc", VendorApplication.class).list();
        }
    }

    public VendorApplication findLatestByBusinessId(Long businessId) {
        if (businessId == null) {
            return null;
        }
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            List<VendorApplication> list = session.createQuery(
                    "select a from VendorApplication a join fetch a.business join fetch a.applicant "
                            + "where a.business.businessId = :bid order by a.applicationId desc",
                    VendorApplication.class
            ).setParameter("bid", businessId).setMaxResults(1).list();
            return list.isEmpty() ? null : list.get(0);
        }
    }

    public long countByStatus(String status) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Long count = session.createQuery(
                    "select count(a) from VendorApplication a where a.status = :status",
                    Long.class
            ).setParameter("status", status).uniqueResult();
            return count == null ? 0L : count;
        }
    }

    public void saveVendorOnboarding(User vendor, Business business, VendorApplication application) {
        HibernateUtil.inTransactionVoid(session -> {
            vendor.addBusiness(business);
            session.persist(vendor);
            session.persist(business);
            session.persist(application);
        });
    }

    public void save(VendorApplication application) {
        HibernateUtil.inTransactionVoid(session -> session.persist(application));
    }

    public void updateReview(VendorApplication application, Business business) {
        HibernateUtil.inTransactionVoid(session -> {
            session.merge(business);
            session.merge(application);
        });
    }
}
