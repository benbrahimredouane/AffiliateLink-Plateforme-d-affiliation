package com.affiliatelink.affiliate.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "affiliate_commissions")
@Getter
@Setter
public class Commission {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "campaign_id", nullable = false)
    private Long campaignId;

    @Column(name = "publisher_id", nullable = false)
    private Long publisherId;

    // CPC: the click is the source
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "click_id")
    private Click click;

    // CPL / CPA: the declared conversion is the source
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "conversion_id")
    private Conversion conversion;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CommissionStatus status = CommissionStatus.EN_ATTENTE;

    @Column(name = "rejection_reason")
    private String rejectionReason;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @PrePersist
    private void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }
}
