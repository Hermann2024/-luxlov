package com.luxlov.messaging.service;

import com.luxlov.common.model.Match;
import com.luxlov.common.model.User;
import com.luxlov.messaging.ai.AiCompanionService;
import com.luxlov.messaging.client.AuthClient;
import com.luxlov.messaging.dto.*;
import com.luxlov.messaging.model.MatchSession;
import com.luxlov.messaging.model.ThreadMessage;
import com.luxlov.messaging.repository.MatchSessionRepository;
import com.luxlov.messaging.repository.ThreadMessageRepository;
import com.luxlov.messaging.util.JwtPeek;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
@Transactional
public class MessagingService {

    private final ThreadMessageRepository threadMessageRepository;
    private final MatchSessionRepository matchSessionRepository;
    private final AuthClient authClient;
    private final AiCompanionService aiCompanionService;
    private final SimpMessagingTemplate messagingTemplate;
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(2);

    public MessagingService(ThreadMessageRepository threadMessageRepository,
                            MatchSessionRepository matchSessionRepository,
                            AuthClient authClient,
                            AiCompanionService aiCompanionService,
                            SimpMessagingTemplate messagingTemplate) {
        this.threadMessageRepository = threadMessageRepository;
        this.matchSessionRepository = matchSessionRepository;
        this.authClient = authClient;
        this.aiCompanionService = aiCompanionService;
        this.messagingTemplate = messagingTemplate;
    }

    public MessageResponse bootstrapMatch(String token, BootstrapMatchRequest request) {
        Long humanId = resolveUserId(token);
        if (humanId == null || request.getProfileId() == null) {
            return new MessageResponse(false, "Session invalide");
        }
        if (!isDemoProfile(request.getProfileId())) {
            return new MessageResponse(false, "Profil non supporté");
        }

        MatchSession session = ensureSession(humanId, request.getProfileId(), request);
        if (!session.isAiBootstrapped()) {
            scheduleAiOpener(session);
            session.setAiBootstrapped(true);
            matchSessionRepository.save(session);
        }
        return new MessageResponse(true, "Conversation ouverte — elle va t’écrire…");
    }

    public MessageResponse sendMessage(String token, SendMessageRequest request) {
        try {
            Long humanId = resolveUserId(token);
            if (humanId == null) {
                return new MessageResponse(false, "Utilisateur non trouvé");
            }
            if (request.getMatchId() == null) {
                return new MessageResponse(false, "matchId manquant");
            }

            Long profileId = resolveProfileId(request.getMatchId());
            if (profileId == null) {
                return new MessageResponse(false, "Pas de match actif");
            }

            MatchSession session = ensureSession(humanId, profileId, null);
            Long threadKey = session.getMatchId();

            ThreadMessage message = new ThreadMessage();
            message.setMatchId(threadKey);
            message.setSenderId(humanId);
            message.setSenderName("Toi");
            message.setContent(request.getContent() == null ? "" : request.getContent());
            message.setType(request.getType() == null ? "TEXT" : request.getType().name());
            message.setMediaUrl(request.getMediaUrl());
            message.setStatus("SENT");
            message.setSentAt(LocalDateTime.now());
            threadMessageRepository.save(message);

            broadcast(message, profileId);

            if (session.getProfileId() != null && isDemoProfile(session.getProfileId())) {
                scheduleAiReply(session, request.getContent());
            }
            return new MessageResponse(true, "Message envoyé");
        } catch (Exception e) {
            return new MessageResponse(false, "Envoi impossible: " + e.getMessage());
        }
    }

    public List<ConversationResponse> getConversations(String token) {
        Long humanId = resolveUserId(token);
        if (humanId == null) return List.of();

        List<MatchSession> sessions = matchSessionRepository.findByHumanUserIdOrderByMatchedAtDesc(humanId);
        List<ConversationResponse> out = new ArrayList<>();
        for (MatchSession s : sessions) {
            Long profileId = s.getProfileId() != null ? s.getProfileId() : resolveProfileId(s.getMatchId());
            List<ThreadMessage> msgs = loadThread(s);
            String last = msgs.isEmpty() ? "Elle va t’écrire…" : msgs.get(msgs.size() - 1).getContent();
            String lastTime = msgs.isEmpty()
                    ? (s.getMatchedAt() == null ? LocalDateTime.now() : s.getMatchedAt()).format(DateTimeFormatter.ISO_DATE_TIME)
                    : msgs.get(msgs.size() - 1).getSentAt().format(DateTimeFormatter.ISO_DATE_TIME);
            int unread = (int) msgs.stream()
                    .filter(m -> !Objects.equals(m.getSenderId(), humanId) && !"READ".equals(m.getStatus()))
                    .count();

            User other = new User();
            other.setId(profileId);
            other.setFirstName(s.getFirstName() == null ? "Match" : s.getFirstName());
            other.setLastName("");
            other.setProfilePicture(s.getProfilePicture());
            other.setCity(s.getCity());
            other.setBio(s.getBio());

            // FE navigue avec profileId (201–260)
            out.add(new ConversationResponse(
                    profileId,
                    other,
                    last,
                    lastTime,
                    unread,
                    Match.MatchStatus.MATCHED
            ));
        }
        return out;
    }

