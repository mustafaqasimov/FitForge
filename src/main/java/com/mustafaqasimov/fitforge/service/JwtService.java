package com.mustafaqasimov.fitforge.service;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.mustafaqasimov.fitforge.entity.entities.User;
import com.mustafaqasimov.fitforge.security.JwtProperties;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Service
public class JwtService {
    private static final String ISSUER = "fitforge";
    private final JwtProperties props;
    private final Algorithm primaryAlgorithm;
    private final JWTVerifier primaryVerifier;
    private final Map<String, JWTVerifier> verifiersByKid = new HashMap<>();

    public JwtService(JwtProperties props) {
        if (props.getSecret() == null || props.getSecret().length() < 32) {
            throw new IllegalStateException("app.security.jwt.secret must be at least 32 characters");
        }
        this.props = props;
        this.primaryAlgorithm = Algorithm.HMAC256(props.getSecret());
        this.primaryVerifier = JWT.require(primaryAlgorithm).withIssuer(ISSUER).build();

        String activeKid = (props.getKeyId() != null && !props.getKeyId().isBlank()) ? props.getKeyId() : "v1";
        verifiersByKid.put(activeKid, primaryVerifier);

        if (props.getPreviousSecret() != null && props.getPreviousSecret().length() >= 32
                && props.getPreviousKeyId() != null && !props.getPreviousKeyId().isBlank()) {
            Algorithm prevAlg = Algorithm.HMAC256(props.getPreviousSecret());
            verifiersByKid.put(props.getPreviousKeyId(), JWT.require(prevAlg).withIssuer(ISSUER).build());
        }
    }

    public String generateAccessToken(User user) {
        Instant now = Instant.now();
        String kid = (props.getKeyId() != null && !props.getKeyId().isBlank()) ? props.getKeyId() : "v1";
        return JWT.create()
                .withKeyId(kid)
                .withIssuer(ISSUER)
                .withSubject(user.getId().toString())
                .withClaim("role", user.getRole().name())
                .withClaim("ver", user.getTokenVersion() != null ? user.getTokenVersion() : 0)
                .withIssuedAt(now)
                .withExpiresAt(now.plus(props.getAccessTokenTtl()))
                .withJWTId(UUID.randomUUID().toString())
                .sign(primaryAlgorithm);
    }

    public Optional<DecodedJWT> verify(String token) {
        try {
            DecodedJWT unverified = JWT.decode(token);
            String kid = unverified.getKeyId();
            JWTVerifier verifier = (kid != null && verifiersByKid.containsKey(kid))
                    ? verifiersByKid.get(kid)
                    : primaryVerifier;
            return Optional.of(verifier.verify(token));
        } catch (JWTVerificationException e) {
            return Optional.empty();
        }
    }

    public long accessTokenTtlSeconds() {
        return props.getAccessTokenTtl().toSeconds();
    }
}
