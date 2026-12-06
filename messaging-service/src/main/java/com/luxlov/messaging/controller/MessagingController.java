package com.luxlov.messaging.controller;

import com.luxlov.messaging.dto.*;
import com.luxlov.messaging.service.MessagingService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/messaging")
@CrossOrigin(origins = "*")
public class MessagingController {

    private final MessagingService messagingService;

    public MessagingController(MessagingService messagingService) {
        this.messagingService = messagingService;
    }

    @PostMapping("/bootstrap-match")
    public ResponseEntity<MessageResponse> bootstrapMatch(@RequestHeader(value = "Authorization", required = false) String token,
                                                          @RequestBody BootstrapMatchRequest request) {
        return ResponseEntity.ok(messagingService.bootstrapMatch(token, request));
    }

    @PostMapping("/send")
    public ResponseEntity<MessageResponse> sendMessage(@RequestHeader(value = "Authorization", required = false) String token,
                                                       @Valid @RequestBody SendMessageRequest request) {
        return ResponseEntity.ok(messagingService.sendMessage(token, request));
    }

    @GetMapping("/conversations")
    public ResponseEntity<List<ConversationResponse>> getConversations(
            @RequestHeader(value = "Authorization", required = false) String token) {
        return ResponseEntity.ok(messagingService.getConversations(token));
    }

    @GetMapping("/messages/{matchId}")
    public ResponseEntity<List<ChatMessageDto>> getMessages(
            @RequestHeader(value = "Authorization", required = false) String token,
            @PathVariable Long matchId,
            @RequestParam(required = false) Long lastMessageId) {
        return ResponseEntity.ok(messagingService.getMessages(token, matchId, lastMessageId));
    }

    @PutMapping("/messages/{messageId}/read")
    public ResponseEntity<MessageResponse> markAsRead(
            @RequestHeader(value = "Authorization", required = false) String token,
            @PathVariable Long messageId) {
        return ResponseEntity.ok(messagingService.markAsRead(token, messageId));
    }

    @GetMapping("/unread-count")
    public ResponseEntity<UnreadCountResponse> getUnreadCount(
            @RequestHeader(value = "Authorization", required = false) String token) {
        return ResponseEntity.ok(messagingService.getUnreadCount(token));
    }
}
