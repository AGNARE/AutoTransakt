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
