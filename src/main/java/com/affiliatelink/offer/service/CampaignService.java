package com.affiliatelink.offer.service;

import com.affiliatelink.offer.CampaignRules;
import com.affiliatelink.offer.dto.CreateCampaignReq;
import com.affiliatelink.offer.dto.CreateCampaignRes;
import com.affiliatelink.offer.model.CampaignStatus;

import java.util.List;

public interface CampaignService {
    public CreateCampaignRes createCampaign(Long offerId, CreateCampaignReq req);
    public List<CreateCampaignRes> findByStatus(CampaignStatus status);
    public void changeStatus(Long id, CampaignStatus newStatus);
    public boolean estcampaignactive(Long campaignId);
    public String findCampaignDestinationUrl(Long campaignId);
    public CampaignRules findCampaignRules(Long campaignId);
    public CampaignRules lockCampaignRules(Long campaignId);
}
