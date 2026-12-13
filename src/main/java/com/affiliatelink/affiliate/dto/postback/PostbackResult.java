package com.affiliatelink.affiliate.dto.postback;

// created = true  -> new conversion (201)
// created = false -> the same declaration was already received (200)
public record PostbackResult(
        PostbackRes conversion,
        boolean created
) {
}
