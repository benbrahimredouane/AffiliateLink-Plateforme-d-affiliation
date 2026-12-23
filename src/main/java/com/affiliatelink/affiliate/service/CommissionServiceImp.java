package com.affiliatelink.affiliate.service;

import com.affiliatelink.affiliate.dto.commission.CommissionReq;
import com.affiliatelink.affiliate.model.Click;
import com.affiliatelink.affiliate.model.Commission;
import com.affiliatelink.affiliate.model.CommissionStatus;
import com.affiliatelink.affiliate.model.Conversion;
import com.affiliatelink.affiliate.repository.CommissionRepository;
import com.affiliatelink.common.exception.CommissionAlreadyHandledException;
import com.affiliatelink.common.exception.CommissionNotFoundException;
import com.affiliatelink.common.exception.InvalidCommissionDicesstionException;
import com.affiliatelink.common.exception.NotCampaignOwnerException;
import com.affiliatelink.offer.CampaignRules;
import com.affiliatelink.offer.OfferApi;
import com.affiliatelink.offer.model.Campaign;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class CommissionServiceImp implements CommissionService {
    private final CommissionRepository commissionRepository;
    private final BudgetService budgetService;
    private final OfferApi offerApi;
    private final MeterRegistry meterRegistry;

    // CPC: one commission per billable click
    @Transactional
    public Commission creerPourClick(Click click) {
        Long campaignId = click.getParticipation().getCampaignId();
        BigDecimal amount = budgetService.reserver(campaignId, null);

        Commission commission = new Commission();
        commission.setCampaignId(campaignId);
        commission.setPublisherId(click.getParticipation().getPublisherId());
        commission.setClick(click);
        commission.setAmount(amount);
        Commission saved = commissionRepository.save(commission);
        meterRegistry.counter("affiliate.commissions", "modele", "CPC").increment();
        log.info("Business event commission.created - commissionId: {}, campaignId: {}, publisherId: {}, source: click",
                saved.getId(), campaignId, saved.getPublisherId());
        return saved;
    }

    // CPL / CPA: one commission per declared conversion
    @Transactional
    public Commission creerPourConversion(Conversion conversion) {
        Click click = conversion.getClick();
        Long campaignId = click.getParticipation().getCampaignId();
        BigDecimal amount = budgetService.reserver(campaignId, conversion.getOrderAmount());

        Commission commission = new Commission();
        commission.setCampaignId(campaignId);
        commission.setPublisherId(click.getParticipation().getPublisherId());
        commission.setConversion(conversion);
        commission.setAmount(amount);
        Commission saved = commissionRepository.save(commission);
        String modele = conversion.getType() == com.affiliatelink.affiliate.model.ConversionType.LEAD
                ? "CPL"
                : "CPA";
        meterRegistry.counter("affiliate.commissions", "modele", modele).increment();
        log.info("Business event commission.created - commissionId: {}, campaignId: {}, publisherId: {}, source: conversion",
                saved.getId(), campaignId, saved.getPublisherId());
        return saved;
    }
    @Transactional
    public void decider(Long advertiserId , Long  commissionId , CommissionReq req){
        Commission commission = commissionRepository.findById(commissionId).orElseThrow(
                ()->new CommissionNotFoundException("this commission not found")
        );

        CampaignRules rules = offerApi.lockCampaignRules(commission.getCampaignId());

        if (!rules.advertiserId().equals(advertiserId)){
            throw new NotCampaignOwnerException("you cannot decide this commission");

        }

        if(commission.getStatus() != CommissionStatus.EN_ATTENTE){
            throw new CommissionAlreadyHandledException("this commission already handled !");
        }
        if(req.dission() == CommissionStatus.VALIDEE){
            commission.setStatus(CommissionStatus.VALIDEE);


        } else if (req.dission() == CommissionStatus.REFUSEE) {
            if(req.motif() == null || req.motif().isBlank()){
                throw new InvalidCommissionDicesstionException("motif is required when refusing a commission");
            }
            commission.setStatus(CommissionStatus.REFUSEE);
            commission.setRejectionReason(req.motif());
        } else {
            throw new InvalidCommissionDicesstionException("decision must be VALIDEE or REFUSEE");
        }
        commissionRepository.save(commission);
        String decision = commission.getStatus() == CommissionStatus.VALIDEE ? "validee" : "refusee";
        meterRegistry.counter("affiliate.commissions.decisions", "decision", decision).increment();
        log.info("Business event commission.decided - commissionId: {}, campaignId: {}, advertiserId: {}, decision: {}",
                commission.getId(), commission.getCampaignId(), advertiserId, commission.getStatus().name());
    }

}
