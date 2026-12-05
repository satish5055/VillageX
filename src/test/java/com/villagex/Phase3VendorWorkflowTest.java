package com.villagex;

import com.villagex.dao.BusinessDAO;
import com.villagex.dao.UserDAO;
import com.villagex.dao.VendorApplicationDAO;
import com.villagex.dao.VillageDAO;
import com.villagex.model.Business;
import com.villagex.model.User;
import com.villagex.model.VendorApplication;
import com.villagex.service.AuthService;
import com.villagex.service.EmailService;
import com.villagex.service.VendorService;
import com.villagex.util.HibernateUtil;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class Phase3VendorWorkflowTest {

    private static SessionFactory testFactory;
    private static VendorService vendorService;
    private static AuthService authService;
    private static BusinessDAO businessDAO;

    @BeforeAll
    static void initDb() {
        Configuration cfg = new Configuration().configure();
        cfg.setProperty("hibernate.connection.driver_class", "org.h2.Driver");
        cfg.setProperty("hibernate.connection.url", "jdbc:h2:mem:villagex_phase3;DB_CLOSE_DELAY=-1");
        cfg.setProperty("hibernate.connection.username", "sa");
        cfg.setProperty("hibernate.connection.password", "");
        cfg.setProperty("hibernate.dialect", "org.hibernate.dialect.H2Dialect");
        cfg.setProperty("hibernate.hbm2ddl.auto", "create-drop");
        cfg.setProperty("hibernate.show_sql", "false");
        testFactory = cfg.buildSessionFactory();
        HibernateUtil.setSessionFactoryForTesting(testFactory);

        UserDAO userDAO = new UserDAO();
        VillageDAO villageDAO = new VillageDAO();
        businessDAO = new BusinessDAO();
        VendorApplicationDAO appDAO = new VendorApplicationDAO();
        vendorService = new VendorService(userDAO, villageDAO, businessDAO, appDAO);
        authService = new AuthService(userDAO, villageDAO, new EmailService());
    }

    @AfterAll
    static void tearDown() {
        HibernateUtil.shutdown();
    }

    @Test
    void vendorOnboardingAdminApprovalRejectionAndResubmissionWork() {
        User admin = authService.createAdmin("Verifier Admin", "verifier@villagex.test", "AdminPass123");

        VendorApplication app = vendorService.registerVendor(
                "Sunita Devi",
                "9876543211",
                "sunita@village.in",
                "SunitaPass1",
                "Bela",
                "Gorakhpur",
                "Uttar Pradesh",
                "273002",
                "Sunita Handicrafts",
                "Handicrafts & Artisan",
                "WOMEN_ENTREPRENEUR",
                "Ward 4, Near Panchayat Bhawan",
                "Handmade bamboo baskets and weaves",
                "vendor-docs/sample-doc.pdf"
        );

        assertNotNull(app.getApplicationId());
        assertEquals("PENDING", app.getStatus());
        assertEquals("PENDING", app.getBusiness().getVerificationStatus());
        assertEquals("WOMEN_ENTREPRENEUR", app.getBusiness().getEcosystemCategory());

        // Rejection without reason must fail
        assertThrows(IllegalArgumentException.class,
                () -> vendorService.reviewApplication(app.getApplicationId(), admin.getUserId(), false, "   "));

        // Reject with reason
        vendorService.reviewApplication(app.getApplicationId(), admin.getUserId(), false, "Please upload clearer ID proof");
        Business rejectedBiz = businessDAO.findById(app.getBusiness().getBusinessId());
        assertEquals("REJECTED", rejectedBiz.getVerificationStatus());
        assertEquals("Please upload clearer ID proof", rejectedBiz.getRejectionReason());

        // Resubmit after updating business profile
        Business resubmitted = vendorService.updateBusinessProfile(
                app.getApplicant().getUserId(),
                rejectedBiz.getBusinessId(),
                "Sunita Bamboo Crafts",
                "Handicrafts & Artisan",
                "WOMEN_ENTREPRENEUR",
                "9876543211",
                "Bela",
                "Gorakhpur",
                "Uttar Pradesh",
                "273002",
                "Ward 4, Main Road",
                "Updated craft catalog",
                "vendor-docs/updated-doc.pdf",
                true
        );
        assertEquals("PENDING", resubmitted.getVerificationStatus());
        assertNull(resubmitted.getRejectionReason());

        // Approve latest application
        vendorService.reviewBusinessDirectly(resubmitted.getBusinessId(), admin.getUserId(), true, "Verified locally");
        Business approved = businessDAO.findById(resubmitted.getBusinessId());
        assertEquals("APPROVED", approved.getVerificationStatus());
        assertTrue(approved.isApproved());
    }
}
