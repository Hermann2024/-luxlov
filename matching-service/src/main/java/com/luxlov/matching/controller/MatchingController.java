package com.luxlov.matching.controller;

import com.luxlov.matching.dto.*;
import com.luxlov.matching.service.MatchingService;
import com.luxlov.common.model.Match;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/matching")
@CrossOrigin(origins = "*")
public class MatchingController {

    @Autowired
    private MatchingService matchingService;

    @GetMapping("/profiles")
    public ResponseEntity<List<ProfileCard>> getProfiles(@RequestHeader(value = "Authorization", required = false) String token,
                                                         @RequestParam(defaultValue = "0") int page,
                                                         @RequestParam(defaultValue = "40") int size,
                                                         @RequestParam(required = false) Double lat,
                                                         @RequestParam(required = false) Double lng) {
        return ResponseEntity.ok(matchingService.getProfiles(token, page, size, lat, lng));
    }

    @PostMapping("/swipe")
    public ResponseEntity<SwipeResponse> swipe(@RequestHeader(value = "Authorization", required = false) String token,
                                               @Valid @RequestBody SwipeRequest request) {
        return ResponseEntity.ok(matchingService.swipe(token, request));
    }

    @GetMapping("/matches")
    public ResponseEntity<List<Match>> getMatches(@RequestHeader(value = "Authorization", required = false) String token) {
        return ResponseEntity.ok(matchingService.getMatches(token));
    }

    @PostMapping("/unmatch")
    public ResponseEntity<MessageResponse> unmatch(@RequestHeader(value = "Authorization", required = false) String token,
                                                   @Valid @RequestBody UnmatchRequest request) {
        return ResponseEntity.ok(matchingService.unmatch(token, request));
    }

    @GetMapping("/stats")
    public ResponseEntity<MatchingStats> getStats(@RequestHeader(value = "Authorization", required = false) String token) {
        return ResponseEntity.ok(matchingService.getStats(token));
    }

    @GetMapping("/is-matched")
    public ResponseEntity<Boolean> isMatched(@RequestParam Long userId1, @RequestParam Long userId2) {
        return ResponseEntity.ok(matchingService.isMatched(userId1, userId2));
    }
}
