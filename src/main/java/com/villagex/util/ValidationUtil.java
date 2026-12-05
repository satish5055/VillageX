package com.villagex.util;

import java.math.BigDecimal;
import java.util.regex.Pattern;

/**
 * Shared server-side input validation and normalization helpers.
 */
public final class ValidationUtil {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    private static final Pattern MOBILE_PATTERN =
            Pattern.compile("^[+]?[0-9\\s-]{10,15}$");
    private static final Pattern PINCODE_PATTERN =
            Pattern.compile("^[0-9]{4,10}$");

    private ValidationUtil() {
    }

    public static String requireText(String value, String label, int maxLength) {
        String clean = value == null ? "" : value.trim();
        if (clean.isEmpty()) {
            throw new IllegalArgumentException(label + " is required.");
        }
        if (clean.length() > maxLength) {
            throw new IllegalArgumentException(label + " must be " + maxLength + " characters or fewer.");
        }
        return clean;
    }

    public static String optionalText(String value, String label, int maxLength) {
        if (value == null) {
            return null;
        }
        String clean = value.trim();
        if (clean.isEmpty()) {
            return null;
        }
        if (clean.length() > maxLength) {
            throw new IllegalArgumentException(label + " must be " + maxLength + " characters or fewer.");
        }
        return clean;
    }

    public static String requireEmail(String email) {
        String clean = email == null ? "" : email.trim().toLowerCase();
        if (clean.isEmpty() || clean.length() > 150 || !EMAIL_PATTERN.matcher(clean).matches()) {
            throw new IllegalArgumentException("Please enter a valid email address.");
        }
        return clean;
    }

    public static String requireMobile(String mobile, String label) {
        String clean = mobile == null ? "" : mobile.trim();
        if (clean.isEmpty() || !MOBILE_PATTERN.matcher(clean).matches()) {
            throw new IllegalArgumentException("Please enter a valid " + label + " (10-15 digits).");
        }
        return clean;
    }

    public static String optionalMobile(String mobile, String label) {
        String clean = mobile == null ? "" : mobile.trim();
        if (clean.isEmpty()) {
            return null;
        }
        return requireMobile(clean, label);
    }

    public static String optionalPincode(String pincode) {
        String clean = pincode == null ? "" : pincode.trim();
        if (clean.isEmpty()) {
            return null;
        }
        if (!PINCODE_PATTERN.matcher(clean).matches()) {
            throw new IllegalArgumentException("Pincode must contain 4 to 10 digits.");
        }
        return clean;
    }

    public static void requirePassword(String password) {
        if (password == null || password.isBlank() || password.length() < 8) {
            throw new IllegalArgumentException("Password must be at least 8 characters.");
        }
        if (password.length() > 100) {
            throw new IllegalArgumentException("Password must be 100 characters or fewer.");
        }
    }

    public static BigDecimal requirePositiveAmount(String raw, String label) {
        if (raw == null || raw.isBlank()) {
            throw new IllegalArgumentException(label + " is required.");
        }
        try {
            BigDecimal amount = new BigDecimal(raw.trim());
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException(label + " must be greater than zero.");
            }
            return amount;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(label + " must be a valid number.");
        }
    }

    public static int requireNonNegativeInt(String raw, String label) {
        if (raw == null || raw.isBlank()) {
            throw new IllegalArgumentException(label + " is required.");
        }
        try {
            int val = Integer.parseInt(raw.trim());
            if (val < 0) {
                throw new IllegalArgumentException(label + " cannot be negative.");
            }
            return val;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(label + " must be a whole number.");
        }
    }

    public static Long parseId(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            long id = Long.parseLong(raw.trim());
            return id > 0 ? id : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static String safeInternalPath(String candidate, String contextPath, String fallback) {
        if (candidate == null || candidate.isBlank()) {
            return fallback;
        }
        String trimmed = candidate.trim();
        if (!trimmed.startsWith("/") || trimmed.startsWith("//") || trimmed.contains("\r") || trimmed.contains("\n")) {
            return fallback;
        }
        if (contextPath != null && !contextPath.isEmpty() && trimmed.startsWith(contextPath + "/")) {
            return trimmed.substring(contextPath.length());
        }
        return trimmed;
    }
}
