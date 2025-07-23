package com.luxlov.messaging.controller;

import com.luxlov.messaging.dto.*;
import com.luxlov.messaging.service.MessagingService;
import com.luxlov.common.model.Message;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/messaging")
@CrossOrigin(origins = "*")
public class MessagingController {
    
    @Autowired
    private MessagingService messagingService;
    
    @PostMapping("/send")
    public ResponseEntity<MessageResponse> sendMessage(@RequestHeader("Authorization") String token,
                                                     @Valid @RequestBody SendMessageRequest request) {
        MessageResponse response = messagingService.sendMessage(token, request);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/conversations")
    public ResponseEntity<List<ConversationResponse>> getConversations(@RequestHeader("Authorization") String token) {
        List<ConversationResponse> conversations = messagingService.getConversations(token);
        return ResponseEntity.ok(conversations);
    }
    
    @GetMapping("/messages/{matchId}")
    public ResponseEntity<List<Message>> getMessages(@RequestHeader("Authorization") String token,
                                                   @PathVariable Long matchId,
                                                   @RequestParam(required = false) Long lastMessageId) {
        List<Message> messages = messagingService.getMessages(token, matchId, lastMessageId);
        return ResponseEntity.ok(messages);
    }
    
    @PutMapping("/messages/{messageId}/read")
    public ResponseEntity<MessageResponse> markAsRead(@RequestHeader("Authorization") String token,
                                                    @PathVariable Long messageId) {
        MessageResponse response = messagingService.markAsRead(token, messageId);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/unread-count")
    public ResponseEntity<UnreadCountResponse> getUnreadCount(@RequestHeader("Authorization") String token) {
        UnreadCountResponse response = messagingService.getUnreadCount(token);
        return ResponseEntity.ok(response);
    }
} 