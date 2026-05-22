package com.autotransact.controller;

import com.autotransact.domain.ReportType;
import com.autotransact.dto.ReportDtos.ReportSummaryResponse;
import com.autotransact.service.ReportService;
import java.time.LocalDate;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/summary")
    @PreAuthorize("hasAnyRole('ADMIN','ACCOUNTANT','VIEWER')")
    public ReportSummaryResponse summary(@RequestParam ReportType type,
                                         @RequestParam(required = false) LocalDate date,
                                         @RequestParam(required = false) LocalDate from,
                                         @RequestParam(required = false) LocalDate to) {
        return reportService.buildReport(type, date, from, to);
    }

    @GetMapping("/export/csv")
    @PreAuthorize("hasAnyRole('ADMIN','ACCOUNTANT','VIEWER')")
    public ResponseEntity<byte[]> exportCsv(@RequestParam ReportType type,
                                            @RequestParam(required = false) LocalDate date,
                                            @RequestParam(required = false) LocalDate from,
                                            @RequestParam(required = false) LocalDate to) {
        var report = reportService.buildReport(type, date, from, to);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename("autotransact-report.csv").build().toString())
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(reportService.exportCsv(report));
    }

    @GetMapping("/export/pdf")
    @PreAuthorize("hasAnyRole('ADMIN','ACCOUNTANT','VIEWER')")
    public ResponseEntity<byte[]> exportPdf(@RequestParam ReportType type,
                                            @RequestParam(required = false) LocalDate date,
                                            @RequestParam(required = false) LocalDate from,
                                            @RequestParam(required = false) LocalDate to) {
        var report = reportService.buildReport(type, date, from, to);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename("autotransact-report.pdf").build().toString())
                .contentType(MediaType.APPLICATION_PDF)
                .body(reportService.exportPdf(report));
    }
}
