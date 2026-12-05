package com.villagex.service;

import com.villagex.dao.PaymentDAO;
import com.villagex.model.CustomerOrder;
import com.villagex.model.Payment;
import com.villagex.util.ConfigUtil;
import com.villagex.util.HibernateUtil;
import com.villagex.util.ValidationUtil;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.List;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Handles COD payment recording, official Razorpay Test Mode order creation/HMAC verification,
 * payment history, and refund tracking. Never stores card or secret credentials in the database.
 */
public class PaymentService {

    private static final Pattern RAZORPAY_ORDER_ID_PATTERN = Pattern.compile("\"id\"\\s*:\\s*\"(order_[^\"]+)\"");

    private final PaymentDAO paymentDAO;

    public PaymentService() {
        this(new PaymentDAO());
    }

    public PaymentService(PaymentDAO paymentDAO) {
        this.paymentDAO = paymentDAO;
    }

    public boolean isOnlineGatewayConfigured() {
        String keyId = ConfigUtil.get("VILLAGEX_RAZORPAY_KEY_ID");
        String keySecret = ConfigUtil.get("VILLAGEX_RAZORPAY_KEY_SECRET");
        return keyId != null && !keyId.isBlank() && keySecret != null && !keySecret.isBlank();
    }

    public String getPublicKeyId() {
        return ConfigUtil.get("VILLAGEX_RAZORPAY_KEY_ID");
    }

    public Payment recordCodPayment(Long orderId) {
        return HibernateUtil.inTransaction(session -> {
            CustomerOrder order = session.get(CustomerOrder.class, orderId);
            if (order == null) {
                throw new IllegalArgumentException("Order not found.");
            }
            Payment existing = session.createQuery(
                    "from Payment p where p.order.orderId = :oid",
                    Payment.class
            ).setParameter("oid", orderId).uniqueResult();
            if (existing != null) {
                return existing;
            }

            Payment payment = new Payment();
            payment.setOrder(order);
            payment.setCustomer(order.getCustomer());
            payment.setAmount(order.getTotalAmount());
            payment.setPaymentMethod("COD");
            payment.setPaymentProvider("CASH_ON_DELIVERY");
            payment.setPaymentStatus("DELIVERED".equalsIgnoreCase(order.getOrderStatus()) ? "PAID" : "PENDING");
            payment.setTransactionId("COD-" + order.getOrderNumber());
            session.persist(payment);
            return payment;
        });
    }

