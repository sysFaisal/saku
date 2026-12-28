package com.saku.backend.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.saku.backend.dto.req.ExpenseCategoryRequest;
import com.saku.backend.dto.req.IncomeCategoryRequest;
import com.saku.backend.dto.req.UpdateExpenseCategoryRequest;
import com.saku.backend.dto.req.UpdateIncomeCategoryRequest;
import com.saku.backend.dto.res.CategoryResponse;
import com.saku.backend.entity.ExpenseSourceTemplate;
import com.saku.backend.entity.Icon;
import com.saku.backend.entity.IncomeSourceTemplate;
import com.saku.backend.entity.User;
import com.saku.backend.exception.BadRequestException;
import com.saku.backend.exception.ConflictException;
import com.saku.backend.exception.NotFoundException;
import com.saku.backend.repository.ExpenseSourceRepository;
import com.saku.backend.repository.ExpenseSourceTemplateRepository;
import com.saku.backend.repository.IncomeSourceRepository;
import com.saku.backend.repository.IncomeSourceTemplateRepository;
import com.saku.backend.repository.UserRepository;

@Service
public class CategoryService {

    private final IncomeSourceTemplateRepository incomeTemplateRepository;
    private final ExpenseSourceTemplateRepository expenseTemplateRepository;
    private final IncomeSourceRepository incomeSourceRepository;
    private final ExpenseSourceRepository expenseSourceRepository;
    private final UserRepository userRepository;
    private final IconService iconService;

    public CategoryService(
            IncomeSourceTemplateRepository incomeTemplateRepository,
            ExpenseSourceTemplateRepository expenseTemplateRepository,
            IncomeSourceRepository incomeSourceRepository,
            ExpenseSourceRepository expenseSourceRepository,
            UserRepository userRepository,
            IconService iconService) {
        this.incomeTemplateRepository = incomeTemplateRepository;
        this.expenseTemplateRepository = expenseTemplateRepository;
        this.incomeSourceRepository = incomeSourceRepository;
        this.expenseSourceRepository = expenseSourceRepository;
        this.userRepository = userRepository;
        this.iconService = iconService;
    }

    public List<CategoryResponse> getIncomeCategories(UUID userId) {
        return incomeTemplateRepository.findAllAccessibleByUserId(userId)
                .stream()
                .map(this::toIncomeCategoryResponse)
                .toList();
    }

    @Transactional
    public CategoryResponse createIncomeCategory(UUID userId, IncomeCategoryRequest request) {
        Icon icon = iconService.getIconById(request.getIconId());

        IncomeSourceTemplate template = new IncomeSourceTemplate();
        template.setUserId(userId);
        template.setName(request.getName().trim());
        template.setIcon(icon);
        template.setCreatedAt(LocalDateTime.now());

        return toIncomeCategoryResponse(incomeTemplateRepository.save(template));
    }

    @Transactional
    public CategoryResponse updateIncomeCategory(UUID userId, UUID templateId, UpdateIncomeCategoryRequest request) {
        IncomeSourceTemplate template = incomeTemplateRepository.findByIdAndUserId(templateId, userId)
                .orElseThrow(() -> new NotFoundException("Kategori pemasukan tidak ditemukan atau bukan milik Anda"));

        if (request.getName() != null) {
            template.setName(requireNonBlankName(request.getName()));
        }
        if (request.getIconId() != null) {
            template.setIcon(iconService.getIconById(request.getIconId()));
        }

        return toIncomeCategoryResponse(incomeTemplateRepository.save(template));
    }

    @Transactional
    public void deleteIncomeCategory(UUID userId, UUID templateId) {
        IncomeSourceTemplate template = incomeTemplateRepository.findByIdAndUserId(templateId, userId)
                .orElseThrow(() -> new NotFoundException("Kategori pemasukan tidak ditemukan atau bukan milik Anda"));

        if (incomeSourceRepository.existsByTemplateId(template.getId())) {
            throw new ConflictException("Kategori pemasukan masih digunakan di data bulanan");
        }

        incomeTemplateRepository.delete(template);
    }

    public List<CategoryResponse> getExpenseCategories(UUID userId) {
        return expenseTemplateRepository.findAllAccessibleByUserId(userId)
                .stream()
                .map(this::toExpenseCategoryResponse)
                .toList();
    }

    @Transactional
    public CategoryResponse createExpenseCategory(UUID userId, ExpenseCategoryRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User tidak ditemukan"));
        Icon icon = iconService.getIconById(request.getIconId());

        ExpenseSourceTemplate template = new ExpenseSourceTemplate();
        template.setUser(user);
        template.setName(request.getName().trim());
        template.setIcon(icon);
        template.setBudgetDefault(request.getBudgetDefault() != null ? request.getBudgetDefault() : BigDecimal.ZERO);
        template.setCreatedAt(LocalDateTime.now());

        return toExpenseCategoryResponse(expenseTemplateRepository.save(template));
    }

    @Transactional
    public CategoryResponse updateExpenseCategory(UUID userId, UUID templateId, UpdateExpenseCategoryRequest request) {
        ExpenseSourceTemplate template = expenseTemplateRepository.findByIdAndUserId(templateId, userId)
                .orElseThrow(() -> new NotFoundException("Kategori pengeluaran tidak ditemukan atau bukan milik Anda"));

        if (request.getName() != null) {
            template.setName(requireNonBlankName(request.getName()));
        }
        if (request.getIconId() != null) {
            template.setIcon(iconService.getIconById(request.getIconId()));
        }
        if (request.getBudgetDefault() != null) {
            template.setBudgetDefault(request.getBudgetDefault());
        }

        return toExpenseCategoryResponse(expenseTemplateRepository.save(template));
    }

    @Transactional
    public void deleteExpenseCategory(UUID userId, UUID templateId) {
        ExpenseSourceTemplate template = expenseTemplateRepository.findByIdAndUserId(templateId, userId)
                .orElseThrow(() -> new NotFoundException("Kategori pengeluaran tidak ditemukan atau bukan milik Anda"));

        if (expenseSourceRepository.existsByTemplateId(template.getId())) {
            throw new ConflictException("Kategori pengeluaran masih digunakan di data bulanan");
        }

        expenseTemplateRepository.delete(template);
    }

    private String requireNonBlankName(String name) {
        String trimmed = name.trim();
        if (trimmed.isEmpty()) {
            throw new BadRequestException("Nama kategori tidak boleh kosong");
        }
        return trimmed;
    }

    private CategoryResponse toIncomeCategoryResponse(IncomeSourceTemplate template) {
        return new CategoryResponse(
                template.getId(),
                template.getName(),
                iconService.toResponse(template.getIcon()),
                null,
                template.getUserId() == null,
                template.getCreatedAt()
        );
    }

    private CategoryResponse toExpenseCategoryResponse(ExpenseSourceTemplate template) {
        return new CategoryResponse(
                template.getId(),
                template.getName(),
                iconService.toResponse(template.getIcon()),
                template.getBudgetDefault(),
                template.getUser() == null,
                template.getCreatedAt()
        );
    }
}
