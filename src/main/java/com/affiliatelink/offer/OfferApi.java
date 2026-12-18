package com.affiliatelink.offer;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface OfferApi {
    boolean estcampaignactive(Long campaignId);

    Page<CampaignDashboardInfo> findCampaignsForAdvertiserDashboard(Long advertiserId, Pageable pageable);

    String findCampaignDestinationUrl(Long campaignId);

    CampaignRules findCampaignRules(Long campaignId);

    // same data, but locks the campaign until the end of the caller's transaction
    CampaignRules lockCampaignRules(Long campaignId);
}
