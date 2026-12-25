package com.mustafaqasimov.fitforge.security;

import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RateLimitingFilterTest {

    private final RateLimitingFilter filter = new RateLimitingFilter("127.0.0.1,::1");

    @Test
    void extractsClientIpFromInternalCloudProxyOnly() {
        MockHttpServletRequest internalProxyReq = new MockHttpServletRequest("POST", "/api/v1/auth/login");
        internalProxyReq.setRemoteAddr("10.0.1.25");
        internalProxyReq.addHeader("X-Forwarded-For", "203.0.113.42, 10.0.1.25");
        assertEquals("203.0.113.42", filter.extractClientIp(internalProxyReq));

        MockHttpServletRequest externalSpoofReq = new MockHttpServletRequest("POST", "/api/v1/auth/login");
        externalSpoofReq.setRemoteAddr("198.51.100.99");
        externalSpoofReq.addHeader("X-Forwarded-For", "1.2.3.4");
        assertEquals("198.51.100.99", filter.extractClientIp(externalSpoofReq));
    }

    @Test
    void rateLimitsAiPhotoAnalysisAfterEightRequests() throws Exception {
        FilterChain chain = (req, res) -> {};
        for (int i = 0; i < 8; i++) {
            MockHttpServletRequest req = new MockHttpServletRequest("POST", "/api/v1/nutrition/analyze-photo");
            req.setRemoteAddr("203.0.113.55");
            MockHttpServletResponse res = new MockHttpServletResponse();
            filter.doFilter(req, res, chain);
            assertEquals(200, res.getStatus());
        }

        MockHttpServletRequest blockedReq = new MockHttpServletRequest("POST", "/api/v1/nutrition/analyze-photo");
        blockedReq.setRemoteAddr("203.0.113.55");
        MockHttpServletResponse blockedRes = new MockHttpServletResponse();
        filter.doFilter(blockedReq, blockedRes, chain);
        assertEquals(429, blockedRes.getStatus());
    }

    @Test
    void filtersRefreshAndAiAnalyzeButSkipsHealthGet() {
        MockHttpServletRequest refreshReq = new MockHttpServletRequest("POST", "/api/v1/auth/refresh");
        assertFalse(filter.shouldNotFilter(refreshReq));

        MockHttpServletRequest healthReq = new MockHttpServletRequest("GET", "/api/v1/health");
        assertTrue(filter.shouldNotFilter(healthReq));
    }
}
