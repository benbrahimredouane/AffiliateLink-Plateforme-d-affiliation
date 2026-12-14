package com.affiliatelink.offer;

public interface OfferApi {
    boolean estcampaignactive(Long campaignId);

    String findCampaignDestinationUrl(Long campaignId);

    CampaignRules findCampaignRules(Long campaignId);

    // same data, but locks the campaign until the end of the caller's transaction
    CampaignRules lockCampaignRules(Long campaignId);
}
