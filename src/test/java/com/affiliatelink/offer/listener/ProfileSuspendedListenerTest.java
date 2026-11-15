
package com.affiliatelink.offer.listener;

import com.affiliatelink.offer.model.Campaign;
import com.affiliatelink.offer.model.CampaignStatus;
import com.affiliatelink.offer.model.Offer;
import com.affiliatelink.offer.model.PayoutModel;
import com.affiliatelink.offer.repository.CampaignRepository;
import com.affiliatelink.profile.ProfileSuspended;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProfileSuspendedListenerTest {

    @Mock
    private CampaignRepository campaignRepository;

    @InjectMocks
    private ProfileSuspendedListener listener;

    @Test
    void shouldPauseAllActiveCampaignsOfSuspendedAdvertiser() {
        Long advertiserId = 10L;

        Campaign first = createActiveCampaign();
        Campaign second = createActiveCampaign();

        when(campaignRepository
                .findByOfferAdvertiserIdAndCampaignStatus(
                        advertiserId,
                        CampaignStatus.ACTIVE
                ))
                .thenReturn(List.of(first, second));

        listener.on(new ProfileSuspended(advertiserId));

        assertThat(first.getCampaignStatus())
                .isEqualTo(CampaignStatus.PAUSED);

        assertThat(second.getCampaignStatus())
                .isEqualTo(CampaignStatus.PAUSED);

        verify(campaignRepository).findByOfferAdvertiserIdAndCampaignStatus(
                advertiserId,
                CampaignStatus.ACTIVE
        );
    }

    @Test
    void shouldDoNothingWhenAdvertiserHasNoActiveCampaigns() {
        Long advertiserId = 10L;

        when(campaignRepository
                .findByOfferAdvertiserIdAndCampaignStatus(
                        advertiserId,
                        CampaignStatus.ACTIVE
                ))
                .thenReturn(List.of());

        listener.on(new ProfileSuspended(advertiserId));

        verify(campaignRepository).findByOfferAdvertiserIdAndCampaignStatus(
                advertiserId,
                CampaignStatus.ACTIVE
        );
    }

    private Campaign createActiveCampaign() {
        Campaign campaign = new Campaign(
                "Test campaign",
                LocalDate.now(),
                LocalDate.now().plusDays(10),
                new BigDecimal("1000"),
                PayoutModel.CPC,
                new BigDecimal("5")
        );

        Offer offer = new Offer();
        offer.addCampaign(campaign);

        campaign.changeStatus(CampaignStatus.ACTIVE);

        return campaign;
    }
}
