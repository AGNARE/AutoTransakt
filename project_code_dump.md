## Project Code Dump Summary

.java: 56
.sql: 3
.js: 1
.css: 1
.html: 7
.yml: 2
.xml: 2
.md: 1

---

**src\main\java\com\autotransact\config\AppProperties.java**

``java
package com.autotransact.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
public class AppProperties {

    private final Security security = new Security();
    private final Mpc mpc = new Mpc();
    private final Reporting reporting = new Reporting();
    private final Scheduler scheduler = new Scheduler();

    public Security getSecurity() {
        return security;
    }

    public Mpc getMpc() {
        return mpc;
    }

    public Reporting getReporting() {
        return reporting;
    }

    public Scheduler getScheduler() {
        return scheduler;
    }

    public static class Security {
        private String jwtSecret;
        private long jwtExpirationMinutes;

        public String getJwtSecret() {
            return jwtSecret;
        }

        public void setJwtSecret(String jwtSecret) {
            this.jwtSecret = jwtSecret;
        }

        public long getJwtExpirationMinutes() {
            return jwtExpirationMinutes;
        }

        public void setJwtExpirationMinutes(long jwtExpirationMinutes) {
            this.jwtExpirationMinutes = jwtExpirationMinutes;
        }
    }

    public static class Mpc {
        private boolean mockMode = true;
        private String baseUrl;

        public boolean isMockMode() {
            return mockMode;
        }

        public void setMockMode(boolean mockMode) {
            this.mockMode = mockMode;
        }

        public String getBaseUrl() {
            return baseUrl;
        }

        public void setBaseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
        }
    }

    public static class Reporting {
        private String timezone = "Asia/Bishkek";

        public String getTimezone() {
            return timezone;
        }

        public void setTimezone(String timezone) {
            this.timezone = timezone;
        }
    }

    public static class Scheduler {
        private String registryCron;
        private String dailyReportCron;
        private String weeklyReportCron;
        private String monthlyReportCron;

        public String getRegistryCron() {
            return registryCron;
        }

        public void setRegistryCron(String registryCron) {
            this.registryCron = registryCron;
        }

        public String getDailyReportCron() {
            return dailyReportCron;
        }

        public void setDailyReportCron(String dailyReportCron) {
            this.dailyReportCron = dailyReportCron;
        }

        public String getWeeklyReportCron() {
            return weeklyReportCron;
        }

        public void setWeeklyReportCron(String weeklyReportCron) {
            this.weeklyReportCron = weeklyReportCron;
        }

        public String getMonthlyReportCron() {
            return monthlyReportCron;
        }

        public void setMonthlyReportCron(String monthlyReportCron) {
            this.monthlyReportCron = monthlyReportCron;
        }
    }
}
``

**src\main\java\com\autotransact\config\SecurityConfig.java**

``java
package com.autotransact.config;

import com.autotransact.security.JwtAuthenticationFilter;
import com.autotransact.security.AppUserDetailsService;
import org.springframework.boot.autoconfigure.security.servlet.PathRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final AppUserDetailsService userDetailsService;
    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(AppUserDetailsService userDetailsService, JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.userDetailsService = userDetailsService;
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(PathRequest.toStaticResources().atCommonLocations()).permitAll()
                        .requestMatchers(
                                "/",
                                "/assets/**",
                                "/index.html",
                                "/login.html",
                                "/dashboard.html",
                                "/registries.html",
                                "/operations.html",
                                "/reports.html",
                                "/reference.html",
                                "/favicon.ico",
                                "/error",
                                "/api/v1/auth/**",
                                "/actuator/health"
                        ).permitAll()
                        .anyRequest().authenticated()
                )
                .authenticationProvider(authenticationProvider())
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    @Bean
    AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }
}
``

**src\main\java\com\autotransact\config\WebConfig.java**

``java
package com.autotransact.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        // Map the root to index.html explicitly
        registry.addViewController("/").setViewName("forward:/index.html");
    }
}
``

**src\main\java\com\autotransact\controller\AuthController.java**

``java
package com.autotransact.controller;

import com.autotransact.dto.AuthDtos.LoginRequest;
import com.autotransact.dto.AuthDtos.LoginResponse;
import com.autotransact.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }
}
``

**src\main\java\com\autotransact\controller\DashboardController.java**

``java
package com.autotransact.controller;

import com.autotransact.dto.DashboardOverviewDto;
import com.autotransact.service.DashboardService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/overview")
    public DashboardOverviewDto overview() {
        return dashboardService.getOverview();
    }
}
``

**src\main\java\com\autotransact\controller\ReferenceController.java**

``java
package com.autotransact.controller;

import com.autotransact.dto.ReferenceDtos.AuditLogDto;
import com.autotransact.dto.ReferenceDtos.BankAccountDto;
import com.autotransact.dto.ReferenceDtos.DeviceDto;
import com.autotransact.repository.AuditLogRepository;
import com.autotransact.repository.BankAccountRepository;
import com.autotransact.repository.DeviceRepository;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class ReferenceController {

    private final DeviceRepository deviceRepository;
    private final BankAccountRepository bankAccountRepository;
    private final AuditLogRepository auditLogRepository;

    public ReferenceController(DeviceRepository deviceRepository,
                               BankAccountRepository bankAccountRepository,
                               AuditLogRepository auditLogRepository) {
        this.deviceRepository = deviceRepository;
        this.bankAccountRepository = bankAccountRepository;
        this.auditLogRepository = auditLogRepository;
    }

    @GetMapping("/reference/devices")
    public List<DeviceDto> devices() {
        return deviceRepository.findAll().stream()
                .map(device -> new DeviceDto(
                        device.getId(),
                        device.getDeviceCode(),
                        device.getMerchantName(),
                        device.getLocation(),
                        device.getStatus()))
                .toList();
    }

    @GetMapping("/reference/accounts")
    @PreAuthorize("hasRole('ADMIN')")
    public List<BankAccountDto> accounts() {
        return bankAccountRepository.findAll().stream()
                .map(account -> new BankAccountDto(
                        account.getId(),
                        account.getAccountNumber(),
                        account.getAccountName(),
                        account.getCurrency(),
                        account.getAccountType(),
                        account.isActive()))
                .toList();
    }

    @GetMapping("/audit")
    @PreAuthorize("hasRole('ADMIN')")
    public List<AuditLogDto> audit() {
        return auditLogRepository.findTop100ByOrderByEventTimeDesc().stream()
                .map(log -> new AuditLogDto(
                        log.getId(),
                        log.getEventTime(),
                        log.getEventType(),
                        log.getEntityType(),
                        log.getEntityId(),
                        log.getDescription(),
                        log.getResult().name()))
                .toList();
    }
}
``

**src\main\java\com\autotransact\controller\RegistryController.java**

``java
package com.autotransact.controller;

import com.autotransact.dto.PostingDto;
import com.autotransact.dto.RegistryDtos.RegistryImportRequest;
import com.autotransact.dto.RegistryDtos.RegistryResponse;
import com.autotransact.dto.RegistryDtos.TransactionResponse;
import com.autotransact.service.MpcRegistryClient;
import com.autotransact.service.RegistryService;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class RegistryController {

    private final RegistryService registryService;
    private final MpcRegistryClient mpcRegistryClient;

    public RegistryController(RegistryService registryService, MpcRegistryClient mpcRegistryClient) {
        this.registryService = registryService;
        this.mpcRegistryClient = mpcRegistryClient;
    }

    @PostMapping("/registries/import")
    @PreAuthorize("hasAnyRole('ADMIN','ACCOUNTANT')")
    public RegistryResponse importRegistry(@Valid @RequestBody RegistryImportRequest request) {
        return registryService.importRegistry(request);
    }

    @PostMapping("/registries/fetch")
    @PreAuthorize("hasAnyRole('ADMIN','ACCOUNTANT')")
    public RegistryResponse fetch(@RequestParam LocalDate date) {
        return registryService.fetchAndImport(date, mpcRegistryClient);
    }

    @GetMapping("/registries")
    public List<RegistryResponse> registries() {
        return registryService.getRecentRegistries();
    }

    @GetMapping("/transactions")
    public List<TransactionResponse> transactions(@RequestParam(required = false) String deviceCode,
                                                  @RequestParam(required = false) String status,
                                                  @RequestParam(required = false) String currency,
                                                  @RequestParam(required = false) OffsetDateTime from,
                                                  @RequestParam(required = false) OffsetDateTime to) {
        return registryService.searchTransactions(deviceCode, status, currency, from, to);
    }

    @GetMapping("/postings")
    public List<PostingDto> postings() {
        return registryService.getRecentPostings();
    }
}
``

**src\main\java\com\autotransact\controller\ReportController.java**

``java
package com.autotransact.controller;

import com.autotransact.domain.ReportType;
import com.autotransact.dto.ReportDtos.ReportSummaryResponse;
import com.autotransact.service.ReportService;
import java.time.LocalDate;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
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
    public ReportSummaryResponse summary(@RequestParam ReportType type,
                                         @RequestParam(required = false) LocalDate date,
                                         @RequestParam(required = false) LocalDate from,
                                         @RequestParam(required = false) LocalDate to) {
        return reportService.buildReport(type, date, from, to);
    }

    @GetMapping("/export/csv")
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
``

**src\main\java\com\autotransact\domain\AppUser.java**

``java
package com.autotransact.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "app_user")
public class AppUser {

    @Id
    private UUID id;

    @Column(nullable = false, unique = true)
    private String login;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Column(name = "full_name", nullable = false)
    private String fullName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserRole role;

    @Column(nullable = false)
    private boolean active;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    public UUID getId() { return id; }
    public String getLogin() { return login; }
    public String getPasswordHash() { return passwordHash; }
    public String getFullName() { return fullName; }
    public UserRole getRole() { return role; }
    public boolean isActive() { return active; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
}
``

**src\main\java\com\autotransact\domain\AuditLog.java**

``java
package com.autotransact.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;

@Entity
@Table(name = "audit_log")
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "event_time", nullable = false)
    private OffsetDateTime eventTime;

    @Column(name = "event_type", nullable = false)
    private String eventType;

    @Column(name = "user_login")
    private String userLogin;

    @Column(name = "entity_type")
    private String entityType;

    @Column(name = "entity_id")
    private String entityId;

    @Column(nullable = false)
    private String description;

    @Column(name = "ip_address")
    private String ipAddress;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AuditResult result;

    public Long getId() { return id; }
    public OffsetDateTime getEventTime() { return eventTime; }
    public void setEventTime(OffsetDateTime eventTime) { this.eventTime = eventTime; }
    public String getEventType() { return eventType; }
    public void setEventType(String eventType) { this.eventType = eventType; }
    public String getUserLogin() { return userLogin; }
    public void setUserLogin(String userLogin) { this.userLogin = userLogin; }
    public String getEntityType() { return entityType; }
    public void setEntityType(String entityType) { this.entityType = entityType; }
    public String getEntityId() { return entityId; }
    public void setEntityId(String entityId) { this.entityId = entityId; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getIpAddress() { return ipAddress; }
    public void setIpAddress(String ipAddress) { this.ipAddress = ipAddress; }
    public AuditResult getResult() { return result; }
    public void setResult(AuditResult result) { this.result = result; }
}
``

**src\main\java\com\autotransact\domain\AuditResult.java**

``java
package com.autotransact.domain;

public enum AuditResult {
    SUCCESS,
    FAILURE,
    WARNING
}
``

**src\main\java\com\autotransact\domain\BankAccount.java**

``java
package com.autotransact.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;
import java.util.UUID;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "bank_accounts")
public class BankAccount {

    @Id
    private UUID id;

    @Column(name = "account_number", nullable = false, unique = true)
    private String accountNumber;

    @Column(name = "account_name", nullable = false)
    private String accountName;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(nullable = false, columnDefinition = "char(3)", length = 3)
    private CurrencyCode currency;

    @Column(name = "account_type", nullable = false)
    private String accountType;

    @Column(nullable = false)
    private boolean active;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    public UUID getId() { return id; }
    public String getAccountNumber() { return accountNumber; }
    public String getAccountName() { return accountName; }
    public CurrencyCode getCurrency() { return currency; }
    public String getAccountType() { return accountType; }
    public boolean isActive() { return active; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
}
``

**src\main\java\com\autotransact\domain\CurrencyCode.java**

``java
package com.autotransact.domain;

public enum CurrencyCode {
    KGS,
    KZT,
    USD,
    EUR
}
``

**src\main\java\com\autotransact\domain\CurrencyRate.java**

``java
package com.autotransact.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "currencies")
public class CurrencyRate {

    @Id
    private UUID id;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "curr_code", nullable = false, columnDefinition = "char(3)", length = 3)
    private CurrencyCode currCode;

    @Column(name = "rate_date", nullable = false)
    private LocalDate rateDate;

    @Column(name = "rate_to_kgs", nullable = false)
    private BigDecimal rateToKgs;

    @Column(nullable = false)
    private String source;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    public UUID getId() { return id; }
    public CurrencyCode getCurrCode() { return currCode; }
    public LocalDate getRateDate() { return rateDate; }
    public BigDecimal getRateToKgs() { return rateToKgs; }
}
``

**src\main\java\com\autotransact\domain\Device.java**

``java
package com.autotransact.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "devices")
public class Device {

    @Id
    private UUID id;

    @Column(name = "device_code", nullable = false, unique = true)
    private String deviceCode;

    @Column(name = "merchant_name", nullable = false)
    private String merchantName;

    private String location;

    @Column(nullable = false)
    private String status;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    public UUID getId() { return id; }
    public String getDeviceCode() { return deviceCode; }
    public String getMerchantName() { return merchantName; }
    public String getLocation() { return location; }
    public String getStatus() { return status; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
}
``

**src\main\java\com\autotransact\domain\DeviceBankAccount.java**

``java
package com.autotransact.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "device_bank_accounts")
public class DeviceBankAccount {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "device_id", nullable = false)
    private Device device;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bank_account_id", nullable = false)
    private BankAccount bankAccount;

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(nullable = false, columnDefinition = "char(3)", length = 3)
    private String currency;

    @Column(name = "valid_from", nullable = false)
    private LocalDate validFrom;

    @Column(name = "valid_to")
    private LocalDate validTo;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    public UUID getId() { return id; }
    public Device getDevice() { return device; }
    public BankAccount getBankAccount() { return bankAccount; }
    public String getCurrency() { return currency; }
    public LocalDate getValidFrom() { return validFrom; }
    public LocalDate getValidTo() { return validTo; }
}
``

**src\main\java\com\autotransact\domain\Posting.java**

``java
package com.autotransact.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "postings")
public class Posting {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "registry_id", nullable = false)
    private Registry registry;

    @Column(name = "device_code", nullable = false)
    private String deviceCode;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "currency", nullable = false, columnDefinition = "char(3)", length = 3)
    private CurrencyCode currency;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "debit_account_id", nullable = false)
    private BankAccount debitAccount;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "credit_account_id", nullable = false)
    private BankAccount creditAccount;

    @Column(name = "total_amount", nullable = false)
    private BigDecimal totalAmount;

    @Column(name = "total_amount_kgs", nullable = false)
    private BigDecimal totalAmountKgs;

    @Column(name = "tx_count", nullable = false)
    private Integer txCount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PostingStatus status;

    @Column(name = "external_reference")
    private String externalReference;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @Column(name = "processed_at")
    private OffsetDateTime processedAt;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public Registry getRegistry() { return registry; }
    public void setRegistry(Registry registry) { this.registry = registry; }
    public String getDeviceCode() { return deviceCode; }
    public void setDeviceCode(String deviceCode) { this.deviceCode = deviceCode; }
    public CurrencyCode getCurrency() { return currency; }
    public void setCurrency(CurrencyCode currency) { this.currency = currency; }
    public BankAccount getDebitAccount() { return debitAccount; }
    public void setDebitAccount(BankAccount debitAccount) { this.debitAccount = debitAccount; }
    public BankAccount getCreditAccount() { return creditAccount; }
    public void setCreditAccount(BankAccount creditAccount) { this.creditAccount = creditAccount; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
    public BigDecimal getTotalAmountKgs() { return totalAmountKgs; }
    public void setTotalAmountKgs(BigDecimal totalAmountKgs) { this.totalAmountKgs = totalAmountKgs; }
    public Integer getTxCount() { return txCount; }
    public void setTxCount(Integer txCount) { this.txCount = txCount; }
    public PostingStatus getStatus() { return status; }
    public void setStatus(PostingStatus status) { this.status = status; }
    public String getExternalReference() { return externalReference; }
    public void setExternalReference(String externalReference) { this.externalReference = externalReference; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }
    public OffsetDateTime getProcessedAt() { return processedAt; }
    public void setProcessedAt(OffsetDateTime processedAt) { this.processedAt = processedAt; }
}
``

**src\main\java\com\autotransact\domain\PostingStatus.java**

``java
package com.autotransact.domain;

public enum PostingStatus {
    CREATED,
    SENT,
    FAILED
}
``

**src\main\java\com\autotransact\domain\Registry.java**

``java
package com.autotransact.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "registries")
public class Registry {

    @Id
    private UUID id;

    @Column(name = "mpc_registry_id", nullable = false, unique = true)
    private String mpcRegistryId;

    @Column(name = "registry_date", nullable = false)
    private LocalDate registryDate;

    @Column(name = "received_at", nullable = false)
    private OffsetDateTime receivedAt;

    @Column(name = "total_records", nullable = false)
    private Integer totalRecords;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RegistryStatus status;

    @Column(name = "processed_at")
    private OffsetDateTime processedAt;

