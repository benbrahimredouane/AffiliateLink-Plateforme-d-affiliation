package com.affiliatelink.affiliate.service;

import com.affiliatelink.affiliate.dto.postback.PostbackReq;
import com.affiliatelink.affiliate.dto.postback.PostbackResult;

public interface ConversionService {
    public PostbackResult enregistrer(Long advertiserId, PostbackReq req);
}
