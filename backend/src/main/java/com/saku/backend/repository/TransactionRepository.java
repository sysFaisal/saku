package com.saku.backend.repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.saku.backend.entity.Transaction;
import com.saku.backend.entity.enums.TransactionType;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, UUID> {

    @Query("""
            SELECT t FROM Transaction t
            WHERE t.monthlyWallet.wallet.user.id = :userId
              AND (:monthlyWalletId IS NULL OR t.monthlyWallet.id = :monthlyWalletId)
              AND (:type IS NULL OR t.type = :type)
              AND (:from IS NULL OR t.occurredAt >= :from)
              AND (:to IS NULL OR t.occurredAt <= :to)
            ORDER BY t.occurredAt DESC, t.createdAt DESC
            """)
    Page<Transaction> findAllFiltered(
            @Param("userId") UUID userId,
            @Param("monthlyWalletId") UUID monthlyWalletId,
            @Param("type") TransactionType type,
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to,
            Pageable pageable);

    @Query("""
            SELECT t FROM Transaction t
            JOIN FETCH t.monthlyWallet mw
            LEFT JOIN FETCH t.incomeSource inc
            LEFT JOIN FETCH inc.template
            LEFT JOIN FETCH t.expenseSource exp
            LEFT JOIN FETCH exp.template
            WHERE t.id = :id AND mw.wallet.user.id = :userId
            """)
    Optional<Transaction> findByIdAndUserId(@Param("id") UUID id, @Param("userId") UUID userId);

    @Query("""
            SELECT COALESCE(SUM(t.amount), 0) FROM Transaction t
            WHERE t.monthlyWallet.id = :monthlyWalletId AND t.type = :type
            """)
    BigDecimal sumAmountByMonthlyWalletIdAndType(
            @Param("monthlyWalletId") UUID monthlyWalletId,
            @Param("type") TransactionType type);

    @Query("""
            SELECT COALESCE(SUM(t.amount), 0) FROM Transaction t
            WHERE t.monthlyWallet.wallet.user.id = :userId AND t.type = :type
            """)
    BigDecimal sumAmountByUserIdAndType(
            @Param("userId") UUID userId,
            @Param("type") TransactionType type);

    @Query("""
            SELECT t.monthlyWallet.year, t.monthlyWallet.month, t.type, COALESCE(SUM(t.amount), 0)
            FROM Transaction t
            WHERE t.monthlyWallet.wallet.user.id = :userId
            GROUP BY t.monthlyWallet.year, t.monthlyWallet.month, t.type
            ORDER BY t.monthlyWallet.year ASC, t.monthlyWallet.month ASC
            """)
    List<Object[]> sumMonthlyTotalsByUserId(@Param("userId") UUID userId);
}
