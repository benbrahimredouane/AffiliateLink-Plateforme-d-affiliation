package com.affiliatelink.offer.repository;

import com.affiliatelink.offer.dto.CampaignDto;
import com.affiliatelink.offer.CampaignDashboardInfo;
import com.affiliatelink.offer.model.Campaign;
import com.affiliatelink.offer.model.CampaignStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface CampaignRepository extends JpaRepository<Campaign, Long> {
    @EntityGraph(attributePaths = "offer")
    List<Campaign> findByCampaignStatus(CampaignStatus status);
    List<Campaign> findByOfferIdAndCampaignStatusAndIdNot(Long offerId, CampaignStatus status, Long id);
    List<Campaign> findByOfferAdvertiserIdAndCampaignStatus(Long advertiserId, CampaignStatus status);
    List<Campaign> findByIdAndCampaignStatus(Long id , CampaignStatus status);

//    Afficher la liste des campagnes publicitaires (nom de la campagne, date de début, nom de l'offre) dont la date de début est comprise entre deux dates et dont le statut

    @Query("""
SELECT c.name , c.startDate , o.title FROM Campaign c JOIN Offer o where c.campaignStatus = :status
""")
    List<CampaignDto> findcamping(@Param("status")CampaignStatus status);


    @Query("""
            SELECT new com.affiliatelink.offer.CampaignDashboardInfo(c.id, c.name, c.budget)
            FROM Campaign c
            WHERE c.offer.advertiserId = :advertiserId
            ORDER BY c.id DESC
            """)
    Page<CampaignDashboardInfo> findDashboardByAdvertiserId(
            @Param("advertiserId") Long advertiserId, Pageable pageable
    );

    boolean existsByIdAndOfferAdvertiserId(Long campaignId, Long profileId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT c FROM Campaign c WHERE c.id = :id")
    Optional<Campaign> findByIdForUpdate(@Param("id") Long id);

    @Query("SELECT o.landingUrl FROM Campaign c join c.offer o WHERE c.id =  :id")
    String findNameOfUrlById(@Param("id") Long id);
}