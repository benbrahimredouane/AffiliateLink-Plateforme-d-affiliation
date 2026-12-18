package com.affiliatelink.affiliate.repository;

import com.affiliatelink.affiliate.model.Conversion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ConversionRepository extends JpaRepository<Conversion, Long> {
    Optional<Conversion> findByAdvertiserIdAndOrderId(Long advertiserId, String orderId);
    long countByClick_Participation_Id(Long participationId);
    long countByClick_Participation_CampaignId(Long campaignId);
}
