package com.affiliatelink.affiliate.controller;

import com.affiliatelink.affiliate.dto.clicktrack.ClickTrackRes;
import com.affiliatelink.affiliate.model.Click;
import com.affiliatelink.affiliate.model.Participation;
import com.affiliatelink.affiliate.repository.ParticipationRepository;
import com.affiliatelink.affiliate.service.TrackingService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriBuilder;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.Optional;

@RestController
@RequiredArgsConstructor
@RequestMapping("/r")
public class RedirectionController {
    private final TrackingService trackingService;

    @GetMapping("/{code}")
    public ResponseEntity<Void> enregistrerClic(@PathVariable("code") String code,
                                                HttpServletRequest request) {
        String purpose = request.getHeader("Sec-Purpose");
        String legacyPurpose = request.getHeader("Purpose");
        if ((purpose != null && purpose.contains("prefetch"))
                || "prefetch".equalsIgnoreCase(legacyPurpose)) {
            return ResponseEntity.status(HttpStatus.NO_CONTENT).build(); // don't track
        }

        ClickTrackRes click = trackingService.enregisterClick(code, request.getRemoteAddr());

        URI redirectUrl = UriComponentsBuilder
                .fromUriString(click.destinationUrl())
                .queryParam("aff_click_id", click.clickId())
                .build().encode().toUri();

        return ResponseEntity.status(HttpStatus.FOUND).location(redirectUrl).build();
    }
}
