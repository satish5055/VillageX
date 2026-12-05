package com.villagex;

import com.villagex.util.FileStorageUtil;
import com.villagex.util.SecurityUtil;
import com.villagex.util.ValidationUtil;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class Phase10SecurityValidationTest {

    @Test
    void validationUtilRejectsInvalidInputsAndUnsafeRedirects() {
        assertThrows(IllegalArgumentException.class, () -> ValidationUtil.requireEmail("bad-email"));
        assertThrows(IllegalArgumentException.class, () -> ValidationUtil.requireMobile("123", "phone"));
        assertThrows(IllegalArgumentException.class, () -> ValidationUtil.requirePassword("short"));
        assertThrows(IllegalArgumentException.class, () -> ValidationUtil.requirePositiveAmount("-5", "Price"));
        assertThrows(IllegalArgumentException.class, () -> ValidationUtil.requireNonNegativeInt("-1", "Stock"));

        assertEquals(new BigDecimal("49.50"), ValidationUtil.requirePositiveAmount("49.50", "Price"));
        assertEquals("/customer/orders",
                ValidationUtil.safeInternalPath("https://evil.example/phish", "/VillageX", "/customer/orders"));
        assertEquals("/customer/orders",
                ValidationUtil.safeInternalPath("//evil.example", "/VillageX", "/customer/orders"));
        assertEquals("/products",
                ValidationUtil.safeInternalPath("/VillageX/products", "/VillageX", "/index.jsp"));
    }

    @Test
    void fileStoragePreventsPathTraversal() {
        assertNull(FileStorageUtil.resolveStoredPath("../hibernate.cfg.xml"));
        assertNull(FileStorageUtil.resolveStoredPath("vendor-docs/../../etc/passwd"));
        assertNull(FileStorageUtil.resolveStoredPath(""));
    }

    @Test
    void sha256TokenHashingIsDeterministicAndFixedLength() {
        String raw = SecurityUtil.generateSecureToken();
        String hash = SecurityUtil.sha256Hex(raw);
        assertEquals(64, hash.length());
        assertEquals(hash, SecurityUtil.sha256Hex(raw));
    }
}
