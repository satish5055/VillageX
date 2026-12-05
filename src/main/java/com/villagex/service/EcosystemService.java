package com.villagex.service;

import com.villagex.dao.BusinessDAO;
import com.villagex.dao.EcosystemDAO;
import com.villagex.dao.VillageDAO;
import com.villagex.model.Business;
import com.villagex.model.CommunityPost;
import com.villagex.model.Job;
import com.villagex.model.JobApplication;
import com.villagex.model.Service;
import com.villagex.model.ServiceBooking;
import com.villagex.model.User;
import com.villagex.model.Village;
import com.villagex.util.HibernateUtil;
import com.villagex.util.SecurityUtil;
import com.villagex.util.ValidationUtil;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

/**
 * Business logic for Local Services, Jobs & Skill Training, and Community Posts.
 */
public class EcosystemService {

    private static final Set<String> VALID_BOOKING_STATUSES = Set.of(
            "REQUESTED", "CONFIRMED", "IN_PROGRESS", "COMPLETED", "CANCELLED"
    );
    private static final Set<String> VALID_APP_STATUSES = Set.of(
            "APPLIED", "SHORTLISTED", "ACCEPTED", "REJECTED"
    );

    private final EcosystemDAO ecosystemDAO;
    private final BusinessDAO businessDAO;
    private final VillageDAO villageDAO;

    public EcosystemService() {
        this(new EcosystemDAO(), new BusinessDAO(), new VillageDAO());
    }

    public EcosystemService(EcosystemDAO ecosystemDAO, BusinessDAO businessDAO, VillageDAO villageDAO) {
        this.ecosystemDAO = ecosystemDAO;
        this.businessDAO = businessDAO;
        this.villageDAO = villageDAO;
    }

    public Service createService(
            Long providerUserId,
            String title,
            String category,
            String description,
            BigDecimal rateAmount,
            String rateUnit,
            String contactPhone,
            String villageName,
            String district,
            String state
    ) {
        String cleanTitle = ValidationUtil.requireText(title, "Service title", 150);
        String cleanCat = ValidationUtil.requireText(category, "Service category", 60).toUpperCase();
        String cleanDesc = ValidationUtil.optionalText(description, "Description", 1000);
        String cleanPhone = ValidationUtil.requireMobile(contactPhone, "contact phone");
        String cleanUnit = ValidationUtil.optionalText(rateUnit, "Rate unit", 40);
        if (rateAmount == null || rateAmount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Service rate cannot be negative.");
        }

        Village village = (villageName != null && !villageName.isBlank())
                ? villageDAO.findOrCreate(villageName, district, state, null)
                : null;
        List<Business> bizList = businessDAO.findByOwnerId(providerUserId);
        Business business = bizList.isEmpty() ? null : bizList.get(0);

        return HibernateUtil.inTransaction(session -> {
            User provider = session.get(User.class, providerUserId);
            if (provider == null) {
                throw new IllegalArgumentException("Provider user not found.");
            }
            Service s = new Service();
            s.setProvider(provider);
            s.setBusiness(business);
            s.setVillage(village != null ? village : provider.getVillage());
            s.setServiceTitle(cleanTitle);
            s.setServiceCategory(cleanCat);
            s.setDescription(cleanDesc);
            s.setRateAmount(rateAmount);
            s.setRateUnit(cleanUnit != null ? cleanUnit : "PER_VISIT");
            s.setContactPhone(cleanPhone);
            s.setActive(true);
            session.persist(s);
            return s;
        });
    }

