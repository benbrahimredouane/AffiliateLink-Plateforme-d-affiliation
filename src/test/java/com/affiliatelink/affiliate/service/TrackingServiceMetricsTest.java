package com.affiliatelink.affiliate.service;

import com.affiliatelink.affiliate.dto.clicktrack.ClickTrackRes;
import com.affiliatelink.affiliate.model.Click;
import com.affiliatelink.affiliate.model.Participation;
import com.affiliatelink.affiliate.repository.ClickRepository;
import com.affiliatelink.affiliate.repository.ParticipationRepository;
import com.affiliatelink.offer.CampaignRules;
import com.affiliatelink.offer.OfferApi;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class TrackingServiceMetricsTest {

    @Test
    void shouldCountBillableAndRepeatedClicksWithOnlyTheBillableTag() {
        ClickRepository clickRepository = mock(ClickRepository.class);
        OfferApi offerApi = mock(OfferApi.class);
        ParticipationRepository participationRepository = mock(ParticipationRepository.class);
        CommissionService commissionService = mock(CommissionService.class);
        SimpleMeterRegistry registry = new SimpleMeterRegistry();

        Participation participation = new Participation();
        participation.setId(1L);
        participation.setCampaignId(2L);
        participation.setPublisherId(3L);
        participation.setAffiliateLink("https://example.com/r/abc");

        when(participationRepository.findByAffiliateLinkIsEndingWith("abc"))
                .thenReturn(Optional.of(participation));
        when(clickRepository.existsByParticipation_idAndHashedIpAndCreatedAtAfter(
                eq(1L), any(), any()))
                .thenReturn(false, true);
        when(clickRepository.save(any(Click.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(offerApi.estcampaignactive(2L)).thenReturn(true);
        when(offerApi.findCampaignDestinationUrl(2L)).thenReturn("https://brand.example/product");
        when(offerApi.findCampaignRules(2L)).thenReturn(
                new CampaignRules(10L, "CPL", BigDecimal.TEN, BigDecimal.valueOf(1000)));

        TrackingServiceImp service = new TrackingServiceImp(
                clickRepository, offerApi, participationRepository, commissionService, registry);

        ClickTrackRes first = service.enregisterClick("abc", "192.0.2.1");
        ClickTrackRes repeated = service.enregisterClick("abc", "192.0.2.1");

        assertThat(first).isNotNull();
        assertThat(repeated).isNotNull();
        assertThat(registry.get("affiliate.clics").tag("facturable", "true").counter().count()).isEqualTo(1);
        assertThat(registry.get("affiliate.clics").tag("facturable", "false").counter().count()).isEqualTo(1);
        assertThat(registry.find("affiliate.clics").meters())
                .allSatisfy(meter -> assertThat(meter.getId().getTags())
                        .extracting("key").containsExactly("facturable"));
    }
}
