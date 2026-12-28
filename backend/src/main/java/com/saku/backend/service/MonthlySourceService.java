package com.saku.backend.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.saku.backend.dto.req.CreateExpenseSourceRequest;
import com.saku.backend.dto.req.CreateIncomeSourceRequest;
import com.saku.backend.dto.req.UpdateExpenseBudgetRequest;
import com.saku.backend.dto.res.ExpenseSourceResponse;
import com.saku.backend.dto.res.IncomeSourceResponse;
import com.saku.backend.entity.ExpenseSource;
import com.saku.backend.entity.ExpenseSourceTemplate;
import com.saku.backend.entity.IncomeSource;
import com.saku.backend.entity.IncomeSourceTemplate;
import com.saku.backend.entity.MonthlyWallet;
import com.saku.backend.exception.NotFoundException;
import com.saku.backend.repository.ExpenseSourceRepository;
import com.saku.backend.repository.ExpenseSourceTemplateRepository;
import com.saku.backend.repository.IncomeSourceRepository;
import com.saku.backend.repository.IncomeSourceTemplateRepository;

@Service
public class MonthlySourceService {

    private final IncomeSourceRepository incomeSourceRepository;
    private final ExpenseSourceRepository expenseSourceRepository;
    private final IncomeSourceTemplateRepository incomeTemplateRepository;
    private final ExpenseSourceTemplateRepository expenseTemplateRepository;
    private final WalletService walletService;
    private final IconService iconService;

    public MonthlySourceService(
            IncomeSourceRepository incomeSourceRepository,
            ExpenseSourceRepository expenseSourceRepository,
            IncomeSourceTemplateRepository incomeTemplateRepository,
            ExpenseSourceTemplateRepository expenseTemplateRepository,
            WalletService walletService,
            IconService iconService) {
        this.incomeSourceRepository = incomeSourceRepository;
        this.expenseSourceRepository = expenseSourceRepository;
        this.incomeTemplateRepository = incomeTemplateRepository;
        this.expenseTemplateRepository = expenseTemplateRepository;
        this.walletService = walletService;
        this.iconService = iconService;
    }

    public List<IncomeSourceResponse> getIncomeSources(UUID userId, UUID monthlyWalletId) {
        walletService.getOwnedMonthlyWallet(userId, monthlyWalletId);
        return incomeSourceRepository.findAllByMonthlyWalletIdWithTemplate(monthlyWalletId)
                .stream()
                .map(this::toIncomeSourceResponse)
                .toList();
    }

    @Transactional
    public IncomeSourceResponse getOrCreateIncomeSource(
            UUID userId,
            UUID monthlyWalletId,
            CreateIncomeSourceRequest request) {
        MonthlyWallet monthlyWallet = walletService.getOwnedMonthlyWallet(userId, monthlyWalletId);
        IncomeSourceTemplate template = incomeTemplateRepository
                .findAccessibleByIdAndUserId(request.getTemplateId(), userId)
                .orElseThrow(() -> new NotFoundException("Kategori pemasukan tidak ditemukan"));

        IncomeSource source = incomeSourceRepository
                .findByMonthlyWalletIdAndTemplateId(monthlyWallet.getId(), template.getId())
                .orElseGet(() -> {
                    IncomeSource created = new IncomeSource();
                    created.setMonthlyWallet(monthlyWallet);
                    created.setTemplate(template);
                    created.setBalance(BigDecimal.ZERO);
                    created.setCreatedAt(LocalDateTime.now());
                    return incomeSourceRepository.save(created);
                });

        return toIncomeSourceResponse(source);
    }

    public List<ExpenseSourceResponse> getExpenseSources(UUID userId, UUID monthlyWalletId) {
        walletService.getOwnedMonthlyWallet(userId, monthlyWalletId);
        return expenseSourceRepository.findAllByMonthlyWalletIdWithTemplate(monthlyWalletId)
                .stream()
                .map(this::toExpenseSourceResponse)
                .toList();
    }

    @Transactional
    public ExpenseSourceResponse getOrCreateExpenseSource(
            UUID userId,
            UUID monthlyWalletId,
            CreateExpenseSourceRequest request) {
        MonthlyWallet monthlyWallet = walletService.getOwnedMonthlyWallet(userId, monthlyWalletId);
        ExpenseSourceTemplate template = expenseTemplateRepository
                .findAccessibleByIdAndUserId(request.getTemplateId(), userId)
                .orElseThrow(() -> new NotFoundException("Kategori pengeluaran tidak ditemukan"));

        ExpenseSource source = expenseSourceRepository
                .findByMonthlyWalletIdAndTemplateId(monthlyWallet.getId(), template.getId())
                .orElseGet(() -> {
                    BigDecimal budgetLimit = request.getBudgetLimit() != null
                            ? request.getBudgetLimit()
                            : template.getBudgetDefault();

                    ExpenseSource created = new ExpenseSource();
                    created.setMonthlyWallet(monthlyWallet);
                    created.setTemplate(template);
                    created.setBalanceUse(BigDecimal.ZERO);
                    created.setBudgetLimit(budgetLimit);
                    created.setCreatedAt(LocalDateTime.now());
                    return expenseSourceRepository.save(created);
                });

        return toExpenseSourceResponse(source);
    }

    @Transactional
    public ExpenseSourceResponse updateExpenseBudget(
            UUID userId,
            UUID monthlyWalletId,
            UUID expenseSourceId,
            UpdateExpenseBudgetRequest request) {
        walletService.getOwnedMonthlyWallet(userId, monthlyWalletId);
        ExpenseSource source = expenseSourceRepository
                .findByIdAndMonthlyWalletId(expenseSourceId, monthlyWalletId)
                .orElseThrow(() -> new NotFoundException("Sumber pengeluaran bulanan tidak ditemukan"));

        source.setBudgetLimit(request.getBudgetLimit());
        return toExpenseSourceResponse(expenseSourceRepository.save(source));
    }

    private IncomeSourceResponse toIncomeSourceResponse(IncomeSource source) {
        IncomeSourceTemplate template = source.getTemplate();
        return new IncomeSourceResponse(
                source.getId(),
                template.getId(),
                source.getMonthlyWallet().getId(),
                template.getName(),
                iconService.toResponse(template.getIcon()),
                source.getBalance(),
                source.getCreatedAt()
        );
    }

    private ExpenseSourceResponse toExpenseSourceResponse(ExpenseSource source) {
        ExpenseSourceTemplate template = source.getTemplate();
        return new ExpenseSourceResponse(
                source.getId(),
                template.getId(),
                source.getMonthlyWallet().getId(),
                template.getName(),
                iconService.toResponse(template.getIcon()),
                source.getBalanceUse(),
                source.getBudgetLimit(),
                source.getCreatedAt()
        );
    }
}
