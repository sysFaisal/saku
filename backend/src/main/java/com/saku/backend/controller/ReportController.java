package com.saku.backend.controller;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.saku.backend.dto.res.MonthlyReportResponse;
import com.saku.backend.dto.res.OverallReportResponse;
import com.saku.backend.dto.res.WebResponse;
import com.saku.backend.security.AuthInterceptor;
import com.saku.backend.service.ReportService;

@RestController
@RequestMapping("/api/v1/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/monthly")
    public ResponseEntity<WebResponse<MonthlyReportResponse>> getMonthlyReport(
            @RequestAttribute(AuthInterceptor.CURRENT_USER_ID_ATTR) UUID userId,
            @RequestParam Short year,
            @RequestParam Short month) {
        MonthlyReportResponse data = reportService.getMonthlyReport(userId, year, month);
        return ResponseEntity.ok(new WebResponse<>(
                HttpStatus.OK.value(),
                "Berhasil mengambil laporan bulanan",
                data
        ));
    }

    @GetMapping("/all")
    public ResponseEntity<WebResponse<OverallReportResponse>> getOverallReport(
            @RequestAttribute(AuthInterceptor.CURRENT_USER_ID_ATTR) UUID userId) {
        OverallReportResponse data = reportService.getOverallReport(userId);
        return ResponseEntity.ok(new WebResponse<>(
                HttpStatus.OK.value(),
                "Berhasil mengambil laporan keseluruhan",
                data
        ));
    }
}
