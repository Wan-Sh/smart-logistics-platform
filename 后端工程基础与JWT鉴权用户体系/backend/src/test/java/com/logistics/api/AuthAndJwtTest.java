package com.logistics.api;

import com.logistics.api.common.JwtUtil;
import com.logistics.api.common.PasswordUtil;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Module 1 Basic-Path Unit Tests: BCrypt hashing & HS256 JWT verification.
 */
class AuthAndJwtTest {
    private final JwtUtil jwtUtil = new JwtUtil("UnitTestSecretKeyForSmartLogisticsPlatform2026!!");

    @Test
    void bcryptHashAndVerify() {
        String h1 = PasswordUtil.hash("admin123");
        String h2 = PasswordUtil.hash("admin123");
        assertTrue(h1.startsWith("$2a$") || h1.startsWith("$2b$"));
        assertNotEquals(h1, h2, "Salted BCrypt hashes for same password must differ");
        assertTrue(PasswordUtil.matches("admin123", h1));
        assertFalse(PasswordUtil.matches("wrongPwd", h1));
        assertFalse(PasswordUtil.matches("", h1));
    }

    @Test
    void jwtGenerateVerifyAndTamperReject() {
        String token = jwtUtil.generateToken(2L, "shipper01", "SHIPPER");
        Map<String, Object> claims = jwtUtil.parseAndVerify(token);
        assertNotNull(claims);
        assertEquals(2, ((Number) claims.get("sub")).intValue());
        assertEquals("shipper01", claims.get("username"));
        assertEquals("SHIPPER", claims.get("role"));

        // Tampered signature must fail
        assertNull(jwtUtil.parseAndVerify(token + "x"));
        assertNull(jwtUtil.parseAndVerify("invalid.token"));
    }
}
