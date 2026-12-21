package com.affiliatelink.affiliate.listener;

import com.affiliatelink.affiliate.repository.ParticipationRepository;
import com.affiliatelink.common.event.CampaignStopped;
import lombok.RequiredArgsConstructor;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class CampaignStoppedListener {

    private final ParticipationRepository participationRepository;

    @ApplicationModuleListener
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void on(CampaignStopped event) {
        participationRepository.deactivateByCampaignId(event.campaignId());
    }
}
