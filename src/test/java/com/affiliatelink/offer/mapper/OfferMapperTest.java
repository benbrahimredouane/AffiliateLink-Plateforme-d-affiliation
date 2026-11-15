package com.affiliatelink.offer.mapper;

import com.affiliatelink.offer.dto.CreateOfferReq;
import com.affiliatelink.offer.model.Niche;
import com.affiliatelink.offer.model.Offer;
import com.affiliatelink.offer.model.Tag;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class OfferMapperTest {

    private final OfferMapper mapper = Mappers.getMapper(OfferMapper.class);

    @Test
    void shouldMapCreateOfferRequestToEntity() {
        CreateOfferReq request = new CreateOfferReq(
                10L,
                "Java course",
                "Learn Java",
                "https://example.com",
                Niche.TECH,
                Set.of("java")
        );

        Offer offer = mapper.toEntity(request);

        assertThat(offer.getAdvertiserId()).isEqualTo(10L);
        assertThat(offer.getTitle()).isEqualTo("Java course");
        assertThat(offer.getDescription()).isEqualTo("Learn Java");
        assertThat(offer.getLandingUrl()).isEqualTo("https://example.com");
        assertThat(offer.getNiche()).isEqualTo(Niche.TECH);

        // These two properties are intentionally ignored in the mapper.
        assertThat(offer.getTags()).isEmpty();
        assertThat(offer.getCampaigns()).isEmpty();
    }

    @Test
    void shouldMapOfferEntityToFindOfferResponse() {
        Offer offer = new Offer();

        offer.setId(1L);
        offer.setAdvertiserId(10L);
        offer.setTitle("Java course");
        offer.setDescription("Learn Java");
        offer.setLandingUrl("https://example.com");
        offer.setNiche(Niche.TECH);

        offer.addTag(new Tag("Java"));

        var response = mapper.toFindOfferRes(offer);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.advertiserId()).isEqualTo(10L);
        assertThat(response.title()).isEqualTo("Java course");
        assertThat(response.tags()).contains("java");
    }

    @Test
    void shouldMapTagToItsName() {
        Tag tag = new Tag("Spring");

        String result = mapper.map(tag);

        assertThat(result).isEqualTo("spring");
    }
}