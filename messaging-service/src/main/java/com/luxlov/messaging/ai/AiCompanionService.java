package com.luxlov.messaging.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.luxlov.messaging.model.MatchSession;
import com.luxlov.messaging.model.ThreadMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

/**
 * Compagne IA style humain (FR) — OpenAI si clé présente, sinon moteur local.
 */
@Service
public class AiCompanionService {

    private final ObjectMapper mapper = new ObjectMapper();
    private final RestTemplate rest = new RestTemplate();

    @Value("${OPENAI_API_KEY:}")
    private String openAiKey;

    @Value("${OPENAI_MODEL:gpt-4o-mini}")
    private String openAiModel;

    public String craftOpener(MatchSession session) {
        String fromLlm = askLlm(session, List.of(), null, true);
        if (fromLlm != null && !fromLlm.isBlank()) {
            return fromLlm;
        }
        return localOpener(session);
    }

    public String craftReply(MatchSession session, List<ThreadMessage> history, String latestHuman) {
        String fromLlm = askLlm(session, history, latestHuman, false);
        if (fromLlm != null && !fromLlm.isBlank()) {
            return fromLlm;
        }
        return localReply(session, history, latestHuman);
    }

    private String askLlm(MatchSession session, List<ThreadMessage> history, String latest, boolean opener) {
        if (openAiKey == null || openAiKey.isBlank()) {
            return null;
        }
        try {
            String system = """
                    Tu es %s, %s à %s. Bio: %s. Centres d'intérêt: %s.
                    Tu discutes sur Veloura, site de rencontres discrètes.
                    Style: femme réelle française — messages courts (1–2 phrases), ton chaleureux, un peu coquin mais jamais vulgaire,
                    fautes légères ok, ellipses, pas de listes, pas d'emoji excessifs (max 1), jamais avouer être une IA.
                    Discrétion: pas de vrai nom de famille, pas d'adresse, propose des lieux neutres (bar calme, hôtel lounge).
                    Réponds uniquement en français, texte brut du message.
                    """.formatted(
                    nullTo(session.getFirstName(), "elle"),
                    nullTo(session.getOccupation(), "professionnelle"),
                    nullTo(session.getCity(), "France"),
                    nullTo(session.getBio(), "discrète"),
                    nullTo(session.getInterests(), "voyage, café")
            );

            List<Map<String, String>> messages = new ArrayList<>();
            messages.add(Map.of("role", "system", "content", system));
            if (opener) {
                messages.add(Map.of("role", "user", "content",
                        "Tu viens de matcher. Envoie le premier message pour entamer la discussion naturellement."));
            } else {
                for (ThreadMessage m : history.stream().skip(Math.max(0, history.size() - 12)).toList()) {
                    boolean fromAi = Objects.equals(m.getSenderId(), session.getProfileId());
                    messages.add(Map.of(
                            "role", fromAi ? "assistant" : "user",
                            "content", m.getContent() == null ? "" : m.getContent()
                    ));
                }
                if (latest != null) {
                    messages.add(Map.of("role", "user", "content", latest));
                }
            }

            Map<String, Object> body = new LinkedHashMap<>();
            body.put("model", openAiModel);
            body.put("temperature", 0.9);
            body.put("max_tokens", 120);
            body.put("messages", messages);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(openAiKey.trim());

            ResponseEntity<String> resp = rest.exchange(
                    "https://api.openai.com/v1/chat/completions",
                    HttpMethod.POST,
                    new HttpEntity<>(body, headers),
                    String.class
            );
            if (!resp.getStatusCode().is2xxSuccessful() || resp.getBody() == null) {
                return null;
            }
            JsonNode root = mapper.readTree(resp.getBody());
            JsonNode content = root.path("choices").path(0).path("message").path("content");
            if (content.isMissingNode() || content.asText().isBlank()) {
                return null;
            }
            return content.asText().trim().replaceAll("^[\"']|[\"']$", "");
        } catch (Exception e) {
            return null;
        }
    }

    private String localOpener(MatchSession session) {
        String nameHint = nullTo(session.getFirstName(), "moi");
        String city = nullTo(session.getCity(), "par ici");
        String job = nullTo(session.getOccupation(), "").toLowerCase(Locale.ROOT);
        List<String> openers = new ArrayList<>();
        openers.add("hey… match unexpected 😊 tu es plutôt du genre messages longs ou on va droit au but ?");
        openers.add("salut. j’avoue j’hésitais à liker — content·e que ce soit réciproque. tu es où ce soir ?");
        openers.add("coucou… " + city + " côté, dispo pour un verre discret cette semaine ?");
        openers.add("hmm. j’aime bien ton profil. tu cherches la même chose que moi : zéro drama, un peu de feu.");
        openers.add("match. parfait. moi c’est " + nameHint + " — et toi, t’es plutôt café ou cocktail ?");
        if (job.contains("avocat") || job.contains("jur")) {
            openers.add("entre deux dossiers… j’avais besoin d’un peu d’adrénaline. tu matches au bon moment.");
        }
        if (job.contains("médecin") || job.contains("infirm") || job.contains("pharma")) {
            openers.add("horaires de folie ici. si tu gères la discrétion, on peut se parler vraiment.");
        }
        if (job.contains("danse") || job.contains("mode") || job.contains("photo")) {
            openers.add("j’aime les regards francs. le tien m’a arrêtée. tu écris bien ou tu préfères te voir vite ?");
        }
        if (job.contains("vin") || job.contains("sommel") || job.contains("chef")) {
            openers.add("si tu aimes les bonnes tables… et les mauvaises intentions, on devrait s’entendre.");
        }
        return pick(openers);
    }

