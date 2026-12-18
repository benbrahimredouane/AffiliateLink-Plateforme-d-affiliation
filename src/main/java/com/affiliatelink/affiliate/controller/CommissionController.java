package com.affiliatelink.affiliate.controller;

import com.affiliatelink.affiliate.dto.commission.CommissionReq;
import com.affiliatelink.affiliate.service.CommissionService;
import com.affiliatelink.profile.model.Status;
import com.affiliatelink.profile.security.model.UserPrincipal;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class CommissionController {
    private final CommissionService commissionService;

    @PreAuthorize("hasRole('ADVERTISER')")
    @PatchMapping("/v1/commissions/{id}")
    public ResponseEntity<Object> decider(@PathVariable("id") Long commissionId , @AuthenticationPrincipal UserPrincipal user , @Valid @RequestBody CommissionReq req){

        Long advertiserId = user.getProfileId();

        commissionService.decider(advertiserId , commissionId , req);

        return ResponseEntity.status(HttpStatus.OK).build();

    }

}