    public List<ChatMessageDto> getMessages(String token, Long matchId, Long lastMessageId) {
        Long humanId = resolveUserId(token);
        if (humanId == null) return List.of();

        Long profileId = resolveProfileId(matchId);
        if (profileId == null) return List.of();

        MatchSession session = matchSessionRepository.findByHumanUserIdAndProfileId(humanId, profileId)
                .or(() -> matchSessionRepository.findById(threadId(humanId, profileId)))
                .or(() -> matchSessionRepository.findById(profileId)
                        .filter(s -> Objects.equals(s.getHumanUserId(), humanId)))
                .orElse(null);
        if (session == null) {
            return List.of();
        }

        List<ThreadMessage> msgs = loadThread(session);
        if (lastMessageId != null) {
            msgs = msgs.stream().filter(m -> m.getId() != null && m.getId() > lastMessageId).collect(Collectors.toList());
        }
        Long apiMatchId = session.getProfileId() != null ? session.getProfileId() : profileId;
        return msgs.stream().map(m -> toDto(m, apiMatchId)).collect(Collectors.toList());
    }

    public MessageResponse markAsRead(String token, Long messageId) {
        Long humanId = resolveUserId(token);
        if (humanId == null) return new MessageResponse(false, "Utilisateur non trouvé");
        Optional<ThreadMessage> opt = threadMessageRepository.findById(messageId);
        if (opt.isEmpty()) return new MessageResponse(false, "Message introuvable");
        ThreadMessage msg = opt.get();
        if (!Objects.equals(msg.getSenderId(), humanId)) {
            msg.setStatus("READ");
            msg.setReadAt(LocalDateTime.now());
            threadMessageRepository.save(msg);
        }
        return new MessageResponse(true, "Message marqué comme lu");
    }

    public UnreadCountResponse getUnreadCount(String token) {
        Long humanId = resolveUserId(token);
        if (humanId == null) return new UnreadCountResponse(0, 0);
        List<MatchSession> sessions = matchSessionRepository.findByHumanUserIdOrderByMatchedAtDesc(humanId);
        int total = 0;
        for (MatchSession s : sessions) {
            total += (int) loadThread(s).stream()
                    .filter(m -> !Objects.equals(m.getSenderId(), humanId) && !"READ".equals(m.getStatus()))
                    .count();
        }
        return new UnreadCountResponse(total, total);
    }

    private MatchSession ensureSession(Long humanId, Long profileId, BootstrapMatchRequest request) {
        Long threadId = threadId(humanId, profileId);

        // Toujours réutiliser la session existante (human + profil) — ne jamais delete+insert
        // (ça casse uk_session_human_profile et renvoie HTTP 500 à l’envoi).
        MatchSession session = matchSessionRepository.findByHumanUserIdAndProfileId(humanId, profileId)
                .or(() -> matchSessionRepository.findById(threadId))
                .orElse(null);

        if (session == null) {
            session = new MatchSession();
            // Si l’ancien PK=profileId est libre, on le garde (URLs FE = profileId).
            // Sinon fil privé human*10000+profile.
            boolean profileKeyFree = matchSessionRepository.findById(profileId).isEmpty();
            session.setMatchId(profileKeyFree ? profileId : threadId);
            session.setHumanUserId(humanId);
            session.setProfileId(profileId);
            session.setFirstName(request != null && request.getFirstName() != null ? request.getFirstName() : "Elle");
            session.setOccupation(request != null ? request.getOccupation() : null);
            session.setCity(request != null ? request.getCity() : null);
            session.setBio(request != null ? request.getBio() : null);
            session.setInterests(request != null && request.getInterests() != null
                    ? String.join(", ", request.getInterests()) : "");
            session.setProfilePicture(request != null ? request.getProfilePicture() : null);
            session.setAiBootstrapped(false);
            matchSessionRepository.save(session);
            return session;
        }

        if (request != null) {
            if (request.getFirstName() != null) session.setFirstName(request.getFirstName());
            if (request.getOccupation() != null) session.setOccupation(request.getOccupation());
            if (request.getCity() != null) session.setCity(request.getCity());
            if (request.getBio() != null) session.setBio(request.getBio());
            if (request.getInterests() != null) session.setInterests(String.join(", ", request.getInterests()));
            if (request.getProfilePicture() != null) session.setProfilePicture(request.getProfilePicture());
            matchSessionRepository.save(session);
        }
        return session;
    }

