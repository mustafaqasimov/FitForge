package com.mustafaqasimov.fitforge.service;

import com.mustafaqasimov.fitforge.repository.RefreshTokenRepository;
import com.mustafaqasimov.fitforge.repository.RevokedAccessTokenRepository;
import com.mustafaqasimov.fitforge.security.RateLimitingFilter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Slf4j
@Component
@RequiredArgsConstructor
public class TokenCleanupJob {

    private final RefreshTokenRepository refreshTokenRepository;
    private final RevokedAccessTokenRepository revokedAccessTokenRepository;
    private final RateLimitingFilter rateLimitingFilter;

    @Scheduled(cron = "0 0 * * * *")
    @Transactional
    public void cleanupExpiredTokens() {
        Instant now = Instant.now();
        int deletedAccess = revokedAccessTokenRepository.deleteExpiredBefore(now);
        int deletedRefresh = refreshTokenRepository.deleteExpiredOrRevokedBefore(now.minus(1, ChronoUnit.DAYS));
        rateLimitingFilter.pruneExpiredBuckets();

        if (deletedAccess > 0 || deletedRefresh > 0) {
            log.info("Token cleanup completed: removed {} expired access tokens and {} stale refresh tokens",
                    deletedAccess, deletedRefresh);
        }
    }
}
