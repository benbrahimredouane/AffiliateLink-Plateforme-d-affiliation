package com.affiliatelink.affiliate.dto.dashboard;

import java.math.BigDecimal;

public record RejectedCommissionRes(
        Long commissionId,
        BigDecimal amount,
        String motif
) {
}
