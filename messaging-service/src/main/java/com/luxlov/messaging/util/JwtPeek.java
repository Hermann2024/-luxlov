package com.luxlov.messaging.util;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

public final class JwtPeek {
    private static final ObjectMapper MAPPER = new ObjectMapper();

    private JwtPeek() {}

    public static Long userId(String authorizationHeader) {
        try {
            if (authorizationHeader == null || authorizationHeader.isBlank()) {
                return null;
            }
            String token = authorizationHeader.startsWith("Bearer ")
                    ? authorizationHeader.substring(7).trim()
                    : authorizationHeader.trim();
            String[] parts = token.split("\\.");
            if (parts.length < 2) {
                return null;
            }
            byte[] decoded = Base64.getUrlDecoder().decode(parts[1]);
            JsonNode node = MAPPER.readTree(new String(decoded, StandardCharsets.UTF_8));
            if (node.has("userId")) {
                return node.get("userId").asLong();
            }
            return null;
        } catch (Exception e) {
            return null;
        }
    }

    public static String email(String authorizationHeader) {
        try {
            if (authorizationHeader == null) {
                return null;
            }
            String token = authorizationHeader.startsWith("Bearer ")
                    ? authorizationHeader.substring(7).trim()
                    : authorizationHeader.trim();
            String[] parts = token.split("\\.");
            if (parts.length < 2) {
                return null;
            }
            byte[] decoded = Base64.getUrlDecoder().decode(parts[1]);
            JsonNode node = MAPPER.readTree(new String(decoded, StandardCharsets.UTF_8));
            if (node.has("email")) {
                return node.get("email").asText();
            }
            if (node.has("sub")) {
                return node.get("sub").asText();
            }
            return null;
        } catch (Exception e) {
            return null;
        }
    }
}
