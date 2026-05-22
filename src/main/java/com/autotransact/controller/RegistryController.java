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
    @PreAuthorize("hasAnyRole('ADMIN','ACCOUNTANT','VIEWER')")
    public List<RegistryResponse> registries() {
        return registryService.getRecentRegistries();
    }

    @GetMapping("/transactions")
    @PreAuthorize("hasAnyRole('ADMIN','ACCOUNTANT','VIEWER')")
    public List<TransactionResponse> transactions(@RequestParam(required = false) String deviceCode,
                                                  @RequestParam(required = false) String status,
                                                  @RequestParam(required = false) String currency,
                                                  @RequestParam(required = false) OffsetDateTime from,
                                                  @RequestParam(required = false) OffsetDateTime to) {
        return registryService.searchTransactions(deviceCode, status, currency, from, to);
    }

    @GetMapping("/postings")
    @PreAuthorize("hasAnyRole('ADMIN','ACCOUNTANT','VIEWER')")
    public List<PostingDto> postings() {
        return registryService.getRecentPostings();
    }
}
