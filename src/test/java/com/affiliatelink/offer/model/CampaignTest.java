package com.affiliatelink.offer.model;

import com.affiliatelink.common.exception.DateExpiredException;

import com.affiliatelink.common.exception.StatusInvalidException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;


class CampaignTest {


    @ParameterizedTest
    @CsvSource( {
            "DRAFT, ACTIVE",
            "ACTIVE, PAUSED",
            "ACTIVE, ENDED",
            "PAUSED, ACTIVE",
            "PAUSED, ENDED"})
    void shouldAllowValidStatusTransactions( CampaignStatus cur , CampaignStatus newS) {
        //arrange

        Campaign campaign = createCampaignWithStatus(cur);
        //act
        campaign.changeStatus(newS);

        //assert

        assertThat(campaign.getCampaignStatus()).isEqualTo(newS);
    }

    @ParameterizedTest
    @CsvSource({
            "DRAFT, DRAFT",
            "DRAFT, PAUSED",
            "DRAFT, ENDED",
            "ACTIVE, DRAFT",
            "ACTIVE, ACTIVE",
            "PAUSED, DRAFT",
            "PAUSED, PAUSED",
            "ENDED, DRAFT",
            "ENDED, ACTIVE",
            "ENDED, PAUSED",
            "ENDED, ENDED"
    })
    void shouldNotAllowInvalidStatusTransactions(CampaignStatus cur, CampaignStatus newS){
        //arrange
        Campaign campaign = createCampaignWithStatus(cur);

        //act + assert
        assertThatThrownBy(()-> campaign.changeStatus(newS)).isInstanceOf(StatusInvalidException.class).hasMessage("cannot change from " + cur + " to " + newS);


        assertThat(campaign.getCampaignStatus()).isEqualTo(cur);


    }
    @Test
    void shouldRefuseActivationOfCampaignWhenTheCampaignHasExpired(){
        //arrange
        Campaign campaign = createCampaign(
                LocalDate.now().minusDays(2)
        );

        //act + assert

        assertThatThrownBy(()->campaign.changeStatus(CampaignStatus.ACTIVE)).isInstanceOf(DateExpiredException.class).hasMessage("the end date has passed, this campaign cannot be activated");
        assertThat(campaign.getCampaignStatus()).isEqualTo(CampaignStatus.DRAFT);


    }

    @Test
    void shouldAllowActivationOfCampaignWhenTheCampaignHasNotExpired(){
        //arrange
        Campaign campaign = createCampaign(
                LocalDate.now().plusDays(15)
        );

        //act
        campaign.changeStatus(CampaignStatus.ACTIVE);


        //assert
        assertThat(campaign.getCampaignStatus()).isEqualTo(CampaignStatus.ACTIVE);


    }

    private Campaign createCampaignWithStatus(CampaignStatus status) {

        Campaign campaign = createCampaign();

        if (status == CampaignStatus.ACTIVE
                || status == CampaignStatus.PAUSED
                || status == CampaignStatus.ENDED) {

            campaign.changeStatus(CampaignStatus.ACTIVE);
        }

        if (status == CampaignStatus.PAUSED) {
            campaign.changeStatus(CampaignStatus.PAUSED);
        }

        if (status == CampaignStatus.ENDED) {
            campaign.changeStatus(CampaignStatus.ENDED);
        }

        return campaign;
    }

    private Campaign createCampaign(){
        return createCampaign(
                LocalDate.now().plusDays(15)
        );
    }

    private Campaign createCampaign(LocalDate EndDate){
        return new Campaign("campaign1",LocalDate.now(),EndDate, new BigDecimal(1000),PayoutModel.CPC, new BigDecimal(1254));
    }
}