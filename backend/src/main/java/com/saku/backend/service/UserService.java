package com.saku.backend.service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.saku.backend.dto.req.RegisterUserRequest;
import com.saku.backend.entity.User;
import com.saku.backend.entity.enums.UserRole;
import com.saku.backend.repository.UserRepository;

@Service 
public class UserService {
    
    @Autowired 
    private UserRepository userRepository;

    public User createUser(RegisterUserRequest request){
        if(userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email Terdaftar");
        }

        if(userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Username Terdaftar");
        }

        User user = new User();
        PasswordService passwordService = new PasswordService();
        
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordService.hash(request.getPassword()));
        user.setRole(UserRole.USER);
        user.setCreatedAt(java.time.LocalDateTime.now());

        return userRepository.save(user);
    }
}
