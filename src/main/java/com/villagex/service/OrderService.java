package com.villagex.service;

import com.villagex.dao.AddressDAO;
import com.villagex.dao.CartDAO;
import com.villagex.dao.OrderDAO;
import com.villagex.model.Address;
import com.villagex.model.Business;
import com.villagex.model.Cart;
import com.villagex.model.CartItem;
import com.villagex.model.CustomerOrder;
import com.villagex.model.OrderItem;
import com.villagex.model.Product;
import com.villagex.model.User;
import com.villagex.util.HibernateUtil;
import com.villagex.util.ValidationUtil;
import jakarta.persistence.LockModeType;
import org.hibernate.Session;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Handles shopping cart operations, delivery addresses, and transactional multi-vendor orders.
 */
public class OrderService {

    public static final BigDecimal FREE_DELIVERY_THRESHOLD = new BigDecimal("500.00");
    public static final BigDecimal STANDARD_DELIVERY_FEE = new BigDecimal("30.00");

    public static final Set<String> VALID_ORDER_STATUSES = Set.of(
            "PLACED",
            "CONFIRMED",
            "PROCESSING",
            "PACKED",
            "READY_FOR_PICKUP",
            "OUT_FOR_DELIVERY",
            "DELIVERED",
            "CANCELLED",
            "RETURN_REQUESTED",
            "RETURNED"
    );

    private final CartDAO cartDAO;
    private final AddressDAO addressDAO;
    private final OrderDAO orderDAO;

    public OrderService() {
        this(new CartDAO(), new AddressDAO(), new OrderDAO());
    }

    public OrderService(CartDAO cartDAO, AddressDAO addressDAO, OrderDAO orderDAO) {
        this.cartDAO = cartDAO;
        this.addressDAO = addressDAO;
        this.orderDAO = orderDAO;
    }

    public Cart getCart(Long customerId) {
        return cartDAO.findByCustomerId(customerId);
    }

    public void addToCart(Long customerId, Long productId, int quantity) {
        if (quantity < 1) {
            throw new IllegalArgumentException("Quantity must be at least 1.");
        }
        cartDAO.addOrUpdateItem(customerId, productId, quantity, false);
    }

    public void updateCartQuantity(Long customerId, Long productId, int quantity) {
        cartDAO.addOrUpdateItem(customerId, productId, quantity, true);
    }

    public void removeCartItem(Long customerId, Long productId) {
        cartDAO.removeItem(customerId, productId);
    }

    public List<Address> listAddresses(Long customerId) {
        return addressDAO.findByCustomerId(customerId);
    }

