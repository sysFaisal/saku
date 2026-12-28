package com.saku.backend.dto.req;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import jakarta.validation.constraints.DecimalMin;
import lombok.Data;

@Data
public class UpdateTransactionRequest {
    private UUID incomeSourceId;

    private UUID expenseSourceId;

    @DecimalMin(value = "0.01", message = "Nominal transaksi harus lebih dari 0")
    private BigDecimal amount;

    private LocalDateTime occurredAt;

    private String note;
}
