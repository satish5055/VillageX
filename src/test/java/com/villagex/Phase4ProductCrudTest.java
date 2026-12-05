package com.villagex;

import com.villagex.dao.BusinessDAO;
import com.villagex.dao.ProductCategoryDAO;
import com.villagex.dao.ProductDAO;
import com.villagex.dao.UserDAO;
import com.villagex.dao.VendorApplicationDAO;
import com.villagex.dao.VillageDAO;
import com.villagex.model.Product;
import com.villagex.model.User;
import com.villagex.model.VendorApplication;
import com.villagex.service.AuthService;
import com.villagex.service.EmailService;
import com.villagex.service.ProductService;
import com.villagex.service.VendorService;
import com.villagex.util.HibernateUtil;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class Phase4ProductCrudTest {

    private static SessionFactory testFactory;
    private static AuthService authService;
    private static VendorService vendorService;
    private static ProductService productService;
    private static ProductDAO productDAO;

    @BeforeAll
    static void initDb() {
        Configuration cfg = new Configuration().configure();
        cfg.setProperty("hibernate.connection.driver_class", "org.h2.Driver");
        cfg.setProperty("hibernate.connection.url", "jdbc:h2:mem:villagex_phase4;DB_CLOSE_DELAY=-1");
        cfg.setProperty("hibernate.connection.username", "sa");
        cfg.setProperty("hibernate.connection.password", "");
        cfg.setProperty("hibernate.dialect", "org.hibernate.dialect.H2Dialect");
        cfg.setProperty("hibernate.hbm2ddl.auto", "create-drop");
        cfg.setProperty("hibernate.show_sql", "false");
        testFactory = cfg.buildSessionFactory();
        HibernateUtil.setSessionFactoryForTesting(testFactory);

        UserDAO userDAO = new UserDAO();
        VillageDAO villageDAO = new VillageDAO();
        BusinessDAO businessDAO = new BusinessDAO();
        VendorApplicationDAO appDAO = new VendorApplicationDAO();
        productDAO = new ProductDAO();
        ProductCategoryDAO categoryDAO = new ProductCategoryDAO();

        authService = new AuthService(userDAO, villageDAO, new EmailService());
        vendorService = new VendorService(userDAO, villageDAO, businessDAO, appDAO);
        productService = new ProductService(productDAO, businessDAO, categoryDAO);
    }

    @AfterAll
    static void tearDown() {
        HibernateUtil.shutdown();
    }

    @Test
    void onlyApprovedVendorsCanPublishAndManageOwnedProducts() {
        User admin = authService.createAdmin("Admin User", "admin4@villagex.test", "AdminPass123");

        VendorApplication vendorApp1 = vendorService.registerVendor(
                "Gopal Farmer", "9876543212", "gopal@village.in", "GopalPass1",
                "Madhopur", "Gorakhpur", "UP", "273003",
                "Gopal Organic Farm", "Agriculture & Produce", "AGRICULTURE",
                "Plot 12, East Road", "Organic wheat and vegetables", null
        );
        Long vendor1Id = vendorApp1.getApplicant().getUserId();

        // Pending vendor cannot create product
        assertThrows(IllegalStateException.class, () ->
                productService.createProduct(
                        vendor1Id, "Organic Wheat", "Desi wheat", "Grains & Pulses",
                        "AGRICULTURE", new BigDecimal("60.00"), BigDecimal.ZERO, 50, "1 kg", true, List.of()
                )
        );

        // Approve vendor
        vendorService.reviewApplication(vendorApp1.getApplicationId(), admin.getUserId(), true, "Verified");

        Product created = productService.createProduct(
                vendor1Id, "Organic Wheat", "Stone-ground village wheat", "Grains & Pulses",
                "AGRICULTURE", new BigDecimal("100.00"), new BigDecimal("10.00"), 25, "1 kg", true,
                List.of("product-images/wheat.jpg")
        );
        assertNotNull(created.getProductId());
        assertEquals(new BigDecimal("90.00"), created.getEffectivePrice());
        assertEquals("product-images/wheat.jpg", created.getPrimaryImagePath());

        // Visible in active marketplace
        assertEquals(1, productDAO.findActive().size());

        // Another vendor cannot modify or delete vendor1's product
        VendorApplication vendorApp2 = vendorService.registerVendor(
                "Other Vendor", "9876543213", "other@village.in", "OtherPass1",
                "Madhopur", "Gorakhpur", "UP", "273003",
                "Other Shop", "Grocery & Kirana", "GENERAL", "Main Bazar", "Groceries", null
        );
        Long vendor2Id = vendorApp2.getApplicant().getUserId();
        assertThrows(SecurityException.class, () ->
                productService.updateStock(vendor2Id, false, created.getProductId(), 0)
        );
        assertThrows(SecurityException.class, () ->
                productService.deleteProduct(vendor2Id, false, created.getProductId())
        );

        // Stock update & edit work for owner
        Product updatedStock = productService.updateStock(vendor1Id, false, created.getProductId(), 0);
        assertEquals("OUT_OF_STOCK", updatedStock.getProductStatus());

        Product edited = productService.updateProduct(
                vendor1Id, false, created.getProductId(),
                "Desi Sharbati Wheat", "Fresh harvest", "Grains & Pulses", "AGRICULTURE",
                new BigDecimal("120.00"), new BigDecimal("5.00"), 15, "2 kg", true, List.of()
        );
        assertEquals("Desi Sharbati Wheat", edited.getProductName());
        assertEquals(new BigDecimal("114.00"), edited.getEffectivePrice());

        // Delete removes product
        productService.deleteProduct(vendor1Id, false, created.getProductId());
        assertTrue(productDAO.findActive().isEmpty());
    }
}
