package com.internconnect;

import com.internconnect.common.ClientIpResolver;
import com.internconnect.config.AppProperties;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;

import static org.junit.jupiter.api.Assertions.*;

class ClientIpResolverTest {

    private static AppProperties props(boolean trustForwarded) {
        AppProperties p = new AppProperties();
        p.getNetwork().setTrustForwardedFor(trustForwarded);
        return p;
    }

    @Test
    void usesForwardedForWhenProxyIsTrusted() {
        MockHttpServletRequest req = new MockHttpServletRequest();
        req.setRemoteAddr("10.0.0.7");
        req.addHeader("X-Forwarded-For", "203.0.113.9");
        assertEquals("203.0.113.9", ClientIpResolver.resolve(req, props(true)));
    }

    @Test
    void takesLeftMostAddressOfAChain() {
        MockHttpServletRequest req = new MockHttpServletRequest();
        req.setRemoteAddr("10.0.0.7");
        req.addHeader("X-Forwarded-For", "203.0.113.9, 70.41.3.18, 150.172.238.178");
        assertEquals("203.0.113.9", ClientIpResolver.resolve(req, props(true)));
    }

    @Test
    void fallsBackToSocketAddressWhenProxyIsNotTrusted() {
        MockHttpServletRequest req = new MockHttpServletRequest();
        req.setRemoteAddr("198.51.100.4");
        req.addHeader("X-Forwarded-For", "203.0.113.9");
        assertEquals("198.51.100.4", ClientIpResolver.resolve(req, props(false)));
    }

    @Test
    void ignoresSpoofedOrMalformedHeaderValues() {
        MockHttpServletRequest req = new MockHttpServletRequest();
        req.setRemoteAddr("198.51.100.4");
        req.addHeader("X-Forwarded-For", "not-an-ip, <script>alert(1)</script>, 999.1.1.1");
        assertEquals("198.51.100.4", ClientIpResolver.resolve(req, props(true)));
    }

    @Test
    void skipsUnusableEntriesAndUsesTheFirstRealAddress() {
        assertEquals("203.0.113.9", ClientIpResolver.firstValidAddress("unknown, 203.0.113.9"));
    }

    @Test
    void acceptsValidIpv6AndRejectsAmbiguousForms() {
        assertTrue(ClientIpResolver.isValidAddress("2001:db8::1"));
        assertTrue(ClientIpResolver.isValidAddress("::1"));
        assertFalse(ClientIpResolver.isValidAddress("2001:db8::1::2"));
        assertFalse(ClientIpResolver.isValidAddress(""));
    }

    @Test
    void neverReturnsBlank() {
        MockHttpServletRequest req = new MockHttpServletRequest();
        req.setRemoteAddr("");
        assertEquals("unknown", ClientIpResolver.resolve(req, props(false)));
    }
}
