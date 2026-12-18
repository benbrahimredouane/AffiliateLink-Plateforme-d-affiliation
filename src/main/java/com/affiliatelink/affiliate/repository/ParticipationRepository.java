package com.affiliatelink.affiliate.repository;

import com.affiliatelink.affiliate.model.Participation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ParticipationRepository extends JpaRepository<Participation,Long> {
   Page<Participation> findByPublisherId(Long publisherId, Pageable pageable);
   public boolean existsByPublisherIdAndCampaignId(Long publisherId , Long campaignId);
   public Optional<Participation> findByAffiliateLinkIsEndingWith(String code);

   @Modifying
   @Query("UPDATE Participation p set p.clicks = p.clicks + 1 where p.id = :id")
   public void incrementClicks(@Param("id") Long id);

   @Modifying
   @Query("UPDATE Participation p SET p.active = false WHERE p.campaignId = :campaignId AND p.active = true")
   void deactivateByCampaignId(@Param("campaignId") Long campaignId);
}
