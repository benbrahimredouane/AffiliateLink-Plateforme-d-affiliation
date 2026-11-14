package com.affiliatelink.offer.service;

import com.affiliatelink.offer.dto.*;
import com.affiliatelink.offer.model.Niche;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface OfferService {
    public CreateOfferRes createOffer(CreateOfferReq req);
    public FindOfferRes findbyId(Long id);
    public FindOfferRes update(Long id, UpdateOfferReq req);
    public Page<SearchOfferRes> search(Niche niche, Long advertiserId, String tag,
                                       String keyword, Pageable pageable);
}
