package com.blooddonation.backend.controller;

import com.blooddonation.backend.model.BloodRequest;
import com.blooddonation.backend.repository.BloodRequestRepository;
import com.blooddonation.backend.validation.InputValidator;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Comparator;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/requests")
public class BloodRequestController {

    private static final Map<String, Integer> STATUS_ORDER = Map.of(
            "OPEN", 0,
            "FULFILLED", 1,
            "CANCELLED", 2
    );

    private static final Map<String, Integer> URGENCY_ORDER = Map.of(
            "HIGH", 0,
            "MEDIUM", 1,
            "LOW", 2
    );

    private final BloodRequestRepository repository;

    public BloodRequestController(BloodRequestRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<BloodRequest> getAllRequests(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String urgency) {

        String statusFilter = InputValidator.trimToNull(status) != null
                ? InputValidator.normalizeRequestStatus(status)
                : null;
        String urgencyFilter = InputValidator.trimToNull(urgency) != null
                ? InputValidator.normalizeUrgency(urgency)
                : null;

        return repository.findAll().stream()
                .map(BloodRequestController::withDefaults)
                .filter(req -> statusFilter == null || statusFilter.equalsIgnoreCase(req.getStatus()))
                .filter(req -> urgencyFilter == null || urgencyFilter.equalsIgnoreCase(req.getUrgency()))
                .sorted(Comparator
                        .comparingInt((BloodRequest req) -> STATUS_ORDER.getOrDefault(req.getStatus(), 99))
                        .thenComparingInt(req -> URGENCY_ORDER.getOrDefault(req.getUrgency(), 99))
                        .thenComparing(BloodRequest::getId, Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();
    }

    @PostMapping
    public BloodRequest addRequest(@RequestBody BloodRequest request) {
        request.setId(null);
        request.setPatientName(InputValidator.requireNonBlank(request.getPatientName(), "patientName"));
        request.setBloodGroup(InputValidator.normalizeBloodGroup(request.getBloodGroup()));
        request.setHospital(InputValidator.requireNonBlank(request.getHospital(), "hospital"));
        request.setCity(InputValidator.requireNonBlank(request.getCity(), "city"));
        request.setUrgency(InputValidator.normalizeUrgency(request.getUrgency()));
        request.setUnitsNeeded(InputValidator.normalizeUnitsNeeded(request.getUnitsNeeded()));
        request.setUnitsFulfilled(0);
        request.setContactPhone(InputValidator.trimToNull(request.getContactPhone()));
        request.setNotes(InputValidator.normalizeOptionalText(request.getNotes(), "notes", 500));
        request.setStatus("OPEN");

        return repository.save(request);
    }

    @PatchMapping("/{id}/fulfill-unit")
    public BloodRequest fulfillUnit(
            @PathVariable Long id,
            @RequestBody(required = false) Map<String, Integer> payload) {

        BloodRequest request = withDefaults(findRequestOrThrow(id));
        if ("CANCELLED".equalsIgnoreCase(request.getStatus())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cannot log units for a cancelled request");
        }

        int increment = (payload != null && payload.get("units") != null) ? payload.get("units") : 1;
        if (increment < 1 || increment > 20) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "units must be between 1 and 20");
        }

        int needed = request.getUnitsNeeded();
        int updatedFulfilled = Math.min(needed, request.getUnitsFulfilled() + increment);
        request.setUnitsFulfilled(updatedFulfilled);
        if (updatedFulfilled >= needed) {
            request.setStatus("FULFILLED");
        }

        return repository.save(request);
    }

    @PatchMapping("/{id}/status")
    public BloodRequest updateStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> payload) {

        BloodRequest request = withDefaults(findRequestOrThrow(id));
        String rawStatus = payload != null ? payload.get("status") : null;
        request.setStatus(InputValidator.normalizeRequestStatus(rawStatus));

        return repository.save(request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRequest(@PathVariable Long id) {
        if (!repository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Blood request not found: " + id);
        }
        repository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    private BloodRequest findRequestOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Blood request not found: " + id));
    }

    private static BloodRequest withDefaults(BloodRequest request) {
        if (request.getStatus() == null || request.getStatus().isBlank()) {
            request.setStatus("OPEN");
        }
        if (request.getUnitsNeeded() == null || request.getUnitsNeeded() < 1) {
            request.setUnitsNeeded(1);
        }
        if (request.getUnitsFulfilled() == null || request.getUnitsFulfilled() < 0) {
            request.setUnitsFulfilled(0);
        }
        return request;
    }
}
