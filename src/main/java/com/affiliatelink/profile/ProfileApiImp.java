package com.affiliatelink.profile;

import com.affiliatelink.profile.model.AdminProfile;
import com.affiliatelink.profile.model.AdvertiserProfile;
import com.affiliatelink.profile.model.Profile;
import com.affiliatelink.profile.model.PublisherProfile;
import com.affiliatelink.profile.repository.ProfileRepository;
import com.affiliatelink.profile.service.AdvertiserProfileService;
import com.affiliatelink.profile.service.AdvertiserProfileServiceImp;
import com.affiliatelink.profile.service.PublisherProfileService;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
public class ProfileApiImp implements ProfileApi {

    private final AdvertiserProfileService advertiserProfileService;
    private final ProfileRepository profileRepository;
    private final PublisherProfileService publisherProfileService;

    public ProfileApiImp(
            AdvertiserProfileService advertiserProfileService,
            ProfileRepository profileRepository,
            PublisherProfileService publisherProfileService
    ) {
        this.advertiserProfileService = advertiserProfileService;
        this.profileRepository = profileRepository;
        this.publisherProfileService = publisherProfileService;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isProfileAdvertiserActive(Long advertiserId) {
        return advertiserProfileService.isExisitsAndActive(advertiserId);
    }
    @Override
    @Transactional(readOnly = true)
    public boolean estPublisherActive(Long publisherId){
        return publisherProfileService.estPublisherActive(publisherId);

    };

    @Override
    @Transactional(readOnly = true)
    public Optional<ProfileAuthData> findForAuthentication(String email) {
        return profileRepository.findByEmailIgnoreCase(email)
                .map(profile -> new ProfileAuthData(
                        profile.getId(),
                        profile.getEmail(),
                        profile.getPassword(),
                        profile.getStatus(),
                        resolveRole(profile)
                ));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<String> findEmailById(Long profileId) {
        return profileRepository.findById(profileId).map(Profile::getEmail);
    }

    private String resolveRole(Profile profile) {
        if (profile instanceof AdminProfile) {
            return "ROLE_ADMIN";
        }
        if (profile instanceof AdvertiserProfile) {
            return "ROLE_ADVERTISER";
        }
        if (profile instanceof PublisherProfile) {
            return "ROLE_PUBLISHER";
        }
        throw new IllegalStateException("Unsupported profile type");
    }
}
