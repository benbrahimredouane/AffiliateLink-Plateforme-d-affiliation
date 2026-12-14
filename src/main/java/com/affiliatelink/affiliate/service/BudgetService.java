package com.affiliatelink.affiliate.service;

import java.math.BigDecimal;

public interface BudgetService {
    // locks the campaign, checks the budget, and returns the commission amount to create
    public BigDecimal reserver(Long campaignId, BigDecimal orderAmount);
}
