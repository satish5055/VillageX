package com.villagex.dao;

import com.villagex.model.Notification;
import com.villagex.model.User;
import com.villagex.util.HibernateUtil;
import org.hibernate.Session;
import java.util.List;

/**
 * Data access object for platform activity logs and user notifications.
 */
public class NotificationDAO {

    public void record(User user, String eventType, String title, String message) {
        HibernateUtil.inTransactionVoid(session -> {
            Notification n = new Notification();
            n.setUser(user);
            n.setEventType(eventType);
            n.setTitle(title);
            n.setMessage(message);
            session.persist(n);
        });
    }

    public List<Notification> findRecent(int limit) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "select n from Notification n left join fetch n.user order by n.notificationId desc",
                    Notification.class
            ).setMaxResults(Math.max(1, limit)).list();
        }
    }

    public List<Notification> findByUserId(Long userId, int limit) {
        if (userId == null) {
            return List.of();
        }
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "from Notification n where n.user.userId = :uid order by n.notificationId desc",
                    Notification.class
            ).setParameter("uid", userId).setMaxResults(Math.max(1, limit)).list();
        }
    }
}
