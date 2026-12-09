package com.affiliatelink.affiliate.repository;

import com.affiliatelink.affiliate.model.Participation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ParticipationRepository extends JpaRepository<Participation,Long> {
   public boolean existsByPublisherIdAndCampaignId(Long publisherId , Long campaignId);
   public Optional<Participation> findByAffiliateLinkIsEndingWith(String code);
}
