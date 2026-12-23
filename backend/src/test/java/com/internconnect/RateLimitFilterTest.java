package com.internconnect;

import com.internconnect.common.RateLimitFilter;
import com.internconnect.config.AppProperties;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.junit.jupiter.api.Assertions.*;

class RateLimitFilterTest {

    private static AppProperties props(int perMinute, int globalPerMinute) {
        AppProperties p = new AppProperties();
        p.getNetwork().setAuthPerMinute(perMinute);
        p.getNetwork().setGeneralPerMinute(perMinute);
        p.getNetwork().setAuthGlobalPerMinute(globalPerMinute);
        p.getNetwork().setGeneralGlobalPerMinute(globalPerMinute);
        return p;
    }

    private static MockHttpServletRequest request(String method, String uri, String forwardedFor) {
        MockHttpServletRequest req = new MockHttpServletRequest(method, uri);
        req.setRequestURI(uri);
        req.setRemoteAddr("10.0.0.7"); // the proxy, identical for every caller
        if (forwardedFor != null) req.addHeader("X-Forwarded-For", forwardedFor);
        return req;
    }

    private static boolean allowed(RateLimitFilter filter, MockHttpServletRequest req) throws Exception {
        MockHttpServletResponse res = new MockHttpServletResponse();
        MockFilterChain chain = new MockFilterChain();
        filter.doFilter(req, res, chain);
        if (res.getStatus() == 429) return false;
        return chain.getRequest() != null;
    }

    @Test
    void blocksARepeatedCallerAfterThePerClientLimit() throws Exception {
        RateLimitFilter filter = new RateLimitFilter(props(2, 1000));
        assertTrue(allowed(filter, request("POST", "/api/v1/auth/login", "203.0.113.9")));
        assertTrue(allowed(filter, request("POST", "/api/v1/auth/login", "203.0.113.9")));
        assertFalse(allowed(filter, request("POST", "/api/v1/auth/login", "203.0.113.9")));
    }

    @Test
    void keepsSeparateBucketsPerForwardedClient() throws Exception {
        RateLimitFilter filter = new RateLimitFilter(props(2, 1000));
        assertTrue(allowed(filter, request("POST", "/api/v1/auth/login", "203.0.113.9")));
        assertTrue(allowed(filter, request("POST", "/api/v1/auth/login", "203.0.113.9")));
        assertFalse(allowed(filter, request("POST", "/api/v1/auth/login", "203.0.113.9")));
        assertTrue(allowed(filter, request("POST", "/api/v1/auth/login", "198.51.100.4")));
    }

    @Test
    void rotatingTheForwardedHeaderCannotBypassTheGlobalCeiling() throws Exception {
        RateLimitFilter filter = new RateLimitFilter(props(50, 3));
        assertTrue(allowed(filter, request("POST", "/api/v1/auth/login", "203.0.113.1")));
        assertTrue(allowed(filter, request("POST", "/api/v1/auth/login", "203.0.113.2")));
        assertTrue(allowed(filter, request("POST", "/api/v1/auth/login", "203.0.113.3")));
        assertFalse(allowed(filter, request("POST", "/api/v1/auth/login", "203.0.113.4")));
    }

    @Test
    void malformedHeaderFallsBackToTheProxyAddressSoItIsStillCounted() throws Exception {
        RateLimitFilter filter = new RateLimitFilter(props(1, 1000));
        assertTrue(allowed(filter, request("POST", "/api/v1/auth/login", "garbage")));
        assertFalse(allowed(filter, request("POST", "/api/v1/auth/login", "garbage")));
    }

    @Test
    void neverLimitsCorsPreflight() throws Exception {
        RateLimitFilter filter = new RateLimitFilter(props(1, 1));
        assertTrue(allowed(filter, request("OPTIONS", "/api/v1/auth/login", "203.0.113.9")));
        assertTrue(allowed(filter, request("OPTIONS", "/api/v1/auth/login", "203.0.113.9")));
    }

    @Test
    void neverLimitsNonApiPaths() throws Exception {
        RateLimitFilter filter = new RateLimitFilter(props(1, 1));
        assertTrue(allowed(filter, request("GET", "/actuator/health", "203.0.113.9")));
        assertTrue(allowed(filter, request("GET", "/actuator/health", "203.0.113.9")));
    }
}
