package com.luxlov.messaging.service;

import com.luxlov.common.model.Match;
import com.luxlov.common.model.Message;
import com.luxlov.common.model.User;
import com.luxlov.messaging.client.AuthClient;
import com.luxlov.messaging.client.MatchingClient;
import com.luxlov.messaging.dto.*;
import com.luxlov.messaging.repository.MessageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class MessagingService {
    @Autowired
    private MessageRepository messageRepository;
    @Autowired
    private AuthClient authClient;
    @Autowired
    private MatchingClient matchingClient;

    public MessageResponse sendMessage(String token, SendMessageRequest request) {
        User sender = getUserFromToken(token);
        if (sender == null) {
            return new MessageResponse(false, "Utilisateur non trouvé");
        }
        if (!matchingClient.isMatched(sender.getId(), request.getMatchId())) {
            return new MessageResponse(false, "Vous n'êtes pas matché avec cet utilisateur");
        }
        Message message = new Message();
        message.setMatch(new Match());
        message.getMatch().setId(request.getMatchId());
        message.setSender(sender);
        message.setContent(request.getContent());
        message.setType(request.getType());
        message.setMediaUrl(request.getMediaUrl());
        message.setStatus(Message.MessageStatus.SENT);
        message.setSentAt(LocalDateTime.now());
        messageRepository.save(message);
        return new MessageResponse(true, "Message envoyé");
    }

    public List<ConversationResponse> getConversations(String token) {
        User user = getUserFromToken(token);
        if (user == null) return List.of();
        // Récupérer tous les messages où l'utilisateur est impliqué
        List<Message> allMessages = messageRepository.findAll();
        Map<Long, List<Message>> messagesByMatch = allMessages.stream()
                .filter(m -> m.getMatch() != null)
                .collect(Collectors.groupingBy(m -> m.getMatch().getId()));
        List<ConversationResponse> conversations = new ArrayList<>();
        for (Map.Entry<Long, List<Message>> entry : messagesByMatch.entrySet()) {
            List<Message> msgs = entry.getValue();
            msgs.sort(Comparator.comparing(Message::getSentAt).reversed());
            Message lastMsg = msgs.get(0);
            int unread = (int) msgs.stream()
                    .filter(m -> !m.getSender().getId().equals(user.getId()) && m.getStatus() != Message.MessageStatus.READ)
                    .count();
            // Pour la démo, on ne récupère pas l'autre User complet
            User otherUser = new User();
            otherUser.setId(lastMsg.getSender().getId().equals(user.getId()) ? null : lastMsg.getSender().getId());
            conversations.add(new ConversationResponse(
                    entry.getKey(),
                    otherUser,
                    lastMsg.getContent(),
                    lastMsg.getSentAt().format(DateTimeFormatter.ISO_DATE_TIME),
                    unread,
                    lastMsg.getMatch().getStatus()
            ));
        }
        conversations.sort(Comparator.comparing(ConversationResponse::getLastMessageTime).reversed());
        return conversations;
    }

    public List<Message> getMessages(String token, Long matchId, Long lastMessageId) {
        User user = getUserFromToken(token);
        if (user == null) return List.of();
        if (lastMessageId != null) {
            return messageRepository.findByMatchAndIdGreaterThanOrderBySentAtAsc(new Match() {{ setId(matchId); }}, lastMessageId);
        } else {
            return messageRepository.findByMatchOrderBySentAtAsc(new Match() {{ setId(matchId); }});
        }
    }

    public MessageResponse markAsRead(String token, Long messageId) {
        User user = getUserFromToken(token);
        if (user == null) return new MessageResponse(false, "Utilisateur non trouvé");
        Optional<Message> msgOpt = messageRepository.findById(messageId);
        if (msgOpt.isEmpty()) return new MessageResponse(false, "Message introuvable");
        Message msg = msgOpt.get();
        if (!msg.getSender().getId().equals(user.getId())) {
            msg.setStatus(Message.MessageStatus.READ);
            msg.setReadAt(LocalDateTime.now());
            messageRepository.save(msg);
        }
        return new MessageResponse(true, "Message marqué comme lu");
    }

    public UnreadCountResponse getUnreadCount(String token) {
        User user = getUserFromToken(token);
        if (user == null) return new UnreadCountResponse(0, 0);
        List<Message> allMessages = messageRepository.findAll();
        int totalUnread = (int) allMessages.stream()
                .filter(m -> !m.getSender().getId().equals(user.getId()) && m.getStatus() != Message.MessageStatus.READ)
                .count();
        // Pour la démo, on ne filtre pas par matchId
        return new UnreadCountResponse(totalUnread, totalUnread);
    }

    private User getUserFromToken(String token) {
        try {
            return authClient.getProfile(token);
        } catch (Exception e) {
            return null;
        }
    }
} 