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
import java.util.Optional;
import java.util.UUID;

@Service
public class JwtService {
    private static final String ISSUER = "fitforge";
    private final JwtProperties props;
    private final Algorithm algorithm;
    private final JWTVerifier verifier;

    public JwtService(JwtProperties props) {
        if (props.getSecret() == null || props.getSecret().length() < 32)
            throw new IllegalStateException("app.security.jwt.secret must be at least 32 characters");
        this.props = props;
        this.algorithm = Algorithm.HMAC256(props.getSecret());
        this.verifier = JWT.require(algorithm).withIssuer(ISSUER).build();
    }

    public String generateAccessToken(User user) {
        Instant now = Instant.now();
        return JWT.create()
                .withIssuer(ISSUER)
                .withSubject(user.getId().toString())
                .withClaim("role", user.getRole().name())
                .withIssuedAt(now)
                .withExpiresAt(now.plus(props.getAccessTokenTtl()))
                .withJWTId(UUID.randomUUID().toString())
                .sign(algorithm);
    }

    public Optional<DecodedJWT> verify(String token) {
        try { return Optional.of(verifier.verify(token)); }
        catch (JWTVerificationException e) { return Optional.empty(); }
    }

    public long accessTokenTtlSeconds() { return props.getAccessTokenTtl().toSeconds(); }
}
