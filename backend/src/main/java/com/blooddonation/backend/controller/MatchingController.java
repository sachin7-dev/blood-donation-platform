package com.blooddonation.backend.controller;

import com.blooddonation.backend.model.Donor;
import com.blooddonation.backend.service.MatchingService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/match")
public class MatchingController {

    private final MatchingService matchingService;

    public MatchingController(MatchingService matchingService) {
        this.matchingService = matchingService;
    }

    @GetMapping("/{bloodGroup}")
    public List<Donor> getMatches(
            @PathVariable String bloodGroup,
            @RequestParam(required = false) String city) {

        return matchingService.findMatchingDonors(bloodGroup, city);
    }
}
