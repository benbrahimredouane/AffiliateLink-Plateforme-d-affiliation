package com.affiliatelink.affiliate.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "affiliate_clicks")
@Getter
@Setter
public class Click {
    @Id
    private String clickId;

    @Column(nullable = false)
    private String hashedIp;

    @Column(nullable = false)
    private boolean billable;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "participation_id" , nullable = false)
    private Participation participation;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @PrePersist
    private void onCreate(){
        if (createdAt == null){
            createdAt = LocalDateTime.now();
        }
    }



}
