package com.saku.backend.controller;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.saku.backend.dto.req.LoginUserRequest;
import com.saku.backend.dto.req.RegisterUserRequest;
import com.saku.backend.dto.res.AuthResponse;
import com.saku.backend.dto.res.WebResponse;
import com.saku.backend.service.RefreshTokenService;
import com.saku.backend.service.UserService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/auth")
public class UserController {

    private static final String REFRESH_COOKIE_NAME = "refresh_token";

    private final UserService userService;
    private final RefreshTokenService refreshTokenService;

    public UserController(UserService userService, RefreshTokenService refreshTokenService) {
        this.userService = userService;
        this.refreshTokenService = refreshTokenService;
    }

    @PostMapping("/register")
    public ResponseEntity<WebResponse<Boolean>> createUser(@Valid @RequestBody RegisterUserRequest request) {
        userService.createUser(request);

        WebResponse<Boolean> response = new WebResponse<>(
                HttpStatus.CREATED.value(),
                "User berhasil didaftarkan",
                true
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<WebResponse<AuthResponse>> loginUser(@Valid @RequestBody LoginUserRequest request) {
        UserService.AuthTokens tokens = userService.loginUser(request);
        ResponseCookie cookie = buildRefreshCookie(
                tokens.rawRefreshToken(),
                refreshTokenService.getRefreshExpirationSeconds()
        );

        WebResponse<AuthResponse> response = new WebResponse<>(
                HttpStatus.OK.value(),
                "Login berhasil",
                tokens.authResponse()
        );
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(response);
    }

    @PostMapping("/refresh")
    public ResponseEntity<WebResponse<AuthResponse>> refresh(
            @CookieValue(name = REFRESH_COOKIE_NAME, required = false) String refreshToken) {
        UserService.AuthTokens tokens = userService.refreshSession(refreshToken);
        ResponseCookie cookie = buildRefreshCookie(
                tokens.rawRefreshToken(),
                refreshTokenService.getRefreshExpirationSeconds()
        );

        WebResponse<AuthResponse> response = new WebResponse<>(
                HttpStatus.OK.value(),
                "Token berhasil diperbarui",
                tokens.authResponse()
        );
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(response);
    }

    @PostMapping("/logout")
    public ResponseEntity<WebResponse<Boolean>> logout(
            @CookieValue(name = REFRESH_COOKIE_NAME, required = false) String refreshToken) {
        userService.logout(refreshToken);
        ResponseCookie clearCookie = buildRefreshCookie("", 0);

        WebResponse<Boolean> response = new WebResponse<>(
                HttpStatus.OK.value(),
                "Logout berhasil",
                true
        );
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, clearCookie.toString())
                .body(response);
    }

    private ResponseCookie buildRefreshCookie(String value, long maxAgeSeconds) {
        return ResponseCookie.from(REFRESH_COOKIE_NAME, value)
                .httpOnly(true)
                .path("/api/v1/auth")
                .sameSite("Lax")
                .maxAge(maxAgeSeconds)
                .build();
    }
}
