
package com.affiliatelink.profile.controller;

import com.affiliatelink.profile.dto.ChangeStatusRes;
import com.affiliatelink.profile.dto.CreateAdvertiserRes;
import com.affiliatelink.profile.dto.CreatePublisherRes;
import com.affiliatelink.profile.model.Niche;
import com.affiliatelink.profile.model.Status;
import com.affiliatelink.profile.service.AdminProfileServiceImp;
import com.affiliatelink.profile.service.AdvertiserProfileServiceImp;
import com.affiliatelink.profile.service.PublisherProfileServiceImp;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import com.affiliatelink.profile.security.filter.JwtAuthenticationFilter;

@WebMvcTest(controllers = {
        AdvertiserProfileController.class,
        PublisherProfileController.class,
        AdminProfileController.class
})
@AutoConfigureMockMvc(addFilters = false)
class ProfileControllersTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AdvertiserProfileServiceImp advertiserService;

    @MockitoBean
    private PublisherProfileServiceImp publisherService;

    @MockitoBean
    private AdminProfileServiceImp adminService;

    @MockitoBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Test
    void shouldCreateAdvertiser() throws Exception {

        when(advertiserService.createAdvertiser(any()))
                .thenReturn(new CreateAdvertiserRes(
                        1L,
                        "company@test.com",
                        Status.PENDING,
                        LocalDateTime.now(),
                        "Test Company",
                        "Technology",
                        "https://company.com"
                ));

        mockMvc.perform(post("/api/advertisers")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "company@test.com",
                                  "password": "TestPassword123!",
                                  "companyName": "Test Company",
                                  "sector": "Technology",
                                  "website": "https://company.com"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.email").value("company@test.com"))
                .andExpect(jsonPath("$.status").value("PENDING"));

        verify(advertiserService).createAdvertiser(any());
    }

    @Test
    void shouldRejectInvalidAdvertiserRequest() throws Exception {

        mockMvc.perform(post("/api/advertisers")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "not-an-email",
                                  "password": "TestPassword123!",
                                  "companyName": "Test Company",
                                  "sector": "Technology",
                                  "website": "https://company.com"
                                }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(advertiserService);
    }

    @Test
    void shouldCreatePublisherAndReturn201() throws Exception {

        when(publisherService.createPublisher(any()))
                .thenReturn(new CreatePublisherRes(
                        1L,
                        "publisher@test.com",
                        Status.PENDING,
                        LocalDateTime.now(),
                        "Redouane",
                        "Benbrahim",
                        Niche.TECH,
                        "Java developer",
                        "Morocco"
                ));

        mockMvc.perform(post("/api/publishers")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "publisher@test.com",
                                  "password": "TestPassword123!",
                                  "firstName": "Redouane",
                                  "lastName": "Benbrahim",
                                  "niche": "TECH",
                                  "bio": "Java developer",
                                  "country": "Morocco"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.email").value("publisher@test.com"))
                .andExpect(jsonPath("$.status").value("PENDING"));

        verify(publisherService).createPublisher(any());
    }

    @Test
    void shouldChangeProfileStatusAndReturn204() throws Exception {

        when(adminService.changeStatus(eq(1L), any()))
                .thenReturn(new ChangeStatusRes(
                        1L,
                        "company@test.com",
                        Status.SUSPENDED
                ));

        mockMvc.perform(patch("/api/admin/profiles/1/status")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {
                                  "status": "SUSPENDED"
                                }
                                """))
                .andExpect(status().isNoContent());

        verify(adminService).changeStatus(eq(1L), any());
    }
}
