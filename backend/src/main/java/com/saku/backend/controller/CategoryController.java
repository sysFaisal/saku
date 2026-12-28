package com.saku.backend.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.saku.backend.dto.req.ExpenseCategoryRequest;
import com.saku.backend.dto.req.IncomeCategoryRequest;
import com.saku.backend.dto.req.UpdateExpenseCategoryRequest;
import com.saku.backend.dto.req.UpdateIncomeCategoryRequest;
import com.saku.backend.dto.res.CategoryResponse;
import com.saku.backend.dto.res.WebResponse;
import com.saku.backend.security.AuthInterceptor;
import com.saku.backend.service.CategoryService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping("/income")
    public ResponseEntity<WebResponse<List<CategoryResponse>>> getIncomeCategories(
            @RequestAttribute(AuthInterceptor.CURRENT_USER_ID_ATTR) UUID userId) {
        return ResponseEntity.ok(new WebResponse<>(
                HttpStatus.OK.value(),
                "Berhasil mengambil kategori pemasukan",
                categoryService.getIncomeCategories(userId)
        ));
    }

    @PostMapping("/income")
    public ResponseEntity<WebResponse<CategoryResponse>> createIncomeCategory(
            @RequestAttribute(AuthInterceptor.CURRENT_USER_ID_ATTR) UUID userId,
            @Valid @RequestBody IncomeCategoryRequest request) {
        CategoryResponse data = categoryService.createIncomeCategory(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(new WebResponse<>(
                HttpStatus.CREATED.value(),
                "Kategori pemasukan berhasil dibuat",
                data
        ));
    }

    @PatchMapping("/income/{id}")
    public ResponseEntity<WebResponse<CategoryResponse>> updateIncomeCategory(
            @RequestAttribute(AuthInterceptor.CURRENT_USER_ID_ATTR) UUID userId,
            @PathVariable UUID id,
            @Valid @RequestBody UpdateIncomeCategoryRequest request) {
        CategoryResponse data = categoryService.updateIncomeCategory(userId, id, request);
        return ResponseEntity.ok(new WebResponse<>(
                HttpStatus.OK.value(),
                "Kategori pemasukan berhasil diperbarui",
                data
        ));
    }

    @DeleteMapping("/income/{id}")
    public ResponseEntity<WebResponse<Boolean>> deleteIncomeCategory(
            @RequestAttribute(AuthInterceptor.CURRENT_USER_ID_ATTR) UUID userId,
            @PathVariable UUID id) {
        categoryService.deleteIncomeCategory(userId, id);
        return ResponseEntity.ok(new WebResponse<>(
                HttpStatus.OK.value(),
                "Kategori pemasukan berhasil dihapus",
                true
        ));
    }

    @GetMapping("/expense")
    public ResponseEntity<WebResponse<List<CategoryResponse>>> getExpenseCategories(
            @RequestAttribute(AuthInterceptor.CURRENT_USER_ID_ATTR) UUID userId) {
        return ResponseEntity.ok(new WebResponse<>(
                HttpStatus.OK.value(),
                "Berhasil mengambil kategori pengeluaran",
                categoryService.getExpenseCategories(userId)
        ));
    }

    @PostMapping("/expense")
    public ResponseEntity<WebResponse<CategoryResponse>> createExpenseCategory(
            @RequestAttribute(AuthInterceptor.CURRENT_USER_ID_ATTR) UUID userId,
            @Valid @RequestBody ExpenseCategoryRequest request) {
        CategoryResponse data = categoryService.createExpenseCategory(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(new WebResponse<>(
                HttpStatus.CREATED.value(),
                "Kategori pengeluaran berhasil dibuat",
                data
        ));
    }

    @PatchMapping("/expense/{id}")
    public ResponseEntity<WebResponse<CategoryResponse>> updateExpenseCategory(
            @RequestAttribute(AuthInterceptor.CURRENT_USER_ID_ATTR) UUID userId,
            @PathVariable UUID id,
            @Valid @RequestBody UpdateExpenseCategoryRequest request) {
        CategoryResponse data = categoryService.updateExpenseCategory(userId, id, request);
        return ResponseEntity.ok(new WebResponse<>(
                HttpStatus.OK.value(),
                "Kategori pengeluaran berhasil diperbarui",
                data
        ));
    }

    @DeleteMapping("/expense/{id}")
    public ResponseEntity<WebResponse<Boolean>> deleteExpenseCategory(
            @RequestAttribute(AuthInterceptor.CURRENT_USER_ID_ATTR) UUID userId,
            @PathVariable UUID id) {
        categoryService.deleteExpenseCategory(userId, id);
        return ResponseEntity.ok(new WebResponse<>(
                HttpStatus.OK.value(),
                "Kategori pengeluaran berhasil dihapus",
                true
        ));
    }
}
