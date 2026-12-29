package com.saku.backend.security;

import java.security.SecureRandom;
import java.util.Base64;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

import com.saku.backend.exception.UnauthorizedException;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;

/**
 * Builds the refresh cookie and enforces CSRF double-submit for
 * cookie-authenticated endpoints (refresh/logout).
 */
@Component
public class AuthCookieFactory {

    public static final String REFRESH_COOKIE_NAME = "refresh_token";
    public static final String CSRF_COOKIE_NAME = "saku_csrf";
    public static final String CSRF_HEADER_NAME = "X-CSRF-Token";

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final Base64.Encoder B64 = Base64.getUrlEncoder().withoutPadding();

    private final boolean secure;

    public AuthCookieFactory(@Value("${app.auth.cookie-secure:false}") boolean secure) {
        this.secure = secure;
    }

    public ResponseCookie refreshCookie(String value, long maxAgeSeconds) {
        return ResponseCookie.from(REFRESH_COOKIE_NAME, value)
                .httpOnly(true)
                .secure(secure)
                .path("/api/v1/auth")
                .sameSite("Strict")
                .maxAge(maxAgeSeconds)
                .build();
    }

    public ResponseCookie csrfCookie() {
        return ResponseCookie.from(CSRF_COOKIE_NAME, randomToken())
                .httpOnly(false)
                .secure(secure)
                .path("/")
                .sameSite("Strict")
                .maxAge(24 * 60 * 60)
                .build();
    }

    public ResponseCookie clearCsrfCookie() {
        return ResponseCookie.from(CSRF_COOKIE_NAME, "")
                .httpOnly(false)
                .secure(secure)
                .path("/")
                .sameSite("Strict")
                .maxAge(0)
                .build();
    }

    /**
     * Header must equal the CSRF cookie. Cross-site attackers can trigger the
     * request but cannot read the cookie to mirror it into the header.
     */
    public void assertCsrf(HttpServletRequest request) {
        String cookie = readCookie(request, CSRF_COOKIE_NAME);
        String header = request.getHeader(CSRF_HEADER_NAME);
        if (cookie == null || header == null || !constantTimeEquals(cookie, header)) {
            throw new UnauthorizedException("CSRF token tidak valid");
        }
    }

    private static String readCookie(HttpServletRequest request, String name) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return null;
        }
        for (Cookie cookie : cookies) {
            if (name.equals(cookie.getName())) {
                return cookie.getValue();
            }
        }
        return null;
    }

    private static boolean constantTimeEquals(String a, String b) {
        return java.security.MessageDigest.isEqual(
                a.getBytes(java.nio.charset.StandardCharsets.UTF_8),
                b.getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }

    private static String randomToken() {
        byte[] bytes = new byte[32];
        SECURE_RANDOM.nextBytes(bytes);
        return B64.encodeToString(bytes);
    }
}
