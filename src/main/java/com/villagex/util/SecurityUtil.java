package com.villagex.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Set;

/**
 * Role definitions, account status constants, and cryptographic token utilities.
 */
public final class SecurityUtil {

    public static final String ROLE_CUSTOMER = "CUSTOMER";
    public static final String ROLE_VENDOR = "VENDOR";
    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_DELIVERY_PARTNER = "DELIVERY_PARTNER";

    public static final Set<String> ALL_ROLES = Set.of(
            ROLE_CUSTOMER, ROLE_VENDOR, ROLE_ADMIN, ROLE_DELIVERY_PARTNER
    );

    public static final String STATUS_ACTIVE = "ACTIVE";
    public static final String STATUS_SUSPENDED = "SUSPENDED";
    public static final String STATUS_INACTIVE = "INACTIVE";

    private static final SecureRandom RANDOM = new SecureRandom();

    private SecurityUtil() {
    }

    public static String generateSecureToken() {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    public static String sha256Hex(String value) {
        if (value == null) {
            return null;
        }
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(value.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(digest.length * 2);
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 algorithm unavailable", e);
        }
    }

    public static String dashboardPathForRole(String role) {
        if (ROLE_ADMIN.equals(role)) {
            return "/admin/dashboard";
        }
        if (ROLE_VENDOR.equals(role)) {
            return "/vendor/dashboard";
        }
        if (ROLE_DELIVERY_PARTNER.equals(role)) {
            return "/delivery/dashboard";
        }
        if (ROLE_CUSTOMER.equals(role)) {
            return "/customer/dashboard";
        }
        return "/index.jsp";
    }
}
