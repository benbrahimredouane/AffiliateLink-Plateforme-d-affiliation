package com.affiliatelink.offer.service;

import com.affiliatelink.offer.CampaignRules;
import com.affiliatelink.offer.dto.CreateCampaignReq;
import com.affiliatelink.offer.dto.CreateCampaignRes;
import com.affiliatelink.offer.model.CampaignStatus;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.affiliatelink.offer.CampaignDashboardInfo;

public interface CampaignService {
    public Page<CampaignDashboardInfo> findCampaignsForAdvertiserDashboard(Long advertiserId, Pageable pageable);
    public CreateCampaignRes createCampaign(Long offerId, CreateCampaignReq req);
    public List<CreateCampaignRes> findByStatus(CampaignStatus status);
    public void changeStatus(Long id, CampaignStatus newStatus);
    public boolean estcampaignactive(Long campaignId);
    public String findCampaignDestinationUrl(Long campaignId);
    public CampaignRules findCampaignRules(Long campaignId);
    public CampaignRules lockCampaignRules(Long campaignId);
}
