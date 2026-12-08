package com.affiliatelink.affiliate.service;

import com.affiliatelink.affiliate.dto.CreatePartRes;
import com.affiliatelink.affiliate.mapper.ParticipationMapper;
import com.affiliatelink.affiliate.model.Participation;
import com.affiliatelink.affiliate.repository.ParticipationRepository;
import com.affiliatelink.common.exception.ParticipationAlreadyExistsException;
import com.affiliatelink.offer.OfferApi;
import com.affiliatelink.profile.ProfileApi;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ParticipationServiceImp implements ParticipationService {
    private final ParticipationRepository participationRepository;
    private final ParticipationMapper participationMapper;
    private final ProfileApi profileApi;
    private final OfferApi offerApi;

    @Value("${app.affiliate.base-url}")
    private String baseUrl;


    @Transactional
    public CreatePartRes rejoinder(Long publisherId , Long campaignId){
        if(participationRepository.existsByPublisherIdAndCampaignId(publisherId , campaignId)){
            throw new ParticipationAlreadyExistsException("already exists");
        }
        offerApi.estcampaignactive(campaignId);
        profileApi.estPublisherActive(publisherId);

        Participation participation = new Participation();
        participation.setPublisherId(publisherId);
        participation.setCampaignId(campaignId);

        String uniqueCode = UUID.randomUUID().toString();

        String affiliateLink = baseUrl  + "/r/" + uniqueCode ;

        participation.setAffiliateLink(affiliateLink);
        Participation savedPar = participationRepository.save(participation);
        return participationMapper.toDto(savedPar);

    }
}
