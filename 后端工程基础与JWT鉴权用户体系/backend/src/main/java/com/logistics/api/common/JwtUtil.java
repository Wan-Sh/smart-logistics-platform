package com.logistics.api.common;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Standard RFC 7519 HMAC-SHA256 JWT utility.
 * Payload contains: sub (userId), username, role, iat, exp (24h).
 */
@Component
public class JwtUtil {
    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final long EXPIRE_SECONDS = 24 * 3600L;
    private final String secret;

    public JwtUtil(@Value("${jwt.secret:SmartLogisticsPlatformJwtSecretKey2026ForHS256Auth!}") String secret) {
        this.secret = secret;
    }

    public String generateToken(long userId, String username, String role) {
        long now = System.currentTimeMillis() / 1000L;
        Map<String, Object> header = Map.of("alg", "HS256", "typ", "JWT");
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("sub", userId);
        payload.put("username", username);
        payload.put("role", role);
        payload.put("iat", now);
        payload.put("exp", now + EXPIRE_SECONDS);
        try {
            String h = b64(MAPPER.writeValueAsBytes(header));
            String p = b64(MAPPER.writeValueAsBytes(payload));
            String sig = sign(h + "." + p);
            return h + "." + p + "." + sig;
        } catch (Exception e) {
            throw new IllegalStateException("JWT sign failed", e);
        }
    }

    public Map<String, Object> parseAndVerify(String token) {
        if (token == null || token.isBlank()) return null;
        String[] parts = token.split("\\.");
        if (parts.length != 3) return null;
        try {
            String expected = sign(parts[0] + "." + parts[1]);
            if (!MessageDigest.isEqual(
                    expected.getBytes(StandardCharsets.UTF_8),
                    parts[2].getBytes(StandardCharsets.UTF_8))) {
                return null;
            }
            byte[] jsonBytes = Base64.getUrlDecoder().decode(parts[1]);
            Map<String, Object> claims = MAPPER.readValue(jsonBytes, new TypeReference<>() {});
            Object expObj = claims.get("exp");
            long exp = expObj instanceof Number ? ((Number) expObj).longValue() : 0L;
            long now = System.currentTimeMillis() / 1000L;
            if (exp <= now) return null;
            return claims;
        } catch (Exception e) {
            return null;
        }
    }

    private String sign(String data) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        return b64(mac.doFinal(data.getBytes(StandardCharsets.UTF_8)));
    }

    private static String b64(byte[] bytes) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