    public Address saveAddress(
            Long customerId,
            String recipientName,
            String phone,
            String addressLine1,
            String addressLine2,
            String villageName,
            String district,
            String state,
            String pincode,
            boolean defaultAddress
    ) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            User customer = session.get(User.class, customerId);
            if (customer == null) {
                throw new IllegalArgumentException("Customer not found.");
            }
            Address addr = new Address();
            addr.setCustomer(customer);
            addr.setRecipientName(ValidationUtil.requireText(recipientName, "Recipient name", 100));
            addr.setPhone(ValidationUtil.requireMobile(phone, "phone number"));
            addr.setAddressLine1(ValidationUtil.requireText(addressLine1, "Address line 1", 250));
            addr.setAddressLine2(ValidationUtil.optionalText(addressLine2, "Address line 2", 250));
            addr.setVillageName(ValidationUtil.requireText(villageName, "Village", 100));
            addr.setDistrict(ValidationUtil.requireText(district, "District", 100));
            addr.setState(ValidationUtil.requireText(state, "State", 100));
            addr.setPincode(ValidationUtil.requireText(ValidationUtil.optionalPincode(pincode), "Pincode", 10));
            addr.setDefaultAddress(defaultAddress);
            return addressDAO.save(addr);
        }
    }

    public void deleteAddress(Long customerId, Long addressId) {
        addressDAO.delete(customerId, addressId);
    }

    public BigDecimal calculateDeliveryFee(BigDecimal netSubtotal) {
        if (netSubtotal == null || netSubtotal.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        return netSubtotal.compareTo(FREE_DELIVERY_THRESHOLD) >= 0
                ? BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP)
                : STANDARD_DELIVERY_FEE;
    }

    public List<CustomerOrder> placeOrder(Long customerId, Long addressId, String paymentMethod) {
        if (customerId == null || addressId == null) {
            throw new IllegalArgumentException("Customer and delivery address are required.");
        }
        String cleanPaymentMethod = "ONLINE".equalsIgnoreCase(paymentMethod) ? "ONLINE" : "COD";
        String checkoutRef = "CHK-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        return HibernateUtil.inTransaction(session -> {
            User customer = session.get(User.class, customerId);
            Address address = session.get(Address.class, addressId);
            if (customer == null) {
                throw new IllegalArgumentException("Customer account not found.");
            }
            if (address == null || !address.getCustomer().getUserId().equals(customerId)) {
                throw new IllegalArgumentException("Selected delivery address was not found.");
            }

            Cart cart = session.createQuery(
                    "select distinct c from Cart c left join fetch c.items where c.customer.userId = :cid",
                    Cart.class
            ).setParameter("cid", customerId).uniqueResult();

            if (cart == null || cart.getItems().isEmpty()) {
                throw new IllegalArgumentException("Your cart is empty.");
            }

            Map<Long, List<CartItem>> groupedByBusiness = new LinkedHashMap<>();
            Map<Long, Product> lockedProducts = new LinkedHashMap<>();

            for (CartItem ci : cart.getItems()) {
                Product locked = session.find(
                        Product.class,
                        ci.getProduct().getProductId(),
                        LockModeType.PESSIMISTIC_WRITE
                );
                if (locked == null || !locked.isActive() || !locked.getBusiness().isApproved()) {
                    throw new IllegalStateException("Product '" + ci.getProduct().getProductName() + "' is no longer available.");
                }
                if (ci.getQuantity() <= 0 || locked.getStockQuantity() < ci.getQuantity()) {
                    throw new IllegalStateException("Insufficient stock for '" + locked.getProductName()
                            + "'. Available: " + locked.getStockQuantity());
                }
                lockedProducts.put(locked.getProductId(), locked);
                groupedByBusiness
                        .computeIfAbsent(locked.getBusiness().getBusinessId(), k -> new ArrayList<>())
                        .add(ci);
            }

            List<CustomerOrder> createdOrders = new ArrayList<>();
            String addressSnapshot = address.toFormattedSnapshot();

            for (Map.Entry<Long, List<CartItem>> entry : groupedByBusiness.entrySet()) {
                List<CartItem> vendorItems = entry.getValue();
                Business vendorBiz = lockedProducts.get(vendorItems.get(0).getProduct().getProductId()).getBusiness();

                CustomerOrder order = new CustomerOrder();
                order.setOrderNumber(generateOrderNumber());
                order.setCheckoutReference(checkoutRef);
                order.setCustomer(customer);
                order.setBusiness(vendorBiz);
                order.setOrderStatus("PLACED");
                order.setPaymentMethod(cleanPaymentMethod);
                order.setPaymentStatus("PENDING");
                order.setRecipientName(address.getRecipientName());
                order.setRecipientPhone(address.getPhone());
                order.setDeliveryAddress(addressSnapshot);

                BigDecimal grossSubtotal = BigDecimal.ZERO;
                BigDecimal totalDiscount = BigDecimal.ZERO;
                BigDecimal netSubtotal = BigDecimal.ZERO;

                for (CartItem ci : vendorItems) {
                    Product product = lockedProducts.get(ci.getProduct().getProductId());
                    int qty = ci.getQuantity();

                    BigDecimal unitOriginal = product.getPrice();
                    BigDecimal unitEffective = product.getEffectivePrice();
                    BigDecimal lineGross = unitOriginal.multiply(BigDecimal.valueOf(qty));
                    BigDecimal lineNet = unitEffective.multiply(BigDecimal.valueOf(qty));
                    BigDecimal lineDiscount = lineGross.subtract(lineNet).max(BigDecimal.ZERO);

                    OrderItem oi = new OrderItem();
                    oi.setProduct(product);
                    oi.setProductNameSnapshot(product.getProductName());
                    oi.setQuantity(qty);
                    oi.setUnitPrice(unitEffective);
                    oi.setDiscountAmount(lineDiscount);
                    oi.setLineTotal(lineNet);
                    order.addItem(oi);

                    grossSubtotal = grossSubtotal.add(lineGross);
                    totalDiscount = totalDiscount.add(lineDiscount);
                    netSubtotal = netSubtotal.add(lineNet);

                    int remaining = product.getStockQuantity() - qty;
                    product.setStockQuantity(remaining);
                    if (remaining == 0) {
                        product.setProductStatus("OUT_OF_STOCK");
                    }
                    session.merge(product);
                }

                BigDecimal deliveryFee = calculateDeliveryFee(netSubtotal);
                BigDecimal finalTotal = netSubtotal.add(deliveryFee).setScale(2, RoundingMode.HALF_UP);

                order.setSubtotalAmount(grossSubtotal.setScale(2, RoundingMode.HALF_UP));
                order.setDiscountAmount(totalDiscount.setScale(2, RoundingMode.HALF_UP));
                order.setDeliveryFee(deliveryFee);
                order.setTotalAmount(finalTotal);

                session.persist(order);
                createdOrders.add(order);
            }

            cart.getItems().clear();
            session.merge(cart);
            return createdOrders;
        });
    }

    public CustomerOrder cancelOrderByCustomer(Long customerId, Long orderId, String reason) {
        return HibernateUtil.inTransaction(session -> {
            CustomerOrder order = session.get(CustomerOrder.class, orderId);
            if (order == null || !order.getCustomer().getUserId().equals(customerId)) {
                throw new IllegalArgumentException("Order not found.");
            }
            if (!order.isCancellableByCustomer()) {
                throw new IllegalStateException("Orders in status '" + order.getOrderStatus() + "' cannot be cancelled.");
            }

            restoreStockForOrder(session, order);
            order.setOrderStatus("CANCELLED");
            order.setCancellationReason(ValidationUtil.optionalText(reason, "Cancellation reason", 500));
            return session.merge(order);
        });
    }

    public CustomerOrder requestReturnByCustomer(Long customerId, Long orderId, String reason) {
        return HibernateUtil.inTransaction(session -> {
            CustomerOrder order = session.get(CustomerOrder.class, orderId);
            if (order == null || !order.getCustomer().getUserId().equals(customerId)) {
                throw new IllegalArgumentException("Order not found.");
            }
            if (!order.isReturnEligible()) {
                throw new IllegalStateException("Only delivered orders can be requested for return.");
            }
            order.setOrderStatus("RETURN_REQUESTED");
            order.setCancellationReason(ValidationUtil.optionalText(reason, "Return reason", 500));
            return session.merge(order);
        });
    }

    public CustomerOrder updateOrderStatus(Long actorUserId, boolean isAdmin, Long orderId, String newStatus) {
        if (newStatus == null || !VALID_ORDER_STATUSES.contains(newStatus.trim().toUpperCase())) {
            throw new IllegalArgumentException("Invalid order status: " + newStatus);
        }
        String targetStatus = newStatus.trim().toUpperCase();

        return HibernateUtil.inTransaction(session -> {
            CustomerOrder order = session.get(CustomerOrder.class, orderId);
            if (order == null) {
                throw new IllegalArgumentException("Order not found.");
            }
            if (!isAdmin) {
                if (order.getBusiness() == null || !order.getBusiness().getOwner().getUserId().equals(actorUserId)) {
                    throw new SecurityException("You are not authorized to update this order.");
                }
            }
            String previousStatus = order.getOrderStatus();
            if (("CANCELLED".equals(targetStatus) || "RETURNED".equals(targetStatus))
                    && !("CANCELLED".equals(previousStatus) || "RETURNED".equals(previousStatus))) {
                restoreStockForOrder(session, order);
            }
            order.setOrderStatus(targetStatus);
            if ("DELIVERED".equals(targetStatus) && "COD".equalsIgnoreCase(order.getPaymentMethod())) {
                order.setPaymentStatus("PAID");
            }
            return session.merge(order);
        });
    }

    public CustomerOrder getOrderForViewer(Long viewerUserId, boolean isAdmin, Long orderId) {
        CustomerOrder order = orderDAO.findById(orderId);
        if (order == null) {
            return null;
        }
        if (isAdmin) {
            return order;
        }
        if (order.getCustomer().getUserId().equals(viewerUserId)) {
            return order;
        }
        if (order.getBusiness() != null && order.getBusiness().getOwner().getUserId().equals(viewerUserId)) {
            return order;
        }
        return null;
    }

    public List<CustomerOrder> listCustomerOrders(Long customerId) {
        return orderDAO.findByCustomerId(customerId);
    }

    public List<CustomerOrder> listVendorOrders(Long businessId) {
        return orderDAO.findByBusinessId(businessId);
    }

    private static void restoreStockForOrder(Session session, CustomerOrder order) {
        for (OrderItem oi : order.getItems()) {
            Product product = session.find(
                    Product.class,
                    oi.getProduct().getProductId(),
                    LockModeType.PESSIMISTIC_WRITE
            );
            if (product != null) {
                int updatedStock = product.getStockQuantity() + oi.getQuantity();
                product.setStockQuantity(updatedStock);
                if (product.isActive() && updatedStock > 0) {
                    product.setProductStatus("ACTIVE");
                }
                session.merge(product);
            }
        }
    }

    private static String generateOrderNumber() {
        String datePart = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String randomPart = UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        return "VX-" + datePart + "-" + randomPart;
    }
}
