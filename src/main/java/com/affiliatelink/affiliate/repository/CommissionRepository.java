package com.affiliatelink.affiliate.repository;

import com.affiliatelink.affiliate.model.Commission;
import com.affiliatelink.affiliate.model.CommissionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface CommissionRepository extends JpaRepository<Commission, Long> {

    // Money already committed on a campaign: a refused commission gives its amount back.
    @Query("""
            SELECT COALESCE(SUM(c.amount), 0) FROM Commission c
            WHERE c.campaignId = :campaignId
            AND c.status <> com.affiliatelink.affiliate.model.CommissionStatus.REFUSEE
            """)
    BigDecimal sumCommittedByCampaignId(@Param("campaignId") Long campaignId);

    @Query("""
            SELECT COALESCE(SUM(c.amount), 0) FROM Commission c
            WHERE c.campaignId = :campaignId AND c.status = :status
            """)
    BigDecimal sumAmountByCampaignIdAndStatus(
            @Param("campaignId") Long campaignId, @Param("status") CommissionStatus status
    );

    @Query("""
            SELECT COALESCE(SUM(c.amount), 0) FROM Commission c
            WHERE c.publisherId = :publisherId
            AND c.campaignId = :campaignId AND c.status = :status
            """)
    BigDecimal sumAmountByPublisherIdAndCampaignIdAndStatus(
            @Param("publisherId") Long publisherId,
            @Param("campaignId") Long campaignId,
            @Param("status") CommissionStatus status
    );

    List<Commission> findByPublisherIdAndCampaignIdAndStatus(
            Long publisherId, Long campaignId, CommissionStatus status
    );

    List<Commission> findByCampaignIdAndStatus(Long campaignId, CommissionStatus status);
}
