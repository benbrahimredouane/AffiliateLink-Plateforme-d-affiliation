package com.affiliatelink.affiliate.service;

import com.affiliatelink.affiliate.dto.dashboard.AdvertiserCampaignDashboardRes;
import com.affiliatelink.affiliate.dto.dashboard.PublisherParticipationDashboardRes;
import com.affiliatelink.affiliate.dto.dashboard.RejectedCommissionRes;
import com.affiliatelink.affiliate.model.Commission;
import com.affiliatelink.affiliate.model.CommissionStatus;
import com.affiliatelink.affiliate.model.Participation;
import com.affiliatelink.affiliate.repository.ClickRepository;
import com.affiliatelink.affiliate.repository.CommissionRepository;
import com.affiliatelink.affiliate.repository.ConversionRepository;
import com.affiliatelink.affiliate.repository.ParticipationRepository;
import com.affiliatelink.offer.CampaignDashboardInfo;
import com.affiliatelink.offer.OfferApi;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DashboardServiceImp implements DashboardService {

    private final ParticipationRepository participationRepository;
    private final ClickRepository clickRepository;
    private final ConversionRepository conversionRepository;
    private final CommissionRepository commissionRepository;
    private final OfferApi offerApi;

    @Override
    @Transactional(readOnly = true)
    public Page<PublisherParticipationDashboardRes> findPublisherDashboard(Long publisherId, Pageable pageable) {
        return participationRepository.findByPublisherId(publisherId, pageable)
                .map(participation -> toPublisherDashboard(publisherId, participation));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AdvertiserCampaignDashboardRes> findAdvertiserDashboard(Long advertiserId, Pageable pageable) {
        return offerApi.findCampaignsForAdvertiserDashboard(advertiserId, pageable)
                .map(this::toAdvertiserDashboard);
    }

    private PublisherParticipationDashboardRes toPublisherDashboard(
            Long publisherId, Participation participation
    ) {
        Long participationId = participation.getId();
        Long campaignId = participation.getCampaignId();

        return new PublisherParticipationDashboardRes(
                participationId,
                campaignId,
                participation.getAffiliateLink(),
                clickRepository.countByParticipation_IdAndBillableTrue(participationId),
                clickRepository.countByParticipation_IdAndBillableFalse(participationId),
                conversionRepository.countByClick_Participation_Id(participationId),
                commissionRepository.sumAmountByPublisherIdAndCampaignIdAndStatus(
                        publisherId, campaignId, CommissionStatus.EN_ATTENTE),
                commissionRepository.sumAmountByPublisherIdAndCampaignIdAndStatus(
                        publisherId, campaignId, CommissionStatus.VALIDEE),
                commissionRepository.sumAmountByPublisherIdAndCampaignIdAndStatus(
                        publisherId, campaignId, CommissionStatus.REFUSEE),
                findRejectedCommissions(publisherId, campaignId)
        );
    }

    private AdvertiserCampaignDashboardRes toAdvertiserDashboard(CampaignDashboardInfo campaign) {
        Long campaignId = campaign.campaignId();
        BigDecimal pending = commissionRepository.sumAmountByCampaignIdAndStatus(
                campaignId, CommissionStatus.EN_ATTENTE);
        BigDecimal validated = commissionRepository.sumAmountByCampaignIdAndStatus(
                campaignId, CommissionStatus.VALIDEE);
        BigDecimal refused = commissionRepository.sumAmountByCampaignIdAndStatus(
                campaignId, CommissionStatus.REFUSEE);

        return new AdvertiserCampaignDashboardRes(
                campaignId,
                campaign.campaignName(),
                campaign.budget(),
                clickRepository.countByParticipation_CampaignIdAndBillableTrue(campaignId),
                clickRepository.countByParticipation_CampaignIdAndBillableFalse(campaignId),
                conversionRepository.countByClick_Participation_CampaignId(campaignId),
                pending,
                validated,
                refused,
                pending.add(validated),
                findRejectedCommissions(campaignId)
        );
    }

    private List<RejectedCommissionRes> findRejectedCommissions(Long publisherId, Long campaignId) {
        return commissionRepository.findByPublisherIdAndCampaignIdAndStatus(
                        publisherId, campaignId, CommissionStatus.REFUSEE)
                .stream()
                .map(this::toRejectedCommission)
                .toList();
    }

    private List<RejectedCommissionRes> findRejectedCommissions(Long campaignId) {
        return commissionRepository.findByCampaignIdAndStatus(campaignId, CommissionStatus.REFUSEE)
                .stream()
                .map(this::toRejectedCommission)
                .toList();
    }

    private RejectedCommissionRes toRejectedCommission(Commission commission) {
        return new RejectedCommissionRes(
                commission.getId(),
                commission.getAmount(),
                commission.getRejectionReason()
        );
    }
}
