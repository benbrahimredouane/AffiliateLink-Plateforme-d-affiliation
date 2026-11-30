package com.affiliatelink.offer.dto;

import com.affiliatelink.offer.model.CampaignStatus;

import java.time.LocalDate;

//c.name , c.startDate , o.title
public record CampaignDto(
        String nom,
        LocalDate startDate,
        CampaignStatus status

) {
}
