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
        int limit = isSensitive ? AUTH_LIMIT_PER_MIN : GENERAL_LIMIT_PER_MIN;
        // Keyed on the real client address: behind a proxy the socket address is the proxy itself,
        // which would put every caller in one bucket.
        String key = ClientIpResolver.resolve(req, props) + "|" + (isSensitive ? "AUTH" : "GEN");
        long minute = Instant.now().getEpochSecond() / 60;
        if (minute != lastPrunedMinute) {
            lastPrunedMinute = minute;
            buckets.entrySet().removeIf(e -> e.getValue().minute < minute);
        }

        Bucket bucket = buckets.compute(key, (k, existing) -> {
            if (existing == null || existing.minute != minute) return new Bucket(minute, 1);
            existing.count++;
            return existing;
        });

        if (bucket.count > limit) {
            res.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            res.setContentType("application/json");
            res.getWriter().write("{\"success\":false,\"errorCode\":\"RATE_LIMITED\",\"message\":\"Too many requests. Please slow down and try again.\"}");
            return;
        }
        chain.doFilter(req, res);
    }

    private static final class Bucket {
        final long minute;
        int count;
        Bucket(long minute, int count) { this.minute = minute; this.count = count; }
    }
}
