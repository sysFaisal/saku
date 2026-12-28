package com.saku.backend.dto.req;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import com.saku.backend.entity.enums.TransactionType;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateTransactionRequest {
    @NotNull(message = "monthlyWalletId tidak boleh kosong")
    private UUID monthlyWalletId;

    @NotNull(message = "type tidak boleh kosong")
    private TransactionType type;

    private UUID incomeSourceId;

    private UUID expenseSourceId;

    @NotNull(message = "amount tidak boleh kosong")
    @DecimalMin(value = "0.01", message = "Nominal transaksi harus lebih dari 0")
    private BigDecimal amount;

    private LocalDateTime occurredAt;

    private String note;
}
