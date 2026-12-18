package com.affiliatelink.affiliate.service;

import com.affiliatelink.affiliate.model.*;
import com.affiliatelink.affiliate.repository.*;
import com.affiliatelink.offer.CampaignDashboardInfo;
import com.affiliatelink.offer.OfferApi;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DashboardServiceImpTest {

    @Mock
    private ParticipationRepository participationRepository;
    @Mock
    private ClickRepository clickRepository;
    @Mock
    private ConversionRepository conversionRepository;
    @Mock
    private CommissionRepository commissionRepository;
    @Mock
    private OfferApi offerApi;

    @InjectMocks
    private DashboardServiceImp dashboardService;

    @Test
    void publisherShouldSeeOnlyHisParticipationStatistics() {
        Long publisherId = 10L;
        Participation participation = new Participation();
        participation.setId(1L);
        participation.setPublisherId(publisherId);
        participation.setCampaignId(5L);
        participation.setAffiliateLink("http://localhost:8080/r/unique-code");

        when(participationRepository.findByPublisherId(publisherId, PageRequest.of(0, 10)))
                .thenReturn(new PageImpl<>(List.of(participation)));
        when(clickRepository.countByParticipation_IdAndBillableTrue(1L)).thenReturn(2L);
        when(clickRepository.countByParticipation_IdAndBillableFalse(1L)).thenReturn(1L);
        when(conversionRepository.countByClick_Participation_Id(1L)).thenReturn(2L);
        when(commissionRepository.sumAmountByPublisherIdAndCampaignIdAndStatus(
                publisherId, 5L, CommissionStatus.EN_ATTENTE)).thenReturn(new BigDecimal("0.00"));
        when(commissionRepository.sumAmountByPublisherIdAndCampaignIdAndStatus(
                publisherId, 5L, CommissionStatus.VALIDEE)).thenReturn(new BigDecimal("50.00"));
        when(commissionRepository.sumAmountByPublisherIdAndCampaignIdAndStatus(
                publisherId, 5L, CommissionStatus.REFUSEE)).thenReturn(new BigDecimal("50.00"));
        when(commissionRepository.findByPublisherIdAndCampaignIdAndStatus(
                publisherId, 5L, CommissionStatus.REFUSEE)).thenReturn(List.of());

        var result = dashboardService.findPublisherDashboard(publisherId, PageRequest.of(0, 10));

        assertThat(result.getTotalElements()).isEqualTo(1);
        var dashboard = result.getContent().get(0);
        assertThat(dashboard.billableClicks()).isEqualTo(2);
        assertThat(dashboard.nonBillableClicks()).isEqualTo(1);
        assertThat(dashboard.conversions()).isEqualTo(2);
        assertThat(dashboard.validatedEarnings()).isEqualByComparingTo("50.00");
        assertThat(dashboard.refusedEarnings()).isEqualByComparingTo("50.00");
    }

    @Test
    void advertiserShouldSeeCampaignStatisticsAndEngagedAmount() {
        Long advertiserId = 20L;
        CampaignDashboardInfo campaign =
                new CampaignDashboardInfo(5L, "Crème solaire", new BigDecimal("1000.00"));

        when(offerApi.findCampaignsForAdvertiserDashboard(advertiserId, PageRequest.of(0, 10)))
                .thenReturn(new PageImpl<>(List.of(campaign)));
        when(clickRepository.countByParticipation_CampaignIdAndBillableTrue(5L)).thenReturn(2L);
        when(clickRepository.countByParticipation_CampaignIdAndBillableFalse(5L)).thenReturn(1L);
        when(conversionRepository.countByClick_Participation_CampaignId(5L)).thenReturn(2L);
        when(commissionRepository.sumAmountByCampaignIdAndStatus(5L, CommissionStatus.EN_ATTENTE))
                .thenReturn(new BigDecimal("0.00"));
        when(commissionRepository.sumAmountByCampaignIdAndStatus(5L, CommissionStatus.VALIDEE))
                .thenReturn(new BigDecimal("50.00"));
        when(commissionRepository.sumAmountByCampaignIdAndStatus(5L, CommissionStatus.REFUSEE))
                .thenReturn(new BigDecimal("50.00"));
        when(commissionRepository.findByCampaignIdAndStatus(5L, CommissionStatus.REFUSEE))
                .thenReturn(List.of());

        var result = dashboardService.findAdvertiserDashboard(advertiserId, PageRequest.of(0, 10));
        var dashboard = result.getContent().get(0);

        assertThat(dashboard.billableClicks()).isEqualTo(2);
        assertThat(dashboard.nonBillableClicks()).isEqualTo(1);
        assertThat(dashboard.conversions()).isEqualTo(2);
        assertThat(dashboard.engagedAmount()).isEqualByComparingTo("50.00");
        assertThat(dashboard.budget()).isEqualByComparingTo("1000.00");
    }
}
