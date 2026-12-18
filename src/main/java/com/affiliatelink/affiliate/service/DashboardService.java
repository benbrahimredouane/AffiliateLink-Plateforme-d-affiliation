package com.affiliatelink.affiliate.service;

import com.affiliatelink.affiliate.dto.dashboard.AdvertiserCampaignDashboardRes;
import com.affiliatelink.affiliate.dto.dashboard.PublisherParticipationDashboardRes;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface DashboardService {
    Page<PublisherParticipationDashboardRes> findPublisherDashboard(Long publisherId, Pageable pageable);

    Page<AdvertiserCampaignDashboardRes> findAdvertiserDashboard(Long advertiserId, Pageable pageable);
}
