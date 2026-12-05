package com.villagex.service;

import com.villagex.dao.UserDAO;
import com.villagex.dao.VillageDAO;
import com.villagex.model.Business;
import com.villagex.model.User;
import com.villagex.model.Village;
import com.villagex.util.SecurityUtil;
import com.villagex.util.ValidationUtil;
import jakarta.persistence.PersistenceException;
import org.mindrot.jbcrypt.BCrypt;
import java.time.LocalDateTime;

/**
 * Handles user registration, authentication, profile updates, password resets, and account status.
 */
public class AuthService {

    public record AuthOutcome(User user, String error) {
        public boolean isSuccess() {
            return user != null && error == null;
        }
    }

    public record PasswordResetResult(boolean smtpConfigured, boolean emailSent, String message) {
    }

    private final UserDAO users;
    private final VillageDAO villages;
    private final EmailService emailService;

    public AuthService() {
        this(new UserDAO(), new VillageDAO(), new EmailService());
    }

    public AuthService(UserDAO users) {
        this(users, null, new EmailService());
    }

    public AuthService(UserDAO users, VillageDAO villages, EmailService emailService) {
        if (users == null) {
            throw new IllegalArgumentException("UserDAO must not be null.");
        }
        this.users = users;
        this.villages = villages;
        this.emailService = emailService != null ? emailService : new EmailService();
    }

    public void register(String name, String email, String password) {
        registerCustomer(name, email, null, password, null, null, null, null);
    }

    public User registerCustomer(
            String name,
            String email,
            String mobileNumber,
            String password,
            String villageName,
            String district,
            String state,
            String pincode
    ) {
        String cleanName = ValidationUtil.requireText(name, "Full name", 100);
        String cleanEmail = ValidationUtil.requireEmail(email);
        String cleanMobile = ValidationUtil.optionalMobile(mobileNumber, "mobile number");
        ValidationUtil.requirePassword(password);

        if (users.findByEmail(cleanEmail) != null) {
            throw new IllegalArgumentException("Email is already registered.");
        }

        User user = new User();
        user.setFullName(cleanName);
        user.setEmail(cleanEmail);
        user.setMobileNumber(cleanMobile);
        user.setPasswordHash(BCrypt.hashpw(password, BCrypt.gensalt()));
        user.setRole(SecurityUtil.ROLE_CUSTOMER);
        user.setStatus(SecurityUtil.STATUS_ACTIVE);

        Village village = resolveVillage(villageName, district, state, pincode);
        if (village != null) {
            user.setVillage(village);
        }

        try {
            users.save(user);
            return user;
        } catch (PersistenceException e) {
            if (users.findByEmail(cleanEmail) != null) {
                throw new IllegalArgumentException("Email is already registered.");
            }
            throw e;
        }
    }

    public void registerVendor(
            String ownerName,
            String email,
            String password,
            String businessName,
            String businessType,
            String description
    ) {
        String cleanOwnerName = ValidationUtil.requireText(ownerName, "Owner name", 100);
        String cleanEmail = ValidationUtil.requireEmail(email);
        ValidationUtil.requirePassword(password);

        String cleanBusinessName = ValidationUtil.requireText(businessName, "Business name", 150);
        String cleanBusinessType = ValidationUtil.requireText(businessType, "Business type", 100);
        String cleanDescription = ValidationUtil.optionalText(description, "Business description", 1000);

        if (users.findByEmail(cleanEmail) != null) {
            throw new IllegalArgumentException("Email is already registered.");
        }

        User vendor = new User();
        vendor.setFullName(cleanOwnerName);
        vendor.setEmail(cleanEmail);
        vendor.setPasswordHash(BCrypt.hashpw(password, BCrypt.gensalt()));
        vendor.setRole(SecurityUtil.ROLE_VENDOR);
        vendor.setStatus(SecurityUtil.STATUS_ACTIVE);

        Business business = new Business();
        business.setBusinessName(cleanBusinessName);
        business.setBusinessType(cleanBusinessType);
        business.setDescription(cleanDescription);
        business.setVerificationStatus("PENDING");
        vendor.addBusiness(business);

        try {
            users.saveVendorWithBusiness(vendor, business);
        } catch (PersistenceException e) {
            if (users.findByEmail(cleanEmail) != null) {
                throw new IllegalArgumentException("Email is already registered.");
            }
            throw e;
        }
    }

