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
public class MonthlyWalletResponse {
    private UUID id;
    private UUID walletId;
    private Short year;
    private Short month;
    private BigDecimal balance;
    private LocalDateTime createdAt;
}
