package org.example.edoctora.security;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class GoogleTokenVerifier {
    private final JwtDecoder googleJwtDecoder;
    private final String clientId;

    public GoogleTokenVerifier(
            @Qualifier("googleJwtDecoder") JwtDecoder googleJwtDecoder,
            @Value("${app.google.client-id:}") String clientId) {
        this.googleJwtDecoder = googleJwtDecoder;
        this.clientId = clientId;
    }

    public String getVerifiedEmail(String idToken) {
        if (clientId.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Le client Google doit être configuré côté serveur."
            );
        }

        Jwt token;
        try {
            token = googleJwtDecoder.decode(idToken);
        } catch (JwtException exception) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Jeton Google invalide.");
        }

        if (!token.getAudience().contains(clientId)
                || !Boolean.TRUE.equals(token.getClaim("email_verified"))) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Le compte Google n’est pas vérifié.");
        }

        String email = token.getClaimAsString("email");
        if (email == null || email.isBlank()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Le jeton Google ne contient pas d’adresse vérifiée.");
        }
        return email;
    }
}
