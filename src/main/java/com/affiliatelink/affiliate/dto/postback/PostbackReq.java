package com.affiliatelink.affiliate.dto.postback;

import com.affiliatelink.affiliate.model.ConversionType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record PostbackReq(
        @NotBlank
        String clickId,
        @NotBlank
        String orderId,
        @NotNull
        ConversionType type
) {
}
