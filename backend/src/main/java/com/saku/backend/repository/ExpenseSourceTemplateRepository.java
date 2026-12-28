package com.saku.backend.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.saku.backend.entity.ExpenseSourceTemplate;

@Repository
public interface ExpenseSourceTemplateRepository extends JpaRepository<ExpenseSourceTemplate, UUID> {

    @Query("SELECT t FROM ExpenseSourceTemplate t JOIN FETCH t.icon WHERE t.user IS NULL OR t.user.id = :userId ORDER BY t.createdAt ASC")
    List<ExpenseSourceTemplate> findAllAccessibleByUserId(@Param("userId") UUID userId);

    @Query("SELECT t FROM ExpenseSourceTemplate t JOIN FETCH t.icon WHERE t.id = :id AND (t.user IS NULL OR t.user.id = :userId)")
    Optional<ExpenseSourceTemplate> findAccessibleByIdAndUserId(@Param("id") UUID id, @Param("userId") UUID userId);

    Optional<ExpenseSourceTemplate> findByIdAndUserId(UUID id, UUID userId);
}
