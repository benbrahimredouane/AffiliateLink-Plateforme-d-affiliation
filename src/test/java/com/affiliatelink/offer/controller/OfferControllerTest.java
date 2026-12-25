package com.affiliatelink.offer.controller;

import com.affiliatelink.offer.dto.*;
import com.affiliatelink.offer.model.Niche;
import com.affiliatelink.offer.service.OfferService;
import com.affiliatelink.profile.security.config.SecurityConfig;
import com.affiliatelink.profile.security.service.CustomUserDetailsService;
import com.affiliatelink.profile.security.service.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(OfferController.class)
@Import(SecurityConfig.class)
class OfferControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private OfferService offerService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    @WithMockUser(roles = "ADVERTISER")
    void shouldCreateOfferAndReturn201() throws Exception {
        CreateOfferRes response = new CreateOfferRes(
                1L, 10L, "Java course", "Learn Java",
                "https://example.com", Niche.TECH,
                Set.of("java"), LocalDateTime.now()
        );

        when(offerService.createOffer(any(CreateOfferReq.class)))
                .thenReturn(response);

        mockMvc.perform(post("/api/offers")
                        .contentType("application/json")
                        .content("""
                                {
                                  "advertiserId": 10,
                                  "title": "Java course",
                                  "description": "Learn Java",
                                  "landingUrl": "https://example.com",
                                  "niche": "TECH",
                                  "tags": ["Java"]
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Java course"));

        verify(offerService).createOffer(any(CreateOfferReq.class));
    }

    @Test
    @WithMockUser(roles = "ADVERTISER")
    void shouldReturn400WhenCreateOfferRequestIsInvalid() throws Exception {
        mockMvc.perform(post("/api/offers")
                        .contentType("application/json")
                        .content("""
                                {
                                  "advertiserId": null,
                                  "title": "",
                                  "description": "",
                                  "landingUrl": "invalid-url",
                                  "niche": null,
                                  "tags": []
                                }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(offerService);
    }

    @Test
    void shouldFindOfferByIdAndReturn200() throws Exception {
        FindOfferRes response = new FindOfferRes(
                1L, 10L, "Java course", "Learn Java",
                "https://example.com", Niche.TECH,
                LocalDateTime.now(), Set.of("java")
        );

        when(offerService.findbyId(1L)).thenReturn(response);

        mockMvc.perform(get("/api/offers/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Java course"));

        verify(offerService).findbyId(1L);
    }

    @Test
    @WithMockUser(roles = "ADVERTISER")
    void shouldUpdateOfferAndReturn200() throws Exception {
        FindOfferRes response = new FindOfferRes(
                1L, 10L, "Updated Java course", "Updated description",
                "https://example.com", Niche.TECH,
                LocalDateTime.now(), Set.of("java")
        );

        when(offerService.update(eq(1L), any(UpdateOfferReq.class)))
                .thenReturn(response);

        mockMvc.perform(put("/api/offers/1")
                        .contentType("application/json")
                        .content("""
                                {
                                  "title": "Updated Java course",
                                  "description": "Updated description",
                                  "landingUrl": "https://example.com",
                                  "niche": "TECH",
                                  "tags": ["Java"]
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated Java course"));

        verify(offerService).update(eq(1L), any(UpdateOfferReq.class));
    }

    @Test
    void shouldSearchOffersAndReturn200() throws Exception {
        SearchOfferRes result = new SearchOfferRes(
                1L, 10L, "Java course", "https://example.com",
                Niche.TECH, Set.of("java"), LocalDateTime.now()
        );

        when(offerService.search(
                eq(Niche.TECH),
                eq(10L),
                eq("java"),
                eq("spring"),
                any()
        )).thenReturn(new PageImpl<>(
                List.of(result),
                PageRequest.of(0, 10),
                1
        ));

        mockMvc.perform(get("/api/offers")
                        .param("niche", "TECH")
                        .param("advertiserId", "10")
                        .param("tag", "java")
                        .param("keyword", "spring"))
                .andExpect(status().isOk());

        verify(offerService).search(
                eq(Niche.TECH),
                eq(10L),
                eq("java"),
                eq("spring"),
                any()
        );
    }
}