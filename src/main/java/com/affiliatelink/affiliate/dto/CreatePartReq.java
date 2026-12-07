package com.affiliatelink.affiliate.dto;

import jakarta.validation.constraints.NotNull;

public record CreatePartReq (
        @NotNull
        Long campaignId
){
}
