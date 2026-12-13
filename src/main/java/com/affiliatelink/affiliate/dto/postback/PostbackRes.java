package com.affiliatelink.affiliate.dto.postback;

import com.affiliatelink.affiliate.model.ConversionType;

public record PostbackRes(
        Long conversionId,
        String clickId,
        String orderId,
        ConversionType type
) {
}
