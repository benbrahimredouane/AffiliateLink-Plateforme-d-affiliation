package com.affiliatelink.affiliate.controller;

import com.affiliatelink.affiliate.dto.partcipation.CreatePartReq;
import com.affiliatelink.affiliate.dto.partcipation.CreatePartRes;
import com.affiliatelink.affiliate.service.ParticipationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class ParticipationController {
    private final ParticipationService participationService;

    @PreAuthorize("hasRole('PUBLISHER')")
    @PostMapping("/campaigns/{id}/participations")
    public ResponseEntity<CreatePartRes> rejoinder(@PathVariable("id") Long publisherId , @Valid @RequestBody CreatePartReq req){
      return ResponseEntity.status(HttpStatus.CREATED).body(participationService.rejoinder(publisherId , req.campaignId()));

    }
}
