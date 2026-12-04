package com.saku.backend.service;

import org.springframework.stereotype.Service;

import de.mkammerer.argon2.Argon2;
import de.mkammerer.argon2.Argon2Factory;

//Tambahan @service untuk menandai kelas ini sebagai service di Spring Boot
@Service 
public class PasswordService {
    
    private final Argon2 argon2 = Argon2Factory.create(Argon2Factory.Argon2Types.ARGON2id, 32, 64);

    public String hash(String password) {
        int iteration = 1;
        int memory = 16  * 1024;
        int paralelism = 2;

        return argon2.hash(iteration, 
            memory, 
            paralelism, 
            password.toCharArray()
        );
    }

    public boolean verify(String password_input, String hashed_password){
        return argon2.verify(hashed_password, 
            password_input.toCharArray()
        );
    }
  
}
