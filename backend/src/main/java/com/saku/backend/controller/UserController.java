package com.saku.backend.controller;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.saku.backend.dto.req.LoginUserRequest;
import com.saku.backend.dto.req.RegisterUserRequest;
import com.saku.backend.dto.res.WebResponse;
import com.saku.backend.service.UserService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;



@RestController 
@RequestMapping("/api/v1/auth")
public class UserController {

    @Autowired 
    private UserService userService;

    @PostMapping("/register")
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

    @PostMapping("/login")
    public ResponseEntity<WebResponse<Boolean>> loginUser(@Valid @RequestBody LoginUserRequest request) {
        
        if (userService.loginUser(request)) {
            WebResponse<Boolean> response = new WebResponse<>(
                HttpStatus.BAD_REQUEST.value(),
                "Gagal Login",
                false
            );
        }

        WebResponse<Boolean> response = new WebResponse<>(
            HttpStatus.ACCEPTED.value(),
            "Gagal Login",
            true
        );

        return ResponseEntity.status(HttpStatus.ACCEPTED.value()).body(response);
        
        
    }
    
}
