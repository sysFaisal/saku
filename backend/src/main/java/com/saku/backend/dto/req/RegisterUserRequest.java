package com.saku.backend.dto.req;


import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data 
public class RegisterUserRequest {
    @NotBlank(message = "Username tidak boleh Kosong")
    private String username;

    @NotBlank(message = "Email tidak boleh Kosong")
    @Email(message = "Format email tidak valid")
    private String email;

    @NotBlank(message = "Password tidak boleh Kosong")
    @Size(min = 8, message = "Password minimal 8 karakter")
    private String password;

}
