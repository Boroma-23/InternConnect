package com.internconnect;

import com.internconnect.common.ClientIpResolver;
import com.internconnect.config.AppProperties;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;

import static org.junit.jupiter.api.Assertions.*;

class ClientIpResolverTest {

    private static AppProperties props(boolean trustForwarded, String position) {
        AppProperties p = new AppProperties();
        p.getNetwork().setTrustForwardedFor(trustForwarded);
        p.getNetwork().setForwardedForPosition(position);
        return p;
    }

    @Test
    void usesTheFirstEntryBecauseRenderOverwritesItWithTheRealClient() {
        MockHttpServletRequest req = new MockHttpServletRequest();
        req.setRemoteAddr("10.0.0.7");
        req.addHeader("X-Forwarded-For", "203.0.113.9");
        assertEquals("203.0.113.9", ClientIpResolver.resolve(req, props(true, "first")));
    }

    @Test
    void appendOnlyProxyModeReadsTheRightMostEntry() {
        MockHttpServletRequest req = new MockHttpServletRequest();
        req.setRemoteAddr("10.0.0.7");
        req.addHeader("X-Forwarded-For", "1.2.3.4, 203.0.113.9");
        assertEquals("203.0.113.9", ClientIpResolver.resolve(req, props(true, "last")));
    }

    @Test
    void fallsBackToSocketAddressWhenProxyIsNotTrusted() {
        MockHttpServletRequest req = new MockHttpServletRequest();
        req.setRemoteAddr("198.51.100.4");
        req.addHeader("X-Forwarded-For", "203.0.113.9");
        assertEquals("198.51.100.4", ClientIpResolver.resolve(req, props(false, "first")));
    }

    @Test
    void ignoresSpoofedOrMalformedHeaderValues() {
        MockHttpServletRequest req = new MockHttpServletRequest();
        req.setRemoteAddr("198.51.100.4");
        req.addHeader("X-Forwarded-For", "not-an-ip, <script>alert(1)</script>, 999.1.1.1");
        assertEquals("198.51.100.4", ClientIpResolver.resolve(req, props(true, "first")));
    }

    @Test
    void readsEveryHeaderInstanceNotJustTheFirst() {
        MockHttpServletRequest req = new MockHttpServletRequest();
        req.setRemoteAddr("10.0.0.7");
        req.addHeader("X-Forwarded-For", "not-an-ip");
        req.addHeader("X-Forwarded-For", "203.0.113.9");
        assertEquals("203.0.113.9", ClientIpResolver.resolve(req, props(true, "first")));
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
        assertEquals("unknown", ClientIpResolver.resolve(req, props(false, "first")));
    }
}
