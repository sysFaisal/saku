package com.saku.backend.dto.req;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class IncomeCategoryRequest {
    @NotBlank(message = "Nama kategori tidak boleh kosong")
    @Size(max = 70, message = "Nama kategori maksimal 70 karakter")
    private String name;

    @NotNull(message = "iconId tidak boleh kosong")
    private Integer iconId;
}
