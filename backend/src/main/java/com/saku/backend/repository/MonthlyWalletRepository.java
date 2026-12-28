package com.saku.backend.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.saku.backend.entity.MonthlyWallet;

@Repository
public interface MonthlyWalletRepository extends JpaRepository<MonthlyWallet, UUID> {
    List<MonthlyWallet> findAllByWalletIdAndYearOrderByMonthAsc(UUID walletId, Short year);

    Optional<MonthlyWallet> findByWalletIdAndYearAndMonth(UUID walletId, Short year, Short month);

    Optional<MonthlyWallet> findByIdAndWalletUserId(UUID id, UUID userId);
}
