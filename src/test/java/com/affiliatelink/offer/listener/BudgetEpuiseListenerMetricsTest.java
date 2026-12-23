package com.affiliatelink.offer.listener;

import com.affiliatelink.common.event.BudgetEpuise;
import com.affiliatelink.common.event.CampaignStopped;
import com.affiliatelink.offer.model.Campaign;
import com.affiliatelink.offer.model.CampaignStatus;
import com.affiliatelink.offer.model.Offer;
import com.affiliatelink.offer.model.PayoutModel;
import com.affiliatelink.offer.repository.CampaignRepository;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class BudgetEpuiseListenerMetricsTest {

    @Test
    void shouldCountCampaignPausedBecauseBudgetIsExhausted() {
        CampaignRepository repository = mock(CampaignRepository.class);
        ApplicationEventPublisher publisher = mock(ApplicationEventPublisher.class);
        SimpleMeterRegistry registry = new SimpleMeterRegistry();
        BudgetEpuiseListener listener = new BudgetEpuiseListener(repository, publisher, registry);

        Campaign campaign = new Campaign(
                "Test campaign", LocalDate.now(), LocalDate.now().plusDays(10),
                new BigDecimal("1000"), PayoutModel.CPC, new BigDecimal("5"));
        Offer offer = new Offer();
        offer.addCampaign(campaign);
        campaign.changeStatus(CampaignStatus.ACTIVE);
        when(repository.findByIdAndCampaignStatus(2L, CampaignStatus.ACTIVE)).thenReturn(List.of(campaign));

        listener.on(new BudgetEpuise(2L));

        assertThat(campaign.getCampaignStatus()).isEqualTo(CampaignStatus.PAUSED);
        assertThat(registry.get("affiliate.campagnes.pauses")
                .tag("cause", "budget_epuise").counter().count()).isEqualTo(1);
        verify(publisher).publishEvent(any(CampaignStopped.class));
    }
}
