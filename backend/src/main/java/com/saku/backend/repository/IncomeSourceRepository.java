package com.saku.backend.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.saku.backend.entity.IncomeSource;

@Repository
public interface IncomeSourceRepository extends JpaRepository<IncomeSource, UUID> {

    @Query("SELECT s FROM IncomeSource s JOIN FETCH s.template t JOIN FETCH t.icon WHERE s.monthlyWallet.id = :monthlyWalletId ORDER BY s.createdAt ASC")
    List<IncomeSource> findAllByMonthlyWalletIdWithTemplate(@Param("monthlyWalletId") UUID monthlyWalletId);

    Optional<IncomeSource> findByMonthlyWalletIdAndTemplateId(UUID monthlyWalletId, UUID templateId);

    Optional<IncomeSource> findByIdAndMonthlyWalletId(UUID id, UUID monthlyWalletId);

    boolean existsByTemplateId(UUID templateId);
}
