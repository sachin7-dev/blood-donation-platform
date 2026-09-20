package com.blooddonation.backend.service;

import com.blooddonation.backend.model.Donor;
import com.blooddonation.backend.repository.DonorRepository;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
public class MatchingService {

    private final DonorRepository donorRepository;

    public MatchingService(DonorRepository donorRepository) {
        this.donorRepository = donorRepository;
    }

    public List<Donor> findMatchingDonors(String bloodGroup) {

        String group = bloodGroup.trim().toUpperCase();

        List<Donor> donors =
                donorRepository.findByBloodGroupAndAvailable(
                        group,
                        true
                );

        donors.sort(
                Comparator.comparing(
                        Donor::getCity,
                        String.CASE_INSENSITIVE_ORDER
                )
        );

        return donors;
    }
}