
package com.affiliatelink.profile.service;

import com.affiliatelink.common.exception.EmailExistException;
import com.affiliatelink.common.exception.ProfileNotFoundException;
import com.affiliatelink.profile.dto.CreateAdvertiserReq;
import com.affiliatelink.profile.dto.CreateAdvertiserRes;
import com.affiliatelink.profile.model.AdvertiserProfile;
import com.affiliatelink.profile.model.Status;
import com.affiliatelink.profile.repository.AdvertiserProfileRepository;
import com.affiliatelink.profile.repository.ProfileRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class AdvertiserProfileServiceImp implements AdvertiserProfileService {

    private final AdvertiserProfileRepository advertiserProfileRepository;
    private final ProfileRepository profileRepository;
    private final PasswordEncoder passwordEncoder;

    public AdvertiserProfileServiceImp(
            AdvertiserProfileRepository advertiserProfileRepository,
            ProfileRepository profileRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.advertiserProfileRepository = advertiserProfileRepository;
        this.profileRepository = profileRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public CreateAdvertiserRes createAdvertiser(CreateAdvertiserReq req) {

        if (profileRepository.existsByemail(req.email())) {
            throw new EmailExistException("email already in use");
        }

        AdvertiserProfile advertiserProfile = new AdvertiserProfile();

        advertiserProfile.setEmail(req.email());
        advertiserProfile.setPassword(passwordEncoder.encode(req.password()));
        advertiserProfile.setCompanyName(req.companyName());
        advertiserProfile.setSector(req.sector());
        advertiserProfile.setWebsite(req.website());

        AdvertiserProfile savedAdvertiser =
                advertiserProfileRepository.save(advertiserProfile);

        return new CreateAdvertiserRes(
                savedAdvertiser.getId(),
                savedAdvertiser.getEmail(),
                savedAdvertiser.getStatus(),
                savedAdvertiser.getCreatedAt(),
                savedAdvertiser.getCompanyName(),
                savedAdvertiser.getSector(),
                savedAdvertiser.getWebsite()
        );
    }

    @Override
    public List<AdvertiserProfile> findalladvertisers() {
        return advertiserProfileRepository.findAll();
    }

    @Override
    public AdvertiserProfile findAdvertiserById(Long id) {
        return advertiserProfileRepository.findById(id)
                .orElseThrow(() ->
                        new ProfileNotFoundException(
                                "profile with id: " + id + " not exists"
                        )
                );
    }

    @Override
    public boolean isExisitsAndActive(Long id) {

        Optional<AdvertiserProfile> optionalAdvertiserProfile =
                advertiserProfileRepository.findById(id);

        if (optionalAdvertiserProfile.isEmpty()) {
            return false;
        }

        AdvertiserProfile profile = optionalAdvertiserProfile.get();

        return profile.getStatus() == Status.ACTIVE;
    }
}
