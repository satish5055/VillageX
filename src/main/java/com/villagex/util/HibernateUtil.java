package com.villagex.util;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Manages the application's Hibernate SessionFactory with externalized DB overrides
 * and safe transaction lifecycle helpers.
 */
public final class HibernateUtil {

    private static volatile SessionFactory factory;

    private HibernateUtil() {
    }

    public static SessionFactory getSessionFactory() {
        SessionFactory sf = factory;
        if (sf == null || sf.isClosed()) {
            synchronized (HibernateUtil.class) {
                sf = factory;
                if (sf == null || sf.isClosed()) {
                    Configuration cfg = new Configuration().configure();
                    applyExternalOverrides(cfg);
                    sf = cfg.buildSessionFactory();
                    factory = sf;
                }
            }
        }
        return sf;
    }

    public static <T> T inTransaction(Function<Session, T> work) {
        try (Session session = getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            try {
                T result = work.apply(session);
                tx.commit();
                return result;
            } catch (RuntimeException e) {
                if (tx != null && tx.isActive()) {
                    tx.rollback();
                }
                throw e;
            }
        }
    }

    public static void inTransactionVoid(Consumer<Session> work) {
        inTransaction(session -> {
            work.accept(session);
            return null;
        });
    }

    private static void applyExternalOverrides(Configuration cfg) {
        String dbUrl = ConfigUtil.get("VILLAGEX_DB_URL");
        String dbUser = ConfigUtil.get("VILLAGEX_DB_USER");
        String dbPass = ConfigUtil.get("VILLAGEX_DB_PASSWORD");
        if (dbUrl != null) {
            cfg.setProperty("hibernate.connection.url", dbUrl);
        }
        if (dbUser != null) {
            cfg.setProperty("hibernate.connection.username", dbUser);
        }
        if (dbPass != null) {
            cfg.setProperty("hibernate.connection.password", dbPass);
        }
    }

    public static synchronized void setSessionFactoryForTesting(SessionFactory testFactory) {
        factory = testFactory;
    }

    public static synchronized void shutdown() {
        if (factory != null && !factory.isClosed()) {
            factory.close();
        }
        factory = null;
    }
}
