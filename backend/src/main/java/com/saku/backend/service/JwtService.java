package com.saku.backend.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.saku.backend.entity.User;
import com.saku.backend.exception.UnauthorizedException;

@Service
public class JwtService {

    private static final String HMAC_ALG = "HmacSHA256";
    private static final String HEADER_JSON = "{\"alg\":\"HS256\",\"typ\":\"JWT\"}";
    private static final Pattern SUB_PATTERN = Pattern.compile("\"sub\":\"([^\"]+)\"");
    private static final Pattern EXP_PATTERN = Pattern.compile("\"exp\":(\\d+)");

    private final byte[] secretBytes;
    private final long accessExpirationSeconds;

    public JwtService(
            @Value("${app.jwt.secret}") String secret,
            @Value("${app.jwt.access-expiration-seconds:900}") long accessExpirationSeconds) {
        this.secretBytes = secret.getBytes(StandardCharsets.UTF_8);
        this.accessExpirationSeconds = accessExpirationSeconds;
    }

    public long getAccessExpirationSeconds() {
        return accessExpirationSeconds;
    }

    public String generateAccessToken(User user) {
        long now = Instant.now().getEpochSecond();
        long exp = now + accessExpirationSeconds;

        String payloadJson = String.format(
                "{\"sub\":\"%s\",\"role\":\"%s\",\"iat\":%d,\"exp\":%d}",
                user.getId(), user.getRole().name(), now, exp
        );

        String encodedHeader = base64UrlEncode(HEADER_JSON.getBytes(StandardCharsets.UTF_8));
        String encodedPayload = base64UrlEncode(payloadJson.getBytes(StandardCharsets.UTF_8));
        String signingInput = encodedHeader + "." + encodedPayload;
        String signature = base64UrlEncode(sign(signingInput));

        return signingInput + "." + signature;
    }

    public UUID extractUserId(String token) {
        if (token == null || token.isBlank()) {
            throw new UnauthorizedException("Token tidak ditemukan");
        }

        String[] parts = token.split("\\.");
        if (parts.length != 3) {
            throw new UnauthorizedException("Format token tidak valid");
        }

        String signingInput = parts[0] + "." + parts[1];
        byte[] expectedSig = sign(signingInput);
        byte[] actualSig;
        try {
            actualSig = Base64.getUrlDecoder().decode(parts[2]);
        } catch (IllegalArgumentException e) {
            throw new UnauthorizedException("Token tidak valid");
        }

        if (!MessageDigest.isEqual(expectedSig, actualSig)) {
            throw new UnauthorizedException("Signature token tidak valid");
        }

        String payloadJson = new String(Base64.getUrlDecoder().decode(parts[1]), StandardCharsets.UTF_8);
        long exp = extractLongClaim(payloadJson, EXP_PATTERN, "exp");
        if (Instant.now().getEpochSecond() >= exp) {
            throw new UnauthorizedException("Token sudah kedaluwarsa");
        }

        String sub = extractStringClaim(payloadJson, SUB_PATTERN, "sub");
        try {
            return UUID.fromString(sub);
        } catch (IllegalArgumentException e) {
            throw new UnauthorizedException("Subject token tidak valid");
        }
    }

    private byte[] sign(String data) {
        try {
            Mac mac = Mac.getInstance(HMAC_ALG);
            mac.init(new SecretKeySpec(secretBytes, HMAC_ALG));
            return mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) {
            throw new IllegalStateException("Gagal membuat signature JWT", e);
        }
    }

    private String base64UrlEncode(byte[] bytes) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String extractStringClaim(String json, Pattern pattern, String claimName) {
        Matcher matcher = pattern.matcher(json);
        if (!matcher.find()) {
            throw new UnauthorizedException("Claim " + claimName + " tidak ditemukan");
        }
        return matcher.group(1);
    }

    private long extractLongClaim(String json, Pattern pattern, String claimName) {
        Matcher matcher = pattern.matcher(json);
        if (!matcher.find()) {
            throw new UnauthorizedException("Claim " + claimName + " tidak ditemukan");
        }
        return Long.parseLong(matcher.group(1));
    }
}
