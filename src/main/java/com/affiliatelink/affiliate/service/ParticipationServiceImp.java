package com.affiliatelink.affiliate.service;

import com.affiliatelink.affiliate.dto.CreatePartRes;
import com.affiliatelink.affiliate.mapper.ParticipationMapper;
import com.affiliatelink.affiliate.model.Participation;
import com.affiliatelink.affiliate.repository.ParticipationRepository;
import com.affiliatelink.common.exception.ParticipationAlreadyExistsException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ParticipationServiceImp implements ParticipationService {
    private final ParticipationRepository participationRepository;
    private final ParticipationMapper participationMapper;
    private String baseUrl = "http://localhost:8080";

    @PreAuthorize("hasRole(Publisher)")
    @Transactional
    public CreatePartRes rejoinder(Long publisherId , Long campaignId){
        if(participationRepository.existsByPublisherIdAndCampaignId(publisherId , campaignId)){
            throw new ParticipationAlreadyExistsException("already exists");
        }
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
