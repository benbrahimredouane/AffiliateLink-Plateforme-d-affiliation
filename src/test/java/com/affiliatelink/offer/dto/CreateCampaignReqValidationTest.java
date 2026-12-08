
package com.affiliatelink.offer.dto;

import com.affiliatelink.offer.model.PayoutModel;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class CreateCampaignReqValidationTest {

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
    void shouldAcceptValidCpaPercentBetweenZeroAndOneHundred() {
        CreateCampaignReq req = createRequest(
                PayoutModel.CPA_PERCENT,
                "15.50"
        );

        assertThat(validator.validate(req)).isEmpty();
    }

    @Test
    void shouldRejectZeroPercent() {
        CreateCampaignReq req = createRequest(
                PayoutModel.CPA_PERCENT,
                "0"
        );

        assertThat(validator.validate(req)).isNotEmpty();
    }

    @Test
    void shouldRejectPercentGreaterThanOneHundred() {
        CreateCampaignReq req = createRequest(
                PayoutModel.CPA_PERCENT,
                "100.01"
        );

        assertThat(validator.validate(req)).isNotEmpty();
    }

    @Test
    void shouldAcceptOneHundredPercent() {
        CreateCampaignReq req = createRequest(
                PayoutModel.CPA_PERCENT,
                "100"
        );

        assertThat(validator.validate(req)).isEmpty();
    }

    @Test
    void shouldRejectZeroPayoutForCpc() {
        CreateCampaignReq req = createRequest(
                PayoutModel.CPC,
                "0"
        );

        assertThat(validator.validate(req)).isNotEmpty();
    }

    @Test
    void shouldRejectNegativePayout() {
        CreateCampaignReq req = createRequest(
                PayoutModel.CPC,
                "-10"
        );

        assertThat(validator.validate(req)).isNotEmpty();
    }

    @Test
    void shouldRejectEndDateBeforeStartDate() {
        CreateCampaignReq req = new CreateCampaignReq(
                "Test campaign",
                LocalDate.now().plusDays(10),
                LocalDate.now().plusDays(5),
                new BigDecimal("1000"),
                PayoutModel.CPC,
                new BigDecimal("10")
        );

        assertThat(validator.validate(req)).isNotEmpty();
    }

    @Test
    void shouldRejectEndDateEqualToStartDate() {
        LocalDate date = LocalDate.now().plusDays(5);

        CreateCampaignReq req = new CreateCampaignReq(
                "Test campaign",
                date,
                date,
                new BigDecimal("1000"),
                PayoutModel.CPC,
                new BigDecimal("10")
        );

        assertThat(validator.validate(req)).isNotEmpty();
    }

    @Test
    void shouldRejectBlankCampaignName() {
        CreateCampaignReq req = new CreateCampaignReq(
                " ",
                LocalDate.now(),
                LocalDate.now().plusDays(5),
                new BigDecimal("1000"),
                PayoutModel.CPC,
                new BigDecimal("10")
        );

        assertThat(validator.validate(req)).isNotEmpty();
    }

    @Test
    void shouldRejectZeroBudget() {
        CreateCampaignReq req = new CreateCampaignReq(
                "Test campaign",
                LocalDate.now(),
                LocalDate.now().plusDays(5),
                BigDecimal.ZERO,
                PayoutModel.CPC,
                new BigDecimal("10")
        );

        assertThat(validator.validate(req)).isNotEmpty();
    }

    private CreateCampaignReq createRequest(
            PayoutModel payoutModel,
            String payoutValue
    ) {
        return new CreateCampaignReq(
                "Test campaign",
                LocalDate.now(),
                LocalDate.now().plusDays(10),
                new BigDecimal("1000"),
                payoutModel,
                new BigDecimal(payoutValue)
        );
    }
}