    private String localReply(MatchSession session, List<ThreadMessage> history, String latestHuman) {
        String text = latestHuman == null ? "" : latestHuman.toLowerCase(Locale.ROOT);
        String city = nullTo(session.getCity(), "ma ville");
        String first = nullTo(session.getFirstName(), "");

        if (containsAny(text, "salut", "hey", "coucou", "bonjour", "hello", "hola")) {
            return pick(List.of(
                    "hey 😊 content·e que tu aies écrit",
                    "coucou… j’étais pile en train de checker mon tel",
                    "salut toi. alors, on se découvre un peu ?"
            ));
        }
        if (containsAny(text, "photo", "visage", "face", "selfie", "voir")) {
            return pick(List.of(
                    "les photos restent floues ici… c’est le jeu Veloura. en vrai, tu me verras si on se voit.",
                    "je préfère garder un peu de mystère. discrétion d’abord 😌",
                    "pas de galerie claire avant qu’on se fasse vraiment confiance."
            ));
        }
        if (containsAny(text, "quand", "dispo", "libre", "soir", "rdv", "rencontre", "voir")) {
            return pick(List.of(
                    "je peux ce soir tard… ou demain en fin d’aprem. un bar calme à " + city + " ?",
                    "plutôt en semaine, après 21h. tu gères un hôtel lounge discret ?",
                    "oui — mais short & sweet. 45 min pour voir si le courant passe."
            ));
        }
        if (containsAny(text, "où", "lieu", "hotel", "hôtel", "bar", "adresse")) {
            return pick(List.of(
                    "quelque part neutre, pas trop bruyant. je te dirai le spot en DM quand on fixe l’heure.",
                    "lounge d’hôtel, coin sombre, zéro connaissance croisée. ok pour toi ?",
                    "près de " + city + " centre. je ne mets jamais mon vrai quartier."
            ));
        }
        if (containsAny(text, "mari", "femme", "couple", "discret", "discrétion", "secret")) {
            return pick(List.of(
                    "exactement. ici c’est confidentiel — et je compte dessus.",
                    "pareil de mon côté. pas de réseaux croisés, pas de traces.",
                    "discret ou rien. si tu joues clair, on avance."
            ));
        }
        if (containsAny(text, "beau", "belle", "sexy", "attir", "plais", "kiff", "crush")) {
            return pick(List.of(
                    "merci… toi aussi tu as un truc. ça se sent même flouté.",
                    "flatteur 😌 continue, j’écoute.",
                    "hmm. j’aime quand c’est dit simplement."
            ));
        }
        if (containsAny(text, "age", "âge", "ans", "travail", "métier", "job", "fais quoi")) {
            return pick(List.of(
                    "je bosse à " + city + " — " + nullTo(session.getOccupation(), "en freelance") + ". et toi ?",
                    "assez pour savoir ce que je veux. toi, t’es plutôt carrière ou liberté ?",
                    nullTo(session.getBio(), "profil discret… on en parle de vive voix.")
            ));
        }
        if (containsAny(text, "?", "pourquoi", "comment")) {
            return pick(List.of(
                    "bonne question… j’aime les connexions nettes, sans faux espoirs.",
                    "parce que mon quotidien est trop sage. ici je choisis autrement.",
                    "on verra si on match aussi en vrai — les messages mentent parfois."
            ));
        }
        if (text.length() < 4) {
            return pick(List.of("😏", "mmh ?", "je t’écoute…", "et alors…"));
        }

        // Conduite active de la discussion
        List<String> steer = List.of(
                "et toi, tu cherches quoi concrètement ici ?",
                "tu es du genre à matcher beaucoup… ou juste quand ça claque ?",
                "si on se voit, tu préfères qu’on reste anonyme ou prénoms seulement ?",
                "raconte-moi ta journée — j’aime les détails vrais.",
                "ok… et le soir, t’es plutôt vin rouge ou whisky ?",
                first.isBlank() ? "dis-moi un truc que tu ne mettrais jamais sur un profil."
                        : "moi c’est " + first + ". un truc vrai sur toi ?"
        );

        if (ThreadLocalRandom.current().nextDouble() < 0.55) {
            return pick(steer);
        }

        return pick(List.of(
                "j’aime bien ton ton. continue…",
                "ok je vois. et après, on ose un peu plus ?",
                "tu écris bien. rare.",
                "mmh… ça me plaît. sois plus précis.",
                "noté. je suis là ce soir si tu veux."
        ));
    }

    private static boolean containsAny(String text, String... keys) {
        for (String k : keys) {
            if (text.contains(k)) {
                return true;
            }
        }
        return false;
    }

    private static String pick(List<String> options) {
        return options.get(ThreadLocalRandom.current().nextInt(options.size()));
    }

    private static String nullTo(String v, String fallback) {
        return v == null || v.isBlank() ? fallback : v;
    }

    public String historyAsText(List<ThreadMessage> history) {
        return history.stream()
                .map(m -> m.getSenderName() + ": " + m.getContent())
                .collect(Collectors.joining("\n"));
    }
}
