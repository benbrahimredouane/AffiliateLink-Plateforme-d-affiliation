
package com.affiliatelink.offer.service;

import com.affiliatelink.common.exception.AdvertiserNotActiveException;
import com.affiliatelink.common.exception.OfferNotFoundException;
import com.affiliatelink.offer.dto.CreateOfferReq;
import com.affiliatelink.offer.dto.CreateOfferRes;
import com.affiliatelink.offer.dto.FindOfferRes;
import com.affiliatelink.offer.dto.UpdateOfferReq;
import com.affiliatelink.offer.mapper.OfferMapper;
import com.affiliatelink.offer.model.Niche;
import com.affiliatelink.offer.model.Offer;
import com.affiliatelink.offer.model.Tag;
import com.affiliatelink.offer.repository.OfferRepository;
import com.affiliatelink.profile.ProfileApi;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OfferServiceImpTest {

    @Mock
    private OfferRepository offerRepository;

    @Mock
    private OfferMapper offerMapper;

    @Mock
    private ProfileApi profileApi;

    @Mock
    private TagServiceImp tagService;

    @InjectMocks
    private OfferServiceImp offerService;

    @Test
    void shouldRejectOfferWhenAdvertiserIsNotActive() {
        CreateOfferReq req = createRequest();

        when(profileApi.isProfileAdvertiserActive(10L))
                .thenReturn(false);

        assertThatThrownBy(() -> offerService.createOffer(req))
                .isInstanceOf(AdvertiserNotActiveException.class)
                .hasMessage("Advertiser 10 is not active");

        verify(offerRepository, never()).save(any());
        verify(offerMapper, never()).toEntity(any());
    }

    @Test
    void shouldCreateOfferWhenAdvertiserIsActive() {
        CreateOfferReq req = createRequest();

        Offer offer = createOffer();

        CreateOfferRes response = new CreateOfferRes(
                1L,
                10L,
                req.title(),
                req.description(),
                req.landingUrl(),
                req.niche(),
                Set.of("java"),
                null
        );

        when(profileApi.isProfileAdvertiserActive(10L))
                .thenReturn(true);

        when(offerMapper.toEntity(req))
                .thenReturn(offer);

        when(tagService.resolve(req.tags()))
                .thenReturn(Set.of(new Tag("java")));

        when(offerRepository.save(offer))
                .thenReturn(offer);

        when(offerMapper.toRes(offer))
                .thenReturn(response);

        CreateOfferRes result = offerService.createOffer(req);

        assertThat(result).isEqualTo(response);
        assertThat(offer.getTags())
                .extracting(Tag::getName)
                .containsExactly("java");

        verify(offerRepository).save(offer);
    }

    @Test
    void shouldNotResolveTagsWhenTagsAreNull() {
        CreateOfferReq req = new CreateOfferReq(
                10L,
                "Test offer",
                "Test description",
                "https://example.com",
                Niche.TECH,
                null
        );

        Offer offer = createOffer();

        when(profileApi.isProfileAdvertiserActive(10L))
                .thenReturn(true);

        when(offerMapper.toEntity(req))
                .thenReturn(offer);

        when(offerRepository.save(offer))
                .thenReturn(offer);

        when(offerMapper.toRes(offer))
                .thenReturn(new CreateOfferRes(
                        1L, 10L, "Test offer", "Test description",
                        "https://example.com", Niche.TECH, Set.of(), null
                ));

        offerService.createOffer(req);

        verifyNoInteractions(tagService);
        verify(offerRepository).save(offer);
    }

    @Test
    void shouldThrowExceptionWhenOfferDoesNotExist() {
        when(offerRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> offerService.findbyId(99L))
                .isInstanceOf(OfferNotFoundException.class)
                .hasMessage("this offer not exists");

        verify(offerMapper, never()).toFindOfferRes(any());
    }

    @Test
    void shouldThrowExceptionWhenUpdatingMissingOffer() {
        UpdateOfferReq req = new UpdateOfferReq(
                "New title",
                "New description",
                "https://example.com",
                Niche.GAMING,
                Set.of("gaming")
        );

        when(offerRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> offerService.update(99L, req))
                .isInstanceOf(OfferNotFoundException.class)
                .hasMessage("this offer not exists");

        verifyNoInteractions(tagService);
        verify(offerMapper, never()).toFindOfferRes(any());
    }

    @Test
    void shouldUpdateOfferAndReplaceItsTags() {
        Offer offer = createOffer();
        Tag gaming = new Tag("gaming");

        UpdateOfferReq req = new UpdateOfferReq(
                "Updated title",
                "Updated description",
                "https://updated.example.com",
                Niche.GAMING,
                Set.of("gaming")
        );

        FindOfferRes response = new FindOfferRes(
                1L,
                10L,
                "Updated title",
                "Updated description",
                "https://updated.example.com",
                Niche.GAMING,
                null,
                Set.of("gaming")
        );

        when(offerRepository.findById(1L))
                .thenReturn(Optional.of(offer));

        when(tagService.resolve(req.tags()))
                .thenReturn(Set.of(gaming));

        when(offerMapper.toFindOfferRes(offer))
                .thenReturn(response);

        FindOfferRes result = offerService.update(1L, req);

        assertThat(result).isEqualTo(response);
        assertThat(offer.getTitle()).isEqualTo("Updated title");
        assertThat(offer.getDescription()).isEqualTo("Updated description");
        assertThat(offer.getLandingUrl())
                .isEqualTo("https://updated.example.com");
        assertThat(offer.getNiche()).isEqualTo(Niche.GAMING);
        assertThat(offer.getTags()).containsExactly(gaming);

        verify(tagService).resolve(req.tags());
    }

    private CreateOfferReq createRequest() {
        return new CreateOfferReq(
                10L,
                "Test offer",
                "Test description",
                "https://example.com",
                Niche.TECH,
                Set.of("java")
        );
    }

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
}
