package com.villagex.service;

import com.villagex.dao.DeliveryDAO;
import com.villagex.dao.UserDAO;
import com.villagex.dao.VillageDAO;
import com.villagex.model.CustomerOrder;
import com.villagex.model.Delivery;
import com.villagex.model.DeliveryPartner;
import com.villagex.model.User;
import com.villagex.model.Village;
import com.villagex.util.HibernateUtil;
import com.villagex.util.SecurityUtil;
import com.villagex.util.ValidationUtil;
import org.mindrot.jbcrypt.BCrypt;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

/**
 * Manages delivery partner onboarding, admin approval, order assignment, and delivery lifecycle.
 */
public class DeliveryService {

    public static final Set<String> VALID_DELIVERY_STATUSES = Set.of(
            "ASSIGNED", "ACCEPTED", "REJECTED", "PICKED_UP", "OUT_FOR_DELIVERY", "DELIVERED", "FAILED"
    );

    private final DeliveryDAO deliveryDAO;
    private final UserDAO userDAO;
    private final VillageDAO villageDAO;

    public DeliveryService() {
        this(new DeliveryDAO(), new UserDAO(), new VillageDAO());
    }

    public DeliveryService(DeliveryDAO deliveryDAO, UserDAO userDAO, VillageDAO villageDAO) {
        this.deliveryDAO = deliveryDAO;
        this.userDAO = userDAO;
        this.villageDAO = villageDAO;
    }

    public DeliveryPartner registerDeliveryPartner(
            String fullName,
            String mobileNumber,
            String email,
            String password,
            String villageName,
            String district,
            String state,
            String pincode,
            String vehicleType,
            String vehicleNumber,
            String licenseNumber
    ) {
        String cleanName = ValidationUtil.requireText(fullName, "Full name", 100);
        String cleanMobile = ValidationUtil.requireMobile(mobileNumber, "mobile number");
        String cleanEmail = ValidationUtil.requireEmail(email);
        ValidationUtil.requirePassword(password);
        String cleanVillage = ValidationUtil.requireText(villageName, "Village", 100);
        String cleanDistrict = ValidationUtil.requireText(district, "District", 100);
        String cleanState = ValidationUtil.requireText(state, "State", 100);
        String cleanPin = ValidationUtil.optionalPincode(pincode);
        String cleanVehicle = ValidationUtil.requireText(vehicleType, "Vehicle type", 40).toUpperCase();
        String cleanVehicleNo = ValidationUtil.optionalText(vehicleNumber, "Vehicle number", 40);
        String cleanLicense = ValidationUtil.optionalText(licenseNumber, "License number", 60);

        if (userDAO.findByEmail(cleanEmail) != null) {
            throw new IllegalArgumentException("Email is already registered.");
        }

        Village village = villageDAO.findOrCreate(cleanVillage, cleanDistrict, cleanState, cleanPin);

        return HibernateUtil.inTransaction(session -> {
            User user = new User();
            user.setFullName(cleanName);
            user.setMobileNumber(cleanMobile);
            user.setEmail(cleanEmail);
            user.setPasswordHash(BCrypt.hashpw(password, BCrypt.gensalt()));
            user.setRole(SecurityUtil.ROLE_DELIVERY_PARTNER);
            user.setStatus(SecurityUtil.STATUS_ACTIVE);
            user.setVillage(village);
            session.persist(user);

            DeliveryPartner dp = new DeliveryPartner();
            dp.setUser(user);
            dp.setMobileNumber(cleanMobile);
            dp.setVillage(village);
            dp.setDistrict(cleanDistrict);
            dp.setState(cleanState);
            dp.setVehicleType(cleanVehicle);
            dp.setVehicleNumber(cleanVehicleNo);
            dp.setLicenseNumber(cleanLicense);
            dp.setApprovalStatus("PENDING");
            dp.setAvailable(true);
            session.persist(dp);
            return dp;
        });
    }

    public DeliveryPartner reviewPartner(Long partnerId, Long adminUserId, boolean approve, String reason) {
        User admin = userDAO.findById(adminUserId);
        if (admin == null || !SecurityUtil.ROLE_ADMIN.equals(admin.getRole())) {
            throw new IllegalArgumentException("Valid administrator required.");
        }
        String cleanReason = ValidationUtil.optionalText(reason, "Review reason", 500);
        if (!approve && cleanReason == null) {
            throw new IllegalArgumentException("Please provide a rejection reason.");
        }

        return HibernateUtil.inTransaction(session -> {
            DeliveryPartner dp = session.get(DeliveryPartner.class, partnerId);
            if (dp == null) {
                throw new IllegalArgumentException("Delivery partner not found.");
            }
            dp.setApprovalStatus(approve ? "APPROVED" : "REJECTED");
            dp.setRejectionReason(approve ? null : cleanReason);
            dp.setReviewedBy(admin);
            dp.setReviewedAt(LocalDateTime.now());
            return session.merge(dp);
        });
    }

