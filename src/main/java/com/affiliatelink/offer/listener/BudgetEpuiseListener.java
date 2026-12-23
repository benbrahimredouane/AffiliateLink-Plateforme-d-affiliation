package com.affiliatelink.offer.listener;

import com.affiliatelink.common.event.BudgetEpuise;
import com.affiliatelink.common.event.CampaignStopped;
import com.affiliatelink.offer.model.Campaign;
import com.affiliatelink.offer.model.CampaignStatus;
import com.affiliatelink.offer.repository.CampaignRepository;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
@RequiredArgsConstructor
public class BudgetEpuiseListener {

    private final CampaignRepository campaignRepository;
    private final ApplicationEventPublisher eventPublisher;
    private final MeterRegistry meterRegistry;

    @ApplicationModuleListener
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void on(BudgetEpuise event) {
        List<Campaign> activeCampaigns = campaignRepository
                .findByIdAndCampaignStatus(event.campaignId(), CampaignStatus.ACTIVE);

        for (Campaign campaign : activeCampaigns) {
            campaign.changeStatus(CampaignStatus.PAUSED);
            meterRegistry.counter("affiliate.campagnes.pauses", "cause", "budget_epuise").increment();
            eventPublisher.publishEvent(new CampaignStopped(campaign.getId()));
        }
    }
}
