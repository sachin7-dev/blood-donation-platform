package com.blooddonation.backend.service;

import com.blooddonation.backend.model.Donor;
import com.blooddonation.backend.repository.DonorRepository;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.lang.reflect.Proxy;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MatchingServiceTests {

    @Test
    void sortsMatchingDonorsCaseInsensitivelyWithNullCitiesLast() {
        Donor noCity = donor("NullCity", "O+", null, null);
        Donor seattle = donor("SeattleDonor", "O+", "Seattle", null);
        Donor austin = donor("AustinDonor", "O+", "austin", null);

        DonorRepository repository = stubRepository(List.of(noCity, seattle, austin), new AtomicReference<>());

        MatchingService service = new MatchingService(repository);
        List<Donor> result = service.findMatchingDonors(" o+ ");

        assertEquals(List.of("AustinDonor", "SeattleDonor", "NullCity"),
                result.stream().map(Donor::getName).toList());
    }

    @Test
    void excludesDonorsInsideCooldownWindow() {
        Donor inCooldown = donor("RecentDonor", "O+", "Seattle", LocalDate.now().minusDays(20));
        Donor pastCooldown = donor("RecoveredDonor", "O+", "Seattle", LocalDate.now().minusDays(60));
        Donor neverDonated = donor("FreshDonor", "O+", "Austin", null);

        DonorRepository repository = stubRepository(
                List.of(inCooldown, pastCooldown, neverDonated),
                new AtomicReference<>()
        );

        MatchingService service = new MatchingService(repository);
        List<Donor> result = service.findMatchingDonors("O+", "Seattle");

        assertEquals(List.of("RecoveredDonor", "FreshDonor"),
                result.stream().map(Donor::getName).toList());
    }

    @Test
    void queriesCompatibleBloodGroupsAndPrioritizesPreferredCityThenExactMatch() {
        AtomicReference<Set<String>> queriedGroups = new AtomicReference<>();
        Donor otherCityExact = donor("AustinExact", "A+", "Austin", null);
        Donor otherCityCompatible = donor("BostonONeg", "O-", "Boston", null);
        Donor localCompatible = donor("SeattleONeg", "O-", "seattle", null);
        Donor localExact = donor("SeattleExact", "A+", "Seattle", null);

        DonorRepository repository = stubRepository(
                List.of(otherCityExact, otherCityCompatible, localCompatible, localExact),
                queriedGroups
        );

        MatchingService service = new MatchingService(repository);
        List<Donor> result = service.findMatchingDonors("a+", " Seattle ");

        assertEquals(Set.of("O-", "O+", "A-", "A+"), queriedGroups.get());
        assertEquals(
                List.of("SeattleExact", "SeattleONeg", "AustinExact", "BostonONeg"),
                result.stream().map(Donor::getName).toList()
        );
    }

    @Test
    void mapsUniversalDonorAndRecipientCompatibilityRules() {
        AtomicReference<Set<String>> queriedGroups = new AtomicReference<>();
        MatchingService service = new MatchingService(stubRepository(List.of(), queriedGroups));

        service.findMatchingDonors("O-");
        assertEquals(Set.of("O-"), queriedGroups.get());

        service.findMatchingDonors("AB-");
        assertEquals(Set.of("O-", "A-", "B-", "AB-"), queriedGroups.get());

        service.findMatchingDonors("AB+");
        assertEquals(Set.of("O-", "O+", "A-", "A+", "B-", "B+", "AB-", "AB+"), queriedGroups.get());
    }

    @Test
    void rejectsNullOrInvalidBloodGroup() {
        DonorRepository repository = stubRepository(List.of(), new AtomicReference<>());
        MatchingService service = new MatchingService(repository);

        ResponseStatusException nullEx = assertThrows(
                ResponseStatusException.class,
                () -> service.findMatchingDonors(null)
        );
        assertEquals(HttpStatus.BAD_REQUEST, nullEx.getStatusCode());

        ResponseStatusException invalidEx = assertThrows(
                ResponseStatusException.class,
                () -> service.findMatchingDonors("Z+")
        );
        assertEquals(HttpStatus.BAD_REQUEST, invalidEx.getStatusCode());
    }

    @SuppressWarnings("unchecked")
    private static DonorRepository stubRepository(List<Donor> matches, AtomicReference<Set<String>> capturedGroups) {
        return (DonorRepository) Proxy.newProxyInstance(
                DonorRepository.class.getClassLoader(),
                new Class<?>[]{DonorRepository.class},
                (proxy, method, args) -> {
                    if ("findByBloodGroupInAndAvailable".equals(method.getName())) {
                        capturedGroups.set(Set.copyOf((Collection<String>) args[0]));
                        return matches;
                    }
                    throw new UnsupportedOperationException("Unexpected method: " + method.getName());
                }
        );
    }

    private static Donor donor(String name, String bloodGroup, String city, LocalDate lastDonationDate) {
        Donor donor = new Donor();
        donor.setName(name);
        donor.setBloodGroup(bloodGroup);
        donor.setCity(city);
        donor.setAvailable(true);
        donor.setLastDonationDate(lastDonationDate);
        return donor;
    }
}
