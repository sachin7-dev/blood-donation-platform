package com.blooddonation.backend.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "blood_inventory")
public class BloodUnitInventory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String bloodGroup;

    private Integer unitsAvailable = 0;
    private Integer minimumThreshold = 5;
    private LocalDateTime updatedAt;

    public BloodUnitInventory() {
    }

    public BloodUnitInventory(String bloodGroup, int unitsAvailable, int minimumThreshold) {
        this.bloodGroup = bloodGroup;
        this.unitsAvailable = unitsAvailable;
        this.minimumThreshold = minimumThreshold;
    }

    @PrePersist
    @PreUpdate
    void onSave() {
        if (unitsAvailable == null || unitsAvailable < 0) {
            unitsAvailable = 0;
        }
        if (minimumThreshold == null || minimumThreshold < 0) {
            minimumThreshold = 5;
        }
        updatedAt = LocalDateTime.now();
    }

    @Transient
    public boolean isLowStock() {
        int units = unitsAvailable != null ? unitsAvailable : 0;
        int threshold = minimumThreshold != null ? minimumThreshold : 5;
        return units < threshold;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getBloodGroup() {
        return bloodGroup;
    }

    public void setBloodGroup(String bloodGroup) {
        this.bloodGroup = bloodGroup;
    }

    public Integer getUnitsAvailable() {
        return unitsAvailable;
    }

    public void setUnitsAvailable(Integer unitsAvailable) {
        this.unitsAvailable = unitsAvailable;
    }

    public Integer getMinimumThreshold() {
        return minimumThreshold;
    }

    public void setMinimumThreshold(Integer minimumThreshold) {
        this.minimumThreshold = minimumThreshold;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
