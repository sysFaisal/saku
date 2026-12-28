package com.saku.backend.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.saku.backend.dto.req.CreateExpenseSourceRequest;
import com.saku.backend.dto.req.CreateIncomeSourceRequest;
import com.saku.backend.dto.req.UpdateExpenseBudgetRequest;
import com.saku.backend.dto.res.ExpenseSourceResponse;
import com.saku.backend.dto.res.IncomeSourceResponse;
import com.saku.backend.dto.res.WebResponse;
import com.saku.backend.security.AuthInterceptor;
import com.saku.backend.service.MonthlySourceService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/monthly-wallets/{monthlyWalletId}")
public class MonthlySourceController {

    private final MonthlySourceService monthlySourceService;

    public MonthlySourceController(MonthlySourceService monthlySourceService) {
        this.monthlySourceService = monthlySourceService;
    }

    @GetMapping("/income-sources")
    public ResponseEntity<WebResponse<List<IncomeSourceResponse>>> getIncomeSources(
            @RequestAttribute(AuthInterceptor.CURRENT_USER_ID_ATTR) UUID userId,
            @PathVariable UUID monthlyWalletId) {
        return ResponseEntity.ok(new WebResponse<>(
                HttpStatus.OK.value(),
                "Berhasil mengambil sumber pemasukan bulanan",
                monthlySourceService.getIncomeSources(userId, monthlyWalletId)
        ));
    }

    @PostMapping("/income-sources")
    public ResponseEntity<WebResponse<IncomeSourceResponse>> getOrCreateIncomeSource(
            @RequestAttribute(AuthInterceptor.CURRENT_USER_ID_ATTR) UUID userId,
            @PathVariable UUID monthlyWalletId,
            @Valid @RequestBody CreateIncomeSourceRequest request) {
        IncomeSourceResponse data = monthlySourceService.getOrCreateIncomeSource(userId, monthlyWalletId, request);
        return ResponseEntity.ok(new WebResponse<>(
                HttpStatus.OK.value(),
                "Sumber pemasukan bulanan siap digunakan",
                data
        ));
    }

    @GetMapping("/expense-sources")
    public ResponseEntity<WebResponse<List<ExpenseSourceResponse>>> getExpenseSources(
            @RequestAttribute(AuthInterceptor.CURRENT_USER_ID_ATTR) UUID userId,
            @PathVariable UUID monthlyWalletId) {
        return ResponseEntity.ok(new WebResponse<>(
                HttpStatus.OK.value(),
                "Berhasil mengambil sumber pengeluaran bulanan",
                monthlySourceService.getExpenseSources(userId, monthlyWalletId)
        ));
    }

    @PostMapping("/expense-sources")
    public ResponseEntity<WebResponse<ExpenseSourceResponse>> getOrCreateExpenseSource(
            @RequestAttribute(AuthInterceptor.CURRENT_USER_ID_ATTR) UUID userId,
            @PathVariable UUID monthlyWalletId,
            @Valid @RequestBody CreateExpenseSourceRequest request) {
        ExpenseSourceResponse data = monthlySourceService.getOrCreateExpenseSource(userId, monthlyWalletId, request);
        return ResponseEntity.ok(new WebResponse<>(
                HttpStatus.OK.value(),
                "Sumber pengeluaran bulanan siap digunakan",
                data
        ));
    }

    @PatchMapping("/expense-sources/{expenseSourceId}")
    public ResponseEntity<WebResponse<ExpenseSourceResponse>> updateExpenseBudget(
            @RequestAttribute(AuthInterceptor.CURRENT_USER_ID_ATTR) UUID userId,
            @PathVariable UUID monthlyWalletId,
            @PathVariable UUID expenseSourceId,
            @Valid @RequestBody UpdateExpenseBudgetRequest request) {
        ExpenseSourceResponse data = monthlySourceService.updateExpenseBudget(
                userId, monthlyWalletId, expenseSourceId, request
        );
        return ResponseEntity.ok(new WebResponse<>(
                HttpStatus.OK.value(),
                "Batas budget berhasil diperbarui",
                data
        ));
    }
}
