package com.affiliatelink.affiliate.dto.dashboard;

import java.math.BigDecimal;
import java.util.List;

public record AdvertiserCampaignDashboardRes(
        Long campaignId,
        String campaignName,
        BigDecimal budget,
        long billableClicks,
        long nonBillableClicks,
        long conversions,
        BigDecimal pendingEarnings,
        BigDecimal validatedEarnings,
        BigDecimal refusedEarnings,
        BigDecimal engagedAmount,
        List<RejectedCommissionRes> refusedCommissions
) {
}
