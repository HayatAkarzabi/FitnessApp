package com.example.gateway.user;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {
    private final WebClient userServiceWebClient;

    public boolean validateUser(String userId) {
        log.info("🔍 Validation de l'utilisateur: {}", userId);

        try {
            // ✅ CORRECTION : Utilise le service name Eureka au lieu de localhost
            return userServiceWebClient.get()
                    .uri("/api/users/{userId}/validate", userId) // ✅ URL relative
                    .retrieve()
                    .bodyToMono(Boolean.class)
                    .block();

        } catch (WebClientResponseException e) {
            if (e.getStatusCode() == HttpStatus.NOT_FOUND) {
                log.error("❌ Utilisateur non trouvé: {}", userId);
                throw new RuntimeException("User not found: " + userId);
            } else if (e.getStatusCode() == HttpStatus.BAD_REQUEST) {
                log.error("❌ Utilisateur invalide: {}", userId);
                throw new RuntimeException("Invalid user: " + userId);
            } else {
                log.error("❌ Erreur de validation: {} - {}", userId, e.getMessage());
                throw new RuntimeException("Error validating user: " + userId);
            }
        } catch (Exception e) {
            log.error("❌ Erreur connexion User Service: {}", e.getMessage());
            throw new RuntimeException("User Service unavailable: " + e.getMessage());
        }
    }
}