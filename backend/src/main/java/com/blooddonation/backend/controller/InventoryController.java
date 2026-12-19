package com.blooddonation.backend.controller;

import com.blooddonation.backend.model.BloodUnitInventory;
import com.blooddonation.backend.repository.BloodUnitInventoryRepository;
import com.blooddonation.backend.validation.InputValidator;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    private final BloodUnitInventoryRepository repository;

    public InventoryController(BloodUnitInventoryRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<BloodUnitInventory> getInventory() {
        List<BloodUnitInventory> result = new ArrayList<>();
        for (String group : InputValidator.BLOOD_GROUPS_ORDERED) {
            BloodUnitInventory item = repository.findByBloodGroup(group)
                    .orElseGet(() -> repository.save(new BloodUnitInventory(group, 0, 5)));
            result.add(item);
        }
        return result;
    }

    @PatchMapping("/{bloodGroup}")
    public BloodUnitInventory updateStock(
            @PathVariable String bloodGroup,
            @RequestBody Map<String, Integer> payload) {

        if (payload == null || payload.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Inventory update payload is required");
        }

        String normalizedGroup = InputValidator.normalizeBloodGroup(bloodGroup);
        BloodUnitInventory item = repository.findByBloodGroup(normalizedGroup)
                .orElseGet(() -> new BloodUnitInventory(normalizedGroup, 0, 5));

        int currentUnits = item.getUnitsAvailable() != null ? item.getUnitsAvailable() : 0;
        if (payload.containsKey("unitsAvailable") && payload.get("unitsAvailable") != null) {
            int nextUnits = payload.get("unitsAvailable");
            if (nextUnits < 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "unitsAvailable cannot be negative");
            }
            currentUnits = nextUnits;
        } else if (payload.containsKey("delta") && payload.get("delta") != null) {
            int nextUnits = currentUnits + payload.get("delta");
            if (nextUnits < 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Insufficient inventory units for " + normalizedGroup);
            }
            currentUnits = nextUnits;
        }
        item.setUnitsAvailable(currentUnits);

        if (payload.containsKey("minimumThreshold") && payload.get("minimumThreshold") != null) {
            int threshold = payload.get("minimumThreshold");
            if (threshold < 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "minimumThreshold cannot be negative");
            }
            item.setMinimumThreshold(threshold);
        }

        return repository.save(item);
    }
}
