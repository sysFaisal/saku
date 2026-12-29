package com.saku.backend.controller;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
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
import com.saku.backend.security.AuthCookieFactory;
import com.saku.backend.service.RefreshTokenService;
import com.saku.backend.service.UserService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/auth")
public class UserController {

    private final UserService userService;
    private final RefreshTokenService refreshTokenService;
    private final AuthCookieFactory cookieFactory;

    public UserController(
            UserService userService,
            RefreshTokenService refreshTokenService,
            AuthCookieFactory cookieFactory) {
        this.userService = userService;
        this.refreshTokenService = refreshTokenService;
        this.cookieFactory = cookieFactory;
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

        WebResponse<AuthResponse> response = new WebResponse<>(
                HttpStatus.OK.value(),
                "Login berhasil",
                tokens.authResponse()
        );
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE,
                        cookieFactory.refreshCookie(tokens.rawRefreshToken(),
                                refreshTokenService.getRefreshExpirationSeconds()).toString())
                .header(HttpHeaders.SET_COOKIE, cookieFactory.csrfCookie().toString())
                .body(response);
    }

    @PostMapping("/refresh")
    public ResponseEntity<WebResponse<AuthResponse>> refresh(
            @CookieValue(name = AuthCookieFactory.REFRESH_COOKIE_NAME, required = false) String refreshToken,
            HttpServletRequest request) {
        cookieFactory.assertCsrf(request);

        UserService.AuthTokens tokens = userService.refreshSession(refreshToken);

        WebResponse<AuthResponse> response = new WebResponse<>(
                HttpStatus.OK.value(),
                "Token berhasil diperbarui",
                tokens.authResponse()
        );
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE,
                        cookieFactory.refreshCookie(tokens.rawRefreshToken(),
                                refreshTokenService.getRefreshExpirationSeconds()).toString())
                .header(HttpHeaders.SET_COOKIE, cookieFactory.csrfCookie().toString())
                .body(response);
    }

    @PostMapping("/logout")
    public ResponseEntity<WebResponse<Boolean>> logout(
            @CookieValue(name = AuthCookieFactory.REFRESH_COOKIE_NAME, required = false) String refreshToken,
            HttpServletRequest request) {
        if (refreshToken != null && !refreshToken.isBlank()) {
            cookieFactory.assertCsrf(request);
            userService.logout(refreshToken);
        }

        WebResponse<Boolean> response = new WebResponse<>(
                HttpStatus.OK.value(),
                "Logout berhasil",
                true
        );
        return ResponseEntity.ok()
                // max-age 0 menghapus kedua cookie di browser
                .header(HttpHeaders.SET_COOKIE, cookieFactory.refreshCookie("", 0).toString())
                .header(HttpHeaders.SET_COOKIE, cookieFactory.clearCsrfCookie().toString())
                .body(response);
    }
}
