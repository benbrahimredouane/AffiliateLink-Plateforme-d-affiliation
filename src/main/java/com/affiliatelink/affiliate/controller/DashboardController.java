package com.affiliatelink.affiliate.controller;

import com.affiliatelink.affiliate.dto.dashboard.AdvertiserCampaignDashboardRes;
import com.affiliatelink.affiliate.dto.dashboard.PublisherParticipationDashboardRes;
import com.affiliatelink.affiliate.service.DashboardService;
import com.affiliatelink.profile.security.model.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;



@RestController
@RequestMapping("/api/v1/dashboard")
@RequiredArgsConstructor
public class DashboardController {
    private final DashboardService dashboardService;

    @PreAuthorize("hasRole('PUBLISHER')")
    @GetMapping("/publisher/participations")
    public ResponseEntity<Page<PublisherParticipationDashboardRes>> publisherDashboard(
            @AuthenticationPrincipal UserPrincipal user,
            @PageableDefault(size = 10, sort = "id") Pageable pageable
    ) {
        Page<PublisherParticipationDashboardRes> result =
                dashboardService.findPublisherDashboard(user.getProfileId(), pageable);

        return ResponseEntity.status(HttpStatus.OK).body(result);
    }

    @PreAuthorize("hasRole('ADVERTISER')")
    @GetMapping("/advertiser/campaigns")
    public ResponseEntity<Page<AdvertiserCampaignDashboardRes>> advertiserDashboard(
            @AuthenticationPrincipal UserPrincipal user,
            @PageableDefault(size = 10, sort = "id") Pageable pageable
    ) {
        Page<AdvertiserCampaignDashboardRes> result =
                dashboardService.findAdvertiserDashboard(user.getProfileId(), pageable);

        return ResponseEntity.status(HttpStatus.OK).body(result);
    }
}
