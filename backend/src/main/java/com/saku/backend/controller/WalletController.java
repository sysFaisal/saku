package com.saku.backend.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.saku.backend.dto.res.MonthlyWalletResponse;
import com.saku.backend.dto.res.WalletResponse;
import com.saku.backend.dto.res.WebResponse;
import com.saku.backend.security.AuthInterceptor;
import com.saku.backend.service.WalletService;

@RestController
@RequestMapping("/api/v1/wallet")
public class WalletController {

    private final WalletService walletService;

    public WalletController(WalletService walletService) {
        this.walletService = walletService;
    }

    @GetMapping
    public ResponseEntity<WebResponse<WalletResponse>> getMyWallet(
            @RequestAttribute(AuthInterceptor.CURRENT_USER_ID_ATTR) UUID userId) {
        WalletResponse data = walletService.getMyWallet(userId);
        return ResponseEntity.ok(new WebResponse<>(
                HttpStatus.OK.value(),
                "Berhasil mengambil data wallet",
                data
        ));
    }

    @GetMapping("/monthly")
    public ResponseEntity<WebResponse<List<MonthlyWalletResponse>>> getMonthlyWalletsByYear(
            @RequestAttribute(AuthInterceptor.CURRENT_USER_ID_ATTR) UUID userId,
            @RequestParam Short year) {
        List<MonthlyWalletResponse> data = walletService.getMonthlyWalletsByYear(userId, year);
        return ResponseEntity.ok(new WebResponse<>(
                HttpStatus.OK.value(),
                "Berhasil mengambil daftar monthly wallet",
                data
        ));
    }

    @GetMapping("/monthly/{year}/{month}")
    public ResponseEntity<WebResponse<MonthlyWalletResponse>> getOrCreateMonthlyWallet(
            @RequestAttribute(AuthInterceptor.CURRENT_USER_ID_ATTR) UUID userId,
            @PathVariable Short year,
            @PathVariable Short month) {
        MonthlyWalletResponse data = walletService.getOrCreateMonthlyWallet(userId, year, month);
        return ResponseEntity.ok(new WebResponse<>(
                HttpStatus.OK.value(),
                "Berhasil mengambil monthly wallet",
                data
        ));
    }
}
