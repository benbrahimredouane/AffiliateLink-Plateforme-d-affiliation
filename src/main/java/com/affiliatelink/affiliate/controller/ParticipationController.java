package com.affiliatelink.affiliate.controller;

import com.affiliatelink.affiliate.dto.partcipation.CreatePartRes;
import com.affiliatelink.affiliate.service.ParticipationService;

import com.affiliatelink.profile.security.model.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class ParticipationController {
    private final ParticipationService participationService;

    @PreAuthorize("hasRole('PUBLISHER')")
    @PostMapping("/campaigns/{id}/participations")
    public ResponseEntity<CreatePartRes> rejoinder(@AuthenticationPrincipal UserPrincipal auth, @PathVariable("id") Long campaignId){
        Long publisherId = auth.getProfileId();
      return ResponseEntity.status(HttpStatus.CREATED).body(participationService.rejoinder(publisherId , campaignId));

    }
}
