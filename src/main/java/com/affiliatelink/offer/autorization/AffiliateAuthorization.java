package com.affiliatelink.offer.autorization;

import com.affiliatelink.offer.repository.CampaignRepository;
import com.affiliatelink.offer.repository.OfferRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component("affiliateAuthorization")
public class AffiliateAuthorization {

    private final OfferRepository offerRepository;
    private final CampaignRepository campaignRepository;

    public AffiliateAuthorization(
            OfferRepository offerRepository,
            CampaignRepository campaignRepository
    ) {
        this.offerRepository = offerRepository;
        this.campaignRepository = campaignRepository;
    }

    @Transactional(readOnly = true)
    public boolean isOfferOwner(Long offerId, Long profileId) {
        return offerRepository.existsByIdAndAdvertiserId(offerId, profileId);
    }

    @Transactional(readOnly = true)
    public boolean isCampaignOwner(Long campaignId, Long profileId) {
        return campaignRepository.existsByIdAndOfferAdvertiserId(campaignId, profileId);
    }
}
