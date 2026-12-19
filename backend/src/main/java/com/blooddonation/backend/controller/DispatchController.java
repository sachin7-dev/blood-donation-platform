package com.blooddonation.backend.controller;

import com.blooddonation.backend.model.BloodRequest;
import com.blooddonation.backend.model.DispatchLog;
import com.blooddonation.backend.model.Donor;
import com.blooddonation.backend.repository.BloodRequestRepository;
import com.blooddonation.backend.repository.DispatchLogRepository;
import com.blooddonation.backend.repository.DonorRepository;
import com.blooddonation.backend.service.MatchingService;
import com.blooddonation.backend.validation.InputValidator;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/dispatches")
public class DispatchController {

    private final DispatchLogRepository dispatchRepository;
    private final BloodRequestRepository requestRepository;
    private final DonorRepository donorRepository;
    private final MatchingService matchingService;

    public DispatchController(
            DispatchLogRepository dispatchRepository,
            BloodRequestRepository requestRepository,
            DonorRepository donorRepository,
            MatchingService matchingService) {
        this.dispatchRepository = dispatchRepository;
        this.requestRepository = requestRepository;
        this.donorRepository = donorRepository;
        this.matchingService = matchingService;
    }

    @GetMapping
    public List<DispatchLog> getDispatches(
            @RequestParam(required = false) Long requestId,
            @RequestParam(required = false) String status) {

        String statusFilter = InputValidator.trimToNull(status) != null
                ? InputValidator.normalizeDispatchStatus(status)
                : null;

        List<DispatchLog> source = requestId != null
                ? dispatchRepository.findByRequestId(requestId)
                : dispatchRepository.findAll();

        return source.stream()
                .filter(log -> statusFilter == null || statusFilter.equalsIgnoreCase(log.getStatus()))
                .sorted(Comparator.comparing(DispatchLog::getId, Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();
    }

    @PostMapping
    public DispatchLog createDispatch(@RequestBody Map<String, Long> payload) {
        if (payload == null || payload.get("requestId") == null || payload.get("donorId") == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "requestId and donorId are required");
        }

        Long requestId = payload.get("requestId");
        Long donorId = payload.get("donorId");

        BloodRequest request = requestRepository.findById(requestId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Blood request not found: " + requestId));
        Donor donor = donorRepository.findById(donorId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Donor not found: " + donorId));

        String requestStatus = (request.getStatus() == null || request.getStatus().isBlank())
                ? "OPEN"
                : request.getStatus().trim().toUpperCase();
        if (!"OPEN".equals(requestStatus)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Can only dispatch donors to OPEN requests");
        }

        if (!donor.isEligibleToDonate()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Donor is in 56-day cooldown (" + donor.getDaysUntilEligible() + " days remaining)"
            );
        }

        if (!matchingService.isCompatible(donor.getBloodGroup(), request.getBloodGroup())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Donor blood group " + donor.getBloodGroup() + " is not compatible with " + request.getBloodGroup()
            );
        }

        boolean duplicateActive = dispatchRepository.findByRequestId(requestId).stream()
                .anyMatch(existing -> donorId.equals(existing.getDonorId())
                        && ("CONTACTED".equalsIgnoreCase(existing.getStatus())
                        || "CONFIRMED".equalsIgnoreCase(existing.getStatus())));
        if (duplicateActive) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Donor is already actively dispatched to this request"
            );
        }

        DispatchLog log = new DispatchLog();
        log.setRequestId(request.getId());
        log.setPatientName(request.getPatientName());
        log.setHospital(request.getHospital());
        log.setRequestedBloodGroup(request.getBloodGroup());
        log.setDonorId(donor.getId());
        log.setDonorName(donor.getName());
        log.setDonorBloodGroup(donor.getBloodGroup());
        log.setDonorPhone(donor.getPhone());
        log.setStatus("CONTACTED");

        return dispatchRepository.save(log);
    }

    @PatchMapping("/{id}/status")
    public DispatchLog updateDispatchStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> payload) {

        DispatchLog log = dispatchRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Dispatch not found: " + id));

        String previousStatus = log.getStatus() != null ? log.getStatus().toUpperCase() : "CONTACTED";
        String nextStatus = InputValidator.normalizeDispatchStatus(payload != null ? payload.get("status") : null);
        log.setStatus(nextStatus);

        DispatchLog saved = dispatchRepository.save(log);

        // When a dispatch completes for the first time, log the donor donation and advance request units.
        if ("COMPLETED".equals(nextStatus) && !"COMPLETED".equals(previousStatus)) {
            completeLinkedRecords(saved);
        }

        return saved;
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDispatch(@PathVariable Long id) {
        if (!dispatchRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Dispatch not found: " + id);
        }
        dispatchRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    private void completeLinkedRecords(DispatchLog log) {
        if (log.getDonorId() != null) {
            donorRepository.findById(log.getDonorId()).ifPresent(donor -> {
                int count = donor.getDonationCount() != null ? donor.getDonationCount() : 0;
                donor.setLastDonationDate(LocalDate.now());
                donor.setDonationCount(count + 1);
                donor.setAvailable(false);
                donorRepository.save(donor);
            });
        }

        if (log.getRequestId() != null) {
            requestRepository.findById(log.getRequestId()).ifPresent(request -> {
                if ("CANCELLED".equalsIgnoreCase(request.getStatus())) {
                    return;
                }
                int needed = (request.getUnitsNeeded() == null || request.getUnitsNeeded() < 1)
                        ? 1
                        : request.getUnitsNeeded();
                int fulfilled = (request.getUnitsFulfilled() == null || request.getUnitsFulfilled() < 0)
                        ? 0
                        : request.getUnitsFulfilled();
                int nextFulfilled = Math.min(needed, fulfilled + 1);
                request.setUnitsFulfilled(nextFulfilled);
                if (nextFulfilled >= needed) {
                    request.setStatus("FULFILLED");
                }
                requestRepository.save(request);
            });
        }
    }
}
