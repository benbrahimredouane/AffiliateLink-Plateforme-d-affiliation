package com.affiliatelink.affiliate.repository;

import com.affiliatelink.affiliate.model.Commission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;

public interface CommissionRepository extends JpaRepository<Commission, Long> {

    // money already committed on a campaign: a refused commission gives its amount back (feature 5)
    @Query("""
            SELECT COALESCE(SUM(c.amount), 0) FROM Commission c
            WHERE c.campaignId = :campaignId
            AND c.status <> com.affiliatelink.affiliate.model.CommissionStatus.REFUSEE
            """)
    BigDecimal sumCommittedByCampaignId(@Param("campaignId") Long campaignId);
}
