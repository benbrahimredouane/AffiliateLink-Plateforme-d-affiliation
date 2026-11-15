
package com.affiliatelink.offer.dto;

import com.affiliatelink.offer.model.Niche;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class CreateOfferReqValidationTest {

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
    void shouldRejectNullAdvertiserId() {
        CreateOfferReq req = new CreateOfferReq(
                null, "Offer", "Description",
                "https://example.com", Niche.TECH, Set.of("java")
        );

        assertThat(validator.validate(req)).isNotEmpty();
    }

    @Test
    void shouldRejectBlankTitle() {
        CreateOfferReq req = new CreateOfferReq(
                1L, " ", "Description",
                "https://example.com", Niche.TECH, Set.of("java")
        );

        assertThat(validator.validate(req)).isNotEmpty();
    }

    @Test
    void shouldRejectBlankDescription() {
        CreateOfferReq req = new CreateOfferReq(
                1L, "Offer", " ",
                "https://example.com", Niche.TECH, Set.of("java")
        );

        assertThat(validator.validate(req)).isNotEmpty();
    }

    @Test
    void shouldRejectInvalidLandingUrl() {
        CreateOfferReq req = new CreateOfferReq(
                1L, "Offer", "Description",
                "example.com", Niche.TECH, Set.of("java")
        );

        assertThat(validator.validate(req)).isNotEmpty();
    }

    @Test
    void shouldRejectNullNiche() {
        CreateOfferReq req = new CreateOfferReq(
                1L, "Offer", "Description",
                "https://example.com", null, Set.of("java")
        );

        assertThat(validator.validate(req)).isNotEmpty();
    }

    @Test
    void shouldRejectBlankTag() {
        CreateOfferReq req = new CreateOfferReq(
                1L, "Offer", "Description",
                "https://example.com", Niche.TECH, Set.of(" ")
        );

        assertThat(validator.validate(req)).isNotEmpty();
    }

    private CreateOfferReq createRequest() {
        return new CreateOfferReq(
                1L,
                "Java course",
                "Learn Java",
                "https://example.com",
                Niche.TECH,
                Set.of("java", "spring")
        );
    }
}
