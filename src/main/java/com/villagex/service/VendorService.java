package com.villagex.service;

import com.villagex.dao.BusinessDAO;
import com.villagex.dao.UserDAO;
import com.villagex.dao.VendorApplicationDAO;
import com.villagex.dao.VillageDAO;
import com.villagex.model.Business;
import com.villagex.model.User;
import com.villagex.model.VendorApplication;
import com.villagex.model.Village;
import com.villagex.util.SecurityUtil;
import com.villagex.util.ValidationUtil;
import jakarta.persistence.PersistenceException;
import org.mindrot.jbcrypt.BCrypt;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Manages full vendor onboarding, business profile updates, and admin approval workflows.
 */
public class VendorService {

    private final UserDAO userDAO;
    private final VillageDAO villageDAO;
    private final BusinessDAO businessDAO;
    private final VendorApplicationDAO applicationDAO;

    public VendorService() {
        this(new UserDAO(), new VillageDAO(), new BusinessDAO(), new VendorApplicationDAO());
    }

    public VendorService(
            UserDAO userDAO,
            VillageDAO villageDAO,
            BusinessDAO businessDAO,
            VendorApplicationDAO applicationDAO
    ) {
        this.userDAO = userDAO;
        this.villageDAO = villageDAO;
        this.businessDAO = businessDAO;
        this.applicationDAO = applicationDAO;
    }

    public VendorApplication registerVendor(
            String fullName,
            String mobileNumber,
            String email,
            String password,
            String villageName,
            String district,
            String state,
            String pincode,
            String businessName,
            String businessCategory,
            String ecosystemCategory,
            String businessAddress,
            String businessDescription,
            String documentPath
    ) {
        String cleanName = ValidationUtil.requireText(fullName, "Full name", 100);
        String cleanMobile = ValidationUtil.requireMobile(mobileNumber, "mobile number");
        String cleanEmail = ValidationUtil.requireEmail(email);
        ValidationUtil.requirePassword(password);

        String cleanVillage = ValidationUtil.requireText(villageName, "Village", 100);
        String cleanDistrict = ValidationUtil.requireText(district, "District", 100);
        String cleanState = ValidationUtil.requireText(state, "State", 100);
        String cleanPincode = ValidationUtil.optionalPincode(pincode);

        String cleanBizName = ValidationUtil.requireText(businessName, "Business name", 150);
        String cleanCategory = ValidationUtil.requireText(businessCategory, "Business category", 100);
        String cleanAddress = ValidationUtil.requireText(businessAddress, "Business address", 500);
        String cleanDesc = ValidationUtil.optionalText(businessDescription, "Business description", 1000);
        String cleanEco = normalizeEcosystem(ecosystemCategory, cleanCategory);

        if (userDAO.findByEmail(cleanEmail) != null) {
            throw new IllegalArgumentException("Email is already registered.");
        }

        Village village = villageDAO.findOrCreate(cleanVillage, cleanDistrict, cleanState, cleanPincode);

        User vendor = new User();
        vendor.setFullName(cleanName);
        vendor.setMobileNumber(cleanMobile);
        vendor.setEmail(cleanEmail);
        vendor.setPasswordHash(BCrypt.hashpw(password, BCrypt.gensalt()));
        vendor.setRole(SecurityUtil.ROLE_VENDOR);
        vendor.setStatus(SecurityUtil.STATUS_ACTIVE);
        vendor.setVillage(village);

        Business business = new Business();
        business.setBusinessName(cleanBizName);
        business.setBusinessType(cleanCategory);
        business.setEcosystemCategory(cleanEco);
        business.setDescription(cleanDesc);
        business.setVillage(village);
        business.setDistrict(cleanDistrict);
        business.setState(cleanState);
        business.setBusinessAddress(cleanAddress);
        business.setContactPhone(cleanMobile);
        business.setDocumentPath(documentPath);
        business.setVerificationStatus("PENDING");

        VendorApplication app = new VendorApplication();
        app.setBusiness(business);
        app.setApplicant(vendor);
        app.setStatus("PENDING");
        app.setDocumentPath(documentPath);

        try {
            applicationDAO.saveVendorOnboarding(vendor, business, app);
            return app;
        } catch (PersistenceException e) {
            if (userDAO.findByEmail(cleanEmail) != null) {
                throw new IllegalArgumentException("Email is already registered.");
            }
            throw e;
        }
    }

    public void reviewApplication(Long applicationId, Long adminUserId, boolean approve, String remarks) {
        if (applicationId == null) {
            throw new IllegalArgumentException("Application ID is required.");
        }
        VendorApplication app = applicationDAO.findById(applicationId);
        if (app == null) {
            throw new IllegalArgumentException("Vendor application not found.");
        }
        User admin = userDAO.findById(adminUserId);
        if (admin == null || !SecurityUtil.ROLE_ADMIN.equals(admin.getRole())) {
            throw new IllegalArgumentException("Valid administrator account is required.");
        }

        String cleanRemarks = ValidationUtil.optionalText(remarks, "Review remarks", 500);
        if (!approve && cleanRemarks == null) {
            throw new IllegalArgumentException("Please provide a reason when rejecting a vendor application.");
        }

        LocalDateTime now = LocalDateTime.now();
        String newStatus = approve ? "APPROVED" : "REJECTED";

        app.setStatus(newStatus);
        app.setAdminNotes(cleanRemarks);
        app.setReviewedBy(admin);
        app.setReviewedAt(now);

        Business business = app.getBusiness();
        business.setVerificationStatus(newStatus);
        business.setRejectionReason(approve ? null : cleanRemarks);
        business.setReviewedBy(admin);
        business.setReviewedAt(now);

        applicationDAO.updateReview(app, business);
    }