    @Column(name = "error_details")
    private String errorDetails;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getMpcRegistryId() { return mpcRegistryId; }
    public void setMpcRegistryId(String mpcRegistryId) { this.mpcRegistryId = mpcRegistryId; }
    public LocalDate getRegistryDate() { return registryDate; }
    public void setRegistryDate(LocalDate registryDate) { this.registryDate = registryDate; }
    public OffsetDateTime getReceivedAt() { return receivedAt; }
    public void setReceivedAt(OffsetDateTime receivedAt) { this.receivedAt = receivedAt; }
    public Integer getTotalRecords() { return totalRecords; }
    public void setTotalRecords(Integer totalRecords) { this.totalRecords = totalRecords; }
    public RegistryStatus getStatus() { return status; }
    public void setStatus(RegistryStatus status) { this.status = status; }
    public OffsetDateTime getProcessedAt() { return processedAt; }
    public void setProcessedAt(OffsetDateTime processedAt) { this.processedAt = processedAt; }
    public String getErrorDetails() { return errorDetails; }
    public void setErrorDetails(String errorDetails) { this.errorDetails = errorDetails; }
}
``

**src\main\java\com\autotransact\domain\RegistryStatus.java**

``java
package com.autotransact.domain;

public enum RegistryStatus {
    RECEIVED,
    PROCESSING,
    DONE,
    ERROR
}
``

**src\main\java\com\autotransact\domain\ReportType.java**

``java
package com.autotransact.domain;

public enum ReportType {
    DAY,
    WEEK,
    MONTH,
    RANGE
}
``

**src\main\java\com\autotransact\domain\Transaction.java**

``java
package com.autotransact.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "transactions")
public class Transaction {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "registry_id", nullable = false)
    private Registry registry;

    @Column(name = "device_code", nullable = false)
    private String deviceCode;

    @Column(name = "oper_date_time", nullable = false)
    private OffsetDateTime operDateTime;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(nullable = false, columnDefinition = "char(3)", length = 3)
    private CurrencyCode curr;

    @Column(nullable = false)
    private BigDecimal amnt;

    @Column(name = "amnt_kgs")
    private BigDecimal amntKgs;

    @Column(name = "card_number_masked", nullable = false)
    private String cardNumberMasked;

    @Column(name = "external_transaction_id")
    private String externalTransactionId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionStatus status;

    @Column(name = "error_code")
    private String errorCode;

    @Column(name = "error_details")
    private String errorDetails;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public Registry getRegistry() { return registry; }
    public void setRegistry(Registry registry) { this.registry = registry; }
    public String getDeviceCode() { return deviceCode; }
    public void setDeviceCode(String deviceCode) { this.deviceCode = deviceCode; }
    public OffsetDateTime getOperDateTime() { return operDateTime; }
    public void setOperDateTime(OffsetDateTime operDateTime) { this.operDateTime = operDateTime; }
    public CurrencyCode getCurr() { return curr; }
    public void setCurr(CurrencyCode curr) { this.curr = curr; }
    public BigDecimal getAmnt() { return amnt; }
    public void setAmnt(BigDecimal amnt) { this.amnt = amnt; }
    public BigDecimal getAmntKgs() { return amntKgs; }
    public void setAmntKgs(BigDecimal amntKgs) { this.amntKgs = amntKgs; }
    public String getCardNumberMasked() { return cardNumberMasked; }
    public void setCardNumberMasked(String cardNumberMasked) { this.cardNumberMasked = cardNumberMasked; }
    public String getExternalTransactionId() { return externalTransactionId; }
    public void setExternalTransactionId(String externalTransactionId) { this.externalTransactionId = externalTransactionId; }
    public TransactionStatus getStatus() { return status; }
    public void setStatus(TransactionStatus status) { this.status = status; }
    public String getErrorCode() { return errorCode; }
    public void setErrorCode(String errorCode) { this.errorCode = errorCode; }
    public String getErrorDetails() { return errorDetails; }
    public void setErrorDetails(String errorDetails) { this.errorDetails = errorDetails; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }
}
``

**src\main\java\com\autotransact\domain\TransactionStatus.java**

``java
package com.autotransact.domain;

public enum TransactionStatus {
    PENDING,
    COMPLETED,
    FAILED
}
``

**src\main\java\com\autotransact\domain\UserRole.java**

``java
package com.autotransact.domain;

public enum UserRole {
    ADMIN,
    ACCOUNTANT
}
``

**src\main\java\com\autotransact\dto\AuthDtos.java**

``java
package com.autotransact.dto;

import jakarta.validation.constraints.NotBlank;

public final class AuthDtos {

    private AuthDtos() {
    }

    public record LoginRequest(
            @NotBlank String login,
            @NotBlank String password
    ) {
    }

    public record LoginResponse(
            String token,
            String role,
            String fullName
    ) {
    }
}
``

**src\main\java\com\autotransact\dto\DashboardOverviewDto.java**

``java
package com.autotransact.dto;

import com.autotransact.domain.RegistryStatus;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Map;

public record DashboardOverviewDto(
        long todayTransactions,
        long failedTransactions,
        Map<String, BigDecimal> sumsByCurrency,
        LastRegistry lastRegistry
) {
    public record LastRegistry(
            String mpcRegistryId,
            RegistryStatus status,
            OffsetDateTime receivedAt
    ) {
    }
}
``

**src\main\java\com\autotransact\dto\ErrorResponse.java**

``java
package com.autotransact.dto;

import java.time.OffsetDateTime;

public record ErrorResponse(
        OffsetDateTime timestamp,
        int status,
        String error,
        String code,
        String path
) {
}
``

**src\main\java\com\autotransact\dto\PostingDto.java**

``java
package com.autotransact.dto;

import com.autotransact.domain.CurrencyCode;
import com.autotransact.domain.PostingStatus;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record PostingDto(
        UUID id,
        String deviceCode,
        CurrencyCode currency,
        BigDecimal totalAmount,
        BigDecimal totalAmountKgs,
        Integer txCount,
        PostingStatus status,
        String externalReference,
        OffsetDateTime createdAt
) {
}
``

**src\main\java\com\autotransact\dto\ReferenceDtos.java**

``java
package com.autotransact.dto;

import com.autotransact.domain.CurrencyCode;
import java.time.OffsetDateTime;
import java.util.UUID;

public final class ReferenceDtos {

    private ReferenceDtos() {
    }

    public record DeviceDto(
            UUID id,
            String deviceCode,
            String merchantName,
            String location,
            String status
    ) {
    }

    public record BankAccountDto(
            UUID id,
            String accountNumber,
            String accountName,
            CurrencyCode currency,
            String accountType,
            boolean active
    ) {
    }

    public record AuditLogDto(
            Long id,
            OffsetDateTime eventTime,
            String eventType,
            String entityType,
            String entityId,
            String description,
            String result
    ) {
    }
}
``

**src\main\java\com\autotransact\dto\RegistryDtos.java**

``java
package com.autotransact.dto;

import com.autotransact.domain.CurrencyCode;
import com.autotransact.domain.RegistryStatus;
import com.autotransact.domain.TransactionStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public final class RegistryDtos {

    private RegistryDtos() {
    }

    public record RegistryImportRequest(
            @NotBlank String mpcRegistryId,
            @NotNull LocalDate registryDate,
            @NotEmpty List<@Valid RegistryTransactionItem> transactions
    ) {
    }

    public record RegistryTransactionItem(
            String externalTransactionId,
            @NotBlank String deviceCode,
            @NotNull OffsetDateTime operDateTime,
            @NotNull CurrencyCode curr,
            @NotNull BigDecimal amnt,
            @NotBlank String cardNumber
    ) {
    }

    public record RegistryResponse(
            UUID id,
            String mpcRegistryId,
            LocalDate registryDate,
            RegistryStatus status,
            Integer totalRecords,
            OffsetDateTime receivedAt,
            OffsetDateTime processedAt,
            String errorDetails
    ) {
    }

    public record TransactionResponse(
            UUID id,
            String deviceCode,
            OffsetDateTime operDateTime,
            CurrencyCode currency,
            BigDecimal amount,
            BigDecimal amountKgs,
            String cardNumberMasked,
            TransactionStatus status,
            String errorCode
    ) {
    }
}
``

**src\main\java\com\autotransact\dto\ReportDtos.java**

``java
package com.autotransact.dto;

import com.autotransact.domain.CurrencyCode;
import com.autotransact.domain.ReportType;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

public final class ReportDtos {

    private ReportDtos() {
    }

    public record ReportSummaryResponse(
            ReportType reportType,
            LocalDate dateFrom,
            LocalDate dateTo,
            OffsetDateTime generatedAt,
            String generatedBy,
            BigDecimal grandTotalKgs,
            List<CurrencySummary> currencies,
            List<DeviceSummary> devices,
            List<PostingLine> postings
    ) {
    }

    public record CurrencySummary(
            CurrencyCode currency,
            long transactionCount,
            BigDecimal totalAmount,
            BigDecimal rateToKgs,
            BigDecimal totalAmountKgs
    ) {
    }

    public record DeviceSummary(
            String deviceCode,
            CurrencyCode currency,
            BigDecimal totalAmount,
            BigDecimal totalAmountKgs
    ) {
    }

    public record PostingLine(
            String deviceCode,
            CurrencyCode currency,
            BigDecimal totalAmount,
            String status,
            String externalReference
    ) {
    }
}
``

**src\main\java\com\autotransact\exception\AppException.java**

``java
package com.autotransact.exception;

import org.springframework.http.HttpStatus;

public class AppException extends RuntimeException {

    private final HttpStatus status;
    private final String code;

    public AppException(HttpStatus status, String code, String message) {
        super(message);
        this.status = status;
        this.code = code;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public String getCode() {
        return code;
    }
}
``

**src\main\java\com\autotransact\exception\GlobalExceptionHandler.java**

``java
package com.autotransact.exception;

import com.autotransact.dto.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import java.time.OffsetDateTime;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(AppException.class)
    public ResponseEntity<ErrorResponse> handleAppException(AppException ex, HttpServletRequest request) {
        return ResponseEntity.status(ex.getStatus()).body(new ErrorResponse(
                OffsetDateTime.now(),
                ex.getStatus().value(),
                ex.getMessage(),
                ex.getCode(),
                request.getRequestURI()
        ));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex, HttpServletRequest request) {
        return ResponseEntity.badRequest().body(new ErrorResponse(
                OffsetDateTime.now(),
                HttpStatus.BAD_REQUEST.value(),
                "Некорректный формат запроса",
                "INVALID_REQUEST",
                request.getRequestURI()
        ));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleDenied(AccessDeniedException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ErrorResponse(
                OffsetDateTime.now(),
                HttpStatus.FORBIDDEN.value(),
                "Недостаточно прав для выполнения операции",
                "FORBIDDEN",
                request.getRequestURI()
        ));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleOther(Exception ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ErrorResponse(
                OffsetDateTime.now(),
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                ex.getMessage(),
                "INTERNAL_ERROR",
                request.getRequestURI()
        ));
    }
}
``

**src\main\java\com\autotransact\repository\AppUserRepository.java**

``java
package com.autotransact.repository;

import com.autotransact.domain.AppUser;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AppUserRepository extends JpaRepository<AppUser, UUID> {
    Optional<AppUser> findByLoginAndActiveTrue(String login);
}
``

**src\main\java\com\autotransact\repository\AuditLogRepository.java**

``java
package com.autotransact.repository;

import com.autotransact.domain.AuditLog;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
    List<AuditLog> findTop100ByOrderByEventTimeDesc();
}
``

**src\main\java\com\autotransact\repository\BankAccountRepository.java**

``java
package com.autotransact.repository;

import com.autotransact.domain.BankAccount;
import com.autotransact.domain.CurrencyCode;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BankAccountRepository extends JpaRepository<BankAccount, UUID> {
    Optional<BankAccount> findByCurrencyAndAccountTypeAndActiveTrue(CurrencyCode currency, String accountType);
}
``

**src\main\java\com\autotransact\repository\CurrencyRateRepository.java**

``java
package com.autotransact.repository;

import com.autotransact.domain.CurrencyCode;
import com.autotransact.domain.CurrencyRate;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CurrencyRateRepository extends JpaRepository<CurrencyRate, UUID> {

    Optional<CurrencyRate> findByCurrCodeAndRateDate(CurrencyCode currCode, LocalDate rateDate);

    List<CurrencyRate> findByCurrCodeAndRateDateLessThanEqualOrderByRateDateDesc(CurrencyCode currCode, LocalDate rateDate);
}
``

**src\main\java\com\autotransact\repository\DeviceBankAccountRepository.java**

``java
package com.autotransact.repository;

import com.autotransact.domain.DeviceBankAccount;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface DeviceBankAccountRepository extends JpaRepository<DeviceBankAccount, UUID> {

    @Query("""
        select dba from DeviceBankAccount dba
        where dba.device.deviceCode = :deviceCode
          and dba.currency = :currency
          and :date >= dba.validFrom
          and (dba.validTo is null or :date <= dba.validTo)
        """)
    Optional<DeviceBankAccount> findActiveMapping(
            @Param("deviceCode") String deviceCode,
            @Param("currency") String currency,
            @Param("date") LocalDate date
    );
}
``

**src\main\java\com\autotransact\repository\DeviceRepository.java**

``java
package com.autotransact.repository;

import com.autotransact.domain.Device;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DeviceRepository extends JpaRepository<Device, UUID> {
    Optional<Device> findByDeviceCode(String deviceCode);
}
``

**src\main\java\com\autotransact\repository\PostingRepository.java**

``java
package com.autotransact.repository;

import com.autotransact.domain.Posting;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PostingRepository extends JpaRepository<Posting, UUID> {
    List<Posting> findTop50ByOrderByCreatedAtDesc();
}
``

**src\main\java\com\autotransact\repository\RegistryRepository.java**

``java
package com.autotransact.repository;

import com.autotransact.domain.Registry;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RegistryRepository extends JpaRepository<Registry, UUID> {
    Optional<Registry> findByMpcRegistryId(String mpcRegistryId);
    List<Registry> findTop20ByOrderByReceivedAtDesc();
}
``

**src\main\java\com\autotransact\repository\TransactionRepository.java**

``java
package com.autotransact.repository;

import com.autotransact.domain.CurrencyCode;
import com.autotransact.domain.Transaction;
import com.autotransact.domain.TransactionStatus;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

public interface TransactionRepository extends JpaRepository<Transaction, UUID>, JpaSpecificationExecutor<Transaction> {

    List<Transaction> findByRegistryId(UUID registryId);

    List<Transaction> findTop50ByOrderByOperDateTimeDesc();

    default List<Transaction> search(String deviceCode,
                                     TransactionStatus status,
                                     CurrencyCode currency,
                                     OffsetDateTime from,
                                     OffsetDateTime to) {
        List<Specification<Transaction>> specs = new ArrayList<>();
        if (deviceCode != null && !deviceCode.isBlank()) {
            specs.add((root, query, cb) -> cb.equal(root.get("deviceCode"), deviceCode));
        }
        if (status != null) {
            specs.add((root, query, cb) -> cb.equal(root.get("status"), status));
        }
        if (currency != null) {
            specs.add((root, query, cb) -> cb.equal(root.get("curr"), currency));
        }
        if (from != null) {
            specs.add((root, query, cb) -> cb.greaterThanOrEqualTo(root.get("operDateTime"), from));
        }
        if (to != null) {
            specs.add((root, query, cb) -> cb.lessThanOrEqualTo(root.get("operDateTime"), to));
        }

        Specification<Transaction> specification = specs.stream()
                .reduce(Specification.where(null), Specification::and);

        return findAll(specification, Sort.by(Sort.Direction.DESC, "operDateTime"));
    }

    @Query("""
        select t.deviceCode as deviceCode, t.curr as currency, sum(t.amnt) as totalAmount, count(t.id) as txCount
        from Transaction t
        where t.registry.id = :registryId and t.status = :status
        group by t.deviceCode, t.curr
        """)
    List<AggregatedPostingView> aggregatePendingByRegistry(@Param("registryId") UUID registryId,
                                                           @Param("status") TransactionStatus status);

    interface AggregatedPostingView {
        String getDeviceCode();
        CurrencyCode getCurrency();
        java.math.BigDecimal getTotalAmount();
        long getTxCount();
    }
}
``

**src\main\java\com\autotransact\security\AppUserDetailsService.java**

``java
package com.autotransact.security;

import com.autotransact.domain.AppUser;
import com.autotransact.repository.AppUserRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class AppUserDetailsService implements UserDetailsService {

    private final AppUserRepository appUserRepository;

    public AppUserDetailsService(AppUserRepository appUserRepository) {
        this.appUserRepository = appUserRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        AppUser user = appUserRepository.findByLoginAndActiveTrue(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        return User.withUsername(user.getLogin())
                .password(user.getPasswordHash())
                .authorities(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()))
                .build();
    }
}
``

**src\main\java\com\autotransact\security\JwtAuthenticationFilter.java**

``java
package com.autotransact.security;

import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;

    public JwtAuthenticationFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7);
            try {
                Claims claims = jwtService.parse(token);
                String login = claims.getSubject();
                String role = claims.get("role", String.class);
                UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                        login,
                        null,
                        List.of(new SimpleGrantedAuthority("ROLE_" + role))
                );
                SecurityContextHolder.getContext().setAuthentication(authentication);
            } catch (Exception ignored) {
            }
        }
        filterChain.doFilter(request, response);
    }
}
``

**src\main\java\com\autotransact\security\JwtService.java**

``java
package com.autotransact.security;

import com.autotransact.config.AppProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.stereotype.Service;

@Service
public class JwtService {

    private final SecretKey secretKey;
    private final long expirationMinutes;

    public JwtService(AppProperties appProperties) {
        this.secretKey = Keys.hmacShaKeyFor(appProperties.getSecurity().getJwtSecret().getBytes(StandardCharsets.UTF_8));
        this.expirationMinutes = appProperties.getSecurity().getJwtExpirationMinutes();
    }

