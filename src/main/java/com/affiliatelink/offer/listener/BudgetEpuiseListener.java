package com.affiliatelink.offer.listener;

import com.affiliatelink.common.event.BudgetEpuise;
import com.affiliatelink.offer.model.Campaign;
import com.affiliatelink.offer.model.CampaignStatus;
import com.affiliatelink.offer.repository.CampaignRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class BudgetEpuiseListener {

    private final CampaignRepository campaignRepository;

    @ApplicationModuleListener
    public void on(BudgetEpuise event) {
        List<Campaign> activeCampaigns = campaignRepository
                .findByIdAndCampaignStatus(event.campaignId() , CampaignStatus.ACTIVE);

        for (Campaign campaign : activeCampaigns) {
            campaign.changeStatus(CampaignStatus.PAUSED);
        }
    }

}
