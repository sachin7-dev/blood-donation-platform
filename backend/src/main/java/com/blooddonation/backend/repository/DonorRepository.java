package com.blooddonation.backend.repository;

import com.blooddonation.backend.model.Donor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface DonorRepository
        extends JpaRepository<Donor, Long> {

    List<Donor> findByBloodGroupAndAvailable(
            String bloodGroup,
            boolean available
    );

    List<Donor> findByBloodGroupInAndAvailable(
            Collection<String> bloodGroups,
            boolean available
    );

    long countByAvailable(boolean available);

    long countByBloodGroup(String bloodGroup);

    long countByBloodGroupAndAvailable(String bloodGroup, boolean available);
}
