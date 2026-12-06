package com.luxlov.matching.service;

import com.luxlov.common.model.Match;
import com.luxlov.matching.catalog.FemaleProfileCatalog;
import com.luxlov.matching.dto.MatchingStats;
import com.luxlov.matching.dto.MessageResponse;
import com.luxlov.matching.dto.ProfileCard;
import com.luxlov.matching.dto.SwipeRequest;
import com.luxlov.matching.dto.SwipeResponse;
import com.luxlov.matching.dto.UnmatchRequest;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class MatchingService {

    private final FemaleProfileCatalog catalog;
    private final AtomicInteger likes = new AtomicInteger();
    private final AtomicInteger dislikes = new AtomicInteger();
    private final AtomicInteger matches = new AtomicInteger();
    private final AtomicInteger superLikes = new AtomicInteger();
    /** profileId → set of human user keys (token hash / anonymous) for demo is-matched */
    private final Map<Long, Set<String>> matchedPairs = new ConcurrentHashMap<>();

    public MatchingService(FemaleProfileCatalog catalog) {
        this.catalog = catalog;
    }

    public boolean isMatched(Long userId1, Long userId2) {
        if (userId1 == null || userId2 == null) {
            return false;
        }
        // Convention démo : matchId / peer = profil féminin 201–260
        long profileId = userId2 >= 201 && userId2 <= 260 ? userId2 : userId1;
        long humanId = profileId == userId2 ? userId1 : userId2;
        Set<String> humans = matchedPairs.get(profileId);
        if (humans == null) {
            // tolérant pour le chat démo IA
            return profileId >= 201 && profileId <= 260;
        }
        return humans.contains(String.valueOf(humanId)) || humans.contains("*");
    }

    public List<ProfileCard> getProfiles(String token, int page, int size) {
        return getProfiles(token, page, size, null, null);
    }

    public List<ProfileCard> getProfiles(String token, int page, int size, Double lat, Double lng) {
        List<ProfileCard> all = (lat != null && lng != null)
                ? catalog.allLockedNear(lat, lng)
                : catalog.allLocked();
        int from = Math.max(0, page * size);
        if (from >= all.size()) {
            return List.of();
        }
        int to = Math.min(all.size(), from + Math.max(1, size));
        return new ArrayList<>(all.subList(from, to));
    }

    public SwipeResponse swipe(String token, SwipeRequest request) {
        String type = request.getSwipeType() == null ? "LIKE" : request.getSwipeType().name();
        if ("DISLIKE".equals(type)) {
            dislikes.incrementAndGet();
            return new SwipeResponse(false, null, "Pass enregistré", true);
        }

        if ("SUPER_LIKE".equals(type)) {
            superLikes.incrementAndGet();
        } else {
            likes.incrementAndGet();
        }

        boolean isMatch = "SUPER_LIKE".equals(type) || ThreadLocalRandom.current().nextDouble() > 0.45;
        ProfileCard unlocked = null;
        if (isMatch && request.getTargetUserId() != null) {
            unlocked = catalog.unlock(request.getTargetUserId());
            matches.incrementAndGet();
            matchedPairs
                    .computeIfAbsent(request.getTargetUserId(), id -> ConcurrentHashMap.newKeySet())
                    .add("*");
            // Photos restent non reconnaissables côté deck : on ne déverrouille PAS le flou public
            if (unlocked != null) {
                unlocked.setPhotosLocked(true);
            }
        }

        String message = isMatch ? "C’est un match — elle va t’écrire…" : "Like enregistré";
        return new SwipeResponse(isMatch, unlocked, message, true);
    }

    public List<Match> getMatches(String token) {
        return List.of();
    }

    public MessageResponse unmatch(String token, UnmatchRequest request) {
        return new MessageResponse("Unmatch effectué", true);
    }

    public MatchingStats getStats(String token) {
        MatchingStats stats = new MatchingStats();
        stats.setTotalLikes(likes.get());
        stats.setTotalDislikes(dislikes.get());
        stats.setTotalMatches(matches.get());
        stats.setTotalSuperLikes(superLikes.get());
        stats.setRemainingSuperLikes(Math.max(0, 5 - superLikes.get()));
        return stats;
    }
}
