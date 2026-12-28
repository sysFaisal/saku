package com.saku.backend.dto.req;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateExpenseBudgetRequest {
    @NotNull(message = "budgetLimit tidak boleh kosong")
    @DecimalMin(value = "0.00", message = "Budget limit tidak boleh negatif")
    private BigDecimal budgetLimit;
}
