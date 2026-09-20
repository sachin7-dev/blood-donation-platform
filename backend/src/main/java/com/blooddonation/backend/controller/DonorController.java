package com.blooddonation.backend.controller;

import com.blooddonation.backend.model.Donor;
import com.blooddonation.backend.repository.DonorRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/donors")
public class DonorController {

    private final DonorRepository donorRepository;

    public DonorController(DonorRepository donorRepository) {
        this.donorRepository = donorRepository;
    }

    @GetMapping
    public List<Donor> getAllDonors() {
        return donorRepository.findAll();
    }

    @PostMapping
    public Donor addDonor(@RequestBody Donor donor) {

        donor.setBloodGroup(
                donor.getBloodGroup().trim().toUpperCase()
        );

        donor.setAvailable(true);

        return donorRepository.save(donor);
    }
}