    public String createRazorpayTestOrder(String checkoutRef, BigDecimal totalAmount) {
        if (!isOnlineGatewayConfigured()) {
            throw new IllegalStateException(
                    "Online payment gateway is not configured. Set VILLAGEX_RAZORPAY_KEY_ID and VILLAGEX_RAZORPAY_KEY_SECRET."
            );
        }
        String keyId = ConfigUtil.get("VILLAGEX_RAZORPAY_KEY_ID");
        String keySecret = ConfigUtil.get("VILLAGEX_RAZORPAY_KEY_SECRET");
        long amountPaise = totalAmount.multiply(BigDecimal.valueOf(100)).longValueExact();

        String payload = "{\"amount\":" + amountPaise + ",\"currency\":\"INR\",\"receipt\":\"" + checkoutRef + "\"}";
        String authHeader = "Basic " + Base64.getEncoder().encodeToString((keyId + ":" + keySecret).getBytes(StandardCharsets.UTF_8));

        try {
            HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://api.razorpay.com/v1/orders"))
                    .timeout(Duration.ofSeconds(10))
                    .header("Authorization", authHeader)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(payload))
                    .build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new IllegalStateException("Razorpay API returned HTTP " + response.statusCode() + ".");
            }
            Matcher matcher = RAZORPAY_ORDER_ID_PATTERN.matcher(response.body());
            if (!matcher.find()) {
                throw new IllegalStateException("Unable to parse Razorpay order ID from gateway response.");
            }
            return matcher.group(1);
        } catch (Exception e) {
            if (e instanceof IllegalStateException ise) {
                throw ise;
            }
            throw new IllegalStateException("Failed to reach Razorpay Orders API: " + e.getMessage(), e);
        }
    }

    public boolean verifyRazorpaySignature(String razorpayOrderId, String razorpayPaymentId, String razorpaySignature) {
        String keySecret = ConfigUtil.get("VILLAGEX_RAZORPAY_KEY_SECRET");
        if (keySecret == null || keySecret.isBlank()
                || razorpayOrderId == null || razorpayPaymentId == null || razorpaySignature == null) {
            return false;
        }
        return verifyRazorpaySignatureWithSecret(razorpayOrderId, razorpayPaymentId, razorpaySignature, keySecret);
    }

    public static boolean verifyRazorpaySignatureWithSecret(
            String razorpayOrderId,
            String razorpayPaymentId,
            String razorpaySignature,
            String keySecret
    ) {
        try {
            String data = razorpayOrderId + "|" + razorpayPaymentId;
            Mac sha256Hmac = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKey = new SecretKeySpec(keySecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            sha256Hmac.init(secretKey);
            byte[] hash = sha256Hmac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(hash.length * 2);
            for (byte b : hash) {
                hex.append(String.format("%02x", b));
            }
            return MessageDigest.isEqual(
                    hex.toString().getBytes(StandardCharsets.UTF_8),
                    razorpaySignature.trim().getBytes(StandardCharsets.UTF_8)
            );
        } catch (Exception e) {
            return false;
        }
    }

    public void confirmOnlinePayment(
            Long customerId,
            String checkoutRef,
            String gatewayOrderId,
            String gatewayPaymentId,
            String razorpaySignature
    ) {
        if (!verifyRazorpaySignature(gatewayOrderId, gatewayPaymentId, razorpaySignature)) {
            throw new SecurityException("Payment signature verification failed.");
        }
        recordVerifiedOnlinePayment(customerId, checkoutRef, gatewayOrderId, gatewayPaymentId);
    }

    public void recordVerifiedOnlinePayment(
            Long customerId,
            String checkoutRef,
            String gatewayOrderId,
            String gatewayPaymentId
    ) {
        HibernateUtil.inTransactionVoid(session -> {
            List<CustomerOrder> orders = session.createQuery(
                    "from CustomerOrder o where o.customer.userId = :cid and o.checkoutReference = :ref",
                    CustomerOrder.class
            ).setParameter("cid", customerId).setParameter("ref", checkoutRef).list();

            if (orders.isEmpty()) {
                throw new IllegalArgumentException("No orders found for checkout reference.");
            }
            for (CustomerOrder order : orders) {
                order.setPaymentMethod("ONLINE");
                order.setPaymentStatus("PAID");
                if ("PLACED".equalsIgnoreCase(order.getOrderStatus())) {
                    order.setOrderStatus("CONFIRMED");
                }
                session.merge(order);

                Payment payment = new Payment();
                payment.setOrder(order);
                payment.setCustomer(order.getCustomer());
                payment.setAmount(order.getTotalAmount());
                payment.setPaymentMethod("ONLINE");
                payment.setPaymentProvider("RAZORPAY_TEST");
                payment.setPaymentStatus("PAID");
                payment.setGatewayOrderId(gatewayOrderId);
                payment.setTransactionId(gatewayPaymentId + "-" + order.getOrderId());
                session.persist(payment);
            }
        });
    }

    public void switchOrdersToCod(Long customerId, String checkoutRef) {
        HibernateUtil.inTransactionVoid(session -> {
            List<CustomerOrder> orders = session.createQuery(
                    "from CustomerOrder o where o.customer.userId = :cid and o.checkoutReference = :ref",
                    CustomerOrder.class
            ).setParameter("cid", customerId).setParameter("ref", checkoutRef).list();
            for (CustomerOrder order : orders) {
                order.setPaymentMethod("COD");
                order.setPaymentStatus("PENDING");
                session.merge(order);
            }
        });
    }

    public Payment recordRefund(Long paymentId, BigDecimal refundAmount, String reason) {
        if (paymentId == null || refundAmount == null || refundAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Valid payment ID and positive refund amount are required.");
        }
        String cleanReason = ValidationUtil.requireText(reason, "Refund reason", 500);

        return HibernateUtil.inTransaction(session -> {
            Payment payment = session.get(Payment.class, paymentId);
            if (payment == null) {
                throw new IllegalArgumentException("Payment record not found.");
            }
            if (!"PAID".equalsIgnoreCase(payment.getPaymentStatus())) {
                throw new IllegalStateException("Only PAID transactions can be refunded.");
            }
            if (refundAmount.compareTo(payment.getAmount()) > 0) {
                throw new IllegalArgumentException("Refund amount cannot exceed original payment amount.");
            }
            payment.setRefundAmount(refundAmount);
            payment.setRefundReason(cleanReason);
            payment.setRefundReference("RFND-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
            payment.setRefundedAt(LocalDateTime.now());
            payment.setPaymentStatus("REFUNDED");

            CustomerOrder order = payment.getOrder();
            order.setPaymentStatus("REFUNDED");
            session.merge(order);
            return session.merge(payment);
        });
    }

    public List<Payment> listCustomerPayments(Long customerId) {
        return paymentDAO.findByCustomerId(customerId);
    }

    public List<Payment> listAllPayments() {
        return paymentDAO.findAll();
    }
}
