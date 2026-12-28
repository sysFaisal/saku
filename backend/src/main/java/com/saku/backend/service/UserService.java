package com.saku.backend.service;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.saku.backend.dto.req.LoginUserRequest;
import com.saku.backend.dto.req.RegisterUserRequest;
import com.saku.backend.dto.res.AuthResponse;
import com.saku.backend.entity.User;
import com.saku.backend.entity.Wallet;
import com.saku.backend.entity.enums.UserRole;
import com.saku.backend.exception.ConflictException;
import com.saku.backend.exception.UnauthorizedException;
import com.saku.backend.repository.UserRepository;
import com.saku.backend.repository.WalletRepository;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final WalletRepository walletRepository;
    private final PasswordService passwordService;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;

    public UserService(
            UserRepository userRepository,
            WalletRepository walletRepository,
            PasswordService passwordService,
            JwtService jwtService,
            RefreshTokenService refreshTokenService) {
        this.userRepository = userRepository;
        this.walletRepository = walletRepository;
        this.passwordService = passwordService;
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
    }

    @Transactional
    public User createUser(RegisterUserRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ConflictException("Email sudah terdaftar");
        }

        if (userRepository.existsByUsername(request.getUsername())) {
            throw new ConflictException("Username sudah terdaftar");
        }

        LocalDateTime now = LocalDateTime.now();

        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordService.hash(request.getPassword()));
        user.setRole(UserRole.USER);
        user.setCreatedAt(now);
        User savedUser = userRepository.save(user);

        Wallet wallet = new Wallet();
        wallet.setUser(savedUser);
        wallet.setCreatedAt(now);
        wallet.setUpdatedAt(now);
        walletRepository.save(wallet);

        return savedUser;
    }

    public AuthTokens loginUser(LoginUserRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new UnauthorizedException("Email atau password salah"));

        if (!passwordService.verify(request.getPassword(), user.getPassword())) {
            throw new UnauthorizedException("Email atau password salah");
        }

        String accessToken = jwtService.generateAccessToken(user);
        String refreshToken = refreshTokenService.createRefreshToken(user);
        return new AuthTokens(buildAuthResponse(user, accessToken), refreshToken);
    }

    @Transactional
    public AuthTokens refreshSession(String rawRefreshToken) {
        RefreshTokenService.RotatedToken rotated = refreshTokenService.verifyAndRotate(rawRefreshToken);
        String accessToken = jwtService.generateAccessToken(rotated.user());
        return new AuthTokens(buildAuthResponse(rotated.user(), accessToken), rotated.rawRefreshToken());
    }

    @Transactional
    public void logout(String rawRefreshToken) {
        refreshTokenService.revoke(rawRefreshToken);
    }

    private AuthResponse buildAuthResponse(User user, String accessToken) {
        AuthResponse.UserSummary summary = new AuthResponse.UserSummary(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getRole()
        );
        return new AuthResponse(
                accessToken,
                "Bearer",
                jwtService.getAccessExpirationSeconds(),
                summary
        );
    }

    public record AuthTokens(AuthResponse authResponse, String rawRefreshToken) {
    }
}
