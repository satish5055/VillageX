package com.villagex.dao;

import com.villagex.model.CommunityPost;
import com.villagex.model.Job;
import com.villagex.model.JobApplication;
import com.villagex.model.Service;
import com.villagex.model.ServiceBooking;
import com.villagex.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.query.Query;
import java.util.List;
import java.util.Locale;

/**
 * Data access object for Local Services, Jobs & Skills, and Community Posts.
 */
public class EcosystemDAO {

    public List<Service> findActiveServices(String category) {
        return searchActiveServices(null, category, null);
    }

    public List<Service> searchActiveServices(String keyword, String category, String villageName) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            StringBuilder hql = new StringBuilder(
                    "select s from Service s join fetch s.provider left join fetch s.business left join fetch s.village v where s.active = true "
            );
            if (keyword != null && !keyword.isBlank()) {
                hql.append("and (lower(s.serviceTitle) like :kw or lower(coalesce(s.description, '')) like :kw) ");
            }
            if (category != null && !category.isBlank() && !"ALL".equalsIgnoreCase(category)) {
                hql.append("and upper(s.serviceCategory) = :cat ");
            }
            if (villageName != null && !villageName.isBlank() && !"ALL".equalsIgnoreCase(villageName)) {
                hql.append("and lower(coalesce(v.villageName, '')) = :vil ");
            }
            hql.append("order by s.serviceId desc");
            Query<Service> q = session.createQuery(hql.toString(), Service.class);
            if (keyword != null && !keyword.isBlank()) {
                q.setParameter("kw", "%" + keyword.trim().toLowerCase(Locale.ROOT) + "%");
            }
            if (category != null && !category.isBlank() && !"ALL".equalsIgnoreCase(category)) {
                q.setParameter("cat", category.trim().toUpperCase(Locale.ROOT));
            }
            if (villageName != null && !villageName.isBlank() && !"ALL".equalsIgnoreCase(villageName)) {
                q.setParameter("vil", villageName.trim().toLowerCase(Locale.ROOT));
            }
            return q.list();
        }
    }

    public List<Service> findServicesByProvider(Long providerId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "select s from Service s left join fetch s.village where s.provider.userId = :uid order by s.serviceId desc",
                    Service.class
            ).setParameter("uid", providerId).list();
        }
    }

    public List<ServiceBooking> findBookingsByCustomer(Long customerId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "select sb from ServiceBooking sb join fetch sb.service s join fetch s.provider "
                            + "where sb.customer.userId = :cid order by sb.bookingId desc",
                    ServiceBooking.class
            ).setParameter("cid", customerId).list();
        }
    }

    public List<ServiceBooking> findBookingsForProvider(Long providerId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "select sb from ServiceBooking sb join fetch sb.service s join fetch sb.customer "
                            + "where s.provider.userId = :pid order by sb.bookingId desc",
                    ServiceBooking.class
            ).setParameter("pid", providerId).list();
        }
    }

    public List<Job> findActiveJobs(String jobType) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String base = "select j from Job j join fetch j.postedBy left join fetch j.business left join fetch j.village where j.active = true ";
            if (jobType != null && !jobType.isBlank() && !"ALL".equalsIgnoreCase(jobType)) {
                return session.createQuery(base + "and upper(j.jobType) = :jt order by j.jobId desc", Job.class)
                        .setParameter("jt", jobType.trim().toUpperCase()).list();
            }
            return session.createQuery(base + "order by j.jobId desc", Job.class).list();
        }
    }

    public List<JobApplication> findApplicationsByApplicant(Long applicantId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "select ja from JobApplication ja join fetch ja.job j left join fetch j.business "
                            + "where ja.applicant.userId = :aid order by ja.applicationId desc",
                    JobApplication.class
            ).setParameter("aid", applicantId).list();
        }
    }

    public List<JobApplication> findApplicationsForPoster(Long posterId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "select ja from JobApplication ja join fetch ja.job j join fetch ja.applicant "
                            + "where j.postedBy.userId = :pid order by ja.applicationId desc",
                    JobApplication.class
            ).setParameter("pid", posterId).list();
        }
    }

    public List<CommunityPost> findCommunityPosts(String postType) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String base = "select cp from CommunityPost cp join fetch cp.author left join fetch cp.village where cp.active = true ";
            if (postType != null && !postType.isBlank() && !"ALL".equalsIgnoreCase(postType)) {
                return session.createQuery(base + "and upper(cp.postType) = :pt order by cp.postId desc", CommunityPost.class)
                        .setParameter("pt", postType.trim().toUpperCase()).list();
            }
            return session.createQuery(base + "order by cp.postId desc", CommunityPost.class).list();
        }
    }
}
