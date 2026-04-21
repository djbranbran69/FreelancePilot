package com.freelancepilot.infrastructure.persistence.entity;

import com.freelancepilot.domain.model.MissionStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "missions")
public class MissionEntity {

    @Id
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "client_name", nullable = false)
    private String clientName;

    @Column(name = "daily_rate", nullable = false, precision = 12, scale = 2)
    private BigDecimal dailyRate;

    @Column(name = "planned_days", nullable = false, precision = 6, scale = 2)
    private BigDecimal plannedDays;

    @Column(name = "completed_days", nullable = false, precision = 6, scale = 2)
    private BigDecimal completedDays;

    @Column(name = "expected_payment_date")
    private LocalDate expectedPaymentDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 32)
    private MissionStatus status;

    @Column(name = "notes")
    private String notes;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected MissionEntity() {}

    public MissionEntity(UUID id, UUID userId, String clientName, BigDecimal dailyRate,
                         BigDecimal plannedDays, BigDecimal completedDays,
                         LocalDate expectedPaymentDate, MissionStatus status, String notes,
                         Instant createdAt, Instant updatedAt) {
        this.id = id;
        this.userId = userId;
        this.clientName = clientName;
        this.dailyRate = dailyRate;
        this.plannedDays = plannedDays;
        this.completedDays = completedDays;
        this.expectedPaymentDate = expectedPaymentDate;
        this.status = status;
        this.notes = notes;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public UUID getId() { return id; }
    public UUID getUserId() { return userId; }
    public String getClientName() { return clientName; }
    public BigDecimal getDailyRate() { return dailyRate; }
    public BigDecimal getPlannedDays() { return plannedDays; }
    public BigDecimal getCompletedDays() { return completedDays; }
    public LocalDate getExpectedPaymentDate() { return expectedPaymentDate; }
    public MissionStatus getStatus() { return status; }
    public String getNotes() { return notes; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }

    public void setClientName(String clientName) { this.clientName = clientName; }
    public void setDailyRate(BigDecimal dailyRate) { this.dailyRate = dailyRate; }
    public void setPlannedDays(BigDecimal plannedDays) { this.plannedDays = plannedDays; }
    public void setCompletedDays(BigDecimal completedDays) { this.completedDays = completedDays; }
    public void setExpectedPaymentDate(LocalDate expectedPaymentDate) { this.expectedPaymentDate = expectedPaymentDate; }
    public void setStatus(MissionStatus status) { this.status = status; }
    public void setNotes(String notes) { this.notes = notes; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
