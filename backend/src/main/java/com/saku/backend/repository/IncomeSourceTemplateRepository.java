package com.saku.backend.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.saku.backend.entity.IncomeSourceTemplate;

@Repository
public interface IncomeSourceTemplateRepository extends JpaRepository<IncomeSourceTemplate, UUID> {

    @Query("SELECT t FROM IncomeSourceTemplate t JOIN FETCH t.icon WHERE t.userId IS NULL OR t.userId = :userId ORDER BY t.createdAt ASC")
    List<IncomeSourceTemplate> findAllAccessibleByUserId(@Param("userId") UUID userId);

    @Query("SELECT t FROM IncomeSourceTemplate t JOIN FETCH t.icon WHERE t.id = :id AND (t.userId IS NULL OR t.userId = :userId)")
    Optional<IncomeSourceTemplate> findAccessibleByIdAndUserId(@Param("id") UUID id, @Param("userId") UUID userId);

    Optional<IncomeSourceTemplate> findByIdAndUserId(UUID id, UUID userId);
}
