package com.affiliatelink.affiliate.controller;

import com.affiliatelink.affiliate.dto.postback.PostbackReq;
import com.affiliatelink.affiliate.dto.postback.PostbackRes;
import com.affiliatelink.affiliate.dto.postback.PostbackResult;
import com.affiliatelink.affiliate.service.ConversionService;
import com.affiliatelink.affiliate.service.PostbackRateLimiter;
import com.affiliatelink.common.exception.AttributionWindowExpiredException;
import com.affiliatelink.common.exception.BudgetExhaustedException;
import com.affiliatelink.common.exception.ClickNotFoundException;
import com.affiliatelink.common.exception.ConversionTypeMismatchException;
import com.affiliatelink.common.exception.NotCampaignOwnerException;
import com.affiliatelink.common.exception.PostbackRateLimitExceededException;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import io.micrometer.observation.Observation;
import io.micrometer.observation.ObservationRegistry;
import com.affiliatelink.profile.security.model.UserPrincipal;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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
@Slf4j
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class PostbackController {
    private final ConversionService conversionService;
    private final PostbackRateLimiter postbackRateLimiter;
    private final MeterRegistry meterRegistry;
    private final ObservationRegistry observationRegistry;

    @PreAuthorize("hasRole('ADVERTISER')")
    @PostMapping("/postbacks")
    public ResponseEntity<PostbackRes> declarer(@AuthenticationPrincipal UserPrincipal auth,
                                                @Valid @RequestBody PostbackReq req) {
        Long advertiserId = auth.getProfileId();

        try {
            postbackRateLimiter.checkLimit(advertiserId);
        } catch (PostbackRateLimitExceededException exception) {
            meterRegistry.counter("affiliate.postbacks.limites").increment();
            throw exception;
        }

        // The timer starts after rate limiting: limited requests have their own counter.
        Timer.Sample sample = Timer.start(meterRegistry);
        try {
            PostbackResult result;
            try {
                result = observePostback(advertiserId, req);
            } catch (DataIntegrityViolationException exception) {
                // A concurrent duplicate may have won the unique-constraint race.
                // Retry after the failed transaction so the idempotence check can return it.
                result = observePostback(advertiserId, req);
            }

            String resultat = result.created() ? "accepte" : "doublon";
            recordPostback(sample, resultat, "AUCUNE");

            HttpStatus status = result.created() ? HttpStatus.CREATED : HttpStatus.OK;
            return ResponseEntity.status(status).body(result.conversion());
        } catch (RuntimeException exception) {
            log.warn("Business event postback.rejected - advertiserId: {}, clickId: {}, errorType: {}",
                    advertiserId, req.clickId(), exception.getClass().getSimpleName());
            String raison = rejectionReason(exception);
            if (raison != null) {
                recordPostback(sample, "refuse", raison);
            }
            throw exception;
        }
    }

    // This creates a child span inside the HTTP request trace.
    private PostbackResult observePostback(Long advertiserId, PostbackReq req) {
        return Observation.createNotStarted("affiliate.postback.process", observationRegistry)
                .lowCardinalityKeyValue("operation", "postback")
                .observe(() -> conversionService.enregistrer(advertiserId, req));
    }

    private void recordPostback(Timer.Sample sample, String resultat, String raison) {
        sample.stop(Timer.builder("affiliate.postbacks")
                .tag("resultat", resultat)
                .tag("raison", raison)
                .register(meterRegistry));
    }

    private String rejectionReason(RuntimeException exception) {
        if (exception instanceof ClickNotFoundException) {
            return "CLIC_INCONNU";
        }
        if (exception instanceof NotCampaignOwnerException) {
            return "AUTRE_MARQUE";
        }
        if (exception instanceof AttributionWindowExpiredException) {
            return "FENETRE_DEPASSEE";
        }
        if (exception instanceof ConversionTypeMismatchException) {
            return "TYPE_INCOMPATIBLE";
        }
        if (exception instanceof BudgetExhaustedException) {
            return "BUDGET_EPUISE";
        }
        return null;

    }
}
