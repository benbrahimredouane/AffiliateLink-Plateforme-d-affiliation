package com.affiliatelink.affiliate.controller;

import com.affiliatelink.affiliate.dto.postback.PostbackReq;
import com.affiliatelink.affiliate.dto.postback.PostbackRes;
import com.affiliatelink.affiliate.dto.postback.PostbackResult;
import com.affiliatelink.affiliate.model.ConversionType;
import com.affiliatelink.affiliate.service.ConversionService;
import com.affiliatelink.affiliate.service.PostbackRateLimiter;
import com.affiliatelink.common.exception.AttributionWindowExpiredException;
import com.affiliatelink.common.exception.BudgetExhaustedException;
import com.affiliatelink.common.exception.ClickNotFoundException;
import com.affiliatelink.common.exception.ConversionTypeMismatchException;
import com.affiliatelink.common.exception.NotCampaignOwnerException;
import com.affiliatelink.common.exception.PostbackRateLimitExceededException;
import com.affiliatelink.profile.security.model.UserPrincipal;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import io.micrometer.observation.ObservationRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;
import org.springframework.http.HttpStatus;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class PostbackControllerMetricsTest {

    private ConversionService conversionService;
    private PostbackRateLimiter rateLimiter;
    private SimpleMeterRegistry registry;
    private PostbackController controller;
    private final UserPrincipal advertiser = new UserPrincipal(7L, "advertiser@example.com", "password", "ROLE_ADVERTISER");
    private final PostbackReq request = new PostbackReq("click-1", "order-1", ConversionType.SALE, null);
    private final PostbackRes response = new PostbackRes(1L, "click-1", "order-1", ConversionType.SALE);

    @BeforeEach
    void setUp() {
        conversionService = mock(ConversionService.class);
        rateLimiter = mock(PostbackRateLimiter.class);
        registry = new SimpleMeterRegistry();
        controller = new PostbackController(conversionService, rateLimiter, registry, ObservationRegistry.create());
    }

    @Test
    void shouldTimeAcceptedAndDuplicatePostbacksWithAllowedTags() {
        when(conversionService.enregistrer(7L, request))
                .thenReturn(new PostbackResult(response, true), new PostbackResult(response, false));

        assertThat(controller.declarer(advertiser, request).getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(controller.declarer(advertiser, request).getStatusCode()).isEqualTo(HttpStatus.OK);

        assertThat(registry.get("affiliate.postbacks")
                .tag("resultat", "accepte").tag("raison", "AUCUNE").timer().count()).isEqualTo(1);
        assertThat(registry.get("affiliate.postbacks")
                .tag("resultat", "doublon").tag("raison", "AUCUNE").timer().count()).isEqualTo(1);
        assertThat(registry.find("affiliate.postbacks").meters())
                .allSatisfy(meter -> assertThat(meter.getId().getTags())
                        .extracting("key").containsExactlyInAnyOrder("resultat", "raison"));
        assertThat(registry.find("affiliate.postbacks").meters())
                .allSatisfy(meter -> assertThat(((io.micrometer.core.instrument.Timer) meter)
                        .totalTime(java.util.concurrent.TimeUnit.NANOSECONDS)).isPositive());
    }

    @ParameterizedTest
    @MethodSource("businessRejections")
    void shouldRecordBusinessRejectionWithItsExactReason(RuntimeException exception, String reason) {
        when(conversionService.enregistrer(7L, request)).thenThrow(exception);

        assertThatThrownBy(() -> controller.declarer(advertiser, request))
                .isSameAs(exception);

        assertThat(registry.get("affiliate.postbacks")
                .tag("resultat", "refuse").tag("raison", reason).timer().count()).isEqualTo(1);
    }

    static Stream<org.junit.jupiter.params.provider.Arguments> businessRejections() {
        return Stream.of(
                org.junit.jupiter.params.provider.Arguments.of(new ClickNotFoundException("unknown click"), "CLIC_INCONNU"),
                org.junit.jupiter.params.provider.Arguments.of(new NotCampaignOwnerException("other advertiser"), "AUTRE_MARQUE"),
                org.junit.jupiter.params.provider.Arguments.of(new AttributionWindowExpiredException("expired"), "FENETRE_DEPASSEE"),
                org.junit.jupiter.params.provider.Arguments.of(new ConversionTypeMismatchException("wrong type"), "TYPE_INCOMPATIBLE"),
                org.junit.jupiter.params.provider.Arguments.of(new BudgetExhaustedException("no budget"), "BUDGET_EPUISE")
        );
    }

    @Test
    void shouldCountRateLimitedPostbackOnlyInDedicatedCounter() {
        doThrow(new PostbackRateLimitExceededException(30)).when(rateLimiter).checkLimit(7L);

        assertThatThrownBy(() -> controller.declarer(advertiser, request))
                .isInstanceOf(PostbackRateLimitExceededException.class);

        assertThat(registry.get("affiliate.postbacks.limites").counter().count()).isEqualTo(1);
        assertThat(registry.get("affiliate.postbacks.limites").counter().getId().getTags()).isEmpty();
        assertThat(registry.find("affiliate.postbacks").timer()).isNull();
        verifyNoInteractions(conversionService);
    }
}
