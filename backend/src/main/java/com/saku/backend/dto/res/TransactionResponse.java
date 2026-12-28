package com.saku.backend.dto.res;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import com.saku.backend.entity.enums.TransactionType;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TransactionResponse {
    private UUID id;
    private UUID monthlyWalletId;
    private TransactionType type;
    private UUID incomeSourceId;
    private UUID expenseSourceId;
    private String sourceName;
    private BigDecimal amount;
    private LocalDateTime occurredAt;
    private String note;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
