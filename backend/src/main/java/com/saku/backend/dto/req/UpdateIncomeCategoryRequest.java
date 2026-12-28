package com.saku.backend.dto.req;

import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdateIncomeCategoryRequest {
    @Size(max = 70, message = "Nama kategori maksimal 70 karakter")
    private String name;

    private Integer iconId;
}
