package com.saku.backend.dto.res;

import java.math.BigDecimal;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OverallReportResponse {
    private BigDecimal totalIncome;
    private BigDecimal totalExpense;
    private BigDecimal netBalance;
    private List<MonthlyTrendItem> monthlyTrends;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class MonthlyTrendItem {
        private Short year;
        private Short month;
        private BigDecimal totalIncome;
        private BigDecimal totalExpense;
        private BigDecimal netCashflow;
    }
}
