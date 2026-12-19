package com.blooddonation.backend.repository;

import com.blooddonation.backend.model.BloodRequest;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BloodRequestRepository
        extends JpaRepository<BloodRequest, Long> {

    long countByStatus(String status);
}
