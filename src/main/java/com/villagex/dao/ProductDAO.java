package com.villagex.dao;

import com.villagex.model.Product;
import com.villagex.util.HibernateUtil;
import org.hibernate.Hibernate;
import org.hibernate.Session;
import org.hibernate.query.Query;
import java.util.List;
import java.util.Locale;

public class ProductDAO {

    public List<Product> findActive() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "select p from Product p join fetch p.business b left join fetch b.village "
                            + "where p.active = true and b.verificationStatus = 'APPROVED' "
                            + "order by p.productId desc",
                    Product.class
            ).list();
        }
    }

    public Product findById(Long productId) {
        if (productId == null) {
            return null;
        }
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Product product = session.createQuery(
                    "select p from Product p join fetch p.business b "
                            + "join fetch b.owner left join fetch b.village "
                            + "left join fetch p.productCategory "
                            + "where p.productId = :id",
                    Product.class
            ).setParameter("id", productId).uniqueResult();
            if (product != null) {
                Hibernate.initialize(product.getImages());
            }
            return product;
        }
    }

    public List<Product> findByBusinessId(Long businessId) {
        if (businessId == null) {
            return List.of();
        }
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "select p from Product p join fetch p.business b "
                            + "left join fetch p.productCategory "
                            + "where b.businessId = :bid order by p.productId desc",
                    Product.class
            ).setParameter("bid", businessId).list();
        }
    }

    public List<Product> findAllAdmin() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "select p from Product p join fetch p.business b join fetch b.owner "
                            + "left join fetch p.productCategory order by p.productId desc",
                    Product.class
            ).list();
        }
    }

    public List<Product> searchMarketplace(
            String keyword,
            String category,
            String ecosystemSection,
            String villageName,
            String sortBy,
            int page,
            int pageSize
    ) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            StringBuilder hql = new StringBuilder(
                    "select p from Product p join fetch p.business b left join fetch b.village v "
                            + "where p.active = true and b.verificationStatus = 'APPROVED' "
            );
            appendFilters(hql, keyword, category, ecosystemSection, villageName);
            hql.append(resolveOrderBy(sortBy));

            Query<Product> query = session.createQuery(hql.toString(), Product.class);
            bindFilters(query, keyword, category, ecosystemSection, villageName);
            if (pageSize > 0) {
                int safePage = Math.max(1, page);
                query.setFirstResult((safePage - 1) * pageSize);
                query.setMaxResults(pageSize);
            }
            return query.list();
        }
    }

    public long countMarketplace(
            String keyword,
            String category,
            String ecosystemSection,
            String villageName
    ) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            StringBuilder hql = new StringBuilder(
                    "select count(p) from Product p join p.business b left join b.village v "
                            + "where p.active = true and b.verificationStatus = 'APPROVED' "
            );
            appendFilters(hql, keyword, category, ecosystemSection, villageName);

            Query<Long> query = session.createQuery(hql.toString(), Long.class);
            bindFilters(query, keyword, category, ecosystemSection, villageName);
            Long result = query.uniqueResult();
            return result == null ? 0L : result;
        }
    }

    public List<Product> findRelated(Long excludeProductId, String category, int limit) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            StringBuilder hql = new StringBuilder(
                    "select p from Product p join fetch p.business b left join fetch b.village "
                            + "where p.active = true and b.verificationStatus = 'APPROVED' "
                            + "and p.productId <> :excludeId "
            );
            if (category != null && !category.isBlank()) {
                hql.append("and lower(p.category) = :cat ");
            }
            hql.append("order by p.productId desc");
            Query<Product> q = session.createQuery(hql.toString(), Product.class)
                    .setParameter("excludeId", excludeProductId == null ? -1L : excludeProductId)
                    .setMaxResults(Math.max(1, limit));
            if (category != null && !category.isBlank()) {
                q.setParameter("cat", category.trim().toLowerCase(Locale.ROOT));
            }
            return q.list();
        }
    }

    public List<String> findDistinctCategories() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "select distinct p.category from Product p "
                            + "where p.active = true and p.business.verificationStatus = 'APPROVED' "
                            + "and p.category is not null and p.category <> '' order by p.category asc",
                    String.class
            ).list();
        }
    }

    public long countAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Long c = session.createQuery("select count(p) from Product p", Long.class).uniqueResult();
            return c == null ? 0L : c;
        }
    }

    public long countLowStockByBusiness(Long businessId, int threshold) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Long c = session.createQuery(
                    "select count(p) from Product p where p.business.businessId = :bid and p.stockQuantity <= :t",
                    Long.class
            ).setParameter("bid", businessId).setParameter("t", threshold).uniqueResult();
            return c == null ? 0L : c;
        }
    }

    public void save(Product product) {
        if (product == null) {
            throw new IllegalArgumentException("Product must not be null.");
        }
        HibernateUtil.inTransactionVoid(session -> session.persist(product));
    }

    public Product update(Product product) {
        if (product == null || product.getProductId() == null) {
            throw new IllegalArgumentException("Persisted product is required.");
        }
        return HibernateUtil.inTransaction(session -> session.merge(product));
    }

    public void deleteById(Long productId) {
        if (productId == null) {
            return;
        }
        HibernateUtil.inTransactionVoid(session -> {
            Product p = session.get(Product.class, productId);
            if (p != null) {
                session.remove(p);
            }
        });
    }

    private static void appendFilters(
            StringBuilder hql,
            String keyword,
            String category,
            String ecosystemSection,
            String villageName
    ) {
        if (keyword != null && !keyword.isBlank()) {
            hql.append("and (lower(p.productName) like :kw or lower(coalesce(p.description, '')) like :kw or lower(b.businessName) like :kw) ");
        }
        if (category != null && !category.isBlank() && !"ALL".equalsIgnoreCase(category)) {
            hql.append("and lower(p.category) = :cat ");
        }
        if (ecosystemSection != null && !ecosystemSection.isBlank() && !"ALL".equalsIgnoreCase(ecosystemSection)) {
            hql.append("and upper(coalesce(p.ecosystemSection, 'GENERAL')) = :eco ");
        }
        if (villageName != null && !villageName.isBlank() && !"ALL".equalsIgnoreCase(villageName)) {
            hql.append("and lower(coalesce(v.villageName, '')) = :village ");
        }
    }

    private static void bindFilters(
            Query<?> query,
            String keyword,
            String category,
            String ecosystemSection,
            String villageName
    ) {
        if (keyword != null && !keyword.isBlank()) {
            query.setParameter("kw", "%" + keyword.trim().toLowerCase(Locale.ROOT) + "%");
        }
        if (category != null && !category.isBlank() && !"ALL".equalsIgnoreCase(category)) {
            query.setParameter("cat", category.trim().toLowerCase(Locale.ROOT));
        }
        if (ecosystemSection != null && !ecosystemSection.isBlank() && !"ALL".equalsIgnoreCase(ecosystemSection)) {
            query.setParameter("eco", ecosystemSection.trim().toUpperCase(Locale.ROOT));
        }
        if (villageName != null && !villageName.isBlank() && !"ALL".equalsIgnoreCase(villageName)) {
            query.setParameter("village", villageName.trim().toLowerCase(Locale.ROOT));
        }
    }

    private static String resolveOrderBy(String sortBy) {
        if ("price_asc".equalsIgnoreCase(sortBy)) {
            return "order by p.price asc, p.productId desc";
        }
        if ("price_desc".equalsIgnoreCase(sortBy)) {
            return "order by p.price desc, p.productId desc";
        }
        if ("name_asc".equalsIgnoreCase(sortBy)) {
            return "order by p.productName asc";
        }
        return "order by p.productId desc";
    }
}
