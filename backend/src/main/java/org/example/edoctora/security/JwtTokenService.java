package org.example.edoctora.security;

import org.example.edoctora.dto.auth.SessionDto;
import org.example.edoctora.model.auth.User;
import org.example.edoctora.model.auth.UserGroups;
import org.example.edoctora.repository.auth.UserGroupsRepository;
import org.example.edoctora.repository.auth.UserRepository;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
public class JwtTokenService {
    private final JwtEncoder jwtEncoder;
    private final JwtDecoder jwtDecoder;
    private final UserRepository userRepository;
    private final UserGroupsRepository userGroupsRepository;
    private final long accessMinutes;
    private final long refreshDays;

    public JwtTokenService(
            JwtEncoder jwtEncoder,
            @Qualifier("applicationJwtDecoder") JwtDecoder jwtDecoder,
            UserRepository userRepository,
            UserGroupsRepository userGroupsRepository,
            @Value("${app.jwt.access-minutes}") long accessMinutes,
            @Value("${app.jwt.refresh-days}") long refreshDays) {
        this.jwtEncoder = jwtEncoder;
        this.jwtDecoder = jwtDecoder;
        this.userRepository = userRepository;
        this.userGroupsRepository = userGroupsRepository;
        this.accessMinutes = accessMinutes;
        this.refreshDays = refreshDays;
    }

    public SessionDto createSession(User user) {
        List<String> groups = getGroups(user);
        return new SessionDto(
                encode(user, groups, "access", Instant.now().plus(accessMinutes, ChronoUnit.MINUTES)),
                encode(user, groups, "refresh", Instant.now().plus(refreshDays, ChronoUnit.DAYS))
        );
    }

    public SessionDto renew(String refreshToken) {
        Jwt decoded;
        try {
            decoded = jwtDecoder.decode(refreshToken);
        } catch (JwtException exception) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Jeton de renouvellement invalide.");
        }

        if (!"refresh".equals(decoded.getClaimAsString("token_type"))) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Jeton de renouvellement invalide.");
        }

        Object userIdClaim = decoded.getClaim("user_id");
        Number userId = userIdClaim instanceof Number number ? number : null;
        if (userId == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Jeton de renouvellement invalide.");
        }

        User user = userRepository.findById(userId.intValue())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Compte introuvable."));
        if (!Boolean.TRUE.equals(user.getIsActive())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Ce compte est désactivé.");
        }
        return createSession(user);
    }

    public List<String> getGroups(User user) {
        List<UserGroups> memberships = userGroupsRepository.findByUser_Id(user.getId());
        Set<String> names = new LinkedHashSet<>();
        for (UserGroups membership : memberships) {
            names.add(membership.getGroup().getName());
        }
        return new ArrayList<>(names);
    }

    private String encode(User user, List<String> groups, String tokenType, Instant expiresAt) {
        List<String> roles = new ArrayList<>();
        for (String group : groups) {
            String role = group.trim().toUpperCase();
            roles.add(role.startsWith("ROLE_") ? role : "ROLE_" + role);
        }

        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("edoctora")
                .issuedAt(now)
                .expiresAt(expiresAt)
                .subject(user.getUsername())
                .claim("user_id", user.getId())
                .claim("groups", groups)
                .claim("roles", roles)
                .claim("token_type", tokenType)
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        return jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }
}
