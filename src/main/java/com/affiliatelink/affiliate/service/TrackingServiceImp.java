package com.affiliatelink.affiliate.service;

import com.affiliatelink.affiliate.dto.clicktrack.ClickTrackRes;
import com.affiliatelink.affiliate.model.Click;
import com.affiliatelink.affiliate.model.Participation;
import com.affiliatelink.affiliate.repository.ClickRepository;
import com.affiliatelink.affiliate.repository.ParticipationRepository;
import com.affiliatelink.common.exception.CampaignNotActiveException;
import com.affiliatelink.common.exception.ParticipationNotFoundException;
import com.affiliatelink.offer.OfferApi;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class TrackingServiceImp implements TrackingService{
    private final ClickRepository clickRepository;
    private final OfferApi offerApi;
    private final ParticipationRepository participationRepository;
    private final CommissionService commissionService;
    private final MeterRegistry meterRegistry;

    @Transactional
    public ClickTrackRes enregisterClick(String code , String ip){

        Optional<Participation> participation = participationRepository.findByAffiliateLinkIsEndingWith(code);
        if (participation.isEmpty()){
            throw new ParticipationNotFoundException("this participation not exists");
        }
        // a deactivated participation (paused / archived campaign, suspended advertiser) no longer redirects
        if (!participation.get().isActive()) {
            throw new ParticipationNotFoundException("this participation not exists");
        }

        if (!offerApi.estcampaignactive(participation.get().getCampaignId())){
            throw new CampaignNotActiveException("the campaign is not active");
        }

        //hash ip
        String hashedIp = hashToken(ip);

        //check this ip clicks from the last 10 min

        LocalDateTime a10min_ago = LocalDateTime.now().minusMinutes(10);

        boolean alreadyClicked = clickRepository.existsByParticipation_idAndHashedIpAndCreatedAtAfter(
                participation.get().getId(), hashedIp ,a10min_ago
        );

        boolean billable = !alreadyClicked;

        Click click = new Click();
        click.setClickId(UUID.randomUUID().toString());
        click.setParticipation(participation.get());
        click.setBillable(billable);
        click.setHashedIp(hashedIp);

        //click facturable recent ?
        // check meme ip hache , meme lien  < 10 min
        //enregister le click non facturable
        //enregister le click mais n'est pas facturable


        Click savedClick = clickRepository.save(click);
        String url = offerApi.findCampaignDestinationUrl(participation.get().getCampaignId());

        Participation newParticipation = participation.get();


        participationRepository.incrementClicks(newParticipation.getId());

        log.info("Business event click.tracked - clickId: {}, participationId: {}, campaignId: {}, billable: {}",
                savedClick.getClickId(), newParticipation.getId(),
                newParticipation.getCampaignId(), savedClick.isBillable());

        // CPC: only a billable click creates a commission (the campaign is locked while the budget is checked)
        if (savedClick.isBillable()
                && offerApi.findCampaignRules(newParticipation.getCampaignId()).payoutModel().equals("CPC")) {
            commissionService.creerPourClick(savedClick);
        }

        meterRegistry.counter(
                "affiliate.clics",
                "facturable",
                Boolean.toString(savedClick.isBillable())
        ).increment();

        return new ClickTrackRes(savedClick.getClickId(), url);

    }

    private String hashToken(String token) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (Exception exception) {
            throw new IllegalStateException("Could not process refresh token");
        }
    }
}
