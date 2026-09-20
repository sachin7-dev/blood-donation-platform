package com.blooddonation.backend.controller;

import com.blooddonation.backend.repository.BloodRequestRepository;
import com.blooddonation.backend.repository.DonorRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DonorRepository donorRepository;
    private final BloodRequestRepository requestRepository;

    public DashboardController(
            DonorRepository donorRepository,
            BloodRequestRepository requestRepository) {

        this.donorRepository = donorRepository;
        this.requestRepository = requestRepository;
    }

    @GetMapping
    public Map<String, Long> getDashboard() {

        Map<String, Long> data = new HashMap<>();

        data.put("totalDonors", donorRepository.count());
        data.put("totalRequests", requestRepository.count());

        return data;
    }
}