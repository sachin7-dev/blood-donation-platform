package com.blooddonation.backend.repository;

import com.blooddonation.backend.model.BloodUnitInventory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BloodUnitInventoryRepository
        extends JpaRepository<BloodUnitInventory, Long> {

    Optional<BloodUnitInventory> findByBloodGroup(String bloodGroup);
}
