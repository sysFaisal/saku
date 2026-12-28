package com.saku.backend.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.saku.backend.entity.ExpenseSource;

@Repository
public interface ExpenseSourceRepository extends JpaRepository<ExpenseSource, UUID> {

    @Query("SELECT s FROM ExpenseSource s JOIN FETCH s.template t JOIN FETCH t.icon WHERE s.monthlyWallet.id = :monthlyWalletId ORDER BY s.createdAt ASC")
    List<ExpenseSource> findAllByMonthlyWalletIdWithTemplate(@Param("monthlyWalletId") UUID monthlyWalletId);

    Optional<ExpenseSource> findByMonthlyWalletIdAndTemplateId(UUID monthlyWalletId, UUID templateId);

    Optional<ExpenseSource> findByIdAndMonthlyWalletId(UUID id, UUID monthlyWalletId);

    boolean existsByTemplateId(UUID templateId);
}
