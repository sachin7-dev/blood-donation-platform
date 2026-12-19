package com.blooddonation.backend.model;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

@Entity
@Table(name = "donors")
public class Donor {

    public static final int DONATION_COOLDOWN_DAYS = 56;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String bloodGroup;
    private String phone;
    private String city;
    private boolean available = true;
    private LocalDate lastDonationDate;
    private Integer donationCount = 0;
    private LocalDateTime createdAt;

    public Donor() {
    }

    @PrePersist
    void onCreate() {
        if (donationCount == null || donationCount < 0) {
            donationCount = 0;
        }
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    @Transient
    public boolean isEligibleToDonate() {
        return getDaysUntilEligible() == 0;
    }

    @Transient
    public long getDaysUntilEligible() {
        if (lastDonationDate == null) {
            return 0;
        }
        LocalDate nextEligible = lastDonationDate.plusDays(DONATION_COOLDOWN_DAYS);
        LocalDate today = LocalDate.now();
        if (!nextEligible.isAfter(today)) {
            return 0;
        }
        return ChronoUnit.DAYS.between(today, nextEligible);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getBloodGroup() {
        return bloodGroup;
    }

    public void setBloodGroup(String bloodGroup) {
        this.bloodGroup = bloodGroup;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public LocalDate getLastDonationDate() {
        return lastDonationDate;
    }

    public void setLastDonationDate(LocalDate lastDonationDate) {
        this.lastDonationDate = lastDonationDate;
    }

    public Integer getDonationCount() {
        return donationCount;
    }

    public void setDonationCount(Integer donationCount) {
        this.donationCount = donationCount;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
