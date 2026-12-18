package com.affiliatelink.affiliate.service;

import com.affiliatelink.common.event.BudgetEpuise;
import com.affiliatelink.affiliate.repository.CommissionRepository;
import com.affiliatelink.common.exception.BudgetExhaustedException;
import com.affiliatelink.common.exception.MissingOrderAmountException;
import com.affiliatelink.offer.CampaignRules;
import com.affiliatelink.offer.OfferApi;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
@RequiredArgsConstructor
public class BudgetServiceImp implements BudgetService {
    private final OfferApi offerApi;
    private final CommissionRepository commissionRepository;
    private final ApplicationEventPublisher applicationEventPublisher;

    // joins the transaction of the caller: the lock on the campaign lives until that transaction ends,
    // so two simultaneous reservations on the same campaign run one after the other
    @Transactional
    public BigDecimal reserver(Long campaignId, BigDecimal orderAmount) {
        CampaignRules rules = offerApi.lockCampaignRules(campaignId);

        BigDecimal amount = computeAmount(rules, orderAmount);

        BigDecimal committed = commissionRepository.sumCommittedByCampaignId(campaignId);
        BigDecimal remaining = rules.budget().subtract(committed);

        if (amount.compareTo(remaining) > 0) {
            throw new BudgetExhaustedException("the budget of this campaign is exhausted");
        }

        BigDecimal remainingAfter = remaining.subtract(amount);
        if (isExhausted(rules, remainingAfter)) {
            applicationEventPublisher.publishEvent(new BudgetEpuise(campaignId));
        }

        return amount;
    }

    private BigDecimal computeAmount(CampaignRules rules, BigDecimal orderAmount) {
        if (rules.payoutModel().equals("CPA_PERCENT")) {
            if (orderAmount == null) {
                throw new MissingOrderAmountException("orderAmount is required for a percentage campaign");
            }
            return orderAmount.multiply(rules.payoutValue())
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        }
        return rules.payoutValue();
    }

    // exhausted = not enough left for one more commission
    private boolean isExhausted(CampaignRules rules, BigDecimal remainingAfter) {
        if (rules.payoutModel().equals("CPA_PERCENT")) {
            return remainingAfter.signum() <= 0;   // the next amount is unknown, so only zero is sure
        }
        return remainingAfter.compareTo(rules.payoutValue()) < 0;
    }
}
