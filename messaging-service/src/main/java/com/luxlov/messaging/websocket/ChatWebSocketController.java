package com.luxlov.messaging.websocket;

import com.luxlov.messaging.dto.SendMessageRequest;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Controller;

@Controller
public class ChatWebSocketController {

    /**
     * Le chemin REST /send gère déjà la persistance + IA + broadcast STOMP.
     * Le WebSocket reste un no-op pour éviter les doubles envois.
     */
    @MessageMapping("/chat.sendMessage")
    public void sendMessage(@Payload SendMessageRequest request) {
        // intentional no-op
    }
}
