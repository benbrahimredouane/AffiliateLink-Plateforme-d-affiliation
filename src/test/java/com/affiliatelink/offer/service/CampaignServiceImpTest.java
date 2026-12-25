
package com.affiliatelink.offer.service;

import com.affiliatelink.common.exception.AdvertiserNotActiveException;
import com.affiliatelink.common.exception.CampaignNotFoundException;
import com.affiliatelink.common.exception.OfferNotFoundException;
import com.affiliatelink.offer.dto.CreateCampaignReq;
import com.affiliatelink.offer.dto.CreateCampaignRes;
import com.affiliatelink.offer.mapper.CampaignMapper;
import com.affiliatelink.offer.model.*;
import com.affiliatelink.offer.repository.CampaignRepository;
import com.affiliatelink.offer.repository.OfferRepository;
import com.affiliatelink.profile.ProfileApi;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CampaignServiceImpTest {

    @Mock
    private CampaignRepository campaignRepository;

    @Mock
    private OfferRepository offerRepository;

    @Mock
    private CampaignMapper campaignMapper;

    @Mock
    private ProfileApi profileApi;

    @InjectMocks
    private CampaignServiceImp campaignService;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    @Test
    void shouldThrowExceptionWhenOfferDoesNotExist() {
        Long offerId = 1L;

        when(offerRepository.findById(offerId))
                .thenReturn(Optional.empty());

        CreateCampaignReq req = createRequest();

        assertThatThrownBy(() ->
                campaignService.createCampaign(offerId, req)
        )
                .isInstanceOf(OfferNotFoundException.class)
                .hasMessage("this offer not exists");

        verify(profileApi, never()).isProfileAdvertiserActive(anyLong());
        verify(campaignRepository, never()).save(any());
    }

    @Test
    void shouldRejectCampaignWhenAdvertiserIsNotActive() {
        Long offerId = 1L;
        Offer offer = createOffer();

        when(offerRepository.findById(offerId))
                .thenReturn(Optional.of(offer));

        when(profileApi.isProfileAdvertiserActive(offer.getAdvertiserId()))
                .thenReturn(false);

        assertThatThrownBy(() ->
                campaignService.createCampaign(offerId, createRequest())
        )
                .isInstanceOf(AdvertiserNotActiveException.class)
                .hasMessage("Advertiser 10 is not active");

        verify(campaignRepository, never()).save(any());
    }

    @Test
    void shouldCreateCampaignWhenOfferAndAdvertiserAreValid() {
        Long offerId = 1L;

        Offer offer = createOffer();
        Campaign campaign = createCampaign();

        CreateCampaignReq req = createRequest();

        CreateCampaignRes response = new CreateCampaignRes(
                5L,
                offerId,
                "Summer campaign",
                req.startDate(),
                req.endDate(),
                req.budget(),
                req.payoutModel(),
                req.payoutValue(),
                CampaignStatus.DRAFT
        );

        when(offerRepository.findById(offerId))
                .thenReturn(Optional.of(offer));

        when(profileApi.isProfileAdvertiserActive(10L))
                .thenReturn(true);

        when(campaignMapper.toEntity(req))
                .thenReturn(campaign);

        when(campaignRepository.save(campaign))
                .thenReturn(campaign);

        when(campaignMapper.toRes(campaign))
                .thenReturn(response);

        CreateCampaignRes result =
                campaignService.createCampaign(offerId, req);

        assertThat(result).isEqualTo(response);
        assertThat(offer.getCampaigns()).contains(campaign);
        assertThat(campaign.getOffer()).isEqualTo(offer);

        verify(campaignRepository).save(campaign);
    }

    @Test
    void shouldThrowExceptionWhenCampaignDoesNotExist() {
        Long campaignId = 99L;

        when(campaignRepository.findById(campaignId))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                campaignService.changeStatus(campaignId, CampaignStatus.ACTIVE)
        )
                .isInstanceOf(CampaignNotFoundException.class)
                .hasMessage("this campaign not exists");

        verify(campaignRepository, never()).flush();
    }

    @Test
    void shouldPauseOtherActiveCampaignsBeforeActivatingCampaign() {
        Long offerId = 1L;
        Long targetId = 2L;

        Offer offer = createOffer();

        Campaign target = createCampaign();
        Campaign other = createCampaign();

        // Prepare the target campaign as DRAFT.
        offer.addCampaign(target);

        // Prepare the other campaign as ACTIVE.
        offer.addCampaign(other);
        other.changeStatus(CampaignStatus.ACTIVE);

        // Give the target its ID for the repository lookup.
        // The service uses the campaign ID supplied to changeStatus.
        // The mocked repository returns this target.
        when(campaignRepository.findById(targetId))
                .thenReturn(Optional.of(target));

        when(campaignRepository
                .findByOfferIdAndCampaignStatusAndIdNot(
                        offerId,
                        CampaignStatus.ACTIVE,
                        targetId
                ))
                .thenReturn(List.of(other));

        campaignService.changeStatus(targetId, CampaignStatus.ACTIVE);

        assertThat(other.getCampaignStatus())
                .isEqualTo(CampaignStatus.PAUSED);

        assertThat(target.getCampaignStatus())
                .isEqualTo(CampaignStatus.ACTIVE);

        verify(campaignRepository).flush();
    }

    @Test
    void shouldNotPauseOtherCampaignsWhenNewStatusIsNotActive() {
        Long campaignId = 2L;

        Campaign campaign = createCampaign();
        campaign.changeStatus(CampaignStatus.ACTIVE);

        when(campaignRepository.findById(campaignId))
                .thenReturn(Optional.of(campaign));

        campaignService.changeStatus(campaignId, CampaignStatus.PAUSED);

        assertThat(campaign.getCampaignStatus())
                .isEqualTo(CampaignStatus.PAUSED);

        verify(campaignRepository, never())
                .findByOfferIdAndCampaignStatusAndIdNot(
                        anyLong(),
                        any(),
                        anyLong()
                );

        verify(campaignRepository, never()).flush();
        verify(eventPublisher).publishEvent(any(Object.class));
    }

    private Offer createOffer() {
        Offer offer = new Offer();
        offer.setId(1L);
        offer.setAdvertiserId(10L);
        offer.setTitle("Test offer");
        return offer;
    }

    @Test
    void shouldFindCampaignsByStatus() {
        Campaign campaign = createCampaign();

        CreateCampaignRes response = new CreateCampaignRes(
                1L,
                1L,
                "Summer campaign",
                LocalDate.now(),
                LocalDate.now().plusDays(10),
                new BigDecimal("1000"),
                PayoutModel.CPC,
                new BigDecimal("5"),
                CampaignStatus.DRAFT
        );

        when(campaignRepository.findByCampaignStatus(CampaignStatus.DRAFT))
                .thenReturn(List.of(campaign));

        when(campaignMapper.toRes(campaign))
                .thenReturn(response);

        List<CreateCampaignRes> result =
                campaignService.findByStatus(CampaignStatus.DRAFT);

        assertThat(result).containsExactly(response);

        verify(campaignRepository).findByCampaignStatus(CampaignStatus.DRAFT);
    }


    private Campaign createCampaign() {
        return new Campaign(
                "Summer campaign",
                LocalDate.now(),
                LocalDate.now().plusDays(10),
                new BigDecimal("1000"),
                PayoutModel.CPC,
                new BigDecimal("5")
        );
    }

    private CreateCampaignReq createRequest() {
        return new CreateCampaignReq(
                "Summer campaign",
                LocalDate.now(),
                LocalDate.now().plusDays(10),
                new BigDecimal("1000"),
                PayoutModel.CPC,
                new BigDecimal("5")
        );
    }
}
