package com.saku.backend.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "user")
@Getter
@Setter
@NoArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID id;

    @Column(name = "username", nullable = false, length = 70)
    @NotNull
    @Size(max = 70)
    private String username;

    @Column(name = "email", nullable = false)
    @NotNull
    @Size(max = 255)
    private String email;

    /** unrecognised type USER_ROLE — mapped as String, adjust as needed */
    @Column(name = "role", nullable = false)
    @NotNull
    private String role;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
}
