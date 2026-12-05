package com.villagex.dao;

import com.villagex.model.Business;
import com.villagex.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.query.Query;
import java.util.List;
import java.util.Locale;

/**
 * Data access object for Business entities.
 */
public class BusinessDAO {

    public Business findById(Long businessId) {
        if (businessId == null) {
            return null;
        }
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "select b from Business b join fetch b.owner left join fetch b.village where b.businessId = :id",
                    Business.class
            ).setParameter("id", businessId).uniqueResult();
        }
    }

    public List<Business> findByOwnerId(Long ownerId) {
        if (ownerId == null) {
            return List.of();
        }
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "select b from Business b join fetch b.owner left join fetch b.village "
                            + "where b.owner.userId = :ownerId order by b.businessId desc",
                    Business.class
            ).setParameter("ownerId", ownerId).list();
        }
    }

    public List<Business> findAll(String statusFilter) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            if (statusFilter != null && !statusFilter.isBlank() && !"ALL".equalsIgnoreCase(statusFilter)) {
                return session.createQuery(
                        "select b from Business b join fetch b.owner left join fetch b.village "
                                + "where b.verificationStatus = :status order by b.businessId desc",
                        Business.class
                ).setParameter("status", statusFilter.trim().toUpperCase()).list();
            }
            return session.createQuery(
                    "select b from Business b join fetch b.owner left join fetch b.village order by b.businessId desc",
                    Business.class
            ).list();
        }
    }

    public List<Business> findApprovedByEcosystem(String ecosystemCategory) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            if (ecosystemCategory != null && !ecosystemCategory.isBlank() && !"ALL".equalsIgnoreCase(ecosystemCategory)) {
                return session.createQuery(
                        "select b from Business b join fetch b.owner left join fetch b.village "
                                + "where b.verificationStatus = 'APPROVED' and b.ecosystemCategory = :eco "
                                + "order by b.businessId desc",
                        Business.class
                ).setParameter("eco", ecosystemCategory.trim().toUpperCase()).list();
            }
            return session.createQuery(
                    "select b from Business b join fetch b.owner left join fetch b.village "
                            + "where b.verificationStatus = 'APPROVED' order by b.businessId desc",
                    Business.class
            ).list();
        }
    }

    public List<Business> searchApproved(String keyword, String businessType, String ecosystemCategory, String villageName) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            StringBuilder hql = new StringBuilder(
                    "select b from Business b join fetch b.owner left join fetch b.village v "
                            + "where b.verificationStatus = 'APPROVED' "
            );
            if (keyword != null && !keyword.isBlank()) {
                hql.append("and (lower(b.businessName) like :kw or lower(coalesce(b.description, '')) like :kw or lower(coalesce(b.businessType, '')) like :kw) ");
            }
            if (businessType != null && !businessType.isBlank() && !"ALL".equalsIgnoreCase(businessType)) {
                hql.append("and lower(coalesce(b.businessType, '')) = :btype ");
            }
            if (ecosystemCategory != null && !ecosystemCategory.isBlank() && !"ALL".equalsIgnoreCase(ecosystemCategory)) {
                hql.append("and upper(coalesce(b.ecosystemCategory, 'GENERAL')) = :eco ");
            }
            if (villageName != null && !villageName.isBlank() && !"ALL".equalsIgnoreCase(villageName)) {
                hql.append("and lower(coalesce(v.villageName, '')) = :vil ");
            }
            hql.append("order by b.businessId desc");

            Query<Business> q = session.createQuery(hql.toString(), Business.class);
            if (keyword != null && !keyword.isBlank()) {
                q.setParameter("kw", "%" + keyword.trim().toLowerCase(Locale.ROOT) + "%");
            }
            if (businessType != null && !businessType.isBlank() && !"ALL".equalsIgnoreCase(businessType)) {
                q.setParameter("btype", businessType.trim().toLowerCase(Locale.ROOT));
            }
            if (ecosystemCategory != null && !ecosystemCategory.isBlank() && !"ALL".equalsIgnoreCase(ecosystemCategory)) {
                q.setParameter("eco", ecosystemCategory.trim().toUpperCase(Locale.ROOT));
            }
            if (villageName != null && !villageName.isBlank() && !"ALL".equalsIgnoreCase(villageName)) {
                q.setParameter("vil", villageName.trim().toLowerCase(Locale.ROOT));
            }
            return q.list();
        }
    }

    public List<String> findDistinctApprovedTypes() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "select distinct b.businessType from Business b "
                            + "where b.verificationStatus = 'APPROVED' and b.businessType is not null and b.businessType <> '' "
                            + "order by b.businessType asc",
                    String.class
            ).list();
        }
    }

    public long countAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Long count = session.createQuery("select count(b) from Business b", Long.class).uniqueResult();
            return count == null ? 0L : count;
        }
    }

    public long countByStatus(String status) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Long count = session.createQuery(
                    "select count(b) from Business b where b.verificationStatus = :status",
                    Long.class
            ).setParameter("status", status).uniqueResult();
            return count == null ? 0L : count;
        }
    }

    public Business update(Business business) {
        if (business == null || business.getBusinessId() == null) {
            throw new IllegalArgumentException("Persisted business is required.");
        }
        return HibernateUtil.inTransaction(session -> session.merge(business));
    }
}
