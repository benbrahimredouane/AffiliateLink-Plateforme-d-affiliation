package com.affiliatelink.affiliate.dto.dashboard;

import java.math.BigDecimal;
import java.util.List;

public record PublisherParticipationDashboardRes(
        Long participationId,
        Long campaignId,
        String affiliateLink,
        long billableClicks,
        long nonBillableClicks,
        long conversions,
        BigDecimal pendingEarnings,
        BigDecimal validatedEarnings,
        BigDecimal refusedEarnings,
        List<RejectedCommissionRes> refusedCommissions
) {
}
