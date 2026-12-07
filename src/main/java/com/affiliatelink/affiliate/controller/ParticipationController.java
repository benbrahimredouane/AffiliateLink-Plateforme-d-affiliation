package com.affiliatelink.affiliate.controller;

import com.affiliatelink.affiliate.dto.CreatePartReq;
import com.affiliatelink.affiliate.dto.CreatePartRes;
import com.affiliatelink.affiliate.service.ParticipationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class ParticipationController {
    private final ParticipationService participationService;

    @PostMapping("/campaigns/{id}/participations")
    public CreatePartRes rejoinder(@PathVariable("id") Long publisherId ,@Valid @RequestBody CreatePartReq req){
      return participationService.rejoinder(publisherId , req.campaignId());

    }
}
