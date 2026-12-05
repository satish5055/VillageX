package com.villagex.dao;

import com.villagex.model.Village;
import com.villagex.util.HibernateUtil;
import org.hibernate.Session;
import java.util.List;

/**
 * Data access object for Village records.
 */
public class VillageDAO {

    public List<Village> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("from Village v order by v.villageName asc", Village.class).list();
        }
    }

    public List<Village> findActive() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "from Village v where v.active = true or v.active is null order by v.villageName asc",
                    Village.class
            ).list();
        }
    }

    public Village findById(Long id) {
        if (id == null) {
            return null;
        }
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.get(Village.class, id);
        }
    }

    public Village findByNameAndDistrict(String villageName, String district) {
        if (villageName == null || villageName.isBlank()) {
            return null;
        }
        String cleanName = villageName.trim().toLowerCase();
        String cleanDistrict = district == null ? "" : district.trim().toLowerCase();
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            List<Village> matches = session.createQuery(
                    "from Village v where lower(v.villageName) = :name and lower(coalesce(v.district, '')) = :district",
                    Village.class
            )
                    .setParameter("name", cleanName)
                    .setParameter("district", cleanDistrict)
                    .setMaxResults(1)
                    .list();
            return matches.isEmpty() ? null : matches.get(0);
        }
    }

    public Village save(Village village) {
        if (village == null) {
            throw new IllegalArgumentException("Village must not be null.");
        }
        return HibernateUtil.inTransaction(session -> {
            if (village.getVillageId() == null) {
                session.persist(village);
                return village;
            }
            return session.merge(village);
        });
    }

    public Village findOrCreate(String villageName, String district, String state, String pincode) {
        if (villageName == null || villageName.isBlank()) {
            return null;
        }
        Village existing = findByNameAndDistrict(villageName, district);
        if (existing != null) {
            return existing;
        }
        Village v = new Village(
                villageName.trim(),
                district != null && !district.isBlank() ? district.trim() : null,
                state != null && !state.isBlank() ? state.trim() : null,
                pincode != null && !pincode.isBlank() ? pincode.trim() : null
        );
        return save(v);
    }
}
