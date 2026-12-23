package com.internconnect;

import com.internconnect.auth.SessionRepository;
import com.internconnect.auth.UserRepository;
import com.internconnect.common.RateLimitFilter;
import com.internconnect.config.AppProperties;
import com.internconnect.config.JwtAuthFilter;
import com.internconnect.config.JwtService;
import com.internconnect.config.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Exercises the real SecurityFilterChain: which auth endpoints a caller may reach without a session,
 * and which paths still demand one.
 */
@WebMvcTest(
        controllers = AuthProbeController.class,
        excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE,
                classes = {JwtAuthFilter.class, RateLimitFilter.class}))
@Import({SecurityConfig.class, AuthEndpointAccessRulesTest.Beans.class})
class AuthEndpointAccessRulesTest {

    @Autowired
    MockMvc mvc;

    @TestConfiguration
    static class Beans {
        @Bean
        AppProperties appProperties() {
            return new AppProperties();
        }

        @Bean
        JwtAuthFilter jwtAuthFilter() {
            return new JwtAuthFilter(Mockito.mock(JwtService.class), Mockito.mock(UserRepository.class),
                    Mockito.mock(SessionRepository.class));
        }

        @Bean
        RateLimitFilter rateLimitFilter(AppProperties props) {
            return new RateLimitFilter(props);
        }
    }

    private static void expectDenied(ResultActions actions) throws Exception {
        actions.andExpect(result -> {
            int code = result.getResponse().getStatus();
            assertTrue(code == 401 || code == 403, "expected 401/403 but was " + code);
        });
    }

    @Test
    void theSevenPreSessionAuthEndpointsAreReachableWithoutASession() throws Exception {
        String[] paths = {
                "/api/v1/auth/register",
                "/api/v1/auth/login",
                "/api/v1/auth/login/verify-otp",
                "/api/v1/auth/refresh",
                "/api/v1/auth/logout",
                "/api/v1/auth/recovery/request",
                "/api/v1/auth/recovery/reset",
        };
        for (String path : paths) {
            mvc.perform(post(path)).andExpect(status().isOk());
        }
    }

    @Test
    void passwordChangeRequiresASession() throws Exception {
        expectDenied(mvc.perform(post("/api/v1/auth/password/change")));
    }

    @Test
    void adminEndpointsRejectAnonymousCallers() throws Exception {
        expectDenied(mvc.perform(get("/api/v1/admin/ping")));
    }

    @Test
    void otherApiEndpointsRequireAuthentication() throws Exception {
        expectDenied(mvc.perform(get("/api/v1/students/me")));
    }
}
