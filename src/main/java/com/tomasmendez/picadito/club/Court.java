package com.tomasmendez.picadito.club;

import java.math.BigDecimal;
import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "courts")
public class Court {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, updatable = false)
    private Long clubId;

    @Column(nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Sport sport;

    private String surface;

    @Column(nullable = false)
    private boolean covered;

    @JdbcTypeCode(SqlTypes.SMALLINT)
    @Column(nullable = false)
    private int slotDurationMinutes;

    @Column(nullable = false)
    private BigDecimal basePrice;

    @Column(nullable = false)
    private boolean active;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private Instant updatedAt;

    protected Court() {
    }

    public Court(Long clubId, String name, Sport sport, String surface, boolean covered,
                 int slotDurationMinutes, BigDecimal basePrice) {
        this.clubId = clubId;
        this.name = name;
        this.sport = sport;
        this.surface = surface;
        this.covered = covered;
        this.slotDurationMinutes = slotDurationMinutes;
        this.basePrice = basePrice;
        this.active = true;
    }

    public Long getId() { return id; }
    public Long getClubId() { return clubId; }
    public String getName() { return name; }
    public Sport getSport() { return sport; }
    public String getSurface() { return surface; }
    public boolean isCovered() { return covered; }
    public int getSlotDurationMinutes() { return slotDurationMinutes; }
    public BigDecimal getBasePrice() { return basePrice; }
    public boolean isActive() { return active; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }

    public void update(String name, Sport sport, String surface, boolean covered,
                       int slotDurationMinutes, BigDecimal basePrice) {
        this.name = name;
        this.sport = sport;
        this.surface = surface;
        this.covered = covered;
        this.slotDurationMinutes = slotDurationMinutes;
        this.basePrice = basePrice;
    }

    public void deactivate() {
        this.active = false;
    }

    public boolean belongsTo(Long clubId) {
        return this.clubId.equals(clubId);
    }
}
