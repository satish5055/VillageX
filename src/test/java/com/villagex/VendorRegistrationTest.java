package com.villagex;

import com.villagex.dao.UserDAO;
import com.villagex.model.Business;
import com.villagex.model.User;
import com.villagex.service.AuthService;
import org.hibernate.boot.Metadata;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.hibernate.cfg.Configuration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mindrot.jbcrypt.BCrypt;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VendorRegistrationTest {

    private InMemoryUserDAO userDAO;
    private AuthService authService;

    @BeforeEach
    void setUp() {
        userDAO = new InMemoryUserDAO();
        authService = new AuthService(userDAO);
    }

    @Test
    void newVendorRegistrationSavesVendorAndPendingBusinessWithRelationship() {
        authService.registerVendor(
                "  Ramesh Kumar  ",
                "Ramesh@Village.in ",
                "StrongPass123",
                "  Kisan Fresh Mart ",
                "Agriculture & Produce",
                "Fresh organic vegetables and grains"
        );

        User savedUser = userDAO.findByEmail("ramesh@village.in");
        assertNotNull(savedUser);
        assertEquals("Ramesh Kumar", savedUser.getFullName());
        assertEquals("ramesh@village.in", savedUser.getEmail());
        // Case 5: User role must be VENDOR
        assertEquals("VENDOR", savedUser.getRole());
        // Case 4: Password must be BCrypt hashed
        assertNotEquals("StrongPass123", savedUser.getPasswordHash());
        assertTrue(BCrypt.checkpw("StrongPass123", savedUser.getPasswordHash()));

        // Case 6 & 7: Business status PENDING and owner relationship preserved
        assertEquals(1, userDAO.savedBusinesses.size());
        Business savedBusiness = userDAO.savedBusinesses.get(0);
        assertEquals("Kisan Fresh Mart", savedBusiness.getBusinessName());
        assertEquals("Agriculture & Produce", savedBusiness.getBusinessType());
        assertEquals("Fresh organic vegetables and grains", savedBusiness.getDescription());
        assertEquals("PENDING", savedBusiness.getVerificationStatus());
        assertSame(savedUser, savedBusiness.getOwner());
        assertTrue(savedUser.getBusinesses().contains(savedBusiness));
    }

    @Test
    void duplicateEmailIsRejectedForVendorRegistration() {
        authService.registerVendor(
                "Vendor One",
                "dup@villagex.com",
                "Password123",
                "Shop One",
                "Grocery & Kirana",
                null
        );

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                authService.registerVendor(
                        "Vendor Two",
                        "DUP@villagex.com",
                        "Password456",
                        "Shop Two",
                        "Dairy & Livestock",
                        "Milk products"
                )
        );
        assertTrue(ex.getMessage().toLowerCase().contains("already registered"));
        assertEquals(1, userDAO.savedBusinesses.size());
    }

    @Test
    void invalidVendorInputsAreRejectedWithoutPartialSaves() {
        assertThrows(IllegalArgumentException.class, () ->
                authService.registerVendor("", "a@b.com", "Password123", "Shop", "Grocery", null));
        assertThrows(IllegalArgumentException.class, () ->
                authService.registerVendor("Owner", "not-an-email", "Password123", "Shop", "Grocery", null));
        assertThrows(IllegalArgumentException.class, () ->
                authService.registerVendor("Owner", "a@b.com", "short", "Shop", "Grocery", null));
        assertThrows(IllegalArgumentException.class, () ->
                authService.registerVendor("Owner", "a@b.com", "        ", "Shop", "Grocery", null));
        assertThrows(IllegalArgumentException.class, () ->
                authService.registerVendor("Owner", "a@b.com", "Password123", "   ", "Grocery", null));
        assertThrows(IllegalArgumentException.class, () ->
                authService.registerVendor("Owner", "a@b.com", "Password123", "Shop", "", null));
        assertThrows(IllegalArgumentException.class, () ->
                authService.registerVendor("Owner", "a@b.com", "Password123", "Shop", "Grocery", "x".repeat(1001)));

        assertTrue(userDAO.usersByEmail.isEmpty());
        assertTrue(userDAO.savedBusinesses.isEmpty());
    }

    @Test
    void existingCustomerRegistrationAndLoginContinueWorking() {
        authService.register("Sita Devi", "sita@villagex.com", "CustomerPass1");

        User customer = userDAO.findByEmail("sita@villagex.com");
        assertNotNull(customer);
        assertEquals("CUSTOMER", customer.getRole());

        User loggedInCustomer = authService.login("SITA@villagex.com", "CustomerPass1");
        assertNotNull(loggedInCustomer);
        assertEquals("Sita Devi", loggedInCustomer.getFullName());
        assertNull(authService.login("sita@villagex.com", "WrongPass"));
        assertNull(authService.login(null, null));

        // Also verify a newly registered vendor can log in
        authService.registerVendor(
                "Mohan Lal",
                "mohan@villagex.com",
                "VendorPass1",
                "Mohan Dairy",
                "Dairy & Livestock",
                "Pure buffalo milk"
        );
        User loggedInVendor = authService.login("mohan@villagex.com", "VendorPass1");
        assertNotNull(loggedInVendor);
        assertEquals("VENDOR", loggedInVendor.getRole());
    }

    @Test
    void hibernateMappingsForUserAndBusinessAreValid() {
        Configuration cfg = new Configuration().configure();
        var registry = new StandardServiceRegistryBuilder()
                .applySettings(cfg.getProperties())
                .applySetting("hibernate.boot.allow_jdbc_metadata_access", "false")
                .build();
        try {
            MetadataSources sources = new MetadataSources(registry)
                    .addAnnotatedClass(com.villagex.model.Village.class)
                    .addAnnotatedClass(User.class)
                    .addAnnotatedClass(Business.class)
                    .addAnnotatedClass(com.villagex.model.VendorApplication.class)
                    .addAnnotatedClass(com.villagex.model.ProductCategory.class)
                    .addAnnotatedClass(com.villagex.model.Product.class)
                    .addAnnotatedClass(com.villagex.model.ProductImage.class)
                    .addAnnotatedClass(com.villagex.model.Wishlist.class)
                    .addAnnotatedClass(com.villagex.model.Review.class)
                    .addAnnotatedClass(com.villagex.model.Cart.class)
                    .addAnnotatedClass(com.villagex.model.CartItem.class)
                    .addAnnotatedClass(com.villagex.model.Address.class)
                    .addAnnotatedClass(com.villagex.model.CustomerOrder.class)
                    .addAnnotatedClass(com.villagex.model.OrderItem.class)
                    .addAnnotatedClass(com.villagex.model.Payment.class)
                    .addAnnotatedClass(com.villagex.model.DeliveryPartner.class)
                    .addAnnotatedClass(com.villagex.model.Delivery.class)
                    .addAnnotatedClass(com.villagex.model.Service.class)
                    .addAnnotatedClass(com.villagex.model.ServiceBooking.class)
                    .addAnnotatedClass(com.villagex.model.Job.class)
                    .addAnnotatedClass(com.villagex.model.JobApplication.class)
                    .addAnnotatedClass(com.villagex.model.CommunityPost.class)
                    .addAnnotatedClass(com.villagex.model.Notification.class);
            Metadata metadata = sources.buildMetadata();
            var businessEntity = metadata.getEntityBinding(Business.class.getName());
            assertNotNull(businessEntity);
            assertEquals("businesses", businessEntity.getTable().getName());
            assertNotNull(businessEntity.getProperty("owner"));
            assertNotNull(businessEntity.getProperty("verificationStatus"));
        } finally {
            StandardServiceRegistryBuilder.destroy(registry);
        }
    }

    private static final class InMemoryUserDAO extends UserDAO {
        final Map<String, User> usersByEmail = new HashMap<>();
        final List<Business> savedBusinesses = new ArrayList<>();

        @Override
        public User findByEmail(String email) {
            if (email == null || email.isBlank()) {
                return null;
            }
            return usersByEmail.get(email.trim().toLowerCase());
        }

        @Override
        public void save(User user) {
            usersByEmail.put(user.getEmail(), user);
        }

        @Override
        public void saveVendorWithBusiness(User vendor, Business business) {
            vendor.addBusiness(business);
            usersByEmail.put(vendor.getEmail(), vendor);
            savedBusinesses.add(business);
        }
    }
}
