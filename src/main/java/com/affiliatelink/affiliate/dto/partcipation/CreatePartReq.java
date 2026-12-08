package com.affiliatelink.affiliate.dto.partcipation;

import jakarta.validation.constraints.NotNull;

public record CreatePartReq (
        @NotNull
        Long campaignId
){
}
