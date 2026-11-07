package com.saku.backend.service;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.saku.backend.dto.req.LoginUserRequest;
import com.saku.backend.dto.req.RegisterUserRequest;
import com.saku.backend.entity.User;
import com.saku.backend.entity.enums.UserRole;
import com.saku.backend.repository.UserRepository;

@Service 
public class UserService {
    
    @Autowired 
    private UserRepository userRepository;
    private PasswordService passwordService;

    public User createUser(RegisterUserRequest request){
        if(userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email Terdaftar");
        }

        if(userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Username Terdaftar");
        }

        User user = new User();

        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordService.hash(request.getPassword()));
        user.setRole(UserRole.USER);
        user.setCreatedAt(java.time.LocalDateTime.now());

        return userRepository.save(user);
    }

    public Boolean loginUser(LoginUserRequest request) {
        Optional<User> userOptional = userRepository.findByEmail(request.getEmail());
        
        User user = userOptional.orElseThrow(
            () -> new RuntimeException("User tidak ditemukan")
        );
        
        if (passwordService.verify(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("password salah");
        }

        return true;
    }
}
