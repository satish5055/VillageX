package com.villagex;

import com.villagex.dao.BusinessDAO;
import com.villagex.dao.EcosystemDAO;
import com.villagex.dao.UserDAO;
import com.villagex.dao.VillageDAO;
import com.villagex.model.CommunityPost;
import com.villagex.model.Job;
import com.villagex.model.JobApplication;
import com.villagex.model.Service;
import com.villagex.model.ServiceBooking;
import com.villagex.model.User;
import com.villagex.service.AuthService;
import com.villagex.service.EcosystemService;
import com.villagex.service.EmailService;
import com.villagex.util.HibernateUtil;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class Phase9EcosystemTest {

    private static SessionFactory testFactory;
    private static AuthService authService;
    private static EcosystemService ecosystemService;

    @BeforeAll
    static void initDb() {
        Configuration cfg = new Configuration().configure();
        cfg.setProperty("hibernate.connection.driver_class", "org.h2.Driver");
        cfg.setProperty("hibernate.connection.url", "jdbc:h2:mem:villagex_phase9;DB_CLOSE_DELAY=-1");
        cfg.setProperty("hibernate.connection.username", "sa");
        cfg.setProperty("hibernate.connection.password", "");
        cfg.setProperty("hibernate.dialect", "org.hibernate.dialect.H2Dialect");
        cfg.setProperty("hibernate.hbm2ddl.auto", "create-drop");
        cfg.setProperty("hibernate.show_sql", "false");
        testFactory = cfg.buildSessionFactory();
        HibernateUtil.setSessionFactoryForTesting(testFactory);

        UserDAO userDAO = new UserDAO();
        VillageDAO villageDAO = new VillageDAO();
        authService = new AuthService(userDAO, villageDAO, new EmailService());
        ecosystemService = new EcosystemService(new EcosystemDAO(), new BusinessDAO(), villageDAO);
    }

    @AfterAll
    static void tearDown() {
        HibernateUtil.shutdown();
    }

    @Test
    void localServicesJobApplicationsAndCommunityAnnouncementsWork() {
        User admin = authService.createAdmin("Admin9", "admin9@villagex.test", "AdminPass123");
        User customer = authService.registerCustomer(
                "Deepak", "deepak@village.in", "9876543999", "DeepakPass1",
                "Pipra", "Gorakhpur", "UP", "273006"
        );

        // Local Service & Booking
        Service service = ecosystemService.createService(
                admin.getUserId(), "Solar Pump Repair", "MECHANIC", "Water pump & solar motor repair",
                new BigDecimal("350.00"), "PER_VISIT", "9876543888", "Pipra", "Gorakhpur", "UP"
        );
        ServiceBooking booking = ecosystemService.bookService(
                customer.getUserId(), service.getServiceId(), LocalDate.now().plusDays(1),
                "Ward 2, Pipra", "9876543999", "Pump inverter fault"
        );
        assertEquals("REQUESTED", booking.getBookingStatus());
        ServiceBooking confirmed = ecosystemService.updateBookingStatus(
                admin.getUserId(), true, booking.getBookingId(), "CONFIRMED"
        );
        assertEquals("CONFIRMED", confirmed.getBookingStatus());

        // Job & Application (duplicate prevented)
        Job job = ecosystemService.createJob(
                admin.getUserId(), "Dairy Cold Chain Assistant", "FULL_TIME", "Dairy Operations",
                "Assist with morning milk collection", "₹12,000/month", 2, "Pipra", "Gorakhpur", "UP"
        );
        JobApplication app = ecosystemService.applyForJob(
                customer.getUserId(), job.getJobId(), "9876543999", "Milk testing & billing", "Available immediately"
        );
        assertEquals("APPLIED", app.getStatus());
        assertThrows(IllegalArgumentException.class, () ->
                ecosystemService.applyForJob(customer.getUserId(), job.getJobId(), "9876543999", "Dup", null)
        );
        JobApplication shortlisted = ecosystemService.updateJobApplicationStatus(
                admin.getUserId(), true, app.getApplicationId(), "SHORTLISTED"
        );
        assertEquals("SHORTLISTED", shortlisted.getStatus());

        // Community post (customer cannot post; admin can)
        assertThrows(SecurityException.class, () ->
                ecosystemService.createCommunityPost(
                        customer.getUserId(), "ANNOUNCEMENT", "Test", "Body", null, null, "Pipra", "GKP", "UP"
                )
        );
        CommunityPost post = ecosystemService.createCommunityPost(
                admin.getUserId(), "EVENT", "Kisan Mela 2026", "Annual village agri & craft fair",
                LocalDate.now().plusDays(10), "Panchayat Ground", "Pipra", "Gorakhpur", "UP"
        );
        assertEquals("EVENT", post.getPostType());
        assertEquals(1, ecosystemService.listCommunityPosts("EVENT").size());
    }
}
