package com.affiliatelink.affiliate.repository;

import com.affiliatelink.affiliate.model.Participation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ParticipationRepository extends JpaRepository<Participation,Long> {
   public boolean existsByPublisherIdAndCampaignId(Long publisherId , Long campaignId);
   public List<Participation> findByCodeIsEndingWith(String code);
}
