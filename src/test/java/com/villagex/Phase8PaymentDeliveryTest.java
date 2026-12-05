package com.villagex;

import com.villagex.dao.AddressDAO;
import com.villagex.dao.BusinessDAO;
import com.villagex.dao.CartDAO;
import com.villagex.dao.DeliveryDAO;
import com.villagex.dao.OrderDAO;
import com.villagex.dao.PaymentDAO;
import com.villagex.dao.ProductCategoryDAO;
import com.villagex.dao.ProductDAO;
import com.villagex.dao.UserDAO;
import com.villagex.dao.VendorApplicationDAO;
import com.villagex.dao.VillageDAO;
import com.villagex.model.Address;
import com.villagex.model.CustomerOrder;
import com.villagex.model.Delivery;
import com.villagex.model.DeliveryPartner;
import com.villagex.model.Payment;
import com.villagex.model.Product;
import com.villagex.model.User;
import com.villagex.model.VendorApplication;
import com.villagex.service.AuthService;
import com.villagex.service.DeliveryService;
import com.villagex.service.EmailService;
import com.villagex.service.OrderService;
import com.villagex.service.PaymentService;
import com.villagex.service.ProductService;
import com.villagex.service.VendorService;
import com.villagex.util.HibernateUtil;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class Phase8PaymentDeliveryTest {

    private static SessionFactory testFactory;
    private static AuthService authService;
    private static VendorService vendorService;
    private static ProductService productService;
    private static OrderService orderService;
    private static PaymentService paymentService;
    private static DeliveryService deliveryService;

    @BeforeAll
    static void initDb() {
        Configuration cfg = new Configuration().configure();
        cfg.setProperty("hibernate.connection.driver_class", "org.h2.Driver");
        cfg.setProperty("hibernate.connection.url", "jdbc:h2:mem:villagex_phase8;DB_CLOSE_DELAY=-1");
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
        orderService = new OrderService(new CartDAO(), new AddressDAO(), new OrderDAO());
        paymentService = new PaymentService(new PaymentDAO());
        deliveryService = new DeliveryService(new DeliveryDAO(), userDAO, villageDAO);
    }

    @AfterAll
    static void tearDown() {
        HibernateUtil.shutdown();
    }

    @Test
    void razorpaySignatureVerificationOnlinePaymentRefundAndDeliveryWorkflowWork() throws Exception {
        // 1. Test HMAC signature verification
        String orderId = "order_Test123";
        String paymentId = "pay_Test456";
        String secret = "rzp_test_secret_abc";
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        byte[] raw = mac.doFinal((orderId + "|" + paymentId).getBytes(StandardCharsets.UTF_8));
        StringBuilder sig = new StringBuilder();
        for (byte b : raw) {
            sig.append(String.format("%02x", b));
        }
        assertTrue(PaymentService.verifyRazorpaySignatureWithSecret(orderId, paymentId, sig.toString(), secret));
        assertFalse(PaymentService.verifyRazorpaySignatureWithSecret(orderId, paymentId, "tampered", secret));

        // 2. Setup admin, customer, vendor, product, order
        User admin = authService.createAdmin("Admin8", "admin8@villagex.test", "AdminPass123");
        User customer = authService.registerCustomer(
                "Suresh", "suresh@village.in", "9876543000", "SureshPass1",
                "Kauria", "Gorakhpur", "UP", "273005"
        );
        VendorApplication va = vendorService.registerVendor(
                "Radha", "9876543001", "radha@village.in", "RadhaPass1",
                "Kauria", "Gorakhpur", "UP", "273005",
                "Radha Spices", "Homemade Food", "WOMEN_ENTREPRENEUR", "Bazar", null, null
        );
        vendorService.reviewApplication(va.getApplicationId(), admin.getUserId(), true, "OK");
        Product p = productService.createProduct(
                va.getApplicant().getUserId(), "Turmeric Powder", "Pure haldi", "Homemade Food & Pickles",
                "WOMEN_ENTREPRENEUR", new BigDecimal("250.00"), BigDecimal.ZERO, 15, "500 g", true, List.of()
        );
        Address addr = orderService.saveAddress(
                customer.getUserId(), "Suresh", "9876543000", "House 2", null,
                "Kauria", "Gorakhpur", "UP", "273005", true
        );
        orderService.addToCart(customer.getUserId(), p.getProductId(), 2); // 500 -> free delivery
        List<CustomerOrder> orders = orderService.placeOrder(customer.getUserId(), addr.getAddressId(), "ONLINE");
        CustomerOrder placed = orders.get(0);

        // Record verified online payment & refund
        paymentService.recordVerifiedOnlinePayment(customer.getUserId(), placed.getCheckoutReference(), orderId, paymentId);
        List<Payment> custPayments = paymentService.listCustomerPayments(customer.getUserId());
        assertEquals(1, custPayments.size());
        assertEquals("PAID", custPayments.get(0).getPaymentStatus());

        // 3. Delivery partner registration, approval, assignment, and delivery completion
        DeliveryPartner dp = deliveryService.registerDeliveryPartner(
                "Vikram Rider", "9876543009", "vikram@village.in", "VikramPass1",
                "Kauria", "Gorakhpur", "UP", "273005", "MOTORCYCLE", "UP53AB1234", "DL-9988"
        );
        assertEquals("PENDING", dp.getApprovalStatus());
        // Cannot assign unapproved partner
        assertThrows(IllegalArgumentException.class,
                () -> deliveryService.assignDelivery(placed.getOrderId(), dp.getPartnerId(), "Urgent"));

        deliveryService.reviewPartner(dp.getPartnerId(), admin.getUserId(), true, "Verified license");
        Delivery assigned = deliveryService.assignDelivery(placed.getOrderId(), dp.getPartnerId(), "Call on arrival");
        assertEquals("ASSIGNED", assigned.getDeliveryStatus());

        deliveryService.updateDeliveryStatus(dp.getUser().getUserId(), assigned.getDeliveryId(), "ACCEPTED", null);
        deliveryService.updateDeliveryStatus(dp.getUser().getUserId(), assigned.getDeliveryId(), "PICKED_UP", null);
        Delivery delivered = deliveryService.updateDeliveryStatus(
                dp.getUser().getUserId(), assigned.getDeliveryId(), "DELIVERED", "Handed to recipient"
        );
        assertEquals("DELIVERED", delivered.getDeliveryStatus());
        assertNotNull(delivered.getDeliveredAt());
        assertEquals("DELIVERED", orderService.getOrderForViewer(customer.getUserId(), false, placed.getOrderId()).getOrderStatus());

        // Refund tracking
        Payment refunded = paymentService.recordRefund(custPayments.get(0).getPaymentId(), new BigDecimal("100.00"), "Partial quality refund");
        assertEquals("REFUNDED", refunded.getPaymentStatus());
        assertEquals(new BigDecimal("100.00"), refunded.getRefundAmount());
    }
}
