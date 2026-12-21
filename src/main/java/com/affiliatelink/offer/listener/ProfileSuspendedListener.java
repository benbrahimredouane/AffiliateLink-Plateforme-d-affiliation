package com.affiliatelink.offer.listener;

import com.affiliatelink.common.event.CampaignStopped;
import com.affiliatelink.offer.model.Campaign;
import com.affiliatelink.offer.model.CampaignStatus;
import com.affiliatelink.offer.repository.CampaignRepository;
import com.affiliatelink.profile.ProfileSuspended;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
@RequiredArgsConstructor
public class ProfileSuspendedListener {

    private final CampaignRepository campaignRepository;
    private final ApplicationEventPublisher eventPublisher;

    @ApplicationModuleListener
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void on(ProfileSuspended event) {
        List<Campaign> activeCampaigns = campaignRepository
                .findByOfferAdvertiserIdAndCampaignStatus(event.profileId(), CampaignStatus.ACTIVE);

        for (Campaign campaign : activeCampaigns) {
            campaign.changeStatus(CampaignStatus.PAUSED);
            eventPublisher.publishEvent(new CampaignStopped(campaign.getId()));
        }
    }
}
