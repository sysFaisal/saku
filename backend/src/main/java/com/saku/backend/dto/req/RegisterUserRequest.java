package com.saku.backend.dto.req;

import com.saku.backend.entity.enums.UserRole;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data 
public class RegisterUserRequest {
    @NotBlank(message = "Username tidak boleh Kosong")
    private String username;

    @NotBlank(message = "Email tidak boleh Kosong")
    @Email(message = "Format email tidak valid")
    private String email;

    @NotNull(message = "Role harus di isi")
    private UserRole role;
}
