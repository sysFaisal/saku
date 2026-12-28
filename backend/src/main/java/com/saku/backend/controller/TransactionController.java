package com.saku.backend.controller;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.saku.backend.dto.req.CreateTransactionRequest;
import com.saku.backend.dto.req.UpdateTransactionRequest;
import com.saku.backend.dto.res.PagedResponse;
import com.saku.backend.dto.res.TransactionResponse;
import com.saku.backend.dto.res.WebResponse;
import com.saku.backend.entity.enums.TransactionType;
import com.saku.backend.security.AuthInterceptor;
import com.saku.backend.service.TransactionService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @GetMapping
    public ResponseEntity<WebResponse<PagedResponse<TransactionResponse>>> getTransactions(
            @RequestAttribute(AuthInterceptor.CURRENT_USER_ID_ATTR) UUID userId,
            @RequestParam(required = false) UUID monthlyWalletId,
            @RequestParam(required = false) TransactionType type,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int limit) {
        PagedResponse<TransactionResponse> data = transactionService.getTransactions(
                userId, monthlyWalletId, type, from, to, page, limit
        );
        return ResponseEntity.ok(new WebResponse<>(
                HttpStatus.OK.value(),
                "Berhasil mengambil daftar transaksi",
                data
        ));
    }

    @GetMapping("/{id}")
    public ResponseEntity<WebResponse<TransactionResponse>> getTransactionById(
            @RequestAttribute(AuthInterceptor.CURRENT_USER_ID_ATTR) UUID userId,
            @PathVariable UUID id) {
        TransactionResponse data = transactionService.getTransactionById(userId, id);
        return ResponseEntity.ok(new WebResponse<>(
                HttpStatus.OK.value(),
                "Berhasil mengambil detail transaksi",
                data
        ));
    }

    @PostMapping
    public ResponseEntity<WebResponse<TransactionResponse>> createTransaction(
            @RequestAttribute(AuthInterceptor.CURRENT_USER_ID_ATTR) UUID userId,
            @Valid @RequestBody CreateTransactionRequest request) {
        TransactionResponse data = transactionService.createTransaction(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(new WebResponse<>(
                HttpStatus.CREATED.value(),
                "Transaksi berhasil dicatat",
                data
        ));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<WebResponse<TransactionResponse>> updateTransaction(
            @RequestAttribute(AuthInterceptor.CURRENT_USER_ID_ATTR) UUID userId,
            @PathVariable UUID id,
            @Valid @RequestBody UpdateTransactionRequest request) {
        TransactionResponse data = transactionService.updateTransaction(userId, id, request);
        return ResponseEntity.ok(new WebResponse<>(
                HttpStatus.OK.value(),
                "Transaksi berhasil diperbarui",
                data
        ));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<WebResponse<Boolean>> deleteTransaction(
            @RequestAttribute(AuthInterceptor.CURRENT_USER_ID_ATTR) UUID userId,
            @PathVariable UUID id) {
        transactionService.deleteTransaction(userId, id);
        return ResponseEntity.ok(new WebResponse<>(
                HttpStatus.OK.value(),
                "Transaksi berhasil dihapus",
                true
        ));
    }
}
