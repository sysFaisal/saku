package com.saku.backend.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.saku.backend.entity.RefreshToken;
import com.saku.backend.entity.User;
import com.saku.backend.exception.UnauthorizedException;
import com.saku.backend.repository.RefreshTokenRepository;

@Service
public class RefreshTokenService {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final RefreshTokenRepository refreshTokenRepository;
    private final long refreshExpirationDays;

    public RefreshTokenService(
            RefreshTokenRepository refreshTokenRepository,
            @Value("${app.jwt.refresh-expiration-days:7}") long refreshExpirationDays) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.refreshExpirationDays = refreshExpirationDays;
    }

    public long getRefreshExpirationSeconds() {
        return refreshExpirationDays * 24 * 60 * 60;
    }

    @Transactional
    public String createRefreshToken(User user) {
        byte[] randomBytes = new byte[48];
        SECURE_RANDOM.nextBytes(randomBytes);
        String rawToken = Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);

        LocalDateTime now = LocalDateTime.now();
        RefreshToken entity = new RefreshToken();
        entity.setUser(user);
        entity.setTokenHash(hashToken(rawToken));
        entity.setCreatedAt(now);
        entity.setExpiresAt(now.plusDays(refreshExpirationDays));
        refreshTokenRepository.save(entity);

        return rawToken;
    }

    @Transactional
    public RotatedToken verifyAndRotate(String rawToken) {
        if (rawToken == null || rawToken.isBlank()) {
            throw new UnauthorizedException("Refresh token tidak ditemukan");
        }

        RefreshToken existing = refreshTokenRepository.findByTokenHash(hashToken(rawToken))
                .orElseThrow(() -> new UnauthorizedException("Refresh token tidak valid"));

        LocalDateTime now = LocalDateTime.now();
        if (existing.getRevokedAt() != null || existing.getExpiresAt().isBefore(now)) {
            throw new UnauthorizedException("Refresh token sudah kedaluwarsa atau dicabut");
        }

        existing.setRevokedAt(now);
        refreshTokenRepository.save(existing);

        User user = existing.getUser();
        String newRawToken = createRefreshToken(user);
        return new RotatedToken(user, newRawToken);
    }

    @Transactional
    public void revoke(String rawToken) {
        if (rawToken == null || rawToken.isBlank()) {
            return;
        }
        refreshTokenRepository.findByTokenHash(hashToken(rawToken)).ifPresent(token -> {
            if (token.getRevokedAt() == null) {
                token.setRevokedAt(LocalDateTime.now());
                refreshTokenRepository.save(token);
            }
        });
    }

    private String hashToken(String rawToken) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashed = digest.digest(rawToken.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hashed);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 tidak tersedia", e);
        }
    }

    public record RotatedToken(User user, String rawRefreshToken) {
    }
}
