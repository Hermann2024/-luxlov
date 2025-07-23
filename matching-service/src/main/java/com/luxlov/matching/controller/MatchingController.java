package com.luxlov.matching.controller;

import com.luxlov.matching.dto.*;
import com.luxlov.matching.service.MatchingService;
import com.luxlov.common.model.Match;
import com.luxlov.common.model.User;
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
    public ResponseEntity<List<User>> getProfiles(@RequestHeader("Authorization") String token,
                                                 @RequestParam(defaultValue = "0") int page,
                                                 @RequestParam(defaultValue = "10") int size) {
        List<User> profiles = matchingService.getProfiles(token, page, size);
        return ResponseEntity.ok(profiles);
    }
    
    @PostMapping("/swipe")
    public ResponseEntity<SwipeResponse> swipe(@RequestHeader("Authorization") String token,
                                             @Valid @RequestBody SwipeRequest request) {
        SwipeResponse response = matchingService.swipe(token, request);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/matches")
    public ResponseEntity<List<Match>> getMatches(@RequestHeader("Authorization") String token) {
        List<Match> matches = matchingService.getMatches(token);
        return ResponseEntity.ok(matches);
    }
    
    @PostMapping("/unmatch")
    public ResponseEntity<MessageResponse> unmatch(@RequestHeader("Authorization") String token,
                                                 @Valid @RequestBody UnmatchRequest request) {
        MessageResponse response = matchingService.unmatch(token, request);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/stats")
    public ResponseEntity<MatchingStats> getStats(@RequestHeader("Authorization") String token) {
        MatchingStats stats = matchingService.getStats(token);
        return ResponseEntity.ok(stats);
    }
} 