package com.affiliatelink.affiliate.service;

import com.affiliatelink.affiliate.dto.partcipation.CreatePartRes;
import com.affiliatelink.affiliate.model.Participation;

public interface ParticipationService {
    public CreatePartRes rejoinder(Long publisherId ,Long campaignId);
    public Participation findByCodeIsEndingWith(String code);
}
