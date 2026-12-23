package com.affiliatelink.affiliate.service;

import com.affiliatelink.affiliate.dto.commission.CommissionReq;
import com.affiliatelink.affiliate.model.*;
import com.affiliatelink.affiliate.repository.CommissionRepository;
import com.affiliatelink.offer.CampaignRules;
import com.affiliatelink.offer.OfferApi;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class CommissionServiceMetricsTest {

    @Test
    void shouldCountCommissionsByCpcCplAndCpaModel() {
        CommissionRepository repository = mock(CommissionRepository.class);
        BudgetService budgetService = mock(BudgetService.class);
        OfferApi offerApi = mock(OfferApi.class);
        SimpleMeterRegistry registry = new SimpleMeterRegistry();
        CommissionServiceImp service = new CommissionServiceImp(repository, budgetService, offerApi, registry);

        Participation participation = new Participation();
        participation.setCampaignId(2L);
        participation.setPublisherId(3L);

        Click click = new Click();
        click.setParticipation(participation);

        when(budgetService.reserver(eq(2L), nullable(BigDecimal.class))).thenReturn(BigDecimal.TEN);
        when(repository.save(any(Commission.class))).thenAnswer(invocation -> invocation.getArgument(0));

        service.creerPourClick(click);
        service.creerPourConversion(conversion(click, ConversionType.LEAD));
        service.creerPourConversion(conversion(click, ConversionType.SALE));

        assertThat(registry.get("affiliate.commissions").tag("modele", "CPC").counter().count()).isEqualTo(1);
        assertThat(registry.get("affiliate.commissions").tag("modele", "CPL").counter().count()).isEqualTo(1);
        assertThat(registry.get("affiliate.commissions").tag("modele", "CPA").counter().count()).isEqualTo(1);
        assertThat(registry.find("affiliate.commissions").meters())
                .allSatisfy(meter -> assertThat(meter.getId().getTags())
                        .extracting("key").containsExactly("modele"));
    }

    @Test
    void shouldCountCommissionDecisionsOnlyAfterAValidDecision() {
        CommissionRepository repository = mock(CommissionRepository.class);
        BudgetService budgetService = mock(BudgetService.class);
        OfferApi offerApi = mock(OfferApi.class);
        SimpleMeterRegistry registry = new SimpleMeterRegistry();
        CommissionServiceImp service = new CommissionServiceImp(repository, budgetService, offerApi, registry);

        Commission approved = commission(2L);
        Commission refused = commission(2L);
        when(repository.findById(1L)).thenReturn(Optional.of(approved));
        when(repository.findById(2L)).thenReturn(Optional.of(refused));
        when(offerApi.lockCampaignRules(2L)).thenReturn(
                new CampaignRules(10L, "CPL", BigDecimal.TEN, BigDecimal.valueOf(100)));
        when(repository.save(any(Commission.class))).thenAnswer(invocation -> invocation.getArgument(0));

        service.decider(10L, 1L, new CommissionReq(CommissionStatus.VALIDEE, null));
        service.decider(10L, 2L, new CommissionReq(CommissionStatus.REFUSEE, "Order cancelled"));

        assertThat(registry.get("affiliate.commissions.decisions")
                .tag("decision", "validee").counter().count()).isEqualTo(1);
        assertThat(registry.get("affiliate.commissions.decisions")
                .tag("decision", "refusee").counter().count()).isEqualTo(1);
        assertThat(registry.find("affiliate.commissions.decisions").meters())
                .allSatisfy(meter -> assertThat(meter.getId().getTags())
                        .extracting("key").containsExactly("decision"));
    }

    private Conversion conversion(Click click, ConversionType type) {
        Conversion conversion = new Conversion();
        conversion.setClick(click);
        conversion.setType(type);
        conversion.setOrderAmount(BigDecimal.valueOf(100));
        return conversion;
    }

    private Commission commission(Long campaignId) {
        Commission commission = new Commission();
        commission.setCampaignId(campaignId);
        commission.setStatus(CommissionStatus.EN_ATTENTE);
        return commission;
    }
}
