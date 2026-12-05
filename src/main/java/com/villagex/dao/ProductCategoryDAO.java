package com.villagex.dao;

import com.villagex.model.ProductCategory;
import com.villagex.util.HibernateUtil;
import org.hibernate.Session;
import java.util.List;
import java.util.Locale;

/**
 * Data access object for ProductCategory records.
 */
public class ProductCategoryDAO {

    public List<ProductCategory> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("from ProductCategory c order by c.name asc", ProductCategory.class).list();
        }
    }

    public List<ProductCategory> findActive() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "from ProductCategory c where c.active = true or c.active is null order by c.name asc",
                    ProductCategory.class
            ).list();
        }
    }

    public ProductCategory findById(Long id) {
        if (id == null) {
            return null;
        }
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.get(ProductCategory.class, id);
        }
    }

    public ProductCategory findByName(String name) {
        if (name == null || name.isBlank()) {
            return null;
        }
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "from ProductCategory c where lower(c.name) = :name",
                    ProductCategory.class
            ).setParameter("name", name.trim().toLowerCase(Locale.ROOT)).uniqueResult();
        }
    }

    public ProductCategory save(ProductCategory category) {
        if (category == null) {
            throw new IllegalArgumentException("Category must not be null.");
        }
        return HibernateUtil.inTransaction(session -> {
            if (category.getCategoryId() == null) {
                session.persist(category);
                return category;
            }
            return session.merge(category);
        });
    }

    public ProductCategory findOrCreate(String name, String ecosystemSection) {
        if (name == null || name.isBlank()) {
            return null;
        }
        ProductCategory existing = findByName(name);
        if (existing != null) {
            return existing;
        }
        String cleanName = name.trim();
        String slug = toSlug(cleanName);
        ProductCategory cat = new ProductCategory(
                cleanName,
                slug,
                ecosystemSection != null && !ecosystemSection.isBlank() ? ecosystemSection.trim().toUpperCase() : "GENERAL",
                null
        );
        return save(cat);
    }

    public void seedDefaultCategoriesIfEmpty() {
        if (!findAll().isEmpty()) {
            return;
        }
        List<ProductCategory> defaults = List.of(
                new ProductCategory("Grains & Pulses", "grains-pulses", "AGRICULTURE", "Wheat, rice, millets, and local pulses"),
                new ProductCategory("Seeds & Fertilizers", "seeds-fertilizers", "AGRICULTURE", "Crop seeds, bio-fertilizers, and soil inputs"),
                new ProductCategory("Farming Equipment", "farming-equipment", "AGRICULTURE", "Tools, sprayers, and agricultural hardware"),
                new ProductCategory("Fresh Vegetables & Fruits", "fresh-produce", "AGRICULTURE", "Farm-fresh seasonal produce"),
                new ProductCategory("Milk & Dairy Products", "milk-dairy", "DAIRY", "Fresh milk, curd, ghee, paneer, and butter"),
                new ProductCategory("Livestock Feed & Care", "livestock-care", "DAIRY", "Fodder, mineral mix, and dairy supplies"),
                new ProductCategory("Homemade Food & Pickles", "homemade-food", "WOMEN_ENTREPRENEUR", "Traditional snacks, pickles, papad, and spices"),
                new ProductCategory("Handicrafts & Textiles", "handicrafts-textiles", "WOMEN_ENTREPRENEUR", "Handmade crafts, bamboo work, and textiles"),
                new ProductCategory("Grocery & Kirana", "grocery-kirana", "GENERAL", "Daily household essentials and provisions")
        );
        for (ProductCategory c : defaults) {
            save(c);
        }
    }

    public static String toSlug(String name) {
        String base = name.trim().toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-|-$", "");
        return base.isEmpty() ? "category-" + System.currentTimeMillis() : base;
    }
}
