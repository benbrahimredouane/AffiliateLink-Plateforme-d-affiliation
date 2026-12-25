package com.affiliatelink.offer.controller;

import com.affiliatelink.offer.dto.*;
import com.affiliatelink.offer.model.CampaignStatus;
import com.affiliatelink.offer.model.PayoutModel;
import com.affiliatelink.offer.service.CampaignService;
import com.affiliatelink.profile.security.config.SecurityConfig;
import com.affiliatelink.profile.security.service.CustomUserDetailsService;
import com.affiliatelink.profile.security.service.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CampaignController.class)
@Import(SecurityConfig.class)
class CampaignControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CampaignService campaignService;

    // Needed by the security beans that @WebMvcTest loads
    // (JwtAuthenticationFilter and SecurityConfig).
    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    @WithMockUser(roles = "ADVERTISER")
    void shouldCreateCampaignAndReturn201() throws Exception {
        CreateCampaignRes response = new CreateCampaignRes(
                1L, 10L, "Summer campaign",
                LocalDate.now(), LocalDate.now().plusDays(10),
                new BigDecimal("1000"),
                PayoutModel.CPC,
                new BigDecimal("5"),
                CampaignStatus.DRAFT
        );

        when(campaignService.createCampaign(eq(10L), any(CreateCampaignReq.class)))
                .thenReturn(response);

        mockMvc.perform(post("/api/offres/10/campaigns")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Summer campaign",
                                  "startDate": "2026-11-15",
                                  "endDate": "2026-12-15",
                                  "budget": 1000,
                                  "payoutModel": "CPC",
                                  "payoutValue": 5
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.status").value("DRAFT"));

        verify(campaignService).createCampaign(eq(10L), any(CreateCampaignReq.class));
    }

    @Test
    @WithMockUser(roles = "ADVERTISER")
    void shouldRejectInvalidCampaignRequest() throws Exception {
        mockMvc.perform(post("/api/offres/10/campaigns")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "",
                                  "startDate": null,
                                  "endDate": null,
                                  "budget": 0,
                                  "payoutModel": null,
                                  "payoutValue": 0
                                }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(campaignService);
    }

    // GET /api/campaigns is permitAll in SecurityConfig, so no user is needed
    @Test
    void shouldFindCampaignsByStatus() throws Exception {
        when(campaignService.findByStatus(CampaignStatus.ACTIVE))
                .thenReturn(List.of());

        mockMvc.perform(get("/api/campaigns").param("status", "ACTIVE"))
                .andExpect(status().isOk());

        verify(campaignService).findByStatus(CampaignStatus.ACTIVE);
    }

    @Test
    @WithMockUser(roles = "ADVERTISER")
    void shouldChangeCampaignStatusAndReturn204() throws Exception {
        doNothing().when(campaignService)
                .changeStatus(1L, CampaignStatus.ACTIVE);

        mockMvc.perform(patch("/api/campaigns/1/status")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                { "status": "ACTIVE" }
                                """))
                .andExpect(status().isNoContent());

        verify(campaignService).changeStatus(1L, CampaignStatus.ACTIVE);
    }

    // Extra: proves the security rules from SecurityConfig are enforced
    @Test
    void shouldReturn401WhenChangingStatusWithoutAuthentication() throws Exception {
        mockMvc.perform(patch("/api/campaigns/1/status")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                { "status": "ACTIVE" }
                                """))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(campaignService);
    }

    @Test
    @WithMockUser(roles = "PUBLISHER")
    void shouldReturn403WhenPublisherChangesStatus() throws Exception {
        mockMvc.perform(patch("/api/campaigns/1/status")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                { "status": "ACTIVE" }
                                """))
                .andExpect(status().isForbidden());

        verifyNoInteractions(campaignService);
    }
}