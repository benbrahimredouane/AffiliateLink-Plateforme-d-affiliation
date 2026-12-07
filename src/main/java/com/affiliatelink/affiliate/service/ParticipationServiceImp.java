package com.affiliatelink.affiliate.service;

import com.affiliatelink.affiliate.dto.CreatePartRes;
import com.affiliatelink.affiliate.model.Participation;
import com.affiliatelink.affiliate.repository.ParticipationRepository;
import com.affiliatelink.common.exception.CampaignNotActiveException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ParticipationServiceImp implements ParticipationService {
    private final ParticipationRepository participationRepository;

    public CreatePartRes rejoinder(Long publisherId , Long campaignId){
        if(participationRepository.existsByPublisherIdAndCampaignId(publisherId , campaignId)){
            throw new CampaignNotActiveException("allready exists");
        }
        Participation participation = new Participation();
        participation.setPublisherId(publisherId);
        participation.setCampaignId(campaignId);

    }
}
