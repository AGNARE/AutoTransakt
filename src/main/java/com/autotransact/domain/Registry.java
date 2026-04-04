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
