package com.luxlov.messaging.websocket;

import com.luxlov.common.model.Message;
import com.luxlov.messaging.dto.SendMessageRequest;
import com.luxlov.messaging.service.MessagingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

@Controller
public class ChatWebSocketController {
    @Autowired
    private MessagingService messagingService;
    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @MessageMapping("/chat.sendMessage")
    public void sendMessage(@Payload SendMessageRequest request) {
        // Ici, on suppose que le token est géré côté frontend (sécurité à renforcer en prod)
        // Pour la démo, on ne vérifie pas le token
        messagingService.sendMessage(null, request);
        // Diffuser le message à tous les abonnés de la conversation
        messagingTemplate.convertAndSend("/topic/conversation." + request.getMatchId(), request);
    }
} 