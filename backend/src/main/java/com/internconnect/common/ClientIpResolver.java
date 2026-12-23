package com.internconnect.common;

import com.internconnect.config.AppProperties;
import jakarta.servlet.http.HttpServletRequest;

import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Resolves the originating client address used for rate limiting, audit logs and login history.
 *
 * <p>Behind a proxy {@code getRemoteAddr()} returns the proxy's address for every request, which collapses
 * all callers into one rate-limit bucket. When {@code app.network.trust-forwarded-for} is enabled the
 * forwarding header is read instead.</p>
 *
 * <p>Header position matters for spoofing. Render documents that it sets the <em>first</em> entry to the real
 * client address (overwriting anything the client sent), so {@code first} is the default. If the deployment
 * ever moves behind a proxy that only <em>appends</em> the address it observed, switch to {@code last}:
 * an append-only proxy leaves a client-supplied value first, and reading it would let a caller choose its
 * own bucket. Only IP literals are accepted, so a crafted header can never inject text into audit records.</p>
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
        AppProperties.Network net = props != null ? props.getNetwork() : null;
        if (net != null && net.isTrustForwardedFor()) {
            String headerName = net.getForwardedForHeader();
            if (headerName == null || headerName.isBlank()) headerName = DEFAULT_HEADER;
            List<String> hops = readHops(request, headerName);
            boolean fromRight = "last".equalsIgnoreCase(net.getForwardedForPosition());
            if (fromRight) {
                for (int i = hops.size() - 1; i >= 0; i--) {
                    if (isValidAddress(hops.get(i))) return hops.get(i);
                }
            } else {
                for (String hop : hops) {
                    if (isValidAddress(hop)) return hop;
                }
            }
        }
        return normalize(request.getRemoteAddr());
    }

    /** Every value of the header, in order, split on commas. Multiple header instances are all included. */
    public static List<String> readHops(HttpServletRequest request, String headerName) {
        List<String> hops = new ArrayList<>();
        Enumeration<String> values = request.getHeaders(headerName);
        if (values == null) {
            String single = request.getHeader(headerName);
            if (single != null) values = java.util.Collections.enumeration(List.of(single));
        }
        while (values != null && values.hasMoreElements()) {
            String value = values.nextElement();
            if (value == null) continue;
            for (String part : value.split(",")) {
                String candidate = part.trim();
                if (!candidate.isEmpty()) hops.add(candidate);
            }
        }
        return hops;
    }

    /** Returns the left-most syntactically valid address in a Forwarded-For style value, or null. */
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
