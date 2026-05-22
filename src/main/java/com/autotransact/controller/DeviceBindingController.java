package com.autotransact.controller;

import com.autotransact.domain.DeviceBankAccount;
import com.autotransact.dto.DeviceBindingDto;
import com.autotransact.repository.BankAccountRepository;
import com.autotransact.repository.DeviceBankAccountRepository;
import com.autotransact.repository.DeviceRepository;
import java.time.OffsetDateTime;
import java.util.UUID;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/reference")
@PreAuthorize("hasRole('ADMIN')")
public class DeviceBindingController {

    private final DeviceBankAccountRepository deviceBankAccountRepository;
    private final DeviceRepository deviceRepository;
    private final BankAccountRepository bankAccountRepository;

    public DeviceBindingController(DeviceBankAccountRepository deviceBankAccountRepository,
                                   DeviceRepository deviceRepository,
                                   BankAccountRepository bankAccountRepository) {
        this.deviceBankAccountRepository = deviceBankAccountRepository;
        this.deviceRepository = deviceRepository;
        this.bankAccountRepository = bankAccountRepository;
    }

    @PostMapping("/device-bindings")
    public void createBinding(@RequestBody DeviceBindingDto request) {
        var device = deviceRepository.findByDeviceCode(request.deviceCode())
                .orElseThrow(() -> new RuntimeException("Device not found"));

        var account = bankAccountRepository.findByAccountNumber(request.bankAccountNumber())
                .orElseThrow(() -> new RuntimeException("Account not found"));

        DeviceBankAccount binding = new DeviceBankAccount();
        binding.setId(UUID.randomUUID());
        binding.setDevice(device);
        binding.setBankAccount(account);
        binding.setCurrency(request.currency());
        binding.setValidFrom(request.validFrom());
        binding.setValidTo(request.validTo());
        binding.setCreatedAt(OffsetDateTime.now());

        deviceBankAccountRepository.save(binding);
    }
}
