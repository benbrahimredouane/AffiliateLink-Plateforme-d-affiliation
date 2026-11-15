
package com.affiliatelink.offer.dto;

import com.affiliatelink.offer.model.CampaignStatus;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ChangeCampaignStatusReqTest {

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
    void shouldAcceptValidStatus() {
        ChangeCampaignStatusReq req =
                new ChangeCampaignStatusReq(CampaignStatus.ACTIVE);

        assertThat(validator.validate(req)).isEmpty();
    }

    @Test
    void shouldRejectNullStatus() {
        ChangeCampaignStatusReq req =
                new ChangeCampaignStatusReq(null);

        assertThat(validator.validate(req)).isNotEmpty();
    }
}
