package com.saku.backend.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.saku.backend.dto.res.MonthlyWalletResponse;
import com.saku.backend.dto.res.WalletResponse;
import com.saku.backend.entity.MonthlyWallet;
import com.saku.backend.entity.User;
import com.saku.backend.entity.Wallet;
import com.saku.backend.exception.BadRequestException;
import com.saku.backend.exception.NotFoundException;
import com.saku.backend.repository.MonthlyWalletRepository;
import com.saku.backend.repository.UserRepository;
import com.saku.backend.repository.WalletRepository;

@Service
public class WalletService {

    private final WalletRepository walletRepository;
    private final MonthlyWalletRepository monthlyWalletRepository;
    private final UserRepository userRepository;

    public WalletService(
            WalletRepository walletRepository,
            MonthlyWalletRepository monthlyWalletRepository,
            UserRepository userRepository) {
        this.walletRepository = walletRepository;
        this.monthlyWalletRepository = monthlyWalletRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public WalletResponse getMyWallet(UUID userId) {
        Wallet wallet = getOrCreateOwnedWallet(userId);
        return toWalletResponse(wallet);
    }

    @Transactional
    public List<MonthlyWalletResponse> getMonthlyWalletsByYear(UUID userId, Short year) {
        validateYear(year);
        Wallet wallet = getOrCreateOwnedWallet(userId);
        return monthlyWalletRepository.findAllByWalletIdAndYearOrderByMonthAsc(wallet.getId(), year)
                .stream()
                .map(this::toMonthlyWalletResponse)
                .toList();
    }

    @Transactional
    public MonthlyWalletResponse getOrCreateMonthlyWallet(UUID userId, Short year, Short month) {
        validateYear(year);
        validateMonth(month);

        Wallet wallet = getOrCreateOwnedWallet(userId);
        MonthlyWallet monthlyWallet = monthlyWalletRepository
                .findByWalletIdAndYearAndMonth(wallet.getId(), year, month)
                .orElseGet(() -> createMonthlyWallet(wallet, year, month));

        return toMonthlyWalletResponse(monthlyWallet);
    }

    @Transactional
    public Wallet getOrCreateOwnedWallet(UUID userId) {
        return walletRepository.findByUserId(userId).orElseGet(() -> {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new NotFoundException("User tidak ditemukan"));
            LocalDateTime now = LocalDateTime.now();
            Wallet wallet = new Wallet();
            wallet.setUser(user);
            wallet.setCreatedAt(now);
            wallet.setUpdatedAt(now);
            return walletRepository.save(wallet);
        });
    }

    public MonthlyWallet getOwnedMonthlyWallet(UUID userId, UUID monthlyWalletId) {
        return monthlyWalletRepository.findByIdAndWalletUserId(monthlyWalletId, userId)
                .orElseThrow(() -> new NotFoundException("Monthly wallet tidak ditemukan"));
    }

    private MonthlyWallet createMonthlyWallet(Wallet wallet, Short year, Short month) {
        MonthlyWallet monthlyWallet = new MonthlyWallet();
        monthlyWallet.setWallet(wallet);
        monthlyWallet.setYear(year);
        monthlyWallet.setMonth(month);
        monthlyWallet.setBalance(BigDecimal.ZERO);
        monthlyWallet.setCreatedAt(LocalDateTime.now());
        return monthlyWalletRepository.save(monthlyWallet);
    }

    private void validateYear(Short year) {
        if (year == null || year < 2000 || year > 2100) {
            throw new BadRequestException("Tahun harus di antara 2000 dan 2100");
        }
    }

    private void validateMonth(Short month) {
        if (month == null || month < 1 || month > 12) {
            throw new BadRequestException("Bulan harus di antara 1 dan 12");
        }
    }

    private WalletResponse toWalletResponse(Wallet wallet) {
        return new WalletResponse(
                wallet.getId(),
                wallet.getUser().getId(),
                wallet.getCreatedAt(),
                wallet.getUpdatedAt()
        );
    }

    private MonthlyWalletResponse toMonthlyWalletResponse(MonthlyWallet monthlyWallet) {
        return new MonthlyWalletResponse(
                monthlyWallet.getId(),
                monthlyWallet.getWallet().getId(),
                monthlyWallet.getYear(),
                monthlyWallet.getMonth(),
                monthlyWallet.getBalance(),
                monthlyWallet.getCreatedAt()
        );
    }
}