    public String generateToken(String login, String role) {
        Instant now = Instant.now();
        return Jwts.builder()
                .subject(login)
                .claim("role", role)
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(expirationMinutes, ChronoUnit.MINUTES)))
                .signWith(secretKey)
                .compact();
    }

    public Claims parse(String token) {
        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
``

**src\main\java\com\autotransact\service\AuditService.java**

``java
package com.autotransact.service;

import com.autotransact.domain.AuditLog;
import com.autotransact.domain.AuditResult;
import com.autotransact.repository.AuditLogRepository;
import java.time.OffsetDateTime;
import org.springframework.stereotype.Service;

@Service
public class AuditService {

    private final AuditLogRepository auditLogRepository;

    public AuditService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    public void log(String eventType, String entityType, String entityId, String description, AuditResult result) {
        AuditLog log = new AuditLog();
        log.setEventTime(OffsetDateTime.now());
        log.setEventType(eventType);
        log.setEntityType(entityType);
        log.setEntityId(entityId);
        log.setDescription(description);
        log.setResult(result);
        auditLogRepository.save(log);
    }
}
``

**src\main\java\com\autotransact\service\AuthService.java**

``java
package com.autotransact.service;

import com.autotransact.dto.AuthDtos.LoginRequest;
import com.autotransact.dto.AuthDtos.LoginResponse;
import com.autotransact.exception.AppException;
import com.autotransact.repository.AppUserRepository;
import com.autotransact.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final AppUserRepository appUserRepository;
    private final JwtService jwtService;

    public AuthService(AuthenticationManager authenticationManager,
                       AppUserRepository appUserRepository,
                       JwtService jwtService) {
        this.authenticationManager = authenticationManager;
        this.appUserRepository = appUserRepository;
        this.jwtService = jwtService;
    }

    public LoginResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.login(), request.password())
        );
        var user = appUserRepository.findByLoginAndActiveTrue(request.login())
                .orElseThrow(() -> new AppException(HttpStatus.UNAUTHORIZED, "UNAUTHORIZED", "Неверные учетные данные"));
        String token = jwtService.generateToken(user.getLogin(), user.getRole().name());
        return new LoginResponse(token, user.getRole().name(), user.getFullName());
    }
}
``

**src\main\java\com\autotransact\service\BankPostingClient.java**

``java
package com.autotransact.service;

import com.autotransact.domain.Posting;
import java.time.OffsetDateTime;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class BankPostingClient {

    public String createPosting(Posting posting) {
        return "POST-" + OffsetDateTime.now().toEpochSecond() + "-" + UUID.randomUUID().toString().substring(0, 8);
    }
}
``

**src\main\java\com\autotransact\service\CardMaskingService.java**

``java
package com.autotransact.service;

import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

@Service
public class CardMaskingService {

    public String mask(String rawCardNumber) {
        String digits = rawCardNumber.replaceAll("\\D", "");
        if (digits.length() <= 10) {
            return StringUtils.rightPad(StringUtils.left(digits, 2), digits.length(), '*');
        }
        return digits.substring(0, 6) + "*".repeat(digits.length() - 10) + digits.substring(digits.length() - 4);
    }
}
``

**src\main\java\com\autotransact\service\CurrencyRateService.java**

``java
package com.autotransact.service;

import com.autotransact.domain.CurrencyCode;
import com.autotransact.domain.CurrencyRate;
import com.autotransact.exception.AppException;
import com.autotransact.repository.CurrencyRateRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class CurrencyRateService {

    private final CurrencyRateRepository currencyRateRepository;

    public CurrencyRateService(CurrencyRateRepository currencyRateRepository) {
        this.currencyRateRepository = currencyRateRepository;
    }

    @Cacheable("currencyRates")
    public BigDecimal findRateToKgs(CurrencyCode currencyCode, LocalDate operationDate) {
        if (currencyCode == CurrencyCode.KGS) {
            return BigDecimal.ONE;
        }

        return currencyRateRepository.findByCurrCodeAndRateDate(currencyCode, operationDate)
                .map(CurrencyRate::getRateToKgs)
                .orElseGet(() -> {
                    List<CurrencyRate> lagRates = currencyRateRepository
                            .findByCurrCodeAndRateDateLessThanEqualOrderByRateDateDesc(currencyCode, operationDate);
                    if (lagRates.isEmpty()) {
                        throw new AppException(HttpStatus.UNPROCESSABLE_ENTITY,
                                "CURRENCY_RATE_UNAVAILABLE",
                                "Currency rate is unavailable for " + currencyCode);
                    }
                    return lagRates.get(0).getRateToKgs();
                });
    }
}
``

**src\main\java\com\autotransact\service\DashboardService.java**

``java
package com.autotransact.service;

import com.autotransact.domain.CurrencyCode;
import com.autotransact.domain.Registry;
import com.autotransact.domain.TransactionStatus;
import com.autotransact.dto.DashboardOverviewDto;
import com.autotransact.repository.RegistryRepository;
import com.autotransact.repository.TransactionRepository;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Arrays;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class DashboardService {

    private final TransactionRepository transactionRepository;
    private final RegistryRepository registryRepository;

    public DashboardService(TransactionRepository transactionRepository, RegistryRepository registryRepository) {
        this.transactionRepository = transactionRepository;
        this.registryRepository = registryRepository;
    }

    public DashboardOverviewDto getOverview() {
        OffsetDateTime start = OffsetDateTime.now(ZoneOffset.ofHours(6)).toLocalDate().atStartOfDay().atOffset(ZoneOffset.ofHours(6));
        OffsetDateTime end = start.plusDays(1).minusNanos(1);
        var transactions = transactionRepository.search(null, null, null, start, end);

        Map<String, BigDecimal> sumsByCurrency = Arrays.stream(CurrencyCode.values())
                .collect(Collectors.toMap(Enum::name,
                        currency -> transactions.stream()
                                .filter(tx -> tx.getCurr() == currency)
                                .map(tx -> tx.getAmntKgs() == null ? BigDecimal.ZERO : tx.getAmntKgs())
                                .reduce(BigDecimal.ZERO, BigDecimal::add)));

        Optional<Registry> lastRegistry = registryRepository.findTop20ByOrderByReceivedAtDesc().stream().findFirst();
        return new DashboardOverviewDto(
                transactions.size(),
                transactions.stream().filter(tx -> tx.getStatus() == TransactionStatus.FAILED).count(),
                sumsByCurrency,
                lastRegistry.map(registry -> new DashboardOverviewDto.LastRegistry(
                        registry.getMpcRegistryId(), registry.getStatus(), registry.getReceivedAt())).orElse(null)
        );
    }
}
``

**src\main\java\com\autotransact\service\MpcRegistryClient.java**

``java
package com.autotransact.service;

import com.autotransact.dto.RegistryDtos.RegistryImportRequest;
import com.autotransact.dto.RegistryDtos.RegistryTransactionItem;
import com.autotransact.domain.CurrencyCode;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class MpcRegistryClient {

    public RegistryImportRequest fetchRegistry(LocalDate registryDate) {
        return new RegistryImportRequest(
                "MPC-" + registryDate + "-" + UUID.randomUUID().toString().substring(0, 8),
                registryDate,
                List.of(
                        new RegistryTransactionItem("TX-1001", "POS-001",
                                registryDate.atTime(10, 15).atOffset(ZoneOffset.ofHours(6)),
                                CurrencyCode.KGS, new BigDecimal("2500.00"), "4405631234567890"),
                        new RegistryTransactionItem("TX-1002", "POS-001",
                                registryDate.atTime(12, 0).atOffset(ZoneOffset.ofHours(6)),
                                CurrencyCode.USD, new BigDecimal("45.20"), "4405639876543210"),
                        new RegistryTransactionItem("TX-1003", "POS-002",
                                registryDate.atTime(13, 30).atOffset(ZoneOffset.ofHours(6)),
                                CurrencyCode.KZT, new BigDecimal("12000.00"), "5169361234568888"),
                        new RegistryTransactionItem("TX-1004", "POS-002",
                                registryDate.atTime(15, 40).atOffset(ZoneOffset.ofHours(6)),
                                CurrencyCode.EUR, new BigDecimal("85.50"), "5169361234561111")
                )
        );
    }
}
``

**src\main\java\com\autotransact\service\RegistryService.java**

``java
package com.autotransact.service;

import com.autotransact.domain.AuditResult;
import com.autotransact.domain.BankAccount;
import com.autotransact.domain.CurrencyCode;
import com.autotransact.domain.Posting;
import com.autotransact.domain.PostingStatus;
import com.autotransact.domain.Registry;
import com.autotransact.domain.RegistryStatus;
import com.autotransact.domain.Transaction;
import com.autotransact.domain.TransactionStatus;
import com.autotransact.dto.PostingDto;
import com.autotransact.dto.RegistryDtos.RegistryImportRequest;
import com.autotransact.dto.RegistryDtos.RegistryResponse;
import com.autotransact.dto.RegistryDtos.RegistryTransactionItem;
import com.autotransact.dto.RegistryDtos.TransactionResponse;
import com.autotransact.exception.AppException;
import com.autotransact.repository.BankAccountRepository;
import com.autotransact.repository.DeviceBankAccountRepository;
import com.autotransact.repository.PostingRepository;
import com.autotransact.repository.RegistryRepository;
import com.autotransact.repository.TransactionRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RegistryService {

    private final RegistryRepository registryRepository;
    private final TransactionRepository transactionRepository;
    private final PostingRepository postingRepository;
    private final DeviceBankAccountRepository deviceBankAccountRepository;
    private final BankAccountRepository bankAccountRepository;
    private final CardMaskingService cardMaskingService;
    private final CurrencyRateService currencyRateService;
    private final BankPostingClient bankPostingClient;
    private final AuditService auditService;

    public RegistryService(RegistryRepository registryRepository,
                           TransactionRepository transactionRepository,
                           PostingRepository postingRepository,
                           DeviceBankAccountRepository deviceBankAccountRepository,
                           BankAccountRepository bankAccountRepository,
                           CardMaskingService cardMaskingService,
                           CurrencyRateService currencyRateService,
                           BankPostingClient bankPostingClient,
                           AuditService auditService) {
        this.registryRepository = registryRepository;
        this.transactionRepository = transactionRepository;
        this.postingRepository = postingRepository;
        this.deviceBankAccountRepository = deviceBankAccountRepository;
        this.bankAccountRepository = bankAccountRepository;
        this.cardMaskingService = cardMaskingService;
        this.currencyRateService = currencyRateService;
        this.bankPostingClient = bankPostingClient;
        this.auditService = auditService;
    }

    @Transactional
    public RegistryResponse importRegistry(RegistryImportRequest request) {
        registryRepository.findByMpcRegistryId(request.mpcRegistryId()).ifPresent(existing -> {
            throw new AppException(HttpStatus.CONFLICT, "DUPLICATE_REGISTRY", "Registry already processed");
        });

        Registry registry = new Registry();
        registry.setId(UUID.randomUUID());
        registry.setMpcRegistryId(request.mpcRegistryId());
        registry.setRegistryDate(request.registryDate());
        registry.setReceivedAt(OffsetDateTime.now());
        registry.setTotalRecords(request.transactions().size());
        registry.setStatus(RegistryStatus.PROCESSING);
        registryRepository.save(registry);

        List<Transaction> storedTransactions = new ArrayList<>();
        for (RegistryTransactionItem item : request.transactions()) {
            Transaction transaction = new Transaction();
            transaction.setId(UUID.randomUUID());
            transaction.setRegistry(registry);
            transaction.setDeviceCode(item.deviceCode());
            transaction.setOperDateTime(item.operDateTime());
            transaction.setCurr(item.curr());
            transaction.setAmnt(item.amnt().setScale(2, RoundingMode.HALF_UP));
            transaction.setCardNumberMasked(cardMaskingService.mask(item.cardNumber()));
            transaction.setExternalTransactionId(item.externalTransactionId());
            transaction.setStatus(TransactionStatus.PENDING);
            transaction.setCreatedAt(OffsetDateTime.now());
            storedTransactions.add(transaction);
        }
        transactionRepository.saveAll(storedTransactions);
        auditService.log("REGISTRY_RECEIVED", "Registry", registry.getId().toString(),
                "Registry received " + registry.getMpcRegistryId(), AuditResult.SUCCESS);

        processPendingTransactions(registry);
        return toRegistryResponse(registryRepository.save(registry));
    }

    @Transactional
    protected void processPendingTransactions(Registry registry) {
        List<TransactionRepository.AggregatedPostingView> groups =
                transactionRepository.aggregatePendingByRegistry(registry.getId(), TransactionStatus.PENDING);
        List<Transaction> allTransactions = transactionRepository.findByRegistryId(registry.getId());
        for (TransactionRepository.AggregatedPostingView group : groups) {
            List<Transaction> related = allTransactions.stream()
                    .filter(tx -> tx.getStatus() == TransactionStatus.PENDING)
                    .filter(tx -> tx.getDeviceCode().equals(group.getDeviceCode()) && tx.getCurr() == group.getCurrency())
                    .toList();

            var mapping = deviceBankAccountRepository.findActiveMapping(
                    group.getDeviceCode(),
                    group.getCurrency().name(),
                    registry.getRegistryDate()
            );

            if (mapping.isEmpty()) {
                markFailed(related, "ACCOUNT_NOT_FOUND", "Account for device is not mapped");
                continue;
            }

            BigDecimal totalAmountKgs = BigDecimal.ZERO;
            boolean hasRateError = false;
            for (Transaction transaction : related) {
                try {
                    BigDecimal rate = currencyRateService.findRateToKgs(
                            transaction.getCurr(),
                            transaction.getOperDateTime().toLocalDate()
                    );
                    transaction.setAmntKgs(transaction.getAmnt().multiply(rate).setScale(2, RoundingMode.HALF_UP));
                    totalAmountKgs = totalAmountKgs.add(transaction.getAmntKgs());
                } catch (AppException ex) {
                    hasRateError = true;
                    transaction.setStatus(TransactionStatus.FAILED);
                    transaction.setErrorCode(ex.getCode());
                    transaction.setErrorDetails(ex.getMessage());
                }
            }
            transactionRepository.saveAll(related);

            if (hasRateError) {
                auditService.log("ERROR", "Registry", registry.getId().toString(),
                        "Failed to calculate currency rate for part of registry", AuditResult.WARNING);
                continue;
            }

            BankAccount debitAccount = bankAccountRepository
                    .findByCurrencyAndAccountTypeAndActiveTrue(group.getCurrency(), "TRANSIT")
                    .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, "ACCOUNT_NOT_FOUND", "Transit account not found"));

            Posting posting = new Posting();
            posting.setId(UUID.randomUUID());
            posting.setRegistry(registry);
            posting.setDeviceCode(group.getDeviceCode());
            posting.setCurrency(group.getCurrency());
            posting.setDebitAccount(debitAccount);
            posting.setCreditAccount(mapping.get().getBankAccount());
            posting.setTotalAmount(group.getTotalAmount().setScale(2, RoundingMode.HALF_UP));
            posting.setTotalAmountKgs(totalAmountKgs.setScale(2, RoundingMode.HALF_UP));
            posting.setTxCount((int) group.getTxCount());
            posting.setStatus(PostingStatus.SENT);
            posting.setExternalReference(bankPostingClient.createPosting(posting));
            posting.setCreatedAt(OffsetDateTime.now());
            posting.setProcessedAt(OffsetDateTime.now());
            postingRepository.save(posting);

            for (Transaction transaction : related) {
                transaction.setStatus(TransactionStatus.COMPLETED);
            }
            transactionRepository.saveAll(related);
            auditService.log("POSTING_CREATED", "Posting", posting.getId().toString(),
                    "Posting created for " + group.getDeviceCode() + " / " + group.getCurrency().name(), AuditResult.SUCCESS);
        }

        registry.setProcessedAt(OffsetDateTime.now());
        registry.setStatus(RegistryStatus.DONE);
    }

    private void markFailed(List<Transaction> transactions, String errorCode, String details) {
        for (Transaction transaction : transactions) {
            transaction.setStatus(TransactionStatus.FAILED);
            transaction.setErrorCode(errorCode);
            transaction.setErrorDetails(details);
        }
        transactionRepository.saveAll(transactions);
        auditService.log("ERROR", "Transaction", null, details, AuditResult.WARNING);
    }

    public RegistryResponse fetchAndImport(LocalDate date, MpcRegistryClient client) {
        return importRegistry(client.fetchRegistry(date));
    }

    public List<RegistryResponse> getRecentRegistries() {
        return registryRepository.findTop20ByOrderByReceivedAtDesc().stream()
                .map(this::toRegistryResponse)
                .toList();
    }

    public List<TransactionResponse> searchTransactions(String deviceCode,
                                                        String status,
                                                        String currency,
                                                        OffsetDateTime from,
                                                        OffsetDateTime to) {
        return transactionRepository.search(deviceCode,
                        status == null ? null : TransactionStatus.valueOf(status),
                        currency == null ? null : CurrencyCode.valueOf(currency),
                        from,
                        to)
                .stream()
                .map(tx -> new TransactionResponse(
                        tx.getId(),
                        tx.getDeviceCode(),
                        tx.getOperDateTime(),
                        tx.getCurr(),
                        tx.getAmnt(),
                        tx.getAmntKgs(),
                        tx.getCardNumberMasked(),
                        tx.getStatus(),
                        tx.getErrorCode()))
                .toList();
    }

    public List<PostingDto> getRecentPostings() {
        return postingRepository.findTop50ByOrderByCreatedAtDesc().stream()
                .map(posting -> new PostingDto(
                        posting.getId(),
                        posting.getDeviceCode(),
                        posting.getCurrency(),
                        posting.getTotalAmount(),
                        posting.getTotalAmountKgs(),
                        posting.getTxCount(),
                        posting.getStatus(),
                        posting.getExternalReference(),
                        posting.getCreatedAt()))
                .toList();
    }

    private RegistryResponse toRegistryResponse(Registry registry) {
        return new RegistryResponse(
                registry.getId(),
                registry.getMpcRegistryId(),
                registry.getRegistryDate(),
                registry.getStatus(),
                registry.getTotalRecords(),
                registry.getReceivedAt(),
                registry.getProcessedAt(),
                registry.getErrorDetails()
        );
    }
}
``

