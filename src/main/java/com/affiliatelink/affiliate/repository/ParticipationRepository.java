package com.affiliatelink.affiliate.repository;

import com.affiliatelink.affiliate.model.Participation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ParticipationRepository extends JpaRepository<Long , Participation> {
   public boolean existsByPublisherIdAndCampaignId(Long publisherId , Long campaignId);
}
