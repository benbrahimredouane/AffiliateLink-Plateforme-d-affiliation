
package com.affiliatelink.affiliate.service;

import com.affiliatelink.affiliate.config.AffiliateProperties;
import com.affiliatelink.common.exception.PostbackRateLimitExceededException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

@Service
public class PostbackRateLimiter {

    private final int requestsPerMinute;
    private final long windowMillis;
    private final Clock clock;
    private final Map<Long, RateLimitWindow> advertiserWindows = new HashMap<>();

    @Autowired
    public PostbackRateLimiter(AffiliateProperties affiliateProperties) {
        this(
                affiliateProperties.getPostbackRequestsPerMinute(),
                Duration.ofMinutes(1),
                Clock.systemUTC()
        );
    }

    // Constructor used by tests with a controlled clock.
    PostbackRateLimiter(int requestsPerMinute, Duration window, Clock clock) {
        if (requestsPerMinute < 1) {
            throw new IllegalArgumentException(
                    "The postback rate limit must be greater than zero."
            );
        }

        this.requestsPerMinute = requestsPerMinute;
        this.windowMillis = window.toMillis();
        this.clock = clock;
    }

    public synchronized void checkLimit(Long advertiserId) {
        long now = clock.millis();
        RateLimitWindow currentWindow = advertiserWindows.get(advertiserId);

        if (currentWindow == null || now - currentWindow.startedAt() >= windowMillis) {
            advertiserWindows.put(advertiserId, new RateLimitWindow(now, 1));
            return;
        }

        if (currentWindow.requestCount() >= requestsPerMinute) {
            long remainingMillis = windowMillis - (now - currentWindow.startedAt());
            long retryAfterSeconds = Math.max(1, (remainingMillis + 999) / 1000);
            throw new PostbackRateLimitExceededException(retryAfterSeconds);
        }

        advertiserWindows.put(
                advertiserId,
                new RateLimitWindow(
                        currentWindow.startedAt(),
                        currentWindow.requestCount() + 1
                )
        );
    }

    private record RateLimitWindow(long startedAt, int requestCount) {
    }
}
