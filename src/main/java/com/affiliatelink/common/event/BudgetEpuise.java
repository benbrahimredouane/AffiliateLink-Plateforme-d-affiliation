package com.affiliatelink.common.event;

// published when a campaign cannot pay another commission (listened to by the offer module, feature 8)
public record BudgetEpuise(
        Long campaignId
) {}
