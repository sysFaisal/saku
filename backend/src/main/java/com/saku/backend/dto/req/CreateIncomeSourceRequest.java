package com.saku.backend.dto.req;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateIncomeSourceRequest {
    @NotNull(message = "templateId tidak boleh kosong")
    private UUID templateId;
}
