package com.saku.backend.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "expense_source")
@Getter
@Setter
@NoArgsConstructor
public class ExpenseSource {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "template_id", nullable = false)
    @NotNull
    private ExpenseSourceTemplate template;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "monthly_wallet_id", nullable = false)
    @NotNull
    private MonthlyWallet monthlyWallet;

    @Column(name = "balance_use", nullable = false, precision = 12, scale = 2)
    private BigDecimal balanceUse;

    @Column(name = "budget_limit", nullable = false, precision = 12, scale = 2)
    private BigDecimal budgetLimit;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
}
