package com.affiliatelink.offer.listener;

import com.affiliatelink.common.event.CampaignStopped;
import com.affiliatelink.offer.model.Campaign;
import com.affiliatelink.offer.model.CampaignStatus;
import com.affiliatelink.offer.model.Offer;
import com.affiliatelink.offer.model.PayoutModel;
import com.affiliatelink.offer.repository.CampaignRepository;
import com.affiliatelink.profile.ProfileSuspended;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class ProfileSuspendedListenerTest {

    @Test
    void shouldPauseAndCountAllActiveCampaignsOfSuspendedAdvertiser() {
        CampaignRepository repository = mock(CampaignRepository.class);
        ApplicationEventPublisher publisher = mock(ApplicationEventPublisher.class);
        SimpleMeterRegistry registry = new SimpleMeterRegistry();
        ProfileSuspendedListener listener = new ProfileSuspendedListener(repository, publisher, registry);
        Long advertiserId = 10L;

        Campaign first = createActiveCampaign();
        Campaign second = createActiveCampaign();
        when(repository.findByOfferAdvertiserIdAndCampaignStatus(advertiserId, CampaignStatus.ACTIVE))
                .thenReturn(List.of(first, second));

        listener.on(new ProfileSuspended(advertiserId));

        assertThat(first.getCampaignStatus()).isEqualTo(CampaignStatus.PAUSED);
        assertThat(second.getCampaignStatus()).isEqualTo(CampaignStatus.PAUSED);
        assertThat(registry.get("affiliate.campagnes.pauses")
                .tag("cause", "advertiser_suspendu").counter().count()).isEqualTo(2);
        verify(publisher, times(2)).publishEvent(any(CampaignStopped.class));
    }

    @Test
    void shouldNotCountWhenAdvertiserHasNoActiveCampaigns() {
        CampaignRepository repository = mock(CampaignRepository.class);
        ApplicationEventPublisher publisher = mock(ApplicationEventPublisher.class);
        SimpleMeterRegistry registry = new SimpleMeterRegistry();
        ProfileSuspendedListener listener = new ProfileSuspendedListener(repository, publisher, registry);
        when(repository.findByOfferAdvertiserIdAndCampaignStatus(10L, CampaignStatus.ACTIVE))
                .thenReturn(List.of());

        listener.on(new ProfileSuspended(10L));

        assertThat(registry.find("affiliate.campagnes.pauses").counter()).isNull();
        verifyNoInteractions(publisher);
    }

    private Campaign createActiveCampaign() {
        Campaign campaign = new Campaign(
                "Test campaign", LocalDate.now(), LocalDate.now().plusDays(10),
                new BigDecimal("1000"), PayoutModel.CPC, new BigDecimal("5"));
        Offer offer = new Offer();
        offer.addCampaign(campaign);
        campaign.changeStatus(CampaignStatus.ACTIVE);
        return campaign;
    }
}
