package com.affiliatelink.offer.mapper;

import com.affiliatelink.offer.dto.CreateCampaignReq;
import com.affiliatelink.offer.model.*;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class CampaignMapperTest {

    private final CampaignMapper mapper =
            Mappers.getMapper(CampaignMapper.class);

    @Test
    void shouldMapCreateCampaignRequestToEntity() {
        CreateCampaignReq request = new CreateCampaignReq(
                "Summer campaign",
                LocalDate.of(2026, 11, 15),
                LocalDate.of(2026, 12, 15),
                new BigDecimal("1000"),
                PayoutModel.CPC,
                new BigDecimal("5")
        );

        Campaign campaign = mapper.toEntity(request);

        assertThat(campaign.getName()).isEqualTo("Summer campaign");
        assertThat(campaign.getStartDate())
                .isEqualTo(LocalDate.of(2026, 11, 15));
        assertThat(campaign.getEndDate())
                .isEqualTo(LocalDate.of(2026, 12, 15));
        assertThat(campaign.getBudget())
                .isEqualByComparingTo("1000");
        assertThat(campaign.getPayoutModel()).isEqualTo(PayoutModel.CPC);
        assertThat(campaign.getPayoutValue())
                .isEqualByComparingTo("5");
    }

    @Test
    void shouldMapCampaignEntityToResponse() {
        Campaign campaign = new Campaign(
                "Summer campaign",
                LocalDate.of(2026, 11, 15),
                LocalDate.of(2026, 12, 15),
                new BigDecimal("1000"),
                PayoutModel.CPC,
                new BigDecimal("5")
        );

        ReflectionTestUtils.setField(campaign, "id", 1L);

        Offer offer = new Offer();
        offer.setId(10L);

        ReflectionTestUtils.setField(campaign, "offer", offer);

        var response = mapper.toRes(campaign);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.offerId()).isEqualTo(10L);
        assertThat(response.name()).isEqualTo("Summer campaign");
        assertThat(response.status()).isEqualTo(CampaignStatus.DRAFT);
    }
}