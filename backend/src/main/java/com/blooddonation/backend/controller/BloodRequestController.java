package com.blooddonation.backend.controller;

import com.blooddonation.backend.model.BloodRequest;
import com.blooddonation.backend.repository.BloodRequestRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/requests")
public class BloodRequestController {

    private final BloodRequestRepository repository;

    public BloodRequestController(BloodRequestRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<BloodRequest> getAllRequests() {
        return repository.findAll();
    }

    @PostMapping
    public BloodRequest addRequest(@RequestBody BloodRequest request) {

        request.setBloodGroup(
                request.getBloodGroup().trim().toUpperCase()
        );

        request.setUrgency(
                request.getUrgency().trim().toUpperCase()
        );

        return repository.save(request);
    }
}