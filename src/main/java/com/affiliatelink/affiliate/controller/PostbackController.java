package com.affiliatelink.affiliate.controller;

import com.affiliatelink.affiliate.dto.postback.PostbackReq;
import com.affiliatelink.affiliate.dto.postback.PostbackRes;
import com.affiliatelink.affiliate.dto.postback.PostbackResult;
import com.affiliatelink.affiliate.service.ConversionService;
import com.affiliatelink.affiliate.service.PostbackRateLimiter;
import com.affiliatelink.profile.security.model.UserPrincipal;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class PostbackController {
    private final ConversionService conversionService;
    private final PostbackRateLimiter postbackRateLimiter;

    @PreAuthorize("hasRole('ADVERTISER')")
    @PostMapping("/postbacks")
    public ResponseEntity<PostbackRes> declarer(@AuthenticationPrincipal UserPrincipal auth,
                                                @Valid @RequestBody PostbackReq req) {
        Long advertiserId = auth.getProfileId();

        postbackRateLimiter.checkLimit(advertiserId);

        PostbackResult result;

        try {
            result = conversionService.enregistrer(advertiserId, req);
        } catch (DataIntegrityViolationException exception) {
            // the same declaration arrived at the same time and won the race:
            // call again (new transaction), the idempotence check now finds it -> 200
            result = conversionService.enregistrer(advertiserId, req);
        }

        HttpStatus status = result.created() ? HttpStatus.CREATED : HttpStatus.OK;
        return ResponseEntity.status(status).body(result.conversion());
    }
}
