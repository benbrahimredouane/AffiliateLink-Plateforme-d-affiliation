
package com.affiliatelink.offer.dto;

import com.affiliatelink.offer.model.Niche;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;

class UpdateOfferReqValidationTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void setUp() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void tearDown() {
        factory.close();
    }

    @Test
    void shouldAcceptValidRequest() {
        assertThat(validator.validate(createRequest())).isEmpty();
    }

    @Test
    void shouldRejectNullTags() {
        UpdateOfferReq req = new UpdateOfferReq(
                "Offer",
                "Description",
                "https://example.com",
                Niche.TECH,
                null
        );

        assertThat(validator.validate(req)).isNotEmpty();
    }

    @Test
    void shouldRejectMoreThanTwentyTags() {
        Set<String> tags = IntStream.range(0, 21)
                .mapToObj(i -> "tag" + i)
                .collect(Collectors.toSet());

        UpdateOfferReq req = new UpdateOfferReq(
                "Offer",
                "Description",
                "https://example.com",
                Niche.TECH,
                tags
        );

        assertThat(validator.validate(req)).isNotEmpty();
    }

    @Test
    void shouldRejectInvalidUrl() {
        UpdateOfferReq req = new UpdateOfferReq(
                "Offer",
                "Description",
                "example.com",
                Niche.TECH,
                Set.of("java")
        );

        assertThat(validator.validate(req)).isNotEmpty();
    }

    @Test
    void shouldRejectBlankTitle() {
        UpdateOfferReq req = new UpdateOfferReq(
                " ",
                "Description",
                "https://example.com",
                Niche.TECH,
                Set.of("java")
        );

        assertThat(validator.validate(req)).isNotEmpty();
    }

    private UpdateOfferReq createRequest() {
        return new UpdateOfferReq(
                "Offer",
                "Description",
                "https://example.com",
                Niche.TECH,
                Set.of("java", "spring")
        );
    }
}
