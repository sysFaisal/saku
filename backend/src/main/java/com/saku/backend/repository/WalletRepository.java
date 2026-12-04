package com.saku.backend.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.saku.backend.entity.Wallet;

//rambah repository untuk menandai kelas ini sebagai repository di Spring Boot
//tiap user akan punya wallet, jadi kita bisa mencari wallet berdasarkan userId
@Repository
public interface WalletRepository extends JpaRepository<Wallet, UUID> {
    Optional<Wallet> findByUserId(UUID userId);
}
