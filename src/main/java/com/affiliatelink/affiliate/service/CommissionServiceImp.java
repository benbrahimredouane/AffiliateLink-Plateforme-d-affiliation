package com.affiliatelink.affiliate.service;

import com.affiliatelink.affiliate.model.Click;
import com.affiliatelink.affiliate.model.Commission;
import com.affiliatelink.affiliate.model.Conversion;
import com.affiliatelink.affiliate.repository.CommissionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class CommissionServiceImp implements CommissionService {
    private final CommissionRepository commissionRepository;
    private final BudgetService budgetService;

    // CPC: one commission per billable click
    @Transactional
    public Commission creerPourClick(Click click) {
        Long campaignId = click.getParticipation().getCampaignId();
        BigDecimal amount = budgetService.reserver(campaignId, null);

        Commission commission = new Commission();
        commission.setCampaignId(campaignId);
        commission.setPublisherId(click.getParticipation().getPublisherId());
        commission.setClick(click);
        commission.setAmount(amount);
        return commissionRepository.save(commission);
    }

    // CPL / CPA: one commission per declared conversion
    @Transactional
    public Commission creerPourConversion(Conversion conversion) {
        Click click = conversion.getClick();
        Long campaignId = click.getParticipation().getCampaignId();
        BigDecimal amount = budgetService.reserver(campaignId, conversion.getOrderAmount());

        Commission commission = new Commission();
        commission.setCampaignId(campaignId);
        commission.setPublisherId(click.getParticipation().getPublisherId());
        commission.setConversion(conversion);
        commission.setAmount(amount);
        return commissionRepository.save(commission);
    }
}
