package com.internconnect.common;

import com.internconnect.config.AppProperties;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class RateLimitFilter extends OncePerRequestFilter {
    private static final int AUTH_LIMIT_PER_MIN = 25;
    private static final int GENERAL_LIMIT_PER_MIN = 180;
    // Platform-wide ceilings. These are the safety net that makes a spoofable forwarding header useless:
    // rotating the header can move a caller between per-client buckets, but not past these totals.
    private static final int AUTH_GLOBAL_LIMIT_PER_MIN = 3000;
    private static final int GENERAL_GLOBAL_LIMIT_PER_MIN = 20000;

    private final Map<String, Bucket> buckets = new ConcurrentHashMap<>();
    private final AppProperties props;
    private volatile long lastPrunedMinute = -1;

    public RateLimitFilter(AppProperties props) {
        this.props = props;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {
        String path = req.getRequestURI();
        // CORS preflights must never be rate limited: a 429 there breaks the real request before it is sent.
        if (!path.startsWith("/api/") || "OPTIONS".equalsIgnoreCase(req.getMethod())) {
            chain.doFilter(req, res);
            return;
        }
        boolean isSensitive = path.startsWith("/api/v1/auth/") || path.startsWith("/api/v1/language/french/");
        AppProperties.Network net = props != null ? props.getNetwork() : null;
        int limit = isSensitive
                ? (net != null ? net.getAuthPerMinute() : AUTH_LIMIT_PER_MIN)
                : (net != null ? net.getGeneralPerMinute() : GENERAL_LIMIT_PER_MIN);
        int globalLimit = isSensitive
                ? (net != null ? net.getAuthGlobalPerMinute() : AUTH_GLOBAL_LIMIT_PER_MIN)
                : (net != null ? net.getGeneralGlobalPerMinute() : GENERAL_GLOBAL_LIMIT_PER_MIN);

        long minute = Instant.now().getEpochSecond() / 60;
        if (minute != lastPrunedMinute) {
            lastPrunedMinute = minute;
            buckets.entrySet().removeIf(e -> e.getValue().minute < minute);
        }

        String kind = isSensitive ? "AUTH" : "GEN";
        // Keyed on the real client address: behind a proxy the socket address is the proxy itself,
        // which would put every caller in one bucket.
        Bucket perClient = increment(ClientIpResolver.resolve(req, props) + "|" + kind, minute);
        Bucket global = increment("GLOBAL|" + kind, minute);

        if (perClient.count > limit || global.count > globalLimit) {
            res.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            res.setContentType("application/json");
            res.getWriter().write("{\"success\":false,\"errorCode\":\"RATE_LIMITED\",\"message\":\"Too many requests. Please slow down and try again.\"}");
            return;
        }
        chain.doFilter(req, res);
    }

    private Bucket increment(String key, long minute) {
        return buckets.compute(key, (k, existing) -> {
            if (existing == null || existing.minute != minute) return new Bucket(minute, 1);
            existing.count++;
            return existing;
        });
    }

    private static final class Bucket {
        final long minute;
        int count;
        Bucket(long minute, int count) { this.minute = minute; this.count = count; }
    }
}
