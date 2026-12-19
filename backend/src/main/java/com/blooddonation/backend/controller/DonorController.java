package com.blooddonation.backend.controller;

import com.blooddonation.backend.model.Donor;
import com.blooddonation.backend.repository.DonorRepository;
import com.blooddonation.backend.validation.InputValidator;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@RestController
@RequestMapping("/api/donors")
public class DonorController {

    private final DonorRepository donorRepository;

    public DonorController(DonorRepository donorRepository) {
        this.donorRepository = donorRepository;
    }

    @GetMapping
    public List<Donor> getAllDonors(
            @RequestParam(required = false) String bloodGroup,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) Boolean available,
            @RequestParam(required = false) Boolean eligibleOnly) {

        String normalizedGroup = InputValidator.trimToNull(bloodGroup) != null
                ? InputValidator.normalizeBloodGroup(bloodGroup)
                : null;
        String cityFilter = InputValidator.trimToNull(city);
        String cityLower = cityFilter != null ? cityFilter.toLowerCase(Locale.ROOT) : null;

        return donorRepository.findAll().stream()
                .map(DonorController::withDefaults)
                .filter(donor -> normalizedGroup == null
                        || normalizedGroup.equalsIgnoreCase(donor.getBloodGroup()))
                .filter(donor -> cityLower == null
                        || (donor.getCity() != null && donor.getCity().toLowerCase(Locale.ROOT).contains(cityLower)))
                .filter(donor -> available == null || donor.isAvailable() == available)
                .filter(donor -> !Boolean.TRUE.equals(eligibleOnly) || donor.isEligibleToDonate())
                .sorted(Comparator.comparing(Donor::getId, Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();
    }

    @PostMapping
    public Donor addDonor(@RequestBody Donor payload) {
        Donor donor = new Donor();
        applyValidatedProfile(donor, payload);
        donor.setAvailable(payload.isAvailable());

        Integer count = payload.getDonationCount();
        if (count != null && count < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "donationCount cannot be negative");
        }
        donor.setDonationCount(count != null ? count : 0);

        return donorRepository.save(donor);
    }

    @PutMapping("/{id}")
    public Donor updateDonor(@PathVariable Long id, @RequestBody Donor payload) {
        Donor donor = findDonorOrThrow(id);
        applyValidatedProfile(donor, payload);
        donor.setAvailable(payload.isAvailable());
        return donorRepository.save(donor);
    }

    @PatchMapping("/{id}/availability")
    public Donor updateAvailability(
            @PathVariable Long id,
            @RequestBody(required = false) Map<String, Boolean> payload) {

        Donor donor = findDonorOrThrow(id);
        Boolean requested = payload != null ? payload.get("available") : null;
        donor.setAvailable(requested != null ? requested : !donor.isAvailable());

        return donorRepository.save(donor);
    }

    @PostMapping("/{id}/donations")
    public Donor recordDonation(@PathVariable Long id) {
        Donor donor = withDefaults(findDonorOrThrow(id));
        donor.setLastDonationDate(LocalDate.now());
        donor.setDonationCount(donor.getDonationCount() + 1);
        donor.setAvailable(false);
        return donorRepository.save(donor);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDonor(@PathVariable Long id) {
        if (!donorRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Donor not found: " + id);
        }
        donorRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    private Donor findDonorOrThrow(Long id) {
        return donorRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Donor not found: " + id));
    }

    private static void applyValidatedProfile(Donor target, Donor source) {
        target.setName(InputValidator.requireNonBlank(source.getName(), "name"));
        target.setBloodGroup(InputValidator.normalizeBloodGroup(source.getBloodGroup()));
        target.setPhone(InputValidator.requireNonBlank(source.getPhone(), "phone"));
        target.setCity(InputValidator.requireNonBlank(source.getCity(), "city"));
        target.setLastDonationDate(InputValidator.validateNotFutureDate(source.getLastDonationDate(), "lastDonationDate"));
    }

    private static Donor withDefaults(Donor donor) {
        if (donor.getDonationCount() == null || donor.getDonationCount() < 0) {
            donor.setDonationCount(0);
        }
        return donor;
    }
}
