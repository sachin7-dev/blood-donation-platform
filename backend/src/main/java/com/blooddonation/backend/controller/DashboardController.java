package com.blooddonation.backend.controller;

import com.blooddonation.backend.model.BloodRequest;
import com.blooddonation.backend.model.BloodUnitInventory;
import com.blooddonation.backend.model.DispatchLog;
import com.blooddonation.backend.model.Donor;
import com.blooddonation.backend.repository.BloodRequestRepository;
import com.blooddonation.backend.repository.BloodUnitInventoryRepository;
import com.blooddonation.backend.repository.DispatchLogRepository;
import com.blooddonation.backend.repository.DonorRepository;
import com.blooddonation.backend.validation.InputValidator;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DonorRepository donorRepository;
    private final BloodRequestRepository requestRepository;
    private final BloodUnitInventoryRepository inventoryRepository;
    private final DispatchLogRepository dispatchRepository;

    public DashboardController(
            DonorRepository donorRepository,
            BloodRequestRepository requestRepository,
            BloodUnitInventoryRepository inventoryRepository,
            DispatchLogRepository dispatchRepository) {

        this.donorRepository = donorRepository;
        this.requestRepository = requestRepository;
        this.inventoryRepository = inventoryRepository;
        this.dispatchRepository = dispatchRepository;
    }

    @GetMapping
    public Map<String, Object> getDashboard() {
        List<Donor> donors = donorRepository.findAll();
        List<BloodRequest> requests = requestRepository.findAll();
        List<BloodUnitInventory> inventory = inventoryRepository.findAll();
        List<DispatchLog> dispatches = dispatchRepository.findAll();

        long availableDonors = 0;
        long eligibleAvailableDonors = 0;
        long totalDonationsLogged = 0;

        Map<String, Long> donorsByBloodGroup = initBloodGroupMap();
        Map<String, Long> availableDonorsByBloodGroup = initBloodGroupMap();
        Map<String, Long> eligibleDonorsByBloodGroup = initBloodGroupMap();

        for (Donor donor : donors) {
            String group = donor.getBloodGroup() != null ? donor.getBloodGroup().trim().toUpperCase() : "";
            if (donorsByBloodGroup.containsKey(group)) {
                donorsByBloodGroup.put(group, donorsByBloodGroup.get(group) + 1);
            }
            if (donor.isAvailable()) {
                availableDonors++;
                if (availableDonorsByBloodGroup.containsKey(group)) {
                    availableDonorsByBloodGroup.put(group, availableDonorsByBloodGroup.get(group) + 1);
                }
                if (donor.isEligibleToDonate()) {
                    eligibleAvailableDonors++;
                    if (eligibleDonorsByBloodGroup.containsKey(group)) {
                        eligibleDonorsByBloodGroup.put(group, eligibleDonorsByBloodGroup.get(group) + 1);
                    }
                }
            }
            if (donor.getDonationCount() != null && donor.getDonationCount() > 0) {
                totalDonationsLogged += donor.getDonationCount();
            }
        }

        long openRequests = 0;
        long fulfilledRequests = 0;
        long urgentOpenRequests = 0;
        long openUnitsRemaining = 0;

        for (BloodRequest request : requests) {
            String status = (request.getStatus() == null || request.getStatus().isBlank())
                    ? "OPEN"
                    : request.getStatus().trim().toUpperCase();
            if ("OPEN".equals(status)) {
                openRequests++;
                int needed = (request.getUnitsNeeded() == null || request.getUnitsNeeded() < 1) ? 1 : request.getUnitsNeeded();
                int fulfilled = (request.getUnitsFulfilled() == null || request.getUnitsFulfilled() < 0) ? 0 : request.getUnitsFulfilled();
                openUnitsRemaining += Math.max(0, needed - fulfilled);
                if ("HIGH".equalsIgnoreCase(request.getUrgency())) {
                    urgentOpenRequests++;
                }
            } else if ("FULFILLED".equals(status)) {
                fulfilledRequests++;
            }
        }

        Map<String, Long> bankUnitsByBloodGroup = initBloodGroupMap();
        Map<String, BloodUnitInventory> inventoryByGroup = new LinkedHashMap<>();
        for (BloodUnitInventory item : inventory) {
            if (item.getBloodGroup() != null) {
                inventoryByGroup.put(item.getBloodGroup().toUpperCase(), item);
            }
        }

        long totalBankUnits = 0;
        long lowStockGroups = 0;
        for (String group : InputValidator.BLOOD_GROUPS_ORDERED) {
            BloodUnitInventory item = inventoryByGroup.get(group);
            long units = (item != null && item.getUnitsAvailable() != null) ? item.getUnitsAvailable() : 0L;
            int threshold = (item != null && item.getMinimumThreshold() != null) ? item.getMinimumThreshold() : 5;
            bankUnitsByBloodGroup.put(group, units);
            totalBankUnits += units;
            if (units < threshold) {
                lowStockGroups++;
            }
        }

        long activeDispatches = dispatches.stream()
                .filter(log -> "CONTACTED".equalsIgnoreCase(log.getStatus())
                        || "CONFIRMED".equalsIgnoreCase(log.getStatus()))
                .count();

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("totalDonors", (long) donors.size());
        data.put("availableDonors", availableDonors);
        data.put("eligibleAvailableDonors", eligibleAvailableDonors);
        data.put("totalDonationsLogged", totalDonationsLogged);
        data.put("totalRequests", (long) requests.size());
        data.put("openRequests", openRequests);
        data.put("fulfilledRequests", fulfilledRequests);
        data.put("urgentOpenRequests", urgentOpenRequests);
        data.put("openUnitsRemaining", openUnitsRemaining);
        data.put("totalBankUnits", totalBankUnits);
        data.put("lowStockGroups", lowStockGroups);
        data.put("activeDispatches", activeDispatches);
        data.put("donorsByBloodGroup", donorsByBloodGroup);
        data.put("availableDonorsByBloodGroup", availableDonorsByBloodGroup);
        data.put("eligibleDonorsByBloodGroup", eligibleDonorsByBloodGroup);
        data.put("bankUnitsByBloodGroup", bankUnitsByBloodGroup);

        return data;
    }

    private static Map<String, Long> initBloodGroupMap() {
        Map<String, Long> map = new LinkedHashMap<>();
        for (String group : InputValidator.BLOOD_GROUPS_ORDERED) {
            map.put(group, 0L);
        }
        return map;
    }
}
