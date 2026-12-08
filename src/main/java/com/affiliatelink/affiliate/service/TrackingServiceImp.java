package com.affiliatelink.affiliate.service;

import com.affiliatelink.affiliate.dto.clicktrack.ClickTrackRes;
import com.affiliatelink.affiliate.model.Click;
import com.affiliatelink.affiliate.model.Participation;
import com.affiliatelink.affiliate.repository.ClickRepository;
import com.affiliatelink.common.exception.CampaignNotActiveException;
import com.affiliatelink.offer.OfferApi;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TrackingServiceImp implements TrackingService{
    private final ParticipationService participationService;
    private final ClickRepository clickRepository;
    private final OfferApi offerApi;

    @Transactional
    public ClickTrackRes enregisterClick(String code , String ip){

        Participation participation = participationService.findByCodeIsEndingWith(code);

        if (!offerApi.estcampaignactive(participation.getCampaignId())){
            throw new CampaignNotActiveException("the campaign is not active");
        }

        //hash ip
        String hashedIp = hashToken(ip);

        //check this ip clicks from the last 10 min

        LocalDateTime a10min_ago = LocalDateTime.now().minusMinutes(10);

        boolean alreadyClicked = clickRepository.existsByParticipation_idAndHashedIpAndCreatedAtAfter(
                participation.getId(), hashedIp ,a10min_ago
        );

        boolean billable = !alreadyClicked;

        Click click = new Click();
        click.setClickId(UUID.randomUUID().toString());
        click.setParticipation(participation);
        click.setBillable(billable);
        click.setHashedIp(hashedIp);

        //click facturable recent ?
        // check meme ip hache , meme lien  < 10 min
        //enregister le click non facturable
        //enregister le click mais n est pas facturable


        Click savedClick = clickRepository.save(click);
        return new ClickTrackRes(savedClick.getClickId(), savedClick.isBillable());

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
