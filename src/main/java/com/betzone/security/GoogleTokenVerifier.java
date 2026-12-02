package com.betzone.security;

import com.betzone.exception.ConnexionGoogleException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.Map;

/**
 * Vérifie un ID token Google (flux OAuth2 / OpenID Connect côté Angular avec Google Identity Services)
 * auprès de l'endpoint officiel tokeninfo, puis contrôle l'audience (notre identifiant client).
 */
@Component
public class GoogleTokenVerifier {

    public record GoogleProfile(String email, String prenom, String nom) {
    }

    private final String clientId;
    private final RestClient rest = RestClient.create();

    public GoogleTokenVerifier(@Value("${google.client-id:}") String clientId) {
        this.clientId = clientId;
    }

    public GoogleProfile verifier(String idToken) {
        if (clientId == null || clientId.isBlank()) {
            throw new ConnexionGoogleException(HttpStatus.SERVICE_UNAVAILABLE,
                    "La connexion Google n'est pas configurée sur ce serveur.");
        }
        Map<String, Object> body;
        try {
            body = rest.get()
                    .uri("https://oauth2.googleapis.com/tokeninfo?id_token={t}", idToken)
                    .retrieve()
                    .body(new ParameterizedTypeReference<Map<String, Object>>() {
                    });
        } catch (RestClientException e) {
            throw new ConnexionGoogleException(HttpStatus.UNAUTHORIZED, "Jeton Google invalide ou expiré.");
        }
        if (body == null || !clientId.equals(body.get("aud"))) {
            throw new ConnexionGoogleException(HttpStatus.UNAUTHORIZED, "Jeton Google non destiné à cette application.");
        }
        if (!"true".equals(String.valueOf(body.get("email_verified")))) {
            throw new ConnexionGoogleException(HttpStatus.UNAUTHORIZED, "L'email du compte Google n'est pas vérifié.");
        }
        String email = String.valueOf(body.get("email"));
        String prenom = body.get("given_name") != null ? String.valueOf(body.get("given_name")) : email.split("@")[0];
        String nom = body.get("family_name") != null ? String.valueOf(body.get("family_name")) : "-";
        return new GoogleProfile(email.toLowerCase(), prenom, nom);
    }
}
