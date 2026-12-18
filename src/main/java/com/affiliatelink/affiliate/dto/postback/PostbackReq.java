package com.affiliatelink.affiliate.dto.postback;

import com.affiliatelink.affiliate.model.ConversionType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record PostbackReq(
        @NotBlank
        String clickId,
        @NotBlank
        String orderId,
        @NotNull
        ConversionType type,
        // needed only for a percentage campaign (CPA_PERCENT)
        @Positive
        BigDecimal orderAmount
) {
}