    public User createAdmin(String fullName, String email, String password) {
        String cleanName = ValidationUtil.requireText(fullName, "Admin name", 100);
        String cleanEmail = ValidationUtil.requireEmail(email);
        ValidationUtil.requirePassword(password);

        if (users.findByEmail(cleanEmail) != null) {
            throw new IllegalArgumentException("Email is already registered.");
        }

        User admin = new User();
        admin.setFullName(cleanName);
        admin.setEmail(cleanEmail);
        admin.setPasswordHash(BCrypt.hashpw(password, BCrypt.gensalt()));
        admin.setRole(SecurityUtil.ROLE_ADMIN);
        admin.setStatus(SecurityUtil.STATUS_ACTIVE);
        users.save(admin);
        return admin;
    }

    public User login(String email, String password) {
        AuthOutcome outcome = authenticate(email, password);
        return outcome.isSuccess() ? outcome.user() : null;
    }

    public AuthOutcome authenticate(String email, String password) {
        if (email == null || email.isBlank() || password == null || password.isEmpty()) {
            return new AuthOutcome(null, "Invalid email or password.");
        }
        User user = users.findByEmail(email.trim().toLowerCase());
        if (user == null || user.getPasswordHash() == null) {
            return new AuthOutcome(null, "Invalid email or password.");
        }
        boolean matches;
        try {
            matches = BCrypt.checkpw(password, user.getPasswordHash());
        } catch (IllegalArgumentException e) {
            return new AuthOutcome(null, "Invalid email or password.");
        }
        if (!matches) {
            return new AuthOutcome(null, "Invalid email or password.");
        }
        if (!user.isActiveAccount()) {
            return new AuthOutcome(null, "Your account is currently " + user.getStatus().toLowerCase() + ". Please contact the administrator.");
        }
        return new AuthOutcome(user, null);
    }

    public User findById(Long userId) {
        return users.findById(userId);
    }

    public User updateProfile(
            Long userId,
            String fullName,
            String mobileNumber,
            String villageName,
            String district,
            String state,
            String pincode
    ) {
        User user = users.findById(userId);
        if (user == null) {
            throw new IllegalArgumentException("User account not found.");
        }
        user.setFullName(ValidationUtil.requireText(fullName, "Full name", 100));
        user.setMobileNumber(ValidationUtil.optionalMobile(mobileNumber, "mobile number"));

        Village village = resolveVillage(villageName, district, state, pincode);
        if (village != null) {
            user.setVillage(village);
        }
        return users.update(user);
    }

    public void changePassword(Long userId, String currentPassword, String newPassword) {
        User user = users.findById(userId);
        if (user == null) {
            throw new IllegalArgumentException("User account not found.");
        }
        if (currentPassword == null || currentPassword.isEmpty()
                || !BCrypt.checkpw(currentPassword, user.getPasswordHash())) {
            throw new IllegalArgumentException("Current password is incorrect.");
        }
        ValidationUtil.requirePassword(newPassword);
        if (BCrypt.checkpw(newPassword, user.getPasswordHash())) {
            throw new IllegalArgumentException("New password must be different from your current password.");
        }
        user.setPasswordHash(BCrypt.hashpw(newPassword, BCrypt.gensalt()));
        user.setResetTokenHash(null);
        user.setResetTokenExpiresAt(null);
        users.update(user);
    }

