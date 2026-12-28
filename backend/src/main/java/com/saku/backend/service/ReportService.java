package com.saku.backend.service;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.saku.backend.dto.res.MonthlyReportResponse;
import com.saku.backend.dto.res.OverallReportResponse;
import com.saku.backend.entity.MonthlyWallet;
import com.saku.backend.entity.Wallet;
import com.saku.backend.entity.enums.TransactionType;
import com.saku.backend.exception.BadRequestException;
import com.saku.backend.repository.ExpenseSourceRepository;
import com.saku.backend.repository.IncomeSourceRepository;
import com.saku.backend.repository.MonthlyWalletRepository;
import com.saku.backend.repository.TransactionRepository;

@Service
public class ReportService {

    private final WalletService walletService;
    private final MonthlyWalletRepository monthlyWalletRepository;
    private final IncomeSourceRepository incomeSourceRepository;
    private final ExpenseSourceRepository expenseSourceRepository;
    private final TransactionRepository transactionRepository;
    private final IconService iconService;

    public ReportService(
            WalletService walletService,
            MonthlyWalletRepository monthlyWalletRepository,
            IncomeSourceRepository incomeSourceRepository,
            ExpenseSourceRepository expenseSourceRepository,
            TransactionRepository transactionRepository,
            IconService iconService) {
        this.walletService = walletService;
        this.monthlyWalletRepository = monthlyWalletRepository;
        this.incomeSourceRepository = incomeSourceRepository;
        this.expenseSourceRepository = expenseSourceRepository;
        this.transactionRepository = transactionRepository;
        this.iconService = iconService;
    }

    @Transactional(readOnly = true)
    public MonthlyReportResponse getMonthlyReport(UUID userId, Short year, Short month) {
        if (year == null || year < 2000 || year > 2100) {
            throw new BadRequestException("Tahun harus di antara 2000 dan 2100");
        }
        if (month == null || month < 1 || month > 12) {
            throw new BadRequestException("Bulan harus di antara 1 dan 12");
        }

        Wallet wallet = walletService.getOrCreateOwnedWallet(userId);
        Optional<MonthlyWallet> monthlyWalletOpt = monthlyWalletRepository
                .findByWalletIdAndYearAndMonth(wallet.getId(), year, month);

        if (monthlyWalletOpt.isEmpty()) {
            return new MonthlyReportResponse(
                    year,
                    month,
                    null,
                    BigDecimal.ZERO,
                    BigDecimal.ZERO,
                    BigDecimal.ZERO,
                    BigDecimal.ZERO,
                    List.of(),
                    List.of()
            );
        }

        MonthlyWallet mw = monthlyWalletOpt.get();
        BigDecimal totalIncome = transactionRepository.sumAmountByMonthlyWalletIdAndType(mw.getId(), TransactionType.INCOME);
        BigDecimal totalExpense = transactionRepository.sumAmountByMonthlyWalletIdAndType(mw.getId(), TransactionType.EXPENSE);

        List<MonthlyReportResponse.IncomeBreakdownItem> incomeBreakdown = incomeSourceRepository
                .findAllByMonthlyWalletIdWithTemplate(mw.getId())
                .stream()
                .map(s -> new MonthlyReportResponse.IncomeBreakdownItem(
                        s.getId(),
                        s.getTemplate().getName(),
                        iconService.toResponse(s.getTemplate().getIcon()),
                        s.getBalance()
                ))
                .toList();

        List<MonthlyReportResponse.ExpenseBreakdownItem> expenseBreakdown = expenseSourceRepository
                .findAllByMonthlyWalletIdWithTemplate(mw.getId())
                .stream()
                .map(s -> new MonthlyReportResponse.ExpenseBreakdownItem(
                        s.getId(),
                        s.getTemplate().getName(),
                        iconService.toResponse(s.getTemplate().getIcon()),
                        s.getBalanceUse(),
                        s.getBudgetLimit(),
                        s.getBudgetLimit().subtract(s.getBalanceUse())
                ))
                .toList();

        return new MonthlyReportResponse(
                mw.getYear(),
                mw.getMonth(),
                mw.getId(),
                mw.getBalance(),
                totalIncome,
                totalExpense,
                totalIncome.subtract(totalExpense),
                incomeBreakdown,
                expenseBreakdown
        );
    }

    @Transactional(readOnly = true)
    public OverallReportResponse getOverallReport(UUID userId) {
        BigDecimal totalIncome = transactionRepository.sumAmountByUserIdAndType(userId, TransactionType.INCOME);
        BigDecimal totalExpense = transactionRepository.sumAmountByUserIdAndType(userId, TransactionType.EXPENSE);

        Map<String, TrendAccumulator> trendMap = new LinkedHashMap<>();
        for (Object[] row : transactionRepository.sumMonthlyTotalsByUserId(userId)) {
            Short year = (Short) row[0];
            Short month = (Short) row[1];
            TransactionType type = (TransactionType) row[2];
            BigDecimal sum = (BigDecimal) row[3];

            String key = year + "-" + month;
            TrendAccumulator acc = trendMap.computeIfAbsent(key, k -> new TrendAccumulator(year, month));
            if (type == TransactionType.INCOME) {
                acc.income = acc.income.add(sum);
            } else {
                acc.expense = acc.expense.add(sum);
            }
        }

        List<OverallReportResponse.MonthlyTrendItem> trends = trendMap.values().stream()
                .map(acc -> new OverallReportResponse.MonthlyTrendItem(
                        acc.year,
                        acc.month,
                        acc.income,
                        acc.expense,
                        acc.income.subtract(acc.expense)
                ))
                .toList();

        return new OverallReportResponse(
                totalIncome,
                totalExpense,
                totalIncome.subtract(totalExpense),
                trends
        );
    }

    private static class TrendAccumulator {
        final Short year;
        final Short month;
        BigDecimal income = BigDecimal.ZERO;
        BigDecimal expense = BigDecimal.ZERO;

        TrendAccumulator(Short year, Short month) {
            this.year = year;
            this.month = month;
        }
    }
}