    private List<ThreadMessage> loadThread(MatchSession session) {
        Long profileId = session.getProfileId();
        Long humanId = session.getHumanUserId();
        List<ThreadMessage> primary = threadMessageRepository.findByMatchIdOrderBySentAtAsc(session.getMatchId());

        // Ancien schéma: matchId = profileId partagé → ne garder que mon fil
        if (profileId != null && Objects.equals(session.getMatchId(), profileId)) {
            return primary.stream()
                    .filter(m -> Objects.equals(m.getSenderId(), humanId)
                            || Objects.equals(m.getSenderId(), profileId))
                    .collect(Collectors.toList());
        }

        if (!primary.isEmpty()) {
            return primary;
        }

        // Fallback: messages encore sous l’ancien matchId=profileId
        if (profileId != null) {
            return threadMessageRepository.findByMatchIdOrderBySentAtAsc(profileId).stream()
                    .filter(m -> Objects.equals(m.getSenderId(), humanId)
                            || Objects.equals(m.getSenderId(), profileId))
                    .collect(Collectors.toList());
        }
        return primary;
    }

    private void scheduleAiOpener(MatchSession session) {
        int delaySec = 2 + ThreadLocalRandom.current().nextInt(4);
        scheduler.schedule(() -> {
            try {
                String text = aiCompanionService.craftOpener(session);
                persistAiMessage(session, text);
            } catch (Exception ignored) {
            }
        }, delaySec, TimeUnit.SECONDS);
    }

    private void scheduleAiReply(MatchSession session, String humanText) {
        int delaySec = 2 + ThreadLocalRandom.current().nextInt(5);
        scheduler.schedule(() -> {
            try {
                List<ThreadMessage> history = loadThread(session);
                String text = aiCompanionService.craftReply(session, history, humanText);
                persistAiMessage(session, text);
                if (ThreadLocalRandom.current().nextDouble() < 0.28) {
                    scheduler.schedule(() -> {
                        try {
                            String follow = aiCompanionService.craftReply(session, loadThread(session), "");
                            if (follow != null && follow.length() < 80) {
                                persistAiMessage(session, follow);
                            }
                        } catch (Exception ignored) {
                        }
                    }, 2 + ThreadLocalRandom.current().nextInt(3), TimeUnit.SECONDS);
                }
            } catch (Exception ignored) {
            }
        }, delaySec, TimeUnit.SECONDS);
    }

    private void persistAiMessage(MatchSession session, String text) {
        if (text == null || text.isBlank()) {
            return;
        }
        ThreadMessage ai = new ThreadMessage();
        ai.setMatchId(session.getMatchId());
        ai.setSenderId(session.getProfileId());
        ai.setSenderName(session.getFirstName() == null ? "Elle" : session.getFirstName());
        ai.setContent(text.trim());
        ai.setType("TEXT");
        ai.setStatus("SENT");
        ai.setSentAt(LocalDateTime.now());
        threadMessageRepository.save(ai);
        Long profileId = session.getProfileId() != null ? session.getProfileId() : resolveProfileId(session.getMatchId());
        broadcast(ai, profileId);
    }

    private void broadcast(ThreadMessage message, Long profileIdForFe) {
        try {
            messagingTemplate.convertAndSend(
                    "/topic/conversation." + profileIdForFe,
                    toDto(message, profileIdForFe)
            );
        } catch (Exception ignored) {
        }
    }

    private ChatMessageDto toDto(ThreadMessage m, Long apiMatchId) {
        ChatMessageDto dto = new ChatMessageDto();
        dto.setId(m.getId());
        dto.setMatchId(apiMatchId != null ? apiMatchId : m.getMatchId());
        dto.setSenderId(m.getSenderId());
        dto.setSenderName(m.getSenderName());
        dto.setContent(m.getContent());
        dto.setType(m.getType());
        dto.setMediaUrl(m.getMediaUrl());
        dto.setStatus(m.getStatus());
        dto.setSentAt(m.getSentAt() == null ? null : m.getSentAt().format(DateTimeFormatter.ISO_DATE_TIME));
        return dto;
    }

    private Long resolveUserId(String token) {
        Long fromJwt = JwtPeek.userId(token);
        if (fromJwt != null) {
            return fromJwt;
        }
        try {
            User u = authClient.getProfile(token);
            return u == null ? null : u.getId();
        } catch (Exception e) {
            return null;
        }
    }

    /** matchId API = profileId (201–260) ou ancien id de session. */
    private static Long resolveProfileId(Long matchId) {
        if (matchId == null) return null;
        if (isDemoProfile(matchId)) return matchId;
        long mod = Math.floorMod(matchId, 10_000L);
        if (isDemoProfile(mod)) return mod;
        return null;
    }

    private static boolean isDemoProfile(long id) {
        return id >= 201 && id <= 260;
    }

    private static long threadId(long humanId, long profileId) {
        return humanId * 10_000L + profileId;
    }
}
