package com.mustafaqasimov.fitforge.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Instant;
import java.util.Arrays;
import java.util.Deque;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.stream.Collectors;

@Component
public class RateLimitingFilter extends OncePerRequestFilter {

    private static final int MAX_AUTH_REQUESTS_PER_MINUTE = 10;
    private static final int MAX_REFRESH_REQUESTS_PER_MINUTE = 20;
    private static final int MAX_AI_REQUESTS_PER_MINUTE = 8;
    private static final int MAX_TRACKED_BUCKETS = 10_000;
    private static final long WINDOW_MILLIS = 60_000L;

    private final Set<String> trustedProxies;
    private final ConcurrentHashMap<String, Deque<Long>> requestTimestamps = new ConcurrentHashMap<>();

    public RateLimitingFilter(
            @Value("${app.security.trusted-proxies:127.0.0.1,::1}") String trustedProxiesConfig) {
        this.trustedProxies = Arrays.stream(trustedProxiesConfig.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toUnmodifiableSet());
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        if ("GET".equalsIgnoreCase(request.getMethod())) {
            return !"/api/v1/dashboard/ai-coach".equals(path);
        }
        if (!"POST".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        return !("/api/v1/auth/login".equals(path)
                || "/api/v1/auth/register".equals(path)
                || "/api/v1/auth/refresh".equals(path)
                || "/api/v1/nutrition/analyze-photo".equals(path)
                || "/api/v1/nutrition/analyze-text".equals(path));
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String path = request.getRequestURI();
        String clientIp = extractClientIp(request);
        String bucketKey = path + ":" + clientIp;
        int limit = resolveLimitForPath(path);

        if (requestTimestamps.size() > MAX_TRACKED_BUCKETS) {
            pruneExpiredBuckets();
        }

        long now = Instant.now().toEpochMilli();
        Deque<Long> timestamps = requestTimestamps.computeIfAbsent(bucketKey, k -> new ConcurrentLinkedDeque<>());

        synchronized (timestamps) {
            while (!timestamps.isEmpty() && now - timestamps.peekFirst() > WINDOW_MILLIS) {
                timestamps.pollFirst();
            }
            if (timestamps.size() >= limit) {
                response.setStatus(429);
                response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                response.getWriter().write(
                        "{\"error\":{\"code\":\"RATE_LIMIT_EXCEEDED\",\"message\":\"Too many requests. Please try again later.\",\"details\":[]}}"
                );
                return;
            }
            timestamps.addLast(now);
        }

        filterChain.doFilter(request, response);
    }

    private int resolveLimitForPath(String path) {
        if ("/api/v1/nutrition/analyze-photo".equals(path)
                || "/api/v1/nutrition/analyze-text".equals(path)
                || "/api/v1/dashboard/ai-coach".equals(path)) {
            return MAX_AI_REQUESTS_PER_MINUTE;
        }
        if ("/api/v1/auth/refresh".equals(path)) {
            return MAX_REFRESH_REQUESTS_PER_MINUTE;
        }
        return MAX_AUTH_REQUESTS_PER_MINUTE;
    }

    public String extractClientIp(HttpServletRequest request) {
        String remoteAddr = request.getRemoteAddr() != null ? request.getRemoteAddr() : "unknown";
        if (trustedProxies.contains(remoteAddr) || isInternalProxyAddress(remoteAddr)) {
            String xff = request.getHeader("X-Forwarded-For");
            if (xff != null && !xff.isBlank()) {
                return xff.split(",")[0].trim();
            }
        }
        return remoteAddr;
    }

    private boolean isInternalProxyAddress(String ip) {
        if (ip == null) return false;
        return ip.startsWith("10.")
                || ip.startsWith("192.168.")
                || ip.startsWith("127.")
                || "::1".equals(ip)
                || "0:0:0:0:0:0:0:1".equals(ip)
                || is172PrivateRange(ip);
    }

    private boolean is172PrivateRange(String ip) {
        if (!ip.startsWith("172.")) return false;
        String[] parts = ip.split("\\.");
        if (parts.length < 2) return false;
        try {
            int secondOctet = Integer.parseInt(parts[1]);
            return secondOctet >= 16 && secondOctet <= 31;
        } catch (NumberFormatException ex) {
            return false;
        }
    }

    public void pruneExpiredBuckets() {
        long cutoff = Instant.now().toEpochMilli() - WINDOW_MILLIS;
        requestTimestamps.entrySet().removeIf(entry -> {
            Deque<Long> deque = entry.getValue();
            synchronized (deque) {
                while (!deque.isEmpty() && deque.peekFirst() < cutoff) {
                    deque.pollFirst();
                }
                return deque.isEmpty();
            }
        });
    }
}
