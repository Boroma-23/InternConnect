package com.internconnect.common;

import com.internconnect.config.AppProperties;
import jakarta.servlet.http.HttpServletRequest;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Resolves the originating client address used for rate limiting, audit logs and login history.
 *
 * <p>Behind a managed proxy (Render, nginx, a cloud load balancer) {@code getRemoteAddr()} returns the
 * proxy's own address for every request. That collapses every caller into a single rate-limit bucket and
 * makes audit/login-history rows meaningless. When {@code app.network.trust-forwarded-for} is enabled the
 * left-most address the proxy reports is used instead.</p>
 *
 * <p>The proxy MUST overwrite the header with the real peer address. Never enable this when the backend
 * is reachable directly, because a caller could then choose its own rate-limit bucket.</p>
 */
public final class ClientIpResolver {
    public static final String UNKNOWN = "unknown";
    private static final int MAX_ADDRESS_LENGTH = 45; // longest textual IPv6 form
    private static final Pattern IPV4 = Pattern.compile("^(\\d{1,3})\\.(\\d{1,3})\\.(\\d{1,3})\\.(\\d{1,3})$");
    private static final Pattern IPV6 = Pattern.compile("^[0-9a-fA-F:.]+$");
    private static final String DEFAULT_HEADER = "X-Forwarded-For";

    private ClientIpResolver() {}

    public static String resolve(HttpServletRequest request, AppProperties props) {
        if (request == null) return UNKNOWN;
        if (props != null && props.getNetwork() != null && props.getNetwork().isTrustForwardedFor()) {
            String headerName = props.getNetwork().getForwardedForHeader();
            if (headerName == null || headerName.isBlank()) headerName = DEFAULT_HEADER;
            String fromHeader = firstValidAddress(request.getHeader(headerName));
            if (fromHeader != null) return fromHeader;
        }
        return normalize(request.getRemoteAddr());
    }

    /** Returns the left-most syntactically valid address in a Forwarded-For style header, or null. */
    public static String firstValidAddress(String headerValue) {
        if (headerValue == null || headerValue.isBlank()) return null;
        for (String part : headerValue.split(",")) {
            String candidate = part.trim();
            if (isValidAddress(candidate)) return candidate;
        }
        return null;
    }

    /** Accepts only IP literals, so an untrusted header can never inject arbitrary text into logs. */
    public static boolean isValidAddress(String value) {
        if (value == null) return false;
        String v = value.trim();
        if (v.isEmpty() || v.length() > MAX_ADDRESS_LENGTH) return false;
        Matcher m = IPV4.matcher(v);
        if (m.matches()) {
            for (int i = 1; i <= 4; i++) {
                if (Integer.parseInt(m.group(i)) > 255) return false;
            }
            return true;
        }
        if (!v.contains(":") || !IPV6.matcher(v).matches()) return false;
        return v.split("::", -1).length <= 2;
    }

    private static String normalize(String address) {
        if (address == null || address.isBlank()) return UNKNOWN;
        String v = address.trim();
        return v.length() > MAX_ADDRESS_LENGTH ? UNKNOWN : v;
    }
}
