package com.blooddonation.backend;

import com.blooddonation.backend.model.BloodRequest;
import com.blooddonation.backend.model.Donor;
import com.blooddonation.backend.repository.BloodRequestRepository;
import com.blooddonation.backend.repository.BloodUnitInventoryRepository;
import com.blooddonation.backend.repository.DispatchLogRepository;
import com.blooddonation.backend.repository.DonorRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDate;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ApiIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private DonorRepository donorRepository;

    @Autowired
    private BloodRequestRepository requestRepository;

    @Autowired
    private BloodUnitInventoryRepository inventoryRepository;

    @Autowired
    private DispatchLogRepository dispatchRepository;

    @BeforeEach
    void cleanDatabase() {
        dispatchRepository.deleteAll();
        inventoryRepository.deleteAll();
        requestRepository.deleteAll();
        donorRepository.deleteAll();
    }

    @Test
    void healthEndpointReturnsRunningMessage() throws Exception {
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(content().string("Blood Donation Platform is running!"));
    }

    @Test
    void corsAllowsConfiguredOriginIncludingPatchAndRejectsUnlistedOrigin() throws Exception {
        mockMvc.perform(options("/api/donors/1/availability")
                        .header("Origin", "http://localhost:5500")
                        .header("Access-Control-Request-Method", "PATCH"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5500"))
                .andExpect(header().string("Access-Control-Allow-Methods", containsString("PATCH")));

        mockMvc.perform(options("/api/donors")
                        .header("Origin", "https://untrusted.example")
                        .header("Access-Control-Request-Method", "POST"))
                .andExpect(status().isForbidden());
    }

    @Test
    void donorLifecycleEditDonationCooldownFilteringAndDelete() throws Exception {
        MvcResult aliceResult = mockMvc.perform(post("/api/donors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": " Alice ",
                                  "bloodGroup": " o+ ",
                                  "phone": " 555-0101 ",
                                  "city": " Seattle "
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Alice"))
                .andExpect(jsonPath("$.bloodGroup").value("O+"))
                .andExpect(jsonPath("$.phone").value("555-0101"))
                .andExpect(jsonPath("$.city").value("Seattle"))
                .andExpect(jsonPath("$.available").value(true))
                .andExpect(jsonPath("$.eligibleToDonate").value(true))
                .andExpect(jsonPath("$.donationCount").value(0))
                .andReturn();

        Long aliceId = extractId(aliceResult);

        mockMvc.perform(put("/api/donors/" + aliceId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Alice Cooper",
                                  "bloodGroup": "O-",
                                  "phone": "555-0999",
                                  "city": "Seattle",
                                  "available": true
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Alice Cooper"))
                .andExpect(jsonPath("$.bloodGroup").value("O-"))
                .andExpect(jsonPath("$.phone").value("555-0999"));

        mockMvc.perform(post("/api/donors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Bob",
                                  "bloodGroup": "O+",
                                  "phone": "555-0102",
                                  "city": "austin",
                                  "available": false
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.available").value(false));

        mockMvc.perform(get("/api/donors")
                        .param("bloodGroup", "o-")
                        .param("city", "seat")
                        .param("available", "true")
                        .param("eligibleOnly", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("Alice Cooper"));

        mockMvc.perform(post("/api/donors/" + aliceId + "/donations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.donationCount").value(1))
                .andExpect(jsonPath("$.available").value(false))
                .andExpect(jsonPath("$.eligibleToDonate").value(false))
                .andExpect(jsonPath("$.daysUntilEligible").value(56));

        mockMvc.perform(get("/api/donors").param("eligibleOnly", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("Bob"));

        mockMvc.perform(patch("/api/donors/" + aliceId + "/availability")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"available\": true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.available").value(true));

        mockMvc.perform(delete("/api/donors/" + aliceId))
                .andExpect(status().isNoContent());

        mockMvc.perform(delete("/api/donors/" + aliceId))
                .andExpect(status().isNotFound());
    }

    @Test
    void matchSupportsBloodCompatibilityCityPriorityAvailabilityAndCooldown() throws Exception {
        saveDonor("SeattleExact", "A+", "Seattle", true, null);
        saveDonor("SeattleUniversal", "O-", "seattle", true, LocalDate.now().minusDays(70));
        saveDonor("SeattleInCooldown", "A+", "Seattle", true, LocalDate.now().minusDays(10));
        saveDonor("AustinExact", "A+", "Austin", true, null);
        saveDonor("IncompatibleB", "B+", "Seattle", true, null);
        saveDonor("UnavailableO", "O-", "Seattle", false, null);

        mockMvc.perform(get("/api/match/A+").param("city", "Seattle"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0].name").value("SeattleExact"))
                .andExpect(jsonPath("$[1].name").value("SeattleUniversal"))
                .andExpect(jsonPath("$[2].name").value("AustinExact"));
    }

    @Test
    void invalidDonorAndRequestPayloadsReturnBadRequest() throws Exception {
        mockMvc.perform(post("/api/donors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "   ",
                                  "bloodGroup": "O+",
                                  "phone": "555-0101",
                                  "city": "Boston"
                                }
                                """))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/donors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Alice",
                                  "bloodGroup": "O+",
                                  "phone": "555-0101",
                                  "city": "Boston",
                                  "lastDonationDate": "%s"
                                }
                                """.formatted(LocalDate.now().plusDays(1))))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/requests")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "patientName": "John",
                                  "bloodGroup": "A-",
                                  "hospital": "City Hospital",
                                  "city": "Boston",
                                  "urgency": "CRITICAL"
                                }
                                """))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/requests")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "patientName": "John",
                                  "bloodGroup": "A-",
                                  "hospital": "City Hospital",
                                  "city": "Boston",
                                  "urgency": "HIGH",
                                  "unitsNeeded": 25
                                }
                                """))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/match/invalid"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void bloodRequestUnitFulfillmentStatusFilteringAndRichDashboardMetrics() throws Exception {
        saveDonor("Donor1", "O-", "Seattle", true, null, 2);
        saveDonor("Donor2", "O-", "Austin", true, LocalDate.now().minusDays(5), 1);
        saveDonor("Donor3", "A+", "Boston", true, null, 0);

        MvcResult req1 = mockMvc.perform(post("/api/requests")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "patientName": " John Doe ",
                                  "bloodGroup": " ab- ",
                                  "hospital": " General Hospital ",
                                  "city": " Denver ",
                                  "urgency": " high ",
                                  "unitsNeeded": 2,
                                  "contactPhone": " 555-0199 ",
                                  "notes": " ICU Ward 3 "
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.patientName").value("John Doe"))
                .andExpect(jsonPath("$.bloodGroup").value("AB-"))
                .andExpect(jsonPath("$.hospital").value("General Hospital"))
                .andExpect(jsonPath("$.city").value("Denver"))
                .andExpect(jsonPath("$.urgency").value("HIGH"))
                .andExpect(jsonPath("$.unitsNeeded").value(2))
                .andExpect(jsonPath("$.unitsFulfilled").value(0))
                .andExpect(jsonPath("$.contactPhone").value("555-0199"))
                .andExpect(jsonPath("$.notes").value("ICU Ward 3"))
                .andExpect(jsonPath("$.status").value("OPEN"))
                .andReturn();

        Long req1Id = extractId(req1);

        mockMvc.perform(patch("/api/requests/" + req1Id + "/fulfill-unit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"units\": 1}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.unitsFulfilled").value(1))
                .andExpect(jsonPath("$.status").value("OPEN"));

        MvcResult req2 = mockMvc.perform(post("/api/requests")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "patientName": "Jane Roe",
                                  "bloodGroup": "O+",
                                  "hospital": "Mercy Clinic",
                                  "city": "Seattle",
                                  "urgency": "LOW"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.unitsNeeded").value(1))
                .andExpect(jsonPath("$.status").value("OPEN"))
                .andReturn();

        Long req2Id = extractId(req2);

        mockMvc.perform(patch("/api/requests/" + req2Id + "/fulfill-unit"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.unitsFulfilled").value(1))
                .andExpect(jsonPath("$.status").value("FULFILLED"));

        mockMvc.perform(patch("/api/requests/" + req2Id + "/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\": \"CANCELLED\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));

        mockMvc.perform(patch("/api/requests/" + req2Id + "/fulfill-unit"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/requests").param("status", "OPEN"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].patientName").value("John Doe"));

        mockMvc.perform(get("/api/dashboard"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalDonors").value(3))
                .andExpect(jsonPath("$.availableDonors").value(3))
                .andExpect(jsonPath("$.eligibleAvailableDonors").value(2))
                .andExpect(jsonPath("$.totalDonationsLogged").value(3))
                .andExpect(jsonPath("$.totalRequests").value(2))
                .andExpect(jsonPath("$.openRequests").value(1))
                .andExpect(jsonPath("$.urgentOpenRequests").value(1))
                .andExpect(jsonPath("$.openUnitsRemaining").value(1))
                .andExpect(jsonPath("$.donorsByBloodGroup['O-']").value(2))
                .andExpect(jsonPath("$.eligibleDonorsByBloodGroup['O-']").value(1))
                .andExpect(jsonPath("$.eligibleDonorsByBloodGroup['A+']").value(1));

        mockMvc.perform(delete("/api/requests/" + req1Id))
                .andExpect(status().isNoContent());

        mockMvc.perform(delete("/api/requests/" + req1Id))
                .andExpect(status().isNotFound());
    }

    @Test
    void inventoryManagementTracksAllGroupsAndRejectsNegativeStock() throws Exception {
        mockMvc.perform(get("/api/inventory"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(8))
                .andExpect(jsonPath("$[0].bloodGroup").value("A+"))
                .andExpect(jsonPath("$[0].unitsAvailable").value(0))
                .andExpect(jsonPath("$[0].lowStock").value(true));

        mockMvc.perform(patch("/api/inventory/o-")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"unitsAvailable\": 6, \"minimumThreshold\": 4}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bloodGroup").value("O-"))
                .andExpect(jsonPath("$.unitsAvailable").value(6))
                .andExpect(jsonPath("$.minimumThreshold").value(4))
                .andExpect(jsonPath("$.lowStock").value(false));

        mockMvc.perform(patch("/api/inventory/O-")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"delta\": -3}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.unitsAvailable").value(3))
                .andExpect(jsonPath("$.lowStock").value(true));

        mockMvc.perform(patch("/api/inventory/O-")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"delta\": -10}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/dashboard"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalBankUnits").value(3))
                .andExpect(jsonPath("$.lowStockGroups").value(8))
                .andExpect(jsonPath("$.bankUnitsByBloodGroup['O-']").value(3));
    }

    @Test
    void dispatchLifecycleValidatesCompatibilityAndCompletesLinkedRecords() throws Exception {
        Donor compatibleDonor = saveDonor("UniversalHero", "O-", "Seattle", true, null, 1);
        Donor incompatibleDonor = saveDonor("TypeBDonor", "B+", "Seattle", true, null, 0);

        BloodRequest request = new BloodRequest();
        request.setPatientName("Emergency Patient");
        request.setBloodGroup("A+");
        request.setHospital("Harborview");
        request.setCity("Seattle");
        request.setUrgency("HIGH");
        request.setUnitsNeeded(1);
        request.setStatus("OPEN");
        BloodRequest savedRequest = requestRepository.save(request);

        mockMvc.perform(post("/api/dispatches")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "requestId": %d,
                                  "donorId": %d
                                }
                                """.formatted(savedRequest.getId(), incompatibleDonor.getId())))
                .andExpect(status().isBadRequest());

        MvcResult created = mockMvc.perform(post("/api/dispatches")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "requestId": %d,
                                  "donorId": %d
                                }
                                """.formatted(savedRequest.getId(), compatibleDonor.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CONTACTED"))
                .andExpect(jsonPath("$.donorName").value("UniversalHero"))
                .andReturn();

        Long dispatchId = extractId(created);

        mockMvc.perform(post("/api/dispatches")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "requestId": %d,
                                  "donorId": %d
                                }
                                """.formatted(savedRequest.getId(), compatibleDonor.getId())))
                .andExpect(status().isConflict());

        mockMvc.perform(get("/api/dashboard"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activeDispatches").value(1));

        mockMvc.perform(patch("/api/dispatches/" + dispatchId + "/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\": \"CONFIRMED\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CONFIRMED"));

        mockMvc.perform(patch("/api/dispatches/" + dispatchId + "/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\": \"COMPLETED\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"));

        Donor updatedDonor = donorRepository.findById(compatibleDonor.getId()).orElseThrow();
        assertEquals(2, updatedDonor.getDonationCount());
        assertFalse(updatedDonor.isAvailable());
        assertNotNull(updatedDonor.getLastDonationDate());

        BloodRequest updatedRequest = requestRepository.findById(savedRequest.getId()).orElseThrow();
        assertEquals(1, updatedRequest.getUnitsFulfilled());
        assertEquals("FULFILLED", updatedRequest.getStatus());

        mockMvc.perform(delete("/api/dispatches/" + dispatchId))
                .andExpect(status().isNoContent());
    }

    private Donor saveDonor(String name, String bloodGroup, String city, boolean available, LocalDate lastDonation) {
        return saveDonor(name, bloodGroup, city, available, lastDonation, 0);
    }

    private Donor saveDonor(
            String name,
            String bloodGroup,
            String city,
            boolean available,
            LocalDate lastDonation,
            int donationCount) {
        Donor donor = new Donor();
        donor.setName(name);
        donor.setBloodGroup(bloodGroup);
        donor.setPhone("555-0199");
        donor.setCity(city);
        donor.setAvailable(available);
        donor.setLastDonationDate(lastDonation);
        donor.setDonationCount(donationCount);
        return donorRepository.save(donor);
    }

    private static Long extractId(MvcResult result) throws Exception {
        String body = result.getResponse().getContentAsString();
        String marker = "\"id\":";
        int start = body.indexOf(marker) + marker.length();
        int end = start;
        while (end < body.length() && Character.isDigit(body.charAt(end))) {
            end++;
        }
        return Long.valueOf(body.substring(start, end));
    }
}
