
package com.affiliatelink.profile.service;

import com.affiliatelink.common.exception.EmailExistException;
import com.affiliatelink.profile.dto.CreatePublisherReq;
import com.affiliatelink.profile.dto.CreatePublisherRes;
import com.affiliatelink.profile.model.Niche;
import com.affiliatelink.profile.model.PublisherProfile;
import com.affiliatelink.profile.model.Status;
import com.affiliatelink.profile.repository.ProfileRepository;
import com.affiliatelink.profile.repository.PublisherProfileRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PublisherProfileServiceImpTest {

    @Mock
    private PublisherProfileRepository publisherProfileRepository;

    @Mock
    private ProfileRepository profileRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private PublisherProfileServiceImp publisherProfileService;

    @Test
    void shouldCreatePublisherWithPendingStatus() {

        // Given
        CreatePublisherReq req = new CreatePublisherReq(
                "publisher@test.com",
                "67s8vqevrrv",
                "pub",
                "bendaoud",
                Niche.BEAUTY,
                "some bio",
                "morocco"
        );

        when(profileRepository.existsByemail(req.email()))
                .thenReturn(false);

        when(passwordEncoder.encode(req.password()))
                .thenReturn("encoded-password");

        when(publisherProfileRepository.save(any(PublisherProfile.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // When
        CreatePublisherRes res =
                publisherProfileService.createPublisher(req);

        // Then
        assertThat(res).isNotNull();
        assertThat(res.email()).isEqualTo(req.email());
        assertThat(res.bio()).isEqualTo(req.bio());
        assertThat(res.country()).isEqualTo(req.country());
        assertThat(res.firstName()).isEqualTo(req.firstName());
        assertThat(res.lastName()).isEqualTo(req.lastName());
        assertThat(res.niche()).isEqualTo(req.niche());
        assertThat(res.status()).isEqualTo(Status.PENDING);

        ArgumentCaptor<PublisherProfile> profileCaptor =
                ArgumentCaptor.forClass(PublisherProfile.class);

        verify(publisherProfileRepository).save(profileCaptor.capture());

        PublisherProfile savedProfile = profileCaptor.getValue();

        assertThat(savedProfile.getPassword())
                .isEqualTo("encoded-password");

        verify(profileRepository).existsByemail(req.email());
        verify(passwordEncoder).encode(req.password());
    }

    @Test
    void shouldRejectPublisherProfileCreationWhenEmailAlreadyExists() {

        // Given
        CreatePublisherReq req = new CreatePublisherReq(
                "publisher@test.com",
                "67s8vqevrrv",
                "pub",
                "bendaoud",
                Niche.BEAUTY,
                "some bio",
                "morocco"
        );

        when(profileRepository.existsByemail(req.email()))
                .thenReturn(true);

        // When + Then
        assertThatThrownBy(() ->
                publisherProfileService.createPublisher(req))
                .isInstanceOf(EmailExistException.class)
                .hasMessage("email already in use");

        verify(profileRepository).existsByemail(req.email());

        verify(publisherProfileRepository, never())
                .save(any(PublisherProfile.class));

        verifyNoInteractions(passwordEncoder);
    }
}
