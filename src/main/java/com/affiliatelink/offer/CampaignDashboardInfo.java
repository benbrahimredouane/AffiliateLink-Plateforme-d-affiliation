package com.affiliatelink.offer;

import java.math.BigDecimal;

public record CampaignDashboardInfo(
        Long campaignId,
        String campaignName,
        BigDecimal budget
) {
}
