package com.saku.backend.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.saku.backend.service.UserService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;


@RestController 
@RequestMapping("/api/v1/users")
public class UserController {

    
    @Autowired 
    private UserService userService;

    @GetMapping("/hello")
    public String hello() {
        return userService.hello();
    }
    
}