    public ServiceBooking bookService(
            Long customerId,
            Long serviceId,
            LocalDate preferredDate,
            String address,
            String contactPhone,
            String notes
    ) {
        if (preferredDate == null || preferredDate.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Preferred service date must be today or in the future.");
        }
        String cleanAddr = ValidationUtil.requireText(address, "Service address", 500);
        String cleanPhone = ValidationUtil.requireMobile(contactPhone, "contact phone");
        String cleanNotes = ValidationUtil.optionalText(notes, "Notes", 1000);

        return HibernateUtil.inTransaction(session -> {
            User customer = session.get(User.class, customerId);
            Service service = session.get(Service.class, serviceId);
            if (customer == null || service == null || !service.isActive()) {
                throw new IllegalArgumentException("Selected service is unavailable.");
            }
            ServiceBooking booking = new ServiceBooking();
            booking.setService(service);
            booking.setCustomer(customer);
            booking.setPreferredDate(preferredDate);
            booking.setServiceAddress(cleanAddr);
            booking.setContactPhone(cleanPhone);
            booking.setNotes(cleanNotes);
            booking.setBookingStatus("REQUESTED");
            session.persist(booking);
            return booking;
        });
    }

    public ServiceBooking updateBookingStatus(Long actorUserId, boolean isAdmin, Long bookingId, String newStatus) {
        String target = newStatus == null ? "" : newStatus.trim().toUpperCase();
        if (!VALID_BOOKING_STATUSES.contains(target)) {
            throw new IllegalArgumentException("Invalid booking status: " + newStatus);
        }
        return HibernateUtil.inTransaction(session -> {
            ServiceBooking booking = session.get(ServiceBooking.class, bookingId);
            if (booking == null) {
                throw new IllegalArgumentException("Booking not found.");
            }
            boolean isProvider = booking.getService().getProvider().getUserId().equals(actorUserId);
            boolean isCustomerCancelling = booking.getCustomer().getUserId().equals(actorUserId) && "CANCELLED".equals(target);
            if (!isAdmin && !isProvider && !isCustomerCancelling) {
                throw new SecurityException("Not authorized to update this service booking.");
            }
            booking.setBookingStatus(target);
            return session.merge(booking);
        });
    }

    public Job createJob(
            Long posterUserId,
            String title,
            String jobType,
            String skillCategory,
            String description,
            String compensation,
            int openings,
            String villageName,
            String district,
            String state
    ) {
        String cleanTitle = ValidationUtil.requireText(title, "Job/Training title", 150);
        String cleanType = ValidationUtil.requireText(jobType, "Job type", 40).toUpperCase();
        String cleanSkill = ValidationUtil.optionalText(skillCategory, "Skill category", 100);
        String cleanDesc = ValidationUtil.requireText(description, "Description", 1500);
        String cleanComp = ValidationUtil.optionalText(compensation, "Compensation/Stipend", 100);
        if (openings < 1) {
            throw new IllegalArgumentException("Openings must be at least 1.");
        }

        Village village = (villageName != null && !villageName.isBlank())
                ? villageDAO.findOrCreate(villageName, district, state, null)
                : null;
        List<Business> bizList = businessDAO.findByOwnerId(posterUserId);
        Business business = bizList.isEmpty() ? null : bizList.get(0);

        return HibernateUtil.inTransaction(session -> {
            User poster = session.get(User.class, posterUserId);
            if (poster == null) {
                throw new IllegalArgumentException("Poster account not found.");
            }
            Job job = new Job();
            job.setPostedBy(poster);
            job.setBusiness(business);
            job.setVillage(village != null ? village : poster.getVillage());
            job.setTitle(cleanTitle);
            job.setJobType(cleanType);
            job.setSkillCategory(cleanSkill);
            job.setDescription(cleanDesc);
            job.setCompensation(cleanComp);
            job.setOpenings(openings);
            job.setActive(true);
            session.persist(job);
            return job;
        });
    }

    public JobApplication applyForJob(Long applicantId, Long jobId, String phone, String skills, String coverNote) {
        String cleanPhone = ValidationUtil.requireMobile(phone, "phone number");
        String cleanSkills = ValidationUtil.requireText(skills, "Skills summary", 300);
        String cleanNote = ValidationUtil.optionalText(coverNote, "Cover note", 1000);

        return HibernateUtil.inTransaction(session -> {
            User applicant = session.get(User.class, applicantId);
            Job job = session.get(Job.class, jobId);
            if (applicant == null || job == null || !job.isActive()) {
                throw new IllegalArgumentException("Job listing is unavailable.");
            }
            Long existing = session.createQuery(
                    "select count(ja) from JobApplication ja where ja.job.jobId = :jid and ja.applicant.userId = :aid",
                    Long.class
            ).setParameter("jid", jobId).setParameter("aid", applicantId).uniqueResult();
            if (existing != null && existing > 0) {
                throw new IllegalArgumentException("You have already applied to this listing.");
            }
            JobApplication app = new JobApplication();
            app.setJob(job);
            app.setApplicant(applicant);
            app.setApplicantPhone(cleanPhone);
            app.setSkillsSummary(cleanSkills);
            app.setCoverNote(cleanNote);
            app.setStatus("APPLIED");
            session.persist(app);
            return app;
        });
    }