    public PasswordResetResult initiatePasswordReset(String email, String resetBaseUrl) {
        String cleanEmail = ValidationUtil.requireEmail(email);
        if (!emailService.isConfigured()) {
            return new PasswordResetResult(
                    false,
                    false,
                    "Password reset email could not be sent because SMTP credentials are not configured "
                            + "(set VILLAGEX_SMTP_HOST, VILLAGEX_SMTP_USER, and VILLAGEX_SMTP_PASSWORD)."
            );
        }

        User user = users.findByEmail(cleanEmail);
        if (user != null && user.isActiveAccount()) {
            String rawToken = SecurityUtil.generateSecureToken();
            user.setResetTokenHash(SecurityUtil.sha256Hex(rawToken));
            user.setResetTokenExpiresAt(LocalDateTime.now().plusMinutes(30));
            users.update(user);

            String resetLink = resetBaseUrl + "?token=" + rawToken;
            String body = "Hello " + user.getFullName() + ",\n\n"
                    + "We received a request to reset your VillageX password.\n"
                    + "Use the link below within 30 minutes:\n"
                    + resetLink + "\n\n"
                    + "If you did not request this, you can safely ignore this email.";
            EmailService.SendResult result = emailService.sendEmail(
                    user.getEmail(),
                    "VillageX Password Reset",
                    body
            );
            if (!result.sent()) {
                return new PasswordResetResult(true, false, result.message());
            }
        }

        return new PasswordResetResult(
                true,
                true,
                "If an active account exists for that email, a password reset link has been sent."
        );
    }

    public boolean isResetTokenValid(String rawToken) {
        if (rawToken == null || rawToken.isBlank()) {
            return false;
        }
        User user = users.findByResetTokenHash(SecurityUtil.sha256Hex(rawToken.trim()));
        return user != null
                && user.getResetTokenExpiresAt() != null
                && user.getResetTokenExpiresAt().isAfter(LocalDateTime.now());
    }

    public void resetPassword(String rawToken, String newPassword) {
        if (rawToken == null || rawToken.isBlank()) {
            throw new IllegalArgumentException("Invalid or missing password reset token.");
        }
        ValidationUtil.requirePassword(newPassword);

        User user = users.findByResetTokenHash(SecurityUtil.sha256Hex(rawToken.trim()));
        if (user == null || user.getResetTokenExpiresAt() == null
                || !user.getResetTokenExpiresAt().isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("Password reset link is invalid or has expired.");
        }
        user.setPasswordHash(BCrypt.hashpw(newPassword, BCrypt.gensalt()));
        user.setResetTokenHash(null);
        user.setResetTokenExpiresAt(null);
        users.update(user);
    }

    public User updateAccountStatus(Long targetUserId, String newStatus, Long actingAdminId) {
        if (targetUserId == null) {
            throw new IllegalArgumentException("Target user ID is required.");
        }
        if (actingAdminId != null && actingAdminId.equals(targetUserId)
                && !SecurityUtil.STATUS_ACTIVE.equalsIgnoreCase(newStatus)) {
            throw new IllegalArgumentException("Administrators cannot suspend their own account.");
        }
        String normalized = newStatus == null ? "" : newStatus.trim().toUpperCase();
        if (!SecurityUtil.STATUS_ACTIVE.equals(normalized)
                && !SecurityUtil.STATUS_SUSPENDED.equals(normalized)
                && !SecurityUtil.STATUS_INACTIVE.equals(normalized)) {
            throw new IllegalArgumentException("Invalid account status: " + newStatus);
        }
        User user = users.findById(targetUserId);
        if (user == null) {
            throw new IllegalArgumentException("User not found.");
        }
        user.setStatus(normalized);
        return users.update(user);
    }

    public boolean hasAnyAdmin() {
        return users.countByRole(SecurityUtil.ROLE_ADMIN) > 0;
    }

    private Village resolveVillage(String villageName, String district, String state, String pincode) {
        if (villages == null || villageName == null || villageName.isBlank()) {
            return null;
        }
        String cleanVillage = ValidationUtil.requireText(villageName, "Village name", 100);
        String cleanDistrict = ValidationUtil.optionalText(district, "District", 100);
        String cleanState = ValidationUtil.optionalText(state, "State", 100);
        String cleanPincode = ValidationUtil.optionalPincode(pincode);
        return villages.findOrCreate(cleanVillage, cleanDistrict, cleanState, cleanPincode);
    }
}
