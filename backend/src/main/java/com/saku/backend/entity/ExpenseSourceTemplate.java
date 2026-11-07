package com.saku.backend.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "expense_source_template")
@Getter
@Setter
@NoArgsConstructor
public class ExpenseSourceTemplate {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "name", nullable = false, length = 70)
    @NotNull
    @Size(max = 70)
    private String name;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "icon_id", nullable = false)
    @NotNull
    private Icon icon;

    @Column(name = "budget_default", nullable = false, precision = 12, scale = 2)
    private BigDecimal budgetDefault;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
}
