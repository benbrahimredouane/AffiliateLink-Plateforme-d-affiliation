package com.affiliatelink.offer;

import java.math.BigDecimal;

// what other modules may know about a campaign (no internal entity is exposed)
public record CampaignRules(
        Long advertiserId,
        String payoutModel,
        BigDecimal payoutValue,
        BigDecimal budget
) {
}
