package com.saku.backend.dto.req;

import java.math.BigDecimal;
import java.util.UUID;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateExpenseSourceRequest {
    @NotNull(message = "templateId tidak boleh kosong")
    private UUID templateId;

    @DecimalMin(value = "0.00", message = "Budget limit tidak boleh negatif")
    private BigDecimal budgetLimit;
}
