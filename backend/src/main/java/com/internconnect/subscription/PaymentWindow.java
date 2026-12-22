package com.internconnect.subscription;

import com.internconnect.common.ApiException;

import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneId;

/** Payment order creation is available daily from 05:00 through 11:45 IST. */
public final class PaymentWindow {
    private static final ZoneId ZONE = ZoneId.of("Asia/Kolkata");
    private static final LocalTime START = LocalTime.of(5, 0);
    private static final LocalTime END = LocalTime.of(11, 45);

    private PaymentWindow() {}

    public static boolean isOpen(Instant instant) {
        LocalTime time = instant.atZone(ZONE).toLocalTime().withSecond(0).withNano(0);
        return !time.isBefore(START) && !time.isAfter(END);
    }

    public static void requireOpen() {
        if (!isOpen(Instant.now())) {
            throw ApiException.forbidden("Payment orders are available only between 5:00 AM and 11:45 AM IST.");
        }
    }
}
