package com.autotransact.service;

import com.autotransact.domain.AuditResult;
import com.autotransact.domain.ReportType;
import java.time.LocalDate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ScheduledJobs {

    private final RegistryService registryService;
    private final MpcRegistryClient mpcRegistryClient;
    private final ReportService reportService;
    private final AuditService auditService;

    public ScheduledJobs(RegistryService registryService,
                         MpcRegistryClient mpcRegistryClient,
                         ReportService reportService,
                         AuditService auditService) {
        this.registryService = registryService;
        this.mpcRegistryClient = mpcRegistryClient;
        this.reportService = reportService;
        this.auditService = auditService;
    }

    @Scheduled(cron = "${app.scheduler.registry-cron}", zone = "${app.reporting.timezone}")
    public void fetchDailyRegistry() {
        registryService.fetchAndImport(LocalDate.now().minusDays(1), mpcRegistryClient);
    }

    @Scheduled(cron = "${app.scheduler.daily-report-cron}", zone = "${app.reporting.timezone}")
    public void buildDailyReport() {
        reportService.buildReport(ReportType.DAY, LocalDate.now().minusDays(1), null, null);
        auditService.log("DAILY_REPORT_CREATED", "Report", null, "Сформирован суточный отчёт", AuditResult.SUCCESS);
    }

    @Scheduled(cron = "${app.scheduler.weekly-report-cron}", zone = "${app.reporting.timezone}")
    public void buildWeeklyReport() {
        reportService.buildReport(ReportType.WEEK, LocalDate.now().minusWeeks(1), null, null);
        auditService.log("WEEKLY_REPORT_CREATED", "Report", null, "Сформирован недельный отчёт", AuditResult.SUCCESS);
    }

    @Scheduled(cron = "${app.scheduler.monthly-report-cron}", zone = "${app.reporting.timezone}")
    public void buildMonthlyReport() {
        reportService.buildReport(ReportType.MONTH, LocalDate.now().minusMonths(1).withDayOfMonth(1), null, null);
        auditService.log("MONTHLY_REPORT_CREATED", "Report", null, "Сформирован месячный отчёт", AuditResult.SUCCESS);
    }
}
