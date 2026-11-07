package com.saku.backend.controller;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.saku.backend.dto.req.RegisterUserRequest;
import com.saku.backend.dto.res.WebResponse;
import com.saku.backend.service.UserService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;



@RestController 
@RequestMapping("/api/v1/users")
public class UserController {

    @Autowired 
    private UserService userService;

    @PostMapping // Tanpa slash (/) agar mapping-nya bersih di /api/v1/users
    public ResponseEntity<WebResponse<Boolean>> createUser(@Valid @RequestBody RegisterUserRequest request) { // <--- Tambahkan @Valid di sini!
        
        userService.createUser(request);

        WebResponse<Boolean> response = new WebResponse<>(
            HttpStatus.CREATED.value(),
            "User Berhasil didaftarkan",
            true
        );

        return ResponseEntity
            .status(HttpStatus.CREATED.value())
            .body(response);
    }
}
