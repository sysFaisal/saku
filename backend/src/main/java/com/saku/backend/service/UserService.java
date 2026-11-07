package com.saku.backend.service;

import org.springframework.stereotype.Service;

@Service 
public class UserService {
    
    public String hello(){
        return "Hello From UserService";
    }
}
