package com.internconnect;

import com.internconnect.subscription.PaymentWindow;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class PaymentWindowTest {
    @Test
    void acceptsInclusiveIstWindow() {
        assertTrue(PaymentWindow.isOpen(Instant.parse("2026-12-22T23:30:00Z"))); // 05:00 IST
        assertTrue(PaymentWindow.isOpen(Instant.parse("2026-12-23T06:15:59Z"))); // 11:45 IST
    }

    @Test
    void rejectsTimesOutsideIstWindow() {
        assertFalse(PaymentWindow.isOpen(Instant.parse("2026-12-22T23:29:59Z"))); // 04:59 IST
        assertFalse(PaymentWindow.isOpen(Instant.parse("2026-12-23T06:16:00Z"))); // 11:46 IST
        assertFalse(PaymentWindow.isOpen(Instant.parse("2026-12-23T12:00:00Z"))); // 17:30 IST
    }
}
