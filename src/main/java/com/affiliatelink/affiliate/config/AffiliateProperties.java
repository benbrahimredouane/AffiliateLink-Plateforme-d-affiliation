package com.affiliatelink.affiliate.config;

import jakarta.validation.constraints.Min;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "app.affiliate")
@Validated
public class AffiliateProperties {

    @Min(value = 1, message = "app.affiliate.attribution-window-days must be at least 1")
    private int attributionWindowDays = 30;

    @Min(value = 1, message = "app.affiliate.click-deduplication-minutes must be at least 1")
    private int clickDeduplicationMinutes = 10;

    @Min(value = 1, message = "app.affiliate.postback-requests-per-minute must be at least 1")
    private int postbackRequestsPerMinute = 5;

    public int getAttributionWindowDays() {
        return attributionWindowDays;
    }

    public void setAttributionWindowDays(int attributionWindowDays) {
        this.attributionWindowDays = attributionWindowDays;
    }

    public int getClickDeduplicationMinutes() {
        return clickDeduplicationMinutes;
    }

    public void setClickDeduplicationMinutes(int clickDeduplicationMinutes) {
        this.clickDeduplicationMinutes = clickDeduplicationMinutes;
    }

    public int getPostbackRequestsPerMinute() {
        return postbackRequestsPerMinute;
    }

    public void setPostbackRequestsPerMinute(int postbackRequestsPerMinute) {
        this.postbackRequestsPerMinute = postbackRequestsPerMinute;
    }
}
