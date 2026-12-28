package com.saku.backend.dto.req;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdateExpenseCategoryRequest {
    @Size(max = 70, message = "Nama kategori maksimal 70 karakter")
    private String name;

    private Integer iconId;

    @DecimalMin(value = "0.00", message = "Budget default tidak boleh negatif")
    private BigDecimal budgetDefault;
}
