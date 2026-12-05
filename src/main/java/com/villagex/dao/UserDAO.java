package com.villagex.dao;

import com.villagex.model.Business;
import com.villagex.model.User;
import com.villagex.util.HibernateUtil;
import org.hibernate.Hibernate;
import org.hibernate.Session;
import java.util.List;

public class UserDAO {

    public User findById(Long userId) {
        if (userId == null) {
            return null;
        }
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "select u from User u left join fetch u.village where u.userId = :id",
                    User.class
            ).setParameter("id", userId).uniqueResult();
        }
    }

    public User findByEmail(String email) {
        if (email == null || email.isBlank()) {
            return null;
        }
        String normalized = email.trim().toLowerCase();
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "select u from User u left join fetch u.village where u.email = :email",
                    User.class
            ).setParameter("email", normalized).uniqueResult();
        }
    }

    public User findByResetTokenHash(String tokenHash) {
        if (tokenHash == null || tokenHash.isBlank()) {
            return null;
        }
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "from User u where u.resetTokenHash = :hash",
                    User.class
            ).setParameter("hash", tokenHash).uniqueResult();
        }
    }

    public List<User> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "select u from User u left join fetch u.village order by u.userId desc",
                    User.class
            ).list();
        }
    }

    public List<User> findByRole(String role) {
        if (role == null || role.isBlank()) {
            return findAll();
        }
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "select u from User u left join fetch u.village where u.role = :role order by u.userId desc",
                    User.class
            ).setParameter("role", role.trim()).list();
        }
    }

    public long countByRole(String role) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Long count = session.createQuery(
                    "select count(u) from User u where u.role = :role",
                    Long.class
            ).setParameter("role", role).uniqueResult();
            return count == null ? 0L : count;
        }
    }

    public List<Business> findBusinessesByOwnerId(Long ownerId) {
        if (ownerId == null) {
            return List.of();
        }
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "from Business b where b.owner.userId = :ownerId order by b.businessId desc",
                    Business.class
            ).setParameter("ownerId", ownerId).list();
        }
    }

    public void save(User user) {
        if (user == null) {
            throw new IllegalArgumentException("User must not be null.");
        }
        HibernateUtil.inTransactionVoid(session -> session.persist(user));
    }

    public User update(User user) {
        if (user == null || user.getUserId() == null) {
            throw new IllegalArgumentException("Persisted user is required for update.");
        }
        return HibernateUtil.inTransaction(session -> {
            User merged = session.merge(user);
            Hibernate.initialize(merged.getVillage());
            return merged;
        });
    }

    public void saveVendorWithBusiness(User vendor, Business business) {
        if (vendor == null || business == null) {
            throw new IllegalArgumentException("Vendor user and business must not be null.");
        }
        HibernateUtil.inTransactionVoid(session -> {
            vendor.addBusiness(business);
            session.persist(vendor);
            if (!session.contains(business)) {
                session.persist(business);
            }
        });
    }
}
