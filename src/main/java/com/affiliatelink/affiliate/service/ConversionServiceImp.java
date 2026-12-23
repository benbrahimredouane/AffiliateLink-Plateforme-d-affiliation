package com.affiliatelink.affiliate.service;

import com.affiliatelink.affiliate.config.AffiliateProperties;
import com.affiliatelink.affiliate.dto.postback.PostbackReq;
import com.affiliatelink.affiliate.dto.postback.PostbackRes;
import com.affiliatelink.affiliate.dto.postback.PostbackResult;
import com.affiliatelink.affiliate.model.Click;
import com.affiliatelink.affiliate.model.Conversion;
import com.affiliatelink.affiliate.model.ConversionType;
import com.affiliatelink.affiliate.repository.ClickRepository;
import com.affiliatelink.affiliate.repository.ConversionRepository;
import com.affiliatelink.common.exception.AttributionWindowExpiredException;
import com.affiliatelink.common.exception.ClickNotFoundException;
import com.affiliatelink.common.exception.ConversionTypeMismatchException;
import com.affiliatelink.common.exception.NotCampaignOwnerException;
import com.affiliatelink.offer.CampaignRules;
import com.affiliatelink.offer.OfferApi;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ConversionServiceImp implements ConversionService {
    private final ConversionRepository conversionRepository;
    private final ClickRepository clickRepository;
    private final OfferApi offerApi;
    private final CommissionService commissionService;
    private final AffiliateProperties affiliateProperties;

    @Transactional
    public PostbackResult enregistrer(Long advertiserId, PostbackReq req) {

        // 1. idempotence first: the same declaration sent again creates nothing
        Optional<Conversion> existing =
                conversionRepository.findByAdvertiserIdAndOrderId(advertiserId, req.orderId());
        if (existing.isPresent()) {
            return new PostbackResult(toRes(existing.get()), false);
        }

        // 2. the click must exist
        Click click = clickRepository.findById(req.clickId())
                .orElseThrow(() -> new ClickNotFoundException("this click not exists"));

        // 3. the click must belong to a campaign of this advertiser
        CampaignRules rules = offerApi.findCampaignRules(click.getParticipation().getCampaignId());
        if (!rules.advertiserId().equals(advertiserId)) {
            throw new NotCampaignOwnerException("this click is not from one of your campaigns");
        }

        // 4. attribution window
        // Read the attribution period from the application configuration.
        int attributionDays = affiliateProperties.getAttributionWindowDays();
        if (click.getCreatedAt().isBefore(LocalDateTime.now().minusDays(attributionDays))) {
            throw new AttributionWindowExpiredException(
                    "this click is older than " + attributionDays + " days");
        }

        // 5. the declared type must match the payout model of the campaign
        if (!typeMatches(req.type(), rules.payoutModel())) {
            throw new ConversionTypeMismatchException(
                    "type " + req.type() + " does not match the campaign model " + rules.payoutModel());
        }

        Conversion conversion = new Conversion();
        conversion.setClick(click);
        conversion.setAdvertiserId(advertiserId);
        conversion.setOrderId(req.orderId());
        conversion.setType(req.type());
        conversion.setOrderAmount(req.orderAmount());

        // flush now: if two identical requests arrive together, the unique constraint rejects the second one here
        Conversion saved = conversionRepository.saveAndFlush(conversion);

        // reserve the budget (locks the campaign) and create the EN_ATTENTE commission;
        // if the budget is not enough this throws, and the conversion above is rolled back
        commissionService.creerPourConversion(saved);

        return new PostbackResult(toRes(saved), true);
    }

    private boolean typeMatches(ConversionType type, String payoutModel) {
        return switch (type) {
            case LEAD -> payoutModel.equals("CPL");
            case SALE -> payoutModel.equals("CPA_FIXED") || payoutModel.equals("CPA_PERCENT");
        };
    }

    private PostbackRes toRes(Conversion conversion) {
        return new PostbackRes(
                conversion.getId(),
                conversion.getClick().getClickId(),
                conversion.getOrderId(),
                conversion.getType()
        );
    }
}
