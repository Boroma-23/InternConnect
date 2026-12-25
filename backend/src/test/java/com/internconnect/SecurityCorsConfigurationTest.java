package com.internconnect;

import com.internconnect.config.AppProperties;
import com.internconnect.config.SecurityConfig;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.cors.CorsConfiguration;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SecurityCorsConfigurationTest {

    @Test
    void allowsDeviceFingerprintHeaderOnCrossOriginRequests() {
        SecurityConfig config = new SecurityConfig(null, null, new AppProperties());
        HttpServletRequest request = new MockHttpServletRequest("OPTIONS", "/api/v1/auth/login");

        CorsConfiguration cors = config.corsSource().getCorsConfiguration(request);

        assertNotNull(cors);
        assertTrue(cors.getAllowedHeaders().contains("X-Device-Fingerprint"));
        assertTrue(cors.getAllowedMethods().contains("OPTIONS"));
    }
}