    public void reviewBusinessDirectly(Long businessId, Long adminUserId, boolean approve, String remarks) {
        Business business = businessDAO.findById(businessId);
        if (business == null) {
            throw new IllegalArgumentException("Business not found.");
        }
        VendorApplication latest = applicationDAO.findLatestByBusinessId(businessId);
        if (latest != null) {
            reviewApplication(latest.getApplicationId(), adminUserId, approve, remarks);
            return;
        }
        User admin = userDAO.findById(adminUserId);
        String cleanRemarks = ValidationUtil.optionalText(remarks, "Review remarks", 500);
        if (!approve && cleanRemarks == null) {
            throw new IllegalArgumentException("Please provide a reason when rejecting a vendor.");
        }
        String newStatus = approve ? "APPROVED" : "REJECTED";
        business.setVerificationStatus(newStatus);
        business.setRejectionReason(approve ? null : cleanRemarks);
        business.setReviewedBy(admin);
        business.setReviewedAt(LocalDateTime.now());
        businessDAO.update(business);
    }

    public Business updateBusinessProfile(
            Long ownerUserId,
            Long businessId,
            String businessName,
            String businessCategory,
            String ecosystemCategory,
            String contactPhone,
            String villageName,
            String district,
            String state,
            String pincode,
            String businessAddress,
            String description,
            String newDocumentPath,
            boolean resubmitForReview
    ) {
        Business business = businessDAO.findById(businessId);
        if (business == null || !business.getOwner().getUserId().equals(ownerUserId)) {
            throw new IllegalArgumentException("Business profile not found or unauthorized.");
        }

        String cleanName = ValidationUtil.requireText(businessName, "Business name", 150);
        String cleanCategory = ValidationUtil.requireText(businessCategory, "Business category", 100);
        String cleanPhone = ValidationUtil.requireMobile(contactPhone, "contact phone");
        String cleanVillage = ValidationUtil.requireText(villageName, "Village", 100);
        String cleanDistrict = ValidationUtil.requireText(district, "District", 100);
        String cleanState = ValidationUtil.requireText(state, "State", 100);
        String cleanPincode = ValidationUtil.optionalPincode(pincode);
        String cleanAddress = ValidationUtil.requireText(businessAddress, "Business address", 500);
        String cleanDesc = ValidationUtil.optionalText(description, "Description", 1000);

        Village village = villageDAO.findOrCreate(cleanVillage, cleanDistrict, cleanState, cleanPincode);

        business.setBusinessName(cleanName);
        business.setBusinessType(cleanCategory);
        business.setEcosystemCategory(normalizeEcosystem(ecosystemCategory, cleanCategory));
        business.setContactPhone(cleanPhone);
        business.setVillage(village);
        business.setDistrict(cleanDistrict);
        business.setState(cleanState);
        business.setBusinessAddress(cleanAddress);
        business.setDescription(cleanDesc);
        if (newDocumentPath != null && !newDocumentPath.isBlank()) {
            business.setDocumentPath(newDocumentPath);
        }

        if (resubmitForReview && "REJECTED".equalsIgnoreCase(business.getVerificationStatus())) {
            business.setVerificationStatus("PENDING");
            business.setRejectionReason(null);
            Business updated = businessDAO.update(business);

            VendorApplication app = new VendorApplication();
            app.setBusiness(updated);
            app.setApplicant(updated.getOwner());
            app.setStatus("PENDING");
            app.setDocumentPath(updated.getDocumentPath());
            applicationDAO.save(app);
            return updated;
        }

        return businessDAO.update(business);
    }

    public List<VendorApplication> listApplications(String statusFilter) {
        return applicationDAO.findByStatus(statusFilter);
    }

    public List<Business> listBusinesses(String statusFilter) {
        return businessDAO.findAll(statusFilter);
    }

    public Business getPrimaryBusinessForOwner(Long ownerId) {
        List<Business> list = businessDAO.findByOwnerId(ownerId);
        return list.isEmpty() ? null : list.get(0);
    }

    private static String normalizeEcosystem(String eco, String category) {
        if (eco != null && !eco.isBlank()) {
            return eco.trim().toUpperCase();
        }
        String lower = category.toLowerCase();
        if (lower.contains("agri") || lower.contains("seed") || lower.contains("farm")) {
            return "AGRICULTURE";
        }
        if (lower.contains("dairy") || lower.contains("milk") || lower.contains("livestock")) {
            return "DAIRY";
        }
        if (lower.contains("women") || lower.contains("handicraft") || lower.contains("homemade")) {
            return "WOMEN_ENTREPRENEUR";
        }
        if (lower.contains("service") || lower.contains("repair") || lower.contains("tailor")) {
            return "SERVICES";
        }
        return "GENERAL";
    }
}
