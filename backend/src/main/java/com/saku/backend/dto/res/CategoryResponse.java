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
public class CategoryResponse {
    private UUID id;
    private String name;
    private IconResponse icon;
    private BigDecimal budgetDefault;
    private boolean isDefault;
    private LocalDateTime createdAt;
}
