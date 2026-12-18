package com.affiliatelink.offer;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.affiliatelink.offer.service.CampaignService;
import org.springframework.stereotype.Component;

@Component
public class OfferApiImp  implements OfferApi{
    private final CampaignService campaignService;

    public OfferApiImp(CampaignService campaignService) {
        this.campaignService = campaignService;
    }

    public Page<CampaignDashboardInfo> findCampaignsForAdvertiserDashboard(Long advertiserId, Pageable pageable) {
        return campaignService.findCampaignsForAdvertiserDashboard(advertiserId, pageable);
    }

    public boolean estcampaignactive(Long campaignId){
        return campaignService.estcampaignactive(campaignId);
    }
    @Override
    public String findCampaignDestinationUrl(Long campaignId) {
        return campaignService.findCampaignDestinationUrl(campaignId);
    }

    @Override
    public CampaignRules findCampaignRules(Long campaignId) {
        return campaignService.findCampaignRules(campaignId);
    }

    @Override
    public CampaignRules lockCampaignRules(Long campaignId) {
        return campaignService.lockCampaignRules(campaignId);
    }
}