    public JobApplication updateJobApplicationStatus(Long actorUserId, boolean isAdmin, Long applicationId, String newStatus) {
        String target = newStatus == null ? "" : newStatus.trim().toUpperCase();
        if (!VALID_APP_STATUSES.contains(target)) {
            throw new IllegalArgumentException("Invalid application status: " + newStatus);
        }
        return HibernateUtil.inTransaction(session -> {
            JobApplication app = session.get(JobApplication.class, applicationId);
            if (app == null) {
                throw new IllegalArgumentException("Job application not found.");
            }
            if (!isAdmin && !app.getJob().getPostedBy().getUserId().equals(actorUserId)) {
                throw new SecurityException("Not authorized to review this job application.");
            }
            app.setStatus(target);
            return session.merge(app);
        });
    }

    public CommunityPost createCommunityPost(
            Long authorUserId,
            String postType,
            String title,
            String content,
            LocalDate eventDate,
            String location,
            String villageName,
            String district,
            String state
    ) {
        String cleanType = "EVENT".equalsIgnoreCase(postType) ? "EVENT" : "ANNOUNCEMENT";
        String cleanTitle = ValidationUtil.requireText(title, "Title", 150);
        String cleanContent = ValidationUtil.requireText(content, "Content", 2000);
        String cleanLoc = ValidationUtil.optionalText(location, "Location", 200);

        Village village = (villageName != null && !villageName.isBlank())
                ? villageDAO.findOrCreate(villageName, district, state, null)
                : null;

        return HibernateUtil.inTransaction(session -> {
            User author = session.get(User.class, authorUserId);
            if (author == null) {
                throw new IllegalArgumentException("Author not found.");
            }
            if (!SecurityUtil.ROLE_ADMIN.equals(author.getRole())
                    && !SecurityUtil.ROLE_VENDOR.equals(author.getRole())) {
                throw new SecurityException("Only admins or vendors can publish community announcements or events.");
            }
            CommunityPost post = new CommunityPost();
            post.setAuthor(author);
            post.setVillage(village != null ? village : author.getVillage());
            post.setPostType(cleanType);
            post.setTitle(cleanTitle);
            post.setContent(cleanContent);
            post.setEventDate(eventDate);
            post.setLocation(cleanLoc);
            post.setActive(true);
            session.persist(post);
            return post;
        });
    }

    public List<Service> listActiveServices(String category) {
        return ecosystemDAO.findActiveServices(category);
    }

    public List<Service> listProviderServices(Long providerId) {
        return ecosystemDAO.findServicesByProvider(providerId);
    }

    public List<ServiceBooking> listCustomerBookings(Long customerId) {
        return ecosystemDAO.findBookingsByCustomer(customerId);
    }

    public List<ServiceBooking> listProviderBookings(Long providerId) {
        return ecosystemDAO.findBookingsForProvider(providerId);
    }

    public List<Job> listActiveJobs(String jobType) {
        return ecosystemDAO.findActiveJobs(jobType);
    }

    public List<JobApplication> listApplicantApplications(Long applicantId) {
        return ecosystemDAO.findApplicationsByApplicant(applicantId);
    }

    public List<JobApplication> listPosterApplications(Long posterId) {
        return ecosystemDAO.findApplicationsForPoster(posterId);
    }

    public List<CommunityPost> listCommunityPosts(String postType) {
        return ecosystemDAO.findCommunityPosts(postType);
    }
}
