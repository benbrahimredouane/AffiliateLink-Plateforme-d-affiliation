
package com.affiliatelink.profile.service;

import com.affiliatelink.common.exception.EmailExistException;
import com.affiliatelink.profile.dto.CreateAdvertiserReq;
import com.affiliatelink.profile.dto.CreateAdvertiserRes;
import com.affiliatelink.profile.model.AdvertiserProfile;
import com.affiliatelink.profile.model.Status;
import com.affiliatelink.profile.repository.AdvertiserProfileRepository;
import com.affiliatelink.profile.repository.ProfileRepository;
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
class AdvertiserProfileServiceImpTest {

    @Mock
    private ProfileRepository profileRepository;

    @Mock
    private AdvertiserProfileRepository advertiserProfileRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AdvertiserProfileServiceImp advertiserProfileService;

    @Test
    void shouldCreateAdvertiserWithPendingStatus() {

        // Given
        CreateAdvertiserReq req = new CreateAdvertiserReq(
                "allready@gmail.com",
                "67s8vqevrrv",
                "Sofrecom",
                "TECH",
                "https://sofre.com"
        );

        when(profileRepository.existsByemail(req.email()))
                .thenReturn(false);

        when(passwordEncoder.encode(req.password()))
                .thenReturn("encoded-password");

        when(advertiserProfileRepository.save(any(AdvertiserProfile.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // When
        CreateAdvertiserRes res =
                advertiserProfileService.createAdvertiser(req);

        // Then
        assertThat(res).isNotNull();
        assertThat(res.email()).isEqualTo(req.email());
        assertThat(res.companyName()).isEqualTo(req.companyName());
        assertThat(res.sector()).isEqualTo(req.sector());
        assertThat(res.website()).isEqualTo(req.website());
        assertThat(res.status()).isEqualTo(Status.PENDING);

        ArgumentCaptor<AdvertiserProfile> profileCaptor =
                ArgumentCaptor.forClass(AdvertiserProfile.class);

        verify(advertiserProfileRepository).save(profileCaptor.capture());

        AdvertiserProfile savedProfile = profileCaptor.getValue();

        assertThat(savedProfile.getPassword())
                .isEqualTo("encoded-password");

        verify(profileRepository).existsByemail(req.email());
        verify(passwordEncoder).encode(req.password());
    }

    @Test
    void shouldRejectAdvertiserProfileCreationWhenEmailAlreadyExists() {

        // Given
        CreateAdvertiserReq req = new CreateAdvertiserReq(
                "advertiser@gmail.com",
                "67s8vqevrrv",
                "company",
                "TECH",
                "https://technologines.com"
        );

        when(profileRepository.existsByemail(req.email()))
                .thenReturn(true);

        // When + Then
        assertThatThrownBy(() ->
                advertiserProfileService.createAdvertiser(req))
                .isInstanceOf(EmailExistException.class)
                .hasMessage("email already in use");

        verify(profileRepository).existsByemail(req.email());

        verify(advertiserProfileRepository, never())
                .save(any(AdvertiserProfile.class));

        verifyNoInteractions(passwordEncoder);
    }
}
