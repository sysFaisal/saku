package com.saku.backend.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.saku.backend.dto.req.CreateTransactionRequest;
import com.saku.backend.dto.req.UpdateTransactionRequest;
import com.saku.backend.dto.res.PagedResponse;
import com.saku.backend.dto.res.TransactionResponse;
import com.saku.backend.entity.ExpenseSource;
import com.saku.backend.entity.IncomeSource;
import com.saku.backend.entity.MonthlyWallet;
import com.saku.backend.entity.Transaction;
import com.saku.backend.entity.enums.TransactionType;

import jakarta.persistence.criteria.Predicate;
import com.saku.backend.exception.BadRequestException;
import com.saku.backend.exception.NotFoundException;
import com.saku.backend.repository.ExpenseSourceRepository;
import com.saku.backend.repository.IncomeSourceRepository;
import com.saku.backend.repository.MonthlyWalletRepository;
import com.saku.backend.repository.TransactionRepository;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final MonthlyWalletRepository monthlyWalletRepository;
    private final IncomeSourceRepository incomeSourceRepository;
    private final ExpenseSourceRepository expenseSourceRepository;
    private final WalletService walletService;

    public TransactionService(
            TransactionRepository transactionRepository,
            MonthlyWalletRepository monthlyWalletRepository,
            IncomeSourceRepository incomeSourceRepository,
            ExpenseSourceRepository expenseSourceRepository,
            WalletService walletService) {
        this.transactionRepository = transactionRepository;
        this.monthlyWalletRepository = monthlyWalletRepository;
        this.incomeSourceRepository = incomeSourceRepository;
        this.expenseSourceRepository = expenseSourceRepository;
        this.walletService = walletService;
    }

    @Transactional(readOnly = true)
    public PagedResponse<TransactionResponse> getTransactions(
            UUID userId,
            UUID monthlyWalletId,
            TransactionType type,
            LocalDateTime from,
            LocalDateTime to,
            int page,
            int limit) {
        if (page < 0) {
            throw new BadRequestException("page tidak boleh negatif");
        }
        if (limit < 1 || limit > 100) {
            throw new BadRequestException("limit harus di antara 1 dan 100");
        }
        if (monthlyWalletId != null) {
            walletService.getOwnedMonthlyWallet(userId, monthlyWalletId);
        }

        Page<Transaction> result = transactionRepository.findAll(
                transactionFilter(userId, monthlyWalletId, type, from, to),
                PageRequest.of(page, limit, Sort.by(Sort.Direction.DESC, "occurredAt", "createdAt")));

        return new PagedResponse<>(
                result.getContent().stream().map(this::toResponse).toList(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages()
        );
    }

    @Transactional(readOnly = true)
    public TransactionResponse getTransactionById(UUID userId, UUID transactionId) {
        Transaction tx = transactionRepository.findByIdAndUserId(transactionId, userId)
                .orElseThrow(() -> new NotFoundException("Transaksi tidak ditemukan"));
        return toResponse(tx);
    }

    @Transactional
    public TransactionResponse createTransaction(UUID userId, CreateTransactionRequest request) {
        MonthlyWallet monthlyWallet = walletService.getOwnedMonthlyWallet(userId, request.getMonthlyWalletId());
        LocalDateTime now = LocalDateTime.now();

        Transaction tx = new Transaction();
        tx.setMonthlyWallet(monthlyWallet);
        tx.setType(request.getType());
        tx.setAmount(request.getAmount());
        tx.setOccurredAt(request.getOccurredAt() != null ? request.getOccurredAt() : now);
        tx.setNote(request.getNote());
        tx.setCreatedAt(now);
        tx.setUpdatedAt(now);

        if (request.getType() == TransactionType.INCOME) {
            if (request.getIncomeSourceId() == null || request.getExpenseSourceId() != null) {
                throw new BadRequestException("Transaksi INCOME wajib mengisi incomeSourceId dan mengosongkan expenseSourceId");
            }
            IncomeSource incomeSource = findOwnedIncomeSource(request.getIncomeSourceId(), monthlyWallet.getId());
            tx.setIncomeSource(incomeSource);
        } else {
            if (request.getExpenseSourceId() == null || request.getIncomeSourceId() != null) {
                throw new BadRequestException("Transaksi EXPENSE wajib mengisi expenseSourceId dan mengosongkan incomeSourceId");
            }
            ExpenseSource expenseSource = findOwnedExpenseSource(request.getExpenseSourceId(), monthlyWallet.getId());
            tx.setExpenseSource(expenseSource);
        }

        applyBalanceEffect(tx, false);
        Transaction saved = transactionRepository.save(tx);
        return toResponse(saved);
    }

    @Transactional
    public TransactionResponse updateTransaction(UUID userId, UUID transactionId, UpdateTransactionRequest request) {
        Transaction tx = transactionRepository.findByIdAndUserId(transactionId, userId)
                .orElseThrow(() -> new NotFoundException("Transaksi tidak ditemukan"));

        applyBalanceEffect(tx, true);

        UUID monthlyWalletId = tx.getMonthlyWallet().getId();
        if (tx.getType() == TransactionType.INCOME && request.getIncomeSourceId() != null) {
            tx.setIncomeSource(findOwnedIncomeSource(request.getIncomeSourceId(), monthlyWalletId));
        } else if (tx.getType() == TransactionType.EXPENSE && request.getExpenseSourceId() != null) {
            tx.setExpenseSource(findOwnedExpenseSource(request.getExpenseSourceId(), monthlyWalletId));
        }

        if (request.getAmount() != null) {
            tx.setAmount(request.getAmount());
        }
        if (request.getOccurredAt() != null) {
            tx.setOccurredAt(request.getOccurredAt());
        }
        if (request.getNote() != null) {
            tx.setNote(request.getNote());
        }
        tx.setUpdatedAt(LocalDateTime.now());

        applyBalanceEffect(tx, false);
        Transaction saved = transactionRepository.save(tx);
        return toResponse(saved);
    }

    @Transactional
    public void deleteTransaction(UUID userId, UUID transactionId) {
        Transaction tx = transactionRepository.findByIdAndUserId(transactionId, userId)
                .orElseThrow(() -> new NotFoundException("Transaksi tidak ditemukan"));

        applyBalanceEffect(tx, true);
        transactionRepository.delete(tx);
    }

    private void applyBalanceEffect(Transaction tx, boolean revert) {
        BigDecimal delta = revert ? tx.getAmount().negate() : tx.getAmount();
        MonthlyWallet monthlyWallet = tx.getMonthlyWallet();

        if (tx.getType() == TransactionType.INCOME) {
            IncomeSource incomeSource = tx.getIncomeSource();
            monthlyWallet.setBalance(monthlyWallet.getBalance().add(delta));
            incomeSource.setBalance(incomeSource.getBalance().add(delta));
            incomeSourceRepository.save(incomeSource);
        } else {
            ExpenseSource expenseSource = tx.getExpenseSource();
            monthlyWallet.setBalance(monthlyWallet.getBalance().subtract(delta));
            expenseSource.setBalanceUse(expenseSource.getBalanceUse().add(delta));
            expenseSourceRepository.save(expenseSource);
        }
        monthlyWalletRepository.save(monthlyWallet);
    }

    private Specification<Transaction> transactionFilter(
            UUID userId,
            UUID monthlyWalletId,
            TransactionType type,
            LocalDateTime from,
            LocalDateTime to) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("monthlyWallet").get("wallet").get("user").get("id"), userId));
            if (monthlyWalletId != null) {
                predicates.add(cb.equal(root.get("monthlyWallet").get("id"), monthlyWalletId));
            }
            if (type != null) {
                predicates.add(cb.equal(root.get("type"), type));
            }
            if (from != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("occurredAt"), from));
            }
            if (to != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("occurredAt"), to));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    private IncomeSource findOwnedIncomeSource(UUID incomeSourceId, UUID monthlyWalletId) {
        return incomeSourceRepository.findByIdAndMonthlyWalletId(incomeSourceId, monthlyWalletId)
                .orElseThrow(() -> new NotFoundException("Sumber pemasukan tidak ditemukan pada monthly wallet ini"));
    }

    private ExpenseSource findOwnedExpenseSource(UUID expenseSourceId, UUID monthlyWalletId) {
        return expenseSourceRepository.findByIdAndMonthlyWalletId(expenseSourceId, monthlyWalletId)
                .orElseThrow(() -> new NotFoundException("Sumber pengeluaran tidak ditemukan pada monthly wallet ini"));
    }

    private TransactionResponse toResponse(Transaction tx) {
        UUID incomeSourceId = tx.getIncomeSource() != null ? tx.getIncomeSource().getId() : null;
        UUID expenseSourceId = tx.getExpenseSource() != null ? tx.getExpenseSource().getId() : null;
        String sourceName = tx.getIncomeSource() != null
                ? tx.getIncomeSource().getTemplate().getName()
                : tx.getExpenseSource().getTemplate().getName();

        return new TransactionResponse(
                tx.getId(),
                tx.getMonthlyWallet().getId(),
                tx.getType(),
                incomeSourceId,
                expenseSourceId,
                sourceName,
                tx.getAmount(),
                tx.getOccurredAt(),
                tx.getNote(),
                tx.getCreatedAt(),
                tx.getUpdatedAt()
        );
    }
}
