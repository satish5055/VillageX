package com.villagex;

import com.villagex.dao.BusinessDAO;
import com.villagex.dao.ProductCategoryDAO;
import com.villagex.dao.ProductDAO;
import com.villagex.dao.ReviewDAO;
import com.villagex.dao.UserDAO;
import com.villagex.dao.VendorApplicationDAO;
import com.villagex.dao.VillageDAO;
import com.villagex.dao.WishlistDAO;
import com.villagex.model.Product;
import com.villagex.model.User;
import com.villagex.model.VendorApplication;
import com.villagex.service.AuthService;
import com.villagex.service.EmailService;
import com.villagex.service.MarketplaceService;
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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class Phase5MarketplaceTest {

    private static SessionFactory testFactory;
    private static AuthService authService;
    private static VendorService vendorService;
    private static ProductService productService;
    private static MarketplaceService marketplaceService;

    @BeforeAll
    static void initDb() {
        Configuration cfg = new Configuration().configure();
        cfg.setProperty("hibernate.connection.driver_class", "org.h2.Driver");
        cfg.setProperty("hibernate.connection.url", "jdbc:h2:mem:villagex_phase5;DB_CLOSE_DELAY=-1");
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
        ProductDAO productDAO = new ProductDAO();
        ProductCategoryDAO categoryDAO = new ProductCategoryDAO();

        authService = new AuthService(userDAO, villageDAO, new EmailService());
        vendorService = new VendorService(userDAO, villageDAO, businessDAO, appDAO);
        productService = new ProductService(productDAO, businessDAO, categoryDAO);
        marketplaceService = new MarketplaceService(productDAO, new WishlistDAO(), new ReviewDAO());
    }

    @AfterAll
    static void tearDown() {
        HibernateUtil.shutdown();
    }

    @Test
    void searchFilterSortWishlistAndReviewsWork() {
        User admin = authService.createAdmin("Market Admin", "admin5@villagex.test", "AdminPass123");
        User customer = authService.registerCustomer(
                "Anil Kumar", "anil@village.in", "9876543299", "AnilPass1",
                "Rampur", "Gorakhpur", "UP", "273001"
        );

        VendorApplication vendorApp = vendorService.registerVendor(
                "Lakshmi Dairy", "9876543288", "lakshmi@village.in", "LakshmiPass1",
                "Rampur", "Gorakhpur", "UP", "273001",
                "Lakshmi Pure Dairy", "Dairy & Livestock", "DAIRY",
                "Ward 2", "Pure A2 milk and ghee", null
        );
        vendorService.reviewApplication(vendorApp.getApplicationId(), admin.getUserId(), true, "Approved");
        Long vendorId = vendorApp.getApplicant().getUserId();

        Product milk = productService.createProduct(
                vendorId, "Fresh Cow Milk", "Morning farm milk", "Milk & Dairy Products", "DAIRY",
                new BigDecimal("60.00"), BigDecimal.ZERO, 30, "1 litre", true, List.of()
        );
        Product ghee = productService.createProduct(
                vendorId, "Desi A2 Ghee", "Hand-churned bilona ghee", "Milk & Dairy Products", "DAIRY",
                new BigDecimal("950.00"), new BigDecimal("5.00"), 10, "1 kg", true, List.of()
        );
        Product hidden = productService.createProduct(
                vendorId, "Draft Paneer", "Inactive draft", "Milk & Dairy Products", "DAIRY",
                new BigDecimal("320.00"), BigDecimal.ZERO, 5, "1 kg", false, List.of()
        );

        // Inactive product must not appear in marketplace
        assertNull(marketplaceService.getVisibleProduct(hidden.getProductId()));
        assertEquals(2, marketplaceService.countProducts(null, null, null, null));

        // Search + Price Asc/Desc sorting
        List<Product> asc = marketplaceService.searchProducts(null, "Milk & Dairy Products", "DAIRY", "Rampur", "price_asc", 1, 10);
        assertEquals(2, asc.size());
        assertEquals(milk.getProductId(), asc.get(0).getProductId());

        List<Product> desc = marketplaceService.searchProducts("Ghee", null, null, null, "price_desc", 1, 10);
        assertEquals(1, desc.size());
        assertEquals(ghee.getProductId(), desc.get(0).getProductId());

        // Wishlist toggle
        assertTrue(marketplaceService.toggleWishlist(customer.getUserId(), ghee.getProductId()));
        assertTrue(marketplaceService.isInWishlist(customer.getUserId(), ghee.getProductId()));
        assertEquals(1, marketplaceService.getWishlist(customer.getUserId()).size());
        assertFalse(marketplaceService.toggleWishlist(customer.getUserId(), ghee.getProductId()));
        assertFalse(marketplaceService.isInWishlist(customer.getUserId(), ghee.getProductId()));

        // Review submission & update
        marketplaceService.submitReview(customer.getUserId(), ghee.getProductId(), 5, "Authentic bilona aroma!");
        marketplaceService.submitReview(customer.getUserId(), ghee.getProductId(), 4, "Very good quality.");
        assertEquals(1, marketplaceService.getReviews(ghee.getProductId()).size());
        assertEquals(4.0, marketplaceService.getAverageRating(ghee.getProductId()));
    }
}
