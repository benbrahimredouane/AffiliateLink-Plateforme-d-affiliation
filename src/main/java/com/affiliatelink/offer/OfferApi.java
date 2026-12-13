package com.affiliatelink.offer;

public interface OfferApi {
    boolean estcampaignactive(Long campaignId);

    String findCampaignDestinationUrl(Long campaignId);

    CampaignRules findCampaignRules(Long campaignId);
}
