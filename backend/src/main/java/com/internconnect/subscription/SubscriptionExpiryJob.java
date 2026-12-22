package com.internconnect.subscription;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Component
public class SubscriptionExpiryJob {
    private static final Logger log = LoggerFactory.getLogger(SubscriptionExpiryJob.class);
    private final SubscriptionRepository subscriptions;

    public SubscriptionExpiryJob(SubscriptionRepository subscriptions) {
        this.subscriptions = subscriptions;
    }

    @Scheduled(cron = "${app.subscription.expiry-cron:0 5 * * * *}", zone = "UTC")
    @Transactional
    public void expireSubscriptions() {
        int expired = subscriptions.expireSubscriptions(Instant.now());
        if (expired > 0) {
            log.info("Expired {} subscription(s)", expired);
        }
    }
}
