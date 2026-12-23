package com.affiliatelink.offer.service;

import com.affiliatelink.common.event.CampaignStopped;
import com.affiliatelink.common.exception.AdvertiserNotActiveException;
import com.affiliatelink.common.exception.CampaignNotActiveException;
import com.affiliatelink.common.exception.CampaignNotFoundException;
import com.affiliatelink.common.exception.OfferNotFoundException;
import com.affiliatelink.offer.CampaignDashboardInfo;
import com.affiliatelink.offer.CampaignRules;
import com.affiliatelink.offer.dto.CampaignDto;
import com.affiliatelink.offer.dto.CreateCampaignReq;
import com.affiliatelink.offer.dto.CreateCampaignRes;
import com.affiliatelink.offer.mapper.CampaignMapper;
import com.affiliatelink.offer.model.Campaign;
import com.affiliatelink.offer.model.CampaignStatus;
import com.affiliatelink.offer.model.Offer;
import com.affiliatelink.offer.repository.CampaignRepository;
import com.affiliatelink.offer.repository.OfferRepository;
import com.affiliatelink.profile.ProfileApi;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.parameters.P;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@Service
@Slf4j
public class CampaignServiceImp implements  CampaignService {

    private final CampaignRepository campaignRepository;
    private final OfferRepository offerRepository;
    private final CampaignMapper campaignMapper;
    private final ProfileApi profileApi;
    private final ApplicationEventPublisher eventPublisher;

    public CampaignServiceImp(CampaignRepository campaignRepository, OfferRepository offerRepository,
                              CampaignMapper campaignMapper, ProfileApi profileApi,
                              ApplicationEventPublisher eventPublisher) {
        this.campaignRepository = campaignRepository;
        this.offerRepository = offerRepository;
        this.campaignMapper = campaignMapper;
        this.profileApi = profileApi;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN') or (hasRole('ADVERTISER') and @affiliateAuthorization.isOfferOwner(#offerId, authentication.principal.profileId))")
    public CreateCampaignRes createCampaign(@P("offerId") Long offerId, CreateCampaignReq req) {
        Offer offer = offerRepository.findById(offerId)
                .orElseThrow(() -> new OfferNotFoundException("this offer not exists"));

        if (!profileApi.isProfileAdvertiserActive(offer.getAdvertiserId())) {
            throw new AdvertiserNotActiveException("Advertiser " + offer.getAdvertiserId() + " is not active");
        }

        Campaign campaign = campaignMapper.toEntity(req);
        offer.addCampaign(campaign);

        return campaignMapper.toRes(campaignRepository.save(campaign));
    }
    @Transactional(readOnly = true)
    public Page<CampaignDashboardInfo> findCampaignsForAdvertiserDashboard(Long advertiserId, Pageable pageable) {
        return campaignRepository.findDashboardByAdvertiserId(advertiserId, pageable);
    }

    @Transactional(readOnly = true)
    public List<CreateCampaignRes> findByStatus(CampaignStatus status) {
        return campaignRepository.findByCampaignStatus(status).stream()
                .map(campaignMapper::toRes)
                .toList();
    }
    @Transactional
    @PreAuthorize("hasRole('ADMIN') or (hasRole('ADVERTISER') and @affiliateAuthorization.isCampaignOwner(#id, authentication.principal.profileId))")
    public void changeStatus(@P("id") Long id, CampaignStatus newStatus) {
        Campaign campaign = campaignRepository.findById(id)
                .orElseThrow(() -> new CampaignNotFoundException("this campaign not exists"));

        if (newStatus == CampaignStatus.ACTIVE) {
            List<Campaign> others = campaignRepository.findByOfferIdAndCampaignStatusAndIdNot(
                    campaign.getOffer().getId(), CampaignStatus.ACTIVE, id);

            for (Campaign other : others) {
                other.changeStatus(CampaignStatus.PAUSED);
                log.info("Business event campaign.paused - campaignId: {}, reason: replaced_by_another_active_campaign",
                        other.getId());
                eventPublisher.publishEvent(new CampaignStopped(other.getId()));
            }
            campaignRepository.flush();   // the pause reaches the database before the activation
        }

        campaign.changeStatus(newStatus);

        if (newStatus == CampaignStatus.PAUSED || newStatus == CampaignStatus.ENDED) {
            if (newStatus == CampaignStatus.PAUSED) {
                log.info("Business event campaign.paused - campaignId: {}, reason: status_changed_by_user",
                        campaign.getId());
            }
            eventPublisher.publishEvent(new CampaignStopped(campaign.getId()));
        }
    }
    @Transactional
    public List<CampaignDto>  findthedata(CampaignStatus status, LocalDate sdate , LocalDate edate){
        List<CampaignDto> list = campaignRepository.findcamping(status).stream().filter(campaign -> campaign.startDate().isAfter(sdate) && campaign.startDate().isBefore(edate) ).toList();
        return list;

    }

    @Transactional
    public boolean estcampaignactive(Long campaignId){
        Optional<Campaign> campaign = campaignRepository.findById(campaignId);
        if(campaign.isEmpty()){
            throw new CampaignNotFoundException("this campaign not found");

        }
        if (campaign.get().getCampaignStatus() != CampaignStatus.ACTIVE){
            throw new CampaignNotActiveException("this campaign is not active");
        }
        return true;

    }
    @Transactional(readOnly = true)
    public String findCampaignDestinationUrl(Long campaignId){
        return campaignRepository.findNameOfUrlById(campaignId);
    }

    @Transactional(readOnly = true)
    public CampaignRules findCampaignRules(Long campaignId) {
        Campaign campaign = campaignRepository.findById(campaignId)
                .orElseThrow(() -> new CampaignNotFoundException("this campaign not exists"));
        return toRules(campaign);
    }

    // not readOnly: it joins the transaction of the caller and keeps the row lock until that transaction ends
    @Transactional
    public CampaignRules lockCampaignRules(Long campaignId) {
        Campaign campaign = campaignRepository.findByIdForUpdate(campaignId)
                .orElseThrow(() -> new CampaignNotFoundException("this campaign not exists"));
        return toRules(campaign);
    }

    private CampaignRules toRules(Campaign campaign) {
        return new CampaignRules(
                campaign.getOffer().getAdvertiserId(),
                campaign.getPayoutModel().name(),
                campaign.getPayoutValue(),
                campaign.getBudget()
        );
    }
}