**src\main\java\com\autotransact\service\ReportService.java**

``java
package com.autotransact.service;

import com.autotransact.domain.ReportType;
import com.autotransact.domain.Transaction;
import com.autotransact.domain.TransactionStatus;
import com.autotransact.dto.ReportDtos.CurrencySummary;
import com.autotransact.dto.ReportDtos.DeviceSummary;
import com.autotransact.dto.ReportDtos.PostingLine;
import com.autotransact.dto.ReportDtos.ReportSummaryResponse;
import com.autotransact.exception.AppException;
import com.autotransact.repository.PostingRepository;
import com.autotransact.repository.TransactionRepository;
import com.lowagie.text.Document;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;
import java.io.ByteArrayOutputStream;
import java.io.OutputStreamWriter;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class ReportService {

    private final TransactionRepository transactionRepository;
    private final PostingRepository postingRepository;
    private final CurrencyRateService currencyRateService;

    public ReportService(TransactionRepository transactionRepository,
                         PostingRepository postingRepository,
                         CurrencyRateService currencyRateService) {
        this.transactionRepository = transactionRepository;
        this.postingRepository = postingRepository;
        this.currencyRateService = currencyRateService;
    }

    public ReportSummaryResponse buildReport(ReportType type, LocalDate date, LocalDate from, LocalDate to) {
        LocalDate dateFrom = resolveFrom(type, date, from, to);
        LocalDate dateTo = resolveTo(type, date, from, to);

        OffsetDateTime fromDateTime = dateFrom.atStartOfDay().atOffset(ZoneOffset.ofHours(6));
        OffsetDateTime toDateTime = dateTo.plusDays(1).atStartOfDay().minusNanos(1).atOffset(ZoneOffset.ofHours(6));

        List<Transaction> transactions = transactionRepository.search(
                null, TransactionStatus.COMPLETED, null, fromDateTime, toDateTime);

        var byCurrency = transactions.stream().collect(Collectors.groupingBy(Transaction::getCurr));
        List<CurrencySummary> currencySummaries = byCurrency.entrySet().stream()
                .map(entry -> new CurrencySummary(
                        entry.getKey(),
                        entry.getValue().size(),
                        entry.getValue().stream().map(Transaction::getAmnt).reduce(BigDecimal.ZERO, BigDecimal::add),
                        currencyRateService.findRateToKgs(entry.getKey(), dateTo),
                        entry.getValue().stream().map(Transaction::getAmntKgs).filter(Objects::nonNull)
                                .reduce(BigDecimal.ZERO, BigDecimal::add)
                ))
                .sorted(Comparator.comparing(summary -> summary.currency().name()))
                .toList();

        List<DeviceSummary> deviceSummaries = transactions.stream()
                .collect(Collectors.groupingBy(tx -> tx.getDeviceCode() + "|" + tx.getCurr()))
                .entrySet().stream()
                .map(entry -> {
                    List<Transaction> group = entry.getValue();
                    return new DeviceSummary(
                            group.get(0).getDeviceCode(),
                            group.get(0).getCurr(),
                            group.stream().map(Transaction::getAmnt).reduce(BigDecimal.ZERO, BigDecimal::add),
                            group.stream().map(Transaction::getAmntKgs).filter(Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add)
                    );
                })
                .sorted(Comparator.comparing(DeviceSummary::deviceCode).thenComparing(item -> item.currency().name()))
                .toList();

        List<PostingLine> postingLines = postingRepository.findTop50ByOrderByCreatedAtDesc().stream()
                .map(posting -> new PostingLine(
                        posting.getDeviceCode(),
                        posting.getCurrency(),
                        posting.getTotalAmount(),
                        posting.getStatus().name(),
                        posting.getExternalReference()
                ))
                .toList();

        BigDecimal grandTotal = currencySummaries.stream()
                .map(CurrencySummary::totalAmountKgs)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        String user = SecurityContextHolder.getContext().getAuthentication() == null
                ? "system"
                : SecurityContextHolder.getContext().getAuthentication().getName();

        return new ReportSummaryResponse(type, dateFrom, dateTo, OffsetDateTime.now(), user, grandTotal,
                currencySummaries, deviceSummaries, postingLines);
    }

    public byte[] exportCsv(ReportSummaryResponse report) {
        try {
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            CSVPrinter printer = new CSVPrinter(new OutputStreamWriter(outputStream), CSVFormat.DEFAULT);
            printer.printRecord("Report Type", report.reportType());
            printer.printRecord("Date From", report.dateFrom());
            printer.printRecord("Date To", report.dateTo());
            printer.printRecord("Generated By", report.generatedBy());
            printer.printRecord();
            printer.printRecord("Currency", "Transactions", "Total Amount", "Rate to KGS", "Total KGS");
            for (CurrencySummary currency : report.currencies()) {
                printer.printRecord(currency.currency(), currency.transactionCount(), currency.totalAmount(),
                        currency.rateToKgs(), currency.totalAmountKgs());
            }
            printer.flush();
            return outputStream.toByteArray();
        } catch (Exception ex) {
            throw new AppException(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_ERROR", "Не удалось сформировать CSV");
        }
    }

    public byte[] exportPdf(ReportSummaryResponse report) {
        try {
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            Document document = new Document();
            PdfWriter.getInstance(document, outputStream);
            document.open();
            document.add(new Paragraph("AutoTransact Report"));
            document.add(new Paragraph("Period: " + report.dateFrom() + " - " + report.dateTo()));
            document.add(new Paragraph("Generated by: " + report.generatedBy()));
            document.add(new Paragraph("Grand total KGS: " + report.grandTotalKgs()));
            for (CurrencySummary currency : report.currencies()) {
                document.add(new Paragraph(currency.currency() + ": " + currency.totalAmount() + " / KGS " + currency.totalAmountKgs()));
            }
            document.close();
            return outputStream.toByteArray();
        } catch (Exception ex) {
            throw new AppException(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_ERROR", "Не удалось сформировать PDF");
        }
    }

    private LocalDate resolveFrom(ReportType type, LocalDate date, LocalDate from, LocalDate to) {
        return switch (type) {
            case DAY -> require(date);
            case WEEK -> require(date).minusDays(require(date).getDayOfWeek().getValue() - 1L);
            case MONTH -> require(date).withDayOfMonth(1);
            case RANGE -> require(from);
        };
    }

    private LocalDate resolveTo(ReportType type, LocalDate date, LocalDate from, LocalDate to) {
        return switch (type) {
            case DAY -> require(date);
            case WEEK -> resolveFrom(type, date, from, to).plusDays(6);
            case MONTH -> require(date).withDayOfMonth(require(date).lengthOfMonth());
            case RANGE -> require(to);
        };
    }

    private LocalDate require(LocalDate value) {
        if (value == null) {
            throw new AppException(HttpStatus.BAD_REQUEST, "INVALID_REQUEST", "Дата обязательна");
        }
        return value;
    }
}
``

**src\main\java\com\autotransact\service\ScheduledJobs.java**

``java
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
``

**src\main\java\com\autotransact\AutoTransactApplication.java**

``java
package com.autotransact;

import com.autotransact.config.AppProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.retry.annotation.EnableRetry;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@EnableRetry
@EnableCaching
@EnableConfigurationProperties(AppProperties.class)
public class AutoTransactApplication {

    public static void main(String[] args) {
        SpringApplication.run(AutoTransactApplication.class, args);
    }
}
``

**src\main\resources\db\migration\V1__init_schema.sql**

``sql
CREATE EXTENSION IF NOT EXISTS "pgcrypto";

CREATE TABLE app_user (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    login VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE devices (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    device_code VARCHAR(50) NOT NULL UNIQUE,
    merchant_name VARCHAR(255) NOT NULL,
    location VARCHAR(255),
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE bank_accounts (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    account_number VARCHAR(34) NOT NULL UNIQUE,
    account_name VARCHAR(255) NOT NULL,
    currency CHAR(3) NOT NULL,
    account_type VARCHAR(30) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE device_bank_accounts (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    device_id UUID NOT NULL REFERENCES devices(id),
    bank_account_id UUID NOT NULL REFERENCES bank_accounts(id),
    currency CHAR(3) NOT NULL,
    valid_from DATE NOT NULL,
    valid_to DATE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE UNIQUE INDEX uq_device_bank_accounts_active
    ON device_bank_accounts (device_id, currency, valid_from);

CREATE TABLE currencies (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    curr_code CHAR(3) NOT NULL,
    rate_date DATE NOT NULL,
    rate_to_kgs NUMERIC(18, 6) NOT NULL CHECK (rate_to_kgs > 0),
    source VARCHAR(100) NOT NULL DEFAULT 'NBKR',
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_currency_rate UNIQUE (curr_code, rate_date)
);

CREATE TABLE registries (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    mpc_registry_id VARCHAR(100) NOT NULL UNIQUE,
    registry_date DATE NOT NULL,
    received_at TIMESTAMPTZ NOT NULL,
    total_records INT NOT NULL,
    status VARCHAR(20) NOT NULL,
    processed_at TIMESTAMPTZ,
    error_details TEXT
);

CREATE TABLE transactions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    registry_id UUID NOT NULL REFERENCES registries(id),
    device_code VARCHAR(50) NOT NULL,
    oper_date_time TIMESTAMPTZ NOT NULL,
    curr CHAR(3) NOT NULL,
    amnt NUMERIC(18, 2) NOT NULL CHECK (amnt >= 0),
    amnt_kgs NUMERIC(18, 2),
    card_number_masked VARCHAR(32) NOT NULL,
    external_transaction_id VARCHAR(100),
    status VARCHAR(20) NOT NULL,
    error_code VARCHAR(50),
    error_details TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_transactions_registry_status ON transactions (registry_id, status);
CREATE INDEX idx_transactions_oper_date_time ON transactions (oper_date_time);
CREATE INDEX idx_transactions_device_code ON transactions (device_code);

CREATE TABLE postings (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    registry_id UUID NOT NULL REFERENCES registries(id),
    device_code VARCHAR(50) NOT NULL,
    currency CHAR(3) NOT NULL,
    debit_account_id UUID NOT NULL REFERENCES bank_accounts(id),
    credit_account_id UUID NOT NULL REFERENCES bank_accounts(id),
    total_amount NUMERIC(18, 2) NOT NULL,
    total_amount_kgs NUMERIC(18, 2) NOT NULL,
    tx_count INT NOT NULL,
    status VARCHAR(20) NOT NULL,
    external_reference VARCHAR(100),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    processed_at TIMESTAMPTZ
);

CREATE TABLE audit_log (
    id BIGSERIAL PRIMARY KEY,
    event_time TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    event_type VARCHAR(50) NOT NULL,
    user_login VARCHAR(100),
    entity_type VARCHAR(50),
    entity_id VARCHAR(100),
    description TEXT NOT NULL,
    ip_address VARCHAR(45),
    result VARCHAR(20) NOT NULL
);
``

**src\main\resources\db\migration\V2__seed_reference_data.sql**

``sql
INSERT INTO app_user (login, password_hash, full_name, role)
VALUES
    ('admin', '{noop}admin123', 'System Administrator', 'ADMIN'),
    ('accountant', '{noop}admin123', 'Lead Accountant', 'ACCOUNTANT');

INSERT INTO devices (device_code, merchant_name, location, status)
VALUES
    ('POS-001', 'Asia Mall', 'Bishkek', 'ACTIVE'),
    ('POS-002', 'Dordoi Plaza', 'Bishkek', 'ACTIVE');

INSERT INTO bank_accounts (account_number, account_name, currency, account_type)
VALUES
    ('11800000000000000001', 'Transit KGS', 'KGS', 'TRANSIT'),
    ('11800000000000000002', 'Transit KZT', 'KZT', 'TRANSIT'),
    ('11800000000000000003', 'Transit USD', 'USD', 'TRANSIT'),
    ('11800000000000000004', 'Transit EUR', 'EUR', 'TRANSIT'),
    ('22010000000000000001', 'POS-001 KGS', 'KGS', 'MERCHANT'),
    ('22010000000000000002', 'POS-001 KZT', 'KZT', 'MERCHANT'),
    ('22010000000000000003', 'POS-001 USD', 'USD', 'MERCHANT'),
    ('22010000000000000004', 'POS-001 EUR', 'EUR', 'MERCHANT'),
    ('22010000000000000005', 'POS-002 KGS', 'KGS', 'MERCHANT'),
    ('22010000000000000006', 'POS-002 KZT', 'KZT', 'MERCHANT'),
    ('22010000000000000007', 'POS-002 USD', 'USD', 'MERCHANT'),
    ('22010000000000000008', 'POS-002 EUR', 'EUR', 'MERCHANT');

INSERT INTO device_bank_accounts (device_id, bank_account_id, currency, valid_from)
SELECT d.id, a.id, a.currency, DATE '2024-01-01'
FROM devices d
JOIN bank_accounts a ON
    (d.device_code = 'POS-001' AND a.account_name LIKE 'POS-001 %')
    OR
    (d.device_code = 'POS-002' AND a.account_name LIKE 'POS-002 %');

INSERT INTO currencies (curr_code, rate_date, rate_to_kgs, source)
VALUES
    ('KZT', CURRENT_DATE - INTERVAL '3 day', 0.191000, 'NBKR'),
    ('KZT', CURRENT_DATE - INTERVAL '2 day', 0.192000, 'NBKR'),
    ('KZT', CURRENT_DATE - INTERVAL '1 day', 0.193000, 'NBKR'),
    ('USD', CURRENT_DATE - INTERVAL '3 day', 89.400000, 'NBKR'),
    ('USD', CURRENT_DATE - INTERVAL '2 day', 89.500000, 'NBKR'),
    ('USD', CURRENT_DATE - INTERVAL '1 day', 89.700000, 'NBKR'),
    ('EUR', CURRENT_DATE - INTERVAL '3 day', 97.200000, 'NBKR'),
    ('EUR', CURRENT_DATE - INTERVAL '2 day', 97.500000, 'NBKR'),
    ('EUR', CURRENT_DATE - INTERVAL '1 day', 97.900000, 'NBKR');
``

**src\main\resources\db\migration\V3__seed_demo_activity.sql**

``sql
INSERT INTO app_user (login, password_hash, full_name, role)
VALUES
    ('admin2', '{noop}admin123', 'Operations Admin', 'ADMIN'),
    ('accountant2', '{noop}admin123', 'Shift Accountant', 'ACCOUNTANT')
ON CONFLICT (login) DO NOTHING;

INSERT INTO devices (device_code, merchant_name, location, status)
VALUES
    ('POS-003', 'Bishkek Park', 'Bishkek', 'ACTIVE')
ON CONFLICT (device_code) DO NOTHING;

INSERT INTO bank_accounts (account_number, account_name, currency, account_type)
VALUES
    ('22010000000000000009', 'POS-003 KGS', 'KGS', 'MERCHANT'),
    ('22010000000000000010', 'POS-003 KZT', 'KZT', 'MERCHANT'),
    ('22010000000000000011', 'POS-003 USD', 'USD', 'MERCHANT'),
    ('22010000000000000012', 'POS-003 EUR', 'EUR', 'MERCHANT')
ON CONFLICT (account_number) DO NOTHING;

INSERT INTO device_bank_accounts (device_id, bank_account_id, currency, valid_from)
SELECT d.id, a.id, a.currency, DATE '2024-01-01'
FROM devices d
JOIN bank_accounts a ON d.device_code = 'POS-003' AND a.account_name LIKE 'POS-003 %'
WHERE NOT EXISTS (
    SELECT 1
    FROM device_bank_accounts m
    WHERE m.device_id = d.id
      AND m.bank_account_id = a.id
      AND m.valid_from = DATE '2024-01-01'
);

INSERT INTO currencies (curr_code, rate_date, rate_to_kgs, source)
VALUES
    ('KZT', CURRENT_DATE, 0.194000, 'NBKR'),
    ('USD', CURRENT_DATE, 89.900000, 'NBKR'),
    ('EUR', CURRENT_DATE, 98.400000, 'NBKR'),
    ('KZT', CURRENT_DATE - INTERVAL '7 day', 0.190000, 'NBKR'),
    ('USD', CURRENT_DATE - INTERVAL '7 day', 89.200000, 'NBKR'),
    ('EUR', CURRENT_DATE - INTERVAL '7 day', 97.100000, 'NBKR')
ON CONFLICT (curr_code, rate_date) DO NOTHING;

INSERT INTO registries (mpc_registry_id, registry_date, received_at, total_records, status, processed_at, error_details)
VALUES
    ('MPC-DEMO-001', CURRENT_DATE - INTERVAL '2 day', ((CURRENT_DATE - INTERVAL '2 day')::date + TIME '18:05') AT TIME ZONE 'Asia/Bishkek', 3, 'DONE', ((CURRENT_DATE - INTERVAL '2 day')::date + TIME '18:12') AT TIME ZONE 'Asia/Bishkek', NULL),
    ('MPC-DEMO-002', CURRENT_DATE, (CURRENT_DATE + TIME '15:20') AT TIME ZONE 'Asia/Bishkek', 4, 'DONE', (CURRENT_DATE + TIME '15:28') AT TIME ZONE 'Asia/Bishkek', NULL)
ON CONFLICT (mpc_registry_id) DO NOTHING;

INSERT INTO transactions (id, registry_id, device_code, oper_date_time, curr, amnt, amnt_kgs, card_number_masked, external_transaction_id, status, error_code, error_details, created_at)
SELECT gen_random_uuid(), r.id, 'POS-001',
       ((CURRENT_DATE - INTERVAL '2 day')::date + TIME '10:15') AT TIME ZONE 'Asia/Bishkek',
       'KGS', 2500.00, 2500.00, '440563******7890', 'TX-DEMO-1001', 'COMPLETED', NULL, NULL,
       ((CURRENT_DATE - INTERVAL '2 day')::date + TIME '18:06') AT TIME ZONE 'Asia/Bishkek'
FROM registries r
WHERE r.mpc_registry_id = 'MPC-DEMO-001'
  AND NOT EXISTS (SELECT 1 FROM transactions t WHERE t.external_transaction_id = 'TX-DEMO-1001');

INSERT INTO transactions (id, registry_id, device_code, oper_date_time, curr, amnt, amnt_kgs, card_number_masked, external_transaction_id, status, error_code, error_details, created_at)
SELECT gen_random_uuid(), r.id, 'POS-002',
       ((CURRENT_DATE - INTERVAL '2 day')::date + TIME '12:00') AT TIME ZONE 'Asia/Bishkek',
       'USD', 45.20, 4063.48, '440563******3210', 'TX-DEMO-1002', 'COMPLETED', NULL, NULL,
       ((CURRENT_DATE - INTERVAL '2 day')::date + TIME '18:06') AT TIME ZONE 'Asia/Bishkek'
FROM registries r
WHERE r.mpc_registry_id = 'MPC-DEMO-001'
  AND NOT EXISTS (SELECT 1 FROM transactions t WHERE t.external_transaction_id = 'TX-DEMO-1002');

INSERT INTO transactions (id, registry_id, device_code, oper_date_time, curr, amnt, amnt_kgs, card_number_masked, external_transaction_id, status, error_code, error_details, created_at)
SELECT gen_random_uuid(), r.id, 'POS-003',
       ((CURRENT_DATE - INTERVAL '2 day')::date + TIME '14:30') AT TIME ZONE 'Asia/Bishkek',
       'EUR', 28.75, 2804.00, '516936******8888', 'TX-DEMO-1003', 'COMPLETED', NULL, NULL,
       ((CURRENT_DATE - INTERVAL '2 day')::date + TIME '18:07') AT TIME ZONE 'Asia/Bishkek'
FROM registries r
WHERE r.mpc_registry_id = 'MPC-DEMO-001'
  AND NOT EXISTS (SELECT 1 FROM transactions t WHERE t.external_transaction_id = 'TX-DEMO-1003');

INSERT INTO transactions (id, registry_id, device_code, oper_date_time, curr, amnt, amnt_kgs, card_number_masked, external_transaction_id, status, error_code, error_details, created_at)
SELECT gen_random_uuid(), r.id, 'POS-001',
       (CURRENT_DATE + TIME '09:40') AT TIME ZONE 'Asia/Bishkek',
       'KZT', 16000.00, 3104.00, '520312******4444', 'TX-DEMO-2001', 'COMPLETED', NULL, NULL,
       (CURRENT_DATE + TIME '15:21') AT TIME ZONE 'Asia/Bishkek'
FROM registries r
WHERE r.mpc_registry_id = 'MPC-DEMO-002'
  AND NOT EXISTS (SELECT 1 FROM transactions t WHERE t.external_transaction_id = 'TX-DEMO-2001');

INSERT INTO transactions (id, registry_id, device_code, oper_date_time, curr, amnt, amnt_kgs, card_number_masked, external_transaction_id, status, error_code, error_details, created_at)
SELECT gen_random_uuid(), r.id, 'POS-002',
       (CURRENT_DATE + TIME '11:15') AT TIME ZONE 'Asia/Bishkek',
       'KGS', 4800.00, 4800.00, '440563******5555', 'TX-DEMO-2002', 'COMPLETED', NULL, NULL,
       (CURRENT_DATE + TIME '15:22') AT TIME ZONE 'Asia/Bishkek'
FROM registries r
WHERE r.mpc_registry_id = 'MPC-DEMO-002'
  AND NOT EXISTS (SELECT 1 FROM transactions t WHERE t.external_transaction_id = 'TX-DEMO-2002');

INSERT INTO transactions (id, registry_id, device_code, oper_date_time, curr, amnt, amnt_kgs, card_number_masked, external_transaction_id, status, error_code, error_details, created_at)
SELECT gen_random_uuid(), r.id, 'POS-003',
       (CURRENT_DATE + TIME '13:05') AT TIME ZONE 'Asia/Bishkek',
       'USD', 38.50, 3461.15, '516936******6666', 'TX-DEMO-2003', 'COMPLETED', NULL, NULL,
       (CURRENT_DATE + TIME '15:23') AT TIME ZONE 'Asia/Bishkek'
FROM registries r
WHERE r.mpc_registry_id = 'MPC-DEMO-002'
  AND NOT EXISTS (SELECT 1 FROM transactions t WHERE t.external_transaction_id = 'TX-DEMO-2003');

INSERT INTO transactions (id, registry_id, device_code, oper_date_time, curr, amnt, amnt_kgs, card_number_masked, external_transaction_id, status, error_code, error_details, created_at)
SELECT gen_random_uuid(), r.id, 'POS-003',
       (CURRENT_DATE + TIME '14:10') AT TIME ZONE 'Asia/Bishkek',
       'EUR', 24.80, NULL, '520312******7777', 'TX-DEMO-2004', 'FAILED', 'ACCOUNT_CHECK', 'Manual test failure entry',
       (CURRENT_DATE + TIME '15:24') AT TIME ZONE 'Asia/Bishkek'
FROM registries r
WHERE r.mpc_registry_id = 'MPC-DEMO-002'
  AND NOT EXISTS (SELECT 1 FROM transactions t WHERE t.external_transaction_id = 'TX-DEMO-2004');

INSERT INTO postings (id, registry_id, device_code, currency, debit_account_id, credit_account_id, total_amount, total_amount_kgs, tx_count, status, external_reference, created_at, processed_at)
SELECT gen_random_uuid(), r.id, 'POS-001', 'KGS', d.id, c.id, 2500.00, 2500.00, 1, 'SENT', 'DEMO-BP-1001',
       ((CURRENT_DATE - INTERVAL '2 day')::date + TIME '18:09') AT TIME ZONE 'Asia/Bishkek',
       ((CURRENT_DATE - INTERVAL '2 day')::date + TIME '18:10') AT TIME ZONE 'Asia/Bishkek'
FROM registries r
JOIN bank_accounts d ON d.account_number = '11800000000000000001'
JOIN bank_accounts c ON c.account_number = '22010000000000000001'
WHERE r.mpc_registry_id = 'MPC-DEMO-001'
  AND NOT EXISTS (SELECT 1 FROM postings p WHERE p.external_reference = 'DEMO-BP-1001');

INSERT INTO postings (id, registry_id, device_code, currency, debit_account_id, credit_account_id, total_amount, total_amount_kgs, tx_count, status, external_reference, created_at, processed_at)
SELECT gen_random_uuid(), r.id, 'POS-002', 'USD', d.id, c.id, 45.20, 4063.48, 1, 'SENT', 'DEMO-BP-1002',
       ((CURRENT_DATE - INTERVAL '2 day')::date + TIME '18:09') AT TIME ZONE 'Asia/Bishkek',
       ((CURRENT_DATE - INTERVAL '2 day')::date + TIME '18:10') AT TIME ZONE 'Asia/Bishkek'
FROM registries r
JOIN bank_accounts d ON d.account_number = '11800000000000000003'
JOIN bank_accounts c ON c.account_number = '22010000000000000007'
WHERE r.mpc_registry_id = 'MPC-DEMO-001'
  AND NOT EXISTS (SELECT 1 FROM postings p WHERE p.external_reference = 'DEMO-BP-1002');

INSERT INTO postings (id, registry_id, device_code, currency, debit_account_id, credit_account_id, total_amount, total_amount_kgs, tx_count, status, external_reference, created_at, processed_at)
SELECT gen_random_uuid(), r.id, 'POS-003', 'EUR', d.id, c.id, 28.75, 2804.00, 1, 'SENT', 'DEMO-BP-1003',
       ((CURRENT_DATE - INTERVAL '2 day')::date + TIME '18:10') AT TIME ZONE 'Asia/Bishkek',
       ((CURRENT_DATE - INTERVAL '2 day')::date + TIME '18:11') AT TIME ZONE 'Asia/Bishkek'
FROM registries r
JOIN bank_accounts d ON d.account_number = '11800000000000000004'
JOIN bank_accounts c ON c.account_number = '22010000000000000012'
WHERE r.mpc_registry_id = 'MPC-DEMO-001'
  AND NOT EXISTS (SELECT 1 FROM postings p WHERE p.external_reference = 'DEMO-BP-1003');

INSERT INTO postings (id, registry_id, device_code, currency, debit_account_id, credit_account_id, total_amount, total_amount_kgs, tx_count, status, external_reference, created_at, processed_at)
SELECT gen_random_uuid(), r.id, 'POS-001', 'KZT', d.id, c.id, 16000.00, 3104.00, 1, 'SENT', 'DEMO-BP-2001',
       (CURRENT_DATE + TIME '15:25') AT TIME ZONE 'Asia/Bishkek',
       (CURRENT_DATE + TIME '15:26') AT TIME ZONE 'Asia/Bishkek'
FROM registries r
JOIN bank_accounts d ON d.account_number = '11800000000000000002'
JOIN bank_accounts c ON c.account_number = '22010000000000000002'
WHERE r.mpc_registry_id = 'MPC-DEMO-002'
  AND NOT EXISTS (SELECT 1 FROM postings p WHERE p.external_reference = 'DEMO-BP-2001');

INSERT INTO postings (id, registry_id, device_code, currency, debit_account_id, credit_account_id, total_amount, total_amount_kgs, tx_count, status, external_reference, created_at, processed_at)
SELECT gen_random_uuid(), r.id, 'POS-002', 'KGS', d.id, c.id, 4800.00, 4800.00, 1, 'SENT', 'DEMO-BP-2002',
       (CURRENT_DATE + TIME '15:25') AT TIME ZONE 'Asia/Bishkek',
       (CURRENT_DATE + TIME '15:26') AT TIME ZONE 'Asia/Bishkek'
FROM registries r
JOIN bank_accounts d ON d.account_number = '11800000000000000001'
JOIN bank_accounts c ON c.account_number = '22010000000000000005'
WHERE r.mpc_registry_id = 'MPC-DEMO-002'
  AND NOT EXISTS (SELECT 1 FROM postings p WHERE p.external_reference = 'DEMO-BP-2002');

INSERT INTO postings (id, registry_id, device_code, currency, debit_account_id, credit_account_id, total_amount, total_amount_kgs, tx_count, status, external_reference, created_at, processed_at)
SELECT gen_random_uuid(), r.id, 'POS-003', 'USD', d.id, c.id, 38.50, 3461.15, 1, 'SENT', 'DEMO-BP-2003',
       (CURRENT_DATE + TIME '15:26') AT TIME ZONE 'Asia/Bishkek',
       (CURRENT_DATE + TIME '15:27') AT TIME ZONE 'Asia/Bishkek'
FROM registries r
JOIN bank_accounts d ON d.account_number = '11800000000000000003'
JOIN bank_accounts c ON c.account_number = '22010000000000000011'
WHERE r.mpc_registry_id = 'MPC-DEMO-002'
  AND NOT EXISTS (SELECT 1 FROM postings p WHERE p.external_reference = 'DEMO-BP-2003');

INSERT INTO audit_log (event_time, event_type, user_login, entity_type, entity_id, description, ip_address, result)
SELECT (CURRENT_DATE + TIME '15:20') AT TIME ZONE 'Asia/Bishkek', 'LOGIN', 'admin', 'AppUser', 'admin', 'Administrator logged in to demo environment', '127.0.0.1', 'SUCCESS'
WHERE NOT EXISTS (
    SELECT 1 FROM audit_log a
    WHERE a.event_type = 'LOGIN'
      AND a.user_login = 'admin'
      AND a.description = 'Administrator logged in to demo environment'
);

INSERT INTO audit_log (event_time, event_type, user_login, entity_type, entity_id, description, ip_address, result)
SELECT (CURRENT_DATE + TIME '15:21') AT TIME ZONE 'Asia/Bishkek', 'REGISTRY_RECEIVED', 'accountant', 'Registry', 'MPC-DEMO-002', 'Demo registry imported for UI verification', '127.0.0.1', 'SUCCESS'
WHERE NOT EXISTS (
    SELECT 1 FROM audit_log a
    WHERE a.event_type = 'REGISTRY_RECEIVED'
      AND a.entity_id = 'MPC-DEMO-002'
      AND a.description = 'Demo registry imported for UI verification'
);

INSERT INTO audit_log (event_time, event_type, user_login, entity_type, entity_id, description, ip_address, result)
SELECT (CURRENT_DATE + TIME '15:27') AT TIME ZONE 'Asia/Bishkek', 'POSTING_CREATED', 'system', 'Posting', 'DEMO-BP-2003', 'Demo posting created for POS-003/USD', '127.0.0.1', 'SUCCESS'
WHERE NOT EXISTS (
    SELECT 1 FROM audit_log a
    WHERE a.event_type = 'POSTING_CREATED'
      AND a.entity_id = 'DEMO-BP-2003'
      AND a.description = 'Demo posting created for POS-003/USD'
);

INSERT INTO audit_log (event_time, event_type, user_login, entity_type, entity_id, description, ip_address, result)
SELECT (CURRENT_DATE + TIME '15:28') AT TIME ZONE 'Asia/Bishkek', 'ERROR', 'system', 'Transaction', 'TX-DEMO-2004', 'Demo failed transaction for validation of error views', '127.0.0.1', 'WARNING'
WHERE NOT EXISTS (
    SELECT 1 FROM audit_log a
    WHERE a.event_type = 'ERROR'
      AND a.entity_id = 'TX-DEMO-2004'
      AND a.description = 'Demo failed transaction for validation of error views'
);
``

**src\main\resources\static\assets\app.js**

``javascript
const state = {
    token: localStorage.getItem("autotransact.token") || "",
    role: localStorage.getItem("autotransact.role") || "",
    fullName: localStorage.getItem("autotransact.fullName") || ""
};

const page = document.body.dataset.page || "login";
const isLoginPage = page === "login";

const sampleRegistry = {
    mpcRegistryId: "MPC-2026-04-03-DEMO-WEB",
    registryDate: "2026-04-03",
    transactions: [
        { externalTransactionId: "TX-WEB-1001", deviceCode: "POS-001", operDateTime: "2026-04-03T10:10:00+06:00", curr: "KGS", amnt: 3200.00, cardNumber: "4405631234567890" },
        { externalTransactionId: "TX-WEB-1002", deviceCode: "POS-002", operDateTime: "2026-04-03T12:40:00+06:00", curr: "USD", amnt: 38.50, cardNumber: "5169361234568888" },
        { externalTransactionId: "TX-WEB-1003", deviceCode: "POS-003", operDateTime: "2026-04-03T14:00:00+06:00", curr: "EUR", amnt: 24.80, cardNumber: "5203123412341234" }
    ]
};

const els = {
    toast: document.getElementById("toast"),
    loginForm: document.getElementById("loginForm"),
    logoutBtn: document.getElementById("logoutBtn"),
    sessionRole: document.getElementById("sessionRole"),
    sessionName: document.getElementById("sessionName"),
    todayTransactions: document.getElementById("todayTransactions"),
    failedTransactions: document.getElementById("failedTransactions"),
    lastRegistry: document.getElementById("lastRegistry"),
    currencyCards: document.getElementById("currencyCards"),
    fetchDate: document.getElementById("fetchDate"),
    registryJson: document.getElementById("registryJson"),
    registriesTable: document.getElementById("registriesTable"),
    transactionsTable: document.getElementById("transactionsTable"),
    postingsTable: document.getElementById("postingsTable"),
    reportDate: document.getElementById("reportDate"),
    reportFrom: document.getElementById("reportFrom"),
    reportTo: document.getElementById("reportTo"),
    reportSummary: document.getElementById("reportSummary"),
    devicesTable: document.getElementById("devicesTable"),
    accountsTable: document.getElementById("accountsTable"),
    auditTable: document.getElementById("auditTable"),
    accountsPanel: document.getElementById("accountsPanel"),
    auditPanel: document.getElementById("auditPanel")
};

function showToast(message, isError = false) {
    if (!els.toast) {
        return;
    }
    els.toast.textContent = message;
    els.toast.style.background = isError ? "#7e2632" : "#0f2a45";
    els.toast.classList.remove("hidden");
    clearTimeout(showToast.timer);
    showToast.timer = setTimeout(() => els.toast.classList.add("hidden"), 3500);
}

function setSession(token, role, fullName) {
    state.token = token;
    state.role = role;
    state.fullName = fullName;
    localStorage.setItem("autotransact.token", token);
    localStorage.setItem("autotransact.role", role);
    localStorage.setItem("autotransact.fullName", fullName);
}

function clearSession() {
    state.token = "";
    state.role = "";
    state.fullName = "";
    localStorage.removeItem("autotransact.token");
    localStorage.removeItem("autotransact.role");
    localStorage.removeItem("autotransact.fullName");
}

function renderUser() {
    if (els.sessionRole) {
        els.sessionRole.textContent = state.role || "ROLE";
    }
    if (els.sessionName) {
        els.sessionName.textContent = state.fullName || "Пользователь";
    }
    if (els.accountsPanel) {
        els.accountsPanel.classList.toggle("hidden", state.role !== "ADMIN");
    }
    if (els.auditPanel) {
        els.auditPanel.classList.toggle("hidden", state.role !== "ADMIN");
    }
}

function redirectToLogin() {
    if (!isLoginPage) {
        window.location.replace("/login.html");
    }
}

function redirectToDashboard() {
    if (isLoginPage) {
        window.location.replace("/dashboard.html");
    }
}

function requireAuth() {
    if (!state.token) {
        redirectToLogin();
        return false;
    }
    return true;
}

function statusTag(value) {
    const normalized = (value || "").toUpperCase();
    const cls = normalized.includes("FAIL") || normalized.includes("ERROR")
        ? "danger"
        : normalized.includes("PENDING") || normalized.includes("PROCESS")
            ? "warning"
            : "success";
    return `<span class="tag ${cls}">${value ?? "-"}</span>`;
}

function fmt(value) {
    return value === null || value === undefined || value === "" ? "-" : value;
}

function renderEmptyState(target, colSpan, message) {
    if (!target) {
        return;
    }
    target.innerHTML = `<tr><td colspan="${colSpan}">${message}</td></tr>`;
}

async function api(path, options = {}) {
    const headers = { ...(options.headers || {}) };
    if (state.token) {
        headers.Authorization = `Bearer ${state.token}`;
    }
    const response = await fetch(path, { ...options, headers });

    if (response.status === 401 || response.status === 403) {
        clearSession();
        redirectToLogin();
        throw new Error("Доступ запрещён. Выполните вход заново.");
    }

    if (!response.ok) {
        let message = `HTTP ${response.status}`;
        try {
            const body = await response.json();
            message = body.error || body.message || message;
        } catch (_) {
            // ignore
        }
        throw new Error(message);
    }

    const contentType = response.headers.get("content-type") || "";
    if (contentType.includes("application/json")) {
        return response.json();
    }
    return response.blob();
}

async function login(event) {
    event.preventDefault();
    try {
        const payload = {
            login: document.getElementById("login").value.trim(),
            password: document.getElementById("password").value
        };
        const result = await api("/api/v1/auth/login", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(payload)
        });
        setSession(result.token, result.role, result.fullName);
        showToast("Вход выполнен");
        setTimeout(() => redirectToDashboard(), 250);
    } catch (error) {
        showToast(error.message, true);
    }
}

async function loadDashboard() {
    if (!els.todayTransactions) {
        return;
    }
    const data = await api("/api/v1/dashboard/overview");
    els.todayTransactions.textContent = data.todayTransactions ?? 0;
    els.failedTransactions.textContent = data.failedTransactions ?? 0;
    els.lastRegistry.textContent = data.lastRegistry
        ? `${data.lastRegistry.mpcRegistryId} · ${data.lastRegistry.status}`
        : "-";

    const cards = Object.entries(data.sumsByCurrency || {});
    els.currencyCards.innerHTML = cards.length
        ? cards.map(([currency, amount]) => `
            <article class="currency-card">
                <span>Валюта</span>
                <strong>${currency}</strong>
                <span>Сумма</span>
                <strong>${amount}</strong>
            </article>
        `).join("")
        : `<article class="currency-card"><span>Нет данных</span><strong>-</strong></article>`;
}

async function loadRegistries() {
    if (!els.registriesTable) {
        return;
    }
    const data = await api("/api/v1/registries");
    if (!data.length) {
        renderEmptyState(els.registriesTable, 6, "Реестры пока не загружались.");
        return;
    }
    els.registriesTable.innerHTML = data.map((item) => `
        <tr>
            <td>${item.mpcRegistryId}</td>
            <td>${item.registryDate}</td>
            <td>${statusTag(item.status)}</td>
            <td>${item.totalRecords}</td>
            <td>${fmt(item.receivedAt)}</td>
            <td>${fmt(item.processedAt)}</td>
        </tr>
    `).join("");
}

async function loadTransactions() {
    if (!els.transactionsTable) {
        return;
    }
    const params = new URLSearchParams();
    const deviceCode = document.getElementById("filterDeviceCode").value.trim();
    const currency = document.getElementById("filterCurrency").value;
    const status = document.getElementById("filterStatus").value;
    if (deviceCode) params.set("deviceCode", deviceCode);
    if (currency) params.set("currency", currency);
    if (status) params.set("status", status);
    const query = params.toString();

    const data = await api(`/api/v1/transactions${query ? `?${query}` : ""}`);
    if (!data.length) {
        renderEmptyState(els.transactionsTable, 8, "По текущему фильтру транзакции не найдены.");
        return;
    }
    els.transactionsTable.innerHTML = data.map((item) => `
        <tr>
            <td>${item.id}</td>
            <td>${item.deviceCode}</td>
            <td>${item.operDateTime}</td>
            <td>${item.currency}</td>
            <td>${item.amount}</td>
            <td>${fmt(item.amountKgs)}</td>
            <td>${item.cardNumberMasked}</td>
            <td>${statusTag(item.status)}</td>
        </tr>
    `).join("");
}

async function loadPostings() {
    if (!els.postingsTable) {
        return;
    }
    const data = await api("/api/v1/postings");
    if (!data.length) {
        renderEmptyState(els.postingsTable, 8, "Проводки ещё не сформированы.");
        return;
    }
    els.postingsTable.innerHTML = data.map((item) => `
        <tr>
            <td>${item.id}</td>
            <td>${item.deviceCode}</td>
            <td>${item.currency}</td>
            <td>${item.totalAmount}</td>
            <td>${item.totalAmountKgs}</td>
            <td>${item.txCount}</td>
            <td>${statusTag(item.status)}</td>
            <td>${fmt(item.externalReference)}</td>
        </tr>
    `).join("");
}

async function buildReport(download = null) {
    if (!els.reportSummary) {
        return;
    }

    const params = new URLSearchParams({ type: document.getElementById("reportType").value });
    if (els.reportDate.value) {
        params.set("date", els.reportDate.value);
    }
    if (els.reportFrom.value) {
        params.set("from", els.reportFrom.value);
    }
    if (els.reportTo.value) {
        params.set("to", els.reportTo.value);
    }

    if (download) {
        const blob = await api(`/api/v1/reports/export/${download}?${params.toString()}`);
        const url = URL.createObjectURL(blob);
        const link = document.createElement("a");
        link.href = url;
        link.download = `autotransact-report.${download}`;
        link.click();
        URL.revokeObjectURL(url);
        return;
    }

    const report = await api(`/api/v1/reports/summary?${params.toString()}`);
    const currencies = report.currencies.length
        ? report.currencies.map((item) => `
            <tr>
                <td>${item.currency}</td>
                <td>${item.transactionCount}</td>
                <td>${item.totalAmount}</td>
                <td>${item.rateToKgs}</td>
                <td>${item.totalAmountKgs}</td>
            </tr>
        `).join("")
        : `<tr><td colspan="5">Нет данных по валютам.</td></tr>`;

    const devices = report.devices.length
        ? report.devices.map((item) => `
            <tr>
                <td>${item.deviceCode}</td>
                <td>${item.currency}</td>
                <td>${item.totalAmount}</td>
                <td>${item.totalAmountKgs}</td>
            </tr>
        `).join("")
        : `<tr><td colspan="4">Нет данных по устройствам.</td></tr>`;

    els.reportSummary.innerHTML = `
        <div class="report-block">
            <strong>Период:</strong> ${report.dateFrom} - ${report.dateTo}<br>
            <strong>Сформировал:</strong> ${report.generatedBy}<br>
            <strong>Итоговая сумма в KGS:</strong> ${report.grandTotalKgs}
        </div>
        <div class="report-block table-wrap">
            <table>
                <thead>
                <tr>
                    <th>Валюта</th>
                    <th>Транзакции</th>
                    <th>Сумма</th>
                    <th>Курс</th>
                    <th>KGS</th>
                </tr>
                </thead>
                <tbody>${currencies}</tbody>
            </table>
        </div>
        <div class="report-block table-wrap">
            <table>
                <thead>
                <tr>
                    <th>Устройство</th>
                    <th>Валюта</th>
                    <th>Сумма</th>
                    <th>KGS</th>
                </tr>
                </thead>
                <tbody>${devices}</tbody>
            </table>
        </div>
    `;
}

async function loadDevices() {
    if (!els.devicesTable) {
        return;
    }
    const data = await api("/api/v1/reference/devices");
    if (!data.length) {
        renderEmptyState(els.devicesTable, 4, "Справочник устройств пуст.");
        return;
    }
    els.devicesTable.innerHTML = data.map((item) => `
        <tr>
            <td>${item.deviceCode}</td>
            <td>${item.merchantName}</td>
            <td>${fmt(item.location)}</td>
            <td>${statusTag(item.status)}</td>
        </tr>
    `).join("");
}

async function loadAccounts() {
    if (!els.accountsTable) {
        return;
    }
    if (state.role !== "ADMIN") {
        renderEmptyState(els.accountsTable, 5, "Банковские счета доступны только администратору.");
        return;
    }
    const data = await api("/api/v1/reference/accounts");
    if (!data.length) {
        renderEmptyState(els.accountsTable, 5, "Счета не найдены.");
        return;
    }
    els.accountsTable.innerHTML = data.map((item) => `
        <tr>
            <td>${item.accountNumber}</td>
            <td>${item.accountName}</td>
            <td>${item.currency}</td>
            <td>${item.accountType}</td>
            <td>${item.active ? "Да" : "Нет"}</td>
        </tr>
    `).join("");
}

async function loadAudit() {
    if (!els.auditTable) {
        return;
    }
    if (state.role !== "ADMIN") {
        renderEmptyState(els.auditTable, 5, "Журнал аудита доступен только администратору.");
        return;
    }
    const data = await api("/api/v1/audit");
    if (!data.length) {
        renderEmptyState(els.auditTable, 5, "Журнал аудита пуст.");
        return;
    }
    els.auditTable.innerHTML = data.map((item) => `
        <tr>
            <td>${item.eventTime}</td>
            <td>${item.eventType}</td>
            <td>${fmt(item.entityType)} ${fmt(item.entityId)}</td>
            <td>${item.description}</td>
            <td>${statusTag(item.result)}</td>
        </tr>
    `).join("");
}

async function importRegistryFromEditor() {
    const body = JSON.parse(els.registryJson.value);
    await api("/api/v1/registries/import", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(body)
    });
}

function bindCommonEvents() {
    if (els.logoutBtn) {
        els.logoutBtn.addEventListener("click", () => {
            clearSession();
            redirectToLogin();
        });
    }
}

function bindPageEvents() {
    if (page === "dashboard") {
        document.getElementById("refreshDashboardBtn")?.addEventListener("click", async () => {
            try {
                await loadDashboard();
                showToast("Сводка обновлена");
            } catch (error) {
                showToast(error.message, true);
            }
        });
    }

    if (page === "registries") {
        document.getElementById("loadSampleBtn")?.addEventListener("click", () => {
            els.registryJson.value = JSON.stringify(sampleRegistry, null, 2);
        });
        document.getElementById("fetchRegistryBtn")?.addEventListener("click", async () => {
            try {
                if (!els.fetchDate.value) {
                    throw new Error("Укажите дату реестра.");
                }
                await api(`/api/v1/registries/fetch?date=${els.fetchDate.value}`, { method: "POST" });
                showToast("Реестр получен и обработан");
                await loadRegistries();
            } catch (error) {
                showToast(error.message, true);
            }
        });
        document.getElementById("importRegistryBtn")?.addEventListener("click", async () => {
            try {
                await importRegistryFromEditor();
                showToast("Реестр импортирован");
                await loadRegistries();
            } catch (error) {
                showToast(error.message, true);
            }
        });
        document.getElementById("refreshRegistriesBtn")?.addEventListener("click", async () => {
            try {
                await loadRegistries();
                showToast("Список реестров обновлён");
            } catch (error) {
                showToast(error.message, true);
            }
        });
    }

    if (page === "operations") {
        document.getElementById("loadTransactionsBtn")?.addEventListener("click", async () => {
            try {
                await loadTransactions();
            } catch (error) {
                showToast(error.message, true);
            }
        });
        document.getElementById("loadPostingsBtn")?.addEventListener("click", async () => {
            try {
                await loadPostings();
            } catch (error) {
                showToast(error.message, true);
            }
        });
    }

    if (page === "reports") {
        document.getElementById("buildReportBtn")?.addEventListener("click", async () => {
            try {
                await buildReport();
                showToast("Отчёт сформирован");
            } catch (error) {
                showToast(error.message, true);
            }
        });
        document.getElementById("downloadCsvBtn")?.addEventListener("click", async () => {
            try {
                await buildReport("csv");
                showToast("CSV выгружен");
            } catch (error) {
                showToast(error.message, true);
            }
        });
        document.getElementById("downloadPdfBtn")?.addEventListener("click", async () => {
            try {
                await buildReport("pdf");
                showToast("PDF выгружен");
            } catch (error) {
                showToast(error.message, true);
            }
        });
    }

    if (page === "reference") {
        document.getElementById("loadDevicesBtn")?.addEventListener("click", async () => {
            try {
                await loadDevices();
            } catch (error) {
                showToast(error.message, true);
            }
        });
        document.getElementById("loadAccountsBtn")?.addEventListener("click", async () => {
            try {
                await loadAccounts();
            } catch (error) {
                showToast(error.message, true);
            }
        });
        document.getElementById("loadAuditBtn")?.addEventListener("click", async () => {
            try {
                await loadAudit();
            } catch (error) {
                showToast(error.message, true);
            }
        });
    }
}

async function bootPage() {
    if (isLoginPage) {
        if (state.token) {
            redirectToDashboard();
            return;
        }
        els.loginForm?.addEventListener("submit", login);
        return;
    }

    if (!requireAuth()) {
        return;
    }

    renderUser();
    bindCommonEvents();
    bindPageEvents();

    if (els.fetchDate) {
        els.fetchDate.value = new Date().toISOString().slice(0, 10);
    }
    if (els.reportDate) {
        els.reportDate.value = new Date().toISOString().slice(0, 10);
    }
    if (els.reportFrom) {
        els.reportFrom.value = new Date(Date.now() - 7 * 86400000).toISOString().slice(0, 10);
    }
    if (els.reportTo) {
        els.reportTo.value = new Date().toISOString().slice(0, 10);
    }
    if (els.registryJson) {
        els.registryJson.value = JSON.stringify(sampleRegistry, null, 2);
    }

    try {
        if (page === "dashboard") {
            await loadDashboard();
        }
        if (page === "registries") {
            await loadRegistries();
        }
        if (page === "operations") {
            await Promise.all([loadTransactions(), loadPostings()]);
        }
        if (page === "reports") {
            await buildReport();
        }
        if (page === "reference") {
            await Promise.all([loadDevices(), loadAccounts(), loadAudit()]);
        }
    } catch (error) {
        showToast(error.message, true);
    }
}

bootPage();
``

**src\main\resources\static\assets\styles.css**

``css
:root {
    --bg: #f4f6f9;
    --surface: #ffffff;
    --surface-soft: #f7f9fc;
    --surface-strong: #0f2a45;
    --text: #16304c;
    --muted: #70839a;
    --line: #dbe4ee;
    --brand: #0c6bdc;
    --brand-strong: #084899;
    --success: #179463;
    --warning: #b57d08;
    --danger: #c74646;
    --shadow: 0 22px 50px rgba(18, 48, 76, 0.09);
    --radius-xl: 28px;
    --radius-lg: 22px;
    --radius-md: 16px;
}

* {
    box-sizing: border-box;
}

html,
body {
    margin: 0;
    min-height: 100%;
}

body {
    font-family: "Segoe UI", Tahoma, sans-serif;
    color: var(--text);
    background:
        radial-gradient(circle at top left, rgba(12, 107, 220, 0.12), transparent 24%),
        linear-gradient(180deg, #f9fbfe 0%, var(--bg) 100%);
}

button,
input,
select,
textarea {
    font: inherit;
}

a {
    color: inherit;
    text-decoration: none;
}

.hidden {
    display: none !important;
}

.app-shell {
    min-height: 100vh;
}

.auth-view {
    min-height: 100vh;
    display: grid;
    grid-template-columns: 1.15fr 0.85fr;
    gap: 32px;
    align-items: stretch;
    padding: 36px;
}

.auth-hero,
.auth-card,
.panel,
.stat-card,
.security-note,
.quick-action,
.user-chip,
.currency-card {
    background: var(--surface);
    border: 1px solid var(--line);
    box-shadow: var(--shadow);
}

.auth-hero {
    border-radius: 36px;
    padding: 48px;
    background:
        linear-gradient(145deg, rgba(12, 107, 220, 0.08), rgba(8, 72, 153, 0.02)),
        var(--surface);
    display: flex;
    flex-direction: column;
    justify-content: center;
}

.kicker {
    margin: 0 0 10px;
    font-size: 0.78rem;
    text-transform: uppercase;
    letter-spacing: 0.16em;
    color: var(--brand);
    font-weight: 700;
}

.auth-hero h1 {
    margin: 0;
    font-size: clamp(2rem, 4vw, 3.8rem);
    line-height: 1.05;
    max-width: 12ch;
}

.auth-copy {
    margin: 18px 0 0;
    max-width: 58ch;
    color: var(--muted);
    font-size: 1.05rem;
    line-height: 1.7;
}

.auth-highlights {
    margin-top: 34px;
    display: grid;
    gap: 14px;
}

.auth-highlights article {
    padding: 18px 20px;
    border-radius: 18px;
    background: rgba(12, 107, 220, 0.04);
    border: 1px solid rgba(12, 107, 220, 0.08);
    display: grid;
    gap: 6px;
}

.auth-highlights strong {
    font-size: 1rem;
}

.auth-highlights span {
    color: var(--muted);
}

.auth-card {
    border-radius: 36px;
    padding: 32px;
    display: flex;
    flex-direction: column;
    justify-content: center;
    align-self: center;
    min-height: 620px;
}

.auth-card-head h2 {
    margin: 0;
    font-size: 2rem;
}

.auth-card-head p {
    margin: 10px 0 0;
    color: var(--muted);
}

.auth-form {
    margin-top: 28px;
    display: grid;
    gap: 16px;
}

label {
    display: grid;
    gap: 8px;
}

label span {
    font-size: 0.92rem;
    color: var(--muted);
}

input,
select,
textarea {
    width: 100%;
    border: 1px solid var(--line);
    border-radius: 14px;
    padding: 13px 14px;
    background: #fff;
    color: var(--text);
}

input:focus,
select:focus,
textarea:focus {
    outline: 2px solid rgba(12, 107, 220, 0.18);
    border-color: rgba(12, 107, 220, 0.45);
}

textarea {
    resize: vertical;
    min-height: 240px;
    font-family: Consolas, monospace;
}

.wide {
    width: 100%;
}

.auth-help {
    margin-top: 26px;
    padding-top: 20px;
    border-top: 1px solid var(--line);
    display: grid;
    gap: 14px;
}

.auth-help span {
    display: block;
    color: var(--muted);
    font-size: 0.88rem;
}

.auth-help strong {
    display: block;
    margin-top: 6px;
}

.workspace-view {
    min-height: 100vh;
    display: grid;
    grid-template-columns: 280px 1fr;
}

.sidebar {
    background: linear-gradient(180deg, #0b223b 0%, #102f52 100%);
    color: #fff;
    padding: 28px 22px;
    display: flex;
    flex-direction: column;
    gap: 26px;
}

.brand {
    display: flex;
    gap: 14px;
    align-items: center;
}

.brand-mark {
    width: 54px;
    height: 54px;
    border-radius: 18px;
    display: grid;
    place-items: center;
    background: linear-gradient(135deg, #78b9ff, #c6e1ff);
    color: #09233d;
    font-weight: 800;
    font-size: 1.1rem;
}

.brand h2 {
    margin: 0;
    font-size: 1.3rem;
}

.brand p {
    margin: 4px 0 0;
    color: rgba(255, 255, 255, 0.7);
    font-size: 0.9rem;
}

.nav {
    display: grid;
    gap: 10px;
}

.nav-link {
    border: 0;
    background: transparent;
    color: rgba(255, 255, 255, 0.78);
    text-align: left;
    padding: 14px 16px;
    border-radius: 16px;
    cursor: pointer;
    transition: 0.18s ease;
}

.nav-link:hover,
.nav-link.active {
    background: rgba(255, 255, 255, 0.12);
    color: #fff;
    transform: translateY(-1px);
}

.security-note {
    margin-top: auto;
    border-radius: 20px;
    padding: 18px;
    background: rgba(255, 255, 255, 0.09);
    border: 1px solid rgba(255, 255, 255, 0.1);
    color: rgba(255, 255, 255, 0.86);
    box-shadow: none;
}

.security-note strong {
    display: block;
    margin-bottom: 8px;
}

.security-note p {
    margin: 0;
    color: rgba(255, 255, 255, 0.7);
    line-height: 1.5;
}

.workspace-main {
    padding: 26px;
    display: grid;
    gap: 22px;
}

.topbar {
    display: flex;
    justify-content: space-between;
    gap: 22px;
    align-items: flex-start;
    background: rgba(255, 255, 255, 0.72);
    backdrop-filter: blur(10px);
    border: 1px solid rgba(219, 228, 238, 0.95);
    border-radius: var(--radius-xl);
    padding: 24px 26px;
    box-shadow: var(--shadow);
}

.topbar h1 {
    margin: 0;
    font-size: 2.15rem;
}

.topbar-copy {
    margin: 10px 0 0;
    color: var(--muted);
    max-width: 66ch;
}

.user-panel {
    display: flex;
    gap: 14px;
    align-items: center;
}

.user-chip {
    padding: 12px 14px;
    border-radius: 16px;
    min-width: 180px;
    background: var(--surface);
}

.user-chip span {
    display: block;
    font-size: 0.75rem;
    text-transform: uppercase;
    letter-spacing: 0.1em;
    color: var(--muted);
}

.user-chip strong {
    display: block;
    margin-top: 6px;
}

.page-section {
    display: grid;
    gap: 20px;
}

.content-grid {
    display: grid;
    gap: 20px;
    grid-template-columns: repeat(2, minmax(0, 1fr));
}

.content-grid.two-wide {
    grid-template-columns: 1.25fr 0.75fr;
}

.stats-grid {
    display: grid;
    grid-template-columns: repeat(3, minmax(0, 1fr));
    gap: 16px;
}

.stat-card {
    border-radius: var(--radius-lg);
    padding: 22px;
}

.stat-card span {
    display: block;
    color: var(--muted);
}

.stat-card strong {
    display: block;
    margin-top: 12px;
    font-size: 2rem;
}

.stat-card.alert strong {
    color: var(--danger);
}

.stat-card.accent strong {
    color: var(--brand-strong);
    font-size: 1.15rem;
}

.panel {
    border-radius: var(--radius-lg);
    padding: 22px;
}

.panel-head {
    display: flex;
    justify-content: space-between;
    gap: 12px;
    align-items: flex-start;
    margin-bottom: 18px;
}

.panel-head h3 {
    margin: 0;
}

.panel-head p {
    margin: 6px 0 0;
    color: var(--muted);
}

.currency-grid {
    display: grid;
    grid-template-columns: repeat(4, minmax(0, 1fr));
    gap: 14px;
}

.currency-card {
    border-radius: 18px;
    padding: 16px;
}

.currency-card span {
    display: block;
    color: var(--muted);
    font-size: 0.88rem;
}

.currency-card strong {
    display: block;
    margin-top: 8px;
    font-size: 1.15rem;
}

.quick-actions {
    display: grid;
    gap: 12px;
}

.quick-action {
    border-radius: 18px;
    padding: 16px 18px;
    text-align: left;
    cursor: pointer;
    transition: 0.18s ease;
    display: block;
}

.quick-action:hover {
    transform: translateY(-1px);
    border-color: rgba(12, 107, 220, 0.35);
}

.form-row,
.compact {
    display: flex;
    gap: 12px;
    align-items: center;
    flex-wrap: wrap;
}

.filter-grid {
    display: grid;
    grid-template-columns: 1.1fr 1fr 1fr auto;
    gap: 12px;
    margin-bottom: 18px;
}

.report-grid {
    display: grid;
    grid-template-columns: repeat(6, minmax(0, 1fr));
    gap: 12px;
}

.primary-btn,
.ghost-btn {
    border: 0;
    border-radius: 14px;
    padding: 12px 16px;
    cursor: pointer;
    transition: 0.18s ease;
    white-space: nowrap;
}

.primary-btn {
    background: linear-gradient(135deg, var(--brand), #2785ef);
    color: #fff;
}

.ghost-btn {
    background: var(--surface-soft);
    color: var(--text);
    border: 1px solid var(--line);
}

.primary-btn:hover,
.ghost-btn:hover {
    transform: translateY(-1px);
}

.table-wrap {
    overflow: auto;
    border: 1px solid var(--line);
    border-radius: 18px;
    background: var(--surface);
}

table {
    width: 100%;
    min-width: 860px;
    border-collapse: collapse;
}

th,
td {
    padding: 14px 16px;
    text-align: left;
    border-bottom: 1px solid var(--line);
    vertical-align: top;
}

th {
    background: #f8fbff;
    color: var(--muted);
    font-size: 0.82rem;
    text-transform: uppercase;
    letter-spacing: 0.04em;
}

tbody tr:hover {
    background: #fcfdff;
}

.tag {
    display: inline-flex;
    align-items: center;
    border-radius: 999px;
    padding: 6px 10px;
    font-size: 0.78rem;
    font-weight: 700;
}

.tag.success {
    background: rgba(23, 148, 99, 0.12);
    color: var(--success);
}

.tag.warning {
    background: rgba(181, 125, 8, 0.12);
    color: var(--warning);
}

.tag.danger {
    background: rgba(199, 70, 70, 0.12);
    color: var(--danger);
}

.report-summary {
    display: grid;
    gap: 16px;
    margin-top: 20px;
}

.report-block {
    border: 1px solid var(--line);
    border-radius: 18px;
    padding: 16px;
    background: #fbfdff;
}

.toast {
    position: fixed;
    right: 20px;
    bottom: 20px;
    max-width: 360px;
    background: #0f2a45;
    color: #fff;
    padding: 14px 16px;
    border-radius: 16px;
    box-shadow: 0 20px 34px rgba(15, 42, 69, 0.26);
    z-index: 1000;
}

@media (max-width: 1240px) {
    .auth-view,
    .workspace-view,
    .content-grid,
    .content-grid.two-wide,
    .stats-grid,
    .currency-grid,
    .report-grid,
    .filter-grid {
        grid-template-columns: 1fr;
    }

    .workspace-view {
        display: block;
    }

    .sidebar {
        gap: 18px;
    }

    .topbar,
    .user-panel {
        flex-direction: column;
        align-items: stretch;
    }
}

@media (max-width: 720px) {
    .auth-view,
    .workspace-main {
        padding: 16px;
    }

    .auth-hero,
    .auth-card,
    .topbar,
    .panel,
    .stat-card {
        padding: 18px;
        border-radius: 22px;
    }
}
``

**src\main\resources\static\dashboard.html**

``html
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>AutoTransact | Обзор</title>
    <link rel="stylesheet" href="/assets/styles.css">
</head>
<body data-page="dashboard">
<div class="workspace-view">
    <aside class="sidebar">
        <div class="brand">
            <div class="brand-mark">AT</div>
            <div>
                <h2>AutoTransact</h2>
                <p>Операционный кабинет</p>
            </div>
        </div>
        <nav class="nav">
            <a class="nav-link active" href="/dashboard.html">Обзор</a>
            <a class="nav-link" href="/registries.html">Реестры</a>
            <a class="nav-link" href="/operations.html">Операции</a>
            <a class="nav-link" href="/reports.html">Отчёты</a>
            <a class="nav-link" href="/reference.html">Справочники</a>
        </nav>
        <div class="security-note">
            <strong>Защищённый кабинет</strong>
            <p>Переход по страницам доступен только после авторизации.</p>
        </div>
    </aside>

    <main class="workspace-main">
        <header class="topbar">
            <div>
                <p class="kicker">Рабочая панель</p>
                <h1>Обзор системы</h1>
                <p class="topbar-copy">Ключевые показатели, последние реестры и быстрые переходы к рабочим операциям.</p>
            </div>
            <div class="user-panel">
                <div class="user-chip">
                    <span id="sessionRole">ROLE</span>
                    <strong id="sessionName">Пользователь</strong>
                </div>
                <button id="logoutBtn" class="ghost-btn">Выйти</button>
            </div>
        </header>

        <section class="page-section">
            <div class="stats-grid">
                <article class="stat-card">
                    <span>Транзакций сегодня</span>
                    <strong id="todayTransactions">0</strong>
                </article>
                <article class="stat-card alert">
                    <span>Ошибок обработки</span>
                    <strong id="failedTransactions">0</strong>
                </article>
                <article class="stat-card accent">
                    <span>Последний реестр</span>
                    <strong id="lastRegistry">-</strong>
                </article>
            </div>

            <div class="content-grid two-wide">
                <article class="panel">
                    <div class="panel-head">
                        <div>
                            <h3>Сводка по валютам</h3>
                            <p>Суммы по валютам из текущих данных системы.</p>
                        </div>
                        <button id="refreshDashboardBtn" class="ghost-btn">Обновить</button>
                    </div>
                    <div id="currencyCards" class="currency-grid"></div>
                </article>

                <article class="panel">
                    <div class="panel-head">
                        <div>
                            <h3>Быстрый переход</h3>
                            <p>Основные действия в один клик.</p>
                        </div>
                    </div>
                    <div class="quick-actions">
                        <a class="quick-action link-card" href="/registries.html">Перейти к импорту реестров</a>
                        <a class="quick-action link-card" href="/operations.html">Открыть транзакции и проводки</a>
                        <a class="quick-action link-card" href="/reports.html">Сформировать отчёт</a>
                        <a class="quick-action link-card" href="/reference.html">Посмотреть справочники</a>
                    </div>
                </article>
            </div>
        </section>
    </main>
</div>

<div id="toast" class="toast hidden"></div>
<script src="/assets/app.js"></script>
</body>
</html>
``

**src\main\resources\static\index.html**

``html
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta http-equiv="refresh" content="0; url=/login.html">
    <title>AutoTransact</title>
</head>
<body></body>
</html>
``

**src\main\resources\static\login.html**

``html
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>AutoTransact | Вход</title>
    <link rel="stylesheet" href="/assets/styles.css">
</head>
<body data-page="login">
<div class="app-shell">
    <section class="auth-view">
        <div class="auth-hero">
            <p class="kicker">AutoTransact</p>
            <h1>Вход в защищённую банковскую систему</h1>
            <p class="auth-copy">
                Внутренний доступ к операциям, реестрам, проводкам и отчётности.
                Без корректного логина и пароля рабочие страницы системы недоступны.
            </p>
            <div class="auth-highlights">
                <article>
                    <strong>Закрытый доступ</strong>
                    <span>Работа только после авторизации сотрудника</span>
                </article>
                <article>
                    <strong>Роли пользователей</strong>
                    <span>Администратор и бухгалтер видят разные разделы</span>
                </article>
                <article>
                    <strong>Готовые тестовые данные</strong>
                    <span>После входа можно сразу проверять сценарии</span>
                </article>
            </div>
        </div>

        <div class="auth-card">
            <div class="auth-card-head">
                <h2>Авторизация</h2>
                <p>Введите учётные данные сотрудника.</p>
            </div>

            <form id="loginForm" class="auth-form">
                <label>
                    <span>Логин</span>
                    <input type="text" id="login" value="admin" autocomplete="username" required>
                </label>
                <label>
                    <span>Пароль</span>
                    <input type="password" id="password" value="admin123" autocomplete="current-password" required>
                </label>
                <button type="submit" class="primary-btn wide">Войти</button>
            </form>

            <div class="auth-help">
                <div>
                    <span>Администратор</span>
                    <strong>admin / admin123</strong>
                </div>
                <div>
                    <span>Бухгалтер</span>
                    <strong>accountant / admin123</strong>
                </div>
                <div>
                    <span>Доп. бухгалтер</span>
                    <strong>accountant2 / admin123</strong>
                </div>
            </div>
        </div>
    </section>
</div>

<div id="toast" class="toast hidden"></div>
<script src="/assets/app.js"></script>
</body>
</html>
``

**src\main\resources\static\operations.html**

``html
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>AutoTransact | Операции</title>
    <link rel="stylesheet" href="/assets/styles.css">
</head>
<body data-page="operations">
<div class="workspace-view">
    <aside class="sidebar">
        <div class="brand">
            <div class="brand-mark">AT</div>
            <div>
                <h2>AutoTransact</h2>
                <p>Операционный кабинет</p>
            </div>
        </div>
        <nav class="nav">
            <a class="nav-link" href="/dashboard.html">Обзор</a>
            <a class="nav-link" href="/registries.html">Реестры</a>
            <a class="nav-link active" href="/operations.html">Операции</a>
            <a class="nav-link" href="/reports.html">Отчёты</a>
            <a class="nav-link" href="/reference.html">Справочники</a>
        </nav>
        <div class="security-note">
            <strong>Операционные данные</strong>
            <p>Здесь доступны транзакции из реестров и сформированные проводки.</p>
        </div>
    </aside>

    <main class="workspace-main">
        <header class="topbar">
            <div>
                <p class="kicker">Рабочая панель</p>
                <h1>Транзакции и проводки</h1>
                <p class="topbar-copy">Фильтрация операций и просмотр агрегированных проводок по устройствам и валютам.</p>
            </div>
            <div class="user-panel">
                <div class="user-chip">
                    <span id="sessionRole">ROLE</span>
                    <strong id="sessionName">Пользователь</strong>
                </div>
                <button id="logoutBtn" class="ghost-btn">Выйти</button>
            </div>
        </header>

        <section class="page-section">
            <article class="panel">
                <div class="panel-head">
                    <div>
                        <h3>Транзакции</h3>
                        <p>Поиск по устройству, валюте и статусу.</p>
                    </div>
                </div>
                <div class="filter-grid">
                    <input type="text" id="filterDeviceCode" placeholder="DeviceCode">
                    <select id="filterCurrency">
                        <option value="">Все валюты</option>
                        <option value="KGS">KGS</option>
                        <option value="KZT">KZT</option>
                        <option value="USD">USD</option>
                        <option value="EUR">EUR</option>
                    </select>
                    <select id="filterStatus">
                        <option value="">Все статусы</option>
                        <option value="PENDING">PENDING</option>
                        <option value="COMPLETED">COMPLETED</option>
                        <option value="FAILED">FAILED</option>
                    </select>
                    <button id="loadTransactionsBtn" class="primary-btn">Применить</button>
                </div>
                <div class="table-wrap">
                    <table>
                        <thead>
                        <tr>
                            <th>ID</th>
                            <th>Устройство</th>
                            <th>Дата операции</th>
                            <th>Валюта</th>
                            <th>Сумма</th>
                            <th>KGS</th>
                            <th>Карта</th>
                            <th>Статус</th>
                        </tr>
                        </thead>
                        <tbody id="transactionsTable"></tbody>
                    </table>
                </div>
            </article>

            <article class="panel">
                <div class="panel-head">
                    <div>
                        <h3>Проводки</h3>
                        <p>Недавние сформированные проводки по реестрам.</p>
                    </div>
                    <button id="loadPostingsBtn" class="ghost-btn">Обновить</button>
                </div>
                <div class="table-wrap">
                    <table>
                        <thead>
                        <tr>
                            <th>ID</th>
                            <th>Устройство</th>
                            <th>Валюта</th>
                            <th>Сумма</th>
                            <th>KGS</th>
                            <th>Транзакций</th>
                            <th>Статус</th>
                            <th>Reference</th>
                        </tr>
                        </thead>
                        <tbody id="postingsTable"></tbody>
                    </table>
                </div>
            </article>
        </section>
    </main>
</div>

<div id="toast" class="toast hidden"></div>
<script src="/assets/app.js"></script>
</body>
</html>
``

**src\main\resources\static\reference.html**

``html
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>AutoTransact | Справочники</title>
    <link rel="stylesheet" href="/assets/styles.css">
</head>
<body data-page="reference">
<div class="workspace-view">
    <aside class="sidebar">
        <div class="brand">
            <div class="brand-mark">AT</div>
            <div>
                <h2>AutoTransact</h2>
                <p>Операционный кабинет</p>
            </div>
        </div>
        <nav class="nav">
            <a class="nav-link" href="/dashboard.html">Обзор</a>
            <a class="nav-link" href="/registries.html">Реестры</a>
            <a class="nav-link" href="/operations.html">Операции</a>
            <a class="nav-link" href="/reports.html">Отчёты</a>
            <a class="nav-link active" href="/reference.html">Справочники</a>
        </nav>
        <div class="security-note">
            <strong>Права зависят от роли</strong>
            <p>Часть данных доступна только администратору.</p>
        </div>
    </aside>

    <main class="workspace-main">
        <header class="topbar">
            <div>
                <p class="kicker">Рабочая панель</p>
                <h1>Справочники и аудит</h1>
                <p class="topbar-copy">Просмотр устройств, банковских счетов и журнала действий в системе.</p>
            </div>
            <div class="user-panel">
                <div class="user-chip">
                    <span id="sessionRole">ROLE</span>
                    <strong id="sessionName">Пользователь</strong>
                </div>
                <button id="logoutBtn" class="ghost-btn">Выйти</button>
            </div>
        </header>

        <section class="page-section">
            <div class="content-grid">
                <article class="panel" id="accountsPanel">
                    <div class="panel-head">
                        <div>
                            <h3>Устройства</h3>
                            <p>Список подключённых торговых точек.</p>
                        </div>
                        <button id="loadDevicesBtn" class="ghost-btn">Обновить</button>
                    </div>
                    <div class="table-wrap">
                        <table>
                            <thead>
                            <tr>
                                <th>DeviceCode</th>
                                <th>Merchant</th>
                                <th>Location</th>
                                <th>Status</th>
                            </tr>
                            </thead>
                            <tbody id="devicesTable"></tbody>
                        </table>
                    </div>
                </article>

                <article class="panel">
                    <div class="panel-head">
                        <div>
                            <h3>Банковские счета</h3>
                            <p>Раздел виден администраторам.</p>
                        </div>
                        <button id="loadAccountsBtn" class="ghost-btn">Обновить</button>
                    </div>
                    <div class="table-wrap">
                        <table>
                            <thead>
                            <tr>
                                <th>Счёт</th>
                                <th>Наименование</th>
                                <th>Валюта</th>
                                <th>Тип</th>
                                <th>Активен</th>
                            </tr>
                            </thead>
                            <tbody id="accountsTable"></tbody>
                        </table>
                    </div>
                </article>
            </div>

            <article class="panel" id="auditPanel">
                <div class="panel-head">
                    <div>
                        <h3>Журнал аудита</h3>
                        <p>Последние действия по системе. Доступно только администраторам.</p>
                    </div>
                    <button id="loadAuditBtn" class="ghost-btn">Обновить</button>
                </div>
                <div class="table-wrap">
                    <table>
                        <thead>
                        <tr>
                            <th>Время</th>
                            <th>Тип</th>
                            <th>Сущность</th>
                            <th>Описание</th>
                            <th>Результат</th>
                        </tr>
                        </thead>
                        <tbody id="auditTable"></tbody>
                    </table>
                </div>
            </article>
        </section>
    </main>
</div>

<div id="toast" class="toast hidden"></div>
<script src="/assets/app.js"></script>
</body>
</html>
``

**src\main\resources\static\registries.html**

``html
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>AutoTransact | Реестры</title>
    <link rel="stylesheet" href="/assets/styles.css">
</head>
<body data-page="registries">
<div class="workspace-view">
    <aside class="sidebar">
        <div class="brand">
            <div class="brand-mark">AT</div>
            <div>
                <h2>AutoTransact</h2>
                <p>Операционный кабинет</p>
            </div>
        </div>
        <nav class="nav">
            <a class="nav-link" href="/dashboard.html">Обзор</a>
            <a class="nav-link active" href="/registries.html">Реестры</a>
            <a class="nav-link" href="/operations.html">Операции</a>
            <a class="nav-link" href="/reports.html">Отчёты</a>
            <a class="nav-link" href="/reference.html">Справочники</a>
        </nav>
        <div class="security-note">
            <strong>Роль доступа</strong>
            <p>Импорт и получение реестров доступны сотрудникам с рабочими правами.</p>
        </div>
    </aside>

    <main class="workspace-main">
        <header class="topbar">
            <div>
                <p class="kicker">Рабочая панель</p>
                <h1>Управление реестрами</h1>
                <p class="topbar-copy">Получение реестра по дате, ручной импорт JSON и просмотр последних загрузок.</p>
            </div>
            <div class="user-panel">
                <div class="user-chip">
                    <span id="sessionRole">ROLE</span>
                    <strong id="sessionName">Пользователь</strong>
                </div>
                <button id="logoutBtn" class="ghost-btn">Выйти</button>
            </div>
        </header>

        <section class="page-section">
            <div class="content-grid">
                <article class="panel">
                    <div class="panel-head">
                        <div>
                            <h3>Получить реестр по дате</h3>
                            <p>Загрузка по дате через backend-интеграцию.</p>
                        </div>
                    </div>
                    <div class="form-row compact">
                        <input type="date" id="fetchDate">
                        <button id="fetchRegistryBtn" class="primary-btn">Получить и обработать</button>
                    </div>
                </article>

                <article class="panel">
                    <div class="panel-head">
                        <div>
                            <h3>Импорт JSON-реестра</h3>
                            <p>Можно использовать готовый пример или вставить собственный JSON.</p>
                        </div>
                    </div>
                    <textarea id="registryJson" rows="14"></textarea>
                    <div class="form-row">
                        <button id="loadSampleBtn" class="ghost-btn">Подставить пример</button>
                        <button id="importRegistryBtn" class="primary-btn">Импортировать</button>
                    </div>
                </article>
            </div>

            <article class="panel">
                <div class="panel-head">
                    <div>
                        <h3>Последние реестры</h3>
                        <p>История обработанных файлов и текущих статусов.</p>
                    </div>
                    <button id="refreshRegistriesBtn" class="ghost-btn">Обновить</button>
                </div>
                <div class="table-wrap">
                    <table>
                        <thead>
                        <tr>
                            <th>MPC ID</th>
                            <th>Дата</th>
                            <th>Статус</th>
                            <th>Записей</th>
                            <th>Получен</th>
                            <th>Обработан</th>
                        </tr>
                        </thead>
                        <tbody id="registriesTable"></tbody>
                    </table>
                </div>
            </article>
        </section>
    </main>
</div>

<div id="toast" class="toast hidden"></div>
<script src="/assets/app.js"></script>
</body>
</html>
``

**src\main\resources\static\reports.html**

``html
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>AutoTransact | Отчёты</title>
    <link rel="stylesheet" href="/assets/styles.css">
</head>
<body data-page="reports">
<div class="workspace-view">
    <aside class="sidebar">
        <div class="brand">
            <div class="brand-mark">AT</div>
            <div>
                <h2>AutoTransact</h2>
                <p>Операционный кабинет</p>
            </div>
        </div>
        <nav class="nav">
            <a class="nav-link" href="/dashboard.html">Обзор</a>
            <a class="nav-link" href="/registries.html">Реестры</a>
            <a class="nav-link" href="/operations.html">Операции</a>
            <a class="nav-link active" href="/reports.html">Отчёты</a>
            <a class="nav-link" href="/reference.html">Справочники</a>
        </nav>
        <div class="security-note">
            <strong>Отчётность</strong>
            <p>Можно строить сводки и скачивать их в CSV и PDF.</p>
        </div>
    </aside>

    <main class="workspace-main">
        <header class="topbar">
            <div>
                <p class="kicker">Рабочая панель</p>
                <h1>Формирование отчётов</h1>
                <p class="topbar-copy">Формируйте отчётные сводки по дням, неделям, месяцам и диапазонам дат.</p>
            </div>
            <div class="user-panel">
                <div class="user-chip">
                    <span id="sessionRole">ROLE</span>
                    <strong id="sessionName">Пользователь</strong>
                </div>
                <button id="logoutBtn" class="ghost-btn">Выйти</button>
            </div>
        </header>

        <section class="page-section">
            <article class="panel">
                <div class="panel-head">
                    <div>
                        <h3>Параметры отчёта</h3>
                        <p>Сначала сформируйте сводку, затем при необходимости скачайте результат.</p>
                    </div>
                </div>
                <div class="report-grid">
                    <select id="reportType">
                        <option value="DAY">DAY</option>
                        <option value="WEEK">WEEK</option>
                        <option value="MONTH">MONTH</option>
                        <option value="RANGE">RANGE</option>
                    </select>
                    <input type="date" id="reportDate">
                    <input type="date" id="reportFrom">
                    <input type="date" id="reportTo">
                    <button id="buildReportBtn" class="primary-btn">Сформировать</button>
                    <button id="downloadCsvBtn" class="ghost-btn">Скачать CSV</button>
                    <button id="downloadPdfBtn" class="ghost-btn">Скачать PDF</button>
                </div>
                <div id="reportSummary" class="report-summary"></div>
            </article>
        </section>
    </main>
</div>

<div id="toast" class="toast hidden"></div>
<script src="/assets/app.js"></script>
</body>
</html>
``

**src\main\resources\application.yml**

``yaml
spring:
  application:
    name: autotransact
  datasource:
    url: ${DB_URL:jdbc:postgresql://localhost:5433/auto_transact}
    username: ${DB_USERNAME:postgres}
    password: ${DB_PASSWORD:AgnDataBase}
  jpa:
    hibernate:
      ddl-auto: validate
    properties:
      hibernate:
        format_sql: true
    open-in-view: false
  flyway:
    enabled: true
  jackson:
    serialization:
      write-dates-as-timestamps: false
  task:
    scheduling:
      pool:
        size: 4

server:
  port: ${SERVER_PORT:8181}

management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics,prometheus

app:
  security:
    jwt-secret: ${JWT_SECRET:AutoTransactAutoTransactAutoTransact1234567890}
    jwt-expiration-minutes: ${JWT_EXPIRATION_MINUTES:120}
  mpc:
    mock-mode: ${MPC_MOCK_MODE:true}
    base-url: ${MPC_BASE_URL:http://localhost:8090}
  reporting:
    timezone: ${APP_TIMEZONE:Asia/Bishkek}
  scheduler:
    registry-cron: ${REGISTRY_CRON:0 0 8 * * *}
    daily-report-cron: ${DAILY_REPORT_CRON:0 30 8 * * *}
    weekly-report-cron: ${WEEKLY_REPORT_CRON:0 0 9 * * MON}
    monthly-report-cron: ${MONTHLY_REPORT_CRON:0 0 9 1 * *}

logging:
  level:
    com.autotransact: INFO
``

**docker-compose.yml**

``yaml
version: "3.9"

services:
  postgres:
    image: postgres:15
    container_name: autotransact-postgres
    environment:
      POSTGRES_DB: autotransact
      POSTGRES_USER: autotransact
      POSTGRES_PASSWORD: autotransact
    ports:
      - "5432:5432"
    volumes:
      - postgres_data:/var/lib/postgresql/data

volumes:
  postgres_data:
``

**pom.xml**

``xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.3.5</version>
        <relativePath/>
    </parent>

    <groupId>com.autotransact</groupId>
    <artifactId>autotransact</artifactId>
    <version>1.0.0</version>
    <name>AutoTransact</name>
    <description>Acquiring automation service for Halyk Bank Kyrgyzstan</description>

    <properties>
        <java.version>17</java.version>
        <jjwt.version>0.12.6</jjwt.version>
    </properties>

    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-validation</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-data-jpa</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-security</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-actuator</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-cache</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-aop</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.retry</groupId>
            <artifactId>spring-retry</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework</groupId>
            <artifactId>spring-aspects</artifactId>
        </dependency>
        <dependency>
            <groupId>org.flywaydb</groupId>
            <artifactId>flyway-core</artifactId>
        </dependency>
        <dependency>
            <groupId>org.flywaydb</groupId>
            <artifactId>flyway-database-postgresql</artifactId>
        </dependency>
        <dependency>
            <groupId>org.postgresql</groupId>
            <artifactId>postgresql</artifactId>
            <scope>runtime</scope>
        </dependency>
        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt-api</artifactId>
            <version>${jjwt.version}</version>
        </dependency>
        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt-impl</artifactId>
            <version>${jjwt.version}</version>
            <scope>runtime</scope>
        </dependency>
        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt-jackson</artifactId>
            <version>${jjwt.version}</version>
            <scope>runtime</scope>
        </dependency>
        <dependency>
            <groupId>com.github.librepdf</groupId>
            <artifactId>openpdf</artifactId>
            <version>1.3.39</version>
        </dependency>
        <dependency>
            <groupId>org.apache.commons</groupId>
            <artifactId>commons-csv</artifactId>
            <version>1.11.0</version>
        </dependency>
        <dependency>
            <groupId>org.apache.commons</groupId>
            <artifactId>commons-lang3</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-configuration-processor</artifactId>
            <optional>true</optional>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>org.springframework.security</groupId>
            <artifactId>spring-security-test</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
            </plugin>
        </plugins>
    </build>
</project>
``

**README.md**

``markdown
# AutoTransact

AutoTransact is a Spring Boot service for automating acquiring transaction processing based on the provided technical specification.

## Stack

- Java 17
- Spring Boot 3
- Spring Web
- Spring Data JPA
- Spring Security
- Flyway
- PostgreSQL
- Maven

## Implemented Features

- Import registry data from MPC by API or manual JSON upload
- Deduplication by `mpc_registry_id`
- Store raw transactions in PostgreSQL
- Aggregate transactions by `DeviceCode + Currency`
- Map devices to bank accounts
- Create accounting postings automatically
- Recalculate amounts to `KGS` using exchange rates
- Build day, week, month, and custom-range reports
- Export reports to `CSV` and `PDF`
- JWT authentication with `ADMIN` and `ACCOUNTANT` roles
- Audit log for important system events
- Scheduled jobs for registry loading and report generation

## Project Structure

- `src/main/java/com/autotransact` - application source code
- `src/main/resources/db/migration` - Flyway migrations
- `docker-compose.yml` - local PostgreSQL for development
- `sample-registry.json` - sample registry payload for manual testing

## Database

The project uses PostgreSQL and Flyway migrations.

Main tables:

- `app_user`
- `devices`
- `bank_accounts`
- `device_bank_accounts`
- `currencies`
- `registries`
- `transactions`
- `postings`
- `audit_log`

## Quick Start

### 1. Start PostgreSQL

```bash
docker compose up -d
```

### 2. Open in IntelliJ IDEA

Open the folder as a Maven project and wait until dependencies are imported.

### 3. Run the application

Start:

```text
com.autotransact.AutoTransactApplication
```

### 4. Default users

- `admin / admin123`
- `accountant / admin123`

## Configuration

Main configuration file:

- `src/main/resources/application.yml`

Default database connection:

- URL: `jdbc:postgresql://localhost:5432/autotransact`
- Username: `autotransact`
- Password: `autotransact`

## Main API Endpoints

### Auth

- `POST /api/v1/auth/login`

### Registries

- `POST /api/v1/registries/import`
- `POST /api/v1/registries/fetch?date=2026-04-02`
- `GET /api/v1/registries`

### Transactions and postings

- `GET /api/v1/transactions`
- `GET /api/v1/postings`

### Dashboard

- `GET /api/v1/dashboard/overview`

### Reports

- `GET /api/v1/reports/summary?type=DAY&date=2026-04-02`
- `GET /api/v1/reports/export/csv?type=DAY&date=2026-04-02`
- `GET /api/v1/reports/export/pdf?type=DAY&date=2026-04-02`

### Reference data and audit

- `GET /api/v1/reference/devices`
- `GET /api/v1/reference/accounts`
- `GET /api/v1/audit`

## Manual Registry Import Example

Use `sample-registry.json` as request body for:

```http
POST /api/v1/registries/import
Content-Type: application/json
Authorization: Bearer <token>
```

## Build

Build the project with Maven:

```bash
mvn clean package
```

Generated artifact:

- `target/autotransact-1.0.0.jar`

Run jar:

```bash
java -jar target/autotransact-1.0.0.jar
```

## Notes

- MPC integration is implemented through a mock-friendly client so the project can run locally without external bank systems.
- The backend is ready for connecting a React frontend later.
- The jar build was successfully produced during verification in this workspace.
``

**settings.xml**

``xml
<settings xmlns="http://maven.apache.org/SETTINGS/1.0.0"
          xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
          xsi:schemaLocation="http://maven.apache.org/SETTINGS/1.0.0 https://maven.apache.org/xsd/settings-1.0.0.xsd">
    <localRepository>${user.dir}/.m2/repository</localRepository>
</settings>
``


