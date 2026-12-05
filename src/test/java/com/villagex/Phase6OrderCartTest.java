package com.villagex;

import com.villagex.dao.AddressDAO;
import com.villagex.dao.BusinessDAO;
import com.villagex.dao.CartDAO;
import com.villagex.dao.OrderDAO;
import com.villagex.dao.ProductCategoryDAO;
import com.villagex.dao.ProductDAO;
import com.villagex.dao.UserDAO;
import com.villagex.dao.VendorApplicationDAO;
import com.villagex.dao.VillageDAO;
import com.villagex.model.Address;
import com.villagex.model.CustomerOrder;
import com.villagex.model.Product;
import com.villagex.model.User;
import com.villagex.model.VendorApplication;
import com.villagex.service.AuthService;
import com.villagex.service.EmailService;
import com.villagex.service.OrderService;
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

class Phase6OrderCartTest {

    private static SessionFactory testFactory;
    private static AuthService authService;
    private static VendorService vendorService;
    private static ProductService productService;
    private static OrderService orderService;
    private static ProductDAO productDAO;

    @BeforeAll
    static void initDb() {
        Configuration cfg = new Configuration().configure();
        cfg.setProperty("hibernate.connection.driver_class", "org.h2.Driver");
        cfg.setProperty("hibernate.connection.url", "jdbc:h2:mem:villagex_phase6;DB_CLOSE_DELAY=-1");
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
        orderService = new OrderService(new CartDAO(), new AddressDAO(), new OrderDAO());
    }

    @AfterAll
    static void tearDown() {
        HibernateUtil.shutdown();
    }

    @Test
    void multiVendorCheckoutDeductsStockAndCancellationRestoresStock() {
        User admin = authService.createAdmin("Order Admin", "admin6@villagex.test", "AdminPass123");
        User customer = authService.registerCustomer(
                "Priya Sharma", "priya@village.in", "9876543255", "PriyaPass1",
                "Belwa", "Gorakhpur", "UP", "273004"
        );

        VendorApplication v1 = vendorService.registerVendor(
                "Vendor A", "9876500011", "va@village.in", "PassWord1",
                "Belwa", "Gorakhpur", "UP", "273004",
                "Kisan Store", "Agriculture & Produce", "AGRICULTURE", "Main Road", null, null
        );
        VendorApplication v2 = vendorService.registerVendor(
                "Vendor B", "9876500022", "vb@village.in", "PassWord2",
                "Belwa", "Gorakhpur", "UP", "273004",
                "Mahila Crafts", "Handicrafts & Textiles", "WOMEN_ENTREPRENEUR", "Market Square", null, null
        );
        vendorService.reviewApplication(v1.getApplicationId(), admin.getUserId(), true, "OK");
        vendorService.reviewApplication(v2.getApplicationId(), admin.getUserId(), true, "OK");

        Product p1 = productService.createProduct(
                v1.getApplicant().getUserId(), "Basmati Rice", "Aged rice", "Grains & Pulses", "AGRICULTURE",
                new BigDecimal("100.00"), new BigDecimal("10.00"), 10, "1 kg", true, List.of()
        );
        Product p2 = productService.createProduct(
                v2.getApplicant().getUserId(), "Bamboo Basket", "Handwoven", "Handicrafts & Textiles", "WOMEN_ENTREPRENEUR",
                new BigDecimal("600.00"), BigDecimal.ZERO, 4, "1 piece", true, List.of()
        );

        Address addr = orderService.saveAddress(
                customer.getUserId(), "Priya Sharma", "9876543255",
                "House 14, Ward 3", null, "Belwa", "Gorakhpur", "UP", "273004", true
        );

        // Cart validation prevents exceeding stock
        assertThrows(IllegalArgumentException.class,
                () -> orderService.addToCart(customer.getUserId(), p2.getProductId(), 5));

        orderService.addToCart(customer.getUserId(), p1.getProductId(), 2); // net 180 + 30 delivery = 210
        orderService.addToCart(customer.getUserId(), p2.getProductId(), 1); // net 600 + 0 delivery = 600

        List<CustomerOrder> placed = orderService.placeOrder(customer.getUserId(), addr.getAddressId(), "COD");
        assertEquals(2, placed.size());
        assertTrue(orderService.getCart(customer.getUserId()).getItems().isEmpty());

        CustomerOrder order1 = placed.stream()
                .filter(o -> o.getBusiness().getBusinessId().equals(v1.getBusiness().getBusinessId()))
                .findFirst().orElseThrow();
        CustomerOrder order2 = placed.stream()
                .filter(o -> o.getBusiness().getBusinessId().equals(v2.getBusiness().getBusinessId()))
                .findFirst().orElseThrow();

        assertNotNull(order1.getOrderNumber());
        assertEquals(new BigDecimal("200.00"), order1.getSubtotalAmount());
        assertEquals(new BigDecimal("20.00"), order1.getDiscountAmount());
        assertEquals(new BigDecimal("30.00"), order1.getDeliveryFee());
        assertEquals(new BigDecimal("210.00"), order1.getTotalAmount());

        assertEquals(new BigDecimal("0.00"), order2.getDeliveryFee());
        assertEquals(new BigDecimal("600.00"), order2.getTotalAmount());

        // Stock deducted atomically
        assertEquals(8, productDAO.findById(p1.getProductId()).getStockQuantity());
        assertEquals(3, productDAO.findById(p2.getProductId()).getStockQuantity());

        // Cancel order1 -> stock restored to 10
        CustomerOrder cancelled = orderService.cancelOrderByCustomer(customer.getUserId(), order1.getOrderId(), "Ordered by mistake");
        assertEquals("CANCELLED", cancelled.getOrderStatus());
        assertEquals(10, productDAO.findById(p1.getProductId()).getStockQuantity());

        // Vendor2 advances order2 through status workflow
        orderService.updateOrderStatus(v2.getApplicant().getUserId(), false, order2.getOrderId(), "CONFIRMED");
        orderService.updateOrderStatus(v2.getApplicant().getUserId(), false, order2.getOrderId(), "PACKED");
        CustomerOrder delivered = orderService.updateOrderStatus(v2.getApplicant().getUserId(), false, order2.getOrderId(), "DELIVERED");
        assertEquals("DELIVERED", delivered.getOrderStatus());
        assertEquals("PAID", delivered.getPaymentStatus());
    }
}
