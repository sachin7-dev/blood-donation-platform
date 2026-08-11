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

        List<Donor> donors =
                donorRepository.findByBloodGroupAndAvailable(bloodGroup, true);

        donors.sort(Comparator.comparing(Donor::getCity));

        return donors;
    }
}