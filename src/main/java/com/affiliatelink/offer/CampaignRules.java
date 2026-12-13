package com.affiliatelink.offer;

// what other modules may know about a campaign (no internal entity is exposed)
public record CampaignRules(
        Long advertiserId,
        String payoutModel
) {
}
