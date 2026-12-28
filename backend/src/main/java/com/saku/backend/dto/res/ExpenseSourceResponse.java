package com.saku.backend.dto.res;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ExpenseSourceResponse {
    private UUID id;
    private UUID templateId;
    private UUID monthlyWalletId;
    private String name;
    private IconResponse icon;
    private BigDecimal balanceUse;
    private BigDecimal budgetLimit;
    private LocalDateTime createdAt;
}
