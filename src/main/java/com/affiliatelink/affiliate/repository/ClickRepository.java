    package com.affiliatelink.affiliate.repository;

    import com.affiliatelink.affiliate.model.Click;
    import org.springframework.data.jpa.repository.JpaRepository;

    import java.time.LocalDateTime;

    public interface ClickRepository extends JpaRepository<Click , String> {
        public boolean existsByParticipation_idAndHashedIpAndCreatedAtAfter(
                Long participationId , String hashedIp , LocalDateTime date
        );
    }
