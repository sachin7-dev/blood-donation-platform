package com.blooddonation.backend.config;

import com.blooddonation.backend.model.BloodRequest;
import com.blooddonation.backend.model.BloodUnitInventory;
import com.blooddonation.backend.model.DispatchLog;
import com.blooddonation.backend.model.Donor;
import com.blooddonation.backend.repository.BloodRequestRepository;
import com.blooddonation.backend.repository.BloodUnitInventoryRepository;
import com.blooddonation.backend.repository.DispatchLogRepository;
import com.blooddonation.backend.repository.DonorRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import java.time.LocalDate;
import java.util.List;

/**
 * Populates realistic sample data when started with the "demo" Spring profile and an empty database.
 */
@Configuration
@Profile("demo")
public class DemoDataLoader {

    @Bean
    CommandLineRunner seedDemoData(
            DonorRepository donorRepository,
            BloodRequestRepository requestRepository,
            BloodUnitInventoryRepository inventoryRepository,
            DispatchLogRepository dispatchRepository) {
        return args -> {
            if (donorRepository.count() > 0 || requestRepository.count() > 0) {
                return;
            }

            List<Donor> donors = donorRepository.saveAll(List.of(
                    buildDonor("Aarav Mehta", "O-", "+1-555-0101", "Seattle", true, LocalDate.now().minusDays(90), 3),
                    buildDonor("Elena Rostova", "A+", "+1-555-0102", "Seattle", true, LocalDate.now().minusDays(70), 2),
                    buildDonor("Marcus Vance", "B+", "+1-555-0103", "Austin", true, null, 0),
                    buildDonor("Priya Nair", "AB-", "+1-555-0104", "Boston", true, LocalDate.now().minusDays(120), 4),
                    buildDonor("Liam O'Connor", "O+", "+1-555-0105", "Seattle", false, LocalDate.now().minusDays(18), 1),
                    buildDonor("Sofia Alvarez", "A-", "+1-555-0106", "Denver", true, null, 1),
                    buildDonor("Noah Kim", "AB+", "+1-555-0107", "Austin", true, LocalDate.now().minusDays(65), 2),
                    buildDonor("Hannah Brooks", "B-", "+1-555-0108", "Boston", true, null, 0)
            ));

            List<BloodRequest> requests = requestRepository.saveAll(List.of(
                    buildRequest("Daniel Carter", "A+", "Harborview Medical Center", "Seattle", "HIGH", 3, 1, "+1-555-0210", "Trauma ICU — packed RBCs needed", "OPEN"),
                    buildRequest("Maya Lin", "O-", "St. Jude Regional", "Boston", "HIGH", 2, 0, "+1-555-0211", "Emergency surgery standby", "OPEN"),
                    buildRequest("Owen Price", "B+", "Dell Seton Hospital", "Austin", "MEDIUM", 2, 2, "+1-555-0212", "Scheduled transfusion complete", "FULFILLED")
            ));

            if (inventoryRepository.count() == 0) {
                inventoryRepository.saveAll(List.of(
                        new BloodUnitInventory("A+", 9, 5),
                        new BloodUnitInventory("A-", 3, 5),
                        new BloodUnitInventory("B+", 7, 5),
                        new BloodUnitInventory("B-", 2, 4),
                        new BloodUnitInventory("AB+", 6, 4),
                        new BloodUnitInventory("AB-", 1, 3),
                        new BloodUnitInventory("O+", 11, 6),
                        new BloodUnitInventory("O-", 2, 6)
                ));
            }

            if (dispatchRepository.count() == 0 && !donors.isEmpty() && !requests.isEmpty()) {
                DispatchLog confirmed = new DispatchLog();
                confirmed.setRequestId(requests.get(0).getId());
                confirmed.setPatientName(requests.get(0).getPatientName());
                confirmed.setHospital(requests.get(0).getHospital());
                confirmed.setRequestedBloodGroup(requests.get(0).getBloodGroup());
                confirmed.setDonorId(donors.get(1).getId());
                confirmed.setDonorName(donors.get(1).getName());
                confirmed.setDonorBloodGroup(donors.get(1).getBloodGroup());
                confirmed.setDonorPhone(donors.get(1).getPhone());
                confirmed.setStatus("CONFIRMED");
                dispatchRepository.save(confirmed);
            }
        };
    }

    private static Donor buildDonor(
            String name,
            String bloodGroup,
            String phone,
            String city,
            boolean available,
            LocalDate lastDonationDate,
            int donationCount) {
        Donor donor = new Donor();
        donor.setName(name);
        donor.setBloodGroup(bloodGroup);
        donor.setPhone(phone);
        donor.setCity(city);
        donor.setAvailable(available);
        donor.setLastDonationDate(lastDonationDate);
        donor.setDonationCount(donationCount);
        return donor;
    }

    private static BloodRequest buildRequest(
            String patientName,
            String bloodGroup,
            String hospital,
            String city,
            String urgency,
            int unitsNeeded,
            int unitsFulfilled,
            String contactPhone,
            String notes,
            String status) {
        BloodRequest request = new BloodRequest();
        request.setPatientName(patientName);
        request.setBloodGroup(bloodGroup);
        request.setHospital(hospital);
        request.setCity(city);
        request.setUrgency(urgency);
        request.setUnitsNeeded(unitsNeeded);
        request.setUnitsFulfilled(unitsFulfilled);
        request.setContactPhone(contactPhone);
        request.setNotes(notes);
        request.setStatus(status);
        return request;
    }
}
