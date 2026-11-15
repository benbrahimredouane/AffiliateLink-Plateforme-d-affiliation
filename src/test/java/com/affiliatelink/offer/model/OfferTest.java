
package com.affiliatelink.offer.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class OfferTest {


    private Offer createOffer() {
        Offer offer = new Offer();

        offer.setId(1L);
        offer.setAdvertiserId(10L);
        offer.setTitle("Old title");
        offer.setDescription("Old description");
        offer.setLandingUrl("https://old.example.com");
        offer.setNiche(Niche.TECH);

        return offer;
    }


    @Test
    void shouldUpdateOfferInformation() {
        Offer offer = createOffer();

        offer.update(
                "New title",
                "New description",
                "https://new.example.com",
                Niche.GAMING
        );

        assertThat(offer.getTitle()).isEqualTo("New title");
        assertThat(offer.getDescription()).isEqualTo("New description");
        assertThat(offer.getLandingUrl()).isEqualTo("https://new.example.com");
        assertThat(offer.getNiche()).isEqualTo(Niche.GAMING);
    }

    @Test
    void shouldAddTagToOffer() {
        Offer offer = createOffer();
        Tag tag = new Tag("Java");

        offer.addTag(tag);

        assertThat(offer.getTags()).contains(tag);
        assertThat(offer.getTags()).hasSize(1);
    }

    @Test
    void shouldReplaceOfferTags() {
        Offer offer = createOffer();

        Tag java = new Tag("Java");
        Tag spring = new Tag("Spring");
        Tag angular = new Tag("Angular");

        offer.addTag(java);
        offer.addTag(spring);

        offer.replaceTags(Set.of(java, angular));

        assertThat(offer.getTags()).containsExactlyInAnyOrder(java, angular);
        assertThat(offer.getTags()).doesNotContain(spring);
    }

    @Test
    void shouldAddCampaignAndSetItsOffer() {
        Offer offer = createOffer();

        Campaign campaign = new Campaign(
                "Summer campaign",
                LocalDate.now(),
                LocalDate.now().plusDays(10),
                new BigDecimal("1000"),
                PayoutModel.CPC,
                new BigDecimal("5")
        );

        offer.addCampaign(campaign);

        assertThat(offer.getCampaigns()).contains(campaign);
        assertThat(campaign.getOffer()).isEqualTo(offer);
    }
}
