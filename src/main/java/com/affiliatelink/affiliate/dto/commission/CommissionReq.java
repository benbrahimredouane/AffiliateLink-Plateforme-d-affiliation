package com.affiliatelink.affiliate.dto.commission;

import com.affiliatelink.affiliate.model.CommissionStatus;
import jakarta.validation.constraints.NotNull;

public record CommissionReq(
        @NotNull
        CommissionStatus dission,

        String motif
) {
}
