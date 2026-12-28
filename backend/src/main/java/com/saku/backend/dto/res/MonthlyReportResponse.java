package com.saku.backend.dto.res;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MonthlyReportResponse {
    private Short year;
    private Short month;
    private UUID monthlyWalletId;
    private BigDecimal balance;
    private BigDecimal totalIncome;
    private BigDecimal totalExpense;
    private BigDecimal netCashflow;
    private List<IncomeBreakdownItem> incomeBreakdown;
    private List<ExpenseBreakdownItem> expenseBreakdown;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class IncomeBreakdownItem {
        private UUID incomeSourceId;
        private String name;
        private IconResponse icon;
        private BigDecimal balance;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ExpenseBreakdownItem {
        private UUID expenseSourceId;
        private String name;
        private IconResponse icon;
        private BigDecimal usedAmount;
        private BigDecimal budgetLimit;
        private BigDecimal remainingBudget;
    }
}
