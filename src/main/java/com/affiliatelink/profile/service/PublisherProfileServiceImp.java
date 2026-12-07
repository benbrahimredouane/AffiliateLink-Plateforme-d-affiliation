
package com.affiliatelink.profile.service;

import com.affiliatelink.common.exception.CampaignNotActiveException;
import com.affiliatelink.common.exception.EmailExistException;
import com.affiliatelink.common.exception.ProfileNotFoundException;
import com.affiliatelink.profile.dto.CreatePublisherReq;
import com.affiliatelink.profile.dto.CreatePublisherRes;
import com.affiliatelink.profile.model.PublisherProfile;
import com.affiliatelink.profile.model.Status;
import com.affiliatelink.profile.repository.ProfileRepository;
import com.affiliatelink.profile.repository.PublisherProfileRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PublisherProfileServiceImp implements PublisherProfileService {

    private final PublisherProfileRepository publisherProfileRepository;
    private final ProfileRepository profileRepository;
    private final PasswordEncoder passwordEncoder;

    public PublisherProfileServiceImp(
            PublisherProfileRepository publisherProfileRepository,
            ProfileRepository profileRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.publisherProfileRepository = publisherProfileRepository;
        this.profileRepository = profileRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public CreatePublisherRes createPublisher(CreatePublisherReq req) {

        if (profileRepository.existsByemail(req.email())) {
            throw new EmailExistException("email already in use");
        }

        PublisherProfile publisherProfile = new PublisherProfile();

        publisherProfile.setFirstName(req.firstName());
        publisherProfile.setLastName(req.lastName());
        publisherProfile.setEmail(req.email());
        publisherProfile.setPassword(passwordEncoder.encode(req.password()));
        publisherProfile.setBio(req.bio());
        publisherProfile.setCountry(req.country());
        publisherProfile.setNiche(req.niche());

        PublisherProfile savedPublisher =
                publisherProfileRepository.save(publisherProfile);

        return new CreatePublisherRes(
                savedPublisher.getId(),
                savedPublisher.getEmail(),
                savedPublisher.getStatus(),
                savedPublisher.getCreatedAt(),
                savedPublisher.getFirstName(),
                savedPublisher.getLastName(),
                savedPublisher.getNiche(),
                savedPublisher.getBio(),
                savedPublisher.getCountry()
        );
    }

    @Override
    public List<PublisherProfile> findpublishers() {
        return publisherProfileRepository.findAll();
    }

    @Override
    public PublisherProfile findpublisherbyid(Long id) {
        return publisherProfileRepository.findById(id)
                .orElseThrow(() ->
                        new ProfileNotFoundException(
                                "profile with id : " + id + " not found"
                        )
                );
    }
    @Override
    public boolean estPublisherActive(Long publisherId){
        Optional<PublisherProfile> profile = publisherProfileRepository.findById(publisherId);
        if (profile.isEmpty()){
            throw new ProfileNotFoundException("this publisher not exists");
        }
        else if (profile.get().getStatus() != Status.ACTIVE){
            throw new CampaignNotActiveException("this publisher not active");
        }
        return true;
    }

}