    public Delivery assignDelivery(Long orderId, Long partnerId, String notes) {
        if (orderId == null || partnerId == null) {
            throw new IllegalArgumentException("Order and delivery partner are required.");
        }
        String cleanNotes = ValidationUtil.optionalText(notes, "Delivery notes", 500);

        return HibernateUtil.inTransaction(session -> {
            CustomerOrder order = session.get(CustomerOrder.class, orderId);
            DeliveryPartner partner = session.get(DeliveryPartner.class, partnerId);
            if (order == null) {
                throw new IllegalArgumentException("Order not found.");
            }
            if (partner == null || !partner.isApproved()) {
                throw new IllegalArgumentException("Selected delivery partner is not approved.");
            }
            if ("CANCELLED".equalsIgnoreCase(order.getOrderStatus())
                    || "DELIVERED".equalsIgnoreCase(order.getOrderStatus())) {
                throw new IllegalStateException("Cannot assign delivery to an order in status: " + order.getOrderStatus());
            }

            Delivery delivery = new Delivery();
            delivery.setOrder(order);
            delivery.setPartner(partner);
            delivery.setDeliveryStatus("ASSIGNED");
            delivery.setDeliveryNotes(cleanNotes);
            session.persist(delivery);
            return delivery;
        });
    }

    public Delivery updateDeliveryStatus(Long partnerUserId, Long deliveryId, String newStatus, String notes) {
        if (newStatus == null || !VALID_DELIVERY_STATUSES.contains(newStatus.trim().toUpperCase())) {
            throw new IllegalArgumentException("Invalid delivery status: " + newStatus);
        }
        String target = newStatus.trim().toUpperCase();
        String cleanNotes = ValidationUtil.optionalText(notes, "Notes", 500);

        return HibernateUtil.inTransaction(session -> {
            Delivery delivery = session.get(Delivery.class, deliveryId);
            if (delivery == null) {
                throw new IllegalArgumentException("Delivery assignment not found.");
            }
            if (!delivery.getPartner().getUser().getUserId().equals(partnerUserId)) {
                throw new SecurityException("You are not authorized to update this delivery.");
            }

            delivery.setDeliveryStatus(target);
            if (cleanNotes != null) {
                delivery.setDeliveryNotes(cleanNotes);
            }
            LocalDateTime now = LocalDateTime.now();
            CustomerOrder order = delivery.getOrder();

            if ("ACCEPTED".equals(target)) {
                delivery.setAcceptedAt(now);
            } else if ("PICKED_UP".equals(target)) {
                delivery.setPickedUpAt(now);
                order.setOrderStatus("OUT_FOR_DELIVERY");
                session.merge(order);
            } else if ("OUT_FOR_DELIVERY".equals(target)) {
                order.setOrderStatus("OUT_FOR_DELIVERY");
                session.merge(order);
            } else if ("DELIVERED".equals(target)) {
                delivery.setDeliveredAt(now);
                order.setOrderStatus("DELIVERED");
                if ("COD".equalsIgnoreCase(order.getPaymentMethod())) {
                    order.setPaymentStatus("PAID");
                }
                session.merge(order);
            }
            return session.merge(delivery);
        });
    }

    public DeliveryPartner getPartnerByUserId(Long userId) {
        return deliveryDAO.findPartnerByUserId(userId);
    }

    public List<Delivery> getDeliveriesForPartner(Long partnerId) {
        return deliveryDAO.findByPartnerId(partnerId);
    }

    public Delivery getDeliveryForOrder(Long orderId) {
        return deliveryDAO.findByOrderId(orderId);
    }

    public List<DeliveryPartner> listPartners(String statusFilter) {
        return deliveryDAO.findAllPartners(statusFilter);
    }

    public List<DeliveryPartner> listApprovedPartners() {
        return deliveryDAO.findApprovedPartners();
    }

    public List<Delivery> listAllDeliveries() {
        return deliveryDAO.findAllDeliveries();
    }
}
