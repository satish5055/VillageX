package com.villagex;

import com.villagex.dao.UserDAO;
import com.villagex.dao.VillageDAO;
import com.villagex.model.User;
import com.villagex.service.AuthService;
import com.villagex.service.EmailService;
import com.villagex.util.HibernateUtil;
import com.villagex.util.SecurityUtil;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mindrot.jbcrypt.BCrypt;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class Phase2AuthTest {

    private static SessionFactory testFactory;
    private static AuthService authService;
    private static UserDAO userDAO;

    @BeforeAll
    static void initDb() {
        Configuration cfg = new Configuration().configure();
        cfg.setProperty("hibernate.connection.driver_class", "org.h2.Driver");
        cfg.setProperty("hibernate.connection.url", "jdbc:h2:mem:villagex_phase2;DB_CLOSE_DELAY=-1");
        cfg.setProperty("hibernate.connection.username", "sa");
        cfg.setProperty("hibernate.connection.password", "");
        cfg.setProperty("hibernate.dialect", "org.hibernate.dialect.H2Dialect");
        cfg.setProperty("hibernate.hbm2ddl.auto", "create-drop");
        cfg.setProperty("hibernate.show_sql", "false");
        testFactory = cfg.buildSessionFactory();
        HibernateUtil.setSessionFactoryForTesting(testFactory);

        userDAO = new UserDAO();
        authService = new AuthService(userDAO, new VillageDAO(), new EmailService());
    }

    @AfterAll
    static void tearDown() {
        HibernateUtil.shutdown();
    }

    @Test
    void customerRegistrationProfileUpdateAndChangePasswordWork() {
        User created = authService.registerCustomer(
                "Asha Devi",
                "asha@village.in",
                "9876543210",
                "InitialPass123",
                "Rampur",
                "Gorakhpur",
                "Uttar Pradesh",
                "273001"
        );
        assertNotNull(created.getUserId());
        assertEquals("CUSTOMER", created.getRole());
        assertEquals("ACTIVE", created.getStatus());
        assertNotNull(created.getVillage());
        assertEquals("Rampur", created.getVillage().getVillageName());

        User updated = authService.updateProfile(
                created.getUserId(),
                "Asha Verma",
                "9123456789",
                "Sitapur",
                "Lucknow",
                "Uttar Pradesh",
                "226001"
        );
        assertEquals("Asha Verma", updated.getFullName());
        assertEquals("9123456789", updated.getMobileNumber());
        assertEquals("Sitapur", updated.getVillage().getVillageName());

        assertThrows(IllegalArgumentException.class,
                () -> authService.changePassword(created.getUserId(), "WrongPass", "NewPass123"));

        authService.changePassword(created.getUserId(), "InitialPass123", "UpdatedPass456");
        assertNull(authService.login("asha@village.in", "InitialPass123"));
        assertNotNull(authService.login("asha@village.in", "UpdatedPass456"));
    }

    @Test
    void accountSuspensionBlocksLoginAndAdminCannotSelfSuspend() {
        User admin = authService.createAdmin("Super Admin", "admin@villagex.test", "AdminPass123");
        User member = authService.registerCustomer(
                "Karan Singh", "karan@village.in", "9876500001", "MemberPass1", null, null, null, null
        );

        assertThrows(IllegalArgumentException.class,
                () -> authService.updateAccountStatus(admin.getUserId(), "SUSPENDED", admin.getUserId()));

        authService.updateAccountStatus(member.getUserId(), "SUSPENDED", admin.getUserId());
        AuthService.AuthOutcome suspendedOutcome = authService.authenticate("karan@village.in", "MemberPass1");
        assertFalse(suspendedOutcome.isSuccess());
        assertTrue(suspendedOutcome.error().toLowerCase().contains("suspended"));
        assertNull(authService.login("karan@village.in", "MemberPass1"));

        authService.updateAccountStatus(member.getUserId(), "ACTIVE", admin.getUserId());
        assertTrue(authService.authenticate("karan@village.in", "MemberPass1").isSuccess());
    }

    @Test
    void passwordResetTokenHashFlowAndUnconfiguredSmtpHonesty() {
        User user = authService.registerCustomer(
                "Meera Patel", "meera@village.in", null, "OldPass123", null, null, null, null
        );

        // Without SMTP configured, initiatePasswordReset must honestly report smtpConfigured = false
        AuthService.PasswordResetResult noSmtp =
                authService.initiatePasswordReset("meera@village.in", "http://localhost:8080/VillageX/reset-password");
        assertFalse(noSmtp.smtpConfigured());
        assertFalse(noSmtp.emailSent());

        // Verify token hash verification & reset expiry logic directly
        String rawToken = SecurityUtil.generateSecureToken();
        user.setResetTokenHash(SecurityUtil.sha256Hex(rawToken));
        user.setResetTokenExpiresAt(java.time.LocalDateTime.now().plusMinutes(15));
        userDAO.update(user);

        assertTrue(authService.isResetTokenValid(rawToken));
        authService.resetPassword(rawToken, "BrandNewPass99");
        assertFalse(authService.isResetTokenValid(rawToken));

        User reloaded = userDAO.findByEmail("meera@village.in");
        assertNotEquals(user.getPasswordHash(), reloaded.getPasswordHash());
        assertTrue(BCrypt.checkpw("BrandNewPass99", reloaded.getPasswordHash()));
    }

    @Test
    void roleDashboardRoutingMatchesAllFourRoles() {
        assertEquals("/admin/dashboard", SecurityUtil.dashboardPathForRole(SecurityUtil.ROLE_ADMIN));
        assertEquals("/vendor/dashboard", SecurityUtil.dashboardPathForRole(SecurityUtil.ROLE_VENDOR));
        assertEquals("/delivery/dashboard", SecurityUtil.dashboardPathForRole(SecurityUtil.ROLE_DELIVERY_PARTNER));
        assertEquals("/customer/dashboard", SecurityUtil.dashboardPathForRole(SecurityUtil.ROLE_CUSTOMER));
    }
}
