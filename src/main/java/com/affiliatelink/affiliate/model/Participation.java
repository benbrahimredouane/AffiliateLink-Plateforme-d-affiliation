package com.affiliatelink.affiliate.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "affiliate_participations" ,
        uniqueConstraints = {
                @UniqueConstraint(
                        columnNames = {"publisherId", "campaignId"}
                )
        })
@Getter
@Setter
@NoArgsConstructor
public class Participation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(precision = 19 , scale = 4)
    private Long clicks;

    @Column(nullable = false)
    private Long publisherId;

    @Column(nullable = false)
    private Long campaignId;

    @Column(nullable = false , unique = true)
    private String affiliateLink;

    @Column(nullable = false)
    private boolean active = true;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate(){
        if(createdAt == null){
            createdAt = LocalDateTime.now();
        }
    }


}
