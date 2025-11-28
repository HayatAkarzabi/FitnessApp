package com.example.aiservice.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class RealGeminiAIService {

    private final WebClient webClient;
    private final String apiKey;

    public RealGeminiAIService(@Value("${gemini.api-key}") String apiKey) {
        this.apiKey = apiKey;
        this.webClient = WebClient.builder()
                .baseUrl("https://generativelanguage.googleapis.com/v1beta/models/gemini-pro:generateContent")
                .defaultHeader("Content-Type", "application/json")
                .build();
    }

    public String generateFitnessRecommendation(String userContext, String activityData) {
        String prompt = buildFrenchFitnessPrompt(userContext, activityData);

        try {
            Map<String, Object> requestBody = Map.of(
                    "contents", List.of(
                            Map.of("parts", List.of(
                                    Map.of("text", prompt)
                            ))
                    ),
                    "generationConfig", Map.of(
                            "temperature", 0.7,
                            "maxOutputTokens", 800
                    )
            );

            Map response = webClient.post()
                    .uri("?key=" + apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();

            return extractGeminiResponse(response);

        } catch (Exception e) {
            log.error("❌ Erreur API Gemini: {}", e.getMessage());
            return getFallbackRecommendation();
        }
    }

    private String buildFrenchFitnessPrompt(String userContext, String activityData) {
        return String.format("""
            Tu es un coach sportif expert français. Analyse cette activité fitness et donne des recommandations PERSONNALISÉES en français.
            
            CONTEXTE UTILISATEUR: %s
            DONNÉES ACTIVITÉ: %s
            
            Génère une réponse STRUCTURÉE avec ces sections:
            
            🎯 ANALYSE: [Analyse détaillée de la performance - 2-3 phrases]
            
            💪 CONSEILS PRATIQUES: 
            - [Conseil 1 spécifique et actionnable]
            - [Conseil 2 pour progresser] 
            - [Conseil 3 nutrition/santé]
            
            🚀 OBJECTIFS SMART:
            - [Objectif 1 réalisable pour la semaine prochaine]
            - [Objectif 2 à moyen terme]
            
            ⚠️ SÉCURITÉ: [Un conseil sécurité important]
            
            💫 MOTIVATION: [Une phrase motivante et positive]
            
            Sois précis, encourageant et professionnel.
            """, userContext, activityData);
    }

    @SuppressWarnings("unchecked")
    private String extractGeminiResponse(Map<String, Object> response) {
        try {
            List<Map<String, Object>> candidates = (List<Map<String, Object>>) response.get("candidates");
            if (candidates != null && !candidates.isEmpty()) {
                Map<String, Object> content = (Map<String, Object>) candidates.get(0).get("content");
                List<Map<String, Object>> parts = (List<Map<String, Object>>) content.get("parts");
                return (String) parts.get(0).get("text");
            }
        } catch (Exception e) {
            log.error("Erreur extraction réponse Gemini", e);
        }
        return getFallbackRecommendation();
    }

    private String getFallbackRecommendation() {
        return """
            🎯 ANALYSE: Excellente séance ! Votre régularité est remarquable.
            
            💪 CONSEILS PRATIQUES: 
            - Augmenter progressivement la durée de 10%
            - Varier les intensités (footing, fractionné)
            - Bien s'hydrater avant et après l'effort
            
            🚀 OBJECTIFS SMART:
            - Atteindre 50 minutes la semaine prochaine
            - Essayer une nouvelle activité complémentaire
            
            ⚠️ SÉCURITÉ: Écouter son corps et respecter les signes de fatigue
            
            💫 MOTIVATION: Chaque effort vous sculpte un peu plus !
            """;
    }
}