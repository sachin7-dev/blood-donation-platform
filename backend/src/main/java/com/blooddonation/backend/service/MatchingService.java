package com.blooddonation.backend.service;

import com.blooddonation.backend.model.Donor;
import com.blooddonation.backend.repository.DonorRepository;
import com.blooddonation.backend.validation.InputValidator;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Finds available blood donors compatible with a requested blood group and prioritizes local matches.
 */
@Service
public class MatchingService {

    // Maps each recipient blood group to compatible red-blood-cell donor blood groups.
    private static final Map<String, Set<String>> COMPATIBLE_DONORS = Map.of(
            "O-", Set.of("O-"),
            "O+", Set.of("O-", "O+"),
            "A-", Set.of("O-", "A-"),
            "A+", Set.of("O-", "O+", "A-", "A+"),
            "B-", Set.of("O-", "B-"),
            "B+", Set.of("O-", "O+", "B-", "B+"),
            "AB-", Set.of("O-", "A-", "B-", "AB-"),
            "AB+", Set.of("O-", "O+", "A-", "A+", "B-", "B+", "AB-", "AB+")
    );

    private final DonorRepository donorRepository;

    public MatchingService(DonorRepository donorRepository) {
        this.donorRepository = donorRepository;
    }

    /**
     * Checks whether a donor blood group is compatible with a recipient blood group.
     */
    public boolean isCompatible(String donorBloodGroup, String recipientBloodGroup) {
        String donorGroup = InputValidator.normalizeBloodGroup(donorBloodGroup);
        String recipientGroup = InputValidator.normalizeBloodGroup(recipientBloodGroup);
        return COMPATIBLE_DONORS.get(recipientGroup).contains(donorGroup);
    }

    /**
     * Finds available compatible donors for the requested blood group.
     */
    public List<Donor> findMatchingDonors(String bloodGroup) {
        return findMatchingDonors(bloodGroup, null);
    }

    /**
     * Finds available compatible donors, prioritizing donors in the requested city and exact blood group matches.
     */
    public List<Donor> findMatchingDonors(String bloodGroup, String preferredCity) {
        String recipientGroup = InputValidator.normalizeBloodGroup(bloodGroup);
        String normalizedCity = normalizeOptionalCity(preferredCity);
        Set<String> compatibleGroups = COMPATIBLE_DONORS.get(recipientGroup);

        List<Donor> donors = new ArrayList<>(
                donorRepository.findByBloodGroupInAndAvailable(compatibleGroups, true)
                        .stream()
                        .filter(Donor::isEligibleToDonate)
                        .toList()
        );

        Comparator<Donor> comparator = Comparator
                .comparing((Donor donor) -> !matchesCity(donor, normalizedCity))
                .thenComparing(donor -> !recipientGroup.equalsIgnoreCase(safeTrim(donor.getBloodGroup())))
                .thenComparing(Donor::getCity, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER))
                .thenComparing(Donor::getName, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER));

        donors.sort(comparator);
        return donors;
    }

    private static String normalizeOptionalCity(String city) {
        if (city == null || city.isBlank()) {
            return null;
        }
        return city.trim();
    }

    private static boolean matchesCity(Donor donor, String normalizedCity) {
        if (normalizedCity == null || donor.getCity() == null) {
            return false;
        }
        return donor.getCity().trim().equalsIgnoreCase(normalizedCity);
    }

    private static String safeTrim(String value) {
        return value == null ? "" : value.trim();
    }
}
