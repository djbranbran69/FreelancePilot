package com.freelancepilot.infrastructure.persistence.entity;

import com.freelancepilot.domain.model.ActivityCategory;
import com.freelancepilot.domain.model.LegalStatus;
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
@Table(name = "profiles")
public class ProfileEntity {

    @Id
    private UUID id;

    @Column(name = "user_id", nullable = false, unique = true)
    private UUID userId;

    @Enumerated(EnumType.STRING)
    @Column(name = "legal_status", nullable = false, length = 32)
    private LegalStatus legalStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "activity_category", nullable = false, length = 32)
    private ActivityCategory activityCategory;

    @Column(name = "default_daily_rate", nullable = false, precision = 12, scale = 2)
    private BigDecimal defaultDailyRate;

    @Column(name = "charges_rate", nullable = false, precision = 5, scale = 4)
    private BigDecimal chargesRate;

    @Column(name = "income_tax_rate", nullable = false, precision = 5, scale = 4)
    private BigDecimal incomeTaxRate;

    @Column(name = "vat_liable", nullable = false)
    private boolean vatLiable;

    @Column(name = "activity_start_date", nullable = false)
    private LocalDate activityStartDate;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected ProfileEntity() {}

    public ProfileEntity(UUID id, UUID userId, LegalStatus legalStatus, ActivityCategory activityCategory,
                         BigDecimal defaultDailyRate, BigDecimal chargesRate, BigDecimal incomeTaxRate,
                         boolean vatLiable, LocalDate activityStartDate,
                         Instant createdAt, Instant updatedAt) {
        this.id = id;
        this.userId = userId;
        this.legalStatus = legalStatus;
        this.activityCategory = activityCategory;
        this.defaultDailyRate = defaultDailyRate;
        this.chargesRate = chargesRate;
        this.incomeTaxRate = incomeTaxRate;
        this.vatLiable = vatLiable;
        this.activityStartDate = activityStartDate;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public UUID getId() { return id; }
    public UUID getUserId() { return userId; }
    public LegalStatus getLegalStatus() { return legalStatus; }
    public ActivityCategory getActivityCategory() { return activityCategory; }
    public BigDecimal getDefaultDailyRate() { return defaultDailyRate; }
    public BigDecimal getChargesRate() { return chargesRate; }
    public BigDecimal getIncomeTaxRate() { return incomeTaxRate; }
    public boolean isVatLiable() { return vatLiable; }
    public LocalDate getActivityStartDate() { return activityStartDate; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }

    public void setLegalStatus(LegalStatus legalStatus) { this.legalStatus = legalStatus; }
    public void setActivityCategory(ActivityCategory activityCategory) { this.activityCategory = activityCategory; }
    public void setDefaultDailyRate(BigDecimal defaultDailyRate) { this.defaultDailyRate = defaultDailyRate; }
    public void setChargesRate(BigDecimal chargesRate) { this.chargesRate = chargesRate; }
    public void setIncomeTaxRate(BigDecimal incomeTaxRate) { this.incomeTaxRate = incomeTaxRate; }
    public void setVatLiable(boolean vatLiable) { this.vatLiable = vatLiable; }
    public void setActivityStartDate(LocalDate activityStartDate) { this.activityStartDate = activityStartDate; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
